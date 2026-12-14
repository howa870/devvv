package instafel.app.media;

import instafel.app.ui.Txt;
import android.app.Activity;
import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import instafel.app.diag.Diag;
import instafel.app.features.Features;
import instafel.app.ui.Icons;
import instafel.app.ui.Overlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Download buttons that sit in the action bar of every post and on reels, and scroll with them.
 * Instagram keeps readable view id names, so posts are found by name.
 */
public final class PostButtons extends Overlay {
    private static final PostButtons INSTANCE = new PostButtons();

    private PostButtons() {}

    public static void start(Application application) {
        INSTANCE.install(application);
    }

    @Override protected boolean enabled(Activity a) {
        return Features.get(a, Features.POST_BUTTONS);
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        // an open comment sheet covers the feed, so no post buttons on top of it
        if (screen.first("comment_composer_edit_text", "layout_comment_thread_edittext", "comment_list_view") != null) return;
        screen.collect(screen.decor, out, "clips_video_container");
        if (out.isEmpty()) screen.collect(screen.decor, out, "row_feed_button_save");
    }

    @Override protected ImageView create(Screen screen, View anchor) {
        ImageView b = new ImageView(screen.activity);
        b.setImageDrawable(Icons.download());
        b.setOnClickListener(v -> new Saver(screen).onTap((ImageView) v, anchor));
        return b;
    }

    @Override protected ViewGroup host(View anchor) {
        // reels keep a floating button; posts get it inside the like/comment/save row
        String name = anchor.getId() == View.NO_ID ? "" : anchor.getResources().getResourceEntryName(anchor.getId());
        return "row_feed_button_save".equals(name) && anchor.getParent() instanceof ViewGroup
                ? (ViewGroup) anchor.getParent() : null;
    }

    @Override protected boolean placeInHost(Screen screen, View anchor, int size, int[] out) {
        boolean rtl = anchor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        out[0] = rtl ? anchor.getRight() + screen.dp(8) : anchor.getLeft() - size - screen.dp(8);
        out[1] = anchor.getTop() + (anchor.getHeight() - size) / 2;
        return true;
    }

    @Override protected boolean place(Screen screen, View anchor, int size, int[] out) {
        boolean rtl = anchor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        if (anchor.getId() == screen.id("clips_video_container")) {
            out[0] = rtl ? screen.dp(14) : screen.layer.getWidth() - size - screen.dp(14);
            out[1] = (int) (screen.layer.getHeight() * 0.30f);
            return true;
        }
        Rect visible = new Rect();
        if (!anchor.getGlobalVisibleRect(visible) || visible.height() < anchor.getHeight()) return false;
        screen.locate(anchor, out);
        out[0] = rtl ? out[0] + anchor.getWidth() + screen.dp(10) : out[0] - size - screen.dp(10);
        out[1] += (anchor.getHeight() - size) / 2;
        return true;
    }

    /** Saves the photo or video of the post whose button was tapped. */
    private static final class Saver {
        private final Activity activity;
        private final Screen screen;
        private final Handler handler = new Handler(Looper.getMainLooper());

        Saver(Screen screen) {
            this.screen = screen;
            this.activity = screen.activity;
        }

        void onTap(ImageView b, View anchor) {
            Icons.pop(b);
            boolean reel = anchor.getId() == screen.id("clips_video_container");
            View media = reel ? null : mediaAbove(anchor);
            if (reel || (media != null && isVideoView(media))) saveVideo(reel ? "CLIPS" : "FEED");
            else if (media != null) savePicture(media);
            else toast("لم أجد المنشور");
        }

        int dp(int v) {
            return screen.dp(v);
        }

        boolean isVideoView(View v) {
            int i = v.getId();
            return i != 0 && (i == screen.id("carousel_video_image") || i == screen.id("video_container"));
        }

        /** The photo or video view of the same post: the closest one above the action bar. */
        View mediaAbove(View anchor) {
            List<View> found = new ArrayList<>();
            screen.collect(screen.decor, found, "row_feed_photo_imageview", "carousel_image", "carousel_video_image", "video_container");
            Rect ar = new Rect();
            anchor.getGlobalVisibleRect(ar);
            View best = null;
            int bestGap = Integer.MAX_VALUE;
            for (View m : found) {
                Rect r = new Rect();
                if (!m.getGlobalVisibleRect(r)) continue;
                int gap = ar.top - r.bottom;
                if (gap < -dp(40)) continue;           // below the action bar: another post
                if (gap < bestGap) { bestGap = gap; best = m; }
            }
            return best;
        }

        void savePicture(View media) {
            final Rect r = new Rect();
            if (!media.getGlobalVisibleRect(r) || r.width() < 20 || r.height() < 20 || Build.VERSION.SDK_INT < 26) {
                toast("تعذّر التقاط الصورة");
                return;
            }
            final Bitmap bmp = Bitmap.createBitmap(r.width(), r.height(), Bitmap.Config.ARGB_8888);
            toast("جارٍ الحفظ…");
            PixelCopy.request(activity.getWindow(), r, bmp, copyResult -> {
                if (copyResult != PixelCopy.SUCCESS) { toast("تعذّر التقاط الصورة"); return; }
                new Thread(() -> {
                    try {
                        UrlDownloader.saveBitmap(activity, bmp);
                        toast("تم حفظ الصورة في المعرض ✓");
                    } catch (Throwable t) {
                        Diag.note("post.error", "save: " + t);
                        toast("فشل الحفظ");
                    }
                }, "IflPostSave").start();
            }, handler);
        }

        void saveVideo(final String wanted) {
            final UrlCatalog.Entry e = pickVideo(wanted);
            if (e == null) { toast("شغّل الفيديو أولاً ثم اضغط"); return; }
            toast("جارٍ تنزيل الفيديو…");
            new Thread(() -> {
                try {
                    UrlDownloader.save(activity, e);
                    toast("تم حفظ الفيديو ✓");
                } catch (Throwable t) {
                    Diag.note("post.error", "video: " + t);
                    toast("فشل التنزيل");
                }
            }, "IflPostSave").start();
        }

        /** The newest video track of the right kind (reel or feed) that Instagram requested. */
        UrlCatalog.Entry pickVideo(String wanted) {
            UrlCatalog.Entry any = null;
            for (UrlCatalog.Entry e : UrlCatalog.snapshot(UrlCatalog.Kind.VIDEO)) {
                if (any == null) any = e;
                if (tagOf(e.url).contains(wanted)) return e;
            }
            return any;
        }

        String tagOf(String url) {
            try {
                int i = url.indexOf("efg=");
                if (i < 0) return "";
                int end = url.indexOf('&', i);
                String raw = end < 0 ? url.substring(i + 4) : url.substring(i + 4, end);
                raw = java.net.URLDecoder.decode(raw, "UTF-8");
                byte[] b = android.util.Base64.decode(raw, android.util.Base64.URL_SAFE | android.util.Base64.NO_PADDING | android.util.Base64.NO_WRAP);
                return new String(b, "UTF-8").toUpperCase(Locale.US);
            } catch (Throwable t) {
                return "";
            }
        }

        void toast(final String text) {
            handler.post(() -> Toast.makeText(activity, Txt.s(text), Toast.LENGTH_SHORT).show());
        }
    }
}
