# Remote control (RemoteConfig)

The app fetches this `config.json` from the repo and applies it without a new APK.
Everything is optional and has a safe default — if this file is unreachable or a key
is missing, the app behaves like a config-less build.

- `panic` (bool): true = turn OFF every Venista feature instantly (emergency stop).
- `features` (map name→bool): set a feature to `false` to kill it (e.g. after an
  Instagram update breaks it). Missing / `true` = enabled. Names are the Features keys
  (e.g. `story_mentions`, `visit_log`, `post_buttons`, `screenshot_shield`).
- `message` (object): `{ "show": true, "title": "...", "body": "...", "link": "...", "id": "v1" }`
  shows an announcement (change `id` to show a new one again).
- `values` (map): tunable numbers, e.g. `chatlayer_interval_ms` (chat scan period).
- `signatures` (map igVersion→map): obfuscated-name hints per Instagram version for
  reflective hooks, e.g. `{ "459.1.0.56.68": { "reel_add": "A00" } }`.
- `endpoints` (map): override a link, e.g. `{ "telegram": "https://t.me/..." }`.
- `min_ig_version` (string): lowest supported Instagram version (for update targeting).

Edit this file in the repo → users pick it up on next launch (cached, refreshed a few
times a day). Keep it valid JSON; invalid JSON is ignored and the last good copy is kept.
