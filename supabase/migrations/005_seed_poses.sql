-- =============================================================
-- Migration 005: Initial seed poses (20 poses)
-- Covers all category dimensions so filters return results on
-- first launch, before the ingest pipeline has run.
-- =============================================================

insert into poses (
    name, image_url,
    source, source_photo_id, source_photographer, source_license,
    is_auto_ingested,
    people_type, outfit, location, style, camera_angle,
    complexity, mood, gender_focus, occasion,
    steps, micro_tips, common_mistakes,
    camera_distance, camera_height, camera_tilt, framing, lighting_type, lighting_tip,
    views_count, saves_count, usage_count, trending_score
) values

-- ---- 1. Classic Saree Drape ----------------------------------
(
    'Classic Saree Drape',
    'https://images.pexels.com/photos/1375736/pexels-photo-1375736.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_001', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female'], ARRAY['saree'], ARRAY['indoor', 'studio'], ARRAY['elegant', 'traditional'], ARRAY['front'],
    'easy', 'confident', 'female', 'wedding',
    ARRAY['Stand tall with feet hip-width apart', 'Drape the pallu over your left shoulder', 'Place your right hand on your waist', 'Tilt your chin slightly upward', 'Relax your left arm naturally'],
    ARRAY['Keep your back straight — it elevates the drape immediately', 'Let the pallu flow naturally, do not pin it too tightly'],
    ARRAY['Hunching the shoulders ruins the drape silhouette', 'Holding the pallu too rigidly looks stiff'],
    'full_body', 'slightly_low', 'straight', 'center', 'soft_light', 'Use a white reflector on the left to fill shadows on the saree folds.',
    120, 45, 30, 66.0
),

-- ---- 2. Candid Garden Walk -----------------------------------
(
    'Candid Garden Walk',
    'https://images.pexels.com/photos/1036627/pexels-photo-1036627.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_002', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female'], ARRAY['western', 'casual'], ARRAY['outdoor', 'nature'], ARRAY['candid', 'aesthetic'], ARRAY['walking', 'side'],
    'easy', 'playful', 'female', 'casual',
    ARRAY['Walk slowly in a straight line away from the camera', 'Look back over your shoulder naturally', 'Let your arms swing gently as you walk', 'Smile softly as you turn'],
    ARRAY['Real movement produces more natural photos than posed walking', 'Ask photographer to shoot in burst mode'],
    ARRAY['Looking directly at camera breaks the candid feel', 'Walking too fast blurs the shot'],
    'full_body', 'eye_level', 'slight_tilt', 'rule_of_thirds', 'natural_light', 'Shoot during golden hour for warm tones in the greenery.',
    95, 38, 22, 52.0
),

-- ---- 3. Romantic Wedding Couple Gaze -------------------------
(
    'Romantic Wedding Couple Gaze',
    'https://images.pexels.com/photos/1024993/pexels-photo-1024993.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_003', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['couple'], ARRAY['lehenga', 'kurta'], ARRAY['wedding_stage', 'indoor'], ARRAY['romantic', 'traditional'], ARRAY['front', 'side'],
    'medium', 'soft', 'unisex', 'wedding',
    ARRAY['Stand facing each other 30cm apart', 'Groom places hand on bride''s waist', 'Both look into each other''s eyes', 'Bride rests hand gently on groom''s chest', 'Both relax shoulders and breathe normally'],
    ARRAY['Natural touch is everything — too much tension in hands shows', 'Whisper something to make the smile genuine'],
    ARRAY['Both looking at the camera breaks the intimate feel', 'Gripping too hard makes hands look tense'],
    'medium', 'eye_level', 'straight', 'center', 'soft_light', 'Position a large softbox at 45° to wrap light evenly across both faces.',
    210, 88, 55, 122.5
),

-- ---- 4. Bold Urban Street ------------------------------------ 
(
    'Bold Urban Street',
    'https://images.pexels.com/photos/2379005/pexels-photo-2379005.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_004', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_male'], ARRAY['western', 'casual'], ARRAY['urban'], ARRAY['bold', 'candid'], ARRAY['front'],
    'easy', 'confident', 'male', 'casual',
    ARRAY['Stand with feet shoulder-width apart', 'Cross arms loosely across chest', 'Lean slightly against a wall or post', 'Look away from the camera at 30°', 'Jaw relaxed, slight smize'],
    ARRAY['Slight lean removes the "passport photo" stiffness', 'One foot forward creates a natural pose triangle'],
    ARRAY['Arms crossed too tightly looks defensive', 'Direct camera stare without engagement looks blank'],
    'medium', 'slightly_low', 'straight', 'rule_of_thirds', 'natural_light', 'Overcast sky creates even, flattering light for urban shots.',
    80, 20, 15, 42.0
),

