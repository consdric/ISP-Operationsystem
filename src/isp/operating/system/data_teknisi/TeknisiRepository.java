package isp.operating.system.data_teknisi;

import isp.operating.system.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TeknisiRepository {
    private static final String SQL_FIND_ALL =
        "SELECT id, nama, nomor_telepon, alamat, email " +
        "FROM data_teknisi " +
        "WHERE (is_delete IS NULL OR is_delete = 0) " +
        "ORDER BY id DESC";

    private static final String SQL_FIND_BY_KEYWORD =
        "SELECT id, nama, nomor_telepon, alamat, email " +
        "FROM data_teknisi " +
        "WHERE (is_delete IS NULL OR is_delete = 0) " +
        "AND (nama LIKE ? OR nomor_telepon LIKE ? OR alamat LIKE ? OR email LIKE ?) " +
        "ORDER BY id DESC";

    private static final String SQL_INSERT =
        "INSERT INTO data_teknisi (nama, nomor_telepon, alamat, email) VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE data_teknisi SET nama = ?, nomor_telepon = ?, alamat = ?, email = ? WHERE id = ?";

    private static final String SQL_DELETE =
        "UPDATE data_teknisi SET is_delete = 1 WHERE id = ?";

    public List<Teknisi> findAll() throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL)) {
            return readList(statement);
        }
    }

    public List<Teknisi> search(String keyword) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_KEYWORD)) {
            setKeyword(statement, keyword.trim());
            return readList(statement);
        }
    }

    public void insert(Teknisi teknisi) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
            fillStatement(statement, teknisi);
            statement.executeUpdate();
        }
    }

    public void update(Teknisi teknisi) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
            fillStatement(statement, teknisi);
            statement.setInt(5, teknisi.getId());
            statement.executeUpdate();
        }
    }

    public void softDelete(int teknisiId) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setInt(1, teknisiId);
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

    private List<Teknisi> readList(PreparedStatement statement) throws SQLException {
        List<Teknisi> teknisiList = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                teknisiList.add(mapTeknisi(resultSet));
            }
        }

        return teknisiList;
    }

    private Teknisi mapTeknisi(ResultSet resultSet) throws SQLException {
        Teknisi teknisi = new Teknisi();
        teknisi.setId(resultSet.getInt("id"));
        teknisi.setNama(resultSet.getString("nama"));
        teknisi.setNomorTelepon(resultSet.getString("nomor_telepon"));
        teknisi.setAlamat(resultSet.getString("alamat"));
        teknisi.setEmail(resultSet.getString("email"));
        return teknisi;
    }

    private void fillStatement(PreparedStatement statement, Teknisi teknisi) throws SQLException {
        statement.setString(1, teknisi.getNama());
        statement.setString(2, teknisi.getNomorTelepon());
        statement.setString(3, teknisi.getAlamat());
        statement.setString(4, teknisi.getEmail());
    }
}
