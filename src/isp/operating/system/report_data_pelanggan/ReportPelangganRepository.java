package isp.operating.system.report_data_pelanggan;

import isp.operating.system.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportPelangganRepository {

    private static final String SQL_BASE =
        "SELECT dp.nama_pelanggan, dp.status_pelanggan, pi.nama AS paket_internet, " +
        "DATE_FORMAT(ins.tanggal_pemasangan, '%d/%m/%Y') AS tgl_pasang " +
        "FROM data_pelanggan dp " +
        "LEFT JOIN installasi ins ON dp.id = ins.id_pelanggan " +
        "LEFT JOIN data_paket_internet pi ON ins.id_paket = pi.id ";

    private static final String SQL_WHERE_STATUS = "WHERE dp.status_pelanggan = ?";

    private static final String SQL_STATUS_OPTIONS =
        "SELECT DISTINCT status_pelanggan " +
        "FROM data_pelanggan " +
        "WHERE status_pelanggan IS NOT NULL AND status_pelanggan <> '' " +
        "ORDER BY status_pelanggan";

    public List<ReportPelanggan> find(String statusFilter) throws SQLException {
        boolean useFilter = !"Semua".equals(statusFilter);
        String sql = useFilter ? SQL_BASE + SQL_WHERE_STATUS : SQL_BASE;

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (useFilter) {
                statement.setString(1, statusFilter);
            }
            return readList(statement);
        }
    }

    public List<String> findStatusOptions() throws SQLException {
        List<String> statusOptions = new ArrayList<>();
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_STATUS_OPTIONS);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                statusOptions.add(resultSet.getString("status_pelanggan"));
            }
        }
        return statusOptions;
    }

    private List<ReportPelanggan> readList(PreparedStatement statement) throws SQLException {
        List<ReportPelanggan> rows = new ArrayList<>();
        try (ResultSet resultSet = statement.executeQuery()) {
            int rowNumber = 1;
            while (resultSet.next()) {
                rows.add(new ReportPelanggan(
                    rowNumber++,
                    resultSet.getString("nama_pelanggan"),
                    resultSet.getString("status_pelanggan"),
                    resultSet.getString("paket_internet"),
                    resultSet.getString("tgl_pasang")
                ));
            }
        }
        return rows;
    }
}
