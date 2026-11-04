package isp.operating.system.instalasi;

import isp.operating.system.DesignConstants;
import isp.operating.system.util.TableStyleSupport;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

public final class InstalasiTableStyler {
    private static final DecimalFormat RUPIAH_FORMAT =
        new DecimalFormat("#,###", new DecimalFormatSymbols(new Locale("id", "ID")));

    private InstalasiTableStyler() {
    }

    public static void apply(JTable table, JScrollPane scrollPane, IntFunction<Instalasi> rowProvider,
                             IntConsumer onEditRow, IntConsumer onDeleteRow) {
        TableStyleSupport.styleTable(table);
        TableStyleSupport.styleHeader(table.getTableHeader());
        table.setDefaultEditor(Object.class, null); // hanya kolom Aksi yang boleh diklik
        setColumns(table, rowProvider, onEditRow, onDeleteRow);
        TableStyleSupport.styleScrollPane(scrollPane);
    }

    private static void setColumns(JTable table, IntFunction<Instalasi> rowProvider,
                                   IntConsumer onEditRow, IntConsumer onDeleteRow) {
        TextCellRenderer textRenderer = new TextCellRenderer();

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(textRenderer);

        TableColumn actionColumn = table.getColumnModel().getColumn(6);
        actionColumn.setPreferredWidth(110);
        actionColumn.setMaxWidth(120);
        actionColumn.setMinWidth(100);
        actionColumn.setCellRenderer(new TableStyleSupport.ActionCellRenderer());
        actionColumn.setCellEditor(new TableStyleSupport.ActionCellEditor(rowProvider, onEditRow, onDeleteRow));
    }

    private static class TextCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setBorder(new EmptyBorder(0, 8, 0, 0));

            if (column == 0) {
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("SansSerif", Font.PLAIN, 12));
                label.setForeground(DesignConstants.TEXT_MUTED);
                label.setBorder(null);
            } else if (column == 1) {
                label.setFont(new Font("SansSerif", Font.BOLD, 13));
                label.setForeground(DesignConstants.TEXT_COLOR);
            } else if (column == 5) {
                label.setFont(new Font("Monospaced", Font.PLAIN, 12));
                label.setForeground(new Color(55, 65, 81));
                label.setText(formatRupiah(value != null ? value.toString() : ""));
            } else {
                label.setFont(new Font("SansSerif", Font.PLAIN, 12));
                label.setForeground(new Color(75, 85, 99));
            }

            label.setBackground(isSelected ? TableStyleSupport.SELECT_BACKGROUND : TableStyleSupport.rowBackground(row));
            return label;
        }
    }

    private static String formatRupiah(String value) {
        try {
            return "Rp " + RUPIAH_FORMAT.format((long) Double.parseDouble(value));
        } catch (Exception e) {
            return value;
        }
    }
}
