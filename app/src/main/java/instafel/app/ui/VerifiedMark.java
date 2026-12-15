package instafel.app.ui;

import android.app.Activity;
import android.app.Application;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import instafel.app.diag.Diag;
import instafel.app.features.LocalBadge;

/**
 * The blue badge drawn next to the username in a profile's top bar, for the own account and the
 * accounts in verified_users.txt. Instagram leaves the little icon spot next to the title empty
 * however its data reads, so the badge is put there directly.
 */
public final class VerifiedMark {
    private static boolean installed;
    private static final Object TAG = "ifl_verified_mark";

    private VerifiedMark() {}

    public static void start(Application app) {
        if (installed) return;
        installed = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) {
                if (!a.getClass().getName().startsWith("com.instagram")) return;
                View decor = a.getWindow().getDecorView();
                if (decor.getTag(0x7f0f1f04) != null) return;
                Watcher w = new Watcher(a);
                decor.setTag(0x7f0f1f04, w);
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
        final int title, icons, noteField;
        long last;

        Watcher(Activity a) {
            this.a = a;
            title = a.getResources().getIdentifier("action_bar_title", "id", a.getPackageName());
            icons = a.getResources().getIdentifier("action_bar_little_icon_container", "id", a.getPackageName());
            noteField = a.getResources().getIdentifier("pog_bubble_text", "id", a.getPackageName());
        }

        private void longNotes(View decor) {
            if (noteField == 0) return;
            View n = decor.findViewById(noteField);
            if (n instanceof android.widget.EditText) lift((android.widget.EditText) n);
        }

        @Override public boolean onPreDraw() {
            long now = SystemClock.uptimeMillis();
            if (now - last < 250 || title == 0) return true;
            last = now;
            try {
                View decor = a.getWindow().getDecorView();
                longNotes(decor);
                View t = decor.findViewById(title);
                if (!(t instanceof TextView) || !t.isShown()) return true;
                ViewGroup holder = icons != 0 && t.getParent() instanceof ViewGroup
                        ? (ViewGroup) ((ViewGroup) t.getParent()).findViewById(icons) : null;
                if (holder == null && t.getParent() instanceof ViewGroup) holder = (ViewGroup) t.getParent();
                if (holder == null) return true;
                View mine = holder.findViewWithTag(TAG);
                boolean want = LocalBadge.shows(((TextView) t).getText().toString());
                // Instagram draws its own badge once its data says verified: never two badges
                if (want && hasOwnBadge(holder)) want = false;
                if (want && mine == null) {
                    ImageView iv = new ImageView(a);
                    iv.setTag(TAG);
                    iv.setImageDrawable(new Badge());
                    int size = Math.round(((TextView) t).getTextSize() * 0.85f);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
                    lp.setMarginStart(Math.round(4 * a.getResources().getDisplayMetrics().density));
                    lp.gravity = android.view.Gravity.CENTER_VERTICAL;
                    holder.addView(iv, lp);
                    if (holder.getVisibility() != View.VISIBLE) holder.setVisibility(View.VISIBLE);
                    Diag.note("badge.mark", "shown in the top bar");
                } else if (!want && mine != null) {
                    holder.removeView(mine);
                }
            } catch (Throwable e) {
                Diag.note("badge.mark", "error: " + e);
            }
            return true;
        }
    }

    /**
     * Instagram's note field stops at a set number of characters. Its length limits are lifted
     * to 10,000 (Instagram's servers may still refuse a long note).
     */
    private static final Object LONG = "ifl_long_note";

    static void lift(android.widget.EditText e) {
        if (e.getTag(0x7f0f1f05) == LONG) return;
        android.text.InputFilter[] fs = e.getFilters();
        List<android.text.InputFilter> keep = new java.util.ArrayList<>();
        int was = -1;
        for (android.text.InputFilter f : fs) {
            if (f instanceof android.text.InputFilter.LengthFilter) { was = ((android.text.InputFilter.LengthFilter) f).getMax(); continue; }
            keep.add(f);
        }
        keep.add(new android.text.InputFilter.LengthFilter(10_000));
        e.setFilters(keep.toArray(new android.text.InputFilter[0]));
        e.setTag(0x7f0f1f05, LONG);
        Diag.note("notes.limit", "lifted from " + was + " to 10000");
    }

    private static boolean hasOwnBadge(ViewGroup holder) {
        for (int i = 0; i < holder.getChildCount(); i++) {
            View c = holder.getChildAt(i);
            if (c.getTag() == TAG || c.getVisibility() != View.VISIBLE) continue;
            if (c instanceof ImageView && ((ImageView) c).getDrawable() != null) return true;
        }
        return false;
    }

    /** Instagram's blue scalloped badge with a white check. */
    public static final class Badge extends Drawable {
        private final Paint blue = new Paint(Paint.ANTI_ALIAS_FLAG), white = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        public Badge() {
            blue.setColor(0xFF0095F6);
            white.setColor(0xFFFFFFFF);
            white.setStyle(Paint.Style.STROKE);
            white.setStrokeCap(Paint.Cap.ROUND);
            white.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override public void draw(Canvas c) {
            float w = getBounds().width(), h = getBounds().height();
            float cx = getBounds().left + w / 2f, cy = getBounds().top + h / 2f, r = Math.min(w, h) / 2f;
            path.reset();
            int n = 16;
            for (int i = 0; i <= n; i++) {
                double ang = Math.PI * 2 * i / n - Math.PI / 2;
                float rr = (i % 2 == 0) ? r : r * 0.86f;
                float x = cx + (float) (Math.cos(ang) * rr), y = cy + (float) (Math.sin(ang) * rr);
                if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
            }
            path.close();
            c.drawPath(path, blue);
            white.setStrokeWidth(r * 0.2f);
            Path check = new Path();
            check.moveTo(cx - r * 0.38f, cy + r * 0.02f);
            check.lineTo(cx - r * 0.1f, cy + r * 0.3f);
            check.lineTo(cx + r * 0.42f, cy - r * 0.28f);
            c.drawPath(check, white);
        }

        @Override public void setAlpha(int alpha) { blue.setAlpha(alpha); white.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
