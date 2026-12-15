package instafel.app.media;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Downloads one catalog entry and files it in the gallery, music or movies folder. Call off the main thread. */
public final class UrlDownloader {

    private static final String FOLDER = "Instafel";
    private static final long MAX_BYTES = 600L * 1024 * 1024;
    private static final String AGENT = "Instagram 459.0.0.0.41 Android";

    private UrlDownloader() {}

    /** @return a readable place where the file was saved. */
    public static String save(Context context, UrlCatalog.Entry entry) throws IOException {
        Context app = context.getApplicationContext();
        File cache = new File(app.getCacheDir(), "ifl_dl");
        if (!cache.isDirectory() && !cache.mkdirs()) throw new IOException("No cache folder");
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File main = new File(cache, "m_" + stamp + "." + entry.ext);
        File audio = null;
        File muxed = null;
        try {
            fetch(entry.url, main);
            switch (entry.kind) {
                case IMAGE:
                    return publish(app, main, "Instafel_" + stamp + "." + entry.ext, mime(entry.ext, "image"), "Pictures", MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                case AUDIO:
                    return publishAudio(app, main, stamp, entry.ext);
                default:
                    break;
            }
            // video: a track with no picture is really audio; a picture-only chunk needs its sound
            if (!hasTrack(main, "video/")) return publishAudio(app, main, stamp, "m4a");
            if (!hasTrack(main, "audio/")) {
                UrlCatalog.Entry sound = UrlCatalog.audioFor(entry);
                if (sound != null) {
                    audio = new File(cache, "a_" + stamp + "." + sound.ext);
                    try {
                        fetch(sound.url, audio);
                        muxed = new File(cache, "x_" + stamp + ".mp4");
                        mux(main, audio, muxed);
                        instafel.app.diag.Diag.note("grab.mux", "picture + sound joined, " + muxed.length() + " bytes");
                    } catch (IOException | RuntimeException e) {
                        instafel.app.diag.Diag.note("grab.mux", "join failed: " + e);
                        muxed = null; // fall back to the picture-only file
                    }
                } else {
                    instafel.app.diag.Diag.note("grab.mux", "no sound stream found for this video");
                }
            }
            File out = muxed != null ? muxed : main;
            return publish(app, out, "Instafel_" + stamp + ".mp4", "video/mp4", "Movies", MediaStore.Video.Media.EXTERNAL_CONTENT_URI);
        } finally {
            main.delete();
            if (audio != null) audio.delete();
            if (muxed != null) muxed.delete();
        }
    }

    /** Saves a picture taken from the screen (the post that is being shown) to the gallery. */
    public static String saveBitmap(Context context, android.graphics.Bitmap bitmap) throws IOException {
        Context app = context.getApplicationContext();
        File cache = new File(app.getCacheDir(), "ifl_dl");
        if (!cache.isDirectory() && !cache.mkdirs()) throw new IOException("No cache folder");
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File f = new File(cache, "s_" + stamp + ".jpg");
        try {
            try (FileOutputStream out = new FileOutputStream(f)) {
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 96, out);
            }
            return publish(app, f, "Instafel_" + stamp + ".jpg", "image/jpeg", "Pictures", MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        } finally {
            f.delete();
        }
    }

    public static String savePng(Context context, android.graphics.Bitmap bitmap) throws IOException {
        Context app = context.getApplicationContext();
        File cache = new File(app.getCacheDir(), "ifl_dl");
        if (!cache.isDirectory() && !cache.mkdirs()) throw new IOException("No cache folder");
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File f = new File(cache, "s_" + stamp + ".png");
        try {
            try (FileOutputStream out = new FileOutputStream(f)) {
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
            }
            return publish(app, f, "Instafel_" + stamp + ".png", "image/png", "Pictures", MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        } finally {
            f.delete();
        }
    }

    private static String publishAudio(Context app, File file, String stamp, String ext) throws IOException {
        String e = ext.equals("mp4") ? "m4a" : ext;
        return publish(app, file, "Instafel_" + stamp + "." + e, e.equals("ogg") || e.equals("opus") ? "audio/ogg" : "audio/mp4", "Music",
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI);
    }

    private static String mime(String ext, String group) {
        if (ext.equals("jpg")) return "image/jpeg";
        return group + "/" + ext;
    }

    private static void fetch(String address, File dest) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent", AGENT);
        try {
            int code = c.getResponseCode();
            if (code != 200 && code != 206) throw new IOException("HTTP " + code);
            long total = 0;
            try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(dest)) {
                byte[] buf = new byte[64 * 1024];
                int n;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > MAX_BYTES) throw new IOException("File too large");
                    out.write(buf, 0, n);
                }
            }
            if (total == 0) throw new IOException("Empty file");
        } finally {
            c.disconnect();
        }
    }

    private static boolean hasTrack(File f, String prefix) {
        MediaExtractor x = new MediaExtractor();
        try {
            x.setDataSource(f.getAbsolutePath());
            for (int i = 0; i < x.getTrackCount(); i++) {
                String m = x.getTrackFormat(i).getString(MediaFormat.KEY_MIME);
                if (m != null && m.startsWith(prefix)) return true;
            }
            return false;
        } catch (Throwable t) {
            return false;
        } finally {
            x.release();
        }
    }

    /** Puts the first video track of one file and the first audio track of another into one mp4. */
    private static void mux(File video, File audio, File out) throws IOException {
        MediaExtractor vx = new MediaExtractor();
        MediaExtractor ax = new MediaExtractor();
        MediaMuxer mm = null;
        boolean started = false;
        try {
            vx.setDataSource(video.getAbsolutePath());
            ax.setDataSource(audio.getAbsolutePath());
            int vt = firstTrack(vx, "video/");
            int at = firstTrack(ax, "audio/");
            if (vt < 0 || at < 0) throw new IOException("Missing track");
            vx.selectTrack(vt);
            ax.selectTrack(at);
            mm = new MediaMuxer(out.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int vo = mm.addTrack(vx.getTrackFormat(vt));
            int ao = mm.addTrack(ax.getTrackFormat(at));
            mm.start();
            started = true;
            interleave(vx, ax, mm, vo, ao);
        } finally {
            try { if (mm != null && started) mm.stop(); } catch (Throwable ignored) { }
            try { if (mm != null) mm.release(); } catch (Throwable ignored) { }
            vx.release();
            ax.release();
        }
    }

    private static int firstTrack(MediaExtractor x, String prefix) {
        for (int i = 0; i < x.getTrackCount(); i++) {
            String m = x.getTrackFormat(i).getString(MediaFormat.KEY_MIME);
            if (m != null && m.startsWith(prefix)) return i;
        }
        return -1;
    }

    /**
     * Writes picture and sound side by side in time order, each moved to start at zero. Instagram's
     * DASH streams carry the times of the whole broadcast: the sound could start long after the
     * picture had ended, so players showed a silent video although the sound was in the file.
     */
    private static void interleave(MediaExtractor vx, MediaExtractor ax, MediaMuxer mm, int vo, int ao) {
        ByteBuffer buf = ByteBuffer.allocate(2 * 1024 * 1024);
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        long v0 = vx.getSampleTime(), a0 = ax.getSampleTime();
        boolean vDone = v0 < 0, aDone = a0 < 0;
        long vLast = -1, aLast = -1;
        int vN = 0, aN = 0;
        while (!vDone || !aDone) {
            long vt = vDone ? Long.MAX_VALUE : vx.getSampleTime() - v0;
            long at = aDone ? Long.MAX_VALUE : ax.getSampleTime() - a0;
            boolean video = vt <= at;
            MediaExtractor x = video ? vx : ax;
            buf.clear();
            int n = x.readSampleData(buf, 0);
            if (n < 0) {
                if (video) vDone = true; else aDone = true;
                continue;
            }
            long t = Math.max(0, video ? vt : at);
            // times must keep growing inside a track
            if (video) { if (t <= vLast) t = vLast + 1; vLast = t; vN++; }
            else { if (t <= aLast) t = aLast + 1; aLast = t; aN++; }
            info.offset = 0;
            info.size = n;
            info.presentationTimeUs = t;
            info.flags = (x.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_SYNC) != 0 ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0;
            mm.writeSampleData(video ? vo : ao, buf, info);
            if (!x.advance()) { if (video) vDone = true; else aDone = true; }
        }
        instafel.app.diag.Diag.note("grab.mux_tracks", "video " + vN + " samples from " + v0 + "us, sound " + aN
                + " samples from " + a0 + "us, lengths " + vLast / 1000 + "/" + aLast / 1000 + " ms");
        if (aN == 0) throw new IllegalStateException("sound stream had no samples");
    }

    private static void copy(MediaExtractor x, MediaMuxer mm, int track) {
        ByteBuffer buf = ByteBuffer.allocate(1024 * 1024);
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        while (true) {
            buf.clear();
            int n = x.readSampleData(buf, 0);
            if (n < 0) break;
            info.offset = 0;
            info.size = n;
            info.presentationTimeUs = x.getSampleTime();
            info.flags = (x.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_SYNC) != 0 ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0;
            mm.writeSampleData(track, buf, info);
            x.advance();
        }
    }

    private static String publish(Context app, File file, String name, String mime, String root, Uri collection) throws IOException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver r = app.getContentResolver();
            String rel = root + "/" + FOLDER;
            ContentValues v = new ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            v.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, rel);
            v.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri uri = r.insert(collection, v);
            if (uri == null) throw new IOException("The gallery refused the file");
            try (InputStream in = new FileInputStream(file); OutputStream out = r.openOutputStream(uri)) {
                if (out == null) throw new IOException("Cannot open the destination");
                byte[] buf = new byte[64 * 1024];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            v.clear();
            v.put(MediaStore.MediaColumns.IS_PENDING, 0);
            r.update(uri, v, null, null);
            return rel + "/" + name;
        }
        File dir = app.getExternalFilesDir(root.equals("Pictures") ? Environment.DIRECTORY_PICTURES
                : root.equals("Movies") ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_MUSIC);
        if (dir == null) throw new IOException("No external storage");
        File dest = new File(dir, name);
        try (InputStream in = new FileInputStream(file); OutputStream out = new FileOutputStream(dest)) {
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
        return dest.getAbsolutePath();
    }
}
