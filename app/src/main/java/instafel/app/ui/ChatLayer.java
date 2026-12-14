package instafel.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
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
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import instafel.app.R;
import instafel.app.activity.ifl_a_chat_bg;
import instafel.app.activity.ifl_a_voice_picker;
import instafel.app.diag.Diag;
import instafel.app.media.DmMedia;
import instafel.app.voice.VoiceBridge;

/**
 * Everything added to a chat. The chat is drawn with Jetpack Compose, so it is found by the views
 * that still have names (composer bar, message list) and, inside them, by Compose's own nodes.
 */
public final class ChatLayer {
    private static final Pattern MIC = Pattern.compile("(?i)voice|\\bmic|audio|صوت|بصمة|ميكروفون|مايك");
    private static final Pattern LENGTH = Pattern.compile("\\d{1,2}:\\d{2}");
    private static final long EVERY_MS = 700;

    private static final WeakHashMap<Activity, ChatLayer> ACTIVE = new WeakHashMap<>();
    private static boolean installed;

    private final Activity activity;
    private final FrameLayout layer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ImageView file, download, background;
    private final View mic;
    private final List<ImageView> bubbles = new ArrayList<>();
    private final WeakHashMap<View, Object[]> painted = new WeakHashMap<>();
    private View micTarget;
    private final Rect micRect = new Rect();
    private boolean touching;
    private String chat = "";
    private String lastStatus = "";

