package instafel.app.ui;

import android.graphics.Rect;
import java.util.function.Consumer;
import java.util.TreeSet;
import android.os.SystemClock;
import android.os.Looper;
import android.os.Handler;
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

    /** Compose numbers nodes from one counter that only grows, so ids are found once and kept. */
    private static final class State {
        final TreeSet<Integer> ids = new TreeSet<>();
        long found;
        boolean searching;
    }

    private static final WeakHashMap<View, State> STATES = new WeakHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int END = 300_000, CHUNK = 2500, AHEAD = 400;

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

    /** The nodes known now; cheap. A first or outdated host is searched in small pieces meanwhile. */
    /** How many accessibility-node queries we have asked Compose for, in all. The expensive call. */
    public static long queries;

    public static List<Node> read(View under) {
        long t0 = instafel.app.diag.Perf.begin();
        List<Node> out = new ArrayList<>();
        try {
            View host = host(under);
            AccessibilityNodeProvider provider = host == null ? null : host.getAccessibilityNodeProvider();
            if (provider == null) return out;
            State st = STATES.get(host);
            if (st == null) {
                st = new State();
                STATES.put(host, st);
                search(host, st, null);
                return out;
            }
            boolean lost = false;
            for (Integer id : new ArrayList<>(st.ids)) {
                if (!add(provider, id, out)) {
                    st.ids.remove(id);
                    lost = true;
                }
            }
            if (!st.ids.isEmpty()) {
                int last = st.ids.last();
                for (int id = last + 1; id <= last + AHEAD; id++) if (add(provider, id, out)) st.ids.add(id);
            }
            if ((lost || st.ids.isEmpty()) && SystemClock.uptimeMillis() - st.found > 3000) search(host, st, null);
        } catch (Throwable t) {
            instafel.app.diag.Diag.note("compose.error", String.valueOf(t));
        }
        instafel.app.diag.Perf.end("compose.read", t0);
        return out;
    }

    /** Searches the whole host again, then hands over what is there. */
    public static void fresh(View under, Consumer<List<Node>> done) {
        View host = host(under);
        if (host == null) {
            done.accept(new ArrayList<>());
            return;
        }
        State st = STATES.get(host);
        if (st == null) STATES.put(host, st = new State());
        State state = st;
        state.searching = false;
        search(host, state, () -> done.accept(read(host)));
    }

    private static void search(View host, State st, Runnable done) {
        if (st.searching) return;
        st.searching = true;
        st.found = SystemClock.uptimeMillis();
        TreeSet<Integer> found = new TreeSet<>();
        MAIN.post(new Runnable() {
            int next = 0;

            @Override public void run() {
                long tc = instafel.app.diag.Perf.begin();
                try {
                    AccessibilityNodeProvider provider = host.getAccessibilityNodeProvider();
                    for (int id = next; id < next + CHUNK; id++) {
                        AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
                        if (info != null) found.add(id);
                    }
                    queries += CHUNK;
                    next += CHUNK;
                    // stop well past the last node found, but look far enough when nothing was found yet
                    int enough = found.isEmpty() ? END : Math.min(END, found.last() + 30_000);
                    if (next < enough && host.isAttachedToWindow()) {
                        instafel.app.diag.Perf.end("compose.search", tc);
                        MAIN.post(this);
                        return;
                    }
                } catch (Throwable t) {
                    instafel.app.diag.Diag.note("compose.error", String.valueOf(t));
                }
                instafel.app.diag.Perf.end("compose.search", tc);
                instafel.app.diag.Diag.note("compose.lastSearch", "scanned " + next + " ids, found " + found.size());
                st.searching = false;
                st.ids.clear();
                st.ids.addAll(found);
                if (done != null) done.run();
            }
        });
    }

    private static boolean add(AccessibilityNodeProvider provider, int id, List<Node> out) {
        queries++;
        AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
        if (info == null) return false;
        if (info.isVisibleToUser() && out.size() < 250) {
            Node n = new Node();
            info.getBoundsInScreen(n.bounds);
            if (info.getText() != null) n.text = info.getText().toString();
            if (info.getContentDescription() != null) n.desc = info.getContentDescription().toString();
            n.clickable = info.isClickable();
            out.add(n);
        }
        return true;
    }
}
