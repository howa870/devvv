package instafel.app.trace;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import instafel.app.diag.Diag;
import instafel.app.ota.IflEnvironment;
import instafel.app.utils.CrashExporter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A flight recorder for building new patches. It keeps the last few thousand events in memory
 * (screens opened, network requests, taps with the id names of the views that were touched) and
 * writes them to Downloads/Instafel on request.
 *
 * Privacy: it records metadata only. Network lines keep the host, path and the NAMES of query
 * parameters, never their values, bodies or headers. Tap lines keep view id names and classes,
 * never the text on screen.
 */
public final class Trace {
    public static final String PREFS = "ifl_features";
    public static final String KEY_TRACE = "trace";
    public static final String KEY_TAPS = "trace_taps";
    public static final String KEY_DEEP = "trace_deep";
    private static final int MAX = 20000;
    private static final String BUILD = "recorder-4 (deep)";

    private static final ArrayDeque<String> BUFFER = new ArrayDeque<>();
    private static final Map<Window, Boolean> WRAPPED = new WeakHashMap<>();
    private static volatile Application app;
    private static final ThreadLocal<SimpleDateFormat> TIME = new ThreadLocal<SimpleDateFormat>() {
        @Override protected SimpleDateFormat initialValue() { return new SimpleDateFormat("HH:mm:ss.SSS", Locale.US); }
    };

    private Trace() {}

    // ---- switches ---------------------------------------------------------------------------------

    public static boolean enabled() {
        return flag(KEY_TRACE, true);
    }

    /**
     * Deep trace: screens show the words on them (cut short), every Instafel step and decision is
     * written to the timeline, crashes with their full stack, and this run's whole system log.
     */
    public static boolean deep() {
        return flag(KEY_DEEP, true);
    }

    private static volatile Boolean deepCache;
    private static long deepAt;

    /** deep() without reading settings on every call. */
    public static boolean deepFast() {
        long now = System.currentTimeMillis();
        Boolean d = deepCache;
        if (d == null || now - deepAt > 3000) { d = deep(); deepCache = d; deepAt = now; }
        return d;
    }

    /** An Instafel step: what was done or decided and why. Shown in the timeline in deep mode. */
    public static void step(String area, String message) {
        if (!deepFast()) return;
        event("STEP", area + ": " + message);
    }

    private static boolean tapsOn() {
        return flag(KEY_TAPS, true);
    }

    private static boolean flag(String key, boolean def) {
        try {
            Application a = app;
            if (a == null) return false;
            return a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(key, def);
        } catch (Throwable t) {
            return false;
        }
    }

    // ---- recording --------------------------------------------------------------------------------

    private static String lastKey = "";
    private static long lastKeyAt;

    public static void event(String tag, String message) {
        try {
            if (!enabled()) return;
            // Instagram builds the same request object several times in a row: log it once.
            synchronized (BUFFER) {
                String key = tag + message;
                long now = System.currentTimeMillis();
                if (key.equals(lastKey) && now - lastKeyAt < 1500) return;
                lastKey = key;
                lastKeyAt = now;
            }
            String line = TIME.get().format(new Date()) + " " + tag + " " + message;
            synchronized (BUFFER) {
                if (BUFFER.size() >= MAX) BUFFER.removeFirst();
                BUFFER.addLast(line);
            }
            Journal.write(app, line);
        } catch (Throwable ignored) { }
    }

    /** Called from patched smali for every network request. Must never throw. */
    public static void http(String method, String url) {
        instafel.app.media.ProfileInfo.record(url);
        try {
            if (!enabled() || url == null) return;
            String clean = url;
            int q = clean.indexOf('?');
            String names = "";
            if (q >= 0) {
                StringBuilder sb = new StringBuilder();
                for (String part : clean.substring(q + 1).split("&")) {
                    int eq = part.indexOf('=');
                    if (sb.length() > 0) sb.append(',');
                    sb.append(eq < 0 ? part : part.substring(0, eq));
                    if (sb.length() > 160) { sb.append("..."); break; }
                }
                names = " ?" + sb;
                clean = clean.substring(0, q);
            }
            if (clean.length() > 200) clean = clean.substring(0, 200) + "...";
            event("HTTP", (method == null ? "?" : method) + " " + Redact.path(clean) + names);
        } catch (Throwable ignored) { }
    }

