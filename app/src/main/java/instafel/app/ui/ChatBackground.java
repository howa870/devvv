package instafel.app.ui;

import android.app.AlertDialog;
import android.app.Application;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import instafel.app.R;
import instafel.app.activity.ifl_a_chat_bg;
import instafel.app.diag.Diag;

/** A picture of your own behind each chat, remembered by the chat's title. Only you see it. */
public final class ChatBackground extends Overlay {
    private static final ChatBackground INSTANCE = new ChatBackground();

    private static final class Applied {
        String stamp;
        Drawable original;
    }

    private final WeakHashMap<View, Applied> applied = new WeakHashMap<>();

    private ChatBackground() {}

    public static void start(Application application) {
        INSTANCE.install(application);
    }

    public static File file(android.content.Context c, String chat) {
        return new File(c.getFilesDir(), "ifl_bg_" + Integer.toHexString(chat.hashCode()) + ".jpg");
    }

    @Override protected int sizeDp() {
        return 28;
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        View box = screen.first("row_thread_composer_edittext");
        if (box == null) return;
        View list = largestList(screen.decor);
        String chat = title(screen);
        if (list == null || chat.isEmpty()) return;
        apply(screen, list, chat);
        out.add(list);
    }

    /** The message list: the biggest scrolling list on screen. */
    private static View largestList(View v) {
        if (v.getVisibility() != View.VISIBLE || !v.getGlobalVisibleRect(new Rect())) return null;
        for (Class<?> c = v.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().endsWith("RecyclerView")) return v;
        }
        View best = null;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View found = largestList(g.getChildAt(i));
                if (found != null && (best == null || (long) found.getWidth() * found.getHeight() > (long) best.getWidth() * best.getHeight())) best = found;
            }
        }
        return best;
    }

    private static String title(Screen screen) {
        View bar = screen.first("direct_thread_action_bar_left_aligned_container", "direct_thread_toggle_action_bar",
                "direct_channel_action_bar", "direct_interest_channel_action_bar", "action_bar_container", "action_bar");
        if (bar == null) return "";
        String text = ViewText.firstWritten(bar); // the name; "active now" comes after it
        int line = text.indexOf('\n');
        return line < 0 ? text : text.substring(0, line).trim();
    }

    private void apply(Screen screen, View list, String chat) {
        File f = file(screen.activity, chat);
        String stamp = f.isFile() ? f.getName() + f.lastModified() : "";
        Applied now = applied.get(list);
        if (now == null) {
            if (stamp.isEmpty()) return;
            now = new Applied();
            now.original = list.getBackground();
            now.stamp = "";
            applied.put(list, now);
        }
        if (now.stamp.equals(stamp)) return;
        now.stamp = stamp;
        Bitmap b = stamp.isEmpty() ? null : BitmapFactory.decodeFile(f.getAbsolutePath());
        list.setBackground(b == null ? now.original : new Cover(b));
        Diag.note("chatbg", "applied=" + (b != null) + " on " + list.getClass().getSimpleName());
    }

    /** Fills the whole area, cropping instead of stretching, dimmed so messages stay readable. */
    private static final class Cover extends Drawable {
        private final Bitmap bitmap;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);

        Cover(Bitmap b) {
            bitmap = b;
        }

        @Override public void draw(Canvas canvas) {
            Rect r = getBounds();
            float scale = Math.max(r.width() / (float) bitmap.getWidth(), r.height() / (float) bitmap.getHeight());
            Matrix m = new Matrix();
            m.setScale(scale, scale);
            m.postTranslate(r.left + (r.width() - bitmap.getWidth() * scale) / 2, r.top + (r.height() - bitmap.getHeight() * scale) / 2);
            canvas.save();
            canvas.clipRect(r);
            canvas.drawBitmap(bitmap, m, paint);
            canvas.drawColor(0x33000000);
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    @Override protected ImageView create(Screen screen, View list) {
        ImageView b = new ImageView(screen.activity);
        b.setImageDrawable(Icons.more());
        b.setAlpha(0.75f);
        b.setContentDescription(screen.activity.getString(R.string.ifl_chatbg_title));
        b.setOnClickListener(v -> {
            String chat = title(screen);
            if (chat.isEmpty()) return;
            String[] items = {screen.activity.getString(R.string.ifl_chatbg_pick), screen.activity.getString(R.string.ifl_chatbg_remove)};
            new AlertDialog.Builder(screen.activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(R.string.ifl_chatbg_title)
                    .setItems(items, (d, which) -> {
                        if (which == 1) file(screen.activity, chat).delete();
                        else screen.activity.startActivity(new Intent(screen.activity, ifl_a_chat_bg.class).putExtra("chat", chat));
                    })
                    .show();
        });
        return b;
    }

    @Override protected boolean place(Screen screen, View list, int size, int[] out) {
        screen.locate(list, out);
        out[0] += screen.dp(6);
        out[1] += screen.dp(6);
        return true;
    }
}
