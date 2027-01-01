package venista.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.KeyguardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import venista.app.sec.PinVault;
import venista.app.trace.Trace;

/**
 * INSTAVION Chat Lock: protects selected chats with a user-created 4-digit PIN (stored exclusively
 * via PinVault using PBKDF2-HMAC-SHA256 + Android Keystore AES-GCM) and/or framework
 * BiometricPrompt (API 28+). Never uses a default PIN and never stores plaintext PINs.
 */
public final class ChatLock {
    private static final String PREFS = "ifl_chat_lock", KEY = "chats";
    private static final int BG = 0xFF0B0D12, CARD = 0xFF151821, ACCENT = 0xFF8B5CF6, GOLD = 0xFFF5B749;
    private static String openFor;
    private static boolean asking;

    private ChatLock() {}

    private static boolean ar() {
        return "ar".equals(Locale.getDefault().getLanguage());
    }

    public static Set<String> locked(Context c) {
        return new HashSet<>(c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(KEY, new HashSet<>()));
    }

    public static boolean isLocked(Context c, String chat) {
        return chat != null && !chat.isEmpty() && locked(c).contains(chat.toLowerCase(Locale.ROOT));
    }

    public static void set(Context c, String chat, boolean on) {
        if (chat == null || chat.isEmpty()) return;
        Set<String> s = locked(c);
        if (on) s.add(chat.toLowerCase(Locale.ROOT));
        else s.remove(chat.toLowerCase(Locale.ROOT));
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(KEY, s).apply();
        if (on) openFor = chat;
        Trace.step("chat.lock", (on ? "locked" : "unlocked") + " a chat, " + s.size() + " locked");
    }

    /** Leaving a chat locks it again when auto-lock is enabled (default: true). */
    public static void left(Context c) {
        if (c == null || PinVault.autoLockOnLeave(c)) openFor = null;
    }

    public static void left() {
        openFor = null;
    }

    /** Toggles lock for a chat, requiring PIN setup first (when locking) or auth (when unlocking). */
    public static void toggleWithAuth(Activity a, String chat, Runnable onChanged) {
        if (chat == null || chat.isEmpty()) return;
        boolean currentlyLocked = isLocked(a, chat);
        if (!currentlyLocked) {
            Runnable doLock = () -> {
                set(a, chat, true);
                Toast.makeText(a, ar() ? "تم قفل المحادثة بنجاح" : "Chat locked", Toast.LENGTH_SHORT).show();
                if (onChanged != null) onChanged.run();
            };
            if (PinVault.hasPin(a)) {
                doLock.run();
            } else {
                promptSetupPin(a, doLock);
            }
        } else {
            authenticate(a, chat, () -> {
                set(a, chat, false);
                Toast.makeText(a, ar() ? "تم إلغاء قفل المحادثة" : "Chat unlocked", Toast.LENGTH_SHORT).show();
                if (onChanged != null) onChanged.run();
            }, null);
        }
    }

    /** Called on every chat screen tick: covers a locked chat until unlocked via Biometric or PIN. */
    public static boolean guard(Activity a, FrameLayout layer, String chat) {
        View cover = layer.findViewWithTag("ifl_lock_cover");
        boolean need = isLocked(a, chat) && !chat.equalsIgnoreCase(openFor);
        if (!need) {
            if (cover != null) layer.removeView(cover);
            return false;
        }
        if (cover == null) {
            View screen = buildLockOverlay(a, layer, chat);
            screen.setTag("ifl_lock_cover");
            layer.addView(screen, new FrameLayout.LayoutParams(-1, -1));
            if (canUseBiometric(a)) {
                screen.post(() -> tryBiometric(a, chat, () -> open(layer, chat), null));
            }
        }
        return true;
    }

    private static View buildLockOverlay(Activity a, FrameLayout layer, String chat) {
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(a, 24), dp(a, 54), dp(a, 24), dp(a, 30));
        root.setClickable(true);
        root.setElevation(120);

