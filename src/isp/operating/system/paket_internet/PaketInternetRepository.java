package isp.operating.system.paket_internet;

import isp.operating.system.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaketInternetRepository {
    private static final String SQL_FIND_ALL =
        "SELECT id, nama, kecepatan_internet, harga, deskripsi " +
        "FROM data_paket_internet " +
        "WHERE is_delete IS NULL OR is_delete = 0 " +
        "ORDER BY id DESC";

    private static final String SQL_INSERT =
        "INSERT INTO data_paket_internet (nama, kecepatan_internet, harga, deskripsi) " +
        "VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE data_paket_internet " +
        "SET nama = ?, kecepatan_internet = ?, harga = ?, deskripsi = ? " +
        "WHERE id = ?";

    private static final String SQL_DELETE =
        "UPDATE data_paket_internet SET is_delete = 1 WHERE id = ?";

    public List<PaketInternet> findAll() throws SQLException {
        List<PaketInternet> paketList = new ArrayList<>();

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                paketList.add(readPaket(resultSet));
            }
        }

        return paketList;
    }

    public void insert(PaketInternet paket) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
            fillStatement(statement, paket);
            statement.executeUpdate();
        }
    }

    public void update(PaketInternet paket) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
            fillStatement(statement, paket);
            statement.setInt(5, paket.getId());
            statement.executeUpdate();
        }
    }

    public void softDelete(int id) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private PaketInternet readPaket(ResultSet resultSet) throws SQLException {
        PaketInternet paket = new PaketInternet();
        paket.setId(resultSet.getInt("id"));
        paket.setNama(resultSet.getString("nama"));
        paket.setKecepatan(resultSet.getString("kecepatan_internet"));
        paket.setHarga(resultSet.getString("harga"));
        paket.setDeskripsi(resultSet.getString("deskripsi"));
        return paket;
    }

    private void fillStatement(PreparedStatement statement, PaketInternet paket) throws SQLException {
        statement.setString(1, paket.getNama());
        statement.setString(2, paket.getKecepatan());
        statement.setString(3, paket.getHarga());
        statement.setString(4, paket.getDeskripsi());
    }
}
