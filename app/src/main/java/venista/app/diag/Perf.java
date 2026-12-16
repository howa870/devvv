package venista.app.diag;

import android.app.Activity;

/**
 * Tracking removed. This measured per-operation timings for diagnostics; it now measures and
 * records nothing. Stubs kept so timing call sites across the UI keep compiling.
 */
public final class Perf {
    private Perf() {}

    public static void enabled(boolean value) { /* no-op */ }

    public static long begin() { return 0L; }

    public static void end(String key, long begin) { /* no-op */ }

    public static void attach(Activity activity) { /* no-op */ }

    public static void detach(Activity activity) { /* no-op */ }

    public static String report() { return ""; }
}
