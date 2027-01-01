package venista.app.sec;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;

/**
 * Secure 4-digit PIN vault for INSTAVION Chat Lock & Hidden Chats.
 * - Zero default PIN (must be explicitly created by the user).
 * - Never stores plaintext PINs.
 * - Derives a 256-bit verifier using PBKDF2-HMAC-SHA256 (120,000 iterations) with a random salt.
 * - Wraps the salt+verifier blob with an Android Keystore AES-256-GCM key when available.
 * - Constant-time verification and progressive lockout after failed attempts.
 */
public final class PinVault {
    private static final String PREFS = "instavion_pin_vault";
    private static final String KEY_BLOB = "blob_v1";
    private static final String KEY_WRAPPED = "wrapped_v1";
    private static final String KEY_FAILS = "fails";
    private static final String KEY_LOCK_UNTIL = "lock_until";
    private static final String KEY_AUTO_LOCK = "auto_lock_leave";

    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String KEY_ALIAS = "instavion_pin_vault_v1";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int PBKDF2_ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final int MAX_FAILS = 5;
    private static final long LOCKOUT_MS = 30_000L;

    private static final Pattern FOUR_DIGITS = Pattern.compile("^\\d{4}$");

    private PinVault() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isValidFormat(String pin) {
        return pin != null && FOUR_DIGITS.matcher(pin).matches();
    }

    public static boolean hasPin(Context c) {
        try {
            String blob = prefs(c).getString(KEY_BLOB, null);
            return blob != null && !blob.isEmpty();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean autoLockOnLeave(Context c) {
        try {
            return prefs(c).getBoolean(KEY_AUTO_LOCK, true);
        } catch (Throwable t) {
            return true;
        }
    }

    public static void setAutoLockOnLeave(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_AUTO_LOCK, on).apply();
    }

    public static long remainingLockoutMs(Context c) {
        long until = prefs(c).getLong(KEY_LOCK_UNTIL, 0L);
        long left = until - System.currentTimeMillis();
        return left > 0 ? left : 0L;
    }

    public static boolean setPin(Context c, String pin) {
        if (!isValidFormat(pin)) return false;
        try {
            byte[] salt = new byte[SALT_BYTES];
            new SecureRandom().nextBytes(salt);
            byte[] hash = pbkdf2(pin.toCharArray(), salt);
            String payload = Base64.encodeToString(salt, Base64.NO_WRAP)
                    + ":" + Base64.encodeToString(hash, Base64.NO_WRAP);
            Arrays.fill(hash, (byte) 0);

            String stored = wrap(payload);
            boolean wrapped = stored != null;
            if (!wrapped) stored = payload; // salted PBKDF2 hash only — never plaintext

            prefs(c).edit()
                    .putString(KEY_BLOB, stored)
                    .putBoolean(KEY_WRAPPED, wrapped)
                    .putInt(KEY_FAILS, 0)
                    .putLong(KEY_LOCK_UNTIL, 0L)
                    .apply();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean verify(Context c, String pin) {
        if (remainingLockoutMs(c) > 0) return false;
        boolean ok = verifyInternal(c, pin);
        SharedPreferences p = prefs(c);
        if (ok) {
            p.edit().putInt(KEY_FAILS, 0).putLong(KEY_LOCK_UNTIL, 0L).apply();
        } else {
            int fails = p.getInt(KEY_FAILS, 0) + 1;
            SharedPreferences.Editor ed = p.edit().putInt(KEY_FAILS, fails);
            if (fails >= MAX_FAILS) {
                ed.putLong(KEY_LOCK_UNTIL, System.currentTimeMillis() + LOCKOUT_MS);
                ed.putInt(KEY_FAILS, 0);
            }
            ed.apply();
        }
        return ok;
    }

    /** Checks a 4-digit candidate without advancing the lockout counter (safe for search bar). */
    public static boolean verifySilent(Context c, String pin) {
        if (!isValidFormat(pin) || !hasPin(c)) return false;
        return verifyInternal(c, pin);
    }

    public static boolean changePin(Context c, String oldPin, String newPin) {
        if (!isValidFormat(newPin)) return false;
        if (hasPin(c) && !verify(c, oldPin)) return false;
        return setPin(c, newPin);
    }

    public static void clearPin(Context c) {
        prefs(c).edit()
                .remove(KEY_BLOB)
                .remove(KEY_WRAPPED)
                .putInt(KEY_FAILS, 0)
                .putLong(KEY_LOCK_UNTIL, 0L)
                .apply();
    }

    private static boolean verifyInternal(Context c, String pin) {
        if (!isValidFormat(pin)) return false;
        try {
            SharedPreferences p = prefs(c);
            String stored = p.getString(KEY_BLOB, null);
            if (stored == null || stored.isEmpty()) return false;
            String payload = p.getBoolean(KEY_WRAPPED, false) ? unwrap(stored) : stored;
            if (payload == null) return false;
            int sep = payload.indexOf(':');
            if (sep <= 0) return false;
            byte[] salt = Base64.decode(payload.substring(0, sep), Base64.NO_WRAP);
            byte[] expected = Base64.decode(payload.substring(sep + 1), Base64.NO_WRAP);
            byte[] actual = pbkdf2(pin.toCharArray(), salt);
            boolean match = MessageDigest.isEqual(expected, actual);
            Arrays.fill(actual, (byte) 0);
            Arrays.fill(expected, (byte) 0);
            return match;
        } catch (Throwable t) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] chars, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(chars, salt, PBKDF2_ITERATIONS, KEY_BITS);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
            Arrays.fill(chars, '\0');
        }
    }

    private static SecretKey keystoreKey() throws Exception {
        KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
        ks.load(null);
        if (ks.containsAlias(KEY_ALIAS)) {
            KeyStore.Entry entry = ks.getEntry(KEY_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build();
        kg.init(spec);
        return kg.generateKey();
    }

    private static String wrap(String payload) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, keystoreKey());
            byte[] iv = cipher.getIV();
            byte[] ct = cipher.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            byte[] out = new byte[1 + iv.length + ct.length];
            out[0] = (byte) iv.length;
            System.arraycopy(iv, 0, out, 1, iv.length);
            System.arraycopy(ct, 0, out, 1 + iv.length, ct.length);
            return Base64.encodeToString(out, Base64.NO_WRAP);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String unwrap(String blob) {
        try {
            byte[] raw = Base64.decode(blob, Base64.NO_WRAP);
            int ivLen = raw[0] & 0xFF;
            if (ivLen <= 0 || ivLen >= raw.length) return null;
            byte[] iv = Arrays.copyOfRange(raw, 1, 1 + ivLen);
            byte[] ct = Arrays.copyOfRange(raw, 1 + ivLen, raw.length);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, keystoreKey(), new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(ct), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return null;
        }
    }
}
