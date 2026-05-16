package isp.operating.system.penjualan_perangkat;

import isp.operating.system.DesignConstants;

import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.EventObject;
import java.util.function.IntConsumer;

public final class PenjualanPerangkatTableStyler {
    private static final Color BORDER_COLOR = new Color(243, 244, 246);
    private static final Color HEADER_BACKGROUND = new Color(249, 250, 251);
    private static final Color HEADER_TEXT = new Color(100, 116, 139);
    private static final Color SELECT_BACKGROUND = new Color(238, 242, 255);
    private static final Color ALT_ROW = new Color(249, 250, 251);

    private PenjualanPerangkatTableStyler() {
    }

    public static void apply(JTable table, JScrollPane scrollPane,
                             IntConsumer onDetailRow, IntConsumer onEditRow, IntConsumer onDeleteRow) {
        styleTable(table);
        styleHeader(table.getTableHeader());
        setColumns(table, onDetailRow, onEditRow, onDeleteRow);
        scrollPane.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
    }

    private static void styleTable(JTable table) {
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

    private static void styleHeader(JTableHeader header) {
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(HEADER_BACKGROUND);
        header.setForeground(HEADER_TEXT);
        header.setPreferredSize(new Dimension(100, 44));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(229, 231, 235)));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
    }

    private static void setColumns(JTable table, IntConsumer onDetailRow, IntConsumer onEditRow, IntConsumer onDeleteRow) {
        TextCellRenderer textRenderer = new TextCellRenderer();

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(textRenderer);

        TableColumn actionColumn = table.getColumnModel().getColumn(4);
        actionColumn.setPreferredWidth(160);
        actionColumn.setMaxWidth(170);
        actionColumn.setMinWidth(140);
        actionColumn.setCellRenderer(new ActionCellRenderer());
        actionColumn.setCellEditor(new ActionCellEditor(onDetailRow, onEditRow, onDeleteRow));
    }

    private static Color getRowBackground(int row) {
        return row % 2 == 0 ? DesignConstants.SURFACE_COLOR : ALT_ROW;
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
            } else if (column == 3) {
                label.setFont(new Font("Monospaced", Font.PLAIN, 12));
                label.setForeground(new Color(55, 65, 81));
            } else {
                label.setFont(new Font("SansSerif", Font.PLAIN, 12));
                label.setForeground(new Color(75, 85, 99));
            }

            label.setBackground(isSelected ? SELECT_BACKGROUND : getRowBackground(row));
            return label;
        }
    }

    private static class ActionCellRenderer extends JPanel implements TableCellRenderer {
        ActionCellRenderer() {
            setLayout(new GridBagLayout());
            setOpaque(true);
            add(createButtonsPanel(), new GridBagConstraints());
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setBackground(isSelected ? SELECT_BACKGROUND : getRowBackground(row));
            return this;
        }
    }

    private static class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel;
        private final IntConsumer onDetailRow;
        private final IntConsumer onEditRow;
        private final IntConsumer onDeleteRow;
        private int row;

        ActionCellEditor(IntConsumer onDetailRow, IntConsumer onEditRow, IntConsumer onDeleteRow) {
            this.onDetailRow = onDetailRow;
            this.onEditRow = onEditRow;
            this.onDeleteRow = onDeleteRow;
            this.panel = new JPanel(new GridBagLayout());
            this.panel.setOpaque(true);
            this.panel.add(createButtonsPanel(), new GridBagConstraints());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.row = row;
            panel.setBackground(isSelected ? SELECT_BACKGROUND : table.getBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }

        @Override
        public boolean shouldSelectCell(EventObject eventObject) {
            return false;
        }

        private JPanel createButtonsPanel() {
            JPanel buttonPanel = PenjualanPerangkatTableStyler.createButtonsPanel();
            JButton btnDetail = (JButton) buttonPanel.getComponent(0);
            JButton btnEdit = (JButton) buttonPanel.getComponent(1);
            JButton btnDelete = (JButton) buttonPanel.getComponent(2);

            btnDetail.addActionListener(e -> {
                fireEditingStopped();
                onDetailRow.accept(row);
            });
            btnEdit.addActionListener(e -> {
                fireEditingStopped();
                onEditRow.accept(row);
            });
            btnDelete.addActionListener(e -> {
                fireEditingStopped();
                onDeleteRow.accept(row);
            });

            return buttonPanel;
        }
    }

    private static JPanel createButtonsPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(createButton("\uD83D\uDCCB", new Color(240, 253, 244), new Color(22, 163, 74)));
        buttonPanel.add(createButton("\u270F\uFE0F", new Color(219, 234, 254), new Color(37, 99, 235)));
        buttonPanel.add(createButton("\uD83D\uDDD1\uFE0F", new Color(254, 226, 226), DesignConstants.DANGER_COLOR));
        return buttonPanel;
    }

    private static JButton createButton(String text, Color background, Color foreground) {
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
}
