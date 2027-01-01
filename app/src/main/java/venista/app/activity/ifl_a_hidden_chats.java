package venista.app.activity;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import venista.app.R;
import venista.app.dm.ChatList;
import venista.app.features.HiddenChats;
import venista.app.sec.PinVault;
import venista.app.ui.ChatLock;
import venista.app.ui.HiddenChatsUi;
import venista.app.ui.IosUi;
import venista.app.ui.Txt;

/**
 * INSTAVION Hidden & Locked Chats settings page styled after iOS Inset Grouped Settings
 * with Light/Dark/System support and animated iOS capsule toggle switches.
 */
public class ifl_a_hidden_chats extends Activity {
    private IosUi.Palette p;
    private LinearLayout hiddenBox, allBox;
    private TextView pinStatus;
    private List<ChatList.Chat> chats = new ArrayList<>();
    private String filter = "";

    private boolean ar() {
        return IosUi.isArabic(this);
    }

    @Override protected void onCreate(Bundle b) {
        p = IosUi.palette(this);
        setTheme(p.dark ? android.R.style.Theme_DeviceDefault_NoActionBar : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(p.bg);
        root.setFitsSystemWindows(true);
        root.setPadding(dp(16), dp(14), dp(16), dp(12));

        boolean rtl = getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        TextView back = text((rtl ? "› " : "‹ ") + Txt.s(R.string.ifl_back), 16, IosUi.ACCENT, true);
        back.setOnClickListener(v -> finish());
        root.addView(back);

        TextView title = text(Txt.s(R.string.ifl_hidden_title), 26, p.text, true);
        title.setPadding(dp(4), dp(6), dp(4), dp(10));
        root.addView(title);

        // Security controls — iOS grouped card
        LinearLayout controls = IosUi.groupedCard(this, p);

        LinearLayout pinRow = new LinearLayout(this);
        pinRow.setOrientation(LinearLayout.HORIZONTAL);
        pinRow.setGravity(Gravity.CENTER_VERTICAL);
        pinRow.setPadding(dp(16), dp(13), dp(14), dp(13));
        pinStatus = text("", 15.5f, IosUi.ACCENT, true);
        pinRow.addView(pinStatus, new LinearLayout.LayoutParams(0, -2, 1f));
        pinRow.addView(IosUi.chevron(this, p));
        pinRow.setOnClickListener(v -> {
            if (PinVault.hasPin(this)) ChatLock.promptChangePin(this);
            else ChatLock.promptSetupPin(this, this::refreshPinStatus);
        });
        controls.addView(pinRow);

        controls.addView(IosUi.hairline(this, p, 16, 0));

        TextView resetPin = text(ar() ? "إعادة تعيين / حذف رمز PIN" : "Reset / remove 4-digit PIN", 15, IosUi.IOS_RED, false);
        resetPin.setPadding(dp(16), dp(13), dp(16), dp(13));
        resetPin.setOnClickListener(v -> ChatLock.promptResetPin(this, this::refreshPinStatus));
        controls.addView(resetPin);

        controls.addView(IosUi.hairline(this, p, 16, 0));
        controls.addView(switchRow(ar() ? "قفل تلقائي عند مغادرة المحادثة" : "Auto-lock when leaving chat",
                PinVault.autoLockOnLeave(this), on -> PinVault.setAutoLockOnLeave(this, on)));

        controls.addView(IosUi.hairline(this, p, 16, 0));
        controls.addView(switchRow(Txt.s(R.string.ifl_hidden_notif_mute),
                HiddenChats.mute(this), on -> HiddenChats.setMute(this, on)));

        root.addView(controls);

        EditText search = new EditText(this);
        search.setHint(Txt.s(R.string.ifl_hidden_search));
        search.setTextColor(p.text);
        search.setHintTextColor(p.sub);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        search.setBackground(IosUi.rounded(p.searchBg, dp(11)));
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            public void onTextChanged(CharSequence s, int a, int c, int d) { }
            public void afterTextChanged(android.text.Editable e) { filter = e.toString().trim().toLowerCase(Locale.ROOT); render(); }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.topMargin = dp(12);
        slp.bottomMargin = dp(6);
        root.addView(search, slp);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        list.addView(IosUi.sectionHeader(this, Txt.s(R.string.ifl_hidden_section_hidden), p));
        hiddenBox = IosUi.groupedCard(this, p);
        list.addView(hiddenBox);

        list.addView(IosUi.sectionHeader(this, Txt.s(R.string.ifl_hidden_section_all), p));
        allBox = IosUi.groupedCard(this, p);
        list.addView(allBox);

        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        refreshPinStatus();
        new Thread(() -> {
            List<ChatList.Chat> c = ChatList.all(getApplicationContext());
            runOnUiThread(() -> { chats = c; render(); });
        }, "IflChats").start();
        render();
    }

    private interface BoolSetter { void set(boolean on); }

    private View switchRow(String label, boolean initial, BoolSetter setter) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(14), dp(10));
        row.addView(text(label, 15, p.text, false), new LinearLayout.LayoutParams(0, -2, 1f));
        IosUi.IosSwitch sw = new IosUi.IosSwitch(this, p.dark);
        sw.setChecked(initial, false);
        row.addView(sw);
        row.setOnClickListener(v -> {
            boolean next = !sw.isChecked();
            sw.setChecked(next, true);
            setter.set(next);
        });
        return row;
    }

    @Override protected void onResume() {
        super.onResume();
        refreshPinStatus();
    }

    private void refreshPinStatus() {
        if (pinStatus == null) return;
        if (PinVault.hasPin(this)) {
            pinStatus.setText(ar() ? "تغيير رمز PIN (4 أرقام) — مفعّل" : "Change 4-digit PIN (Enabled)");
        } else {
            pinStatus.setText(ar() ? "تعيين رمز PIN (4 أرقام) جديد" : "Set a new 4-digit PIN");
        }
    }

    private void render() {
        hiddenBox.removeAllViews();
        allBox.removeAllViews();
        int hCount = 0;
        for (String n : new ArrayList<>(HiddenChats.names())) {
            if (!filter.isEmpty() && !n.toLowerCase(Locale.ROOT).contains(filter)) continue;
            if (hCount++ > 0) hiddenBox.addView(IosUi.hairline(this, p, 16, 0));
            hiddenBox.addView(row(n, true));
        }
        int shown = 0;
        for (ChatList.Chat c : chats) {
            if (HiddenChats.isHidden(c.title)) continue;
            String hay = (c.title + " " + c.usernames).toLowerCase(Locale.ROOT);
            if (!filter.isEmpty() && !hay.contains(filter)) continue;
            if (shown > 300) break;
            if (shown++ > 0) allBox.addView(IosUi.hairline(this, p, 16, 0));
            allBox.addView(row(c.title, false));
        }
    }

    private View row(String name, boolean hidden) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(dp(16), dp(12), dp(16), dp(12));
        TextView t = text(name, 15.5f, p.text, false);
        l.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView act = text(Txt.s(hidden ? R.string.ifl_hidden_show : R.string.ifl_hidden_hide_short), 13.5f, hidden ? IosUi.ACCENT : IosUi.IOS_RED, true);
        l.addView(act);
        act.setOnClickListener(v -> {
            if (hidden) HiddenChats.unhide(this, name); else HiddenChats.hide(this, name);
            venista.app.trace.Trace.event("ACT", "hidden chats page: " + (hidden ? "shown again" : "hidden"));
            render();
        });
        if (hidden) l.setOnClickListener(v -> open(name));
        else l.setOnClickListener(v -> act.performClick());
        return l;
    }

    private void open(String name) {
        HiddenChatsUi.reveal(name);
        ChatList.Chat c = null;
        for (ChatList.Chat ch : chats) if (name.equalsIgnoreCase(ch.title)) { c = ch; break; }
        try {
            android.content.Intent i;
            if (c != null && c.id != null) {
                i = new android.content.Intent(android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(venista.app.sec.Vt.g(3) + c.id + "/"));
            } else if (c != null && c.usernames.size() == 1) {
                i = new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(venista.app.sec.Vt.g(4) + c.usernames.get(0)));
            } else {
                android.widget.Toast.makeText(this, Txt.s(R.string.ifl_hidden_open_search), android.widget.Toast.LENGTH_LONG).show();
                return;
            }
            i.setPackage(getPackageName());
            i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        } catch (Throwable t) {
            android.widget.Toast.makeText(this, Txt.s(R.string.ifl_hidden_open_search), android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return t;
    }

    private int dp(float v) { return IosUi.dp(this, v); }
}
