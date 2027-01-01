package venista.app.activity;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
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
import venista.app.ui.Txt;

/**
 * INSTAVION Hidden & Locked Chats settings page: manages hidden chats, Keystore-protected 4-digit
 * PIN setup/change/reset, auto-lock on leaving a chat, and notification privacy.
 */
public class ifl_a_hidden_chats extends Activity {
    private static final int BG = 0xFF0B0D12, CARD = 0xFF151821, BORDER = 0xFF222736,
            LABEL = 0xFF9AA3B2, ACCENT = 0xFF8B5CF6, DANGER = 0xFFEF4444;
    private LinearLayout hiddenBox, allBox;
    private TextView pinStatus;
    private List<ChatList.Chat> chats = new ArrayList<>();
    private String filter = "";

    private boolean ar() {
        return "ar".equals(Locale.getDefault().getLanguage());
    }

    @Override protected void onCreate(Bundle b) {
        setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(36), dp(16), dp(12));

        root.addView(text(Txt.s(R.string.ifl_hidden_title), 22, Color.WHITE, true));

        // Security controls card
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setPadding(dp(14), dp(12), dp(14), dp(12));
        controls.setBackground(rounded(CARD, BORDER, 16));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.topMargin = dp(10);
        clp.bottomMargin = dp(10);

        pinStatus = text("", 14, ACCENT, true);
        pinStatus.setPadding(0, dp(4), 0, dp(8));
        pinStatus.setOnClickListener(v -> {
            if (PinVault.hasPin(this)) ChatLock.promptChangePin(this);
            else ChatLock.promptSetupPin(this, this::refreshPinStatus);
        });
        controls.addView(pinStatus);

        TextView resetPin = text(ar() ? "إعادة تعيين / حذف رمز PIN" : "Reset / remove 4-digit PIN", 13, DANGER, false);
        resetPin.setPadding(0, dp(2), 0, dp(10));
        resetPin.setOnClickListener(v -> ChatLock.promptResetPin(this, this::refreshPinStatus));
        controls.addView(resetPin);

        Switch autoLock = new Switch(this);
        autoLock.setText(ar() ? "قفل تلقائي عند مغادرة المحادثة" : "Auto-lock when leaving chat");
        autoLock.setTextColor(Color.WHITE);
        autoLock.setChecked(PinVault.autoLockOnLeave(this));
        autoLock.setOnCheckedChangeListener((s, on) -> PinVault.setAutoLockOnLeave(this, on));
        controls.addView(autoLock);

        Switch mute = new Switch(this);
        mute.setText(Txt.s(R.string.ifl_hidden_notif_mute));
        mute.setTextColor(LABEL);
        mute.setChecked(HiddenChats.mute(this));
        mute.setOnCheckedChangeListener((s, on) -> HiddenChats.setMute(this, on));
        controls.addView(mute);

        root.addView(controls, clp);

        EditText search = new EditText(this);
        search.setHint(Txt.s(R.string.ifl_hidden_search));
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(LABEL);
        search.setSingleLine(true);
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        search.setBackground(rounded(CARD, BORDER, 14));
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            public void onTextChanged(CharSequence s, int a, int c, int d) { }
            public void afterTextChanged(android.text.Editable e) { filter = e.toString().trim().toLowerCase(Locale.ROOT); render(); }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.bottomMargin = dp(8);
        root.addView(search, slp);

        ScrollView sv = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.addView(text(Txt.s(R.string.ifl_hidden_section_hidden), 13, ACCENT, true));
        hiddenBox = new LinearLayout(this);
        hiddenBox.setOrientation(LinearLayout.VERTICAL);
        list.addView(hiddenBox);
        TextView allLabel = text(Txt.s(R.string.ifl_hidden_section_all), 13, ACCENT, true);
        allLabel.setPadding(0, dp(14), 0, dp(4));
        list.addView(allLabel);
        allBox = new LinearLayout(this);
        allBox.setOrientation(LinearLayout.VERTICAL);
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

    @Override protected void onResume() {
        super.onResume();
        refreshPinStatus();
    }

    private void refreshPinStatus() {
        if (pinStatus == null) return;
        if (PinVault.hasPin(this)) {
            pinStatus.setText(ar() ? "تغيير رمز PIN (4 أرقام) — مفعّل ✓" : "Change 4-digit PIN (Enabled ✓)");
        } else {
            pinStatus.setText(ar() ? "تعيين رمز PIN (4 أرقام) جديد" : "Set a new 4-digit PIN");
        }
    }

    private void render() {
        hiddenBox.removeAllViews();
        allBox.removeAllViews();
        for (String n : new ArrayList<>(HiddenChats.names())) {
            if (!filter.isEmpty() && !n.toLowerCase(Locale.ROOT).contains(filter)) continue;
            hiddenBox.addView(row(n, true));
        }
        int shown = 0;
        for (ChatList.Chat c : chats) {
            if (HiddenChats.isHidden(c.title)) continue;
            String hay = (c.title + " " + c.usernames).toLowerCase(Locale.ROOT);
            if (!filter.isEmpty() && !hay.contains(filter)) continue;
            if (shown++ > 300) break;
            allBox.addView(row(c.title, false));
        }
    }

    private View row(String name, boolean hidden) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(dp(14), dp(12), dp(14), dp(12));
        l.setBackground(rounded(CARD, BORDER, 12));
        TextView t = text(name, 15, Color.WHITE, false);
        l.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView act = text(Txt.s(hidden ? R.string.ifl_hidden_show : R.string.ifl_hidden_hide_short), 13, hidden ? ACCENT : DANGER, true);
        l.addView(act);
        act.setOnClickListener(v -> {
            if (hidden) HiddenChats.unhide(this, name); else HiddenChats.hide(this, name);
            venista.app.trace.Trace.event("ACT", "hidden chats page: " + (hidden ? "shown again" : "hidden"));
            render();
        });
        if (hidden) l.setOnClickListener(v -> open(name));
        else l.setOnClickListener(v -> act.performClick());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(6);
        l.setLayoutParams(lp);
        return l;
    }

    private void open(String name) {
        HiddenChatsUi.reveal(name);
        ChatList.Chat c = null;
        for (ChatList.Chat ch : chats) if (name.equalsIgnoreCase(ch.title)) { c = ch; break; }
        venista.app.trace.Trace.step("hidden.open", "thread known=" + (c != null && c.id != null));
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
            venista.app.trace.Trace.step("hidden.open", "failed: " + t);
            android.widget.Toast.makeText(this, Txt.s(R.string.ifl_hidden_open_search), android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private GradientDrawable rounded(int color, int stroke, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setStroke(Math.max(1, dp(1)), stroke);
        g.setCornerRadius(dp(radius));
        return g;
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(4), 0, dp(4));
        return t;
    }

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