-- ---- 5. Festival Lehenga Twirl -------------------------------
(
    'Festival Lehenga Twirl',
    'https://images.pexels.com/photos/3014856/pexels-photo-3014856.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_005', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female'], ARRAY['lehenga', 'ethnic_fusion'], ARRAY['outdoor', 'nature'], ARRAY['fun', 'bold', 'aesthetic'], ARRAY['front', 'side'],
    'medium', 'playful', 'female', 'festival',
    ARRAY['Start with arms fully extended', 'Spin slowly while photographer shoots in burst mode', 'Keep head slightly tilted back and smile wide', 'Let the skirt fan out naturally'],
    ARRAY['Spin at medium speed — too fast blurs everything, too slow looks stiff', 'Shoot at 1/500s or faster to freeze the skirt flare'],
    ARRAY['Not enough spin momentum makes skirt look flat', 'Looking down instead of forward'],
    'full_body', 'slightly_low', 'slight_tilt', 'center', 'natural_light', 'Bright even daylight works best to capture skirt fabric details.',
    180, 70, 45, 103.5
),

-- ---- 6. Soft Portrait Over Shoulder --------------------------
(
    'Soft Portrait Over Shoulder',
    'https://images.pexels.com/photos/1130626/pexels-photo-1130626.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_006', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female'], ARRAY['saree', 'ethnic_fusion'], ARRAY['outdoor', 'nature'], ARRAY['elegant', 'aesthetic'], ARRAY['back', 'over_shoulder'],
    'easy', 'soft', 'female', 'casual',
    ARRAY['Stand with your back to the camera', 'Turn your head 45° over your right shoulder', 'Drop your left shoulder slightly', 'Hold your pallu or dupatta to one side', 'Let eyes be soft and slightly unfocused'],
    ARRAY['The over-shoulder look works best with a long background depth', 'Hair loose or in a side braid adds to the softness'],
    ARRAY['Twisting too much — only head turns, not the whole torso', 'Tensing the neck makes it look unnatural'],
    'medium', 'eye_level', 'slight_tilt', 'rule_of_thirds', 'backlight', 'Position subject with sun behind them for a glowing halo rim light effect.',
    150, 60, 35, 87.0
),

-- ---- 7. Family Portrait Seated -------------------------------
(
    'Family Portrait Seated',
    'https://images.pexels.com/photos/1648387/pexels-photo-1648387.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_007', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['family'], ARRAY['ethnic_fusion', 'formal'], ARRAY['indoor', 'studio'], ARRAY['traditional', 'elegant'], ARRAY['front'],
    'medium', 'serious', 'unisex', 'festival',
    ARRAY['Seat elders in the center on chairs', 'Adults stand directly behind chairs', 'Children sit on floor in the front row', 'All lean slightly inward toward center', 'Synchronise expressions before shooting'],
    ARRAY['Height variation creates visual interest — avoid everyone at the same level', 'Ask everyone to look at a single point above the lens'],
    ARRAY['Gaps between family members make the group look disconnected', 'One person looking away ruins the whole frame'],
    'full_body', 'slightly_high', 'straight', 'center', 'soft_light', 'Two large softboxes at 45° on each side eliminates harsh shadows in group shots.',
    90, 25, 18, 48.5
),

-- ---- 8. Travel Wanderlust Silhouette -------------------------
(
    'Travel Wanderlust Silhouette',
    'https://images.pexels.com/photos/2325446/pexels-photo-2325446.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_008', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female', 'solo_male'], ARRAY['western', 'casual'], ARRAY['outdoor', 'nature', 'beach'], ARRAY['bold', 'aesthetic'], ARRAY['side', 'back'],
    'easy', 'confident', 'unisex', 'travel',
    ARRAY['Position yourself against a bright open sky or sunset', 'Stand with one hand on hip, other extended', 'Look toward the horizon, never at camera', 'Keep silhouette clean — avoid arms crossing body'],
    ARRAY['This works best 10–30 minutes after sunset', 'Expose for the sky, not the subject, to get true silhouette'],
    ARRAY['Silhouette with cluttered background does not read cleanly', 'Standing straight with arms at sides looks like a stick figure'],
    'full_body', 'eye_level', 'straight', 'rule_of_thirds', 'backlight', 'Expose for sky brightness (-1.5 EV) to create a strong dark silhouette.',
    135, 52, 28, 78.0
),

