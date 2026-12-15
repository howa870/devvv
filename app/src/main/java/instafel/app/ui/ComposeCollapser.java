package instafel.app.ui;

import android.app.Activity;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Removes parts of a list that Instagram draws as one Compose view (the chats list, the settings
 * page). The view is made transparent and a twin draws it again in slices, leaving the cut parts
 * out and closing the gaps, and hands touches on at the matching place. Several features can cut
 * the same view: each one names its cuts with an owner key.
 */
public final class ComposeCollapser extends View {
    private static final Map<View, ComposeCollapser> BY_HOST = new WeakHashMap<>();
    /** Pixels the finger's row moved by in the last gesture on a collapsed list. */
    public static volatile int touchShift;

    public final View host;
    final int background;
    private final Map<String, List<int[]>> owners = new HashMap<>();
    private final List<int[]> cut = new ArrayList<>();
    private int gestureShift;
    private String drawnKey = "";

    private ComposeCollapser(Activity a, View host, int background) {
        super(a);
        this.host = host;
        this.background = background;
    }

    /**
     * Sets this owner's cuts (host coordinates, top/bottom pairs) for the host; an empty list
     * removes them. Call before every frame while they apply.
     */
    public static void set(Activity a, View host, String owner, List<int[]> cuts, int background) {
        ComposeCollapser c = BY_HOST.get(host);
        if (cuts == null || cuts.isEmpty()) {
            if (c != null) c.drop(owner);
            return;
        }
        ViewGroup root = (ViewGroup) a.getWindow().getDecorView();
        if (c == null || c.getParent() == null) {
            c = new ComposeCollapser(a, host, background);
            BY_HOST.put(host, c);
            root.addView(c, new FrameLayout.LayoutParams(host.getWidth(), host.getHeight()));
        }
        c.owners.put(owner, new ArrayList<>(cuts));
        c.update(root);
    }

    /** Forgets this owner's cuts on every host. */
    public static void clearOwner(String owner) {
        for (ComposeCollapser c : new ArrayList<>(BY_HOST.values())) c.drop(owner);
    }

    private void drop(String owner) {
        if (owners.remove(owner) == null) return;
        if (owners.isEmpty()) release();
        else if (getParent() instanceof ViewGroup) update((ViewGroup) getParent());
    }

    private void release() {
        host.setAlpha(1f);
        touchShift = 0;
        BY_HOST.remove(host);
        if (getParent() instanceof ViewGroup) ((ViewGroup) getParent()).removeView(this);
    }

    private void update(ViewGroup root) {
        if (!host.isAttachedToWindow() || !host.isShown()) { release(); return; }
        List<int[]> all = new ArrayList<>();
        for (List<int[]> l : owners.values()) all.addAll(l);
        all.sort((p, q) -> Integer.compare(p[0], q[0]));
        cut.clear();
        for (int[] r : all) {
            int t = Math.max(0, r[0]), b = Math.min(host.getHeight(), r[1]);
            if (b <= t) continue;
            if (!cut.isEmpty() && t <= cut.get(cut.size() - 1)[1]) cut.get(cut.size() - 1)[1] = Math.max(b, cut.get(cut.size() - 1)[1]);
            else cut.add(new int[]{t, b});
        }
        int[] at = new int[2], origin = new int[2];
        host.getLocationOnScreen(at);
        root.getLocationOnScreen(origin);
        ViewGroup.LayoutParams lp = getLayoutParams();
        if (lp != null && (lp.width != host.getWidth() || lp.height != host.getHeight())) {
            lp.width = host.getWidth();
            lp.height = host.getHeight();
            setLayoutParams(lp);
        }
        float x = at[0] - origin[0], y = at[1] - origin[1];
        StringBuilder k = new StringBuilder();
        for (int[] r : cut) k.append(r[0]).append('-').append(r[1]).append(',');
        String key = k.toString();
        boolean moved = getTranslationX() != x || getTranslationY() != y;
        setTranslationX(x);
        setTranslationY(y);
        setVisibility(VISIBLE);
        if (host.getAlpha() != 0f) host.setAlpha(0f);
        // redraw when Instagram's list changed (drawing it clears its dirty mark) or the cuts moved
        if (host.isDirty() || moved || !key.equals(drawnKey)) { drawnKey = key; invalidate(); }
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

    /** Where a screen point over this twin really is in Instagram's list (for the trace). */
    public float realY(float rawY) {
        int[] at = new int[2];
        getLocationOnScreen(at);
        return rawY + shiftAt(rawY - at[1]);
    }

    private int shiftAt(float y) {
        int shift = 0;
        for (int[] r : cut) {
            if (y + shift >= r[0]) shift += r[1] - r[0];
            else break;
        }
        return shift;
    }

    @Override public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
            gestureShift = shiftAt(ev.getY());
            touchShift = gestureShift;
        }
        MotionEvent e = MotionEvent.obtain(ev);
        e.offsetLocation(0, gestureShift);
        host.dispatchTouchEvent(e);
        e.recycle();
        return true;
    }
}
