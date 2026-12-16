package venista.app.ui;

import android.content.Context;
import android.content.res.Resources;

import java.util.Locale;

/**
 * Thin helper around the app's string resources. The words of the added features live in the
 * resource tables (res/values*/strings.xml), NOT hardcoded here in the dex — this class only reads
 * them, so translators and the resource table are the single source of truth.
 */
public final class Txt {
    private static Context app;

    private Txt() {}

    public static void attach(Context context) {
        app = context.getApplicationContext();
    }

    public static String s(int id) {
        try {
            if ((id >>> 24) == 1) return Resources.getSystem().getString(id);
            return app == null ? "" : app.getString(id);
        } catch (Throwable t) {
            return "";
        }
    }

    public static String s(int id, Object... args) {
        try {
            return String.format(Locale.US, s(id), args);
        } catch (Throwable t) {
            return s(id);
        }
    }

    /** Lets callers wrap any label without caring whether it is already text. */
    public static CharSequence s(CharSequence text) {
        return text;
    }
}
