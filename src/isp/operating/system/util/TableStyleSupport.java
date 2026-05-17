package isp.operating.system.util;

import isp.operating.system.DesignConstants;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Helper kecil untuk menyamakan tampilan tabel dan tombol aksi
 * pada semua halaman data. Dipakai oleh *TableStyler di setiap fitur.
 */
public final class TableStyleSupport {
    public static final Color BORDER_COLOR = new Color(243, 244, 246);
    public static final Color HEADER_BACKGROUND = new Color(249, 250, 251);
    public static final Color HEADER_TEXT = new Color(100, 116, 139);
    public static final Color SELECT_BACKGROUND = new Color(238, 242, 255);
    public static final Color ALT_ROW = new Color(249, 250, 251);
    public static final Color ACTION_EDIT_BACKGROUND = new Color(219, 234, 254);
    public static final Color ACTION_EDIT_TEXT = new Color(37, 99, 235);
    public static final Color ACTION_DELETE_BACKGROUND = new Color(254, 226, 226);

    private TableStyleSupport() {
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(52);
        table.setRowMargin(6);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(SELECT_BACKGROUND);
        table.setSelectionForeground(DesignConstants.TEXT_COLOR);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(DesignConstants.TEXT_COLOR);
        table.setBackground(DesignConstants.SURFACE_COLOR);
    }

    public static void styleHeader(JTableHeader header) {
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(HEADER_BACKGROUND);
        header.setForeground(HEADER_TEXT);
        header.setPreferredSize(new Dimension(100, 44));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(229, 231, 235)));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
    }

    public static Color rowBackground(int row) {
        return row % 2 == 0 ? DesignConstants.SURFACE_COLOR : ALT_ROW;
    }

    public static JButton createActionButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JPanel createEditDeleteButtonsPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(createActionButton("✏️", ACTION_EDIT_BACKGROUND, ACTION_EDIT_TEXT));
        buttonPanel.add(createActionButton("🗑️", ACTION_DELETE_BACKGROUND, DesignConstants.DANGER_COLOR));
        return buttonPanel;
    }
}
