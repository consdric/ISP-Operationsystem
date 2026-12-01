package isp.operating.system.util;

/**
 * Profil perusahaan dan kop surat resmi untuk semua laporan cetak.
 * <p>
 * Kop surat diambil dari template resmi perusahaan (kop surat PT. Akses Satu Nusantara)
 * lalu dipotong menjadi tiga gambar di folder {@code reports/}:
 * <ul>
 * <li>{@code kop_header.png}: logo SAT-1, nama PT, garis kop</li>
 * <li>{@code kop_watermark.png}: watermark globe di tengah halaman</li>
 * <li>{@code kop_footer.png}: email, telepon, alamat, dan pita biru-oranye</li>
 * </ul>
 * Kop dipasang di setiap halaman laporan. Bila kop berubah, cukup timpa ketiga file itu
 * dengan ukuran yang sama.
 */
public final class ProfilPerusahaan {
    public static final String NAMA = "PT. Akses Satu Nusantara";

    /** Lokasi gambar kop di classpath (tanpa "/" di depan, sesuai cara JasperReports mencari file). */
    public static final String KOP_HEADER = "isp/operating/system/reports/kop_header.png";
    public static final String KOP_WATERMARK = "isp/operating/system/reports/kop_watermark.png";
    public static final String KOP_FOOTER = "isp/operating/system/reports/kop_footer.png";

    private ProfilPerusahaan() {
    }
}
