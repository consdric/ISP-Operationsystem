package isp.operating.system.util;

import javax.swing.JComponent;
import javax.swing.JOptionPane;
import java.awt.Component;
import java.sql.SQLException;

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
            operationMessage + ":\n" + e.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Short warning message.
     */
    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
