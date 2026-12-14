package instafel.app.media;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

import instafel.app.R;
import instafel.app.diag.Diag;
import instafel.app.ui.Icons;
import instafel.app.ui.Overlay;
import instafel.app.ui.TextActions;

/** A button on the story viewer: save the story, or copy its direct download link. */
public final class StoryTools extends Overlay {
    private static final StoryTools INSTANCE = new StoryTools();

    private StoryTools() {}

    public static void start(Application application) {
        INSTANCE.install(application);
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        View media = screen.first("reel_viewer_media_container", "reel_viewer_media_layout");
        if (media != null) out.add(media);
    }

    @Override protected ImageView create(Screen screen, View media) {
        ImageView b = new ImageView(screen.activity);
        b.setImageDrawable(Icons.download());
        b.setOnClickListener(v -> {
            Icons.pop(v);
            menu(screen, media);
        });
        return b;
    }

    @Override protected boolean place(Screen screen, View media, int size, int[] out) {
        screen.locate(media, out);
        boolean rtl = media.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        out[0] += rtl ? screen.dp(12) : media.getWidth() - size - screen.dp(12);
        out[1] += screen.dp(84); // under the story header
        return true;
    }

    private void menu(Screen screen, View media) {
        Activity a = screen.activity;
        String[] items = {a.getString(R.string.ifl_story_save), a.getString(R.string.ifl_story_link)};
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setItems(items, (d, which) -> {
                    if (which == 1) copyLink(a);
                    else if (MediaGrab.playsVideo(media)) MediaGrab.saveEntry(a, newest(UrlCatalog.Kind.VIDEO));
                    else {
                        View picture = screen.first("reel_viewer_image_view");
                        MediaGrab.savePicture(a, MediaGrab.largestImage(picture != null ? picture : media));
                    }
                })
                .show();
    }

    /** The newest story link of this kind that Instagram asked for. */
    private static UrlCatalog.Entry newest(UrlCatalog.Kind kind) {
        for (UrlCatalog.Entry e : UrlCatalog.snapshot(kind)) if (tag(e.url).contains("STORY")) return e;
        return null;
    }
    private static String tag(String url) {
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

    private void copyLink(Activity a) {
        UrlCatalog.Entry e = newest(UrlCatalog.Kind.VIDEO);
        UrlCatalog.Entry photo = newest(UrlCatalog.Kind.IMAGE);
        if (e == null || (photo != null && photo.time > e.time)) e = photo;
        if (e == null) {
            toast(a, R.string.ifl_story_none);
            return;
        }
        String url = e.url;
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(R.string.ifl_story_link)
                .setMessage(url)
                .setPositiveButton(R.string.ifl_text_copy, (d, w) -> TextActions.copy(a, url))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void toast(Activity a, int res) {
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(a.getApplicationContext(), res, Toast.LENGTH_SHORT).show());
    }
}
