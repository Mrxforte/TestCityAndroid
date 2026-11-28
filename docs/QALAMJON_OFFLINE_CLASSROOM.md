# AI Ustoz — Qalamjon offline classroom MVP

## Current integration

- Entry point: `app/src/main/java/com/example/ui/screens/AiTeacherScreen.kt` calls `QalamjonDemoLesson`.
- Existing `TestCityApp.kt` teacher route uses a single scroll container and safe status/navigation insets.
- New classroom: `app/src/main/java/com/example/ui/screens/QalamjonDemoLesson.kt`.
- Demo opens immediately without prompting for API address, API key, subject or backend login.
- User-approved visual direction: lavender/purple cartoon classroom with a yellow pencil, pink top eraser, two white-gloved arms, expressive eyes/mouth, green board.
- Entire Qalamjon body, eraser, face and arms in this MVP are drawn in Jetpack Compose Canvas; no Rive asset or pre-rendered image dependency is used.
- This is a *procedural 2D approximation* of the selected 3D cartoon mockup, **not** a pixel-perfect reproduction.

## Autoplay and animation

The built-in Grade 7 linear-equation demonstration starts as soon as the AI Ustoz page is opened:

1. **WAVE** — greets the student
2. **TALK** — introduces equations
3. **THINK** — reflects on isolating x
4. **JUMP** — leaps toward the board
5. **WRITE** — shows the subtraction step
6. **POINT** — highlights the simplified equation
7. **WRITE** — divides by 2
8. **CELEBRATE** — celebrates x = 4
9. **NOD** — substitutes 4 into the equation to verify it
10. **POINT** — gives the student a practice problem
11. **LISTEN** — invites a question or replay

Blinking, waving hands, bobbing, tilting and mouth pulsing are driven by Compose animation. The board reveals characters progressively. Board state and spoken script follow a fixed, curated sequence, not generated AI output.

Android TextToSpeech with `uz-UZ` is attempted. When available, the next lesson step waits for its utterance-complete callback (with a timeout); when Uzbek TTS is unavailable, visual playback continues on a fixed timeline and a notice appears.

**Lip movement is a timed illustration, not true phoneme/viseme synchronization.** Real voice-driven lip sync and Rive character rigging require additional production work.

## Controls

- Automatic startup
- Pause/resume
- Previous/next
- Replay from beginning
- Mute/unmute
- Practice `3x + 3 = 18` (x = 5) with local deterministic feedback
- Bottom navigation: Bosh, AI Ustoz, Testlar, Reyting, Profil

Navigation out of AI Ustoz cancels active TTS through Compose disposal.

## Backend status

**Offline demo only.** The tutor does not currently answer arbitrary AI-generated questions. Existing legacy API teacher code was preserved privately for future integration. There are no requests to `/api/teacher/` in the new screen's main flow.

## Checks

Unit test source: `app/src/test/java/com/example/ui/screens/QalamjonDemoLessonTest.kt`.

Expected local verification:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

These commands were **not executed** by this change; GitHub code commits alone do not prove an Android build. Check device animation performance and Uzbek TTS availability before release.

## Future production path

1. Create an actual 2D rig with independently animated arms, facial features and erase/writing gestures (Rive or equivalent).
2. Add a renderer for stroke-based handwriting and per-subject interactive board actions.
3. Bind TTS event timestamps to mouth visemes and the lesson action timeline.
4. Connect the lesson planner and subject-specific AI backend when server contracts are available.
5. Add Compose UI / instrumentation tests for opening, playback, pause, rotation and navigation.
