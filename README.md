# TubeSomali

**Product target: Android APK.** The owner has confirmed that video playback, English-to-Somali subtitle translation, and optional Somali voice generation must run on the Android phone itself, without requiring a PC or a paid cloud API for normal use.

**Current status: Android development build produced; feature implementation is incomplete.** This branch now contains a native Kotlin + Jetpack Compose Android project. The current build plays a user-selected local video with Media3 and parses/displays supplied SRT/VTT captions. The latest Android CI run (47231557955) passed unit tests, debug APK assembly, and artifact upload. This verifies compilation and JVM tests, not real-device playback. This is not yet a complete TubeSomali product or a production-signed release.

## Product behavior

- Main workflow: open a supported video -> obtain captions through permitted access or import SRT/VTT -> detect the subtitle language -> if English, translate directly English -> Somali with the selected OPUS-MT model; if another language, translate source -> English first, then English -> Somali -> watch with synchronized Somali subtitles. Somali captions are kept as-is.
- Optional: generate a Somali voice track on-device when a suitable model is verified.
- Original audio and Somali voice have independent volume controls for media the app is authorized to process.
- YouTube uses only the official embedded/player experience and its permitted caption/player capabilities. Do not download YouTube videos, extract their audio, scrape captions unofficially, or bypass player restrictions.
- No ASR/transcription in this scope. If captions are unavailable, ask the user to provide SRT/VTT or use a permitted caption track.
- Download large language/voice models once, show storage and progress, then support offline inference. Never claim a model works offline on Android until it has been built and tested on real devices.

## Android implementation direction

The Android deliverable should be a native Android application. Evaluate Kotlin + Jetpack Compose for the UI and AndroidX Media3/ExoPlayer for authorized local media playback and audio timing. Select the on-device translation and Somali TTS runtimes only after a documented Android feasibility spike covering model license, APK/asset size, RAM, CPU latency, thermal behavior, output quality, and offline operation.

The existing `frontend/` React shell and `backend/` FastAPI scaffold are retained as prior work until the native Android path is validated. Do not silently describe them as the finished Android app or delete them during migration.

## Repository status

- `phase1-scaffold`: prior web/backend scaffold; its report records CI runs and explicitly says Android/device verification is incomplete.
- `android-native`: native Android app module, local Media3 player, YouTube URL parsing and official embedded-player view, SRT/VTT parser, JVM unit tests, and Android CI.
- `docs/`: product, architecture, security, gate, acceptance-test, and roadmap documents. Some still describe the earlier PWA-first architecture and must be reconciled with this Android decision before implementation is treated as approved.
- A debug APK artifact exists from GitHub Actions run 47227844340; it is unsigned development output. No translation engine, Somali TTS, dual-audio mixing, embedded subtitle extraction, or device acceptance testing is claimed.

## Current implementation matrix

| Feature | State |
|---|---|
| Native Android/Compose project | Implemented; CI build passed |
| Local video selection and playback | Implemented; physical-device test pending |
| SRT/VTT parsing and timed display | Implemented; JVM unit tests passed; device timing test pending |
| Rights confirmation before local video import | Basic UI implemented; wording/legal review pending |
| YouTube URL input + official embedded player view | Implemented in code; CI passed (run 47231557955); real-device playback verification pending |
| YouTube player clock + timed overlay | Implemented in code using the official IFrame Player API clock polled from the local WebView page; real-device verification pending. Imported SRT/VTT can now be overlaid against the YouTube playback timeline. |
| Caption discovery from arbitrary public YouTube videos | Not implemented. Public playback permission does not grant arbitrary caption-text access. Use permitted/authorized caption access where available, or import user-provided SRT/VTT. No unofficial scraping, audio extraction, or video downloading. |
| Subtitle language routing | Kotlin route logic and JVM tests added: Somali pass-through, English -> Somali direct, other languages -> English -> Somali, uncertain detection -> ask user. A real language-ID model is not integrated yet. |
| English -> Somali model | Selected: maanka2/opus-mt-en-so-finetuned (Apache-2.0, 60.6M parameters); Android runtime/model download/inference not integrated or tested yet. |
| Other language -> English model | Not selected or integrated. MADLAD-400-3B-MT is a broad-language candidate (Apache-2.0, 3B parameters), but its size makes on-device Android feasibility a major concern. |
| YouTube original-audio volume control | UI and IFrame API setVolume call implemented; real-device verification pending |
| Somali translation / Somali TTS / independent dubbed-audio volume | Not implemented; requires translation/TTS engine integration and licence/quality gates |
| Embedded subtitle tracks | Not implemented; supported formats need investigation |
| Production signing / release | Not done |

## Completion evidence required

A feature is complete only when its implementation, automated tests, and relevant real-device tests are recorded. The release must include a reproducible Android build, APK checksum, app version, supported Android/API range, model/license inventory, and installation/playback test results.

## Existing scaffold checks

Backend: `cd backend && pip install -r requirements-dev.txt && ruff check . && mypy && pytest`

Frontend: `cd frontend && npm install && npm run lint && npm run typecheck && npm test && npm run test:core && npm run build && npm run check:bundle`

These checks validate the existing scaffold only; they do not build or test an Android APK.


## Latest implementation update (2026-12-04)

- YouTube embeds now use the official YouTube IFrame Player API rather than a plain iframe.
- The app polls the player clock through `evaluateJavascript`; it does not expose an `addJavascriptInterface` bridge to the cross-origin iframe.
- Imported SRT/VTT captions can be loaded while a YouTube video is selected and displayed according to the YouTube playback time.
- A subtitle visibility toggle and original YouTube audio volume control are present.
- These changes are code-level implementation only. They still require CI success and physical Android device testing.
- Automatic captions for arbitrary public YouTube videos, translation inference, and Somali TTS are not yet implemented.
