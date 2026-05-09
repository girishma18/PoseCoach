/**
 * recalculate-trending/index.ts
 *
 * Supabase Edge Function — runs on a daily cron (after ingest).
 *
 * Calls the recalculate_trending_scores() Postgres function which updates
 * all poses with a fresh trending_score in a single query.
 *
 * Deploy schedule in supabase/functions/config.toml:
 *   [functions.recalculate-trending]
 *   schedule = "0 3 * * *"   # 3 AM UTC daily
 */

import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

Deno.serve(async (_req: Request) => {
  const supabase = createClient(
    Deno.env.get("SUPABASE_URL")!,
    Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
  );

  const { error } = await supabase.rpc("recalculate_trending_scores");

  if (error) {
    console.error("Trending recalculation failed:", error.message);
    return new Response(JSON.stringify({ error: error.message }), { status: 500 });
  }

  console.log("Trending scores recalculated successfully");
  return new Response(JSON.stringify({ ok: true }), {
    headers: { "Content-Type": "application/json" },
  });
});
