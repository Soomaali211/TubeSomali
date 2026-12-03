# TubeSomali

**Product target: Android APK.** The owner has confirmed that video playback, English-to-Somali subtitle translation, and optional Somali voice generation must run on the Android phone itself, without requiring a PC or a paid cloud API for normal use.

**Current status: NOT an Android app yet.** This branch records the Android delivery direction. The existing Phase 1 repository is a React + TypeScript + Vite frontend shell and a FastAPI scaffold; it is not a native Android project and does not yet implement video playback, subtitle translation, Somali TTS, audio mixing, or an installable APK.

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
- `android-native`: Android delivery direction and implementation work branch.
- `docs/`: product, architecture, security, gate, acceptance-test, and roadmap documents. Some still describe the earlier PWA-first architecture and must be reconciled with this Android decision before implementation is treated as approved.
- No Android APK or completed on-device translation/TTS implementation is claimed by this README.

## Completion evidence required

A feature is complete only when its implementation, automated tests, and relevant real-device tests are recorded. The release must include a reproducible Android build, APK checksum, app version, supported Android/API range, model/license inventory, and installation/playback test results.

## Existing scaffold checks

Backend: `cd backend && pip install -r requirements-dev.txt && ruff check . && mypy && pytest`

Frontend: `cd frontend && npm install && npm run lint && npm run typecheck && npm test && npm run test:core && npm run build && npm run check:bundle`

These checks validate the existing scaffold only; they do not build or test an Android APK.
