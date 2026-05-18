package isp.operating.system.report_gangguan;

import isp.operating.system.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportGangguanRepository {

    private static final String SQL_FIND_IN_RANGE =
        "SELECT dt.nama AS teknisi, COUNT(g.id) AS total_laporan, " +
        "SUM(CASE WHEN g.status_gangguan = 'Resolved' THEN 1 ELSE 0 END) AS selesai, " +
        "SUM(CASE WHEN g.status_gangguan != 'Resolved' THEN 1 ELSE 0 END) AS pending " +
        "FROM data_teknisi dt " +
        "LEFT JOIN gangguan g ON dt.id = g.id_teknisi " +
        "WHERE g.tanggal_laporan BETWEEN STR_TO_DATE(?, '%d/%m/%Y') AND STR_TO_DATE(?, '%d/%m/%Y') " +
        "GROUP BY dt.id, dt.nama";

    public List<ReportGangguan> findInRange(String dari, String sampai) throws SQLException {
        List<ReportGangguan> rows = new ArrayList<>();

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_IN_RANGE)) {
            statement.setString(1, dari);
            statement.setString(2, sampai);

            try (ResultSet resultSet = statement.executeQuery()) {
                int rowNumber = 1;
                while (resultSet.next()) {
                    rows.add(new ReportGangguan(
                        rowNumber++,
                        resultSet.getString("teknisi"),
                        resultSet.getInt("total_laporan"),
                        resultSet.getInt("selesai"),
                        resultSet.getInt("pending")
                    ));
                }
            }
        }
        return rows;
    }
}
