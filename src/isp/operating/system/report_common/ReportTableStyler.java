package isp.operating.system.report_common;

import isp.operating.system.DesignConstants;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;

public final class ReportTableStyler {
    private ReportTableStyler() {
    }

    public static void apply(JTable table, JScrollPane scrollPane) {
        table.setRowHeight(52);
        table.setRowMargin(6);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(243, 244, 246));
        table.setSelectionBackground(new Color(238, 242, 255));
        table.setSelectionForeground(DesignConstants.TEXT_COLOR);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(249, 250, 251));
        header.setForeground(new Color(100, 116, 139));
        header.setPreferredSize(new Dimension(100, 44));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(229, 231, 235)));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
    }

    public static DefaultTableCellRenderer createCenterRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("SansSerif", Font.PLAIN, 12));
                label.setForeground(DesignConstants.TEXT_MUTED);
                label.setBackground(isSelected ? new Color(238, 242, 255) : getRowBackground(row));
                return label;
            }
        };
    }

    public static DefaultTableCellRenderer createBoldRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setFont(new Font("SansSerif", Font.BOLD, 13));
                label.setForeground(DesignConstants.TEXT_COLOR);
                label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
                label.setBackground(isSelected ? new Color(238, 242, 255) : getRowBackground(row));
                return label;
            }
        };
    }

    public static DefaultTableCellRenderer createMutedRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setFont(new Font("SansSerif", Font.PLAIN, 12));
                label.setForeground(DesignConstants.TEXT_MUTED);
                label.setBackground(isSelected ? new Color(238, 242, 255) : getRowBackground(row));
                return label;
            }
        };
    }

    public static DefaultTableCellRenderer createMonoRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setFont(new Font("Monospaced", Font.PLAIN, 12));
                label.setForeground(new Color(55, 65, 81));
                label.setBackground(isSelected ? new Color(238, 242, 255) : getRowBackground(row));
                return label;
            }
        };
    }

    public static DefaultTableCellRenderer createPelangganStatusRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JPanel panel = new JPanel(new GridBagLayout());
                String status = value == null ? "" : value.toString();
                JLabel badge = new JLabel("  " + status + "  ");
                badge.setFont(new Font("SansSerif", Font.BOLD, 11));
                badge.setOpaque(true);
                badge.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

                if ("Aktif".equals(status)) {
                    badge.setBackground(new Color(220, 252, 231));
                    badge.setForeground(new Color(22, 163, 74));
                } else if ("Suspend".equals(status)) {
                    badge.setBackground(new Color(254, 243, 199));
                    badge.setForeground(new Color(161, 98, 7));
                } else if ("Nonaktif".equals(status) || "Non-Aktif".equals(status)) {
                    badge.setBackground(new Color(243, 244, 246));
                    badge.setForeground(new Color(107, 114, 128));
                } else if ("Isolir".equals(status)) {
                    badge.setBackground(new Color(254, 226, 226));
                    badge.setForeground(new Color(220, 38, 38));
                } else {
                    badge.setBackground(new Color(243, 244, 246));
                    badge.setForeground(new Color(107, 114, 128));
                }

                panel.add(badge);
                panel.setOpaque(true);
                panel.setBackground(isSelected ? new Color(238, 242, 255) : getRowBackground(row));
                return panel;
            }
        };
    }

    private static Color getRowBackground(int row) {
        return row % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251);
    }
}
