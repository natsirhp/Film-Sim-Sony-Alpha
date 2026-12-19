# Film Sim: rangefinder-style looks for Sony A7 II

An unofficial fork of [jegly/sonyalpha-film](https://github.com/jegly/sonyalpha-film) (GPL-3.0) that adds a
minimal, rangefinder-style interface and a set of Leica-like colour looks for Sony PlayMemories cameras.
Tested only on an **ILCE-7M2 (A7 II), firmware 4.01**. Use at your own risk.

Not affiliated with Leica, Sony or Fujifilm. "Leica-like" only describes the style; the looks are my own
approximations, not Leica data.

## What changed from the original
- Short, minimal menu with a Brand row (Default / Leica-like / Film) and a Film row.
- **Default** entry that switches every look off.
- Bottom exposure row spread evenly across the width; look name shown for 3 seconds after you change it.
- `MENU`: one press opens the Film Sim menu, a quick double press leaves the app.
- Playback is view-only: file name, exposure and the look the photo was shot with.
- F5.6 font (OFL) for the interface; 11 designed Leica-like looks.

## Install (Windows)
1. Download `FilmSim.apk` from the latest release.
2. Put the camera in MTP mode and open [Sony-PMCA-RE](https://github.com/ma1co/Sony-PMCA-RE) `pmca-gui`.
3. Install app tab, choose the APK, install. Open it from Menu > Application > Application List.

## Files in the release
| File | What it is |
|---|---|
| `FilmSim.apk` | 13 looks (Default, 5 Leica-like, 7 film). Start here. |
| `FilmSim-full-370-looks.apk` | Every look from the original plus the new ones. |
| `film-sim-screens.html` | Open in a browser to try every screen with a simulated camera. |
| `leica-like-looks-cube.zip` | The 11 Leica-like looks as `.cube` files, with a contact sheet. |
| `FilmSim-source.zip` | Full corresponding source (GPL-3.0). |

## Licence and credits
GPL-3.0, same as the original project; see `LICENSE`. F5.6 font by Sora Sagano, SIL OFL 1.1.
Original app and look data by jegly and contributors. Keep their notices when you redistribute.
