package instafel.app.media;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.view.View;
import android.widget.ImageView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import instafel.app.R;
import instafel.app.ui.Icons;
import instafel.app.ui.Overlay;
import instafel.app.ui.ViewText;

/** Download buttons in chats: beside voice and photo bubbles, and inside the photo/video viewer. */
public final class ChatTools extends Overlay {
    private static final ChatTools INSTANCE = new ChatTools();
    private static final String[] VIEWERS = {"direct_visual_message_viewer_root_container", "media_viewer_container"};
    private static final String VOICE = "message_content_voice_bubble_container";

    private ChatTools() {}

    public static void start(Application application) {
        INSTANCE.install(application);
    }

    @Override protected int sizeDp() {
        return 32;
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        if (screen.first("reel_viewer_media_container", "reel_viewer_media_layout") != null) return;
        View viewer = screen.first(VIEWERS);
        // the container can sit there empty, so it only counts while it shows a photo or video
        if (viewer != null && (MediaGrab.largestImage(viewer) != null || MediaGrab.playsVideo(viewer))) {
            out.add(viewer);
            return;
        }
        screen.collect(screen.decor, out, VOICE, "message_content_visual_bubble_container",
                "message_content_visual_thumbnail_bubble_container", "message_content_multi_media_container");
    }

    private static boolean is(Screen screen, View v, String name) {
        return v.getId() == screen.id(name);
    }

    private static boolean isViewer(Screen screen, View v) {
        return is(screen, v, VIEWERS[0]) || is(screen, v, VIEWERS[1]);
    }

    @Override protected ImageView create(Screen screen, View anchor) {
        ImageView b = new ImageView(screen.activity);
        b.setImageDrawable(Icons.download());
        b.setOnClickListener(v -> {
            Icons.pop(v);
            Activity a = screen.activity;
            if (is(screen, anchor, VOICE)) voice(a, anchor);
            else if (isViewer(screen, anchor) && MediaGrab.playsVideo(anchor)) MediaGrab.saveEntry(a, newestVideo());
            else MediaGrab.savePicture(a, MediaGrab.largestImage(anchor));
        });
        return b;
    }

    @Override protected boolean place(Screen screen, View anchor, int size, int[] out) {
        screen.locate(anchor, out);
        if (isViewer(screen, anchor)) {
            out[0] = screen.dp(12);
            out[1] = (int) (screen.layer.getHeight() * 0.20f);
            return true;
        }
        // beside the bubble, on whichever side has room
        int right = out[0] + anchor.getWidth() + screen.dp(6);
        out[0] = right + size <= screen.layer.getWidth() ? right : out[0] - size - screen.dp(6);
        out[1] += (anchor.getHeight() - size) / 2;
        return out[0] >= 0;
    }

    private static UrlCatalog.Entry newestVideo() {
        List<UrlCatalog.Entry> videos = UrlCatalog.snapshot(UrlCatalog.Kind.VIDEO);
        return videos.isEmpty() ? null : videos.get(0);
    }

    /** Matches the bubble to a stored message by its length; asks when several fit. */
    private void voice(Activity a, View bubble) {
        Matcher m = Pattern.compile("(\\d{1,2}):(\\d{2})").matcher(ViewText.of(bubble));
        long seconds = m.find() ? Long.parseLong(m.group(1)) * 60 + Long.parseLong(m.group(2)) : -1;
        new Thread(() -> {
            List<DmVoice.Voice> all = DmVoice.recent(a.getApplicationContext());
            List<DmVoice.Voice> fit = new ArrayList<>();
            for (DmVoice.Voice v : all) if (seconds >= 0 && Math.abs(v.durationMs / 1000 - seconds) <= 1) fit.add(v);
            a.runOnUiThread(() -> choose(a, fit.isEmpty() ? all : fit));
        }, "IflVoiceFind").start();
    }

    private void choose(Activity a, List<DmVoice.Voice> voices) {
        if (a.isFinishing()) return;
        if (voices.isEmpty()) {
            List<UrlCatalog.Entry> heard = UrlCatalog.snapshot(UrlCatalog.Kind.AUDIO);
            if (heard.isEmpty()) MediaGrab.toast(a, R.string.ifl_grab_play_first);
            else MediaGrab.saveEntry(a, heard.get(0));
            return;
        }
        if (voices.size() == 1) {
            save(a, voices.get(0));
            return;
        }
        SimpleDateFormat format = new SimpleDateFormat("dd/MM HH:mm", Locale.US);
        String[] items = new String[voices.size()];
        for (int i = 0; i < items.length; i++) {
            DmVoice.Voice v = voices.get(i);
            long ms = v.time > 100_000_000_000_000L ? v.time / 1000 : v.time; // microseconds in direct.db
            items[i] = String.format(Locale.US, "%d:%02d  •  %s", v.durationMs / 60000, v.durationMs / 1000 % 60, format.format(new Date(ms)));
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(R.string.ifl_grab_pick_voice)
                .setItems(items, (d, which) -> save(a, voices.get(which)))
                .show();
    }

    private static void save(Activity a, DmVoice.Voice v) {
        MediaGrab.saveEntry(a, new UrlCatalog.Entry(UrlCatalog.Kind.AUDIO, v.url, v.time, false, "m4a"));
    }
}
