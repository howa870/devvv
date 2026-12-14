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
    }

    /** Node ids only grow, so remember how far they reached in each host. */
    private static final WeakHashMap<View, Integer> REACH = new WeakHashMap<>();
    private static int highest = 2000;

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
            Integer reach = REACH.get(host);
            int limit = Math.min(Math.max(highest, reach == null ? 0 : reach) + 1500, 120_000);
            int last = 0;
            for (int id = 0; id < limit && out.size() < 250; id++) {
                AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
                if (info == null) continue;
                last = id;
                if (!info.isVisibleToUser()) continue;
                Node n = new Node();
                info.getBoundsInScreen(n.bounds);
                if (info.getText() != null) n.text = info.getText().toString();
                if (info.getContentDescription() != null) n.desc = info.getContentDescription().toString();
                n.clickable = info.isClickable();
                out.add(n);
                if (id + 1500 > limit) limit = Math.min(id + 1500, 120_000);
            }
            REACH.put(host, last);
            if (last > highest) highest = last;
        } catch (Throwable t) {
            instafel.app.diag.Diag.note("compose.error", String.valueOf(t));
        }
        return out;
    }
}