-- ---- 9. Friends Candid Laugh ---------------------------------
(
    'Friends Candid Laugh',
    'https://images.pexels.com/photos/1516680/pexels-photo-1516680.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_009', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['friends'], ARRAY['casual', 'western'], ARRAY['outdoor', 'urban'], ARRAY['candid', 'fun'], ARRAY['front', 'side'],
    'easy', 'playful', 'unisex', 'casual',
    ARRAY['Group of 3-4 friends stand close together', 'One person says something funny on photographer''s cue', 'Photographer shoots in burst mode during the laugh', 'Select the frame with most natural expressions'],
    ARRAY['Staged laughs look forced — real reaction is always better', 'Have the group look at each other, not at the camera'],
    ARRAY['Waiting too long after the cue — the natural laugh has passed', 'Spacing too far apart makes it look like a lineup'],
    'medium', 'eye_level', 'straight', 'center', 'natural_light', 'Soft overcast light or open shade prevents squinting in group candids.',
    100, 30, 20, 55.0
),

-- ---- 10. Kurta Formal Standing --------------------------------
(
    'Kurta Formal Standing',
    'https://images.pexels.com/photos/3771836/pexels-photo-3771836.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_010', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_male'], ARRAY['kurta', 'ethnic_fusion'], ARRAY['indoor', 'studio'], ARRAY['elegant', 'traditional'], ARRAY['front', 'side'],
    'easy', 'confident', 'male', 'festival',
    ARRAY['Stand with feet together or slight V-stance', 'Button up kurta neatly and adjust collar', 'One hand in pocket, other relaxed at side', 'Look directly into camera with a slight smile', 'Chin slightly forward and down to define jawline'],
    ARRAY['Slight chin-forward prevents double chin in frame', 'Button placket center to camera creates clean symmetry'],
    ARRAY['Slouching breaks the kurta silhouette completely', 'Both hands in pockets looks overly casual for ethnic wear'],
    'medium', 'eye_level', 'straight', 'center', 'soft_light', 'Single key light at 45° with fill card creates clean, portrait-studio results.',
    70, 18, 12, 38.0
),

-- ---- 11. Saree Sitting on Steps ------------------------------
(
    'Saree Sitting on Steps',
    'https://images.pexels.com/photos/1082072/pexels-photo-1082072.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_011', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female'], ARRAY['saree'], ARRAY['outdoor', 'urban'], ARRAY['elegant', 'aesthetic'], ARRAY['front', 'side', 'sitting'],
    'easy', 'soft', 'female', 'wedding',
    ARRAY['Sit sideways on steps with legs together', 'Drape the pallu to fall naturally down the steps', 'Rest one elbow on your knee', 'Tilt head slightly and look toward natural light source', 'Hair open or in a loose bun'],
    ARRAY['Steps as leading lines naturally guide eye to subject', 'Pallu spread across steps adds visual interest and depth'],
    ARRAY['Sitting straight on facing steps looks too formal', 'Bunching the saree under you creates unflattering bulk'],
    'full_body', 'slightly_high', 'slight_tilt', 'rule_of_thirds', 'natural_light', 'Shoot from slightly above to elongate posture and show step context.',
    160, 65, 40, 93.5
),

-- ---- 12. Couple Walking Back ---------------------------------
(
    'Couple Walking Back',
    'https://images.pexels.com/photos/1250452/pexels-photo-1250452.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_012', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['couple'], ARRAY['western', 'casual'], ARRAY['outdoor', 'nature', 'urban'], ARRAY['romantic', 'candid'], ARRAY['back', 'walking'],
    'easy', 'soft', 'unisex', 'casual',
    ARRAY['Couple walks away from camera hand in hand', 'Walk at natural pace on a path or road', 'Slight lean toward each other while walking', 'Photographer follows from behind shooting in burst mode'],
    ARRAY['Works best with long path or road as a leading line', 'The slight lean is key — absence of it looks like strangers walking'],
    ARRAY['Looking back at camera defeats the intimacy', 'Walking too fast blurs the connection between them'],
    'full_body', 'eye_level', 'straight', 'center', 'backlight', 'Shoot into the setting sun for romantic golden rim lighting from behind.',
    175, 72, 48, 104.0
),

