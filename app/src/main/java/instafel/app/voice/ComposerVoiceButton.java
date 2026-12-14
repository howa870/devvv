package instafel.app.voice;

import android.app.Application;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.List;

import instafel.app.R;
import instafel.app.activity.ifl_a_voice_picker;
import instafel.app.ui.Icons;
import instafel.app.ui.Overlay;

/** A button floating above the chat box that sends a sound file as a voice message. */
public final class ComposerVoiceButton extends Overlay {
    private static final ComposerVoiceButton INSTANCE = new ComposerVoiceButton();

    private ComposerVoiceButton() {}

    public static void start(Application application) {
        INSTANCE.install(application);
    }

    @Override protected int sizeDp() {
        return 40;
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        View box = screen.first("row_thread_composer_edittext");
        if (box == null) return;
        View container = screen.first("row_thread_composer_container", "message_composer_container");
        out.add(container != null ? container : box);
    }

    @Override protected ImageView create(Screen screen, View anchor) {
        ImageView b = new ImageView(screen.activity);
        b.setImageDrawable(Icons.voiceFile());
        b.setContentDescription(screen.activity.getString(R.string.ifl_voice_tile_title));
        b.setOnClickListener(v -> {
            Icons.pop(v);
            if (!VoiceBridge.isReady()) {
                Toast.makeText(screen.activity, R.string.ifl_voice_not_ready, Toast.LENGTH_LONG).show();
                return;
            }
            screen.activity.startActivity(new Intent(screen.activity, ifl_a_voice_picker.class));
        });
        return b;
    }

    @Override protected boolean place(Screen screen, View composer, int size, int[] out) {
        boolean rtl = composer.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        screen.locate(composer, out);
        out[0] += rtl ? screen.dp(12) : composer.getWidth() - size - screen.dp(12);
        out[1] -= size + screen.dp(8);
        return out[1] > 0;
    }
}
