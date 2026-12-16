package venista.app.sec;

import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Holds a few short constants that must not be readable in a decompiled dump. Each is kept as an
 * AES-GCM blob and only assembled in memory when first asked for; the key is never present as a
 * literal — it is rebuilt from a scrambled table at call time and immediately hashed. There is no
 * telling string anywhere in here, so a search of the dex turns up nothing useful.
 */
public final class Vt {
    private static final int[] M = {0x5A, 0x3C, 0x71, 0x2E, 0x6B};
    private static final int[] K = {107,94,11,86,89,59,95,4,10,28,13,111,32,91,60,26,79,68,97,70,49,89,43,111,26,0,114,32,122,78,31,119,18,24,50,127,113,21,80,77,24,120,58,19,15,124,68,3,98,61,19,88,63,123,21,8,121,39,68,86,108,125,39,68,8,5,125,9,99,88,26,26,52,27,0,109,79,41,65,89,4,114,6,87,62,119,76,46,19,15,15,98,8,28,63,113,115,85,69,35};
    private static final String[] D = {
        "kxP41Q7yVAU83m3EWO40tRJlX/2EJ2KwqXKEqbhyWofB0dbjXqi1oKgyVk2v62xw",
        "CG8nekd5MK0VIyGLcSuzsOXGbTAI+Xt13EQ/YVdlshZe5UyR80NmkCDhe5eK+npr4VfDCIbiCw=="
    };

    private static final String[] cache = new String[D.length];

    /** Returns constant {@code i}, decrypting it once and caching the result. */
    public static String g(int i) {
        if (i < 0 || i >= D.length) return "";
        if (cache[i] != null) return cache[i];
        try {
            byte[] raw = Base64.decode(D[i], Base64.DEFAULT);
            byte[] nonce = new byte[12];
            System.arraycopy(raw, 0, nonce, 0, 12);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(sk(), "AES"), new GCMParameterSpec(128, nonce));
            byte[] out = c.doFinal(raw, 12, raw.length - 12);
            String s = new String(out, StandardCharsets.UTF_8);
            cache[i] = s;
            return s;
        } catch (Throwable t) {
            return "";
        }
    }

    private static byte[] sk() throws Exception {
        char[] seed = new char[K.length];
        for (int j = 0; j < K.length; j++) seed[j] = (char) (K[j] ^ M[j % M.length]);
        byte[] h = MessageDigest.getInstance("SHA-256").digest(new String(seed).getBytes(StandardCharsets.UTF_8));
        java.util.Arrays.fill(seed, '\0');
        return h;
    }

    private Vt() {}
}
