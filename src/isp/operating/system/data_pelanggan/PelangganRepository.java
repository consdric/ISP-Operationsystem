package isp.operating.system.data_pelanggan;

import isp.operating.system.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PelangganRepository {
    private static final String SQL_FIND_ALL =
        "SELECT id, nama_pelanggan, email, nomor_telepon, alamat, status_pelanggan " +
        "FROM data_pelanggan " +
        "WHERE (is_delete IS NULL OR is_delete != 1) " +
        "ORDER BY id DESC";

    private static final String SQL_FIND_BY_KEYWORD =
        "SELECT id, nama_pelanggan, email, nomor_telepon, alamat, status_pelanggan " +
        "FROM data_pelanggan " +
        "WHERE (is_delete IS NULL OR is_delete != 1) " +
        "AND (nama_pelanggan LIKE ? OR email LIKE ? OR nomor_telepon LIKE ? OR alamat LIKE ?) " +
        "ORDER BY id DESC";

    private static final String SQL_INSERT =
        "INSERT INTO data_pelanggan (nama_pelanggan, email, nomor_telepon, alamat, status_pelanggan) " +
        "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE data_pelanggan SET nama_pelanggan = ?, email = ?, nomor_telepon = ?, alamat = ?, status_pelanggan = ? " +
        "WHERE id = ?";

    private static final String SQL_DELETE =
        "UPDATE data_pelanggan SET is_delete = 1 WHERE id = ?";

    public List<Pelanggan> findAll() throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL)) {
            return readList(statement);
        }
    }

    public List<Pelanggan> search(String keyword) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_KEYWORD)) {
            setKeyword(statement, keyword.trim());
            return readList(statement);
        }
    }

    public void insert(Pelanggan pelanggan) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
            fillStatement(statement, pelanggan);
            statement.executeUpdate();
        }
    }

    public void update(Pelanggan pelanggan) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
            fillStatement(statement, pelanggan);
            statement.setInt(6, pelanggan.getId());
            statement.executeUpdate();
        }
    }

    public void softDelete(int pelangganId) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setInt(1, pelangganId);
            statement.executeUpdate();
        }
    }

    private void setKeyword(PreparedStatement statement, String keyword) throws SQLException {
        String likeKeyword = "%" + keyword + "%";
        statement.setString(1, likeKeyword);
        statement.setString(2, likeKeyword);
        statement.setString(3, likeKeyword);
        statement.setString(4, likeKeyword);
    }

    private List<Pelanggan> readList(PreparedStatement statement) throws SQLException {
        List<Pelanggan> pelangganList = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                pelangganList.add(mapPelanggan(resultSet));
            }
        }

        return pelangganList;
    }

    private Pelanggan mapPelanggan(ResultSet resultSet) throws SQLException {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setId(resultSet.getInt("id"));
        pelanggan.setNama(resultSet.getString("nama_pelanggan"));
        pelanggan.setEmail(resultSet.getString("email"));
        pelanggan.setNoTelepon(resultSet.getString("nomor_telepon"));
        pelanggan.setAlamat(resultSet.getString("alamat"));
        pelanggan.setStatus(resultSet.getString("status_pelanggan"));
        return pelanggan;
    }

    private void fillStatement(PreparedStatement statement, Pelanggan pelanggan) throws SQLException {
        statement.setString(1, pelanggan.getNama());
        statement.setString(2, emptyToNull(pelanggan.getEmail()));
        statement.setString(3, pelanggan.getNoTelepon());
        statement.setString(4, pelanggan.getAlamat());
        statement.setString(5, pelanggan.getStatus());
    }

    private String emptyToNull(String value) {
        // Kolom email UNIQUE: NULL boleh berulang, sedangkan string kosong dianggap duplikat.
        return value == null || value.isEmpty() ? null : value;
    }
}
