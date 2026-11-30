package isp.operating.system.util;

/**
 * Profil perusahaan untuk KOP (kepala surat) di semua laporan cetak.
 * <p>
 * Sumber data: situs resmi perusahaan sat1.id / aksessatunusantara.id
 * (diakses 30 November 2026). Bila alamat atau kontak berubah, cukup ubah di sini.
 * Logo ada di {@code reports/logo_perusahaan.png}; untuk mengganti logo, timpa file itu.
 */
public final class ProfilPerusahaan {
    public static final String NAMA = "PT AKSES SATU NUSANTARA";
    public static final String TAGLINE = "Internet Service Provider • Akses Internet Satelit Seluruh Nusantara";
    public static final String ALAMAT = "Gedung Cyber 1, Jl. Kuningan Barat No. 8, Jakarta Selatan 12710";
    public static final String KONTAK = "Telp/WA: +62 812 9988 4588   |   Email: info@sat1.id   |   Web: www.sat1.id";
    /** Kota untuk baris tanda tangan, misal "Jakarta, 30 November 2026". */
    public static final String KOTA = "Jakarta";
    public static final String LOGO = "/isp/operating/system/reports/logo_perusahaan.png";

    private ProfilPerusahaan() {
    }
}
