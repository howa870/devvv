package instafel.app.media;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.util.ArrayList;
import java.util.WeakHashMap;

import instafel.app.diag.Diag;
import instafel.app.features.Features;

/**
 * Folds Threads cards out of the feed ("Threads in feed": a row of tifu_media_layout cards with a
 * header). Checked right before each frame is drawn, so a card never flashes and a recycled row
 * that now holds a normal post is given its height back before it is shown.
 */
public final class ThreadsHider {
    private static boolean installed;
    private static final WeakHashMap<View, int[]> FOLDED = new WeakHashMap<>();

    private ThreadsHider() {}

    public static void start(Application app) {
        if (installed) return;
        installed = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) {
                if (!a.getClass().getName().endsWith("InstagramMainActivity")) return;
                View decor = a.getWindow().getDecorView();
                if (decor.getTag(0x7f0f1f01) != null) return;
                Watcher w = new Watcher(a, decor);
                decor.setTag(0x7f0f1f01, w);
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
        final View decor;
        final int tifu, list;
        int folds;

        Watcher(Activity a, View decor) {
            this.decor = decor;
            tifu = a.getResources().getIdentifier("tifu_media_layout", "id", a.getPackageName());
            list = a.getResources().getIdentifier("list", "id", a.getPackageName());
        }

        @Override public boolean onPreDraw() {
            try {
                boolean on = Features.hideThreads();
                boolean changed = false;
                // give rows back their height when they no longer hold a Threads card
                for (View row : new ArrayList<>(FOLDED.keySet())) {
                    if (!on || row.findViewById(tifu) == null) {
                        unfold(row);
                        changed = true;
                    }
                }
                if (on && tifu != 0 && list != 0) {
                    View l = decor.findViewById(list);
                    if (l instanceof ViewGroup && l.isShown()) {
                        ViewGroup g = (ViewGroup) l;
                        for (int i = 0; i < g.getChildCount(); i++) {
                            View row = g.getChildAt(i);
                            if (!FOLDED.containsKey(row) && row.findViewById(tifu) != null) {
                                fold(row);
                                changed = true;
                            }
                        }
                    }
                }
                return !changed; // skip this frame; the next one is laid out without the card
            } catch (Throwable t) {
                Diag.note("threads.error", String.valueOf(t));
                return true;
            }
        }

        private void fold(View row) {
            ViewGroup.LayoutParams lp = row.getLayoutParams();
            if (lp == null) return;
            int[] old = {lp.height, 0, 0};
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) lp;
                old[1] = m.topMargin;
                old[2] = m.bottomMargin;
                m.topMargin = 0;
                m.bottomMargin = 0;
            }
            FOLDED.put(row, old);
            lp.height = 0;
            row.setLayoutParams(lp);
            folds++;
            Diag.note("threads.hidden", "Threads cards folded: " + folds);
        }

        private void unfold(View row) {
            int[] old = FOLDED.remove(row);
            ViewGroup.LayoutParams lp = row.getLayoutParams();
            if (old == null || lp == null) return;
            lp.height = old[0];
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) lp).topMargin = old[1];
                ((ViewGroup.MarginLayoutParams) lp).bottomMargin = old[2];
            }
            row.setLayoutParams(lp);
        }
    }
}
