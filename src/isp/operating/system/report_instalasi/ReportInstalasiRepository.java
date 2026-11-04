package isp.operating.system.report_instalasi;

import isp.operating.system.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportInstalasiRepository {

    private static final String SQL_FIND_IN_RANGE =
        "SELECT pi.nama AS paket, COUNT(ins.id) AS jumlah, COALESCE(SUM(ins.biaya_pemasangan), 0) AS total_pendapatan " +
        "FROM data_paket_internet pi " +
        "LEFT JOIN installasi ins ON pi.id = ins.id_paket " +
        "AND ins.tanggal_pemasangan BETWEEN STR_TO_DATE(?, '%d/%m/%Y') AND STR_TO_DATE(?, '%d/%m/%Y') " +
        "WHERE pi.is_delete IS NULL OR pi.is_delete = 0 OR ins.id IS NOT NULL " +
        "GROUP BY pi.id, pi.nama";

    public List<ReportInstalasi> findInRange(String dari, String sampai) throws SQLException {
        List<ReportInstalasi> rows = new ArrayList<>();

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_IN_RANGE)) {
            statement.setString(1, dari);
            statement.setString(2, sampai);

            try (ResultSet resultSet = statement.executeQuery()) {
                int rowNumber = 1;
                while (resultSet.next()) {
                    rows.add(new ReportInstalasi(
                        rowNumber++,
                        resultSet.getString("paket"),
                        resultSet.getInt("jumlah"),
                        resultSet.getLong("total_pendapatan")
                    ));
                }
            }
        }
        return rows;
    }
}
