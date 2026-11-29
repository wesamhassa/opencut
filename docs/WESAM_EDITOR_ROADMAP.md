# Wesam Editor — Product Roadmap

Wesam Editor is the planned Arabic-first, creator-focused edition of the existing OpenCut Android editor. This document records the product direction; items below are planned work unless already present in the upstream codebase.

## Product principles

- Arabic-first interface with correct right-to-left layout.
- Offline-first editing; projects and imported media remain on the device.
- No watermark, subscription gate, or forced account.
- Qur'anic text must be user-supplied or sourced from a verified Qur'anic text dataset, with surah/ayah references and a review step before export.
- No music in the intended Qur'anic workflow. Natural ambience and user-provided permissible sound effects only.
- Visual presets for landscapes, sky, architecture, manuscripts, geometric ornament, and abstract light; no human or animal subjects in the curated preset workflow.
- Preserve OpenCut's existing project format and editing/export pipeline wherever possible.

## Current foundation (verified from repository README and source tree)

- Android application using Kotlin and Jetpack Compose.
- Multi-track timeline with video, audio, text, sticker, effect, and overlay lanes.
- Text materials already exist in the project model.
- Audio import, volume/mute controls, preview rendering, and H.264/AAC MP4 export are present.
- Arabic interface support and local project persistence are present.
- 9:16 canvas and multiple export resolutions/frame rates are supported by the existing project.

## Planned development phases

### Phase 1 — Wesam identity and Arabic workflow
- [x] Apply the supplied Wesam logo artwork to the centered brand lockup and launch screen.
- [x] Replace the generic play badge with a crescent, mosque, and open-book emblem in Compose and launcher resources.
- [x] Add the Arabic mission and motto, with English localization.
- [ ] Complete the remaining RTL, typography, and accessibility audit.
- [ ] Add a dedicated Qur'anic reel project preset (9:16, safe margins, title/text layers).

### Phase 2 — Verse and recitation synchronization
- [x] Add a verse-caption editor with surah/ayah metadata.
- [x] Store editable manual word-level timestamps.
- [x] Decode imported audio into a compact waveform and display it in the Audio panel.
- [x] Show the playhead over the waveform and tap to seek within the selected audio segment.
- [ ] Add waveform-assisted word-boundary editing and playback review for each word.
- Never claim automatic recitation recognition until an implemented and tested speech-alignment engine exists.

### Phase 3 — Visual storytelling
- Add reusable scene cards and transitions for nature, sky, architecture, manuscript textures, and geometric patterns.
- Keep assets original, user-provided, public-domain, or explicitly licensed.
- Avoid depicting living beings in the curated Qur'anic preset workflow.

### Phase 4 — Audio and finishing
- Add recitation-first audio controls, ducking for optional natural ambience, fades, and peak monitoring.
- Keep music disabled in the Qur'anic workflow.
- Validate audio/video duration, sync, and export playback on representative Android devices.

### Phase 5 — Quality and release
- Add unit tests for caption timing, project serialization, and export metadata.
- Add instrumentation/manual test checklist for import, preview, RTL, and export.
- Build and test APK before publishing a release.

## Acceptance criteria

- Existing OpenCut projects continue to open.
- Arabic interface remains RTL throughout the editor and export screens.
- Captions remain aligned after trimming, moving, splitting, and changing clip speed.
- Exported MP4 preserves the intended recitation/caption synchronization.
- No copyrighted media is bundled without a compatible licence.
- No feature is described as implemented until code and tests demonstrate it.
