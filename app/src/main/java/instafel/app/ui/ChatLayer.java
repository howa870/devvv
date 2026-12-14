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
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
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
import instafel.app.voice.VoiceJob;

/**
 * Everything added to a chat. The chat is drawn with Jetpack Compose, so it is found by the views
 * that still have names (composer bar, message list) and, inside them, by Compose's own nodes.
 */
public final class ChatLayer {
    private static final Pattern MIC = Pattern.compile("(?i)voice|\\bmic|audio|صوت|بصمة|ميكروفون|مايك");
    private static final Pattern LENGTH = Pattern.compile("\\d{1,2}:\\d{2}");
    private static final long EVERY_MS = 350;

    private static final WeakHashMap<Activity, ChatLayer> ACTIVE = new WeakHashMap<>();
    private static boolean installed;
    private static String currentChat = "";
    private static final String ROW = "ifl_bg_row";

    /** Name of the chat last seen on screen. */
    public static String currentChat() {
        return currentChat;
    }

    private final Activity activity;
    private final FrameLayout layer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ImageView file;
    private final LinearLayout converting;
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
            VoiceJob.leaving(a);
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
        converting = pill();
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
        b.setContentDescription(Txt.s(label));
        b.setOnClickListener(v -> {
            Icons.pop(v);
            click.onClick(v);
        });
        b.setElevation(dp(6));
        b.setVisibility(View.GONE);
        layer.addView(b, new FrameLayout.LayoutParams(dp(34), dp(34), Gravity.TOP | Gravity.LEFT));
        return b;
    }

    /** "Converting" notice. It takes no touches, so the chat works underneath. */
    private LinearLayout pill() {
        LinearLayout p = new LinearLayout(activity);
        p.setGravity(Gravity.CENTER_VERTICAL);
        p.setPadding(dp(12), dp(6), dp(12), dp(6));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0xE6222222);
        shape.setCornerRadius(dp(20));
        p.setBackground(shape);
        ProgressBar spinner = new ProgressBar(activity);
        p.addView(spinner, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView text = new TextView(activity);
        text.setText(Txt.s(R.string.ifl_voice_converting));
        text.setTextColor(0xFFFFFFFF);
        text.setPadding(dp(8), 0, dp(8), 0);
        p.addView(text);
        p.setElevation(dp(6));
        p.setVisibility(View.GONE);
        layer.addView(p, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT));
        return p;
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
        converting.setVisibility(View.GONE);
        mic.setVisibility(View.GONE);
        for (View b : bubbles) b.setVisibility(View.GONE);
    }

    private void update() {
        addBackgroundRow();
        View composer = byName("message_composer_bar");
        View sheet = byName("bottom_sheet_container_view");
        if (sheet != null) {
            hide();
            comments(sheet);
            return;
        }
        // a story, a message menu or nothing of a chat
        if (composer == null || byName("reel_viewer_root") != null || byName("message_actions_container") != null) {
            hide();
            return;
        }
        int[] at = new int[2];
        composer.getLocationOnScreen(at);
        int screenWidth = activity.getWindow().getDecorView().getWidth();

        chat = chatName();
        if (!chat.isEmpty()) currentChat = chat;
        VoiceJob.tick(activity, chat);
        if (VoiceJob.isConverting()) put(converting, dp(96), at[1] - dp(40));
        else converting.setVisibility(View.GONE);
        View list = byName("message_list_refresh_container");
        if (list != null) paint(list);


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
        int texts = 0, media = 0;
        if (list != null) {
            List<ComposeNodes.Node> nodes = ComposeNodes.read(list);
            List<Rect> taken = new ArrayList<>();
            // voice messages: the duration is its own node inside the described bubble
            for (ComposeNodes.Node time : nodes) {
                if (!LENGTH.matcher(time.text).matches()) continue;
                ComposeNodes.Node bubble = null;
                for (ComposeNodes.Node n : nodes) {
                    if (n != time && !n.desc.isEmpty() && n.bounds.contains(time.bounds)
                            && n.bounds.width() > dp(150) && n.bounds.height() < dp(110)
                            && (bubble == null || n.bounds.height() < bubble.bounds.height())) bubble = n;
                }
                if (bubble == null || covered(taken, bubble.bounds)) continue;
                taken.add(bubble.bounds);
                String length = time.text;
                used = under(used, bubble.bounds, dp(2), at[1], v -> DmMedia.saveVoiceLike(activity, length));
            }
            // photos, videos and shared posts: tall boxes narrower than the row, largest first
            List<ComposeNodes.Node> tall = new ArrayList<>();
            for (ComposeNodes.Node n : nodes) {
                if (n.text.isEmpty() && n.bounds.width() > dp(120) && n.bounds.height() > dp(150)
                        && n.bounds.width() < screenWidth * 0.85f) tall.add(n);
            }
            tall.sort((x, y) -> Integer.compare(y.bounds.width() * y.bounds.height(), x.bounds.width() * x.bounds.height()));
            for (ComposeNodes.Node n : tall) {
                if (covered(taken, n.bounds)) continue;
                taken.add(n.bounds);
                media++;
                used = under(used, n.bounds, dp(2), at[1], v -> DmMedia.chooseVisual(activity));
            }
            for (ComposeNodes.Node n : nodes) {
                if (n.text.isEmpty() || n.bounds.height() < dp(16) || n.bounds.width() >= screenWidth * 0.85f
                        || (n.text.length() <= 14 && LENGTH.matcher(n.text).find()) || covered(taken, n.bounds)) continue;
                taken.add(n.bounds);
                texts++;
                String text = n.text;
                used = under(used, n.bounds, dp(10), at[1], v -> PngExport.show(activity, text));
            }
        }
        for (int i = used; i < bubbles.size(); i++) bubbles.get(i).setVisibility(View.GONE);

        String status = "composer=yes mic=" + (micNode != null) + " list=" + (list != null) + " buttons=" + used + " media=" + media + " texts=" + texts
                + " chatNamed=" + !chat.isEmpty() + " on " + activity.getClass().getSimpleName();
        if (!status.equals(lastStatus)) {
            lastStatus = status;
            Overlay.say("ChatLayer", status);
        }
    }

    private static boolean covered(List<Rect> taken, Rect area) {
        for (Rect r : taken) if (Rect.intersects(r, area)) return true;
        return false;
    }

    /** Places the next pooled button just below an element, if there is room above {@code floor}. */
    private int under(int used, Rect element, int gap, int floor, View.OnClickListener click) {
        int y = element.bottom + gap;
        if (element.top < 0 || y + dp(26) > floor) return used;
        if (used == bubbles.size()) {
            ImageView b = button(Icons.download(), R.string.ifl_grab_chat, v -> { });
            b.getLayoutParams().width = dp(26);
            b.getLayoutParams().height = dp(26);
            b.setAlpha(0.85f);
            bubbles.add(b);
        }
        ImageView b = bubbles.get(used);
        b.setOnClickListener(click);
        put(b, Math.max(0, element.left), y);
        return used + 1;
    }

    /** A save button under every comment in the comments sheet, which is drawn with Compose. */
    private void comments(View sheet) {
        int screenWidth = activity.getWindow().getDecorView().getWidth();
        int screenHeight = activity.getWindow().getDecorView().getHeight();
        int used = 0;
        for (ComposeNodes.Node n : ComposeNodes.read(sheet)) {
            if (!n.clickable || n.text.isEmpty() || n.desc.isEmpty() || n.bounds.height() < dp(30)
                    || n.bounds.width() < screenWidth * 0.5f || n.bounds.width() > screenWidth * 0.85f) continue;
            String text = n.text;
            used = under(used, n.bounds, dp(1), screenHeight - dp(90), v -> PngExport.show(activity, text));
        }
        for (int i = used; i < bubbles.size(); i++) bubbles.get(i).setVisibility(View.GONE);
    }

    /** The title written in the header, else the avatar's description. */
    private String chatName() {
        ComposeNodes.Node title = null;
        for (ComposeNodes.Node n : ComposeNodes.read(byName("direct_thread_header"))) {
            if (!n.text.isEmpty() && (title == null || n.bounds.top < title.bounds.top)) title = n;
        }
        if (title != null) return title.text;
        View avatar = byName("floating_header_avatar");
        if (avatar != null && avatar.getContentDescription() != null) return avatar.getContentDescription().toString();
        return chat;
    }

    private void openPicker() {
        if (!VoiceBridge.isReady()) {
            Toast.makeText(activity, Txt.s(R.string.ifl_voice_not_ready), Toast.LENGTH_LONG).show();
            return;
        }
        activity.startActivity(new Intent(activity, ifl_a_voice_picker.class));
    }

    // ---- background -------------------------------------------------------------------------------

    public static File backgroundFile(Context c, String chat) {
        return new File(c.getFilesDir(), "ifl_bg_" + Integer.toHexString(chat.hashCode()) + ".jpg");
    }

    /** Puts a "chat background" row under the theme row of the chat's info page. */
    private void addBackgroundRow() {
        View theme = byName("theme_section");
        if (theme == null || !(theme.getParent() instanceof LinearLayout)) return;
        LinearLayout parent = (LinearLayout) theme.getParent();
        if (parent.findViewWithTag(ROW) != null) return;
        TextView row = new TextView(activity);
        row.setTag(ROW);
        row.setText(Txt.s(R.string.ifl_chatbg_title));
        row.setTextSize(16);
        TextView sample = firstText(theme);
        if (sample != null) row.setTextColor(sample.getCurrentTextColor());
        row.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        row.setPadding(dp(16), dp(16), dp(16), dp(16));
        row.setOnClickListener(v -> backgroundMenu());
        parent.addView(row, parent.indexOfChild(theme) + 1,
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        Overlay.say("ChatBackgroundRow", "added");
    }

    private static TextView firstText(View v) {
        if (v instanceof TextView) return (TextView) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                TextView found = firstText(g.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private void backgroundMenu() {
        // the info page covers the chat, so the chat we came from is the one meant
        String name = currentChat;
        String[] items = {Txt.s(R.string.ifl_chatbg_pick), Txt.s(R.string.ifl_chatbg_remove)};
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Txt.s(name.isEmpty() ? Txt.s(R.string.ifl_chatbg_title) : name))
                .setItems(items, (d, which) -> {
                    if (name.isEmpty()) Toast.makeText(activity, Txt.s(R.string.ifl_voice_not_ready), Toast.LENGTH_LONG).show();
                    else if (which == 1) backgroundFile(activity, name).delete();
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
        Diag.note("chatbg.paint", "applied=" + (b != null) + " file=" + (stamp.isEmpty() ? 0 : f.length()));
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
        String[] items = {Txt.s(R.string.ifl_mic_record), Txt.s(R.string.ifl_voice_tile_title)};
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
