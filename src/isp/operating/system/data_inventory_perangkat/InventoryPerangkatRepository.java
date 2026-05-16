package isp.operating.system.data_inventory_perangkat;

import isp.operating.system.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InventoryPerangkatRepository {
    private static final String SQL_FIND_ALL =
        "SELECT id, nama, jenis, merk, stock, harga " +
        "FROM data_barang " +
        "WHERE (is_delete IS NULL OR is_delete != 1) " +
        "ORDER BY id DESC";

    private static final String SQL_FIND_BY_KEYWORD =
        "SELECT id, nama, jenis, merk, stock, harga " +
        "FROM data_barang " +
        "WHERE (is_delete IS NULL OR is_delete != 1) " +
        "AND (nama LIKE ? OR jenis LIKE ? OR merk LIKE ?) " +
        "ORDER BY id DESC";

    private static final String SQL_INSERT =
        "INSERT INTO data_barang (nama, jenis, merk, stock, harga) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE data_barang SET nama = ?, jenis = ?, merk = ?, stock = ?, harga = ? WHERE id = ?";

    private static final String SQL_DELETE =
        "UPDATE data_barang SET is_delete = 1 WHERE id = ?";

    public List<InventoryPerangkat> findAll() throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL)) {
            return readList(statement);
        }
    }

    public List<InventoryPerangkat> search(String keyword) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_KEYWORD)) {
            setKeyword(statement, keyword.trim());
            return readList(statement);
        }
    }

    public void insert(InventoryPerangkat perangkat) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
            fillStatement(statement, perangkat);
            statement.executeUpdate();
        }
    }

    public void update(InventoryPerangkat perangkat) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
            fillStatement(statement, perangkat);
            statement.setInt(6, perangkat.getId());
            statement.executeUpdate();
        }
    }

    public void softDelete(int perangkatId) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setInt(1, perangkatId);
            statement.executeUpdate();
        }
    }

    private void setKeyword(PreparedStatement statement, String keyword) throws SQLException {
        String likeKeyword = "%" + keyword + "%";
        statement.setString(1, likeKeyword);
        statement.setString(2, likeKeyword);
        statement.setString(3, likeKeyword);
    }

    private List<InventoryPerangkat> readList(PreparedStatement statement) throws SQLException {
        List<InventoryPerangkat> perangkatList = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                perangkatList.add(mapPerangkat(resultSet));
            }
        }

        return perangkatList;
    }

    private InventoryPerangkat mapPerangkat(ResultSet resultSet) throws SQLException {
        InventoryPerangkat perangkat = new InventoryPerangkat();
        perangkat.setId(resultSet.getInt("id"));
        perangkat.setNama(resultSet.getString("nama"));
        perangkat.setJenis(resultSet.getString("jenis"));
        perangkat.setMerk(resultSet.getString("merk"));
        perangkat.setStock(resultSet.getInt("stock"));
        perangkat.setHarga(formatRupiah(resultSet.getDouble("harga")));
        return perangkat;
    }

    private void fillStatement(PreparedStatement statement, InventoryPerangkat perangkat) throws SQLException {
        statement.setString(1, perangkat.getNama());
        statement.setString(2, perangkat.getJenis());
        statement.setString(3, perangkat.getMerk());
        statement.setInt(4, perangkat.getStock());
        statement.setString(5, cleanHarga(perangkat.getHarga()));
    }

    private String formatRupiah(double harga) {
        return "Rp " + String.format("%,.0f", harga).replace(",", ".");
    }

    private String cleanHarga(String harga) {
        return harga == null ? "" : harga.replaceAll("[^0-9]", "");
    }
}