    public static void start(Application application) {
        if (installed) return;
        installed = true;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) {
                if (a.getClass().getName().startsWith("instafel.") || ACTIVE.containsKey(a)) return;
                try {
                    ChatLayer c = new ChatLayer(a);
                    ACTIVE.put(a, c);
                    c.tick.run();
                } catch (Throwable t) {
                    Diag.note("chat.start", String.valueOf(t));
                }
            }
            @Override public void onActivityPaused(Activity a) { stop(a); }
            @Override public void onActivityDestroyed(Activity a) { stop(a); }
            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
        });
    }

    private static void stop(Activity a) {
        ChatLayer c = ACTIVE.remove(a);
        if (c != null) {
            c.handler.removeCallbacks(c.tick);
            ((ViewGroup) a.getWindow().getDecorView()).removeView(c.layer);
        }
    }

    private ChatLayer(Activity a) {
        activity = a;
        layer = new FrameLayout(a);
        layer.setTag("ifl_layer");
        layer.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        ((ViewGroup) a.getWindow().getDecorView()).addView(layer, new FrameLayout.LayoutParams(-1, -1));
        file = button(Icons.voiceFile(), R.string.ifl_voice_tile_title, v -> openPicker());
        download = button(Icons.download(), R.string.ifl_grab_chat, v -> mediaList());
        background = button(Icons.more(), R.string.ifl_chatbg_title, v -> backgroundMenu());
        mic = new View(a);
        mic.setOnTouchListener(new Gesture());
        mic.setVisibility(View.GONE);
        layer.addView(mic, new FrameLayout.LayoutParams(1, 1, Gravity.TOP | Gravity.LEFT));
    }

    private int dp(int v) {
        return Math.round(v * activity.getResources().getDisplayMetrics().density);
    }

    private ImageView button(Drawable icon, int label, View.OnClickListener click) {
        ImageView b = new ImageView(activity);
        b.setImageDrawable(icon);
        b.setContentDescription(activity.getString(label));
        b.setOnClickListener(v -> {
            Icons.pop(v);
            click.onClick(v);
        });
        b.setElevation(dp(6));
        b.setVisibility(View.GONE);
        layer.addView(b, new FrameLayout.LayoutParams(dp(34), dp(34), Gravity.TOP | Gravity.LEFT));
        return b;
    }

    private View byName(String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        View v = id == 0 ? null : activity.getWindow().getDecorView().findViewById(id);
        return v != null && v.isShown() && v.getGlobalVisibleRect(new Rect()) ? v : null;
    }

    /** Position of a screen point inside our layer. */
    private void put(View v, int screenX, int screenY) {
        int[] origin = new int[2];
        layer.getLocationOnScreen(origin);
        v.setTranslationX(screenX - origin[0]);
        v.setTranslationY(screenY - origin[1]);
        v.setVisibility(View.VISIBLE);
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            try {
                if (!touching) update();
            } catch (Throwable t) {
                Diag.note("chat.error", android.util.Log.getStackTraceString(t));
            }
            handler.postDelayed(this, EVERY_MS);
        }
    };

    private void hide() {
        file.setVisibility(View.GONE);
        download.setVisibility(View.GONE);
        background.setVisibility(View.GONE);
        mic.setVisibility(View.GONE);
        for (View b : bubbles) b.setVisibility(View.GONE);
    }

    private void update() {
        View composer = byName("message_composer_bar");
        // a story, a sheet or the media viewer on top of the chat
        if (composer == null || byName("reel_viewer_root") != null || byName("bottom_sheet_container_view") != null) {
            hide();
            return;
        }
        int[] at = new int[2];
        composer.getLocationOnScreen(at);
        int screenWidth = activity.getWindow().getDecorView().getWidth();

        chat = chatName();
        View list = byName("message_list_refresh_container");
        if (list != null) paint(list);

        put(download, dp(8), at[1] - dp(42));
        put(background, dp(48), at[1] - dp(42));

        ComposeNodes.Node micNode = null;
        for (ComposeNodes.Node n : ComposeNodes.read(composer)) {
            if (MIC.matcher(n.desc + " " + n.text).find() && n.bounds.width() < dp(90) && n.bounds.width() > 0) micNode = n;
        }
        if (micNode != null) {
            micTarget = ComposeNodes.host(composer);
            micRect.set(micNode.bounds);
            mic.getLayoutParams().width = micRect.width();
            mic.getLayoutParams().height = micRect.height();
            mic.requestLayout();
            put(mic, micRect.left, micRect.top);
            file.setVisibility(View.GONE);
        } else {
            mic.setVisibility(View.GONE);
            put(file, screenWidth - dp(42), at[1] - dp(42));
        }

        int used = 0;
        if (list != null) {
            for (ComposeNodes.Node n : ComposeNodes.read(list)) {
                String label = n.desc + " " + n.text;
                if (!MIC.matcher(label).find() || !LENGTH.matcher(label).find() || n.bounds.top < 0 || n.bounds.bottom > at[1]) continue;
                if (used == bubbles.size()) bubbles.add(button(Icons.download(), R.string.ifl_grab_chat, v -> { }));
                ImageView b = bubbles.get(used++);
                String length = label;
                b.setOnClickListener(v -> DmMedia.saveVoiceLike(activity, length));
                int right = n.bounds.right + dp(4);
                put(b, right + dp(34) <= screenWidth ? right : n.bounds.left - dp(38), n.bounds.centerY() - dp(17));
            }
        }
        for (int i = used; i < bubbles.size(); i++) bubbles.get(i).setVisibility(View.GONE);

        String status = "composer=yes mic=" + (micNode != null) + " list=" + (list != null) + " voiceBubbles=" + used
                + " chatNamed=" + !chat.isEmpty() + " on " + activity.getClass().getSimpleName();
        if (!status.equals(lastStatus)) {
            lastStatus = status;
            Overlay.say("ChatLayer", status);
        }
    }

    /** What the header calls this chat: the avatar's description, else the header's first text. */
    private String chatName() {
        View avatar = byName("floating_header_avatar");
        if (avatar != null && avatar.getContentDescription() != null) return avatar.getContentDescription().toString();
        View header = byName("direct_thread_header");
        for (ComposeNodes.Node n : ComposeNodes.read(header)) if (!n.text.isEmpty()) return n.text;
        return chat;
    }

    private void openPicker() {
        if (!VoiceBridge.isReady()) {
            Toast.makeText(activity, R.string.ifl_voice_not_ready, Toast.LENGTH_LONG).show();
            return;
        }
        activity.startActivity(new Intent(activity, ifl_a_voice_picker.class));
    }

    private void mediaList() {
        DmMedia.choose(activity);
    }

    // ---- background -------------------------------------------------------------------------------

    public static File backgroundFile(Context c, String chat) {
        return new File(c.getFilesDir(), "ifl_bg_" + Integer.toHexString(chat.hashCode()) + ".jpg");
    }

    private void backgroundMenu() {
        String name = chat;
        String[] items = {activity.getString(R.string.ifl_chatbg_pick), activity.getString(R.string.ifl_chatbg_remove)};
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(R.string.ifl_chatbg_title)
                .setItems(items, (d, which) -> {
                    if (which == 1) backgroundFile(activity, name).delete();
                    else activity.startActivity(new Intent(activity, ifl_a_chat_bg.class).putExtra("chat", name));
                })
                .show();
    }

    private void paint(View list) {
        File f = backgroundFile(activity, chat);
        String stamp = f.isFile() ? f.getName() + f.lastModified() : "";
        Object[] now = painted.get(list);
        if (now == null) {
            if (stamp.isEmpty()) return;
            now = new Object[]{"", list.getBackground()};
            painted.put(list, now);
        }
        if (now[0].equals(stamp)) return;
        now[0] = stamp;
        Bitmap b = stamp.isEmpty() ? null : BitmapFactory.decodeFile(f.getAbsolutePath());
        list.setBackground(b == null ? (Drawable) now[1] : new Cover(b));
        Diag.note("chatbg", "applied=" + (b != null));
    }

    /** Fills the area, cropping instead of stretching, dimmed so messages stay readable. */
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

    // ---- microphone -------------------------------------------------------------------------------

    /** Short tap: record or send a file. Holding or sliding is passed on to Instagram. */
    private final class Gesture implements View.OnTouchListener {
        private MotionEvent down;
        private boolean forwarding;
        private Runnable hold;

        @Override public boolean onTouch(View button, MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    touching = true;
                    forwarding = false;
                    down = MotionEvent.obtain(e);
                    hold = () -> begin(button);
                    button.postDelayed(hold, 220);
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (!forwarding && down != null && Math.hypot(e.getRawX() - down.getRawX(), e.getRawY() - down.getRawY())
                            > ViewConfiguration.get(activity).getScaledTouchSlop()) begin(button);
                    if (forwarding) pass(button, e);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    button.removeCallbacks(hold);
                    if (forwarding) pass(button, e);
                    else if (e.getActionMasked() == MotionEvent.ACTION_UP) menu();
                    forwarding = false;
                    touching = false;
                    break;
                default:
                    if (forwarding) pass(button, e);
            }
            return true;
        }

        private void begin(View button) {
            if (forwarding || down == null) return;
            button.removeCallbacks(hold);
            forwarding = true;
            pass(button, down);
        }

        private void pass(View button, MotionEvent e) {
            if (micTarget == null) return;
            int[] from = new int[2];
            int[] to = new int[2];
            button.getLocationOnScreen(from);
            micTarget.getLocationOnScreen(to);
            MotionEvent copy = MotionEvent.obtain(e);
            copy.offsetLocation(from[0] - to[0], from[1] - to[1]);
            micTarget.dispatchTouchEvent(copy);
            copy.recycle();
        }
    }

    private void menu() {
        String[] items = {activity.getString(R.string.ifl_mic_record), activity.getString(R.string.ifl_voice_tile_title)};
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setItems(items, (d, which) -> {
                    if (which == 1) openPicker();
                    else handler.postDelayed(this::tapMic, 150);
                })
                .show();
    }

    private void tapMic() {
        View target = micTarget;
        if (target == null) return;
        int[] at = new int[2];
        target.getLocationOnScreen(at);
        float x = micRect.centerX() - at[0], y = micRect.centerY() - at[1];
        long t = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, y, 0);
        target.dispatchTouchEvent(down);
        down.recycle();
        handler.postDelayed(() -> {
            MotionEvent up = MotionEvent.obtain(t, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x, y, 0);
            target.dispatchTouchEvent(up);
            up.recycle();
        }, 60);
    }
}
