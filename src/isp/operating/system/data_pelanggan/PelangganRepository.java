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

    private static final String SQL_COUNT_ACTIVE_EMAIL =
        "SELECT COUNT(*) FROM data_pelanggan " +
        "WHERE email = ? AND id <> ? AND (is_delete IS NULL OR is_delete != 1)";

    private static final String SQL_RELEASE_DELETED_EMAIL =
        "UPDATE data_pelanggan SET email = NULL WHERE email = ? AND is_delete = 1";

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
        save(pelanggan, SQL_INSERT, false);
    }

    public void update(Pelanggan pelanggan) throws SQLException {
        save(pelanggan, SQL_UPDATE, true);
    }

    /** True bila email sudah dipakai pelanggan aktif lain (pelangganId sendiri dikecualikan). */
    public boolean isEmailUsedByOther(String email, int pelangganId) throws SQLException {
        String cleanEmail = emptyToNull(email);
        if (cleanEmail == null) {
            return false;
        }
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_COUNT_ACTIVE_EMAIL)) {
            statement.setString(1, cleanEmail);
            statement.setInt(2, pelangganId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    private void save(Pelanggan pelanggan, String sql, boolean isUpdate) throws SQLException {
        try (Connection connection = Koneksi.getConnection()) {
            connection.setAutoCommit(false);
            try {
                releaseEmailOfDeletedPelanggan(connection, pelanggan.getEmail());
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    fillStatement(statement, pelanggan);
                    if (isUpdate) {
                        statement.setInt(6, pelanggan.getId());
                    }
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private void releaseEmailOfDeletedPelanggan(Connection connection, String email) throws SQLException {
        // Kolom email UNIQUE, padahal pelanggan yang dihapus hanya ditandai is_delete = 1.
        // Email milik pelanggan terhapus dilepas (NULL) supaya bisa dipakai lagi oleh data baru.
        String cleanEmail = emptyToNull(email);
        if (cleanEmail == null) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(SQL_RELEASE_DELETED_EMAIL)) {
            statement.setString(1, cleanEmail);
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
