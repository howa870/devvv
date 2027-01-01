# Tracing — standalone drop-in (one file, zero dependencies)

`Tracing.java` is a single, self-contained flight recorder. No external classes,
no resources, no other files. Drop it in any package (it declares `package tracing;`
— rename if you like) and wire it with two touch points.

## 1) Install (Java side)

In your Application's `onCreate` (or wherever the app boots):

```java
tracing.Tracing.install(application);
```

That alone gives you: screen tracking (every resumed Activity), and — when the
`trace_taps` pref is on — taps logged by the **resource-id name** of the view under
the finger (e.g. `TAP reel_viewer_media_container`).

## 2) Network URLs (smali side)

Every Instagram request is built by `TigonRequestBuilder(String method, String url)`.
Inject one line at the top of that constructor so every request reaches the recorder:

```smali
# p0 = this, p1 = method, p2 = url
invoke-static {p1, p2}, Ltracing/Tracing;->http(Ljava/lang/String;Ljava/lang/String;)V
```

(Any other single-chokepoint request builder works too — you just need method+url.)

## 3) Breadcrumbs (optional, recommended)

Inside your own features, record outcomes so the report shows *what happened*, not
just presses:

```java
tracing.Tracing.step("mentions", "resolved " + names.size() + " names");
tracing.Tracing.event("ACT", "user tapped download");
tracing.Tracing.fail("downloader", e);
```

## 4) Turn it on / export

Recording is gated by two booleans in SharedPreferences file `tracing_prefs`
(`trace` = master switch, `trace_taps` = also log taps). Wire these to a toggle in
your settings. When off, the recorder costs essentially nothing.

Export the current log to `Downloads/Tracing/report_<time>.txt`:

```java
String path = tracing.Tracing.export(context);
```

## Knobs

- `Tracing.FOLDER` — Downloads subfolder name (default `"Tracing"`).
- `Tracing.PREFS` / `KEY_ON` / `KEY_TAPS` — change the prefs file/keys to match yours.
- `Tracing.FULL_NET` — when `true`, logs full URLs including query values (tokens!),
  for deep analysis; default `false` logs only the path.

## Notes

- Needs `WRITE_EXTERNAL_STORAGE` / scoped-storage access for `export()`, or point it
  at app-specific storage by editing the `export()` folder.
- Every public method swallows its own exceptions — a logging bug can't crash the host.
- This is the trimmed, dependency-free core. The richer Venista version (Compose-node
  tap naming, media URL catalog, feature snapshots, floating export button, jank
  sampling) is in the parent `src/` folder if you want to port those too.
