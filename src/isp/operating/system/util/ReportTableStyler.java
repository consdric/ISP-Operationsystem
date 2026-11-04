package isp.operating.system.util;

import isp.operating.system.DesignConstants;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;

public final class ReportTableStyler {
    private ReportTableStyler() {
    }

    public static void apply(JTable table, JScrollPane scrollPane) {
        TableStyleSupport.styleTable(table);
        TableStyleSupport.styleHeader(table.getTableHeader());
        TableStyleSupport.styleScrollPane(scrollPane);
        scrollPane.setBorder(null);
        table.setDefaultEditor(Object.class, null); // tabel laporan hanya untuk dibaca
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
                label.setBackground(isSelected ? TableStyleSupport.SELECT_BACKGROUND : TableStyleSupport.rowBackground(row));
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
                label.setBackground(isSelected ? TableStyleSupport.SELECT_BACKGROUND : TableStyleSupport.rowBackground(row));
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
                label.setBackground(isSelected ? TableStyleSupport.SELECT_BACKGROUND : TableStyleSupport.rowBackground(row));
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
                label.setBackground(isSelected ? TableStyleSupport.SELECT_BACKGROUND : TableStyleSupport.rowBackground(row));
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
                panel.setBackground(isSelected ? TableStyleSupport.SELECT_BACKGROUND : TableStyleSupport.rowBackground(row));
                return panel;
            }
        };
    }

}
