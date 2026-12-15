package instafel.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.KeyguardManager;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import instafel.app.R;
import instafel.app.diag.Diag;
import instafel.app.features.HiddenChats;

/**
 * Hidden chats on screen:
 *  - in the chat list and in the inbox search, a hidden chat's row is covered (name, picture and
 *    last message cannot be seen, and it cannot be tapped). Each cover follows its row on every
 *    frame by asking Compose for that one row's position;
 *  - typing the secret code into the inbox search opens the hidden chats, after the fingerprint
 *    or the phone's screen lock;
 *  - "Hide chat" in a chat's long-press menu (added by MenuExtras through {@link #nameAt}).
 */
public final class HiddenChatsUi {
    private static boolean installed;
    private static final WeakHashMap<Activity, Tracker> TRACKERS = new WeakHashMap<>();
    private static final WeakHashMap<EditText, Boolean> WATCHED = new WeakHashMap<>();
    /** A hidden chat the user chose to open: not covered in the search results meanwhile. */
    private static String revealed;

    private HiddenChatsUi() {}

    public static void start(Application app) {
        if (installed) return;
        installed = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) {
                if (a.getClass().getName().startsWith("instafel.")) return;
                if (TRACKERS.containsKey(a)) return;
                Tracker t = new Tracker(a);
                TRACKERS.put(a, t);
                a.getWindow().getDecorView().getViewTreeObserver().addOnPreDrawListener(t);
            }
            @Override public void onActivityDestroyed(Activity a) {
                Tracker t = TRACKERS.remove(a);
                if (t != null) {
                    try {
                        a.getWindow().getDecorView().getViewTreeObserver().removeOnPreDrawListener(t);
                    } catch (Throwable ignored) { }
                }
                if (a.getClass().getName().endsWith("ModalActivity")) revealed = null;
            }
            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
        });
    }

    // ---- the chat under the finger (for "Hide chat") -------------------------------------------------

    /** The name of the chat row at this height in the chat list or search, or "". */
    /** Pixels the collapsed list moved the finger's row by, for the gesture in progress. */
    static volatile int touchShift;

    public static String nameAt(Activity a, int y) {
        y += touchShift; // the list is drawn with hidden rows taken out: map back to the real row
        View decor = a.getWindow().getDecorView();
        for (View host : hosts(a, decor)) {
            List<ComposeNodes.Node> nodes = ComposeNodes.read(host);
            for (ComposeNodes.Node row : rows(host, nodes)) {
                if (y < row.bounds.top || y > row.bounds.bottom) continue;
                ComposeNodes.Node title = null;
                for (ComposeNodes.Node n : nodes) {
                    if (n.text.isEmpty() || !row.bounds.contains(n.bounds) || n == row) continue;
                    if (title == null || n.bounds.top < title.bounds.top) title = n;
                }
                return title != null ? title.text.trim() : "";
            }
        }
        return "";
    }

    /** True while a chat list or inbox search is on screen (so "Hide chat" belongs in the menu). */
    public static boolean inChatList(Activity a) {
        return !hosts(a, a.getWindow().getDecorView()).isEmpty();
    }

    public static void hideFromMenu(Activity a, String name) {
        if (name == null || name.isEmpty()) {
            Toast.makeText(a, Txt.s(R.string.ifl_hidden_noname), Toast.LENGTH_LONG).show();
            return;
        }
        try {
            a.onBackPressed(); // close Instagram's menu
        } catch (Throwable ignored) { }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setMessage(Txt.s(R.string.ifl_hidden_confirm, name))
                .setPositiveButton(Txt.s(R.string.ifl_hidden_hide), (d, w) -> {
                    HiddenChats.hide(a, name);
                    Toast.makeText(a, Txt.s(R.string.ifl_hidden_done, name, HiddenChats.code(a)), Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(Txt.s(android.R.string.cancel), null)
                .show();
    }

    // ---- where chat rows are ------------------------------------------------------------------------

    private static int id(Activity a, String name) {
        return MenuExtras.id(a, name);
    }

    /** Compose views that hold chat rows: the chat list, and each row of the inbox search. */
    private static List<View> hosts(Activity a, View decor) {
        List<View> out = new ArrayList<>();
        int listId = id(a, "list_container"), inbox = id(a, "direct_inbox_action_bar");
        if (listId != 0 && inbox != 0 && decor.findViewById(inbox) != null && decor.findViewById(inbox).isShown()) {
            View l = decor.findViewById(listId);
            // Instagram 459 gives every inbox row its own ComposeView inside a RecyclerView;
            // older builds drew the whole list in one. Collect them all, so a long-press on any
            // row finds its name (only the first row was read before: "couldn't read the name").
            if (l != null && l.isShown()) collectHosts(l, out);
        }
        int search = id(a, "search_results_container");
        View s = search == 0 ? null : decor.findViewById(search);
        if (s != null && s.isShown()) collectHosts(s, out);
        return out;
    }

    private static void collectHosts(View v, List<View> out) {
        if (v.getClass().getName().endsWith("AndroidComposeView")) {
            if (v.isShown()) out.add(v);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collectHosts(g.getChildAt(i), out);
        }
    }

    /** Chat rows: clickable nodes nearly as wide as the list and about a row high. */
    private static List<ComposeNodes.Node> rows(View host, List<ComposeNodes.Node> nodes) {
        List<ComposeNodes.Node> out = new ArrayList<>();
        float d = host.getResources().getDisplayMetrics().density;
        int w = host.getWidth();
        int[] at = new int[2];
        host.getLocationOnScreen(at);
        for (ComposeNodes.Node n : nodes) {
            if (rowShaped(n.bounds, at[0], w, d) && n.clickable) out.add(n);
        }
        return out;
    }

    /**
     * A chat row spans the list from edge to edge and is about one row high. The search field
     * (inset on both sides) and bigger containers are not rows: covering them once hid the search
     * bar and, stretched over the screen, swallowed every tap.
     */
    private static boolean rowShaped(Rect b, int hostLeft, int hostWidth, float d) {
        if (b.width() < hostWidth * 0.95f) return false;
        if (Math.abs(b.left - hostLeft) > 8 * d) return false;
        return b.height() >= 48 * d && b.height() <= 140 * d;
    }

    private static String rowText(ComposeNodes.Node row, List<ComposeNodes.Node> nodes) {
        StringBuilder sb = new StringBuilder(row.desc).append('\n').append(row.text);
        for (ComposeNodes.Node n : nodes) {
            if (n != row && row.bounds.contains(n.bounds)) sb.append('\n').append(n.text).append(' ').append(n.desc);
        }
        return sb.toString();
    }

    // ---- covering hidden rows --------------------------------------------------------------------

    private static final class Collapser extends View {
        final View host;
        final int background;
        private final List<int[]> cut = new ArrayList<>();
        private int gestureShift;

        Collapser(Activity a, View host, int background) {
            super(a);
            this.host = host;
            this.background = background;
            host.setAlpha(0f);
        }

        void update(List<int[]> ranges, float x, float y) {
            String before = key();
            float bx = getTranslationX(), by = getTranslationY();
            cut.clear();
            java.util.Collections.sort(ranges, (p, q) -> Integer.compare(p[0], q[0]));
            for (int[] r : ranges) {
                int t = Math.max(0, r[0]), b = Math.min(host.getHeight(), r[1]);
                if (b <= t) continue;
                if (!cut.isEmpty() && t <= cut.get(cut.size() - 1)[1]) cut.get(cut.size() - 1)[1] = Math.max(b, cut.get(cut.size() - 1)[1]);
                else cut.add(new int[]{t, b});
            }
            ViewGroup.LayoutParams lp = getLayoutParams();
            if (lp != null && (lp.width != host.getWidth() || lp.height != host.getHeight())) {
                lp.width = host.getWidth();
                lp.height = host.getHeight();
                setLayoutParams(lp);
            }
            setTranslationX(x);
            setTranslationY(y);
            setVisibility(VISIBLE);
            if (host.getAlpha() != 0f) host.setAlpha(0f);
            // redraw only when Instagram's list changed (drawing it clears its dirty mark) or the cut moved
            if (host.isDirty() || !before.equals(key()) || bx != x || by != y) invalidate();
        }

        private String key() {
            StringBuilder b = new StringBuilder();
            for (int[] r : cut) b.append(r[0]).append('-').append(r[1]).append(',');
            return b.toString();
        }

        void release() {
            host.setAlpha(1f);
            HiddenChatsUi.touchShift = 0;
            if (getParent() instanceof ViewGroup) ((ViewGroup) getParent()).removeView(this);
        }

        @Override protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            canvas.drawColor(background);
            int from = 0, shift = 0;
            for (int i = 0; i <= cut.size(); i++) {
                int to = i < cut.size() ? cut.get(i)[0] : h;
                if (to > from) {
                    canvas.save();
                    canvas.clipRect(0, from - shift, w, to - shift);
                    canvas.translate(0, -shift);
                    host.draw(canvas);
                    canvas.restore();
                }
                if (i < cut.size()) {
                    shift += cut.get(i)[1] - cut.get(i)[0];
                    from = cut.get(i)[1];
                }
            }
        }

        /** Where a point on the collapsed list really is in Instagram's list. */
        private int shiftAt(float y) {
            int shift = 0;
            for (int[] r : cut) {
                if (y + shift >= r[0]) shift += r[1] - r[0];
                else break;
            }
            return shift;
        }

        @Override public boolean dispatchTouchEvent(android.view.MotionEvent ev) {
            if (ev.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                gestureShift = shiftAt(ev.getY());
                HiddenChatsUi.touchShift = gestureShift;
            }
            android.view.MotionEvent e = android.view.MotionEvent.obtain(ev);
            e.offsetLocation(0, gestureShift);
            boolean r = host.dispatchTouchEvent(e);
            e.recycle();
            return r || true;
        }
    }

    private static final class Cover {
        final View host;
        final int id;
        final View view;
        /** A row of the chats list itself (collapsed), not of search results (covered). */
        boolean inList;

        Cover(View host, int id, View view) {
            this.host = host;
            this.id = id;
            this.view = view;
        }
    }

    private static final class Tracker implements ViewTreeObserver.OnPreDrawListener {
        final Activity a;
        FrameLayout layer;
        final List<Cover> covers = new ArrayList<>();
        long lastScan;
        final Rect r = new Rect();
        final int[] origin = new int[2];
        int color = 0xFF000000;

        Tracker(Activity a) {
            this.a = a;
            TypedValue tv = new TypedValue();
            if (a.getTheme().resolveAttribute(android.R.attr.colorBackground, tv, true) && tv.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) color = tv.data | 0xFF000000;
        }

        @Override public boolean onPreDraw() {
            try {
                watchSearch();
                if (HiddenChats.names().isEmpty()) {
                    clear();
                    return true;
                }
                View decor = a.getWindow().getDecorView();
                boolean lost = false;
                if (layer != null) layer.getLocationOnScreen(origin);
                for (Cover c : covers) {
                    if (c.host.isShown() && ComposeNodes.boundsOf(c.host, c.id, r) && fits(c.host, r)) place(c.view, r);
                    else {
                        c.view.setVisibility(View.GONE);
                        lost = true;
                    }
                }
                collapse();
                long now = SystemClock.uptimeMillis();
                if (lost || now - lastScan > 250) {
                    lastScan = now;
                    scan(decor);
                }
            } catch (Throwable t) {
                Diag.note("hidden.error", String.valueOf(t));
            }
            return true;
        }

        private final Rect hostRect = new Rect();

        // ---- collapsing: the list is redrawn with hidden rows cut out --------------------------

        Collapser collapser;

        /**
         * When Instagram draws the whole inbox as one Compose view, a row cannot be removed from
         * it. So the view is made transparent and a twin draws it again in slices, skipping the
         * hidden rows and closing the gap, and passes touches on at the matching place. It looks
         * and works like the chats were never in the list.
         */
        private void collapse() {
            View host = null;
            List<int[]> cut = new ArrayList<>();
            int[] at = new int[2];
            for (Cover c : covers) {
                if (c.view.getVisibility() != View.VISIBLE || !c.inList) continue;
                if (host == null) { host = c.host; host.getLocationOnScreen(at); }
                if (c.host != host) continue;
                float top = c.view.getTranslationY() + origin[1] - at[1];
                cut.add(new int[]{Math.round(top), Math.round(top) + c.view.getHeight()});
            }
            if (host == null || cut.isEmpty()) {
                if (collapser != null) { collapser.release(); collapser = null; }
                return;
            }
            for (Cover c : covers) if (c.inList && c.host == host) c.view.setVisibility(View.INVISIBLE);
            if (collapser == null || collapser.host != host) {
                if (collapser != null) collapser.release();
                ensureLayer(a.getWindow().getDecorView());
                collapser = new Collapser(a, host, color);
                layer.addView(collapser, 0, new FrameLayout.LayoutParams(host.getWidth(), host.getHeight()));
            }
            collapser.update(cut, at[0] - origin[0], at[1] - origin[1]);
        }

        /** The node is still a row of this list (ids can be reused), clipped to the visible list. */
        private boolean fits(View host, Rect at) {
            if (!host.getGlobalVisibleRect(hostRect)) return false;
            float d = host.getResources().getDisplayMetrics().density;
            int[] loc = new int[2];
            host.getLocationOnScreen(loc);
            if (!rowShaped(at, loc[0], host.getWidth(), d) && !(at.height() < 48 * d && at.width() >= host.getWidth() * 0.95f)) return false;
            if (!at.intersect(hostRect)) return false;
            return at.height() > 0;
        }

        private void place(View v, Rect at) {
            v.setVisibility(View.VISIBLE);
            v.setTranslationX(at.left - origin[0]);
            v.setTranslationY(at.top - origin[1]);
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp.width != at.width() || lp.height != at.height()) {
                lp.width = at.width();
                lp.height = at.height();
                v.setLayoutParams(lp);
            }
        }

        /** Rows folded to no height, with the hidden name they showed. */
        private final java.util.WeakHashMap<View, int[]> folded = new java.util.WeakHashMap<>();

        /** The view a RecyclerView holds for this row, when every row is its own ComposeView. */
        private View recyclerRow(View host) {
            View child = host;
            for (Object p = host.getParent(); p instanceof View; p = ((View) p).getParent()) {
                if (p.getClass().getName().contains("RecyclerView")) return child;
                child = (View) p;
            }
            return null;
        }

        /**
         * Rows that are their own RecyclerView item are folded to no height, like Instagram never
         * listed them: no gap and nothing to cover. A recycled row that now shows another chat is
         * given its height back, read from the row's semantics even while it is folded.
         */
        private boolean foldRows(List<View> hosts) {
            boolean changed = false;
            for (View host : hosts) {
                View row = recyclerRow(host);
                if (row == null) continue;
                List<ComposeNodes.Node> nodes = ComposeNodes.readAny(host);
                StringBuilder all = new StringBuilder();
                for (ComposeNodes.Node n : nodes) all.append(n.text).append('\n').append(n.desc).append('\n');
                String who = nodes.isEmpty() ? null : HiddenChats.match(all.toString());
                if (who != null && revealed != null && who.equalsIgnoreCase(revealed)) who = null;
                boolean isFolded = folded.containsKey(row);
                if (who != null && !isFolded) { fold(row); changed = true; }
                else if (who == null && isFolded && !nodes.isEmpty()) { unfold(row); changed = true; }
            }
            // rows whose chat was unhidden
            if (HiddenChats.names().isEmpty()) for (View r : new ArrayList<>(folded.keySet())) { unfold(r); changed = true; }
            return changed;
        }

        private void fold(View row) {
            ViewGroup.LayoutParams lp = row.getLayoutParams();
            if (lp == null) return;
            int[] old = {lp.height, 0, 0};
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) lp;
                old[1] = m.topMargin; old[2] = m.bottomMargin;
                m.topMargin = 0; m.bottomMargin = 0;
            }
            folded.put(row, old);
            lp.height = 0;
            row.setLayoutParams(lp);
            Diag.note("hidden.fold", "folded rows: " + folded.size());
        }

        private void unfold(View row) {
            int[] old = folded.remove(row);
            ViewGroup.LayoutParams lp = row.getLayoutParams();
            if (old == null || lp == null) return;
            lp.height = old[0];
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) lp).topMargin = old[1];
                ((ViewGroup.MarginLayoutParams) lp).bottomMargin = old[2];
            }
            row.setLayoutParams(lp);
        }

        private void scan(View decor) {
            List<View> hosts = hosts(a, decor);
            foldRows(hosts);
            List<Cover> want = new ArrayList<>();
            for (View host : hosts) {
                if (recyclerRow(host) != null) continue; // folded instead of covered
                List<ComposeNodes.Node> nodes = ComposeNodes.read(host);
                for (ComposeNodes.Node row : rows(host, nodes)) {
                    String who = HiddenChats.match(rowText(row, nodes));
                    if (who == null) continue;
                    if (revealed != null && HiddenChats.isHidden(revealed) && who.equalsIgnoreCase(revealed)) continue;
                    want.add(new Cover(host, row.id, null));
                }
            }
            if (want.isEmpty() && covers.isEmpty()) return;
            // reuse cover views
            ensureLayer(decor);
            layer.getLocationOnScreen(origin);
            List<Cover> next = new ArrayList<>();
            for (int i = 0; i < want.size(); i++) {
                View v;
                if (i < covers.size()) v = covers.get(i).view;
                else {
                    v = new View(a);
                    v.setBackgroundColor(color);
                    v.setClickable(true);  // the hidden row cannot be opened by a tap
                    v.setLongClickable(true);
                    v.setOnLongClickListener(x -> true);
                    layer.addView(v, new FrameLayout.LayoutParams(1, 1));
                }
                Cover c = new Cover(want.get(i).host, want.get(i).id, v);
                c.inList = inChatsList(c.host);
                if (ComposeNodes.boundsOf(c.host, c.id, r) && fits(c.host, r)) place(v, r);
                else v.setVisibility(View.GONE);
                next.add(c);
            }
            for (int i = want.size(); i < covers.size(); i++) layer.removeView(covers.get(i).view);
            covers.clear();
            covers.addAll(next);
        }

        /** Inside the inbox's list_container (not the search results). */
        private boolean inChatsList(View host) {
            int list = id(a, "list_container");
            for (Object p = host; p instanceof View; p = ((View) p).getParent()) {
                if (((View) p).getId() == list) return true;
            }
            return false;
        }

        private void ensureLayer(View decor) {
            if (layer != null && layer.getParent() == decor) return;
            layer = new FrameLayout(a);
            layer.setClickable(false);
            ((ViewGroup) decor).addView(layer, new FrameLayout.LayoutParams(-1, -1));
            covers.clear();
        }

        private void clear() {
            if (collapser != null) { collapser.release(); collapser = null; }
            if (layer != null) layer.removeAllViews();
            covers.clear();
            for (View r : new ArrayList<>(folded.keySet())) unfold(r);
        }

        /** The inbox search field: the secret code opens the hidden chats. */
        private void watchSearch() {
            int sid = id(a, "search_bar_real_field");
            View v = sid == 0 ? null : a.getWindow().getDecorView().findViewById(sid);
            if (!(v instanceof EditText) || WATCHED.containsKey(v)) return;
            final EditText field = (EditText) v;
            WATCHED.put(field, Boolean.TRUE);
            Diag.note("hidden.search", "watching the inbox search field");
            field.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) { }
                @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
                @Override public void afterTextChanged(Editable s) {
                    String code = clean(HiddenChats.code(a));
                    String typed = clean(s.toString());
                    if (typed.length() >= code.length() - 1) {
                        StringBuilder diff = new StringBuilder();
                        for (int k = 0; k < Math.min(typed.length(), code.length()); k++) {
                            if (typed.charAt(k) != code.charAt(k)) diff.append(k).append(':').append(Integer.toHexString(typed.charAt(k)))
                                    .append('/').append(Integer.toHexString(code.charAt(k))).append(' ');
                        }
                        Diag.note("hidden.search", "typed " + typed.length() + " chars, code " + code.length() + ", match=" + (typed.equals(code) || typed.equals(swapEnds(code))) + " diff=" + diff);
                    }
                    if (code.isEmpty() || !(typed.equals(code) || typed.equals(swapEnds(code)))) return;
                    field.post(() -> {
                        field.setText("");
                        unlock(a, () -> showHidden(a, field));
                    });
                }
            });
        }
    }

    /**
     * In a right-to-left field "..سيف" and "سيف.." look the same, so dots typed after the word
     * count as well as dots typed before it.
     */
    static String swapEnds(String code) {
        int i = 0;
        while (i < code.length() && !Character.isLetterOrDigit(code.charAt(i))) i++;
        if (i > 0) return code.substring(i) + code.substring(0, i);
        int j = code.length();
        while (j > 0 && !Character.isLetterOrDigit(code.charAt(j - 1))) j--;
        return code.substring(j) + code.substring(0, j);
    }

    /** Without spaces, direction marks and zero-width characters; Arabic and Latin dots alike. */
    static String clean(String s) {
        if (s == null) return "";
        return s.replaceAll("[\\s\\u200b-\\u200f\\u061c\\u2066-\\u2069\\ufeff]", "")
                .replace('\u06d4', '.').replace('\u3002', '.').replace('\u066b', '.').replace('\u066c', '.')
                .replace('\u2024', '.').replace('\u00b7', '.').replace('\u2022', '.').replace('\uff0e', '.')
                .replace('\u06cc', '\u064a').replace('\u0649', '\u064a').replace('\u06a9', '\u0643')
                .toLowerCase(java.util.Locale.ROOT).replace("\u0640", "");
    }

    // ---- the hidden chats list --------------------------------------------------------------------

    private static void showHidden(Activity a, EditText search) {
        final List<String> names = new ArrayList<>(HiddenChats.names());
        java.util.Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        AlertDialog.Builder b = new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Txt.s(R.string.ifl_hidden_title));
        if (names.isEmpty()) b.setMessage(Txt.s(R.string.ifl_hidden_empty));
        else b.setItems(names.toArray(new String[0]), (d, which) -> {
            String name = names.get(which);
            String[] acts = {Txt.s(R.string.ifl_hidden_open), Txt.s(R.string.ifl_hidden_unhide)};
            new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(name)
                    .setItems(acts, (d2, w2) -> {
                        if (w2 == 0) {
                            // show it in the search results, uncovered, so a tap opens it
                            revealed = name;
                            if (search != null) {
                                search.setText(name);
                                search.setSelection(search.length());
                            }
                        } else {
                            HiddenChats.unhide(a, name);
                            Toast.makeText(a, Txt.s(R.string.ifl_hidden_unhidden, name), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .show();
        });
        b.setNegativeButton(Txt.s(android.R.string.cancel), null).show();
    }

    /** Settings: change the code, mute or mask notifications, unhide everything. Behind the lock. */
    public static void settings(Activity a) {
        unlock(a, () -> {
            boolean mute = HiddenChats.mute(a);
            String[] items = {
                    Txt.s(R.string.ifl_hidden_code_change, HiddenChats.code(a)),
                    Txt.s(mute ? R.string.ifl_hidden_notif_mute : R.string.ifl_hidden_notif_mask),
                    Txt.s(R.string.ifl_hidden_unhide_all, HiddenChats.names().size())};
            new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Txt.s(R.string.ifl_hidden_title))
                    .setItems(items, (d, which) -> {
                        if (which == 0) changeCode(a);
                        else if (which == 1) {
                            HiddenChats.setMute(a, !mute);
                            Toast.makeText(a, Txt.s(!mute ? R.string.ifl_hidden_notif_mute : R.string.ifl_hidden_notif_mask), Toast.LENGTH_SHORT).show();
                        } else {
                            HiddenChats.unhideAll(a);
                            Toast.makeText(a, Txt.s(R.string.ifl_hidden_unhide_all, 0), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton(Txt.s(android.R.string.cancel), null)
                    .show();
        });
    }

    private static void changeCode(Activity a) {
        EditText e = new EditText(a);
        e.setText(HiddenChats.code(a));
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        int pad = Math.round(20 * a.getResources().getDisplayMetrics().density);
        FrameLayout box = new FrameLayout(a);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(e);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Txt.s(R.string.ifl_hidden_code_title))
                .setView(box)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String c = e.getText().toString().trim();
                    if (c.length() >= 3) HiddenChats.setCode(a, c);
                    else Toast.makeText(a, Txt.s(R.string.ifl_hidden_code_short), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // ---- fingerprint / screen lock -----------------------------------------------------------------

    static void unlock(Activity a, Runnable ok) {
        KeyguardManager km = (KeyguardManager) a.getSystemService(Context.KEYGUARD_SERVICE);
        boolean secure = km != null && km.isDeviceSecure();
        if (!secure) { // no lock on this phone: the secret code is the only key
            ok.run();
            return;
        }
        try {
            BiometricPrompt.Builder b = new BiometricPrompt.Builder(a).setTitle(Txt.s(R.string.ifl_hidden_title));
            if (Build.VERSION.SDK_INT >= 30) {
                b.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                b.setDeviceCredentialAllowed(true);
            }
            b.build().authenticate(new CancellationSignal(), a.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    ok.run();
                }

                @Override public void onAuthenticationError(int code, CharSequence msg) {
                    if (code != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED && code != BiometricPrompt.BIOMETRIC_ERROR_CANCELED) {
                        Toast.makeText(a, String.valueOf(msg), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } catch (Throwable t) {
            Diag.note("hidden.lock", String.valueOf(t));
            Toast.makeText(a, Txt.s(R.string.ifl_hidden_lock_failed), Toast.LENGTH_LONG).show();
        }
    }
}
