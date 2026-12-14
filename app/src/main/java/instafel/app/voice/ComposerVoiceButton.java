package instafel.app.voice;

import android.app.AlertDialog;
import android.app.Application;
import android.content.Intent;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.List;

import instafel.app.R;
import instafel.app.activity.ifl_a_voice_picker;
import instafel.app.diag.Diag;
import instafel.app.ui.Icons;
import instafel.app.ui.Overlay;

/**
 * Sits invisibly on the chat's microphone button. A short tap offers "record" or "send a file";
 * holding is passed on to Instagram's button, so hold-to-record works as before. Chats whose
 * microphone cannot be found get a small floating button instead.
 */
public final class ComposerVoiceButton extends Overlay {
    private static final ComposerVoiceButton INSTANCE = new ComposerVoiceButton();
    private static final String[] MICS = {"row_thread_composer_voice", "row_thread_composer_button_voice",
            "thread_composer_external_voice_button", "reply_composer_voice_icon"};

    /** The microphone under the finger; kept as an anchor so the gesture is not cancelled. */
    private View held;

    private ComposerVoiceButton() {}

    public static void start(Application application) {
        INSTANCE.install(application);
    }

    @Override protected int sizeDp() {
        return 40;
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        if (held != null) {
            out.add(held);
            return;
        }
        for (String name : MICS) {
            View mic = screen.first(name);
            if (mic != null && opaque(mic)) {
                out.add(mic);
                return;
            }
        }
        View box = screen.first("row_thread_composer_edittext", "reply_composer_edit_text");
        if (box instanceof EditText && ((EditText) box).length() == 0) out.add(box);
    }

    private static boolean opaque(View v) {
        while (v != null) {
            if (v.getAlpha() < 0.1f) return false;
            v = v.getParent() instanceof View ? (View) v.getParent() : null;
        }
        return true;
    }

    private static boolean isBox(View anchor) {
        return anchor instanceof EditText;
    }

    @Override protected ImageView create(Screen screen, View anchor) {
        ImageView b = new ImageView(screen.activity);
        if (isBox(anchor)) {
            b.setImageDrawable(Icons.voiceFile());
            b.setOnClickListener(v -> openPicker(screen));
        } else {
            b.setOnTouchListener(new Gesture(screen, anchor));
        }
        b.setContentDescription(screen.activity.getString(R.string.ifl_voice_tile_title));
        return b;
    }

    @Override protected boolean place(Screen screen, View anchor, int size, int[] out) {
        screen.locate(anchor, out);
        if (isBox(anchor)) {
            boolean rtl = anchor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            out[0] += rtl ? 0 : anchor.getWidth() - size;
            out[1] -= size + screen.dp(8);
        } else {
            out[0] += (anchor.getWidth() - size) / 2;
            out[1] += (anchor.getHeight() - size) / 2;
        }
        return out[1] > 0;
    }

    private void openPicker(Screen screen) {
        if (!VoiceBridge.isReady()) {
            Diag.note("voice.step", "no voice controller for this chat");
            Toast.makeText(screen.activity, R.string.ifl_voice_not_ready, Toast.LENGTH_LONG).show();
            return;
        }
        screen.activity.startActivity(new Intent(screen.activity, ifl_a_voice_picker.class));
    }

    private void menu(Screen screen, View mic) {
        String[] items = {screen.activity.getString(R.string.ifl_mic_record), screen.activity.getString(R.string.ifl_voice_tile_title)};
        new AlertDialog.Builder(screen.activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setItems(items, (d, which) -> {
                    if (which == 1) openPicker(screen);
                    else mic.postDelayed(() -> tap(mic), 150);
                })
                .show();
    }

    private static void tap(View mic) {
        long t = SystemClock.uptimeMillis();
        send(mic, t, MotionEvent.ACTION_DOWN);
        mic.postDelayed(() -> send(mic, t, MotionEvent.ACTION_UP), 60);
    }

    private static void send(View mic, long down, int action) {
        MotionEvent e = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, mic.getWidth() / 2f, mic.getHeight() / 2f, 0);
        mic.dispatchTouchEvent(e);
        e.recycle();
    }

    private final class Gesture implements View.OnTouchListener {
        private final Screen screen;
        private final View mic;
        private MotionEvent down;
        private boolean forwarding;
        private Runnable hold;

        Gesture(Screen screen, View mic) {
            this.screen = screen;
            this.mic = mic;
        }

        @Override public boolean onTouch(View button, MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    held = mic;
                    forwarding = false;
                    down = MotionEvent.obtain(e);
                    hold = () -> begin(button);
                    button.postDelayed(hold, 220);
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (!forwarding && down != null && Math.hypot(e.getRawX() - down.getRawX(), e.getRawY() - down.getRawY())
                            > ViewConfiguration.get(button.getContext()).getScaledTouchSlop()) begin(button);
                    if (forwarding) pass(button, e);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    button.removeCallbacks(hold);
                    if (forwarding) pass(button, e);
                    else if (e.getActionMasked() == MotionEvent.ACTION_UP) menu(screen, mic);
                    forwarding = false;
                    held = null;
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
            int[] from = new int[2];
            int[] to = new int[2];
            button.getLocationOnScreen(from);
            mic.getLocationOnScreen(to);
            MotionEvent copy = MotionEvent.obtain(e);
            copy.offsetLocation(from[0] - to[0], from[1] - to[1]);
            mic.dispatchTouchEvent(copy);
            copy.recycle();
        }
    }
}
