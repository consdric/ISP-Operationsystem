package isp.operating.system.dashboard;

import isp.operating.system.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Mengambil data dashboard dari database. Semua query SQL berada di kelas ini
 * supaya DashboardPanel cukup mengurus tampilan saja.
 */
public class DashboardRepository {

    private static final String SQL_COUNT_PELANGGAN_AKTIF =
        "SELECT COUNT(*) FROM data_pelanggan " +
        "WHERE status_pelanggan = 'Aktif' AND (is_delete IS NULL OR is_delete != 1)";

    private static final String SQL_COUNT_TEKNISI =
        "SELECT COUNT(*) FROM data_teknisi WHERE (is_delete IS NULL OR is_delete = 0)";

    private static final String SQL_COUNT_GANGGUAN_OPEN =
        "SELECT COUNT(*) FROM gangguan WHERE status_gangguan = 'Proses'";

    // Batas "bulan ini" dibuat [tanggal 1 bulan ini, tanggal 1 bulan depan). Kolom tanggal transaksi
    // dan gangguan bertipe DATETIME (ada jamnya), sehingga "BETWEEN ... AND LAST_DAY(CURDATE())"
    // berhenti di jam 00:00 hari terakhir dan data hari itu (misal jam 10:15) tidak terhitung.
    private static final String AWAL_BULAN_INI = "DATE_FORMAT(CURDATE(), '%Y-%m-01')";
    private static final String AWAL_BULAN_DEPAN = "DATE_ADD(LAST_DAY(CURDATE()), INTERVAL 1 DAY)";

    private static final String SQL_REVENUE_INSTALASI_BULAN_INI =
        "SELECT COALESCE(SUM(biaya_pemasangan),0) FROM installasi " +
        "WHERE tanggal_pemasangan >= " + AWAL_BULAN_INI + " AND tanggal_pemasangan < " + AWAL_BULAN_DEPAN;

    private static final String SQL_REVENUE_PENJUALAN_BULAN_INI =
        "SELECT COALESCE(SUM(total_bayar),0) FROM transaksi_penjualan " +
        "WHERE tanggal_transaksi >= " + AWAL_BULAN_INI + " AND tanggal_transaksi < " + AWAL_BULAN_DEPAN;

    private static final String SQL_LOW_STOCK =
        "SELECT nama, stock FROM data_barang " +
        "WHERE stock < 5 AND (is_delete IS NULL OR is_delete = 0) ORDER BY stock ASC";

    private static final String SQL_TECH_PERFORMANCE =
        "SELECT dt.nama, " +
        "(SELECT COUNT(*) FROM installasi ins WHERE ins.id_teknisi = dt.id " +
        " AND ins.tanggal_pemasangan >= " + AWAL_BULAN_INI + " AND ins.tanggal_pemasangan < " + AWAL_BULAN_DEPAN + ") + " +
        "(SELECT COUNT(*) FROM gangguan g WHERE g.id_teknisi = dt.id AND g.status_gangguan = 'Selesai' " +
        " AND g.tanggal_laporan >= " + AWAL_BULAN_INI + " AND g.tanggal_laporan < " + AWAL_BULAN_DEPAN + ") as total " +
        "FROM data_teknisi dt WHERE (dt.is_delete IS NULL OR dt.is_delete = 0) " +
        "ORDER BY total DESC LIMIT 5";

    private static final String SQL_RECENT_ACTIVITY =
        "(SELECT 'Instalasi' as tipe, dp.nama_pelanggan, dpi.nama as keterangan, " +
        "ins.tanggal_pemasangan as tgl, 'Selesai' as status " +
        "FROM installasi ins " +
        "JOIN data_pelanggan dp ON ins.id_pelanggan = dp.id " +
        "JOIN data_paket_internet dpi ON ins.id_paket = dpi.id " +
        "WHERE dp.is_delete = 0 OR dp.is_delete IS NULL) " +
        "UNION ALL " +
        "(SELECT 'Gangguan' as tipe, dp.nama_pelanggan, g.keterangan, " +
        "g.tanggal_laporan as tgl, g.status_gangguan as status " +
        "FROM gangguan g " +
        "JOIN data_pelanggan dp ON g.id_pelanggan = dp.id " +
        "WHERE dp.is_delete = 0 OR dp.is_delete IS NULL) " +
        "ORDER BY tgl DESC LIMIT 10";

    public int countPelangganAktif() throws SQLException {
        return readSingleInt(SQL_COUNT_PELANGGAN_AKTIF);
    }

    public int countTeknisi() throws SQLException {
        return readSingleInt(SQL_COUNT_TEKNISI);
    }

    public int countGangguanOpen() throws SQLException {
        return readSingleInt(SQL_COUNT_GANGGUAN_OPEN);
    }

    public long revenueBulanIni() throws SQLException {
        return readSingleLong(SQL_REVENUE_INSTALASI_BULAN_INI) + readSingleLong(SQL_REVENUE_PENJUALAN_BULAN_INI);
    }

    public List<LowStockItem> findLowStock() throws SQLException {
        List<LowStockItem> items = new ArrayList<>();
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_LOW_STOCK);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                items.add(new LowStockItem(resultSet.getString("nama"), resultSet.getInt("stock")));
            }
        }
        return items;
    }

    public List<TechPerformanceItem> findTechPerformance() throws SQLException {
        List<TechPerformanceItem> items = new ArrayList<>();
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_TECH_PERFORMANCE);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                items.add(new TechPerformanceItem(resultSet.getString("nama"), resultSet.getInt("total")));
            }
        }
        return items;
    }

    public List<RecentActivityItem> findRecentActivity() throws SQLException {
        List<RecentActivityItem> items = new ArrayList<>();
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_RECENT_ACTIVITY);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                items.add(new RecentActivityItem(
                    resultSet.getString("tipe"),
                    resultSet.getString("nama_pelanggan"),
                    resultSet.getString("keterangan"),
                    resultSet.getString("tgl"),
                    resultSet.getString("status")
                ));
            }
        }
        return items;
    }

    private int readSingleInt(String sql) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        }
    }

    private long readSingleLong(String sql) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getLong(1) : 0L;
        }
    }

    public static class LowStockItem {
        private final String nama;
        private final int stock;

        public LowStockItem(String nama, int stock) {
            this.nama = nama;
            this.stock = stock;
        }

        public String getNama() { return nama; }
        public int getStock() { return stock; }
    }

    public static class TechPerformanceItem {
        private final String nama;
        private final int total;

        public TechPerformanceItem(String nama, int total) {
            this.nama = nama;
            this.total = total;
        }

        public String getNama() { return nama; }
        public int getTotal() { return total; }
    }

    public static class RecentActivityItem {
        private final String tipe;
        private final String namaPelanggan;
        private final String keterangan;
        private final String tanggal;
        private final String status;

        public RecentActivityItem(String tipe, String namaPelanggan, String keterangan, String tanggal, String status) {
            this.tipe = tipe;
            this.namaPelanggan = namaPelanggan;
            this.keterangan = keterangan;
            this.tanggal = tanggal;
            this.status = status;
        }

        public String getTipe() { return tipe; }
        public String getNamaPelanggan() { return namaPelanggan; }
        public String getKeterangan() { return keterangan; }
        public String getTanggal() { return tanggal; }
        public String getStatus() { return status; }
    }
}
