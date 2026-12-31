# انستافيون | Instafion (Web)

A React + TypeScript + Vite + Tailwind CSS companion application for **Instafion (انستافيون)** featuring a redesigned RTL-first Arabic/English interface, custom app icons, hidden chats lock, and live interactive Instagram previews.

## Features

- **Redesigned Interface & Navigation**: Sticky top header, uniform 2×4 / 4×2 category grid, consistent aligned buttons, live cross-category search, Dark/Light/System themes, AMOLED mode, and Arabic (RTL) / English (LTR) switching.
- **App Icon Switcher (10 Designs)**: Choose from 10 custom Instafion icons (`aurora`, `obsidian`, `sunset`, `emerald`, `crimson`, `cyber`, `gold`, `ice`, `plum`, `minimal`) with live header and browser tab favicon updates.
- **Integrated Interactive Preview**: Live phone preview synced with your toggles for:
  - **Stories (`⋮`)**: Hidden mentions inside the 3-dots menu + story download button.
  - **Reels & Share Sheet**: Download button placed right next to "Add to Story".
  - **Direct Chat**: Download chat & view-once media toggles, plus hiding header download and account info buttons when opening a chat.
- **Hidden Chats Lock**: Zero hardcoded default passwords. Set, confirm, change, or remove your own 4-digit PIN using a numeric keypad, plus optional WebAuthn fingerprint/biometric lock where supported.
- **Local Tools & Archive**: Local `.ttf`/`.otf` text/emoji/story font pickers (Font Store removed), Media Saver, Voice Note Picker, 4-tab Archive with styled HTML export, Deleted/Edited DM history JSON viewer, Usage Statistics, MetaConfig (`mc_overrides.json`) editor with auto-backup, Diagnostics, Crash Reports, Backup Comparator, and OTA version check.

## Official Links

- Telegram: https://t.me/llllllz0
- Instagram: https://www.instagram.com/_eufx

## Scripts

```bash
npm install
npm run dev      # starts Vite on port 3000
npm run build    # production build
npm run lint     # TypeScript type-check (tsc --noEmit)
```

## Web Limitations

A browser-based React app cannot patch or inject directly into the official Instagram mobile app, replace the Android launcher icon on the home screen, record native Android call audio, or perform Shizuku/Root APK installation. Those features are represented as saved local preferences and interactive previews inside Instafion.
