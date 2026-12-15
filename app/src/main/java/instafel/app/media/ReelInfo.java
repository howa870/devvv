package instafel.app.media;

import android.app.Activity;
import android.app.AlertDialog;
import android.media.MediaMetadataRetriever;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.function.Function;

import instafel.app.R;
import instafel.app.ui.TextActions;
import instafel.app.ui.Txt;
import instafel.app.ui.ViewText;

/**
 * Everything about the reel on screen in one selectable text: who posted it, the caption, every
 * count Instagram shows (likes, comments, reposts, shares, saves), and the video file itself:
 * size, length, frame rate, bitrate, codec, sound track and the direct links with their expiry.
 */
public final class ReelInfo {
    private ReelInfo() {}

    /** @param find looks a view up by its id name in the open windows */
    public static void show(Activity a, Function<String, View> find) {
        StringBuilder sb = new StringBuilder();
        add(sb, "👤 ", text(find, "clips_author_username"));
        add(sb, "📝 ", text(find, "clips_caption_component"));
        add(sb, "❤ ", desc(find, "like_count"));
        add(sb, "💬 ", desc(find, "comment_count"));
        add(sb, "🔁 ", desc(find, "repost_count"));
        add(sb, "📤 ", desc(find, "ufi_text_component"));
        add(sb, "🔖 ", desc(find, "save_count"));
        add(sb, "🎵 ", text(find, "clips_audio_attribution_component"));
        add(sb, "", desc(find, "clips_video_container"));

        UrlCatalog.Entry video = UrlCatalog.playingNow("CLIPS", 8_000);
        if (video == null) video = UrlCatalog.busiest("CLIPS", 20_000);
        UrlCatalog.Entry audio = video == null ? null : UrlCatalog.audioFor(video);
        final String head = sb.toString().trim();

        TextView t = new TextView(a);
        int pad = Math.round(20 * a.getResources().getDisplayMetrics().density);
        t.setPadding(pad, pad, pad, 0);
        t.setTextSize(14);
        t.setTextColor(0xFFFFFFFF);
        t.setTextIsSelectable(true);
        t.setText(head + "\n\n" + Txt.s(R.string.ifl_reel_info_loading));
        ScrollView sv = new ScrollView(a);
        sv.addView(t);
        final StringBuilder all = new StringBuilder(head);
        AlertDialog dialog = new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Txt.s(R.string.ifl_reel_info))
                .setView(sv)
                .setPositiveButton(Txt.s(R.string.ifl_text_copy), (d, w) -> TextActions.copy(a, all.toString()))
                .setNegativeButton(Txt.s(android.R.string.cancel), null)
                .show();

        final UrlCatalog.Entry v = video, s = audio;
        new Thread(() -> {
            StringBuilder tech = new StringBuilder();
            if (v == null) {
                tech.append(Txt.s(R.string.ifl_reel_info_novideo));
            } else {
                file(tech, Txt.s(R.string.ifl_reel_info_video), v, true);
                if (s != null) file(tech, Txt.s(R.string.ifl_reel_info_audio), s, false);
            }
            a.runOnUiThread(() -> {
                if (!dialog.isShowing()) return;
                all.append("\n\n").append(tech);
                t.setText(all.toString());
            });
        }, "IflReelInfo").start();
    }

    private static void file(StringBuilder out, String title, UrlCatalog.Entry e, boolean video) {
        out.append("— ").append(title).append(" —\n");
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            r.setDataSource(e.url, new HashMap<>());
            String w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
            String h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
            String ms = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            String br = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE);
            String mime = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE);
            String frames = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT);
            String date = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE);
            if (video && w != null && h != null) out.append(w).append("×").append(h).append('\n');
            if (ms != null) {
                long d = Long.parseLong(ms);
                out.append(String.format(Locale.US, "%d:%02d.%d", d / 60000, (d / 1000) % 60, (d % 1000) / 100)).append('\n');
                if (video && frames != null && d > 0) {
                    out.append(String.format(Locale.US, "%.1f fps", Long.parseLong(frames) * 1000.0 / d)).append('\n');
                }
            }
            if (br != null) out.append(Long.parseLong(br) / 1000).append(" kbps\n");
            if (mime != null) out.append(mime).append('\n');
            if (date != null) out.append(date).append('\n');
        } catch (Throwable t) {
            out.append("(").append(t.getClass().getSimpleName()).append(")\n");
        } finally {
            try {
                r.release();
            } catch (Throwable ignored) { }
        }
        String tag = PostButtons.tag(e.url);
        if (!tag.isEmpty()) out.append(tag.toLowerCase(Locale.US)).append('\n');
        String expiry = expiry(e.url);
        if (!expiry.isEmpty()) out.append(Txt.s(R.string.ifl_reel_info_expires)).append(' ').append(expiry).append('\n');
        out.append(e.url).append("\n\n");
    }

    /** CDN links carry their expiry as a hex unix time in "oe=". */
    private static String expiry(String url) {
        try {
            int i = url.indexOf("oe=");
            if (i < 0) return "";
            int end = url.indexOf('&', i);
            long sec = Long.parseLong(end < 0 ? url.substring(i + 3) : url.substring(i + 3, end), 16);
            return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date(sec * 1000));
        } catch (Throwable t) {
            return "";
        }
    }

    private static void add(StringBuilder sb, String prefix, String value) {
        if (value == null || value.trim().isEmpty()) return;
        sb.append(prefix).append(value.trim()).append('\n');
    }

    private static String text(Function<String, View> find, String name) {
        View v = find.apply(name);
        return v == null ? "" : ViewText.of(v).trim();
    }

    private static String desc(Function<String, View> find, String name) {
        View v = find.apply(name);
        if (v == null) return "";
        CharSequence d = v.getContentDescription();
        if (d != null && d.length() > 0) return d.toString();
        return ViewText.of(v).trim();
    }
}
