/**
 * ingest-poses/index.ts
 *
 * Supabase Edge Function — runs on a daily cron schedule.
 *
 * Pipeline per run:
 *  1. Fetch candidate photos from Pexels across curated queries.
 *  2. For each candidate, check dedup against source_photo_id.
 *  3. Call LLM (OpenAI-compatible) to generate structured instructions.
 *  4. Upsert up to POSES_PER_RUN new poses.
 *  5. Log the run result in ingest_runs.
 *
 * Environment variables (set in Supabase Dashboard → Project → Edge Functions → Secrets):
 *   SUPABASE_URL            - your project URL
 *   SUPABASE_SERVICE_ROLE_KEY - service role key (write access)
 *   PEXELS_API_KEY          - from pexels.com/api
 *   LLM_API_KEY             - OpenAI key (or any OpenAI-compatible API key)
 *   LLM_BASE_URL            - optional, defaults to https://api.openai.com/v1
 *   LLM_MODEL               - optional, defaults to gpt-4o-mini
 *   POSES_PER_RUN           - optional, defaults to 5
 */

import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

// ---------- Config -------------------------------------------------------

const PEXELS_BASE = "https://api.pexels.com/v1";
const LLM_BASE = Deno.env.get("LLM_BASE_URL") ?? "https://api.openai.com/v1";
const LLM_MODEL = Deno.env.get("LLM_MODEL") ?? "gpt-4o-mini";
const POSES_PER_RUN = parseInt(Deno.env.get("POSES_PER_RUN") ?? "5");

/**
 * Curated search queries.
 * Each entry maps a Pexels search term to the pose tags we infer from it.
 * Add more queries here to expand category coverage over time.
 */
const SEARCH_QUERIES: SearchQuery[] = [
  {
    query: "saree portrait woman",
    tags: { people_type: ["solo_female"], outfit: ["saree"], location: ["indoor"], style: ["elegant"], gender_focus: "female", occasion: "wedding" },
  },
  {
    query: "couple romantic outdoor photography",
    tags: { people_type: ["couple"], outfit: ["western", "casual"], location: ["outdoor"], style: ["romantic"], gender_focus: "unisex", occasion: "casual" },
  },
  {
    query: "friends fun candid portrait",
    tags: { people_type: ["friends"], outfit: ["casual"], location: ["outdoor"], style: ["candid", "fun"], gender_focus: "unisex", occasion: "casual" },
  },
  {
    query: "wedding bride groom photography",
    tags: { people_type: ["couple"], outfit: ["saree", "ethnic_fusion"], location: ["wedding_stage"], style: ["traditional", "elegant"], gender_focus: "unisex", occasion: "wedding" },
  },
  {
    query: "solo female portrait studio",
    tags: { people_type: ["solo_female"], outfit: ["casual", "western"], location: ["studio"], style: ["bold", "aesthetic"], gender_focus: "female", occasion: "casual" },
  },
  {
    query: "family portrait outdoor",
    tags: { people_type: ["family"], outfit: ["casual", "formal"], location: ["outdoor"], style: ["candid"], gender_focus: "unisex", occasion: "casual" },
  },
  {
    query: "man formal portrait urban",
    tags: { people_type: ["solo_male"], outfit: ["formal"], location: ["urban"], style: ["bold"], gender_focus: "male", occasion: "casual" },
  },
  {
    query: "festival traditional Indian dance",
    tags: { people_type: ["solo_female"], outfit: ["lehenga", "ethnic_fusion"], location: ["outdoor"], style: ["traditional", "fun"], gender_focus: "female", occasion: "festival" },
  },
  {
    query: "travel backpacker adventure portrait",
    tags: { people_type: ["solo_female", "solo_male", "couple"], outfit: ["casual"], location: ["nature", "outdoor"], style: ["candid"], gender_focus: "unisex", occasion: "travel" },
  },
  {
    query: "beach couple photography",
    tags: { people_type: ["couple"], outfit: ["casual", "western"], location: ["beach"], style: ["romantic", "candid"], gender_focus: "unisex", occasion: "casual" },
  },
];

// ---------- Types --------------------------------------------------------

interface SearchQuery {
  query: string;
  tags: {
    people_type: string[];
    outfit: string[];
    location: string[];
    style: string[];
    gender_focus: string;
    occasion: string;
  };
}

interface PexelsPhoto {
  id: number;
  photographer: string;
  src: { large2x: string; large: string };
  alt: string;
}

interface PexelsResponse {
  photos: PexelsPhoto[];
}

