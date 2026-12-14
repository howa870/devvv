package instafel.app.ui;

import android.app.Activity;
import android.app.Application;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import instafel.app.diag.Diag;

/**
 * Buttons drawn over Instagram's window that stay glued to Instagram's own views: they are moved
 * right before every frame is drawn, so they scroll together with what they belong to.
 * Failures only hide the buttons.
 */
public abstract class Overlay {
    private static final long SCAN_MS = 120;

    /** One button and the Instagram view it follows. */
    public static final class Pin {
        public final ImageView button;
        public final View anchor;

        Pin(ImageView button, View anchor) {
            this.button = button;
            this.anchor = anchor;
        }
    }

    private final WeakHashMap<Activity, Screen> active = new WeakHashMap<>();
    private boolean installed;

    /** Views on this screen that should carry a button. */
    protected abstract void anchors(Screen screen, List<View> out);

    /** A new, unattached button for the given anchor. */
    protected abstract ImageView create(Screen screen, View anchor);

    /** Writes the button's position, relative to the layer, into out. False hides it. */
    protected abstract boolean place(Screen screen, View anchor, int size, int[] out);

    protected boolean enabled(Activity a) {
        return true;
    }

    protected int sizeDp() {
        return 34;
    }

    public void install(Application application) {
        if (installed) return;
        installed = true;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) { start(a); }
            @Override public void onActivityPaused(Activity a) { stop(a); }
            @Override public void onActivityDestroyed(Activity a) { stop(a); }
            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
        });
    }

    private void start(Activity a) {
        try {
            if (a.getClass().getName().startsWith("instafel.") || active.containsKey(a) || !enabled(a)) return;
            Screen s = new Screen(a);
            active.put(a, s);
            s.begin();
        } catch (Throwable t) {
            Diag.note("overlay.error", String.valueOf(t));
        }
    }

    private void stop(Activity a) {
        Screen s = active.remove(a);
        if (s != null) s.end();
    }

    public final class Screen implements ViewTreeObserver.OnPreDrawListener {
        public final Activity activity;
        public final View decor;
        public final FrameLayout layer;
        private final Map<View, Pin> pins = new HashMap<>();
        private final Map<String, Integer> ids = new HashMap<>();
        private final int[] origin = new int[2];
        private final int[] position = new int[2];
        private long lastScan;

        Screen(Activity a) {
            activity = a;
            decor = a.getWindow().getDecorView();
            layer = new FrameLayout(a);
            layer.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        }

        void begin() {
            ((ViewGroup) decor).addView(layer, new FrameLayout.LayoutParams(-1, -1));
            decor.getViewTreeObserver().addOnPreDrawListener(this);
        }

        void end() {
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnPreDrawListener(this);
            ((ViewGroup) decor).removeView(layer);
            pins.clear();
        }

        @Override public boolean onPreDraw() {
            try {
                long now = SystemClock.uptimeMillis();
                if (now - lastScan >= SCAN_MS) {
                    lastScan = now;
                    scan();
                }
                follow();
            } catch (Throwable t) {
                layer.setVisibility(View.GONE);
                Diag.note("overlay.error", String.valueOf(t));
            }
            return true;
        }

        private void scan() {
            java.util.ArrayList<View> found = new java.util.ArrayList<>();
            anchors(this, found);
            java.util.Iterator<Map.Entry<View, Pin>> it = pins.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, Pin> e = it.next();
                if (!found.contains(e.getKey())) {
                    layer.removeView(e.getValue().button);
                    it.remove();
                }
            }
            for (View anchor : found) {
                if (pins.containsKey(anchor)) continue;
                ImageView button = create(this, anchor);
                button.setElevation(dp(4));
                button.setVisibility(View.INVISIBLE);
                layer.addView(button, new FrameLayout.LayoutParams(dp(sizeDp()), dp(sizeDp())));
                pins.put(anchor, new Pin(button, anchor));
            }
        }

        private void follow() {
            layer.getLocationOnScreen(origin);
            int size = dp(sizeDp());
            for (Pin pin : pins.values()) {
                boolean show = pin.anchor.isAttachedToWindow() && pin.anchor.isShown()
                        && place(this, pin.anchor, size, position);
                if (show) {
                    pin.button.setTranslationX(position[0]);
                    pin.button.setTranslationY(position[1]);
                }
                pin.button.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
            }
        }

        /** The anchor's position relative to the layer. */
        public void locate(View anchor, int[] out) {
            anchor.getLocationOnScreen(out);
            out[0] -= origin[0];
            out[1] -= origin[1];
        }

        public int id(String name) {
            Integer cached = ids.get(name);
            if (cached == null) {
                cached = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
                ids.put(name, cached);
            }
            return cached;
        }

        /** Every visible view carrying one of these id names. */
        public void collect(View v, List<View> out, String... names) {
            if (v.getVisibility() != View.VISIBLE || v == layer) return;
            int vid = v.getId();
            if (vid != View.NO_ID && vid != 0) {
                for (String name : names) {
                    if (vid == id(name) && v.getGlobalVisibleRect(new Rect())) {
                        out.add(v);
                        break;
                    }
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), out, names);
            }
        }

        public View first(String... names) {
            java.util.ArrayList<View> out = new java.util.ArrayList<>();
            collect(decor, out, names);
            return out.isEmpty() ? null : out.get(0);
        }

        public int dp(int v) {
            return Math.round(v * activity.getResources().getDisplayMetrics().density);
        }
    }
}
