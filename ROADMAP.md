# Venista roadmap — full backlog (tracked)

Status: ✅ done · 🔨 in progress · ⏳ queued · ⚠️ needs device test · ❌ infeasible

## Systems
- ✅ RemoteConfig (remote control: kill-switches, panic, messages, values, signatures, endpoints)
- ✅ Network telemetry block (FeurStagram port, GPL)
- ✅ Story/live JSON cache scaffolding (Archive v3 + MediaCapture + reel_cache_capture)
- ✅ Performance: ChatLayer off-chat fast path
- ✅ 32-bit + 64-bit (459.1.0.56.68) builds; clone-only artifact
- ✅ Encrypt all app links (Vt)
- ⏳ Deep-link signature bypass (FeurStagram port)
- ⏳ Response-level content filtering (feed/reels/explore/ads/suggested) (FeurStagram port)
- ⏳ Following-feed-only, force SDR, permanent lock (FeurStagram)
- 🔨 Mentions/owner via Pando getters (JSON serialize returns {}), then who's-live-in-search
- ⏳ Relationship analytics (who unfollowed), live recorder

## Appearance
- ⏳ Font: per-area fonts (ui/chat/usernames); Arabic+emoji fallback chain; live preview + weight/size
- ⏳ Emoji: style picker (Apple/Samsung/Twitter/Google); combined Arabic+emoji; restore stock
- ⏳ Themes: accent color; true-black AMOLED; chat background + bubble color; auto-dark schedule
- ⏳ Stories: bulk download; clean save (no stickers); hide seen ring + hide views; tap zones + progress bar
- ⏳ Story fonts: Arabic story fonts; RTL; user fonts in composer
- ⏳ Font store redesign: live-preview cards; categories + search; one-tap apply + state; before/after; cache

## Message logs
- ⏳ Deleted: keep media; who+when; in-thread ghost view + search; optional alert
- ⏳ Edited: fix false "edited" bug; full edit history; before/after diff; indicator
- ⏳ Notifications: capture all; keep recalled; filter + search + open source
- ⏳ Shared: unified exportable archive; password lock; retention/auto-clean

## Screen recording
- ⏳ Manifest flag allowAudioPlaybackCapture (patcher) — enables internal audio
- ⏳ MediaProjection recorder + foreground service + floating button
- ⏳ Internal audio + mic mix
- ⏳ Quality options + save to gallery + RemoteConfig caps

## Translation & copy
- 🔨 Copy: selective (@user/#tag/links/numbers); copy-all; media URL; toast
- 🔨 Translate: target-language picker; cache; fallback engine; inline; batch; auto in DMs
- ⏳ Unified long-press menu

## Profile
- ⏳ Enrich account card (join date, type/category, verified, hidden counts)
- ⏳ HD profile pic + history; bulk download (posts/stories/highlights/reels)
- ⏳ Follower-change tracking; surface visit count; mutuals
- ⏳ Private notes/tags per account; open in-app

Everything gated by RemoteConfig where sensible.
