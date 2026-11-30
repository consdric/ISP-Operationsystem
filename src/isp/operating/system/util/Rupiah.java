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

    /**
     * Membaca nominal dari input pengguna: "450000", "450.000" atau "Rp 450.000".
     * Mengembalikan null bila formatnya meragukan (misal "350000.00" atau "12abc"),
     * karena kalau semua karakter non-angka dibuang begitu saja, "350000.00"
     * akan tersimpan sebagai 35.000.000 (100x lipat).
     */
    public static Long parse(String text) {
        if (text == null) {
            return null;
        }
        String angka = text.trim().replaceFirst("(?i)^rp\\.?\\s*", "");
        boolean polosAtauBerpemisahRibuan = angka.matches("\\d+") || angka.matches("\\d{1,3}([.,]\\d{3})+");
        String digit = angka.replaceAll("[.,]", "");
        if (!polosAtauBerpemisahRibuan || digit.length() > 15) {
            return null;
        }
        return Long.parseLong(digit);
    }
}
