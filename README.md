# Venista (Web)

A React + TypeScript + Vite + Tailwind CSS rewrite of the **Venista** Android companion application.

## Features

- **Main Menu & Search**: Paginated 8-category settings hub (Privacy, Messages, Media, Reels, Hiding, Appearance, Tools, General) with live cross-category search, bottom tabs selector, translator language picker, and trace access-code lock (default code: `venista`).
- **Fonts & Appearance**: Font Store reading the bundled `/fonts/manifest.json` catalog with live preview and browser `FontFace` loading, custom `.ttf`/`.otf` text/emoji pickers, Story Fonts manager, Dark/Light/System themes, AMOLED mode, and full English (LTR) / Arabic (RTL) support.
- **Messages & Archive**: Hidden Chats manager (secret code, mute toggle, search, unhide all), DM History viewer with JSON import and diff inspection, and a 4-tab Archive with styled HTML export.
- **Media, Usage & Tools**: Media Saver, Voice Note Picker with audio playback, Usage Statistics charts, MetaConfig (`mc_overrides.json`) editor with auto-backup and JSON validation, Diagnostics report generator, Developer Mode (backup import/merge/export, Flag Analyzer, Backup Comparator), Crash Reports viewer, OTA version check (`/data/version.json`), and RemoteConfig viewer (`/data/config.json`).

## Scripts

```bash
npm install
npm run dev      # starts Vite on port 3000
npm run build    # production build
npm run lint     # TypeScript type-check (tsc --noEmit)
```

## Web Limitations

Native Android capabilities—such as live Instagram hook injection, Shizuku/Root APK installation, Android call audio recording, and admin backend authentication—are not available in a browser environment and are preserved as local preferences or adapted companion utilities using `localStorage`.
