package instafel.app.ui;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Reads what a Jetpack Compose area shows. Compose draws without Android views, so the only public
 * way in is the accessibility node provider of its host view.
 */
public final class ComposeNodes {
    public static final class Node {
        public final Rect bounds = new Rect();
        public String text = "";
        public String desc = "";
        public boolean clickable;
        int id;
    }

    /**
     * Compose numbers its nodes from one counter that only grows, so after long use they can be very
     * high. Search the whole range once, then only around where nodes were found: {first, last, time}.
     */
    private static final WeakHashMap<View, long[]> RANGE = new WeakHashMap<>();
    private static final int END = 300_000;

    private ComposeNodes() {}

    /** The Compose host view at or under this view, or null. */
    public static View host(View v) {
        if (v == null) return null;
        if (v.getClass().getName().endsWith("AndroidComposeView")) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View found = host(g.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    public static List<Node> read(View under) {
        List<Node> out = new ArrayList<>();
        try {
            View host = host(under);
            if (host == null) return out;
            AccessibilityNodeProvider provider = host.getAccessibilityNodeProvider();
            if (provider == null) return out;
            long[] known = RANGE.get(host);
            long now = android.os.SystemClock.uptimeMillis();
            if (known != null && known[0] >= 0) {
                scan(provider, (int) Math.max(0, known[0] - 500), (int) known[1] + 1500, out);
            }
            // nothing there any more (or first look): search everything, at most every few seconds
            if (out.isEmpty() && (known == null || now - known[2] > 4000)) {
                RANGE.put(host, new long[]{-1, -1, now});
                scan(provider, 0, END, out);
            }
            if (!out.isEmpty()) {
                int first = Integer.MAX_VALUE, last = 0;
                for (Node n : out) {
                    first = Math.min(first, n.id);
                    last = Math.max(last, n.id);
                }
                RANGE.put(host, new long[]{first, last, now});
            }
        } catch (Throwable t) {
            instafel.app.diag.Diag.note("compose.error", String.valueOf(t));
        }
        return out;
    }

    private static void scan(AccessibilityNodeProvider provider, int from, int to, List<Node> out) {
        int limit = Math.min(to, END);
        for (int id = from; id < limit && out.size() < 250; id++) {
            AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
            if (info == null) continue;
            if (id + 1500 > limit) limit = Math.min(id + 1500, END);
            if (!info.isVisibleToUser()) continue;
            Node n = new Node();
            n.id = id;
            info.getBoundsInScreen(n.bounds);
            if (info.getText() != null) n.text = info.getText().toString();
            if (info.getContentDescription() != null) n.desc = info.getContentDescription().toString();
            n.clickable = info.isClickable();
            out.add(n);
        }
    }
}
