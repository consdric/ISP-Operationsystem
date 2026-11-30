package isp.operating.system.util;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 * One-liner helpers for common confirmation and error dialogs.
 * <p>
 * Keeps every panel/form from copy-pasting the same JOptionPane calls.
 */
public final class DialogHelper {

    private DialogHelper() {
    }

    /**
     * Standard delete confirmation.
     *
     * @param parent     the parent component (panel or dialog)
     * @param labelSingkatan  e.g. "pelanggan", "teknisi", "gangguan"
     * @param namaEntity      entity name to display (e.g. nama pelanggan)
     * @return true if user clicked Yes
     */
    public static boolean confirmDelete(Component parent, String labelSingkatan, String namaEntity) {
        int confirm = JOptionPane.showConfirmDialog(
            parent,
            "Apakah Anda yakin ingin menghapus " + labelSingkatan + " \"" + namaEntity + "\"?\n"
                + "Tindakan ini tidak dapat dibatalkan.",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        return confirm == JOptionPane.YES_OPTION;
    }

    /**
     * Standard database-error popup shown in panels.
     * <p>
     * Pass {@code this} (the panel or dialog) as parent.
     */
    public static void showDatabaseError(Component parent, String operationMessage, SQLException e) {
        JOptionPane.showMessageDialog(
            parent,
            operationMessage + ":\n" + describe(e),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Cek filter laporan: tanggal "Dari" tidak boleh setelah tanggal "Sampai"
     * (format dd/MM/yyyy). Menampilkan peringatan dan mengembalikan false bila terbalik.
     */
    public static boolean checkDateRange(Component parent, String dari, String sampai) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
            if (!format.parse(dari).after(format.parse(sampai))) {
                return true;
            }
        } catch (ParseException e) {
            return true; // tanggal dari CalendarDatePicker selalu valid; biarkan database yang menolak
        }
        JOptionPane.showMessageDialog(
            parent,
            "Tanggal \"Dari\" tidak boleh setelah tanggal \"Sampai\".",
            "Peringatan",
            JOptionPane.WARNING_MESSAGE
        );
        return false;
    }

    /**
     * Mengubah pesan error MySQL yang teknis (misal "Duplicate entry ... for key ...")
     * menjadi kalimat yang bisa dipahami pengguna. Pesan lain ditampilkan apa adanya.
     */
    static String describe(SQLException e) {
        String message = String.valueOf(e.getMessage());
        String sqlState = e.getSQLState();
        if (sqlState != null && sqlState.startsWith("08")) {
            return "Tidak dapat terhubung ke database. Pastikan MySQL menyala dan isi db.properties benar.";
        }
        switch (e.getErrorCode()) {
            case 1062: // ER_DUP_ENTRY
                return "Data yang sama sudah tersimpan" + columnName(message, "for key '") + ". Gunakan nilai lain.";
            case 1406: // ER_DATA_TOO_LONG
                return "Isian terlalu panjang" + columnName(message, "for column '") + ". Silakan persingkat.";
            case 1264: // ER_WARN_DATA_OUT_OF_RANGE
                return "Angka terlalu besar" + columnName(message, "for column '") + ".";
            default:
                return message;
        }
    }

    /** Mengambil nama kolom dari pesan MySQL, misal "for key 'data_pelanggan.email'" menjadi " (kolom email)". */
    private static String columnName(String message, String marker) {
        int start = message.indexOf(marker);
        if (start < 0) {
            return "";
        }
        start += marker.length();
        int end = message.indexOf('\'', start);
        if (end < 0) {
            return "";
        }
        String name = message.substring(start, end);
        return " (kolom " + name.substring(name.lastIndexOf('.') + 1) + ")";
    }

    /**
     * Short warning message.
     */
}
