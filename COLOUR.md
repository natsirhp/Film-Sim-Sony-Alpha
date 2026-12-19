# How the colour works

This page explains, step by step, how Film Sim changes the colour of a Sony A7 II (and similar PlayMemories
cameras), where every number comes from, and what is *not* verified. It is written for people who want to check
the work or make their own looks.

Short version: **the app does not edit RAW or log files.** It rewrites two settings inside the camera's own
JPEG pipeline, a tone curve and a 3x3 colour matrix, so the camera produces the finished look itself, live.

---

## 1. What the camera allows an app to set

The camera's image processor exposes a user gamma table to apps. The app uses Sony's camera API
(`CameraEx`) like this (`FilmSimActivity.java`):

```java
CameraEx.GammaTable table = camera.createGammaTable();
table.setPictureEffectGammaForceOff(true);   // switch Sony's own picture effects off
...
camera.setExtendedGammaTable(table);         // load the curve and the matrix
```

Every look is therefore exactly this model, and nothing else:

```
out = clip( M · g(x) )
```

- `x` is each input channel (R, G, B).
- `g` is **one** tone curve with 1024 points, 10-bit, the same for all three channels.
- `M` is **one** 3x3 matrix, stored as integers scaled by 1024.
- `clip` limits the result to 0..1.

Because the curve is applied first and the matrix second, you can change brightness, contrast, black and white
level, warmth, tint and overall saturation. This is stored as a `LutParams` file (1024 curve values plus 9 matrix
values) per look.

**Why RAW is untouched.** The table only affects the JPEG and live-view path. A RAW file is recorded before
that stage, so shooting RAW+JPEG gives you a normal RAW and a styled JPEG.

