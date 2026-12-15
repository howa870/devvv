package instafel.app.media;

import android.app.Activity;
import android.app.Application;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.LinkedHashSet;

import instafel.app.diag.Diag;

/**
 * A small pink-red "@ n" tag under the username of a story that mentions accounts. Tapping it
 * lists them. Read from the story's sticker labels a few times a second, before frames are drawn.
 */
public final class StoryMentionBadge {
    private static boolean installed;
    private static final int COLOR = 0xFFF0355B;

    private StoryMentionBadge() {}

    public static void start(Application app) {
        if (installed) return;
        installed = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) {
                if (!a.getClass().getName().startsWith("com.instagram")) return;
                View decor = a.getWindow().getDecorView();
                if (decor.getTag(0x7f0f1f02) != null) return;
                Watcher w = new Watcher(a);
                decor.setTag(0x7f0f1f02, w);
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
        final int titleId, stickersId;
        TextView badge;
        long last;
        int shownCount = -1;
        final Rect r = new Rect();
        final int[] at = new int[2];

        Watcher(Activity a) {
            this.a = a;
            titleId = a.getResources().getIdentifier("reel_viewer_title", "id", a.getPackageName());
            stickersId = a.getResources().getIdentifier("reel_sticker_accessibility_container", "id", a.getPackageName());
        }

        @Override public boolean onPreDraw() {
            try {
                if (titleId == 0 || stickersId == 0) return true;
                View decor = a.getWindow().getDecorView();
                View title = decor.findViewById(titleId);
                if (title == null || !title.isShown() || !title.getGlobalVisibleRect(r)) {
                    hide();
                    return true;
                }
                long now = SystemClock.uptimeMillis();
                if (now - last < 450 && badge != null && badge.getVisibility() == View.VISIBLE) {
                    position(r);
                    return true;
                }
                if (now - last < 450) return true;
                last = now;
                View stickers = decor.findViewById(stickersId);
                LinkedHashSet<String> names = StoryTools.mentionNames(stickers);
                if (names.isEmpty()) { hide(); return true; }
                show(decor, names.size());
                position(r);
            } catch (Throwable t) {
                Diag.note("story.badge", "error: " + t);
            }
            return true;
        }

        private void show(View decor, int count) {
            if (badge == null || badge.getParent() == null) {
                badge = new TextView(a);
                badge.setTextColor(Color.WHITE);
                badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                badge.setGravity(Gravity.CENTER);
                int p = dp(6);
                badge.setPadding(p, dp(1), p, dp(2));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(COLOR);
                bg.setCornerRadius(dp(9));
                badge.setBackground(bg);
                badge.setOnClickListener(v -> {
                    View s = a.getWindow().getDecorView().findViewById(stickersId);
                    StoryTools.mentions(a, s);
                });
                ((ViewGroup) decor).addView(badge, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            if (count != shownCount) {
                badge.setText("@ " + count);
                shownCount = count;
                Diag.note("story.badge", "story mentions " + count);
            }
            badge.setVisibility(View.VISIBLE);
        }

        /** Right under the username, aligned to its start (right side in RTL). */
        private void position(Rect title) {
            if (badge == null) return;
            View decor = a.getWindow().getDecorView();
            decor.getLocationOnScreen(at);
            boolean rtl = decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            float x = rtl ? title.right - badge.getWidth() : title.left;
            badge.setTranslationX(x - at[0]);
            badge.setTranslationY(title.bottom - at[1] + dp(2));
        }

        private void hide() {
            if (badge != null) badge.setVisibility(View.GONE);
        }

        private int dp(int v) {
            return Math.round(v * a.getResources().getDisplayMetrics().density);
        }
    }
}
