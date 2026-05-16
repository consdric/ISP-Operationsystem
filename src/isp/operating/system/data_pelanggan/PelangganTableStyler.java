package isp.operating.system.data_pelanggan;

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
import java.awt.Component;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.EventObject;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

public final class PelangganTableStyler {
    private static final Color BORDER_COLOR = new Color(243, 244, 246);
    private static final Color HEADER_BACKGROUND = new Color(249, 250, 251);
    private static final Color HEADER_TEXT = new Color(100, 116, 139);
    private static final Color SELECT_BACKGROUND = new Color(238, 242, 255);
    private static final Color ALT_ROW = new Color(249, 250, 251);
    private static final Color ACTION_EDIT_BACKGROUND = new Color(219, 234, 254);
    private static final Color ACTION_EDIT_TEXT = new Color(37, 99, 235);
    private static final Color STATUS_ACTIVE_BACKGROUND = new Color(220, 252, 231);
    private static final Color STATUS_ACTIVE_TEXT = new Color(22, 163, 74);
    private static final Color STATUS_SUSPEND_BACKGROUND = new Color(254, 243, 199);
    private static final Color STATUS_SUSPEND_TEXT = new Color(161, 98, 7);
    private static final Color STATUS_INACTIVE_BACKGROUND = new Color(243, 244, 246);
    private static final Color STATUS_INACTIVE_TEXT = new Color(107, 114, 128);
    private static final Color STATUS_ISOLIR_BACKGROUND = new Color(254, 226, 226);
    private static final Color STATUS_ISOLIR_TEXT = new Color(220, 38, 38);

    private PelangganTableStyler() {
    }

    public static void apply(JTable table, JScrollPane scrollPane, IntFunction<Pelanggan> rowProvider,
                             IntConsumer onEditRow, IntConsumer onDeleteRow) {
        styleTable(table);
        styleHeader(table.getTableHeader());
        setColumns(table, rowProvider, onEditRow, onDeleteRow);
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

    private static void setColumns(JTable table, IntFunction<Pelanggan> rowProvider,
                                   IntConsumer onEditRow, IntConsumer onDeleteRow) {
        TextCellRenderer textRenderer = new TextCellRenderer();

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(textRenderer);

        TableColumn statusColumn = table.getColumnModel().getColumn(5);
        statusColumn.setPreferredWidth(100);
        statusColumn.setMaxWidth(120);
        statusColumn.setCellRenderer(new StatusBadgeRenderer());

        TableColumn actionColumn = table.getColumnModel().getColumn(6);
        actionColumn.setPreferredWidth(110);
        actionColumn.setMaxWidth(120);
        actionColumn.setMinWidth(100);
        actionColumn.setCellRenderer(new ActionCellRenderer());
        actionColumn.setCellEditor(new ActionCellEditor(rowProvider, onEditRow, onDeleteRow));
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

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel(new GridBagLayout());
            String status = value != null ? value.toString() : "";

            panel.add(createBadge(status));
            panel.setOpaque(true);
            panel.setBackground(isSelected ? SELECT_BACKGROUND : getRowBackground(row));
            return panel;
        }

        private JLabel createBadge(String status) {
            JLabel badge = new JLabel("  " + status + "  ");
            badge.setFont(new Font("SansSerif", Font.BOLD, 11));
            badge.setOpaque(true);
            badge.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

            if ("Aktif".equals(status)) {
                badge.setBackground(STATUS_ACTIVE_BACKGROUND);
                badge.setForeground(STATUS_ACTIVE_TEXT);
            } else if ("Suspend".equals(status)) {
                badge.setBackground(STATUS_SUSPEND_BACKGROUND);
                badge.setForeground(STATUS_SUSPEND_TEXT);
            } else if ("Nonaktif".equals(status)) {
                badge.setBackground(STATUS_INACTIVE_BACKGROUND);
                badge.setForeground(STATUS_INACTIVE_TEXT);
            } else if ("Isolir".equals(status)) {
                badge.setBackground(STATUS_ISOLIR_BACKGROUND);
                badge.setForeground(STATUS_ISOLIR_TEXT);
            }

            return badge;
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
        private final IntFunction<Pelanggan> rowProvider;
        private final IntConsumer onEditRow;
        private final IntConsumer onDeleteRow;
        private int row;

        ActionCellEditor(IntFunction<Pelanggan> rowProvider, IntConsumer onEditRow, IntConsumer onDeleteRow) {
            this.rowProvider = rowProvider;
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
            JPanel buttonPanel = PelangganTableStyler.createButtonsPanel();
            JButton btnEdit = (JButton) buttonPanel.getComponent(0);
            JButton btnDelete = (JButton) buttonPanel.getComponent(1);

            btnEdit.addActionListener(e -> {
                fireEditingStopped();
                if (rowProvider.apply(row) != null) {
                    onEditRow.accept(row);
                }
            });

            btnDelete.addActionListener(e -> {
                fireEditingStopped();
                if (rowProvider.apply(row) != null) {
                    onDeleteRow.accept(row);
                }
            });

            return buttonPanel;
        }
    }

    private static JPanel createButtonsPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(createButton("\u270F\uFE0F", ACTION_EDIT_BACKGROUND, ACTION_EDIT_TEXT));
        buttonPanel.add(createButton("\uD83D\uDDD1\uFE0F", STATUS_ISOLIR_BACKGROUND, DesignConstants.DANGER_COLOR));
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
