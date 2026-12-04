# TubeSomali

**Ujeeddada app-ka:** hal shaqo oo keliya — YouTube video in captions-kiisa loo turjumo Af-Soomaali, kadibna Somali TTS loogu waafajiyo waqtiga video-ga.

## Socodka keliya ee app-ka

1. Isticmaaluhu wuxuu paste-gareeyaa YouTube link.
2. Video-gu wuxuu ku ciyaaraa YouTube Embedded Player.
3. Backend-ku wuxuu isku dayaa inuu helo captions-ka YouTube ee si sharci ah loo heli karo, oo wata start/duration. Haddii aan captions la heli karin, app-ku wuxuu muujinayaa: **"Video-gan ma laha YouTube captions."** ASR/audio transcription kuma jiro qorshaha.
4. Nidaamku wuxuu aqoonsadaa luqadda captions-ka.
5. Captions-ka waxaa loo turjumaa Af-Soomaali iyadoo timestamps-ka sadar kasta la ilaalinayo.
6. Somali TTS wuxuu qoraalka u beddelaa cod, codkana waxaa lagu waafajiyaa YouTube Player `currentTime`.

## Xadka sharci iyo farsamo ee YouTube captions

YouTube embedded playback uma sinna oggolaansho lagu soo dejisan karo qoraalka captions-ka video kasta oo public ah. YouTube Captions API wuxuu leeyahay xaddidaadyo oggolaansho/ownership; ma aha API guud oo captions-ka video kasta lagu soo akhrisan karo. Sidaas darteed caption provider-ku waa inuu isticmaalaa marin rasmi ah oo la oggol yahay. Lama samaynayo scraping aan rasmi ahayn, audio/video extraction, ama ka-wareegid xannibaadaha YouTube. Haddii aan caption track sharciyeysan la heli karin, app-ku wuxuu soo bandhigayaa fariinta captions-ka maqan.

## Waxa laga saaray

- Local video picker iyo local Media3 playback.
- SRT/VTT file import iyo subtitle file parser.
- Local media rights-confirmation dialog.
- Volume sliders iyo subtitle export controls.
- Shaqooyin kale oo aan ka mid ahayn lixda tallaabo ee kore.

## Xaaladda code-ka

| Qayb | Xaalad |
|---|---|
| YouTube link paste iyo URL validation | Ku jira code-ka |
| YouTube embedded player | Ku jira code-ka; qalab Android dhab ah weli laguma xaqiijin |
| Player `currentTime` polling | Ku jira code-ka; synchronization-ka TTS weli lama xirin |
| Automatic YouTube captions backend | Lama hirgelin |
| Language detection model | Lama hirgelin |
| Translation pipeline | Lama hirgelin |
| Somali TTS iyo audio synchronization | Lama hirgelin |

Backend-ka hadda jira waa scaffold ammaan ah oo leh health/pairing placeholders; caption provider, translation pipeline iyo TTS adapter weli ma shaqeeyaan. Public YouTube videos oo dhan ma dammaanad qaadi karno in captions laga heli karo. Waxaa loo baahan yahay marin caption oo rasmi ah/oggolaansho leh ka hor inta aan la dhisin tallaabada 3.

## Build iyo xaqiijin

Android build waxaa lagu tijaabiyaa GitHub Actions workflow `.github/workflows/android.yml`. Isbeddelladan ugu dambeeyay lama xaqiijin ilaa workflow cusub uu si guul leh u dhammaysto, kadibna APK-ga lagu tijaabiyo Android device dhab ah.
