package instafel.app.media;

import android.app.Application;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.List;

import instafel.app.R;
import instafel.app.ui.ComposeNodes;
import instafel.app.ui.Txt;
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
            android.app.Activity a = screen.activity;
            String[] items = {Txt.s(R.string.ifl_bio_text), Txt.s(R.string.ifl_account_info)};
            new android.app.AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setItems(items, (d, which) -> {
                        if (which == 0) TextActions.show(a, bio(screen, name));
                        else accountInfo(a, screen, name);
                    })
                    .show();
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

    /**
     * Everything the profile shows, in one selectable text: username, name, pronouns, counts, bio,
     * and the account ID (from Instagram's own profile request), with Copy all / Copy ID.
     */
    private void accountInfo(android.app.Activity a, Screen screen, View name) {
        String id = ProfileInfo.lastId();
        StringBuilder sb = new StringBuilder();
        line(sb, "@", text(screen, "action_bar_title", "igds_action_bar_title"));
        line(sb, "", ViewText.of(name));
        line(sb, "", text(screen, "profile_header_pronouns_above_vanity", "profile_header_pronouns"));
        line(sb, "ID: ", id.isEmpty() ? Txt.s(R.string.ifl_account_id_unknown) : id);
        String[][] counts = {
                {"profile_header_familiar_post_count_value", "profile_header_familiar_post_count_label"},
                {"profile_header_familiar_followers_value", "profile_header_familiar_followers_label"},
                {"profile_header_familiar_following_value", "profile_header_familiar_following_label"}};
        for (String[] c : counts) {
            String v = text(screen, c[0]), l = text(screen, c[1]);
            if (!v.isEmpty()) line(sb, "", v + " " + l);
        }
        String bio = bio(screen, name);
        if (!bio.isEmpty()) sb.append("\n").append(bio).append("\n");
        sb.append("\n").append(Txt.s(R.string.ifl_account_joined_hint));
        final String all = sb.toString().trim();
        android.widget.TextView t = new android.widget.TextView(a);
        int pad = Math.round(20 * a.getResources().getDisplayMetrics().density);
        t.setPadding(pad, pad, pad, 0);
        t.setTextSize(15);
        t.setTextColor(0xFFFFFFFF);
        t.setTextIsSelectable(true);
        t.setText(all);
        android.widget.ScrollView sv = new android.widget.ScrollView(a);
        sv.addView(t);
        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Txt.s(R.string.ifl_account_info))
                .setView(sv)
                .setNeutralButton(Txt.s(R.string.ifl_text_copy), (d, w) -> TextActions.copy(a, all));
        if (!id.isEmpty()) b.setPositiveButton(Txt.s(R.string.ifl_account_copy_id), (d, w) -> TextActions.copy(a, id));
        b.setNegativeButton(Txt.s(android.R.string.cancel), null);
        b.show();
    }

    private static void line(StringBuilder sb, String prefix, String value) {
        if (value == null || value.trim().isEmpty()) return;
        sb.append(prefix).append(value.trim()).append('\n');
    }

    private static String text(Screen screen, String... names) {
        View v = screen.first(names);
        return v == null ? "" : ViewText.of(v).replace('\n', ' ').trim();
    }

    /**
     * The bio. Instagram draws it with Jetpack Compose (profile_user_info_compose_view), which has
     * no text views, so it is read from Compose's own nodes, top to bottom. Older layouts with
     * plain views are still read the old way.
     */
    private String bio(Screen screen, View name) {
        View compose = screen.first("profile_user_info_compose_view");
        if (compose != null) {
            java.util.List<ComposeNodes.Node> nodes = new java.util.ArrayList<>();
            for (ComposeNodes.Node n : ComposeNodes.read(compose)) {
                String t = n.text.trim();
                if (t.isEmpty()) continue;
                // a parent node repeats the text of its children: keep only the innermost ones
                boolean repeated = false;
                for (ComposeNodes.Node m : nodes) {
                    if (m.text.trim().equals(t)) { repeated = true; break; }
                }
                if (!repeated) nodes.add(n);
            }
            java.util.Collections.sort(nodes, (a, b) -> a.bounds.top != b.bounds.top
                    ? Integer.compare(a.bounds.top, b.bounds.top) : Integer.compare(a.bounds.left, b.bounds.left));
            StringBuilder out = new StringBuilder();
            for (ComposeNodes.Node n : nodes) {
                String t = n.text.trim();
                if (out.indexOf(t) >= 0) continue;
                if (out.length() > 0) out.append('\n');
                out.append(t);
            }
            instafel.app.diag.Diag.note("bio.read", "compose nodes=" + nodes.size() + " chars=" + out.length());
            if (out.length() > 0) return out.toString();
        }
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
