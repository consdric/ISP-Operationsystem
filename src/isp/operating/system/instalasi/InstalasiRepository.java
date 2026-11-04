package isp.operating.system.instalasi;

import isp.operating.system.Koneksi;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstalasiRepository {
    private static final String SQL_FIND_ALL =
        "SELECT ins.id, ins.id_pelanggan, dp.nama_pelanggan, " +
        "ins.id_paket, dpi.nama AS nama_paket, " +
        "ins.id_teknisi, dt.nama AS nama_teknisi, " +
        "DATE_FORMAT(ins.tanggal_pemasangan, '%d/%m/%Y') AS tanggal_pemasangan, " +
        "ins.biaya_pemasangan, ins.keterangan " +
        "FROM installasi ins " +
        "JOIN data_pelanggan dp ON ins.id_pelanggan = dp.id " +
        "JOIN data_paket_internet dpi ON ins.id_paket = dpi.id " +
        "JOIN data_teknisi dt ON ins.id_teknisi = dt.id " +
        "ORDER BY ins.id DESC";

    private static final String SQL_FIND_BY_KEYWORD =
        "SELECT ins.id, ins.id_pelanggan, dp.nama_pelanggan, " +
        "ins.id_paket, dpi.nama AS nama_paket, " +
        "ins.id_teknisi, dt.nama AS nama_teknisi, " +
        "DATE_FORMAT(ins.tanggal_pemasangan, '%d/%m/%Y') AS tanggal_pemasangan, " +
        "ins.biaya_pemasangan, ins.keterangan " +
        "FROM installasi ins " +
        "JOIN data_pelanggan dp ON ins.id_pelanggan = dp.id " +
        "JOIN data_paket_internet dpi ON ins.id_paket = dpi.id " +
        "JOIN data_teknisi dt ON ins.id_teknisi = dt.id " +
        "WHERE dp.nama_pelanggan LIKE ? OR dpi.nama LIKE ? OR dt.nama LIKE ? " +
        "ORDER BY ins.id DESC";

    private static final String SQL_INSERT =
        "INSERT INTO installasi (id_pelanggan, id_paket, id_teknisi, tanggal_pemasangan, biaya_pemasangan, keterangan) " +
        "VALUES (?, ?, ?, STR_TO_DATE(?, '%d/%m/%Y'), ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE installasi SET id_pelanggan = ?, id_paket = ?, id_teknisi = ?, " +
        "tanggal_pemasangan = STR_TO_DATE(?, '%d/%m/%Y'), biaya_pemasangan = ?, keterangan = ? " +
        "WHERE id = ?";

    private static final String SQL_DELETE =
        "DELETE FROM installasi WHERE id = ?";

    private static final String SQL_PELANGGAN_OPTIONS =
        "SELECT id, nama_pelanggan AS nama " +
        "FROM data_pelanggan " +
        "WHERE is_delete IS NULL OR is_delete = 0 " +
        "ORDER BY nama_pelanggan";

    private static final String SQL_PAKET_OPTIONS =
        "SELECT id, CONCAT(nama, ' - ', kecepatan_internet) AS nama " +
        "FROM data_paket_internet " +
        "WHERE is_delete IS NULL OR is_delete = 0 " +
        "ORDER BY id";

    private static final String SQL_TEKNISI_OPTIONS =
        "SELECT id, nama " +
        "FROM data_teknisi " +
        "WHERE is_delete IS NULL OR is_delete = 0 " +
        "ORDER BY nama";

    public List<Instalasi> findAll() throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL)) {
            return readInstalasiList(statement);
        }
    }

    public List<Instalasi> search(String keyword) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_KEYWORD)) {
            setKeyword(statement, keyword.trim());
            return readInstalasiList(statement);
        }
    }

    public void insert(Instalasi instalasi) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
            fillStatement(statement, instalasi);
            statement.executeUpdate();
        }
    }

    public void update(Instalasi instalasi) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
            fillStatement(statement, instalasi);
            statement.setInt(7, instalasi.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int instalasiId) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setInt(1, instalasiId);
            statement.executeUpdate();
        }
    }

    public List<ComboItem> findPelangganOptions() throws SQLException {
        return readComboItems(SQL_PELANGGAN_OPTIONS);
    }

    public List<ComboItem> findPaketOptions() throws SQLException {
        return readComboItems(SQL_PAKET_OPTIONS);
    }

    public List<ComboItem> findTeknisiOptions() throws SQLException {
        return readComboItems(SQL_TEKNISI_OPTIONS);
    }

    private void setKeyword(PreparedStatement statement, String keyword) throws SQLException {
        String likeKeyword = "%" + keyword + "%";
        statement.setString(1, likeKeyword);
        statement.setString(2, likeKeyword);
        statement.setString(3, likeKeyword);
    }

    private void fillStatement(PreparedStatement statement, Instalasi instalasi) throws SQLException {
        statement.setInt(1, instalasi.getIdPelanggan());
        statement.setInt(2, instalasi.getIdPaket());
        statement.setInt(3, instalasi.getIdTeknisi());
        statement.setString(4, instalasi.getTanggalPemasangan());
        statement.setString(5, cleanBiaya(instalasi.getBiayaPemasangan()));
        statement.setString(6, instalasi.getKeterangan());
    }

    private List<Instalasi> readInstalasiList(PreparedStatement statement) throws SQLException {
        List<Instalasi> instalasiList = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                instalasiList.add(mapInstalasi(resultSet));
            }
        }

        return instalasiList;
    }

    private Instalasi mapInstalasi(ResultSet resultSet) throws SQLException {
        Instalasi instalasi = new Instalasi();
        instalasi.setId(resultSet.getInt("id"));
        instalasi.setIdPelanggan(resultSet.getInt("id_pelanggan"));
        instalasi.setNamaPelanggan(resultSet.getString("nama_pelanggan"));
        instalasi.setIdPaket(resultSet.getInt("id_paket"));
        instalasi.setNamaPaket(resultSet.getString("nama_paket"));
        instalasi.setIdTeknisi(resultSet.getInt("id_teknisi"));
        instalasi.setNamaTeknisi(resultSet.getString("nama_teknisi"));
        instalasi.setTanggalPemasangan(resultSet.getString("tanggal_pemasangan"));
        instalasi.setBiayaPemasangan(readBiaya(resultSet));
        instalasi.setKeterangan(resultSet.getString("keterangan"));
        return instalasi;
    }

    private String readBiaya(ResultSet resultSet) throws SQLException {
        // Kolom DECIMAL(12,2) terbaca "500000.00". Titiknya akan dibuang cleanBiaya()
        // sehingga tanpa pembulatan ini biaya menjadi 100x lipat setiap kali diedit.
        BigDecimal biaya = resultSet.getBigDecimal("biaya_pemasangan");
        return biaya == null ? "" : biaya.setScale(0, RoundingMode.HALF_UP).toPlainString();
    }

    private List<ComboItem> readComboItems(String sql) throws SQLException {
        List<ComboItem> items = new ArrayList<>();

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                items.add(new ComboItem(resultSet.getInt("id"), resultSet.getString("nama")));
            }
        }

        return items;
    }

    private String cleanBiaya(String biaya) {
        return biaya == null ? "" : biaya.replaceAll("[^0-9]", "");
    }

    public static class ComboItem {
        private final int id;
        private final String label;

        public ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        public int getId() {
            return id;
        }

        public String getLabel() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
