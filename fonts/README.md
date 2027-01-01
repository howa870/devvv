# Fonts & emoji store

The in-app **Fonts & emoji store** (Instafel settings → Look) reads `manifest.json` here.

Each item:

| field | meaning |
|---|---|
| `name` | shown in the list |
| `kind` | `font` (text) or `emoji` |
| `size` | bytes, for the label |
| `url` | the `.ttf`/`.otf` to download when the user taps **Download** |
| `preview` | a small PNG shown in the list, so browsing downloads nothing heavy |
| `by` | credit / licence |

## Adding an item
1. Put the font file somewhere with a direct download URL (this repo's `fonts/files/`, a release asset, any CDN).
2. Make a small preview PNG (a line of sample text in that font) and put it in `fonts/previews/`.
3. Add an entry to `manifest.json`.

## About Apple's fonts
Apple's **San Francisco** fonts and **Apple Color Emoji** are proprietary and licensed only for use on Apple devices. They are **not** included here, because redistributing them would infringe Apple's licence. The store installs **any** TTF/OTF you point it at — if you have your own copy you may add it, but this repo ships only openly-licensed (SIL OFL) fonts and the open Noto Color Emoji set.