-- ---- 13. Beach Feet in Water ---------------------------------
(
    'Beach Feet in Water',
    'https://images.pexels.com/photos/1022923/pexels-photo-1022923.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_013', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female', 'couple', 'friends'], ARRAY['casual', 'western'], ARRAY['beach', 'outdoor'], ARRAY['candid', 'fun', 'aesthetic'], ARRAY['sitting'],
    'easy', 'playful', 'unisex', 'travel',
    ARRAY['Stand or sit at the water''s edge', 'Let waves wash over feet naturally', 'Look down at water or toward horizon', 'Wait for a wave to capture the splash moment'],
    ARRAY['Shooting from a low angle exaggerates the water depth', 'Golden hour adds orange tones to water — stunning effect'],
    ARRAY['Timing missed — no wave in frame makes it just sand', 'Feet too far from water — no interaction with waves'],
    'close', 'slightly_low', 'straight', 'rule_of_thirds', 'natural_light', 'Low angle close to water surface with wide aperture creates dreamy bokeh.',
    115, 45, 25, 64.0
),

-- ---- 14. Ethnic Fusion Street Portrait -----------------------
(
    'Ethnic Fusion Street Portrait',
    'https://images.pexels.com/photos/2119706/pexels-photo-2119706.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_014', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female'], ARRAY['ethnic_fusion'], ARRAY['urban'], ARRAY['bold', 'aesthetic', 'candid'], ARRAY['front', 'side'],
    'medium', 'confident', 'female', 'party',
    ARRAY['Find a textured wall or door as background', 'Stand 60cm from background to create separation', 'One hand on wall, other on hip', 'Look directly at camera with strong expression', 'Body at 45° to camera, face turned front'],
    ARRAY['45° body angle slims the silhouette significantly', 'Textured backgrounds should be out of focus — open up aperture'],
    ARRAY['Standing parallel to wall looks flat', 'Expression too intense — usually one notch softer is better'],
    'medium', 'eye_level', 'slight_tilt', 'rule_of_thirds', 'natural_light', 'Shade from a building creates beautiful even light without harsh shadows.',
    88, 32, 19, 49.5
),

-- ---- 15. Bridal Close-Up Portrait ----------------------------
(
    'Bridal Close-Up Portrait',
    'https://images.pexels.com/photos/1408516/pexels-photo-1408516.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_015', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female'], ARRAY['lehenga', 'saree'], ARRAY['indoor', 'studio', 'wedding_stage'], ARRAY['elegant', 'traditional'], ARRAY['front'],
    'easy', 'soft', 'female', 'wedding',
    ARRAY['Tilt head slightly to one side', 'Eyes looking softly at camera or slightly off-axis', 'Chin slightly forward and down', 'Hands framing face or holding dupatta near cheek', 'Soft natural smile — not a full grin'],
    ARRAY['Eyes are the most important element — ensure sharp focus on them', 'Jewelry should be visible but not dominate the composition'],
    ARRAY['Full toothy smile can look out of place in bridal shots', 'Over-retouched skin removes the natural texture and glow'],
    'close', 'eye_level', 'slight_tilt', 'center', 'soft_light', 'Beauty dish or ring light at eye level creates beautiful catchlights in bridal portraits.',
    225, 95, 60, 134.5
),

-- ---- 16. Playful Friends Jump --------------------------------
(
    'Playful Friends Jump',
    'https://images.pexels.com/photos/1741231/pexels-photo-1741231.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_016', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['friends', 'group'], ARRAY['casual', 'western'], ARRAY['outdoor', 'beach', 'nature'], ARRAY['fun', 'candid'], ARRAY['front'],
    'medium', 'playful', 'unisex', 'party',
    ARRAY['Group of 3-6 friends stand in a row', 'Countdown from 3 and everyone jumps simultaneously', 'Arms can be up, out, or doing different things', 'Shoot at 1/1000s or faster to freeze the jump'],
    ARRAY['Uncoordinated jumps actually look more fun than synchronized ones', 'Shoot at least 10 takes — someone is always mid-blink'],
    ARRAY['Low jump height makes it look like barely hopping', 'Group not synchronized makes the shot hard to time'],
    'full_body', 'slightly_low', 'straight', 'center', 'natural_light', 'Slightly low angle exaggerates jump height and adds energy to the frame.',
    145, 55, 35, 84.5
),

