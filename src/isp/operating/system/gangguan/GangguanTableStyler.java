package isp.operating.system.gangguan;

import isp.operating.system.DesignConstants;
import isp.operating.system.util.TableStyleSupport;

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
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.EventObject;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

public final class GangguanTableStyler {

    private GangguanTableStyler() {
    }

    public static void apply(JTable table, JScrollPane scrollPane, IntFunction<Gangguan> rowProvider,
                             IntConsumer onEditRow, IntConsumer onDeleteRow) {
        TableStyleSupport.styleTable(table);
        TableStyleSupport.styleHeader(table.getTableHeader());
        setColumns(table, rowProvider, onEditRow, onDeleteRow);
        TableStyleSupport.styleScrollPane(scrollPane);
    }

    private static void setColumns(JTable table, IntFunction<Gangguan> rowProvider,
                                   IntConsumer onEditRow, IntConsumer onDeleteRow) {
        TextCellRenderer textRenderer = new TextCellRenderer();

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(textRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusBadgeRenderer());

        TableColumn actionColumn = table.getColumnModel().getColumn(6);
        actionColumn.setPreferredWidth(110);
        actionColumn.setMaxWidth(120);
        actionColumn.setMinWidth(100);
        actionColumn.setCellRenderer(new ActionCellRenderer());
        actionColumn.setCellEditor(new ActionCellEditor(rowProvider, onEditRow, onDeleteRow));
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
            } else {
                label.setFont(new Font("SansSerif", Font.PLAIN, 12));
                label.setForeground(new Color(75, 85, 99));
            }

            label.setBackground(isSelected ? TableStyleSupport.SELECT_BACKGROUND : TableStyleSupport.rowBackground(row));
            return label;
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel(new GridBagLayout());
            JLabel badge = new JLabel("  " + (value == null ? "" : value.toString()) + "  ");
            badge.setFont(new Font("SansSerif", Font.BOLD, 11));
            badge.setOpaque(true);
            badge.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

            String status = value == null ? "" : value.toString();
            if ("Open".equals(status)) {
                badge.setBackground(new Color(254, 226, 226));
                badge.setForeground(DesignConstants.DANGER_COLOR);
            } else if ("On Process".equals(status)) {
                badge.setBackground(new Color(254, 243, 199));
                badge.setForeground(DesignConstants.WARNING_COLOR);
            } else if ("Resolved".equals(status)) {
                badge.setBackground(new Color(220, 252, 231));
                badge.setForeground(DesignConstants.SUCCESS_COLOR);
            } else {
                badge.setBackground(new Color(243, 244, 246));
                badge.setForeground(DesignConstants.TEXT_MUTED);
            }

            panel.add(badge);
            panel.setOpaque(true);
            panel.setBackground(isSelected ? TableStyleSupport.SELECT_BACKGROUND : TableStyleSupport.rowBackground(row));
            return panel;
        }
    }

    private static class ActionCellRenderer extends JPanel implements TableCellRenderer {
        ActionCellRenderer() {
            setLayout(new GridBagLayout());
            setOpaque(true);
            add(TableStyleSupport.createEditDeleteButtonsPanel(), new GridBagConstraints());
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setBackground(isSelected ? TableStyleSupport.SELECT_BACKGROUND : TableStyleSupport.rowBackground(row));
            return this;
        }
    }

    private static class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel;
        private final IntFunction<Gangguan> rowProvider;
        private final IntConsumer onEditRow;
        private final IntConsumer onDeleteRow;
        private int row;

        ActionCellEditor(IntFunction<Gangguan> rowProvider, IntConsumer onEditRow, IntConsumer onDeleteRow) {
            this.rowProvider = rowProvider;
            this.onEditRow = onEditRow;
            this.onDeleteRow = onDeleteRow;
            this.panel = new JPanel(new GridBagLayout());
            this.panel.setOpaque(true);
            this.panel.add(buildButtons(), new GridBagConstraints());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.row = row;
            panel.setBackground(isSelected ? TableStyleSupport.SELECT_BACKGROUND : table.getBackground());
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

        private JPanel buildButtons() {
            JPanel buttonPanel = TableStyleSupport.createEditDeleteButtonsPanel();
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
}
