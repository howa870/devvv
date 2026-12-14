package instafel.app.ui;

import android.app.Activity;
import android.app.Application;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.WeakHashMap;

import instafel.app.R;
import instafel.app.diag.Diag;
import instafel.app.utils.InitializeInstafel;

/**
 * Settings button at the top of Instagram's home page. It is drawn over the window, so no
 * Instagram layout is modified. Every failure only hides the button.
 */
public final class HomeButton {
    private static final long SCAN_MS = 400;
    private static final String MAIN_ACTIVITY = "com.instagram.mainactivity.InstagramMainActivity";
    private static final WeakHashMap<Activity, Controller> ACTIVE = new WeakHashMap<>();
    private static boolean installed;

    private HomeButton() {}

    public static void install(Application application) {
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

    private static void start(Activity a) {
        try {
            if (!MAIN_ACTIVITY.equals(a.getClass().getName()) || ACTIVE.containsKey(a)) return;
            Controller c = new Controller(a);
            ACTIVE.put(a, c);
            c.begin();
        } catch (Throwable t) {
            Diag.note("home.error", String.valueOf(t));
        }
    }

    private static void stop(Activity a) {
        Controller c = ACTIVE.remove(a);
        if (c != null) c.end();
    }

    private static final class Controller implements Runnable {
        private final Activity activity;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final ImageView button;
        private final int idFeedTab, idLogo;

        Controller(Activity a) {
            activity = a;
            idFeedTab = a.getResources().getIdentifier("feed_tab", "id", a.getPackageName());
            idLogo = a.getResources().getIdentifier("title_logo", "id", a.getPackageName());
            button = new ImageView(a);
            button.setImageDrawable(Icons.settings());
            button.setElevation(dp(4));
            button.setContentDescription(a.getString(R.string.ifl_home_button));
            button.setVisibility(View.GONE);
            button.setOnClickListener(v -> {
                Icons.pop(v);
                InitializeInstafel.startInstafel();
            });
        }

        void begin() {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            decor.addView(button, new FrameLayout.LayoutParams(dp(32), dp(32)));
            handler.post(this);
        }

        void end() {
            handler.removeCallbacks(this);
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            decor.removeView(button);
        }

        @Override public void run() {
            try {
                update();
            } catch (Throwable t) {
                button.setVisibility(View.GONE);
                Diag.note("home.error", String.valueOf(t));
            }
            handler.postDelayed(this, SCAN_MS);
        }

        private void update() {
            View decor = activity.getWindow().getDecorView();
            View tab = idFeedTab == 0 ? null : decor.findViewById(idFeedTab);
            View logo = idLogo == 0 ? null : decor.findViewById(idLogo);
            Rect logoRect = new Rect();
            boolean logoShown = logo != null && logo.isShown() && logo.getGlobalVisibleRect(logoRect);
            boolean home = tab != null ? tab.isSelected() : logoShown;
            if (!home) {
                button.setVisibility(View.GONE);
                return;
            }

            int size = dp(32);
            int x;
            int y;
            if (logoShown) {
                // beside the Instagram logo, on the side that faces the middle of the bar
                boolean rtl = decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                x = rtl ? logoRect.left - size - dp(8) : logoRect.right + dp(8);
                y = logoRect.centerY() - size / 2;
            } else {
                Rect frame = new Rect();
                decor.getWindowVisibleDisplayFrame(frame);
                x = (decor.getWidth() - size) / 2;
                y = frame.top + dp(12);
            }
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) button.getLayoutParams();
            if (lp.leftMargin != x || lp.topMargin != y) {
                lp.gravity = android.view.Gravity.TOP | android.view.Gravity.LEFT;
                lp.leftMargin = x;
                lp.topMargin = y;
                button.setLayoutParams(lp);
            }
            button.setVisibility(View.VISIBLE);
            button.bringToFront();
        }

        private int dp(int v) {
            return Math.round(v * activity.getResources().getDisplayMetrics().density);
        }
    }
}
