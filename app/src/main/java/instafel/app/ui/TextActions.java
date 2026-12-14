package instafel.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

import instafel.app.R;
import instafel.app.features.Translator;

/** The "copy or translate" dialog used for captions and bios. */
public final class TextActions {
    private TextActions() {}

    public static void show(Activity activity, String text) {
        if (text == null || text.trim().isEmpty()) {
            Toast.makeText(activity, R.string.ifl_text_none, Toast.LENGTH_SHORT).show();
            return;
        }
        String[] items = {activity.getString(R.string.ifl_text_copy),
                activity.getString(R.string.ifl_text_translate, Translator.NAMES[Translator.selected(activity)])};
        dialog(activity).setItems(items, (d, which) -> {
            if (which == 0) copy(activity, text);
            else translate(activity, text);
        }).show();
    }

    public static void copy(Context c, String text) {
        ClipboardManager clipboard = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("instagram", text));
        Toast.makeText(c, R.string.ifl_text_copied, Toast.LENGTH_SHORT).show();
    }

    private static void translate(Activity activity, String text) {
        Toast.makeText(activity, R.string.ifl_text_translating, Toast.LENGTH_SHORT).show();
        Translator.translate(activity, text, out -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (out == null) {
                Toast.makeText(activity, R.string.ifl_text_translate_failed, Toast.LENGTH_LONG).show();
                return;
            }
            dialog(activity)
                    .setMessage(out)
                    .setPositiveButton(R.string.ifl_text_copy, (d, w) -> copy(activity, out))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });
    }

    private static AlertDialog.Builder dialog(Context c) {
        return new AlertDialog.Builder(c, android.R.style.Theme_DeviceDefault_Dialog_Alert);
    }
}
