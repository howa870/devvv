package venista.app.diag;

import java.util.Map;
import java.util.TreeMap;

/**
 * Tracking removed. This was an in-app diagnostics counter/notes store; it now keeps nothing.
 * The methods remain as inert stubs so existing call sites compile. Real crashes are still
 * written to a local file by AppCrashHandler.
 */
public final class Diag {
    private Diag() {}

    public static void hit(String key) { /* no-op */ }

    public static void fail(String key, Throwable t) { /* no-op */ }

    public static void note(String key, String value) { /* no-op */ }

    public static long get(String key) { return 0L; }

    public static Map<String, Long> counters() { return new TreeMap<>(); }

    public static Map<String, String> notes() { return new TreeMap<>(); }
}
