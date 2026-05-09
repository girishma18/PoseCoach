package com.posecoach.data

/**
 * Defines the 20 Pexels search queries used to build the local pose library.
 *
 * Each [CategoryConfig] maps a search query to rich pose metadata that will be
 * stored in Room. This deterministic mapping replaces the LLM enrichment that
 * the Supabase Edge Function uses — suitable for local-first operation.
 *
 * Coverage: female/male/couple/group × outdoor/indoor/studio × saree/lehenga/
 * kurta/western/fusion × wedding/casual/travel/party/festival occasions.
 */
data class CategoryConfig(
    val searchQuery: String,
    val displayName: String,
    val peopleType: List<String>,
    val outfit: List<String>,
    val location: List<String>,
    val style: List<String>,
    val cameraAngle: List<String>,
    val complexity: String,           // easy | medium | hard
    val mood: String,
    val genderFocus: String,          // female | male | unisex
    val occasion: String?,
    val cameraDistance: String,
    val cameraHeight: String,
    val cameraTilt: String,
    val framing: String,
    val lightingType: String,
    val lightingTip: String,
    val steps: List<String>,
    val microTips: List<String>,
    val commonMistakes: List<String>
)

object PexelsCategoryConfig {

    val ALL: List<CategoryConfig> = listOf(

        // 1 — Saree bride, wedding stage
        CategoryConfig(
            searchQuery = "Indian woman saree wedding portrait",
            displayName = "Saree Bridal Pose",
            peopleType = listOf("solo_female"),
            outfit = listOf("saree"),
            location = listOf("wedding_stage", "indoor"),
            style = listOf("elegant", "traditional"),
            cameraAngle = listOf("front", "slight_diagonal"),
            complexity = "easy",
            mood = "confident",
            genderFocus = "female",
            occasion = "wedding",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = "soft_box",
            lightingTip = "Place a large softbox at 45° to wrap light evenly across the saree folds.",
            steps = listOf(
                "Stand tall with feet hip-width apart and weight evenly distributed.",
                "Drape the pallu over your left shoulder, letting it fall naturally.",
                "Rest your right hand lightly on your waist at the junction of the blouse.",
                "Tilt your chin 5-10° upward to elongate the neck.",
                "Relax your shoulders back and down — do not let them rise."
            ),
            microTips = listOf(
                "Keep your back straight — it elevates the drape silhouette instantly.",
                "Fan out the pallu slightly before the shot to show the fabric texture."
            ),
            commonMistakes = listOf(
                "Hunching the shoulders collapses the drape and looks unpolished.",
                "Gripping the pallu too tightly makes it appear stiff and artificial."
            )
        ),

        // 2 — Lehenga bridal
        CategoryConfig(
            searchQuery = "Indian woman lehenga bridal portrait",
            displayName = "Lehenga Bridal Pose",
            peopleType = listOf("solo_female"),
            outfit = listOf("lehenga"),
            location = listOf("wedding_stage", "garden"),
            style = listOf("elegant", "traditional"),
            cameraAngle = listOf("front", "three_quarter"),
            complexity = "easy",
            mood = "joyful",
            genderFocus = "female",
            occasion = "wedding",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "slight_upward",
            framing = "rule_of_thirds",
            lightingType = "golden_hour",
            lightingTip = "Shoot during golden hour for warm tones that complement the lehenga embroidery.",
            steps = listOf(
                "Stand in a slight S-curve — shift weight onto one leg.",
                "Hold the dupatta with one hand at chest height, letting it billow gently.",
                "Place the free hand softly on your hip or let it fall naturally.",
                "Angle your body 15-20° from the camera for a slimming effect.",
                "Look slightly away from the lens for a dreamy, editorial feel."
            ),
            microTips = listOf(
                "Fan out the lehenga skirt at the bottom for maximum volume.",
                "A slight breeze or hand-fan can make the dupatta look dynamic."
            ),
            commonMistakes = listOf(
                "Standing completely straight flattens the silhouette.",
                "Holding the dupatta above the head looks forced unless it is windy."
            )
        ),

        // 3 — Sherwani groom
        CategoryConfig(
            searchQuery = "Indian man sherwani groom wedding portrait",
            displayName = "Sherwani Groom Pose",
            peopleType = listOf("solo_male"),
            outfit = listOf("sherwani"),
            location = listOf("wedding_stage", "indoor"),
            style = listOf("elegant", "traditional"),
            cameraAngle = listOf("front", "slight_diagonal"),
            complexity = "easy",
            mood = "confident",
            genderFocus = "male",
            occasion = "wedding",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = "soft_box",
            lightingTip = "Use a large softbox camera-left to create a clean highlight on the sherwani buttons.",
            steps = listOf(
                "Stand tall with feet shoulder-width apart.",
                "Cross one foot slightly in front of the other for a relaxed posture.",
                "Button the sherwani fully and straighten the achkan collar.",
                "Hold hands clasped loosely in front at waist level.",
                "Look directly at the lens with a composed, calm expression."
            ),
            microTips = listOf(
                "Ensure the sehra (head ornament) is centered before shooting.",
                "Tuck in the kalghi (turban ornament) so it is visible from front."
            ),
            commonMistakes = listOf(
                "Hands stiffly at sides looks military — keep them relaxed.",
                "Slouching wrinkles the sherwani fabric across the chest."
            )
        ),

        // 4 — Indian wedding couple
        CategoryConfig(
            searchQuery = "Indian couple wedding bride groom portrait",
            displayName = "Wedding Couple Portrait",
            peopleType = listOf("couple"),
            outfit = listOf("saree", "sherwani", "lehenga"),
            location = listOf("wedding_stage", "garden", "outdoor"),
            style = listOf("romantic", "traditional"),
            cameraAngle = listOf("front", "slight_diagonal"),
            complexity = "medium",
            mood = "romantic",
            genderFocus = "unisex",
            occasion = "wedding",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = "natural",
            lightingTip = "Backlight the couple with late-afternoon sun for a glowing rim light effect.",
            steps = listOf(
                "Stand side by side with the groom slightly behind the bride.",
                "Groom places his arm gently around the bride's waist.",
                "Bride rests her hand on the groom's chest or holds his hand.",
                "Both lean heads toward each other slightly — foreheads almost touching.",
                "Look at each other rather than the camera for candid warmth."
            ),
            microTips = listOf(
                "Height difference looks great — taller person stands slightly back.",
                "Intertwined fingers look more natural than a stiff handhold."
            ),
            commonMistakes = listOf(
                "Staring directly at the camera together looks posed and stiff.",
                "Both facing front reduces depth — angle at least one person slightly."
            )
        ),

        // 5 — Saree outdoor (casual / travel)
        CategoryConfig(
            searchQuery = "Indian woman saree outdoor nature portrait",
            displayName = "Saree Outdoor Portrait",
            peopleType = listOf("solo_female"),
            outfit = listOf("saree"),
            location = listOf("outdoor", "nature", "garden"),
            style = listOf("aesthetic", "candid"),
            cameraAngle = listOf("three_quarter", "side"),
            complexity = "easy",
            mood = "free",
            genderFocus = "female",
            occasion = null,
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "rule_of_thirds",
            lightingType = "natural",
            lightingTip = "Shoot in open shade to avoid harsh shadows across the face and fabric.",
            steps = listOf(
                "Find a clean background — greenery or a textured wall works well.",
                "Walk forward slowly and let the photographer capture mid-stride.",
                "Let the pallu fly naturally — use breeze or a light fan.",
                "Rest one hand on a tree or wall for a casual, grounded feel.",
                "Look away from the camera toward a distant point of interest."
            ),
            microTips = listOf(
                "Metallic or bright sarees pop best against neutral backgrounds.",
                "Barefoot on grass adds an organic, editorial feel."
            ),
            commonMistakes = listOf(
                "Busy backgrounds distract from the outfit — keep it simple.",
                "Looking straight down makes the neck disappear."
            )
        ),

        // 6 — Kurta casual male outdoor
        CategoryConfig(
            searchQuery = "Indian man kurta traditional casual portrait",
            displayName = "Kurta Casual Outdoor",
            peopleType = listOf("solo_male"),
            outfit = listOf("kurta"),
            location = listOf("outdoor", "urban"),
            style = listOf("candid", "traditional"),
            cameraAngle = listOf("three_quarter", "front"),
            complexity = "easy",
            mood = "relaxed",
            genderFocus = "male",
            occasion = null,
            cameraDistance = "half_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "rule_of_thirds",
            lightingType = "natural",
            lightingTip = "Side light from a window or open sky creates texture on linen/cotton kurtas.",
            steps = listOf(
                "Stand with feet shoulder-width apart, one foot slightly forward.",
                "Roll up sleeves halfway for a relaxed, styled look.",
                "Place one hand in a pocket or loop thumbs in the waistband.",
                "Tilt your chin slightly down for a strong, defined jawline.",
                "Look 20-30° to the side of the camera for a thoughtful editorial look."
            ),
            microTips = listOf(
                "Un-tuck the kurta slightly on one side for an effortless feel.",
                "A neutral watch or bracelet adds visual interest to the wrist."
            ),
            commonMistakes = listOf(
                "Both hands completely loose make the pose feel aimless.",
                "Squinting in bright light creates tension — use shade or a diffuser."
            )
        ),

        // 7 — Women friends group candid
        CategoryConfig(
            searchQuery = "Indian women friends group laughing portrait",
            displayName = "Friends Group Candid",
            peopleType = listOf("group", "friends"),
            outfit = listOf("casual", "western", "ethnic_fusion"),
            location = listOf("outdoor", "urban"),
            style = listOf("candid", "fun"),
            cameraAngle = listOf("front", "slight_high"),
            complexity = "easy",
            mood = "joyful",
            genderFocus = "female",
            occasion = null,
            cameraDistance = "half_body",
            cameraHeight = "slight_high",
            cameraTilt = "straight",
            framing = "wide",
            lightingType = "natural",
            lightingTip = "Overcast sky is ideal — no harsh shadows even in midday.",
            steps = listOf(
                "Form a loose huddle with friends overlapping slightly.",
                "Anchor one person in the center and fan outward in height order.",
                "Crouch slightly at the front for depth and dynamic feel.",
                "Trigger genuine laughter with an inside joke just before shooting.",
                "Arms around each other's shoulders keeps everyone together naturally."
            ),
            microTips = listOf(
                "Ask everyone to look at one person rather than the camera for candid feel.",
                "Shoot in burst mode — one frame will have everyone's expression perfect."
            ),
            commonMistakes = listOf(
                "Perfect lines look stiff — stagger heights and positions slightly.",
                "Forcing smiles on command results in fake expressions."
            )
        ),

        // 8 — Woman outdoor nature travel
        CategoryConfig(
            searchQuery = "woman outdoor travel nature portrait full body",
            displayName = "Nature Travel Portrait",
            peopleType = listOf("solo_female"),
            outfit = listOf("casual", "western"),
            location = listOf("nature", "outdoor", "mountains"),
            style = listOf("candid", "aesthetic"),
            cameraAngle = listOf("three_quarter", "low_angle"),
            complexity = "easy",
            mood = "adventurous",
            genderFocus = "female",
            occasion = "travel",
            cameraDistance = "full_body",
            cameraHeight = "low_angle",
            cameraTilt = "slight_upward",
            framing = "rule_of_thirds",
            lightingType = "natural",
            lightingTip = "Low camera angle with the sky as background creates an empowering, expansive shot.",
            steps = listOf(
                "Find a scenic vantage point — cliff edge, hilltop or forest clearing.",
                "Stand with arms slightly away from the body, fingers relaxed.",
                "Turn your body 45° away from camera to show depth.",
                "Look toward the horizon or a distant landscape feature.",
                "Let hair and clothing move naturally in the wind."
            ),
            microTips = listOf(
                "Low angle + wide sky background makes the subject look powerful.",
                "Walk mid-stride for dynamic motion rather than a static pose."
            ),
            commonMistakes = listOf(
                "Static stance in vast landscapes looks small and unengaged.",
                "Squinting toward a bright sky — shoot with sun behind the subject."
            )
        ),

        // 9 — Man urban street style
        CategoryConfig(
            searchQuery = "man urban street fashion portrait full body",
            displayName = "Urban Street Style",
            peopleType = listOf("solo_male"),
            outfit = listOf("western", "casual"),
            location = listOf("outdoor", "urban", "street"),
            style = listOf("bold", "candid"),
            cameraAngle = listOf("slight_low", "three_quarter"),
            complexity = "easy",
            mood = "confident",
            genderFocus = "male",
            occasion = null,
            cameraDistance = "full_body",
            cameraHeight = "slight_low",
            cameraTilt = "straight",
            framing = "rule_of_thirds",
            lightingType = "natural",
            lightingTip = "Urban midday light with building shadows creates dramatic leading lines behind the subject.",
            steps = listOf(
                "Identify a clean wall, alley or geometric urban feature as background.",
                "Lean against the wall with one shoulder, arms crossed loosely.",
                "Alternate with hands in jacket pockets, one leg crossed over the other.",
                "Look directly at the lens with a neutral, composed expression.",
                "Try a mid-stride walking shot between two walls for dynamic depth."
            ),
            microTips = listOf(
                "Footwear is visible in full-body shots — ensure it matches the outfit.",
                "Neon signs or street art add color and context to the background."
            ),
            commonMistakes = listOf(
                "Too many props or elements behind distract from the subject.",
                "Forcing an aggressive expression instead of a natural confident look."
            )
        ),

        // 10 — Woman beach portrait
        CategoryConfig(
            searchQuery = "woman beach ocean portrait full body summer",
            displayName = "Beach Portrait",
            peopleType = listOf("solo_female"),
            outfit = listOf("casual", "western"),
            location = listOf("beach", "outdoor"),
            style = listOf("aesthetic", "candid"),
            cameraAngle = listOf("three_quarter", "front"),
            complexity = "easy",
            mood = "free",
            genderFocus = "female",
            occasion = "travel",
            cameraDistance = "half_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "rule_of_thirds",
            lightingType = "golden_hour",
            lightingTip = "Shoot facing the setting sun for warm golden backlight and a natural glow.",
            steps = listOf(
                "Stand at the water's edge where the sand is firm and dark.",
                "Turn body 30-45° from the camera toward the ocean.",
                "Raise one hand to brush hair back naturally.",
                "Let the other arm fall slightly away from the body.",
                "Look out toward the ocean or back over the shoulder at the camera."
            ),
            microTips = listOf(
                "Shallow water reflections double the visual interest of the shot.",
                "Flowing fabric (dress, scarf) animated by the sea breeze adds movement."
            ),
            commonMistakes = listOf(
                "Shooting at noon creates harsh under-eye shadows — use golden hour.",
                "Standing on dry sand loses the reflective water detail in the frame."
            )
        ),

        // 11 — Romantic couple outdoor
        CategoryConfig(
            searchQuery = "couple romantic outdoor sunset portrait people",
            displayName = "Romantic Couple Outdoor",
            peopleType = listOf("couple"),
            outfit = listOf("western", "casual", "ethnic_fusion"),
            location = listOf("outdoor", "garden", "nature"),
            style = listOf("romantic", "aesthetic"),
            cameraAngle = listOf("front", "slight_diagonal"),
            complexity = "medium",
            mood = "romantic",
            genderFocus = "unisex",
            occasion = null,
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = "golden_hour",
            lightingTip = "Position couple against setting sun — golden rim light creates natural separation from background.",
            steps = listOf(
                "Stand facing each other, foreheads almost touching.",
                "Gently hold both hands or one arm around the waist.",
                "Tilt your heads toward each other at the same angle.",
                "Close eyes briefly then open — captures a natural, intimate expression.",
                "Walk together hand in hand for a dynamic candid variation."
            ),
            microTips = listOf(
                "Off-center framing with leading lines (path, fence) adds story.",
                "Whispering something real to your partner produces authentic smiles."
            ),
            commonMistakes = listOf(
                "Both staring at the camera loses the intimacy between the subjects.",
                "Arms rigidly at sides kills the romantic energy — always connect physically."
            )
        ),

        // 12 — Family formal portrait
        CategoryConfig(
            searchQuery = "Indian family portrait people formal photo",
            displayName = "Family Formal Portrait",
            peopleType = listOf("family", "group"),
            outfit = listOf("ethnic_fusion", "saree", "kurta", "formal"),
            location = listOf("indoor", "home"),
            style = listOf("elegant", "traditional"),
            cameraAngle = listOf("front"),
            complexity = "medium",
            mood = "warm",
            genderFocus = "unisex",
            occasion = "festival",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "wide",
            lightingType = "soft_box",
            lightingTip = "Use two softboxes at 45° on each side to evenly light all faces in the group.",
            steps = listOf(
                "Seat elders centrally — grandparents in chairs, parents standing behind.",
                "Children in front, either seated on floor or crouching.",
                "Stagger heights to create a natural visual pyramid.",
                "Everyone looks at the camera — count down together for synchronized expressions.",
                "Shoot a candid variation: everyone laughing at a funny prompt."
            ),
            microTips = listOf(
                "Coordinate outfit colors to a palette — avoid clashing bright colors.",
                "Even spacing between people looks more intentional than bunching."
            ),
            commonMistakes = listOf(
                "One person squinting or blinking ruins the entire group shot — shoot in burst.",
                "Unequal lighting leaves one side of the group in shadow."
            )
        ),

        // 13 — Indo-western fusion portrait
        CategoryConfig(
            searchQuery = "Indian woman fashion fusion outfit portrait studio",
            displayName = "Indo-Western Fusion",
            peopleType = listOf("solo_female"),
            outfit = listOf("ethnic_fusion"),
            location = listOf("studio", "indoor"),
            style = listOf("bold", "aesthetic"),
            cameraAngle = listOf("front", "three_quarter"),
            complexity = "medium",
            mood = "confident",
            genderFocus = "female",
            occasion = "party",
            cameraDistance = "half_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = "rim_light",
            lightingTip = "Add a hair light directly above and behind to separate the subject from a dark background.",
            steps = listOf(
                "Stand facing camera with chin slightly down for a fashion editorial look.",
                "Place one hand on hip, elbow pointing outward.",
                "Let the other hand hang loose or touch the lapel of the jacket.",
                "Tilt head slightly to one side for dynamic asymmetry.",
                "Experiment with looking off-camera at a 45° angle for variety."
            ),
            microTips = listOf(
                "Statement jewelry becomes the hero — ensure it is visible in the frame.",
                "A dark or textured background makes fusion outfits pop dramatically."
            ),
            commonMistakes = listOf(
                "Over-posing or stiffness — relax the jaw and breathe naturally.",
                "Crossing arms fully closes off the silhouette — keep it open."
            )
        ),

        // 14 — Studio fashion portrait
        CategoryConfig(
            searchQuery = "woman studio fashion portrait professional model",
            displayName = "Studio Fashion Portrait",
            peopleType = listOf("solo_female"),
            outfit = listOf("western", "formal"),
            location = listOf("studio"),
            style = listOf("elegant", "bold"),
            cameraAngle = listOf("front", "slight_high"),
            complexity = "medium",
            mood = "confident",
            genderFocus = "female",
            occasion = null,
            cameraDistance = "half_body",
            cameraHeight = "slight_high",
            cameraTilt = "slight_downward",
            framing = "center",
            lightingType = "beauty_dish",
            lightingTip = "A beauty dish directly above the lens casts flattering shadow under the chin and cheekbones.",
            steps = listOf(
                "Stand directly in front of the main light source.",
                "Bring chin forward and slightly down — this reduces under-chin shadow.",
                "Press tongue to the roof of your mouth to define the jawline.",
                "Keep shoulders back and relaxed, not raised.",
                "Vary expressions: smile, neutral, slight smirk — three distinct looks."
            ),
            microTips = listOf(
                "Slight chin-forward motion elongates the neck visibly.",
                "Blinking slowly and opening just before the shot creates relaxed, open eyes."
            ),
            commonMistakes = listOf(
                "Tilting the head back shortens the neck and creates a double chin.",
                "Overexposed backgrounds lose depth — use a medium-gray or colored backdrop."
            )
        ),

        // 15 — Classical dance performance
        CategoryConfig(
            searchQuery = "Indian classical dance bharatanatyam woman performer portrait",
            displayName = "Classical Dance Pose",
            peopleType = listOf("solo_female"),
            outfit = listOf("saree", "lehenga"),
            location = listOf("indoor", "studio"),
            style = listOf("traditional", "bold"),
            cameraAngle = listOf("side", "three_quarter"),
            complexity = "hard",
            mood = "expressive",
            genderFocus = "female",
            occasion = "festival",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "slight_upward",
            framing = "rule_of_thirds",
            lightingType = "stage_light",
            lightingTip = "Strong directional light from stage-left emphasizes the mudra and facial expression.",
            steps = listOf(
                "Enter the aramandi (half-sit) position — knees bent and turned out.",
                "Extend one arm in a mudra position at shoulder height.",
                "Hold the other arm in a complementary gesture at waist level.",
                "Turn face toward the extended arm with expressive eyes (abhinaya).",
                "Freeze at the peak of the movement — this is the decisive moment to capture."
            ),
            microTips = listOf(
                "The eye expression (abhinaya) carries more emotion than the body — do not neglect it.",
                "Bare feet and traditional jewelry are essential props for authenticity."
            ),
            commonMistakes = listOf(
                "Capturing mid-transition looks blurred — wait for the held position.",
                "Insufficient depth of field blurs the mudra — use f/5.6 or narrower."
            )
        ),

        // 16 — Woman travel backpacking
        CategoryConfig(
            searchQuery = "woman backpacker hiking outdoor adventure portrait",
            displayName = "Adventure Travel Portrait",
            peopleType = listOf("solo_female"),
            outfit = listOf("casual", "western"),
            location = listOf("mountains", "nature", "outdoor"),
            style = listOf("candid", "adventurous"),
            cameraAngle = listOf("three_quarter", "slight_low"),
            complexity = "easy",
            mood = "adventurous",
            genderFocus = "female",
            occasion = "travel",
            cameraDistance = "full_body",
            cameraHeight = "low_angle",
            cameraTilt = "slight_upward",
            framing = "rule_of_thirds",
            lightingType = "natural",
            lightingTip = "Overcast mountain light is naturally diffused — ideal for even exposure on skin and clothing.",
            steps = listOf(
                "Strap on the backpack properly and adjust straps to look natural.",
                "Stand at a trail juncture or scenic overlook.",
                "Turn to face the landscape, with camera behind and to your side.",
                "Look back over your shoulder at the camera with a natural smile.",
                "Take a walking-away shot for a classic adventure travel frame."
            ),
            microTips = listOf(
                "Map, water bottle or hiking pole as props add authenticity to the story.",
                "Landscape in background should be recognizable — do not crop it entirely."
            ),
            commonMistakes = listOf(
                "Cluttered, busy gear ruins the clean aesthetic — pack a tidy bag.",
                "Too close to the camera loses the environment — step back for context."
            )
        ),

        // 17 — Couple beach vacation
        CategoryConfig(
            searchQuery = "couple beach vacation romantic people ocean portrait",
            displayName = "Couple Beach Vacation",
            peopleType = listOf("couple"),
            outfit = listOf("casual", "western"),
            location = listOf("beach", "outdoor"),
            style = listOf("romantic", "candid"),
            cameraAngle = listOf("front", "slight_diagonal"),
            complexity = "easy",
            mood = "joyful",
            genderFocus = "unisex",
            occasion = "travel",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "rule_of_thirds",
            lightingType = "golden_hour",
            lightingTip = "Wet sand at golden hour mirrors the sky — shoot with couple walking toward the camera for reflection.",
            steps = listOf(
                "Walk hand in hand along the water's edge, shoes off.",
                "Stop and face each other — one partner lifts the other slightly.",
                "Both look up and laugh for an unscripted candid moment.",
                "Sit together on the sand with legs toward the ocean.",
                "Shot from behind with ocean horizon: walk away holding hands."
            ),
            microTips = listOf(
                "Wet sand reflections double the visual impact — step closer to the water.",
                "A candid piggyback or spinning moment creates energy and movement."
            ),
            commonMistakes = listOf(
                "Stiff posed smiles look unnatural at the beach — use action to trigger real reactions.",
                "Noon harsh sun creates raccoon-eye shadows — always prefer golden or blue hour."
            )
        ),

        // 18 — Friends party group
        CategoryConfig(
            searchQuery = "friends party celebration group people portrait indoor",
            displayName = "Party Friends Group",
            peopleType = listOf("group", "friends"),
            outfit = listOf("western", "formal", "ethnic_fusion"),
            location = listOf("indoor", "home"),
            style = listOf("fun", "candid"),
            cameraAngle = listOf("slight_low", "front"),
            complexity = "easy",
            mood = "joyful",
            genderFocus = "unisex",
            occasion = "party",
            cameraDistance = "half_body",
            cameraHeight = "slight_low",
            cameraTilt = "straight",
            framing = "wide",
            lightingType = "party_light",
            lightingTip = "Use a bounce flash off the ceiling to avoid harsh direct flash shadows on faces.",
            steps = listOf(
                "Gather the group in a loose semi-circle facing the camera.",
                "Tallest in the back, shorter in front — but stagger heights naturally.",
                "Everyone raises their glasses or links arms for a party feel.",
                "Countdown 3-2-1 — shoot mid-cheer for an energetic frame.",
                "Shoot a candid variation where everyone ignores the camera."
            ),
            microTips = listOf(
                "Colorful drinks or party props add festive detail to the foreground.",
                "Ask guests to squeeze in tight — spacing looks disconnected at parties."
            ),
            commonMistakes = listOf(
                "High flash power causes harsh shadows and red-eye — bounce or diffuse.",
                "Identical expressions in a group look rehearsed — encourage variety."
            )
        ),

        // 19 — Man formal / office portrait
        CategoryConfig(
            searchQuery = "man formal business suit portrait professional",
            displayName = "Formal Business Portrait",
            peopleType = listOf("solo_male"),
            outfit = listOf("formal", "western"),
            location = listOf("indoor", "studio", "office"),
            style = listOf("elegant", "serious"),
            cameraAngle = listOf("front", "slight_diagonal"),
            complexity = "easy",
            mood = "confident",
            genderFocus = "male",
            occasion = null,
            cameraDistance = "half_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = "soft_box",
            lightingTip = "Broad lighting from camera-left with a silver reflector on camera-right gives a clean professional look.",
            steps = listOf(
                "Stand or sit with spine straight and shoulders back.",
                "Button the jacket and ensure the pocket square is neatly folded.",
                "Rest hands on a desk or keep them loosely in front — avoid pockets in formal portraits.",
                "Tilt chin slightly forward and down for a strong, defined jaw.",
                "Look directly at the lens with a neutral-to-slight-smile expression."
            ),
            microTips = listOf(
                "Ensure tie knot is centered and sits at the collar button.",
                "Avoid busy ties for formal headshots — solid or subtle patterns work best."
            ),
            commonMistakes = listOf(
                "Head tilted back creates an intimidating, harsh look.",
                "A forced grin breaks the professional tone — practice a natural soft smile."
            )
        ),

        // 20 — Woman seated indoor aesthetic
        CategoryConfig(
            searchQuery = "woman sitting thoughtful indoor portrait aesthetic",
            displayName = "Seated Indoor Aesthetic",
            peopleType = listOf("solo_female"),
            outfit = listOf("casual", "western", "ethnic_fusion"),
            location = listOf("indoor", "cafe", "home"),
            style = listOf("aesthetic", "soft"),
            cameraAngle = listOf("slight_diagonal", "three_quarter"),
            complexity = "easy",
            mood = "thoughtful",
            genderFocus = "female",
            occasion = null,
            cameraDistance = "half_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "rule_of_thirds",
            lightingType = "window_light",
            lightingTip = "Position subject 90° to a large window — the soft side-light sculpts the face beautifully.",
            steps = listOf(
                "Sit at the edge of a chair or sofa — do not lean all the way back.",
                "Angle the body 30-45° from the camera — not full front-facing.",
                "Rest chin on the back of one hand, elbow on the knee.",
                "Let the other hand fall naturally in your lap.",
                "Look out a window or slightly off-camera for a contemplative feel."
            ),
            microTips = listOf(
                "A book, coffee cup or plant as prop adds lifestyle context.",
                "Dappled window light creates beautiful specular highlights on skin."
            ),
            commonMistakes = listOf(
                "Slouching collapses the torso — sit tall, then relax shoulders only.",
                "Looking straight at the camera from a seated position looks like a passport photo."
            )
        ),

        // 21 — Solo female casual indoor
        CategoryConfig(
            searchQuery = "Indian woman casual indoor portrait natural light",
            displayName = "Solo Casual Indoor",
            peopleType = listOf("solo_female"),
            outfit = listOf("casual", "western"),
            location = listOf("indoor", "home", "cafe"),
            style = listOf("candid", "aesthetic"),
            cameraAngle = listOf("front", "three_quarter"),
            complexity = "easy",
            mood = "relaxed",
            genderFocus = "female",
            occasion = "casual",
            cameraDistance = "half_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "rule_of_thirds",
            lightingType = "window_light",
            lightingTip = "Place the subject next to a window and expose for skin to preserve soft indoor tones.",
            steps = listOf(
                "Sit or stand at a slight angle to the light source.",
                "Keep shoulders relaxed and one hand lightly engaged with a prop.",
                "Shift body weight to one side for a natural silhouette.",
                "Keep chin slightly forward and down for a flattering jawline.",
                "Look either just past the camera or softly into lens."
            ),
            microTips = listOf(
                "Plain indoor backgrounds make casual outfits stand out better.",
                "Small props like a mug or book reduce hand stiffness."
            ),
            commonMistakes = listOf(
                "Standing flat to camera removes depth from the pose.",
                "Overhead room lighting creates unflattering eye shadows."
            )
        ),

        // 22 — Solo female formal indoor
        CategoryConfig(
            searchQuery = "Indian woman formal business portrait indoor office",
            displayName = "Solo Formal Indoor",
            peopleType = listOf("solo_female"),
            outfit = listOf("formal", "western"),
            location = listOf("indoor", "office", "studio"),
            style = listOf("elegant", "professional"),
            cameraAngle = listOf("front", "slight_diagonal"),
            complexity = "easy",
            mood = "confident",
            genderFocus = "female",
            occasion = null,
            cameraDistance = "half_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = "soft_box",
            lightingTip = "Use broad soft light at eye level to keep professional portraits clean and flattering.",
            steps = listOf(
                "Stand tall with shoulders back and chin neutral.",
                "Keep one hand gently at the waist or holding a notebook.",
                "Angle body about 20 degrees from camera for shape.",
                "Maintain a soft smile or confident neutral expression.",
                "Keep elbows relaxed, not pinned tightly to the torso."
            ),
            microTips = listOf(
                "A blazer with clean lines photographs best in indoor professional setups.",
                "Subtle head tilt adds warmth without losing authority."
            ),
            commonMistakes = listOf(
                "Chin raised too high creates an unintentionally dominant look.",
                "Stiff hands or locked elbows make the pose look tense."
            )
        ),

        // 23 — Casual indoor male
        CategoryConfig(
            searchQuery = "man casual indoor portrait natural light lifestyle",
            displayName = "Casual Indoor Male",
            peopleType = listOf("solo_male"),
            outfit = listOf("casual", "western"),
            location = listOf("indoor", "home", "cafe"),
            style = listOf("candid", "aesthetic"),
            cameraAngle = listOf("front", "three_quarter"),
            complexity = "easy",
            mood = "relaxed",
            genderFocus = "male",
            occasion = null,
            cameraDistance = "half_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "rule_of_thirds",
            lightingType = "window_light",
            lightingTip = "Position the subject next to a window with light coming from the side for clean masculine depth.",
            steps = listOf(
                "Stand or sit at a slight angle to the camera.",
                "Rest one arm on a surface or loop a thumb in the waistband.",
                "Shift body weight to one side for natural asymmetry.",
                "Keep chin slightly down for a defined jawline.",
                "Look slightly off-camera at a point at eye height."
            ),
            microTips = listOf(
                "A neutral background keeps the focus on the subject and outfit.",
                "Rolling sleeves up one turn adds a relaxed editorial touch."
            ),
            commonMistakes = listOf(
                "Both hands dangling at sides looks stiff — engage at least one hand.",
                "Overhead room light creates unflattering eye shadows — use a window."
            )
        ),

        // 24 — Casual indoor couple
        CategoryConfig(
            searchQuery = "couple casual indoor portrait home lifestyle photography",
            displayName = "Casual Indoor Couple",
            peopleType = listOf("couple"),
            outfit = listOf("casual", "western"),
            location = listOf("indoor", "home", "cafe"),
            style = listOf("romantic", "candid"),
            cameraAngle = listOf("front", "slight_diagonal"),
            complexity = "easy",
            mood = "warm",
            genderFocus = "unisex",
            occasion = null,
            cameraDistance = "half_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = "window_light",
            lightingTip = "Large window backlighting gives a warm editorial feel without harsh shadows on faces.",
            steps = listOf(
                "Stand close together — hips touching — in front of a window or plain wall.",
                "One partner wraps an arm around the other's shoulder or waist.",
                "Both relax and look at each other rather than the camera.",
                "Capture a candid mid-laugh moment by saying something funny.",
                "Vary with one person looking at the camera, other looking at their partner."
            ),
            microTips = listOf(
                "Matching or complementary casual outfits create visual harmony.",
                "A cozy setting (sofa, kitchen counter) adds lifestyle authenticity."
            ),
            commonMistakes = listOf(
                "Too much gap between partners loses the intimate, casual feel.",
                "Both staring at the camera makes it feel like a formal portrait."
            )
        ),

        // 25 — Casual indoor group
        CategoryConfig(
            searchQuery = "friends group indoor casual portrait lifestyle home",
            displayName = "Casual Indoor Group",
            peopleType = listOf("group", "friends"),
            outfit = listOf("casual", "western"),
            location = listOf("indoor", "home"),
            style = listOf("candid", "fun"),
            cameraAngle = listOf("front", "slight_high"),
            complexity = "easy",
            mood = "joyful",
            genderFocus = "unisex",
            occasion = null,
            cameraDistance = "half_body",
            cameraHeight = "slight_high",
            cameraTilt = "straight",
            framing = "wide",
            lightingType = "window_light",
            lightingTip = "Open curtains wide and position the group facing the window for even, flattering indoor light.",
            steps = listOf(
                "Gather 3–5 friends around a sofa or standing by a wall.",
                "Stagger heights — some sitting, some standing — for visual interest.",
                "Keep arms around each other naturally to tighten the group.",
                "Shoot in burst mode during a candid laugh for natural expressions.",
                "Try a top-down flat-lay variation with everyone lying on the floor looking up."
            ),
            microTips = listOf(
                "A clean, uncluttered background keeps focus on the group.",
                "Consistent casual tones (neutrals, denim) unify the group visually."
            ),
            commonMistakes = listOf(
                "Everyone standing at the same height in a line looks like a class photo.",
                "Dark indoor corners create uneven lighting — move closer to windows."
            )
        ),

        // 26 — Casual beach solo male
        CategoryConfig(
            searchQuery = "man beach casual portrait summer vacation ocean",
            displayName = "Casual Beach Male",
            peopleType = listOf("solo_male"),
            outfit = listOf("casual", "western"),
            location = listOf("beach", "outdoor"),
            style = listOf("candid", "aesthetic"),
            cameraAngle = listOf("three_quarter", "front"),
            complexity = "easy",
            mood = "free",
            genderFocus = "male",
            occasion = "travel",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "rule_of_thirds",
            lightingType = "golden_hour",
            lightingTip = "Shoot at golden hour with the sun behind the subject — warm rim light adds drama on the beach.",
            steps = listOf(
                "Stand at the water's edge where the sand is firm and wet.",
                "Angle body 30–45° from the camera toward the water.",
                "Hands in pockets or one hand shielding the eyes, looking toward the horizon.",
                "Let the wind move hair and clothing naturally — do not over-style.",
                "Walk toward the camera for a dynamic mid-stride variation."
            ),
            microTips = listOf(
                "Shoes off for a relaxed beach feel — bare feet on wet sand photograph well.",
                "A wide-brim hat or sunglasses adds a travel lifestyle prop."
            ),
            commonMistakes = listOf(
                "Squinting toward the sun — position so sun is behind or to the side.",
                "Dry powdery sand looks flat — stand near the shoreline for texture and reflections."
            )
        ),

        // 27 — Casual beach group
        CategoryConfig(
            searchQuery = "friends group beach casual portrait vacation fun",
            displayName = "Casual Beach Group",
            peopleType = listOf("group", "friends"),
            outfit = listOf("casual", "western"),
            location = listOf("beach", "outdoor"),
            style = listOf("fun", "candid"),
            cameraAngle = listOf("front", "slight_low"),
            complexity = "easy",
            mood = "joyful",
            genderFocus = "unisex",
            occasion = "travel",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "wide",
            lightingType = "golden_hour",
            lightingTip = "Golden hour backlight silhouettes the group and creates a warm, vacation-mood glow.",
            steps = listOf(
                "Line the group at the water's edge, everyone facing the camera.",
                "Stagger positions — some closer to water, some back — for depth.",
                "Jump together on countdown for an energetic group shot.",
                "Walk toward the camera in a loose line for a candid approach.",
                "Shoot from slightly low so the ocean horizon frames the group from behind."
            ),
            microTips = listOf(
                "Uncoordinated movements and genuine laughter always beat a stiff pose.",
                "Burst mode during a wave splash creates fun, unexpected moments."
            ),
            commonMistakes = listOf(
                "Equal spacing in a row looks too formal for a casual beach group.",
                "Midday sun causes squinting — prefer morning or late afternoon."
            )
        ),

        // 28 — Casual nature solo male
        CategoryConfig(
            searchQuery = "man hiking nature outdoor casual portrait adventure",
            displayName = "Casual Nature Male",
            peopleType = listOf("solo_male"),
            outfit = listOf("casual", "western"),
            location = listOf("nature", "outdoor", "mountains"),
            style = listOf("candid", "adventurous"),
            cameraAngle = listOf("three_quarter", "slight_low"),
            complexity = "easy",
            mood = "adventurous",
            genderFocus = "male",
            occasion = "travel",
            cameraDistance = "full_body",
            cameraHeight = "low_angle",
            cameraTilt = "slight_upward",
            framing = "rule_of_thirds",
            lightingType = "natural",
            lightingTip = "Overcast light in forests and mountains provides natural diffusion — no reflector needed.",
            steps = listOf(
                "Stand at a trail marker, viewpoint or rock overlooking the landscape.",
                "One foot on a rock or log for a grounded, adventurous stance.",
                "Arms loosely crossed or hands on hips — not at sides.",
                "Look toward the horizon or distant peak, not the camera.",
                "Shoot from a low angle to exaggerate height against the sky."
            ),
            microTips = listOf(
                "Bright-colored jacket or backpack stands out against muted nature tones.",
                "Mid-stride walking shots between trees create natural motion and story."
            ),
            commonMistakes = listOf(
                "Standing stiffly in a vast landscape makes the subject look small and unengaged.",
                "Facing directly into harsh sun causes squinting — position with sun behind."
            )
        ),

        // 29 — Casual nature group
        CategoryConfig(
            searchQuery = "friends group hiking outdoor nature casual portrait trail",
            displayName = "Casual Nature Group",
            peopleType = listOf("group", "friends"),
            outfit = listOf("casual", "western"),
            location = listOf("nature", "outdoor", "mountains"),
            style = listOf("candid", "fun"),
            cameraAngle = listOf("front", "slight_low"),
            complexity = "easy",
            mood = "adventurous",
            genderFocus = "unisex",
            occasion = "travel",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "wide",
            lightingType = "natural",
            lightingTip = "Even open-sky light in nature eliminates shadows — ideal for group shots without complex lighting setup.",
            steps = listOf(
                "Find a scenic spot — cliff edge, meadow or forest path.",
                "Arrange the group at different distances from the camera for depth layers.",
                "Use a natural element (log, rock) to vary heights in the group.",
                "Candid walking shots away from camera on a trail look organic.",
                "Have everyone point toward a distant landmark for a fun directional group pose."
            ),
            microTips = listOf(
                "Matching neutral outdoor tones (greens, khakis) unify the group naturally.",
                "An action shot — throwing leaves or running — captures the adventure energy."
            ),
            commonMistakes = listOf(
                "Squishing everyone into a tight row loses the depth of the nature backdrop.",
                "Everyone wearing bright clashing colors distracts from the landscape."
            )
        ),

        // 30 — Casual urban solo female
        CategoryConfig(
            searchQuery = "woman casual urban street city portrait fashion outdoor",
            displayName = "Casual Urban Female",
            peopleType = listOf("solo_female"),
            outfit = listOf("casual", "western"),
            location = listOf("urban", "outdoor", "street"),
            style = listOf("bold", "candid", "aesthetic"),
            cameraAngle = listOf("three_quarter", "front"),
            complexity = "easy",
            mood = "confident",
            genderFocus = "female",
            occasion = null,
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "slight_tilt",
            framing = "rule_of_thirds",
            lightingType = "natural",
            lightingTip = "Building shade creates even light on urban streets — position subject just inside a shadow line.",
            steps = listOf(
                "Find a textured wall, mural or street-art background.",
                "Stand 60–80 cm from the background to separate yourself with bokeh.",
                "Angle your body 45° to the camera, face turned front.",
                "One hand on hip, elbow pointed outward, chin slightly down.",
                "Walk toward the camera between parked cars or along a wide pavement."
            ),
            microTips = listOf(
                "A contrasting-color outfit against a neutral urban wall makes the subject pop.",
                "Low angle from the pavement looking up exaggerates the urban skyline behind."
            ),
            commonMistakes = listOf(
                "Standing parallel to a flat wall removes all depth from the composition.",
                "Cluttered signage or bins in the background compete with the subject."
            )
        ),

        // 31 — Urban couple
        CategoryConfig(
            searchQuery = "couple urban city street portrait fashion outdoor",
            displayName = "Urban Couple Portrait",
            peopleType = listOf("couple"),
            outfit = listOf("casual", "western", "ethnic_fusion"),
            location = listOf("urban", "outdoor", "street"),
            style = listOf("romantic", "bold"),
            cameraAngle = listOf("front", "slight_diagonal"),
            complexity = "easy",
            mood = "romantic",
            genderFocus = "unisex",
            occasion = null,
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "rule_of_thirds",
            lightingType = "natural",
            lightingTip = "An alley or narrow street with buildings on both sides creates natural soft directional light.",
            steps = listOf(
                "Walk together along a wide pavement — shoot mid-stride from ahead.",
                "Stop and face each other with the city visible behind.",
                "One partner leans against a wall; the other leans in close.",
                "Hold hands and look away from the camera, using the street as a leading line.",
                "Coordinate a 'looking back over the shoulder' shot walking away."
            ),
            microTips = listOf(
                "Street reflections after rain add mood and depth to urban couple shots.",
                "Neon signs or lit storefronts at dusk create ambient background light."
            ),
            commonMistakes = listOf(
                "Stiff upright posture removes the casual urban energy — lean or move.",
                "Busy traffic in the background is distracting — use slow shutter or wide aperture to blur it."
            )
        ),

        // 32 — Urban group (targeted for location accuracy)
        CategoryConfig(
            searchQuery = "friends group urban city street outdoor portrait building",
            displayName = "Urban Group Portrait",
            peopleType = listOf("group", "friends"),
            outfit = listOf("casual", "western"),
            location = listOf("urban", "outdoor", "street"),
            style = listOf("candid", "bold"),
            cameraAngle = listOf("front", "slight_low"),
            complexity = "easy",
            mood = "joyful",
            genderFocus = "unisex",
            occasion = null,
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "wide",
            lightingType = "natural",
            lightingTip = "Shoot facing down a wide city street so the architecture creates natural leading lines behind the group.",
            steps = listOf(
                "Position the group at the center of a recognizable urban backdrop.",
                "Stagger horizontally — tallest at back, fill forward in height order.",
                "Arms around each other to keep the group tight visually.",
                "Ask everyone to look at a single point 1m above the lens simultaneously.",
                "Shoot a candid mid-walk version along a wide pavement for energy."
            ),
            microTips = listOf(
                "Buildings on both sides frame the group naturally and establish the urban context.",
                "Early morning or blue hour gives atmospheric city light without crowds."
            ),
            commonMistakes = listOf(
                "Non-urban backgrounds (parks, fields) slip in when urban framing is loose — confirm buildings are visible.",
                "Group spread too wide loses the connection and makes the city background feel empty."
            )
        ),

        // 33 — Studio couple
        CategoryConfig(
            searchQuery = "couple studio portrait photography professional romantic",
            displayName = "Studio Couple Portrait",
            peopleType = listOf("couple"),
            outfit = listOf("western", "formal", "ethnic_fusion"),
            location = listOf("studio"),
            style = listOf("romantic", "elegant"),
            cameraAngle = listOf("front", "three_quarter"),
            complexity = "medium",
            mood = "romantic",
            genderFocus = "unisex",
            occasion = null,
            cameraDistance = "half_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "center",
            lightingType = "soft_box",
            lightingTip = "Two softboxes at 45° on each side eliminate shadows between the couple and create even wrap-around light.",
            steps = listOf(
                "Position couple facing each other at a 45° angle to the camera.",
                "One partner holds the other's face gently, foreheads touching.",
                "Both close eyes; open on count of three for a soft expression.",
                "One partner stands slightly behind with arms around the other from the back.",
                "Use a variety of expressions — laughing, serious, tender — for range."
            ),
            microTips = listOf(
                "A clean seamless paper backdrop keeps focus entirely on the couple.",
                "Height difference looks great — shorter partner slightly in front."
            ),
            commonMistakes = listOf(
                "Even lighting from both sides can look flat — add hair light for depth.",
                "Both looking at the camera feels like a formal portrait — at least one look at each other."
            )
        ),

        // 34 — Studio group
        CategoryConfig(
            searchQuery = "group family studio portrait photography professional",
            displayName = "Studio Group Portrait",
            peopleType = listOf("group", "family"),
            outfit = listOf("western", "formal", "ethnic_fusion"),
            location = listOf("studio", "indoor"),
            style = listOf("elegant", "traditional"),
            cameraAngle = listOf("front"),
            complexity = "medium",
            mood = "warm",
            genderFocus = "unisex",
            occasion = null,
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "wide",
            lightingType = "soft_box",
            lightingTip = "Use three-point lighting — key, fill, and hair light — to ensure every face in the group is evenly lit.",
            steps = listOf(
                "Build a triangle composition — one person seated centrally, rest standing.",
                "Seat shorter members at front on a stool, taller at back.",
                "Keep everyone within a 60° cone of the main light for even exposure.",
                "Shoot from slightly elevated position to include all faces.",
                "Shoot a candid relaxed version between formal takes for natural expressions."
            ),
            microTips = listOf(
                "Coordinate outfit colors to a two-color palette for visual cohesion.",
                "A studio chair or posing stool for seated members adds compositional variety."
            ),
            commonMistakes = listOf(
                "Uneven spacing creates a gap that divides the group visually.",
                "One person slightly out of focus due to depth — use f/8 or smaller."
            )
        ),

        // 35 — Wedding stage group
        CategoryConfig(
            searchQuery = "Indian wedding group family celebration stage traditional",
            displayName = "Wedding Stage Group",
            peopleType = listOf("group", "family"),
            outfit = listOf("saree", "lehenga", "sherwani", "kurta", "ethnic_fusion"),
            location = listOf("wedding_stage", "indoor"),
            style = listOf("traditional", "elegant"),
            cameraAngle = listOf("front", "slight_diagonal"),
            complexity = "medium",
            mood = "warm",
            genderFocus = "unisex",
            occasion = "wedding",
            cameraDistance = "full_body",
            cameraHeight = "eye_level",
            cameraTilt = "straight",
            framing = "wide",
            lightingType = "soft_box",
            lightingTip = "Use stage uplighting plus a large softbox camera-front to balance the colorful stage backdrop lights.",
            steps = listOf(
                "Seat the couple centrally on the wedding stage sofa/throne.",
                "Immediate family stands behind them on the stage.",
                "Extended family fans out on both sides, staggering heights.",
                "All coordinate their look toward the camera on a count of three.",
                "Shoot a candid variation with everyone cheering or throwing petals."
            ),
            microTips = listOf(
                "Include the decorated stage backdrop prominently — it is part of the story.",
                "Coordinate the count in one language everyone understands for synchronized expressions."
            ),
            commonMistakes = listOf(
                "Stage lights can overexpose the backdrop — expose for faces and let backdrop clip slightly.",
                "Too many rows makes the back row invisible — limit to 3 rows maximum."
            )
        )
    )
}
