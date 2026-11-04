package isp.operating.system.util;

import java.util.Locale;

/**
 * Format uang yang selalu memakai titik sebagai pemisah ribuan,
 * apa pun pengaturan bahasa di komputer pengguna.
 */
public final class Rupiah {
    public static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private Rupiah() {
    }

    public static String format(long value) {
        return "Rp " + String.format(LOCALE_ID, "%,d", value);
    }
}
