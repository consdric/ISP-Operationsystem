package isp.operating.system.gangguan;

import isp.operating.system.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GangguanRepository {
    private static final String SQL_FIND_ALL =
        "SELECT g.id, g.id_pelanggan, dp.nama_pelanggan, " +
        "g.id_teknisi, dt.nama AS nama_teknisi, " +
        "DATE_FORMAT(g.tanggal_laporan, '%d/%m/%Y') AS tanggal_laporan, " +
        "g.keterangan, g.status_gangguan " +
        "FROM gangguan g " +
        "JOIN data_pelanggan dp ON g.id_pelanggan = dp.id " +
        "JOIN data_teknisi dt ON g.id_teknisi = dt.id " +
        "ORDER BY g.id DESC";

    private static final String SQL_FIND_BY_KEYWORD =
        "SELECT g.id, g.id_pelanggan, dp.nama_pelanggan, " +
        "g.id_teknisi, dt.nama AS nama_teknisi, " +
        "DATE_FORMAT(g.tanggal_laporan, '%d/%m/%Y') AS tanggal_laporan, " +
        "g.keterangan, g.status_gangguan " +
        "FROM gangguan g " +
        "JOIN data_pelanggan dp ON g.id_pelanggan = dp.id " +
        "JOIN data_teknisi dt ON g.id_teknisi = dt.id " +
        "WHERE dp.nama_pelanggan LIKE ? OR dt.nama LIKE ? OR g.keterangan LIKE ? " +
        "ORDER BY g.id DESC";

    private static final String SQL_INSERT =
        "INSERT INTO gangguan (id_pelanggan, id_teknisi, tanggal_laporan, keterangan, status_gangguan) " +
        "VALUES (?, ?, STR_TO_DATE(?, '%d/%m/%Y'), ?, ?)";

    // Form hanya mengubah tanggal; jam laporan yang sudah tersimpan dipertahankan
    // supaya tidak berubah menjadi 00:00 setiap kali data diedit.
    private static final String SQL_UPDATE =
        "UPDATE gangguan SET id_pelanggan = ?, id_teknisi = ?, " +
        "tanggal_laporan = TIMESTAMP(STR_TO_DATE(?, '%d/%m/%Y'), COALESCE(TIME(tanggal_laporan), '00:00:00')), " +
        "keterangan = ?, status_gangguan = ? " +
        "WHERE id = ?";

    private static final String SQL_DELETE =
        "DELETE FROM gangguan WHERE id = ?";

    private static final String SQL_PELANGGAN_OPTIONS =
        "SELECT id, nama_pelanggan AS nama " +
        "FROM data_pelanggan " +
        "WHERE is_delete IS NULL OR is_delete = 0 " +
        "ORDER BY nama_pelanggan";

    private static final String SQL_TEKNISI_OPTIONS =
        "SELECT id, nama " +
        "FROM data_teknisi " +
        "WHERE is_delete IS NULL OR is_delete = 0 " +
        "ORDER BY nama";

    public List<Gangguan> findAll() throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL)) {
            return readGangguanList(statement);
        }
    }

    public List<Gangguan> search(String keyword) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_KEYWORD)) {
            setKeyword(statement, keyword.trim());
            return readGangguanList(statement);
        }
    }

    public void insert(Gangguan gangguan) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
            fillStatement(statement, gangguan);
            statement.executeUpdate();
        }
    }

    public void update(Gangguan gangguan) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
            fillStatement(statement, gangguan);
            statement.setInt(6, gangguan.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int gangguanId) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setInt(1, gangguanId);
            statement.executeUpdate();
        }
    }

    public List<ComboItem> findPelangganOptions() throws SQLException {
        return readComboItems(SQL_PELANGGAN_OPTIONS);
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

    private void fillStatement(PreparedStatement statement, Gangguan gangguan) throws SQLException {
        statement.setInt(1, gangguan.getIdPelanggan());
        statement.setInt(2, gangguan.getIdTeknisi());
        statement.setString(3, gangguan.getTanggalLaporan());
        statement.setString(4, gangguan.getKeterangan());
        statement.setString(5, gangguan.getStatusGangguan());
    }

    private List<Gangguan> readGangguanList(PreparedStatement statement) throws SQLException {
        List<Gangguan> gangguanList = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                gangguanList.add(mapGangguan(resultSet));
            }
        }

        return gangguanList;
    }

    private Gangguan mapGangguan(ResultSet resultSet) throws SQLException {
        Gangguan gangguan = new Gangguan();
        gangguan.setId(resultSet.getInt("id"));
        gangguan.setIdPelanggan(resultSet.getInt("id_pelanggan"));
        gangguan.setNamaPelanggan(resultSet.getString("nama_pelanggan"));
        gangguan.setIdTeknisi(resultSet.getInt("id_teknisi"));
        gangguan.setNamaTeknisi(resultSet.getString("nama_teknisi"));
        gangguan.setTanggalLaporan(resultSet.getString("tanggal_laporan"));
        gangguan.setKeterangan(resultSet.getString("keterangan"));
        gangguan.setStatusGangguan(resultSet.getString("status_gangguan"));
        return gangguan;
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
