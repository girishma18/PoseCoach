# PoseCoach (Android MVP)

Offline Android-first MVP for AI pose recommendation and guided photo capture.

## Stack
- Kotlin + Jetpack Compose
- MVVM + Repository
- Room (SQLite)
- CameraX
- MediaPipe Pose Landmarker (LIVE_STREAM wrapper)
- Coroutines + Flow
- TextToSpeech

## Implemented Features
- Pose categories and pose library from local JSON assets.
- Pose detail page with quick tips and camera launch.
- Camera coach screen with live score UI, correction hints, voice toggle, and auto-capture toggle.
- Rule-based feedback and smoothing/stability pose scoring engine.
- Local Room persistence for templates, sessions, favorites, and photo metadata.
- Navigation Compose setup for Home, Categories, Pose List, Pose Detail, Camera Coach, History, Favorites.

## Project Structure
- app/src/main/java/com/posecoach/data/local
- app/src/main/java/com/posecoach/data/repository
- app/src/main/java/com/posecoach/domain/model
- app/src/main/java/com/posecoach/domain/usecase
- app/src/main/java/com/posecoach/pose
- app/src/main/java/com/posecoach/camera
- app/src/main/java/com/posecoach/ui/screens
- app/src/main/java/com/posecoach/ui/components
- app/src/main/java/com/posecoach/voice
- app/src/main/java/com/posecoach/utils
- app/src/main/assets/poses

## Seed Data
- JSON schema: app/src/main/assets/poses/pose_schema.json
- Pose templates: app/src/main/assets/poses/pose_templates.json

## Next Integration Steps
1. Add the MediaPipe model file `pose_landmarker_lite.task` into app/src/main/assets.
2. Feed CameraX image analysis frames into `MediaPipePoseDetector` and call `CameraCoachViewModel.onLiveLandmarks(...)`.
3. Wire real image capture and persist `CapturedPhotoEntity` rows for successful captures.
4. Add runtime camera permission handling and polished design system.

---

## Test Instructions

### Prerequisites

| Requirement | Detail |
|---|---|
| Android device or emulator | API 26+ (Oreo), physical device preferred for camera tests |
| Android Studio | Hedgehog or newer |
| Build | Run `./gradlew assembleDebug` or use **Run ▶** in Android Studio |
| Permissions | Grant **Camera** permission when prompted on first launch |

> **Known limitation:** The MediaPipe model file `pose_landmarker_lite.task` must be present in `app/src/main/assets/` for live pose detection to work. Without it, the camera screen loads but no landmark data is emitted. All other screens are fully testable without the model file.

---

### 1. App Launch & Database Seeding

**Goal:** Confirm the app starts and seeds the 10 pose templates from JSON assets into Room on first install.

**Steps:**
1. Install a fresh build (uninstall any previous version first).
2. Launch the app.
3. Verify the **Home screen** appears with the title "PoseCoach", a tagline, and three buttons: **Browse Categories**, **Favorites**, **Session History**.

**Expected:** App opens without crashes. Room seeds the 10 poses from `pose_templates.json` in the background — no visible loading state is required for MVP.

---

### 2. Category Browsing

**Goal:** Verify categories are loaded and navigable.

**Steps:**
1. From Home, tap **Browse Categories**.
2. Verify three category cards appear: **Casual**, **Travel**, **Fashion**.
3. Tap each category and confirm the subtitle reads "Explore curated X poses."

**Expected:** All three categories are listed. Navigation to each works without errors.

---

### 3. Pose List Screen

**Goal:** Verify poses load per category and favorite toggle works.

**Steps:**
1. From Categories, tap **Casual**.
2. Confirm three poses appear: *Soft Side Lean*, *Hands In Pocket*, *Wall Relax*, all tagged **Easy**.
3. Tap **Favorite** on *Soft Side Lean* — button text should change to **Unfavorite**.
4. Tap **Unfavorite** to toggle it back.
5. Repeat steps 1–4 for **Travel** (3 poses, Medium/Hard) and **Fashion** (3 poses, Medium/Hard).

**Expected:** Correct poses per category. Favorite toggle updates immediately (optimistic UI via Room Flow).

---

### 4. Pose Detail Screen

**Goal:** Verify pose metadata and navigation to camera.

**Steps:**
1. Navigate to **Casual → Soft Side Lean**.
2. Tap the pose card to open the detail screen.
3. Confirm the following are displayed:
   - Pose name: *Soft Side Lean*
   - Difficulty badge
   - Tags (e.g., "casual", "relaxed")
   - At least one hint/tip message
4. Tap **Start Camera** and confirm the Camera Coach screen opens.

**Expected:** Detail screen shows correct pose info. "Start Camera" navigates without crashing.

---

### 5. Camera Coach Screen — UI & Controls

**Goal:** Verify all interactive controls on the camera screen.

**Steps:**
1. Open the Camera Coach screen for any pose (camera permission must be granted).
2. Confirm the layout shows:
   - A dark camera preview area with a **ScoreBadge** overlay (score display in green/amber/red).
   - Hint text below the preview ("Hold still and align your shoulders" if no live landmarks).
   - Status text ("Adjust posture" at score < 85, "Perfect pose" at score ≥ 85).
   - **Voice guidance** toggle switch (default ON).
   - **Auto capture** toggle switch (default ON).
   - **Capture Now** button.
