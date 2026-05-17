package isp.operating.system.report_inventory_perangkat;

import isp.operating.system.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportInventoryRepository {

    private static final String SQL_FIND_ALL =
        "SELECT db.nama, db.jenis, db.merk, db.stock, db.harga, " +
        "COALESCE(SUM(dp.jumlah_beli), 0) AS total_terjual " +
        "FROM data_barang db " +
        "LEFT JOIN detail_penjualan dp ON db.id = dp.id_barang " +
        "WHERE db.is_delete IS NULL OR db.is_delete != 1 " +
        "GROUP BY db.id, db.nama, db.jenis, db.merk, db.stock, db.harga";

    public List<ReportInventory> findAll() throws SQLException {
        List<ReportInventory> rows = new ArrayList<>();

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {
            int rowNumber = 1;
            while (resultSet.next()) {
                int stock = resultSet.getInt("stock");
                long harga = resultSet.getLong("harga");
                long nilaiAset = (long) stock * harga;

                rows.add(new ReportInventory(
                    rowNumber++,
                    resultSet.getString("nama"),
                    resultSet.getString("jenis"),
                    resultSet.getString("merk"),
                    stock,
                    resultSet.getInt("total_terjual"),
                    nilaiAset
                ));
            }
        }
        return rows;
    }
}
