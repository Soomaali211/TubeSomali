# TubeSomali

**Product target: Android APK.** The owner has confirmed that video playback, English-to-Somali subtitle translation, and optional Somali voice generation must run on the Android phone itself, without requiring a PC or a paid cloud API for normal use.

**Current status: Android development build produced; feature implementation is incomplete.** This branch now contains a native Kotlin + Jetpack Compose Android project. The current build plays a user-selected local video with Media3 and parses/displays supplied SRT/VTT captions. The latest Android CI run (47231557955) passed unit tests, debug APK assembly, and artifact upload. This verifies compilation and JVM tests, not real-device playback. This is not yet a complete TubeSomali product or a production-signed release.

## Product behavior

- Main workflow: open a supported video -> load existing captions or import SRT/VTT -> translate captions to Somali on-device -> watch with synchronized Somali subtitles.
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
| Caption discovery from YouTube | Not implemented; depends on permitted caption access or user-provided SRT/VTT. The current YouTube embed does not expose playback time to the app, so imported SRT/VTT cannot yet be synchronized over it. |\n| Somali translation | Not implemented; blocked by G24 owner approval and commercial model verification |
| Somali TTS / independent audio volumes | Not implemented; blocked by G24 and voice licence/quality gates |
| Embedded subtitle tracks | Not implemented; supported formats need investigation |
| Production signing / release | Not done |

## Completion evidence required

A feature is complete only when its implementation, automated tests, and relevant real-device tests are recorded. The release must include a reproducible Android build, APK checksum, app version, supported Android/API range, model/license inventory, and installation/playback test results.

## Existing scaffold checks

Backend: `cd backend && pip install -r requirements-dev.txt && ruff check . && mypy && pytest`

Frontend: `cd frontend && npm install && npm run lint && npm run typecheck && npm test && npm run test:core && npm run build && npm run check:bundle`

These checks validate the existing scaffold only; they do not build or test an Android APK.
