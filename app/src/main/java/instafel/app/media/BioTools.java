package instafel.app.media;

import android.app.Application;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.List;

import instafel.app.ui.Icons;
import instafel.app.ui.Overlay;
import instafel.app.ui.TextActions;
import instafel.app.ui.ViewText;

/** A button beside the name on a profile that copies or translates the bio. */
public final class BioTools extends Overlay {
    private static final BioTools INSTANCE = new BioTools();

    private BioTools() {}

    public static void start(Application application) {
        INSTANCE.install(application);
    }

    @Override protected int sizeDp() {
        return 28;
    }

    @Override protected void anchors(Screen screen, List<View> out) {
        screen.collect(screen.decor, out, "profile_header_full_name", "profile_header_full_name_above_vanity");
    }

    @Override protected ImageView create(Screen screen, View name) {
        ImageView b = new ImageView(screen.activity);
        b.setImageDrawable(Icons.text());
        b.setOnClickListener(v -> {
            Icons.pop(v);
            TextActions.show(screen.activity, bio(name));
        });
        return b;
    }

    @Override protected boolean place(Screen screen, View name, int size, int[] out) {
        screen.locate(name, out);
        boolean rtl = name.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        out[0] = rtl ? screen.dp(12) : screen.layer.getWidth() - size - screen.dp(12);
        out[1] += (name.getHeight() - size) / 2;
        return true;
    }

    /** Everything the header shows under the name. */
    private String bio(View name) {
        if (!(name.getParent() instanceof ViewGroup)) return "";
        ViewGroup header = (ViewGroup) name.getParent();
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < header.getChildCount(); i++) {
            View child = header.getChildAt(i);
            if (child == name || child.getTop() < name.getBottom() - 2) continue;
            String text = ViewText.of(child);
            if (text.isEmpty()) continue;
            if (out.length() > 0) out.append('\n');
            out.append(text);
        }
        return out.toString();
    }
}
