package venista.app.media;

import android.app.Activity;
import android.app.Application;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;

import venista.app.trace.Trace;

/**
 * Places a single monochrome outline download button beside the Reel's Share button
 * (matching Instagram's native icon style and alpha, with no duplicates).
 * Falls back to the Like button row only if a build renames the share button id.
 */
public final class ReelDownloadButton {
    private static boolean installed;

    private ReelDownloadButton() {}

    public static void start(Application app) {
        if (installed) return;
        installed = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) {
                if (!a.getClass().getName().startsWith("com.instagram")) return;
                View decor = a.getWindow().getDecorView();
                if (decor.getTag(0x7f0f1f06) != null) return;
                Watcher w = new Watcher(a);
                decor.setTag(0x7f0f1f06, w);
                decor.getViewTreeObserver().addOnPreDrawListener(w);
            }
            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
    }

    private static final class Watcher implements ViewTreeObserver.OnPreDrawListener {
        final Activity a;
        final int ufi, share, clipsShare, shareAlt, like;
        ImageView button;
        boolean shownOnce;
        final Rect r = new Rect();
        final int[] at = new int[2], origin = new int[2];

        Watcher(Activity a) {
            this.a = a;
            String pkg = a.getPackageName();
            ufi = a.getResources().getIdentifier("clips_ufi_component", "id", pkg);
            share = a.getResources().getIdentifier("direct_share_button", "id", pkg);
            clipsShare = a.getResources().getIdentifier("clips_share_button", "id", pkg);
            shareAlt = a.getResources().getIdentifier("share_button", "id", pkg);
            like = a.getResources().getIdentifier("like_button", "id", pkg);
        }

        @Override public boolean onPreDraw() {
            try {
                if (ufi == 0) return true;
                ViewGroup decor = (ViewGroup) a.getWindow().getDecorView();
                View target = visibleAnchor(decor);
                if (target == null) { hide(); return true; }
                if (!shownOnce) { shownOnce = true; Trace.step("reel.button", "shown beside reel share button"); }
                target.getLocationOnScreen(at);
                decor.getLocationOnScreen(origin);
                int size = Math.max(dp(34), Math.round(target.getWidth() * 0.85f));
                if (button == null || button.getParent() == null) {
                    button = new ImageView(a);
                    button.setImageDrawable(new Icon(0xFFFFFFFF, true));
                    button.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
                    int pad = dp(5);
                    button.setPadding(pad, pad, pad, pad);
                    button.setContentDescription(venista.app.ui.Txt.s(venista.app.R.string.ifl_reel_save));
                    button.setOnClickListener(v -> {
                        Trace.event("ACT", "INSTAVION button: reel download");
                        MediaGrab.chooseVideo(a, "CLIPS");
                    });
                    decor.addView(button, new FrameLayout.LayoutParams(size, size));
                }
                ViewGroup.LayoutParams lp = button.getLayoutParams();
                if (lp.width != size) { lp.width = size; lp.height = size; button.setLayoutParams(lp); }
                boolean rtl = a.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                int gap = dp(6);
                float x = rtl
                        ? (at[0] - origin[0]) + target.getWidth() + gap
                        : (at[0] - origin[0]) - size - gap;
                // Keep comfortably within screen bounds.
                x = Math.max(dp(6), Math.min(x, decor.getWidth() - size - dp(6)));
                float y = (at[1] - origin[1]) + (target.getHeight() - size) / 2f;
                button.setTranslationX(x);
                button.setTranslationY(y);
                View column = (View) target.getParent();
                if (column != null && column.getParent() instanceof View) column = (View) column.getParent();
                button.setAlpha(column == null ? 1f : column.getAlpha() * target.getAlpha());
                button.setVisibility(View.VISIBLE);
            } catch (Throwable t) {
                venista.app.diag.Diag.fail("reel.button", t);
            }
            return true;
        }

        private View last;
        private long lastWalk;

        private View visibleAnchor(View root) {
            if (root.findViewById(ufi) == null) { last = null; return null; }
            long now = android.os.SystemClock.uptimeMillis();
            if (last != null && last.isAttachedToWindow() && last.isShown() && last.getGlobalVisibleRect(r)
                    && r.width() >= last.getWidth() * 0.85f && (now - lastWalk < 300)) return last;
            lastWalk = now;
            last = find(root, 0, true);
            if (last == null && like != 0) last = find(root, 0, false);
            return last;
        }

        private boolean matches(View v, boolean preferShare) {
            int id = v.getId();
            if (id == View.NO_ID || id == 0) return false;
            if (preferShare) return id == share || id == clipsShare || id == shareAlt;
            return id == like;
        }

        private View find(View v, int depth, boolean preferShare) {
            if (depth > 90 || v.getVisibility() != View.VISIBLE || v == button) return null;
            if (matches(v, preferShare) && underUfi(v)
                    && v.getGlobalVisibleRect(r) && r.width() >= v.getWidth() * 0.85f && r.height() >= v.getHeight() * 0.85f) {
                return v;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View f = find(g.getChildAt(i), depth + 1, preferShare);
                    if (f != null) return f;
                }
            }
            return null;
        }

        private void hide() {
            if (button != null) button.setVisibility(View.GONE);
        }

        private boolean underUfi(View v) {
            Object p = v.getParent();
            for (int i = 0; i < 6 && p instanceof View; i++, p = ((View) p).getParent()) {
                if (((View) p).getId() == ufi) return true;
            }
            return false;
        }

        private int dp(int v) {
            return Math.round(v * a.getResources().getDisplayMetrics().density);
        }
    }

    /** Clean Instagram-native outline download arrow over a tray. */
    static final class Icon extends Drawable {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final boolean shadow;

        Icon() {
            this(0xFFFFFFFF, true);
        }

        Icon(int color, boolean shadow) {
            this.shadow = shadow;
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override public void draw(Canvas c) {
            Rect b = getBounds();
            float s = Math.min(b.width(), b.height());
            float x = b.left + b.width() / 2f, y0 = b.top + (b.height() - s) / 2f;
            p.setStrokeWidth(s * 0.085f);
            if (shadow) p.setShadowLayer(s * 0.055f, 0, s * 0.018f, 0x66000000);
            else p.clearShadowLayer();
            path.reset();
            path.moveTo(x, y0 + s * 0.14f);
            path.lineTo(x, y0 + s * 0.62f);
            path.moveTo(x - s * 0.22f, y0 + s * 0.42f);
            path.lineTo(x, y0 + s * 0.64f);
            path.lineTo(x + s * 0.22f, y0 + s * 0.42f);
            path.moveTo(x - s * 0.36f, y0 + s * 0.66f);
            path.lineTo(x - s * 0.36f, y0 + s * 0.84f);
            path.lineTo(x + s * 0.36f, y0 + s * 0.84f);
            path.lineTo(x + s * 0.36f, y0 + s * 0.66f);
            c.drawPath(path, p);
        }

        @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