interface AIInstructions {
  name: string;
  complexity: "easy" | "medium" | "hard";
  mood: "confident" | "soft" | "playful" | "serious";
  camera_angle: string[];
  camera_distance: "close" | "medium" | "full_body";
  camera_height: "eye_level" | "slightly_low" | "slightly_high";
  camera_tilt: "straight" | "slight_tilt";
  framing: "center" | "rule_of_thirds";
  lighting_type: "natural_light" | "backlight" | "soft_light";
  lighting_tip: string;
  steps: string[];
  micro_tips: string[];
  common_mistakes: string[];
}

// ---------- Pexels helpers -----------------------------------------------

async function fetchPexelsPhotos(
  query: string,
  perPage = 15
): Promise<PexelsPhoto[]> {
  const url = `${PEXELS_BASE}/search?query=${encodeURIComponent(query)}&per_page=${perPage}&orientation=portrait`;
  const resp = await fetch(url, {
    headers: { Authorization: Deno.env.get("PEXELS_API_KEY") ?? "" },
  });
  if (!resp.ok) throw new Error(`Pexels API error: ${resp.status}`);
  const data: PexelsResponse = await resp.json();
  return data.photos ?? [];
}

// ---------- LLM enrichment -----------------------------------------------

const SYSTEM_PROMPT = `You are a professional photography pose coach and content strategist.
Given a photo description, generate structured JSON with pose guidance.
Return ONLY valid JSON — no markdown, no explanation.

Required JSON shape:
{
  "name": "short, premium-sounding pose name (3-5 words)",
  "complexity": "easy|medium|hard",
  "mood": "confident|soft|playful|serious",
  "camera_angle": ["one or two from: front,side,back,over_shoulder,sitting,walking"],
  "camera_distance": "close|medium|full_body",
  "camera_height": "eye_level|slightly_low|slightly_high",
  "camera_tilt": "straight|slight_tilt",
  "framing": "center|rule_of_thirds",
  "lighting_type": "natural_light|backlight|soft_light",
  "lighting_tip": "one sentence lighting tip for the photographer",
  "steps": ["step 1 (imperative verb)", "step 2", "step 3", "step 4 (optional)", "step 5 (optional)"],
  "micro_tips": ["short improvement tip 1", "tip 2"],
  "common_mistakes": ["mistake to avoid 1", "mistake 2"]
}`;

