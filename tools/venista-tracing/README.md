# Venista tracing (flight recorder) — portable source for integration

> ملاحظة بالعربي: هذا نظام التتبع (التسجيل الأسود) تبع Venista، مصدره كامل، حتى
> مطوّر هونيستا يدمجه ببنائه. اقرأ "Minimal core" إذا تريد أخف نسخة.

A lightweight on-device "flight recorder" for Instagram mods. It keeps a rolling
log of what happened — screens opened, network request URLs, taps (with the
*resource-id name* of the view under the finger), and feature-level `step`/`event`
breadcrumbs — and writes it to `Downloads/Venista` on demand. It is meant for
**diagnosing** bugs on real devices where you can't attach a debugger.

License: do whatever you want with it (0BSD-style). No attribution required.

## What you get

```
src/trace/
  Trace.java         core: ring buffer, gating, install(), http(), step(), event(), export()
  Journal.java       appends events to a file in Downloads
  Redact.java        strips tokens/ids out of logged paths
  Screens.java       dumps the view tree of the foreground activity
  TraceLock.java     guards concurrent writes
  RecorderButton.java floating "export report" button (optional UI)
src/diag/
  Diag.java          cheap named hit-counters ("how many times did X happen")
  Perf.java          per-activity frame/jank sampling (optional)
patcher-hook-example/
  MediaUrlCapture.kt example smali patch that feeds every request URL to Trace.http
```

## Entry points (the whole public surface)

- `Trace.install(Application app)` — call once from your Application.onCreate.
  Registers lifecycle callbacks (screen tracking), tap interception, etc.
- `Trace.http(String method, String url)` — call for every network request.
- `Trace.step(String area, String message)` — a cheap breadcrumb, only recorded
  when deep tracing is on. Use inside features ("mentions", "cache.reel", …).
- `Trace.event(String tag, String message)` — an always-recorded event.
- `Trace.fail(String area, Throwable t)` — record a caught exception (throttled).
- `Trace.export(Context)` — write the current log to Downloads and return the path.
- Gating: `Trace.enabled()`, `Trace.deep()`, `Trace.deepFast()` read three SharedPreferences
  flags (`trace`, `trace_deep`, `trace_taps` in prefs file `ifl_features`). Wire these
  to your settings UI; when off, the recorder costs almost nothing.

## How to wire it

1. **Install:** in your Application subclass (or wherever you hook app start):
   ```java
   Trace.install(application);
   ```
2. **Network URLs:** every Instagram request is built by
   `com.facebook.tigon.iface.TigonRequestBuilder(method, url)`. Inject a call to
   `Trace.http(p1, p2)` at the top of that constructor. See
   `patcher-hook-example/MediaUrlCapture.kt` for the exact smali injection.
3. **Taps / screens** are automatic once `install()` runs (via lifecycle callbacks
   and a window-callback wrapper that hit-tests the view under each touch).
4. **Breadcrumbs:** sprinkle `Trace.step("yourFeature", "...")` inside your own
   features so the report shows *outcomes*, not just presses.

## Minimal core vs full

The files reference a few Venista-specific helpers. For a **minimal core** (log +
URLs + taps + export) you only need `Trace.java`, `Journal.java`, `Redact.java`,
`Diag.java`, and you should delete/stub the optional hooks below. For the **full**
experience keep everything and provide equivalents.

Optional dependencies to stub or remove (search the source for these):

| Reference | What it adds | If you don't have it |
|---|---|---|
| `…ui.ComposeNodes` | names Jetpack-Compose nodes under a tap | drop the Compose branch in tap naming |
| `…media.UrlCatalog` | richer media URL catalog in the report | remove the `UrlCatalog` lines in `export()` |
| `…features.Features` | dumps your feature on/off snapshot | replace `featuresSnapshot()` with your own prefs dump |
| `…archive.Archive` | lists recent downloads in the report | remove that block in `export()` |
| `…R` / `…ui.Txt` | string resources for the recorder button | hardcode strings |
| `…diag.Perf` | frame/jank sampling | drop `Perf.attach/detach` calls |
| `RecorderButton` | floating export button UI | export from your own settings instead |

None of these are required for the recorder to work — they only enrich the report.

## Design notes (why it's built this way)

- **Ring buffer + gating:** events live in a bounded in-memory ring and are only
  persisted/expanded when the user turns tracing on, so a shipped build pays almost
  nothing when it's off.
- **Resource-id names on taps:** the tap interceptor resolves the Android
  resource-entry name of the touched view (`idNameOf`), so a report reads
  "tapped `reel_viewer_media_container`" instead of raw coordinates — this is what
  makes remote diagnosis actually workable.
- **Redaction:** `Redact` keeps tokens and ids out of logged URLs/paths by default.
  (If you want full URLs for analysis, there's a `FULL_NET` switch in `Trace.http`.)
- **Never throws:** every public method is wrapped so a logging bug can never crash
  the host app.
