# Qalamjon layered animation prototype

## What is actually implemented

The AI Ustoz screen now calls `QalamjonRig`. On Android the approved single WebP
illustration is separated *at runtime* into a stationary classroom, the pencil body,
left and right arms, two eye layers, and a mouth layer. A small, local inpainting
approximation covers the old character in the classroom background. Assets are
cached with Compose `remember` for the lifetime of the screen.

The pencil keeps the original palette and silhouette. The body tilts and bobs.
Each arm rotates around its shoulder; both eyes blink; the mouth stretches while
the pre-authored lesson is playing. The actual renderer is implemented in
`QalamjonRig.kt` and is active through `QalamjonPixelClassroom.kt`.

The `Qalamjon700` engine enumerates **700 combinations**
(7 emotional labels × 10 gesture categories × 10 rhythms), but **these are
animation presets, not 700 independently authored character clips**.
The cutout rig currently implements a small subset of these combinations with
distinct changes to arm pose, body movement and facial movement.

## Speech relationship

`Qalamjon700.forSpeech` maps a few Uzbek keywords in scripted lesson beats
to greeting, writing, counting, questioning and celebration presets. These are
keyword-based gesture cues, not language understanding and not synchronized
with phonemes. Mouth movement is a timed loop while `playing` is true;
it does not follow actual sound energy or individual phonemes.
Android TextToSpeech requires an installed Uzbek voice.

## Known limitations

- The original input is a **single compressed flattened illustration**, not
  an artist-supplied layered Rive/Spine/Blender file. Silhouette cutouts and
  approximated background restoration can show seams during strong poses.
- The 3D-cartoon appearance is preserved as a flat 2.5D cutout, not 3D geometry.
- Face animation is limited to blink and mouth stretch. This is not lip sync.
- Actions such as walking, backflips and hand-drawn writing are not implemented.
- The chalkboard text is still dynamic Compose text from scripted demo beats.
- Live microphone / AI conversation is not implemented here.
- A local Android build and on-device performance verification are still required.

## Next production steps

For final quality: obtain separate clean character artwork (body, arms, fingers,
eraser, eyes, eyelids, mouth shapes) with transparent backgrounds; create a
bone rig in Rive or Spine; bind TTS timing/visemes to mouth sprites; implement
real writing with Canvas strokes. Only count a clip as delivered after visual
and on-device verification.

Local checks:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