Idea and first working code for this trick on an A6000: [OpenMemoriesLUT](https://github.com/Pichuworks/OpenMemoriesLUT)
by Pichuworks (MIT). The app and tools here descend from [jegly/sonyalpha-film](https://github.com/jegly/sonyalpha-film).

## 2. Two ways a look is made

### A. Designed looks (exact on the camera)

`Designer.java` builds a look straight in the camera's model, so what you see in the preview is what the camera
does. A *recipe* has these parameters:

| Parameter | What it does |
|---|---|
| `bri` | exponent on the input; above 1 is darker |
| `con` | S-curve power: `y = y^c / (y^c + (1-y)^c)`; above 1 more contrast, below 1 flatter |
| `sho` | where the highlight roll-off starts; the curve then eases into white with `1-exp(-t)` |
| `lift` / `white` | output black level and white level |
| `sat` | overall saturation |
| `axis, along, across` | stronger or weaker chroma along one hue direction (for example orange / teal) |
| `hue` | rotates all hues by some degrees |
| `gains r,g,b` | per-channel gains applied last; tints the shadows while clipping back to white in the highlights |
| `mono wr,wg,wb` | black and white, with how much red, green and blue each add to the grey (the film's colour sensitivity) |
| `mix(3x3)` | any extra colour matrix |

The matrix is built as `M = gains · A⁻¹ · C · A`, where `A` maps RGB to (luma, u, v) with luma weights
0.299 / 0.587 / 0.114, and `C` is the chroma operation: rotate to the axis, scale along and across, rotate back,
multiply by saturation, then rotate by the hue angle. For black and white, every row of `M` is the `mono` weights.

### B. Converted looks (an approximation)

Most film looks started as a full 3D colour table (`.cube`). A camera can only do curve plus matrix, so
`Decomposer.java` finds the closest curve and matrix with **alternating least squares**:

1. Sample the table on a 24x24x24 grid (13,824 colours).
2. Fix the curve `g`, solve the best matrix `M` in closed form (3x3 normal equations).
3. Fix `M`, solve each point of `g` as a scalar least-squares problem, with all three channels together.
4. Repeat 30 times, with damping 0.5, force the curve to rise only, and normalise `g(1) = 1`.
5. Optional "photo weighted" mode fits skin, sky, foliage and greys (low to medium saturation) more closely, and
   accepts misses in extreme colours that photos rarely contain.

This code is adapted from OpenMemoriesLUT. The result is scored by `ConvertFilms.meanError`: the mean RMS difference
between the original table and what the camera will produce, on a 0 to 255 scale.

| Error | Rating in the app |
|---|---|
| designed | ◆ exact |
| under 4 | ★★★ very close |
| 4 to 10 | ★★☆ close |
| over 10 | ★☆☆ rough |

The 33 looks in the default build: **15 designed, 18 converted**. The converted ones average an error of 6.1 / 255:
5 are ★★★, 12 are ★★☆ and 1 (Classic Chrome, 10.4) is ★☆☆.

**How I got closer for this build.** The big film collection has many near-duplicates of the same stock. For
each famous film I kept the variant with the smallest fit error. For example Astia 100 (error 2.2) replaced
Astia 100F (11.5), Reala 100 (13.6) was dropped, and the Polaroid set uses the variants that fit best. Looks that
fit badly are still labelled honestly with fewer stars.

## 3. The Leica looks

These are **designed looks that I wrote by hand**. They are not measured from a Leica camera, and no Leica data
files were used. The parameters come from public descriptions of the Leica Looks, so treat them as informed
approximations of the *character*, not copies of Leica's colour science.

| Look | Recipe | Intended character |
|---|---|---|
| Natural | `con 1.08, sho 0.8, sat 0.95` | close to neutral, a touch of contrast |
| Contemporary | `bri 0.92, con 0.95, sho 0.7, lift 0.02, gains 1.04/1.0/0.99` | modern, soft contrast, slightly warm |
| Classic | `con 1.25, sho 0.75, lift 0.05, white 0.97, sat 0.82, gains 1.05/1.01/0.93` | high contrast, reduced saturation, warm, slightly washed-out blacks |
| Chrome | `con 1.12, sho 0.75, lift 0.02, sat 0.72` | restrained colour, firm contrast |
| Eternal | `con 1.35, sho 0.85, sat 1.25, gains 1.04/0.97/1.03` | strong contrast and saturation with a magenta lean (green gain below 1) |
| Monochrome HC | `con 1.45, sho 0.85, mono 0.35/0.55/0.10` | high-contrast black and white, green-weighted |

What the public sources say, which the recipes follow:

- Leica describes **Eternal** as striking contrast and bold saturation with a magenta tint
  ([Leica Looks](https://leica-camera.com/en-US/photography/leica-looks); also
  [T3 on the Q3 update](https://t3.com/news/the-leica-q3-just-got-a-staggering-free-software-upgrade)).
- **Classic** is described as an analog, cinematic look with high contrast, soft saturation and warm,
  slightly washed-out colour (Leica's own pages label this look inconsistently, so this is the least certain one).
- I found no usable description of the exact tone values for the others, so Natural, Contemporary and Chrome are
  my interpretation of "natural", "modern" and "restrained".

## 4. What this method cannot do

- **No hue-selective changes.** One matrix applies to all colours equally, so you cannot make skin warmer and
  greens cooler at the same time. Real film emulation and Leica's own processing can.
- **No spatial effects.** Grain, halation (the red glow around lights on CineStill 800T) and light leaks are not
  possible live. The app can add them later on a saved JPEG as a separate developed copy, not in the live look.
- **A fit is not the film.** A ★★☆ or ★☆☆ look matches the original table's overall tone and tint, not every colour.
- **JPEG only.** It does nothing for RAW files.

## 5. How to get closer to a real reference (not done yet)

Everything above is built from descriptions and from other people's tables. Measured numbers would be better:

1. Shoot a colour chart (24-patch ColorChecker) with the look **off**, and the same chart with a real reference
   (a Leica with the look on, or a scanned film frame), same light.
2. Read the patch values from both photos and run them through the same alternating-least-squares fit,
   with the reference as the target. That produces a measured curve and matrix instead of a guessed one.
3. Check the result on skin, sky and foliage photos, not only on the chart.

I have not done this, so none of the looks here are calibrated against a reference.

## 6. References

Used directly:

- [Sony-PMCA-RE](https://github.com/ma1co/Sony-PMCA-RE) and [OpenMemories-Framework](https://github.com/ma1co/OpenMemories-Framework) by ma1co: install tool and camera API stubs.
- [OpenMemoriesLUT](https://github.com/Pichuworks/OpenMemoriesLUT) by Pichuworks: the curve-plus-matrix idea and the conversion code (MIT; see `tools/LICENSE-OpenMemoriesLUT.txt`).
- [jegly/sonyalpha-film](https://github.com/jegly/sonyalpha-film): the original app, film look collection and tools (GPL-3.0).
- [FilmCamera](https://github.com/jegly/FilmCamera) and [Film-Luts](https://github.com/YahiaAngelo/Film-Luts): source of the converted film looks, as credited by the original app.
- [Leica Looks](https://leica-camera.com/en-US/photography/leica-looks) and [T3](https://t3.com/news/the-leica-q3-just-got-a-staggering-free-software-upgrade): published descriptions of the looks I imitate.

Background reading, not a direct input to the looks:

- [spektrafilm](https://github.com/andreavolpato/spektrafilm) by Andrea Volpato: spectral film simulation from published data. Its author notes that data-sheet curves alone are not enough to reproduce a convincing film look, which is the main reason the looks here are approximations. The build in this repo leaves its looks out.
- [Kodak Portra 400 data sheet E-4050](https://www.freestylephoto.com/static/pdf/product_pdf/kodak/e4050_Kodak_Portra_400.pdf) and the [Fujifilm Professional Film Data Guide](https://asset.fujifilm.com/www/ca/files/2020-04/9cdee030ab7fc76bbcfddbcd38650038/ProfessionalFilmDataGuide.pdf): manufacturer characteristic curves and spectral data. I have not read numbers off them to tune any look.
