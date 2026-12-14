package instafel.app.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

import instafel.app.R;
import instafel.app.voice.VoiceBridge;
import instafel.app.voice.VoiceMessageConverter;

/**
 * Picks a sound file over Instagram's chat, shows its waveform with a play button, and sends it as a
 * voice message only after confirmation.
 */
public class ifl_a_voice_picker extends Activity {
    private static final String STATE_URI = "uri";
    private Uri source;
    private MediaPlayer player;
    private AlertDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            VoiceBridge.pickAudio(this);
        } else if (savedInstanceState.getParcelable(STATE_URI) != null) {
            load((Uri) savedInstanceState.getParcelable(STATE_URI));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putParcelable(STATE_URI, source);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            finish();
            return;
        }
        load(data.getData());
    }

    private void load(Uri uri) {
        source = uri;
        Toast.makeText(this, R.string.ifl_voice_converting, Toast.LENGTH_SHORT).show();
        VoiceMessageConverter.convertAsync(this, uri, VoiceMessageConverter.DEFAULT_MAX_DURATION_MS,
                new VoiceMessageConverter.Callback() {
                    @Override public void onSuccess(VoiceMessageConverter.Result result) {
                        if (!isFinishing() && !isDestroyed()) preview(result);
                    }

                    @Override public void onError(Exception error) {
                        Toast.makeText(getApplicationContext(),
                                getString(R.string.ifl_voice_convert_error, String.valueOf(error.getMessage())),
                                Toast.LENGTH_LONG).show();
                        finish();
                    }
                });
    }

    private void preview(VoiceMessageConverter.Result result) {
        float density = getResources().getDisplayMetrics().density;
        int pad = Math.round(20 * density);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad, pad, 0);

        LinearLayout wave = new LinearLayout(this);
        wave.setGravity(Gravity.CENTER);
        wave.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        for (int level : result.waveform) {
            View bar = new View(this);
            bar.setBackgroundColor(0xFF8B5CF6);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Math.round((4 + level * 0.44f) * density), 1f);
            lp.setMarginEnd(Math.max(1, Math.round(density)));
            wave.addView(bar, lp);
        }
        box.addView(wave, new LinearLayout.LayoutParams(-1, Math.round(56 * density)));

        long seconds = result.durationMs / 1000;
        TextView time = new TextView(this);
        time.setGravity(Gravity.CENTER);
        time.setText(String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60));
        box.addView(time);

        Button play = new Button(this);
        play.setText(R.string.ifl_voice_play);
        play.setOnClickListener(v -> togglePlay(play, result));
        box.addView(play);

        dialog = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(R.string.ifl_voice_tile_title)
                .setView(box)
                .setPositiveButton(R.string.ifl_voice_send, (d, w) -> {
                    VoiceBridge.send(getApplicationContext(), result);
                    finish();
                })
                .setNegativeButton(android.R.string.cancel, (d, w) -> finish())
                .setNeutralButton(R.string.ifl_voice_another, (d, w) -> {
                    stopPlayer();
                    source = null;
                    VoiceBridge.pickAudio(this);
                })
                .setOnCancelListener(d -> finish())
                .show();
    }

    private void togglePlay(Button play, VoiceMessageConverter.Result result) {
        if (player != null) {
            stopPlayer();
            play.setText(R.string.ifl_voice_play);
            return;
        }
        try {
            player = new MediaPlayer();
            player.setDataSource(result.file.getAbsolutePath());
            player.setOnCompletionListener(mp -> {
                stopPlayer();
                play.setText(R.string.ifl_voice_play);
            });
            player.prepare();
            player.start();
            play.setText(R.string.ifl_voice_stop);
        } catch (Exception e) {
            stopPlayer();
        }
    }

    private void stopPlayer() {
        if (player == null) return;
        player.release();
        player = null;
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopPlayer();
    }

    @Override
    protected void onDestroy() {
        stopPlayer();
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
        super.onDestroy();
    }
}
