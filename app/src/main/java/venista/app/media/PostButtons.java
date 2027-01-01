package venista.app.media;

import android.app.Activity;
import android.app.Application;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import venista.app.R;
import venista.app.features.Features;
import venista.app.ui.Icons;
import venista.app.ui.IosUi;
import venista.app.ui.Overlay;
import venista.app.ui.Txt;

/**
 * Places a single clean, Instagram-native outline download button below each feed post
 * directly beside the Share button (no blue circle, no button beside the username, and no
 * duplicate carousel buttons). Preserves existing photo/video download behavior.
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

    @Override protected int sizeDp() {
        return 26;
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        // Hide overlay while a comment sheet is open.
        if (screen.first("comment_composer_edit_text", "layout_comment_thread_edittext", "comment_list_view") != null) return;
        // Reels have their own dedicated button anchored beside the Reel Share button.
        if (screen.first("clips_video_container") != null) return;
        screen.collect(screen.decor, out, "row_feed_button_save");
        if (out.isEmpty()) {
            screen.collect(screen.decor, out, "row_feed_button_share");
        }
    }

    @Override protected ImageView create(Screen screen, View anchor) {
        ImageView b = new ImageView(screen.activity);
        boolean dark = venista.app.ui.HomeButton.isInstagramDark(screen, anchor);
        int iconColor = dark ? 0xFFFFFFFF : 0xFF141414;
        b.setImageDrawable(new ReelDownloadButton.Icon(iconColor, false));
        int pad = screen.dp(2);
        b.setPadding(pad, pad, pad, pad);
        b.setContentDescription(Txt.s(R.string.ifl_post_save));
        b.setOnClickListener(v -> new Saver(screen).onTap((ImageView) v, anchor));
        return b;
    }

    @Override protected boolean place(Screen screen, View anchor, int size, int[] out) {
        Rect visible = new Rect();
        if (!anchor.getGlobalVisibleRect(visible) || visible.height() < anchor.getHeight() / 2) return false;
        int[] at = new int[2];
        screen.locate(anchor, at);
        boolean rtl = anchor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int x;
        if (anchor.getId() == screen.id("row_feed_button_share")) {
            // Fallback only: clear past the Share counter so the icon never overlaps digits.
            int gap = screen.dp(42);
            x = rtl ? at[0] - size - gap : at[0] + anchor.getWidth() + gap;
        } else {
            // Primary: directly beside the Save (bookmark) button, inside the action bar row.
            int gap = screen.dp(12);
            x = rtl ? at[0] + anchor.getWidth() + gap : at[0] - size - gap;
        }
        int maxW = screen.layer.getWidth();
        if (x < screen.dp(6) || x + size > maxW - screen.dp(6)) return false;
        out[0] = x;
        out[1] = at[1] + (anchor.getHeight() - size) / 2;
        return true;
    }

    public static String tag(String url) {
        try {
            int i = url.indexOf("efg=");
            if (i < 0) return "";
            int end = url.indexOf('&', i);
            String raw = java.net.URLDecoder.decode(end < 0 ? url.substring(i + 4) : url.substring(i + 4, end), "UTF-8");
            byte[] bytes = android.util.Base64.decode(raw, android.util.Base64.URL_SAFE | android.util.Base64.NO_PADDING | android.util.Base64.NO_WRAP);
            return new String(bytes, "UTF-8").toUpperCase(Locale.US);
        } catch (Throwable t) {
            return "";
        }
    }

    /** Saves the photo or video of the post whose download button was tapped. */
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
            View media = mediaAbove(anchor);
            if (media != null && isVideoView(media)) {
                MediaGrab.chooseVideo(activity, "FEED");
            } else if (media != null) {
                MediaGrab.savePhoto(activity, media);
            } else {
                toast("لم أجد المنشور");
            }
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
                if (gap < -dp(40)) continue;
                int score = gap - r.width() * 4;
                if (score < bestGap) { bestGap = score; best = m; }
            }
            return best;
        }

        void toast(final String text) {
            handler.post(() -> Toast.makeText(activity, Txt.s(text), Toast.LENGTH_SHORT).show());
        }
    }
}
