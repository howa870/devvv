package instafel.app.media;

import instafel.app.ui.Txt;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Picture;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import instafel.app.R;
import instafel.app.diag.Diag;

/** Saves the picture itself (not the screen around it) or the newest video Instagram loaded. */
final class MediaGrab {
    private MediaGrab() {}

    /** True when something under this view is playing video. */
    static boolean playsVideo(View v) {
        if (!v.isShown()) return false;
        if (v instanceof TextureView || v instanceof SurfaceView) return v.getWidth() > 200;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) if (playsVideo(g.getChildAt(i))) return true;
        }
        return false;
    }

    /** The biggest shown picture under this view, or null. */
    static ImageView largestImage(View v) {
        if (v.getVisibility() != View.VISIBLE) return null;
        if (v instanceof ImageView) {
            return ((ImageView) v).getDrawable() != null && v.getWidth() > 200 && v.getHeight() > 200 && v.getGlobalVisibleRect(new Rect())
                    ? (ImageView) v : null;
        }
        ImageView best = null;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                ImageView found = largestImage(g.getChildAt(i));
                if (found != null && (best == null || (long) found.getWidth() * found.getHeight() > (long) best.getWidth() * best.getHeight())) best = found;
            }
        }
        return best;
    }

    static void savePicture(Activity a, ImageView view) {
        try {
            Drawable d = view == null ? null : view.getDrawable();
            if (d == null || Build.VERSION.SDK_INT < 28) {
                toast(a, R.string.ifl_grab_open_first);
                return;
            }
            int w = d.getIntrinsicWidth() > 0 ? d.getIntrinsicWidth() : view.getWidth();
            int h = d.getIntrinsicHeight() > 0 ? d.getIntrinsicHeight() : view.getHeight();
            Rect old = d.copyBounds();
            Picture picture = new Picture();
            Canvas canvas = picture.beginRecording(w, h);
            d.setBounds(0, 0, w, h);
            d.draw(canvas);
            picture.endRecording();
            d.setBounds(old);
            Bitmap bitmap = Bitmap.createBitmap(picture, w, h, Bitmap.Config.ARGB_8888);
            new Thread(() -> {
                try {
                    UrlDownloader.saveBitmap(a.getApplicationContext(), bitmap);
                    toast(a, R.string.ifl_comment_saved);
                } catch (Throwable t) {
                    Diag.note("grab.error", String.valueOf(t));
                    toast(a, R.string.ifl_story_failed);
                }
            }, "IflGrab").start();
        } catch (Throwable t) {
            Diag.note("grab.error", String.valueOf(t));
            toast(a, R.string.ifl_story_failed);
        }
    }

    /** Draws just this view (the story's picture) into a file. */
    static void saveView(Activity a, View view) {
        try {
            if (view == null || view.getWidth() < 100 || Build.VERSION.SDK_INT < 28) {
                toast(a, R.string.ifl_grab_open_first);
                return;
            }
            Picture picture = new Picture();
            view.draw(picture.beginRecording(view.getWidth(), view.getHeight()));
            picture.endRecording();
            Bitmap bitmap = Bitmap.createBitmap(picture, view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
            new Thread(() -> {
                try {
                    UrlDownloader.saveBitmap(a.getApplicationContext(), bitmap);
                    toast(a, R.string.ifl_comment_saved);
                } catch (Throwable t) {
                    Diag.note("grab.error", String.valueOf(t));
                    toast(a, R.string.ifl_story_failed);
                }
            }, "IflGrab").start();
        } catch (Throwable t) {
            Diag.note("grab.error", String.valueOf(t));
            toast(a, R.string.ifl_story_failed);
        }
    }

    static void saveEntry(Activity a, UrlCatalog.Entry e) {
        if (e == null) {
            toast(a, R.string.ifl_story_none);
            return;
        }
        toast(a, R.string.ifl_story_downloading);
        new Thread(() -> {
            try {
                UrlDownloader.save(a.getApplicationContext(), e);
                toast(a, R.string.ifl_comment_saved);
            } catch (Throwable t) {
                Diag.note("grab.error", String.valueOf(t));
                toast(a, R.string.ifl_story_failed);
            }
        }, "IflGrab").start();
    }

    static void toast(Activity a, int res) {
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(a.getApplicationContext(), Txt.s(res), Toast.LENGTH_SHORT).show());
    }
}