-- ---- 17. Sitting on Floor Casual Vibes -----------------------
(
    'Sitting on Floor Casual Vibes',
    'https://images.pexels.com/photos/1391580/pexels-photo-1391580.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_017', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female', 'solo_male'], ARRAY['casual', 'western'], ARRAY['indoor'], ARRAY['candid', 'aesthetic'], ARRAY['sitting', 'side'],
    'easy', 'soft', 'unisex', 'casual',
    ARRAY['Sit on floor with legs folded to one side', 'Lean slightly on one hand placed behind you', 'Other hand rests on knee or holds a prop', 'Look toward a light source — window light works perfectly', 'Relaxed shoulders, no tension'],
    ARRAY['The seated lean creates a relaxed diagonal line through the frame', 'Window on camera left with reflector on right is the classic setup'],
    ARRAY['Sitting fully upright looks too formal for casual shots', 'Both hands on floor makes it look like falling'],
    'full_body', 'slightly_high', 'straight', 'rule_of_thirds', 'natural_light', 'Window light at 90° to subject creates beautiful Rembrandt-style short lighting.',
    105, 42, 24, 60.5
),

-- ---- 18. Groom Solo Sherwani --------------------------------
(
    'Groom Solo Sherwani',
    'https://images.pexels.com/photos/2701569/pexels-photo-2701569.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_018', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_male'], ARRAY['kurta', 'formal'], ARRAY['wedding_stage', 'indoor'], ARRAY['elegant', 'traditional', 'bold'], ARRAY['front', 'side'],
    'easy', 'serious', 'male', 'wedding',
    ARRAY['Stand with feet at 45° — one foot slightly forward', 'Adjust sherwani buttons and straighten turban', 'Hands clasped in front at waist level', 'Chin level with ground, look slightly above lens', 'Strong composed expression'],
    ARRAY['Slightly raised chin gives authority without arrogance', 'Subtle asymmetry — one shoulder slightly lower — breaks stiffness'],
    ARRAY['Hands stiffly at sides looks unnatural for groom portraits', 'Head tilted too much loses the commanding feel'],
    'medium', 'eye_level', 'straight', 'center', 'soft_light', 'Classic two-light butterfly setup emphasises facial structure in groom portraits.',
    130, 50, 32, 75.0
),

-- ---- 19. Travel Landscape Human Element ----------------------
(
    'Travel Landscape Human Element',
    'https://images.pexels.com/photos/1761279/pexels-photo-1761279.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_019', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female', 'solo_male'], ARRAY['casual', 'western'], ARRAY['nature', 'outdoor', 'beach'], ARRAY['aesthetic', 'candid'], ARRAY['back', 'side'],
    'easy', 'soft', 'unisex', 'travel',
    ARRAY['Stand at the edge of landscape feature (cliff, hilltop, beach)', 'Face away from camera toward the view', 'Arms open wide or one hand shading eyes', 'Stand at rule-of-thirds intersection', 'Allow scale contrast with the landscape'],
    ARRAY['The small human in a vast landscape creates emotional depth', 'Brightly colored clothing stands out against natural backgrounds'],
    ARRAY['Centering the person removes landscape context', 'Subject too close makes it a portrait, not a landscape story'],
    'full_body', 'eye_level', 'straight', 'rule_of_thirds', 'natural_light', 'Shoot with landscape exposed correctly — subject will be slightly silhouetted which adds drama.',
    195, 80, 50, 114.0
),

-- ---- 20. Party Glam Night Portrait ---------------------------
(
    'Party Glam Night Portrait',
    'https://images.pexels.com/photos/1587927/pexels-photo-1587927.jpeg?auto=compress&cs=tinysrgb&w=800',
    'manual', 'seed_020', 'PoseCoach Team', 'CC0',
    false,
    ARRAY['solo_female'], ARRAY['western', 'formal'], ARRAY['indoor', 'urban'], ARRAY['bold', 'fun', 'aesthetic'], ARRAY['front', 'side'],
    'medium', 'confident', 'female', 'party',
    ARRAY['Stand with weight shifted to one hip', 'Shoulders back, chest slightly forward', 'One hand on hip, chin slightly down', 'Strong confident expression toward camera', 'Use bokeh party lights as background'],
    ARRAY['Weight shift to one hip creates the classic fashion "S-curve"', 'Bokeh lights in background add professional polish with no effort'],
    ARRAY['Equal weight on both feet looks like a statue', 'Over-posing the hands looks try-hard — keep them relaxed'],
    'medium', 'eye_level', 'slight_tilt', 'rule_of_thirds', 'soft_light', 'Single strobe at 45° rear with party ambient provides both pop and atmosphere.',
    165, 68, 42, 97.5
);

-- Update trending scores to reflect initial seeds
select recalculate_trending_scores();