    // ---- screens and taps -------------------------------------------------------------------------

    public static void install(Application application) {
        try {
            app = application;
            Journal.open(application);
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) { event("ACT", "created " + a.getClass().getName()); wrap(a); }
                @Override public void onActivityStarted(Activity a) { }
                @Override public void onActivityResumed(Activity a) { event("ACT", "resumed " + a.getClass().getName()); wrap(a); RecorderButton.attach(a); Screens.later(a, 1500);
                        if (!a.getClass().getName().startsWith("instafel.")) instafel.app.diag.Perf.attach(a); }
                @Override public void onActivityPaused(Activity a) { event("ACT", "paused " + a.getClass().getSimpleName()); if (!a.getClass().getName().startsWith("instafel.")) instafel.app.diag.Perf.detach(a); }
                @Override public void onActivityStopped(Activity a) { }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) { event("ACT", "destroyed " + a.getClass().getSimpleName()); }
            });
            event("APP", "trace started, Android " + Build.VERSION.RELEASE + " SDK " + Build.VERSION.SDK_INT
                    + ", process " + android.os.Process.myPid());
            final Thread.UncaughtExceptionHandler before = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((th, ex) -> {
                try {
                    String line = TIME.get().format(new Date()) + " CRASH in thread " + th.getName() + "\n"
                            + android.util.Log.getStackTraceString(ex);
                    Journal.writeNow(app, line); // the process dies next: write it right away
                } catch (Throwable ignored) { }
                if (before != null) before.uncaughtException(th, ex);
            });
        } catch (Throwable ignored) { }
    }

    /** Wraps the window callback so taps can be named. Only when "trace taps" is switched on. */
    private static void wrap(final Activity activity) {
        wrapWindow(activity, activity.getWindow());
    }

    private static boolean dialogNoted;

    /**
     * Dialogs and pop-up windows have their own window, so taps in them never reach the
     * activity's: their windows are found from their views and wrapped the same way.
     */
    static void wrapDialogs(Activity activity) {
        try {
            if (Build.VERSION.SDK_INT < 29 || !deepFast() || !tapsOn()) return;
            for (View root : android.view.inspector.WindowInspector.getGlobalWindowViews()) {
                if (root == activity.getWindow().getDecorView() || !root.isShown()) continue;
                Window w = null;
                for (String m : new String[]{"getWindow", "getPhoneWindow"}) {
                    try {
                        Method mm = root.getClass().getMethod(m);
                        Object o = mm.invoke(root);
                        if (o instanceof Window) { w = (Window) o; break; }
                    } catch (Throwable ignored) { }
                }
                if (w == null) {
                    try {
                        java.lang.reflect.Field f = root.getClass().getDeclaredField("mWindow");
                        f.setAccessible(true);
                        Object o = f.get(root);
                        if (o instanceof Window) w = (Window) o;
                    } catch (Throwable ignored) { }
                }
                if (!dialogNoted) { dialogNoted = true; event("APP", "dialog windows reachable for taps: " + (w != null)); }
                if (w != null) wrapWindow(activity, w);
            }
        } catch (Throwable ignored) { }
    }

    private static void wrapWindow(final Activity activity, final Window w) {
        try {
            if (w == null) return;
            synchronized (WRAPPED) {
                if (WRAPPED.containsKey(w)) return;
            }
            final Window.Callback orig = w.getCallback();
            if (orig == null || Proxy.isProxyClass(orig.getClass())) return;
            Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object p, Method m, Object[] args) throws Throwable {
                            if ("dispatchTouchEvent".equals(m.getName()) && args != null && args.length == 1
                                    && args[0] instanceof MotionEvent) {
                                try {
                                    touch(activity, (MotionEvent) args[0]);
                                } catch (Throwable ignored) { }
                            } else if ("dispatchKeyEvent".equals(m.getName()) && args != null && args.length == 1
                                    && args[0] instanceof android.view.KeyEvent) {
                                try {
                                    android.view.KeyEvent k = (android.view.KeyEvent) args[0];
                                    if (k.getAction() == android.view.KeyEvent.ACTION_UP && enabled() && tapsOn())
                                        event("KEY", android.view.KeyEvent.keyCodeToString(k.getKeyCode()) + " on " + activity.getClass().getSimpleName());
                                } catch (Throwable ignored) { }
                            }
                            try {
                                return m.invoke(orig, args);
                            } catch (InvocationTargetException ex) {
                                throw ex.getCause() != null ? ex.getCause() : ex;
                            }
                        }
                    });
            w.setCallback(proxy);
            synchronized (WRAPPED) { WRAPPED.put(w, Boolean.TRUE); }
        } catch (Throwable ignored) { }
    }

    private static float downX, downY;
    private static String downTarget = "";
    private static int pointers;

    /**
     * Every touch: what was under the finger is worked out when it goes down (the screen as it
     * was touched), and written when it comes up, with how long and how far it went.
     */
    private static void touch(Activity activity, MotionEvent e) {
        int act = e.getActionMasked();
        if (act == MotionEvent.ACTION_DOWN) {
            downX = e.getRawX();
            downY = e.getRawY();
            downAt = e.getEventTime();
            pointers = 1;
            downTarget = enabled() && tapsOn() ? target(activity, downX, downY) : "";
            watchTyping(activity);
        } else if (act == MotionEvent.ACTION_POINTER_DOWN) {
            pointers = Math.max(pointers, e.getPointerCount());
        } else if ((act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) && enabled() && tapsOn()) {
            float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
            long held = e.getEventTime() - downAt;
            String kind = act == MotionEvent.ACTION_CANCEL ? "CANCELLED"
                    : pointers > 1 ? "PINCH(" + pointers + ")"
                    : Math.hypot(dx, dy) > 40 ? "SWIPE " + (int) dx + "," + (int) dy
                    : held > 450 ? "LONGPRESS" : "TAP";
            event(kind, activity.getClass().getSimpleName() + " at " + (int) downX + "," + (int) downY + " (" + held + "ms)" + downTarget);
            Screens.later(activity, 900);
        }
    }

    /**
     * What a finger at x,y touches, as fully as can be read: the view chain, the view that takes
     * the press (first clickable one up the chain) with its label, the Compose item under the
     * finger, and the words written in the touched area.
     */
    private static String target(Activity activity, float x, float y) {
        List<View> roots = new java.util.ArrayList<>();
        try { if (Build.VERSION.SDK_INT >= 29) roots.addAll(android.view.inspector.WindowInspector.getGlobalWindowViews()); } catch (Throwable ignored) { }
        if (roots.isEmpty()) roots.add(activity.getWindow().getDecorView());
        View hit = null;
        // the top-most window first
        for (int i = roots.size() - 1; i >= 0 && hit == null; i--) {
            View r = roots.get(i);
            if (!r.isShown()) continue;
            hit = deepest(r, (int) x, (int) y, 0);
        }
        if (hit == null) return ": no view";
        StringBuilder out = new StringBuilder(": ");
        if (hit instanceof instafel.app.ui.ComposeCollapser) {
            // Instafel redraws this list with parts taken out: look in Instagram's own list
            instafel.app.ui.ComposeCollapser c = (instafel.app.ui.ComposeCollapser) hit;
            y = c.realY(y);
            out.append("[through Instafel's list twin] ");
            View under = deepest(c.host, (int) x, (int) y, 1);
            hit = under != null ? under : c.host;
        }
        View v = hit;
        for (int depth = 0; v != null && depth < 9; depth++) {
            if (depth > 0) out.append(" < ");
            out.append(Screens.describe(v));
            v = v.getParent() instanceof View ? (View) v.getParent() : null;
        }
        // the view that receives the press
        for (View p = hit; p != null; p = p.getParent() instanceof View ? (View) p.getParent() : null) {
            if (p.isClickable() || p.isLongClickable()) {
                out.append(" | pressed ").append(p.getClass().getSimpleName()).append('#').append(idName(p));
                CharSequence label = p.getContentDescription();
                if (label == null && p instanceof android.widget.TextView) label = ((android.widget.TextView) p).getText();
                if (label == null) label = firstWords(p, 0);
                if (label != null && label.length() > 0) out.append(" \"").append(Screens.cut(label)).append('"');
                break;
            }
        }
        // Compose: the smallest labelled item under the finger
        View host = null;
        for (View p = hit; p != null; p = p.getParent() instanceof View ? (View) p.getParent() : null) {
            if (p.getClass().getName().endsWith("AndroidComposeView")) { host = p; break; }
        }
        if (host != null) {
            instafel.app.ui.ComposeNodes.Node best = null, click = null;
            for (instafel.app.ui.ComposeNodes.Node n : instafel.app.ui.ComposeNodes.read(host)) {
                if (!n.bounds.contains((int) x, (int) y)) continue;
                int area = n.bounds.width() * n.bounds.height();
                if (!(n.text + n.desc).isEmpty() && (best == null || area < best.bounds.width() * best.bounds.height())) best = n;
                if (n.clickable && (click == null || area < click.bounds.width() * click.bounds.height())) click = n;
            }
            if (best != null) out.append(" | node \"").append(Screens.cut(best.text.isEmpty() ? best.desc : best.text)).append('"');
            if (click != null) out.append(" | compose button [").append(click.bounds.left).append(',').append(click.bounds.top).append(' ')
                    .append(click.bounds.width()).append('x').append(click.bounds.height()).append(']')
                    .append(click.desc.isEmpty() ? "" : " \"" + Screens.cut(click.desc) + "\"");
        }
        CharSequence words = firstWords(hit, 0);
        if (words != null && words.length() > 0) out.append(" | words \"").append(Screens.cut(words)).append('"');
        return out.toString();
    }

    /** The first words written in a view or below it. */
    private static CharSequence firstWords(View v, int depth) {
        if (v == null || depth > 6 || v.getVisibility() != View.VISIBLE) return null;
        if (v instanceof android.widget.TextView && ((android.widget.TextView) v).length() > 0) return ((android.widget.TextView) v).getText();
        if (v.getContentDescription() != null && v.getContentDescription().length() > 0) return v.getContentDescription();
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                CharSequence c = firstWords(g.getChildAt(i), depth + 1);
                if (c != null) return c;
            }
        }
        return null;
    }

    // ---- typing ---------------------------------------------------------------------------------

    private static final Map<View, Boolean> WATCHED = new WeakHashMap<>();

    /** Writes what is typed in the focused field (words only in deep mode, never in password fields). */
    private static void watchTyping(Activity activity) {
        View f = activity.getCurrentFocus();
        if (!(f instanceof android.widget.EditText)) {
            // focus moves after the tap: look again a moment later
            activity.getWindow().getDecorView().postDelayed(() -> {
                View g = activity.getCurrentFocus();
                if (g instanceof android.widget.EditText) attachTyping((android.widget.EditText) g);
            }, 400);
            return;
        }
        attachTyping((android.widget.EditText) f);
    }

    private static void attachTyping(final android.widget.EditText e) {
        synchronized (WATCHED) {
            if (WATCHED.containsKey(e)) return;
            WATCHED.put(e, Boolean.TRUE);
        }
        final String name = e.getClass().getSimpleName() + "#" + idName(e);
        final Runnable[] pending = new Runnable[1];
        e.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(android.text.Editable s) {
                if (pending[0] != null) e.removeCallbacks(pending[0]);
                pending[0] = () -> {
                    int type = e.getInputType() & android.text.InputType.TYPE_MASK_VARIATION;
                    boolean secret = type == android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                            || type == android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                            || type == android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD;
                    String what = secret || !deepFast() ? s.length() + " chars" : s.length() + " chars \"" + Screens.cut(s) + "\"";
                    event("TYPE", name + ": " + what);
                };
                e.postDelayed(pending[0], 900);
            }
        });
    }

    public static float lastDownX() { return downX; }
    public static float lastDownY() { return downY; }
    private static long downAt;

    private static void tap(Activity activity, String kind, float x, float y) {
        View root = activity.getWindow().getDecorView();
        View hit = deepest(root, (int) x, (int) y, 0);
        if (hit == null) { event(kind, "no view at " + (int) x + "," + (int) y); return; }
        StringBuilder chain = new StringBuilder();
        View v = hit;
        int depth = 0;
        while (v != null && depth < 9) {
            if (chain.length() > 0) chain.append(" < ");
            chain.append(Screens.describe(v));
            if (!(v.getParent() instanceof View)) break;
            v = (View) v.getParent();
            depth++;
        }
        String under = "";
        if (deepFast()) {
            View host = hit;
            for (View p = hit; p != null; p = p.getParent() instanceof View ? (View) p.getParent() : null) {
                if (p.getClass().getName().endsWith("AndroidComposeView")) { host = p; break; }
            }
            if (host.getClass().getName().endsWith("AndroidComposeView")) {
                instafel.app.ui.ComposeNodes.Node best = null;
                for (instafel.app.ui.ComposeNodes.Node n : instafel.app.ui.ComposeNodes.read(host)) {
                    if (!n.bounds.contains((int) x, (int) y)) continue;
                    if ((n.text + n.desc).isEmpty()) continue;
                    if (best == null || n.bounds.width() * n.bounds.height() < best.bounds.width() * best.bounds.height()) best = n;
                }
                if (best != null) under = " | node \"" + Screens.cut(best.text.isEmpty() ? best.desc : best.text) + "\"";
            } else if (hit instanceof android.widget.TextView) {
                under = " | text \"" + Screens.cut(((android.widget.TextView) hit).getText()) + "\"";
            }
        }
        event(kind, activity.getClass().getSimpleName() + " at " + (int) x + "," + (int) y + ": " + chain + under);
    }

    private static View deepest(View v, int x, int y, int level) {
        if (v == null || v.getVisibility() != View.VISIBLE || level > 60 || "ifl_layer".equals(v.getTag()) || "ifl_rec".equals(v.getTag())) return null;
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        Rect r = new Rect(loc[0], loc[1], loc[0] + v.getWidth(), loc[1] + v.getHeight());
        if (!r.contains(x, y)) return null;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = g.getChildCount() - 1; i >= 0; i--) {
                View hit = deepest(g.getChildAt(i), x, y, level + 1);
                if (hit != null) return hit;
            }
            // an empty layer over everything (Instagram's overlay container) is not what was
            // touched: let the search go on to the views under it
            if (level > 0 && !v.isClickable() && !v.isLongClickable() && v.getContentDescription() == null) return null;
        }
        return v;
    }

    public static String idNameOf(View v) {
        return v.getClass().getSimpleName() + "#" + idName(v);
    }

    static String idName(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return "-";
        try {
            return v.getResources().getResourceEntryName(id);
        } catch (Throwable t) {
            return "0x" + Integer.toHexString(id);
        }
    }

    // ---- saving -----------------------------------------------------------------------------------

    public static int size() {
        synchronized (BUFFER) { return BUFFER.size(); }
    }

    public static void clear() {
        synchronized (BUFFER) { BUFFER.clear(); }
    }

    static void note(String text) {
        event("NOTE", text);
    }

    /** The whole report as text. */
    static String report(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append("Instafel activity report\n");
        sb.append("Recorder build: ").append(BUILD).append('\n');
        sb.append("Time: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(new Date())).append('\n');
        try { sb.append("Instafel version: ").append(IflEnvironment.getIflVersion(context)).append('\n'); } catch (Throwable ignored) { }
        try { sb.append("Instagram version: ").append(IflEnvironment.getIgVersion(context)).append('\n'); } catch (Throwable ignored) { }
        sb.append("Android: ").append(Build.VERSION.RELEASE).append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Device: ").append(Build.BRAND).append(' ').append(Build.MODEL).append('\n');
        sb.append("Layout direction: ").append(context.getResources().getConfiguration().getLayoutDirection()).append('\n');
        sb.append("Deep trace: ").append(deep()).append('\n');
        try {
            Runtime rt = Runtime.getRuntime();
            sb.append("Memory: ").append((rt.totalMemory() - rt.freeMemory()) >> 20).append(" / ").append(rt.maxMemory() >> 20).append(" MB, threads ")
                    .append(Thread.activeCount()).append('\n');
        } catch (Throwable ignored) { }

        sb.append("\n== FEATURES ==\n");
        for (Map.Entry<String, String> e : instafel.app.ui.Overlay.status().entrySet()) sb.append(e.getKey()).append(": ").append(e.getValue()).append('\n');
        sb.append("voice sender ready: ").append(instafel.app.voice.VoiceBridge.isReady()).append('\n');
        sb.append("media links captured: ").append(instafel.app.media.UrlCatalog.snapshot(null).size()).append('\n');
        try {
            Map<String, ?> switches = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getAll();
            sb.append("switches: ").append(switches).append('\n');
        } catch (Throwable ignored) { }

        sb.append("\n== DIAGNOSTICS ==\n");
        for (Map.Entry<String, Long> e : Diag.counters().entrySet()) sb.append(e.getKey()).append(" = ").append(e.getValue()).append('\n');
        for (Map.Entry<String, String> e : Diag.notes().entrySet()) sb.append(e.getKey()).append(": ").append(e.getValue()).append('\n');

        sb.append("\n== PREVIOUS RUN (tail) ==\n").append(Journal.previous(context));
        sb.append("\n== EVENTS (oldest first) ==\n");
        synchronized (BUFFER) {
            for (String line : BUFFER) sb.append(line).append('\n');
        }
        sb.append("\n== APP LOG (this run").append(deep() ? ", everything" : ", warnings and errors").append(") ==\n").append(logTail());
        return sb.toString();
    }

    /** @return where the report was written, or null. */
    public static String export(Context context) {
        try {
            return CrashExporter.exportText(context, "instafel_trace_", report(context));
        } catch (Throwable t) {
            return null;
        }
    }

    /** This app's own warnings, errors and Instafel lines, with secrets cut out. */
    private static String logTail() {
        StringBuilder sb = new StringBuilder();
        Process p = null;
        try {
            boolean deep = deep();
            // this run only (the log kept crashes of days ago); everything in deep mode
            p = Runtime.getRuntime().exec(new String[]{"logcat", "-d", "-t", deep ? "6000" : "2500", "-v", "time",
                    "--pid=" + android.os.Process.myPid()});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = r.readLine()) != null) {
                if (deep || line.contains(" W/") || line.contains(" E/") || line.contains(" F/") || line.toLowerCase(Locale.US).contains("instafel")) {
                    sb.append(Redact.line(line)).append('\n');
                }
            }
        } catch (Throwable t) {
            sb.append("(log unavailable: ").append(t.getClass().getSimpleName()).append(")\n");
        } finally {
            if (p != null) try { p.destroy(); } catch (Throwable ignored) { }
        }
        return sb.toString();
    }
}