3. Toggle **Voice guidance** OFF — confirm no TTS audio fires on subsequent hints.
4. Toggle **Voice guidance** ON — confirm the first hint is spoken via TextToSpeech.
5. Toggle **Auto capture** OFF.
6. Tap **Capture Now** — confirm the session is saved (no crash; success = score ≥ 85).

**Expected:** All controls render and respond. Voice speaks hints when enabled. Capture Now does not crash.

---

### 6. Score Badge Color Coding

**Goal:** Verify `ScoreBadge` renders the correct color for different score ranges.

| Score range | Expected color |
|---|---|
| ≥ 85 | Green (`#16A34A`) |
| 65 – 84 | Amber (`#D97706`) |
| < 65 | Red (`#DC2626`) |

**Steps (manual / unit):**  
- With the MediaPipe model integrated, physically align with the target pose and observe the badge cycling through red → amber → green as alignment improves.
- Without the model: use the `PoseScoringEngineTest` unit test (see §10) to assert score output for given landmark inputs.

---

### 7. Pose Scoring Engine — Logic Verification

**Goal:** Verify the scoring pipeline produces expected output.

**Unit test file:** `app/src/test/java/com/posecoach/pose/PoseScoringEngineTest.kt`

**Steps:**
1. Run `./gradlew test` from the project root.
2. Confirm `PoseScoringEngineTest` passes all assertions.

**What is tested:**
- Identical live and target landmarks → score near 100.
- Landmarks with large deviations → score < 65 and non-empty `suggestedCorrections`.
- `stablePoseDetected = false` when score oscillates; `true` after score ≥ 82 is held for ≥ 1200 ms.
- Exponential smoothing: single bad frame does not crash the score to 0 immediately.

---

### 8. Favorites Screen

**Goal:** Verify favorited poses appear in the Favorites list.

**Steps:**
1. From **Casual → Pose List**, favorite *Soft Side Lean* and *Hands In Pocket*.
2. Press back to **Home**, then tap **Favorites**.
3. Confirm both favorited poses appear in the list.
4. Unfavorite *Hands In Pocket* from the Pose List.
5. Return to **Favorites** — confirm only *Soft Side Lean* remains.

**Expected:** Favorites screen reactively reflects the current favorites state via Room Flow.

---

### 9. Session History Screen

**Goal:** Verify completed sessions appear in History.

**Steps:**
1. Navigate to any pose's Camera Coach screen.
2. Tap **Capture Now** at least twice.
3. Press back to Home, then tap **Session History**.
4. Confirm session cards appear with:
   - Pose ID
   - Best score (integer)
   - Status: **"Success"** (score ≥ 85) or **"In progress"** (score < 85)
5. Each new "Capture Now" tap should add a new session row (check by scrolling).

**Expected:** Sessions persist across screen navigation. Status label matches the score threshold.

---

### 10. Repository Contract Tests

**Goal:** Verify the repository layer satisfies its interface contract.

**Test file:** `app/src/test/java/com/posecoach/data/RepositoryContractTest.kt`

**Steps:**
1. Run `./gradlew test`.
2. Confirm all `RepositoryContractTest` cases pass.

**What is tested:**
- `categories()` emits a non-empty list after seeding.
- `posesByCategory("Casual")` returns exactly the 3 Casual poses.
- `toggleFavorite(poseId)` adds then removes the pose from `favorites()`.
- `upsertSession(session)` causes `history()` to emit the new session.

---

### 11. Voice Guidance — TTS Cooldown

**Goal:** Verify the 2.5 s deduplication cooldown in `VoiceGuidanceManager`.

**Steps:**
1. Enable Voice guidance on the Camera Coach screen.
2. Stay in a misaligned pose — the same hint should not repeat more than once every 2.5 seconds.
3. Change pose angle enough to trigger a different hint — the new hint should speak immediately.

**Expected:** Identical consecutive hints are silently skipped within the 2500 ms window. New distinct hints fire immediately.

---

### 12. Stability Tracker — Auto Capture

**Goal:** Verify auto-capture fires after holding a stable pose for 1.2 s.

**Prerequisites:** MediaPipe model file present; physical device.

**Steps:**
1. Open Camera Coach for *Soft Side Lean* with Auto capture ON.
2. Align body with the target pose until the score badge turns green (≥ 85).
3. Hold the pose still for at least **1.2 seconds**.
4. Navigate to **Session History** and confirm a new session was auto-saved with `autoCaptured = true` and `success = true`.

**Expected:** Session row appears in History. Without the model, this flow can be verified by unit-testing `PoseStabilityTracker` directly — pass a score ≥ 82 repeatedly with timestamps spanning > 1200 ms and assert `isStable` returns `true`.

---

### 13. Back Navigation

**Goal:** Verify the back stack is correct throughout all flows.

| Tap sequence | Expected back destination |
|---|---|
| Home → Categories → back | Home |
| Categories → Pose List → back | Categories |
| Pose List → Pose Detail → back | Pose List |
| Pose Detail → Camera Coach → back | Pose Detail |
| Home → Favorites → back | Home |
| Home → Session History → back | Home |

---

### 14. Dark / Light Theme

**Goal:** Verify the amber/blue theme renders correctly in both system themes.

**Steps:**
1. Set the device to **Dark mode** (Settings → Display → Dark theme).
2. Launch the app and navigate through all screens — no unreadable text (white-on-white or black-on-black).
3. Switch to **Light mode** and repeat.

**Expected:** All screens are legible in both themes. The `ScoreBadge` colors (green/amber/red) remain visible against the card background in both modes.