async function generateInstructions(
  photoAlt: string,
  queryContext: SearchQuery
): Promise<AIInstructions | null> {
  const userMessage = `Photo description: "${photoAlt || "Portrait photography"}"
Search context: ${queryContext.query}
Outfit category: ${queryContext.tags.outfit.join(", ")}
Location: ${queryContext.tags.location.join(", ")}
Style: ${queryContext.tags.style.join(", ")}`;

  try {
    const resp = await fetch(`${LLM_BASE}/chat/completions`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${Deno.env.get("LLM_API_KEY")}`,
      },
      body: JSON.stringify({
        model: LLM_MODEL,
        temperature: 0.7,
        max_tokens: 600,
        messages: [
          { role: "system", content: SYSTEM_PROMPT },
          { role: "user", content: userMessage },
        ],
      }),
    });

    if (!resp.ok) throw new Error(`LLM API error: ${resp.status}`);
    const data = await resp.json();
    const raw = data.choices?.[0]?.message?.content ?? "";
    return JSON.parse(raw) as AIInstructions;
  } catch (e) {
    console.error("AI generation failed:", e);
    return null;
  }
}

// ---------- Fallback instructions (when LLM fails) -----------------------

function fallbackInstructions(photoAlt: string): AIInstructions {
  return {
    name: photoAlt?.split(" ").slice(0, 4).join(" ") || "Natural Pose",
    complexity: "medium",
    mood: "confident",
    camera_angle: ["front"],
    camera_distance: "medium",
    camera_height: "eye_level",
    camera_tilt: "straight",
    framing: "rule_of_thirds",
    lighting_type: "natural_light",
    lighting_tip: "Face toward the light source for even, flattering illumination.",
    steps: [
      "Stand naturally and relax your shoulders.",
      "Position your body at a slight angle to the camera.",
      "Place one hand gently on your hip.",
      "Look directly into the camera with a soft, confident expression.",
    ],
    micro_tips: ["Keep your chin slightly forward to avoid flattening.", "Breathe out gently before the shot."],
    common_mistakes: ["Tensing the shoulders — consciously drop them.", "Looking away too far — keep gaze near the lens."],
  };
}

// ---------- Supabase upsert ----------------------------------------------

async function upsertPose(
  supabase: ReturnType<typeof createClient>,
  photo: PexelsPhoto,
  searchQuery: SearchQuery,
  ai: AIInstructions,
  runId: string
): Promise<"inserted" | "skipped" | "error"> {
  const { error: upsertError } = await supabase.from("poses").upsert(
    {
      name: ai.name,
      image_url: photo.src.large2x || photo.src.large,
      source: "pexels",
      source_photo_id: String(photo.id),
      source_photographer: photo.photographer,
      source_license: "Pexels License",
      is_auto_ingested: true,

      people_type: searchQuery.tags.people_type,
      outfit: searchQuery.tags.outfit,
      location: searchQuery.tags.location,
      style: searchQuery.tags.style,
      camera_angle: ai.camera_angle,

      complexity: ai.complexity,
      mood: ai.mood,
      gender_focus: searchQuery.tags.gender_focus,
      occasion: searchQuery.tags.occasion,

      steps: ai.steps.slice(0, 5),
      micro_tips: ai.micro_tips,
      common_mistakes: ai.common_mistakes,

      camera_distance: ai.camera_distance,
      camera_height: ai.camera_height,
      camera_tilt: ai.camera_tilt,
      framing: ai.framing,
      lighting_type: ai.lighting_type,
      lighting_tip: ai.lighting_tip,
    },
    { onConflict: "source,source_photo_id", ignoreDuplicates: true }
  );

  if (upsertError) {
    // Log per-pose error
    await supabase.from("ingest_errors").insert({
      run_id: runId,
      source_photo_id: String(photo.id),
      stage: "upsert",
      error_message: upsertError.message,
    });
    return "error";
  }

  return "inserted";
}

// ---------- Main handler -------------------------------------------------

Deno.serve(async (req: Request) => {
  // Allow both HTTP triggers (manual test) and cron invocations
  if (req.method !== "POST" && req.method !== "GET") {
    return new Response("Method not allowed", { status: 405 });
  }

  const supabase = createClient(
    Deno.env.get("SUPABASE_URL")!,
    Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
  );

  // Create ingest run log entry
  const { data: runData, error: runCreateError } = await supabase
    .from("ingest_runs")
    .insert({ source: "pexels", status: "running" })
    .select("id")
    .single();

  if (runCreateError || !runData) {
    return new Response(JSON.stringify({ error: "Failed to create run log" }), { status: 500 });
  }
  const runId: string = runData.id;

  let totalFetched = 0;
  let totalAccepted = 0;
  let totalSkipped = 0;
  let totalFailed = 0;

  try {
    // Shuffle queries so we rotate across categories over many runs
    const shuffled = [...SEARCH_QUERIES].sort(() => Math.random() - 0.5);

    outer: for (const searchQuery of shuffled) {
      let photos: PexelsPhoto[];

      try {
        photos = await fetchPexelsPhotos(searchQuery.query, 10);
      } catch (e) {
        console.error(`Pexels fetch failed for "${searchQuery.query}":`, e);
        await supabase.from("ingest_errors").insert({
          run_id: runId,
          stage: "fetch",
          error_message: String(e),
        });
        totalFailed++;
        continue;
      }

      totalFetched += photos.length;

      for (const photo of photos) {
        if (totalAccepted >= POSES_PER_RUN) break outer;

        // Generate AI instructions (with fallback)
        let ai = await generateInstructions(photo.alt, searchQuery);
        if (!ai) {
          ai = fallbackInstructions(photo.alt);
        }

        const result = await upsertPose(supabase, photo, searchQuery, ai, runId);

        if (result === "inserted") totalAccepted++;
        else if (result === "skipped") totalSkipped++;
        else totalFailed++;
      }
    }

    // Mark run as success or partial
    await supabase.from("ingest_runs").update({
      finished_at: new Date().toISOString(),
      fetched_count: totalFetched,
      accepted_count: totalAccepted,
      skipped_count: totalSkipped,
      failed_count: totalFailed,
      status: totalFailed > 0 && totalAccepted === 0 ? "failed" : totalFailed > 0 ? "partial" : "success",
    }).eq("id", runId);

    return new Response(
      JSON.stringify({ run_id: runId, accepted: totalAccepted, skipped: totalSkipped, failed: totalFailed }),
      { headers: { "Content-Type": "application/json" } }
    );
  } catch (e) {
    await supabase.from("ingest_runs").update({
      finished_at: new Date().toISOString(),
      status: "failed",
      error_detail: String(e),
    }).eq("id", runId);

    return new Response(JSON.stringify({ error: String(e) }), { status: 500 });
  }
});