        ImageView icon = new ImageView(a);
        icon.setImageDrawable(Icons.lock());
        root.addView(icon, new LinearLayout.LayoutParams(dp(a, 56), dp(a, 56)));

        TextView title = tv(a, ar() ? "محادثة مقفلة" : "Locked Chat", 22, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(a, 14), 0, dp(a, 4));
        root.addView(title);

        TextView sub = tv(a, chat, 14, 0xFF9AA3B2, false);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        TextView status = tv(a,
                PinVault.hasPin(a)
                        ? (ar() ? "أدخل رمز PIN المكون من 4 أرقام أو استخدم البصمة" : "Enter your 4-digit PIN or use biometrics")
                        : (ar() ? "اضغط على زر البصمة لفتح المحادثة" : "Tap Biometric to unlock"),
                13, 0xFF9AA3B2, false);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(a, 12), 0, dp(a, 16));
        root.addView(status);

        // 4 masked dots
        LinearLayout dotsRow = new LinearLayout(a);
        dotsRow.setOrientation(LinearLayout.HORIZONTAL);
        dotsRow.setGravity(Gravity.CENTER);
        final View[] dots = new View[4];
        for (int i = 0; i < 4; i++) {
            View dot = new View(a);
            GradientDrawable dg = new GradientDrawable();
            dg.setShape(GradientDrawable.OVAL);
            dg.setColor(0xFF282E40);
            dot.setBackground(dg);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(a, 16), dp(a, 16));
            dlp.setMargins(dp(a, 10), 0, dp(a, 10), 0);
            dotsRow.addView(dot, dlp);
            dots[i] = dot;
        }
        if (PinVault.hasPin(a)) {
            root.addView(dotsRow);
            final StringBuilder buf = new StringBuilder();
            Runnable paintDots = () -> {
                for (int i = 0; i < 4; i++) {
                    GradientDrawable dg = new GradientDrawable();
                    dg.setShape(GradientDrawable.OVAL);
                    dg.setColor(i < buf.length() ? ACCENT : 0xFF282E40);
                    dots[i].setBackground(dg);
                }
            };

            LinearLayout pad = new LinearLayout(a);
            pad.setOrientation(LinearLayout.VERTICAL);
            pad.setGravity(Gravity.CENTER);
            pad.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-2, -2);
            plp.topMargin = dp(a, 24);
            String[][] keys = {
                    {"1", "2", "3"},
                    {"4", "5", "6"},
                    {"7", "8", "9"},
                    {"BIO", "0", "DEL"}
            };
            for (String[] rowKeys : keys) {
                LinearLayout row = new LinearLayout(a);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER);
                for (String k : rowKeys) {
                    TextView key = tv(a,
                            "BIO".equals(k) ? "◎" : "DEL".equals(k) ? "⌫" : k,
                            "BIO".equals(k) ? 24 : 22,
                            "BIO".equals(k) ? GOLD : Color.WHITE,
                            true);
                    key.setGravity(Gravity.CENTER);
                    GradientDrawable kg = new GradientDrawable();
                    kg.setShape(GradientDrawable.OVAL);
                    kg.setColor("BIO".equals(k) ? 0xFF221A3D : CARD);
                    kg.setStroke(Math.max(1, dp(a, 1)), 0xFF282E40);
                    key.setBackground(kg);
                    LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(dp(a, 68), dp(a, 68));
                    klp.setMargins(dp(a, 10), dp(a, 8), dp(a, 10), dp(a, 8));
                    key.setOnClickListener(v -> {
                        if ("BIO".equals(k)) {
                            tryBiometric(a, chat, () -> open(layer, chat), null);
                        } else if ("DEL".equals(k)) {
                            if (buf.length() > 0) buf.deleteCharAt(buf.length() - 1);
                            paintDots.run();
                        } else {
                            long wait = PinVault.remainingLockoutMs(a);
                            if (wait > 0) {
                                int secs = (int) Math.ceil(wait / 1000.0);
                                status.setTextColor(0xFFEF4444);
                                status.setText(ar() ? "انتظر " + secs + " ثانية" : "Wait " + secs + "s");
                                return;
                            }
                            if (buf.length() < 4) buf.append(k);
                            paintDots.run();
                            if (buf.length() == 4) {
                                String attempt = buf.toString();
                                buf.setLength(0);
                                if (PinVault.verify(a, attempt)) {
                                    open(layer, chat);
                                } else {
                                    paintDots.run();
                                    long l = PinVault.remainingLockoutMs(a);
                                    status.setTextColor(0xFFEF4444);
                                    if (l > 0) {
                                        int secs = (int) Math.ceil(l / 1000.0);
                                        status.setText(ar() ? "محاولات خاطئة كثيرة — انتظر " + secs + " ثانية" : "Too many attempts — wait " + secs + "s");
                                    } else {
                                        status.setText(ar() ? "الرمز غير صحيح، حاول مرة أخرى" : "Incorrect PIN, try again");
                                    }
                                }
                            }
                        }
                    });
                    row.addView(key, klp);
                }
                pad.addView(row);
            }
            root.addView(pad, plp);
        } else {
            TextView bioBtn = tv(a, ar() ? "فتح بالبصمة" : "Unlock with Biometrics", 15, Color.WHITE, true);
            bioBtn.setGravity(Gravity.CENTER);
            bioBtn.setPadding(dp(a, 24), dp(a, 14), dp(a, 24), dp(a, 14));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(ACCENT);
            bg.setCornerRadius(dp(a, 16));
            bioBtn.setBackground(bg);
            bioBtn.setOnClickListener(v -> tryBiometric(a, chat, () -> open(layer, chat), () -> {
                if (!canUseBiometric(a)) open(layer, chat);
            }));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
            blp.topMargin = dp(a, 24);
            root.addView(bioBtn, blp);
        }

        return root;
    }

    /** Public helper for HiddenChatsUi and settings pages: authenticates via Biometric or 4-digit PIN. */
    public static void authenticate(Activity a, String subtitle, Runnable onSuccess, Runnable onCancel) {
        if (canUseBiometric(a)) {
            tryBiometric(a, subtitle, onSuccess, () -> {
                if (PinVault.hasPin(a)) promptVerifyPin(a, onSuccess, onCancel);
                else if (onCancel != null) onCancel.run();
            });
        } else if (PinVault.hasPin(a)) {
            promptVerifyPin(a, onSuccess, onCancel);
        } else {
            // Neither device lock nor app PIN exists yet: prompt user to create a 4-digit PIN
            promptSetupPin(a, onSuccess);
        }
    }

    private static boolean canUseBiometric(Context c) {
        try {
            KeyguardManager km = (KeyguardManager) c.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (Throwable t) {
            return false;
        }
    }

    private static void tryBiometric(Activity a, String subtitle, Runnable ok, Runnable fallback) {
        if (asking) return;
        if (!canUseBiometric(a)) {
            if (fallback != null) fallback.run();
            return;
        }
        try {
            asking = true;
            BiometricPrompt.Builder b = new BiometricPrompt.Builder(a)
                    .setTitle(ar() ? "قفل INSTAVION" : "INSTAVION Lock")
                    .setSubtitle(subtitle == null ? "" : subtitle);
            if (Build.VERSION.SDK_INT >= 30) {
                b.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                b.setDeviceCredentialAllowed(true);
            }
            b.build().authenticate(new CancellationSignal(), a.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) {
                    asking = false;
                    ok.run();
                }
                @Override public void onAuthenticationError(int code, CharSequence msg) {
                    asking = false;
                    if (fallback != null) fallback.run();
                }
            });
        } catch (Throwable t) {
            asking = false;
            if (fallback != null) fallback.run();
        }
    }

    public static void promptVerifyPin(Activity a, Runnable onSuccess, Runnable onCancel) {
        long wait = PinVault.remainingLockoutMs(a);
        if (wait > 0) {
            int secs = (int) Math.ceil(wait / 1000.0);
            Toast.makeText(a, ar() ? "محاولات كثيرة — انتظر " + secs + " ثانية" : "Too many attempts — wait " + secs + "s", Toast.LENGTH_LONG).show();
            if (onCancel != null) onCancel.run();
            return;
        }
        EditText input = pinField(a, ar() ? "أدخل 4 أرقام" : "Enter 4 digits");
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(ar() ? "التحقق من الرمز" : "Verify PIN")
                .setView(wrap(a, input))
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String entered = input.getText().toString().trim();
                    if (PinVault.verify(a, entered)) {
                        onSuccess.run();
                    } else {
                        Toast.makeText(a, ar() ? "الرمز غير صحيح" : "Incorrect PIN", Toast.LENGTH_SHORT).show();
                        if (onCancel != null) onCancel.run();
                    }
                })
                .setNegativeButton(android.R.string.cancel, (d, w) -> { if (onCancel != null) onCancel.run(); })
                .show();
    }

    public static void promptSetupPin(Activity a, Runnable onDone) {
        EditText first = pinField(a, ar() ? "رمز جديد (4 أرقام)" : "New 4-digit PIN");
        EditText confirm = pinField(a, ar() ? "تأكيد الرمز (4 أرقام)" : "Confirm 4-digit PIN");
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(a, 20), dp(a, 10), dp(a, 20), 0);
        box.addView(first);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(a, 10);
        box.addView(confirm, lp);

        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(ar() ? "تعيين رمز قفل من 4 أرقام" : "Set 4-digit PIN")
                .setView(box)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String p1 = first.getText().toString().trim();
                    String p2 = confirm.getText().toString().trim();
                    if (!PinVault.isValidFormat(p1)) {
                        Toast.makeText(a, ar() ? "يجب إدخال 4 أرقام فقط" : "Enter exactly 4 digits", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!p1.equals(p2)) {
                        Toast.makeText(a, ar() ? "الرمزان غير متطابقين" : "PINs do not match", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (PinVault.setPin(a, p1)) {
                        Toast.makeText(a, ar() ? "تم حفظ رمز القفل بنجاح" : "PIN saved", Toast.LENGTH_SHORT).show();
                        if (onDone != null) onDone.run();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    public static void promptChangePin(Activity a) {
        if (!PinVault.hasPin(a)) {
            promptSetupPin(a, null);
            return;
        }
        authenticate(a, ar() ? "تأكيد الهوية لتغيير الرمز" : "Verify to change PIN", () -> promptSetupPin(a, null), null);
    }

    public static void promptResetPin(Activity a, Runnable onDone) {
        if (!PinVault.hasPin(a)) {
            Toast.makeText(a, ar() ? "لا يوجد رمز PIN معيّن حالياً" : "No PIN is set", Toast.LENGTH_SHORT).show();
            return;
        }
        authenticate(a, ar() ? "تأكيد الهوية لحذف الرمز" : "Verify to reset PIN", () -> {
            PinVault.clearPin(a);
            Toast.makeText(a, ar() ? "تم حذف رمز PIN بنجاح" : "PIN removed", Toast.LENGTH_SHORT).show();
            if (onDone != null) onDone.run();
        }, null);
    }

    private static EditText pinField(Activity a, String hint) {
        EditText e = new EditText(a);
        e.setHint(hint);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        e.setGravity(Gravity.CENTER);
        e.setTextSize(18);
        return e;
    }

    private static FrameLayout wrap(Activity a, View child) {
        int pad = dp(a, 20);
        FrameLayout box = new FrameLayout(a);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(child);
        return box;
    }

    private static void open(FrameLayout layer, String chat) {
        openFor = chat;
        View cover = layer.findViewWithTag("ifl_lock_cover");
        if (cover != null) layer.removeView(cover);
    }

    private static TextView tv(Activity a, String s, int sp, int color, boolean bold) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private static int dp(Activity a, int v) {
        return Math.round(v * a.getResources().getDisplayMetrics().density);
    }
}
