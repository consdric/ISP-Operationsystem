package isp.operating.system.penjualan_perangkat;

import isp.operating.system.Koneksi;

import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PenjualanPerangkatRepository {
    private static final String SQL_FIND_ALL =
        "SELECT tp.id, tp.id_pelanggan, dp.nama_pelanggan, " +
        "DATE_FORMAT(tp.tanggal_transaksi, '%d/%m/%Y') AS tanggal_transaksi, " +
        "tp.total_bayar " +
        "FROM transaksi_penjualan tp " +
        "JOIN data_pelanggan dp ON tp.id_pelanggan = dp.id " +
        "ORDER BY tp.id DESC";

    private static final String SQL_FIND_BY_KEYWORD =
        "SELECT tp.id, tp.id_pelanggan, dp.nama_pelanggan, " +
        "DATE_FORMAT(tp.tanggal_transaksi, '%d/%m/%Y') AS tanggal_transaksi, " +
        "tp.total_bayar " +
        "FROM transaksi_penjualan tp " +
        "JOIN data_pelanggan dp ON tp.id_pelanggan = dp.id " +
        "WHERE dp.nama_pelanggan LIKE ? " +
        "ORDER BY tp.id DESC";

    private static final String SQL_FIND_DETAIL =
        "SELECT det.id, det.id_barang, db.nama, db.jenis, db.merk, " +
        "det.jumlah_beli, det.harga_satuan, det.subtotal " +
        "FROM detail_penjualan det " +
        "JOIN data_barang db ON det.id_barang = db.id " +
        "WHERE det.id_transaksi = ?";

    private static final String SQL_DELETE_DETAIL =
        "DELETE FROM detail_penjualan WHERE id_transaksi = ?";

    private static final String SQL_DELETE_TRANSAKSI =
        "DELETE FROM transaksi_penjualan WHERE id = ?";

    private static final String SQL_INSERT_TRANSAKSI =
        "INSERT INTO transaksi_penjualan (id_pelanggan, tanggal_transaksi, total_bayar) " +
        "VALUES (?, STR_TO_DATE(?, '%d/%m/%Y'), ?)";

    // Form hanya mengubah tanggal; jam transaksi yang sudah tersimpan dipertahankan.
    private static final String SQL_UPDATE_TRANSAKSI =
        "UPDATE transaksi_penjualan SET id_pelanggan = ?, " +
        "tanggal_transaksi = TIMESTAMP(STR_TO_DATE(?, '%d/%m/%Y'), COALESCE(TIME(tanggal_transaksi), '00:00:00')), " +
        "total_bayar = ? WHERE id = ?";

    private static final String SQL_INSERT_DETAIL =
        "INSERT INTO detail_penjualan (id_transaksi, id_barang, jumlah_beli, harga_satuan, subtotal) " +
        "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_RESTORE_STOCK_FROM_DETAILS =
        "UPDATE data_barang db " +
        "JOIN ( " +
        "    SELECT id_barang, SUM(jumlah_beli) AS total_jumlah " +
        "    FROM detail_penjualan " +
        "    WHERE id_transaksi = ? " +
        "    GROUP BY id_barang " +
        ") det ON db.id = det.id_barang " +
        "SET db.stock = db.stock + det.total_jumlah";

    private static final String SQL_DECREASE_STOCK =
        "UPDATE data_barang SET stock = stock - ? " +
        "WHERE id = ? AND stock >= ?";

    private static final String SQL_FIND_BARANG_STOCK =
        "SELECT nama, stock FROM data_barang WHERE id = ?";

    private static final String SQL_PELANGGAN_OPTIONS =
        "SELECT id, nama_pelanggan AS nama " +
        "FROM data_pelanggan " +
        "WHERE is_delete IS NULL OR is_delete = 0 " +
        "ORDER BY nama_pelanggan";

    private static final String SQL_BARANG_OPTIONS =
        "SELECT id, nama, jenis, merk, harga " +
        "FROM data_barang " +
        "WHERE is_delete IS NULL OR is_delete = 0 " +
        "ORDER BY nama";

    public List<PenjualanPerangkat> findAll() throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL)) {
            return readPenjualanList(connection, statement);
        }
    }

    public List<PenjualanPerangkat> search(String keyword) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_KEYWORD)) {
            statement.setString(1, "%" + keyword.trim() + "%");
            return readPenjualanList(connection, statement);
        }
    }

    public void delete(int transaksiId) throws SQLException {
        try (Connection connection = Koneksi.getConnection()) {
            connection.setAutoCommit(false);
            try {
                restoreStockFromDetails(connection, transaksiId);
                deleteDetails(connection, transaksiId);
                try (PreparedStatement statement = connection.prepareStatement(SQL_DELETE_TRANSAKSI)) {
                    statement.setInt(1, transaksiId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void save(PenjualanPerangkat penjualan, DefaultTableModel itemTableModel, List<Integer> barangIds) throws SQLException {
        try (Connection connection = Koneksi.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int transaksiId = penjualan.getId();
                if (penjualan.getId() > 0) {
                    restoreStockFromDetails(connection, penjualan.getId());
                    updateTransaksi(connection, penjualan);
                    deleteDetails(connection, penjualan.getId());
                } else {
                    transaksiId = insertTransaksi(connection, penjualan);
                }

                insertDetails(connection, transaksiId, itemTableModel, barangIds);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public List<PelangganOption> findPelangganOptions() throws SQLException {
        List<PelangganOption> options = new ArrayList<>();
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_PELANGGAN_OPTIONS);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                options.add(new PelangganOption(resultSet.getInt("id"), resultSet.getString("nama")));
            }
        }
        return options;
    }

    public List<BarangOption> findBarangOptions() throws SQLException {
        List<BarangOption> options = new ArrayList<>();
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_BARANG_OPTIONS);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                options.add(new BarangOption(
                    resultSet.getInt("id"),
                    resultSet.getString("nama"),
                    resultSet.getString("jenis"),
                    resultSet.getString("merk"),
                    resultSet.getDouble("harga")
                ));
            }
        }
        return options;
    }

    private List<PenjualanPerangkat> readPenjualanList(Connection connection, PreparedStatement statement) throws SQLException {
        List<PenjualanPerangkat> penjualanList = new ArrayList<>();
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                PenjualanPerangkat penjualan = new PenjualanPerangkat();
                penjualan.setId(resultSet.getInt("id"));
                penjualan.setIdPelanggan(resultSet.getInt("id_pelanggan"));
                penjualan.setNamaPelanggan(resultSet.getString("nama_pelanggan"));
                penjualan.setTanggalTransaksi(resultSet.getString("tanggal_transaksi"));
                penjualan.setTotalBayar(formatRupiah(resultSet.getDouble("total_bayar")));
                penjualan.setDetails(readDetails(connection, penjualan.getId()));
                penjualanList.add(penjualan);
            }
        }
        return penjualanList;
    }

    private List<DetailPenjualan> readDetails(Connection connection, int transaksiId) throws SQLException {
        List<DetailPenjualan> detailList = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SQL_FIND_DETAIL)) {
            statement.setInt(1, transaksiId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    DetailPenjualan detail = new DetailPenjualan();
                    detail.setId(resultSet.getInt("id"));
                    detail.setIdBarang(resultSet.getInt("id_barang"));
                    detail.setNamaBarang(resultSet.getString("nama"));
                    detail.setJenis(resultSet.getString("jenis"));
                    detail.setMerk(resultSet.getString("merk"));
                    detail.setJumlah(resultSet.getInt("jumlah_beli"));
                    detail.setHargaSatuan(formatRupiah(resultSet.getDouble("harga_satuan")));
                    detail.setSubtotal(formatRupiah(resultSet.getDouble("subtotal")));
                    detailList.add(detail);
                }
            }
        }
        return detailList;
    }

    private int insertTransaksi(Connection connection, PenjualanPerangkat penjualan) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SQL_INSERT_TRANSAKSI, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, penjualan.getIdPelanggan());
            statement.setString(2, penjualan.getTanggalTransaksi());
            statement.setLong(3, cleanRupiah(penjualan.getTotalBayar()));
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Gagal membuat transaksi penjualan. ID transaksi tidak ditemukan.");
    }

    private void updateTransaksi(Connection connection, PenjualanPerangkat penjualan) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SQL_UPDATE_TRANSAKSI)) {
            statement.setInt(1, penjualan.getIdPelanggan());
            statement.setString(2, penjualan.getTanggalTransaksi());
            statement.setLong(3, cleanRupiah(penjualan.getTotalBayar()));
            statement.setInt(4, penjualan.getId());
            statement.executeUpdate();
        }
    }

    private void deleteDetails(Connection connection, int transaksiId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SQL_DELETE_DETAIL)) {
            statement.setInt(1, transaksiId);
            statement.executeUpdate();
        }
    }

    private void insertDetails(Connection connection, int transaksiId, DefaultTableModel itemTableModel,
                               List<Integer> barangIds) throws SQLException {
        validateDetailRows(itemTableModel, barangIds);
        decreaseStockForItems(connection, itemTableModel, barangIds);

        try (PreparedStatement statement = connection.prepareStatement(SQL_INSERT_DETAIL)) {
            for (int i = 0; i < itemTableModel.getRowCount(); i++) {
                statement.setInt(1, transaksiId);
                statement.setInt(2, barangIds.get(i));
                statement.setInt(3, readJumlah(itemTableModel, i));
                statement.setLong(4, cleanRupiah(itemTableModel.getValueAt(i, 4).toString()));
                statement.setLong(5, cleanRupiah(itemTableModel.getValueAt(i, 6).toString()));
                statement.executeUpdate();
            }
        }
    }

    private void validateDetailRows(DefaultTableModel itemTableModel, List<Integer> barangIds) throws SQLException {
        if (itemTableModel.getRowCount() != barangIds.size()) {
            throw new SQLException("Data barang penjualan tidak lengkap. Silakan ulangi input penjualan.");
        }
    }

    private void decreaseStockForItems(Connection connection, DefaultTableModel itemTableModel,
                                       List<Integer> barangIds) throws SQLException {
        Map<Integer, Integer> jumlahPerBarang = new HashMap<>();
        for (int i = 0; i < itemTableModel.getRowCount(); i++) {
            int barangId = barangIds.get(i);
            int jumlah = readJumlah(itemTableModel, i);
            Integer totalLama = jumlahPerBarang.get(barangId);
            jumlahPerBarang.put(barangId, (totalLama == null ? 0 : totalLama) + jumlah);
        }

        for (Map.Entry<Integer, Integer> entry : jumlahPerBarang.entrySet()) {
            decreaseStock(connection, entry.getKey(), entry.getValue());
        }
    }

    private void decreaseStock(Connection connection, int barangId, int jumlah) throws SQLException {
        // Syarat stock >= jumlah membuat database menolak stock minus secara atomic.
        try (PreparedStatement statement = connection.prepareStatement(SQL_DECREASE_STOCK)) {
            statement.setInt(1, jumlah);
            statement.setInt(2, barangId);
            statement.setInt(3, jumlah);
            int updatedRows = statement.executeUpdate();
            if (updatedRows == 0) {
                throw createStockError(connection, barangId, jumlah);
            }
        }
    }

    private SQLException createStockError(Connection connection, int barangId, int jumlah) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SQL_FIND_BARANG_STOCK)) {
            statement.setInt(1, barangId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new SQLException("Stok tidak cukup untuk \"" + resultSet.getString("nama")
                        + "\". Stok tersedia: " + resultSet.getInt("stock")
                        + ", jumlah diminta: " + jumlah + ".");
                }
            }
        }
        return new SQLException("Barang dengan ID " + barangId + " tidak ditemukan.");
    }

    private void restoreStockFromDetails(Connection connection, int transaksiId) throws SQLException {
        // Saat edit/hapus, stock transaksi lama dikembalikan dulu dalam transaksi yang sama.
        try (PreparedStatement statement = connection.prepareStatement(SQL_RESTORE_STOCK_FROM_DETAILS)) {
            statement.setInt(1, transaksiId);
            statement.executeUpdate();
        }
    }

    private int readJumlah(DefaultTableModel itemTableModel, int row) throws SQLException {
        try {
            int jumlah = Integer.parseInt(itemTableModel.getValueAt(row, 5).toString());
            if (jumlah <= 0) {
                throw new NumberFormatException();
            }
            return jumlah;
        } catch (NumberFormatException e) {
            throw new SQLException("Jumlah barang tidak valid pada baris " + (row + 1) + ".", e);
        }
    }

    private String formatRupiah(double value) {
        return "Rp " + String.format("%,.0f", value).replace(",", ".");
    }

    private long cleanRupiah(String value) {
        String numberOnly = value == null ? "" : value.replaceAll("[^0-9]", "");
        if (numberOnly.isEmpty()) {
            return 0;
        }
        return Long.parseLong(numberOnly);
    }

    public static class PelangganOption {
        private final int id;
        private final String name;

        public PelangganOption(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static class BarangOption {
        private final int id;
        private final String nama;
        private final String jenis;
        private final String merk;
        private final double harga;

        public BarangOption(int id, String nama, String jenis, String merk, double harga) {
            this.id = id;
            this.nama = nama;
            this.jenis = jenis;
            this.merk = merk;
            this.harga = harga;
        }

        public int getId() {
            return id;
        }

        public String getNama() {
            return nama;
        }

        public String getJenis() {
            return jenis;
        }

        public String getMerk() {
            return merk;
        }

        public double getHarga() {
            return harga;
        }

        @Override
        public String toString() {
            return nama + " - " + merk + " (" + jenis + ")";
        }
    }
}
