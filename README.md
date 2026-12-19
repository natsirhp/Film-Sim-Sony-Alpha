# Film Sim Sony Alpha

Film looks and a minimal, Leica-style interface for Sony PlayMemories cameras, built on
[jegly/sonyalpha-film](https://github.com/jegly/sonyalpha-film) (GPL-3.0). Tested only on a **Sony A7 II
(ILCE-7M2), firmware 4.01**. Use at your own risk.

Unofficial and not affiliated with Leica, Sony, Kodak, Fujifilm or any other brand named here. The "Leica" looks are
my own approximations of that style, not Leica data.

## What it does
The camera's image processor lets an app set one tone curve and one colour matrix. Film Sim writes a look into those
two settings, so the **camera itself** produces the finished JPEG and the live view shows the look. It does not edit
RAW or log files; a RAW file stays untouched. How each look is made, and what is not verified, is in
**[COLOUR.md](COLOUR.md)**.

## Looks in this build (33 plus Default)
| Brand | Looks |
|---|---|
| Default | the camera's own colour |
| Leica | Natural, Contemporary, Classic, Chrome, Eternal, Monochrome HC |
| Kodak | Portra 160, 400 and 800, Gold 200, Ultramax 400, Ektar 100, Kodachrome 64, Ektachrome E100, T-Max 400 |
| Fujifilm | Provia 100F, Velvia 50, Astia 100, Pro 400H, Superia 400, Classic Chrome, Acros |
| Cine | CineStill 800T and 50D, Vision3 250D and 500T |
| Ilford | HP5 Plus 400, FP4 Plus 125, Delta 100, Pan F Plus 50 |
| Polaroid | 690, Time Zero Expired, PX-100UV+ Warm |

15 of the 33 are designed directly for the camera and reproduce exactly. The other 18 are conversions of larger colour
tables and carry a star rating in the menu (★★★ very close, ★★☆ close, ★☆☆ rough).

## Changes from the original
- Short, minimal menu: a Brand row and a Film row, plus the original's other settings.
- **Default** entry that switches every look off.
- Bottom exposure row spread evenly across the width; the look name shows for 3 seconds after you change it.
- `MENU`: one press opens the Film Sim menu, a quick double press leaves the app.
- Playback is view-only: file name, exposure and the look the photo was shot with.
- F5.6 font (OFL) for the interface.

## Install (Windows)
1. Download `FilmSim.apk` from the [latest release](../../releases/latest).
2. Put the camera in MTP mode and open [Sony-PMCA-RE](https://github.com/ma1co/Sony-PMCA-RE) `pmca-gui`.
3. Install app tab, choose the APK, install. Open it from Menu > Application > Application List.

## Release files
| File | What it is |
|---|---|
| `FilmSim.apk` | the 33-look build above. Start here. |
| `FilmSim-full-370-looks.apk` | every look from the original app plus the Leica ones |
| `film-sim-screens.html` | open in a browser to try the screens with a simulated camera (an earlier, smaller sample of looks) |
| `leica-like-looks-cube.zip` | the 11 hand-designed Leica-style looks as `.cube` files, with a contact sheet |
| `FilmSim-source.zip` | the full corresponding source |

## Licence and credits
GPL-3.0, same as the original project; see `LICENSE`. F5.6 font by Sora Sagano, SIL OFL 1.1.
Original app and look collection by jegly and contributors; keep their notices when you redistribute.
Full credits and references are in [COLOUR.md](COLOUR.md#6-references).
