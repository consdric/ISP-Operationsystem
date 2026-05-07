package isp.operating.system.data_inventory_perangkat;

import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;
import isp.operating.system.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.EventObject;

public class DataInventoryPerangkatPanel extends javax.swing.JPanel {
    final List<InventoryPerangkat> data = new ArrayList<>();
    private DefaultTableModel tableModel;
    private int currentPage = 1;
    private final int rowsPerPage = 15;
    private JTextField fSearch;
    private String searchKeyword = "";

    public DataInventoryPerangkatPanel() {
        loadDataFromDB();
        initComponents();
        myInit();
    }

    private void myInit() {
        // Styling Header
        lblTitle.setFont(DesignConstants.FONT_TITLE);
        lblTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblSubtitle.setFont(DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(DesignConstants.TEXT_MUTED);
        
        btnAdd.setFont(DesignConstants.FONT_BUTTON);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBackground(DesignConstants.PRIMARY_BLUE);
        btnAdd.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.setOpaque(true);
        btnAdd.addActionListener(e -> new FormInventoryPerangkat((Frame) SwingUtilities.getWindowAncestor(this), null, data, () -> { loadDataFromDB(); refreshTable(); }));

        fSearch = new JTextField();
        fSearch.setFont(DesignConstants.FONT_BODY);
        fSearch.setPreferredSize(new Dimension(220, 36));
        fSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignConstants.BORDER_COLOR),
            new EmptyBorder(0, 10, 0, 10)));
        fSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            private void doSearch() { currentPage = 1; searchKeyword = fSearch.getText().trim(); loadDataFromDB(); refreshTable(); }
        });

        JPanel leftHeader = new JPanel();
        leftHeader.setLayout(new BoxLayout(leftHeader, BoxLayout.Y_AXIS));
        leftHeader.setOpaque(false);
        leftHeader.add(lblTitle);
        leftHeader.add(Box.createVerticalStrut(2));
        leftHeader.add(lblSubtitle);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(fSearch);
        rightHeader.add(btnAdd);

        headerPanel.removeAll();
        headerPanel.setLayout(new BorderLayout(16, 0));
        headerPanel.setOpaque(false);
        headerPanel.add(leftHeader, BorderLayout.CENTER);
        headerPanel.add(rightHeader, BorderLayout.EAST);

        // Styling Table
        tableModel = (DefaultTableModel) table.getModel();

        table.setRowHeight(52);
        table.setRowMargin(6);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(243, 244, 246));
        table.setSelectionBackground(new Color(238, 242, 255));
        table.setSelectionForeground(DesignConstants.TEXT_COLOR);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(DesignConstants.TEXT_COLOR);
        table.setBackground(DesignConstants.SURFACE_COLOR);

        JTableHeader hdr = table.getTableHeader();
        hdr.setFont(new Font("SansSerif", Font.BOLD, 12));
        hdr.setBackground(new Color(249, 250, 251));
        hdr.setForeground(new Color(100, 116, 139));
        hdr.setPreferredSize(new Dimension(100, 44));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(229, 231, 235)));
        ((DefaultTableCellRenderer) hdr.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        table.getColumnModel().getColumn(0).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(new BoldRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new MutedRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new MutedRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new MonoRenderer());

        TableColumn actionCol = table.getColumnModel().getColumn(6);
        actionCol.setCellRenderer(new ActionRenderer());
        actionCol.setCellEditor(new ActionEditor());

        spTable.getViewport().setBackground(DesignConstants.SURFACE_COLOR);

        // Pagination Logic
        lblPageInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPageInfo.setForeground(DesignConstants.TEXT_MUTED);

        stylePagBtn(btnFirst);
        stylePagBtn(btnPrev);
        stylePagBtn(btnNext);
        stylePagBtn(btnLast);

        btnFirst.addActionListener(e -> { currentPage = 1; refreshTable(); });
        btnPrev.addActionListener(e -> { if (currentPage > 1) { currentPage--; refreshTable(); } });
        btnNext.addActionListener(e -> { if (currentPage < getTotalPages()) { currentPage++; refreshTable(); } });
        btnLast.addActionListener(e -> { currentPage = getTotalPages(); refreshTable(); });

        refreshTable();
    }

    private void stylePagBtn(JButton btn) {
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setForeground(DesignConstants.TEXT_COLOR);
        btn.setBackground(DesignConstants.SURFACE_COLOR);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219)),
            new EmptyBorder(4, 10, 4, 10)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
    }

    private void loadDataFromDB() {
        data.clear();
        try {
            Connection conn = Koneksi.getConnection();
            String sql = "SELECT id, nama, jenis, merk, stock, harga FROM data_barang " +
                         "WHERE (is_delete IS NULL OR is_delete != 1)";
            if (!searchKeyword.isEmpty()) {
                sql += " AND (nama LIKE ? OR jenis LIKE ? OR merk LIKE ?)";
            }
            sql += " ORDER BY id DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            if (!searchKeyword.isEmpty()) {
                String like = "%" + searchKeyword + "%";
                ps.setString(1, like); ps.setString(2, like); ps.setString(3, like);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                InventoryPerangkat p = new InventoryPerangkat();
                p.setId(rs.getInt("id"));
                p.setNama(rs.getString("nama"));
                p.setJenis(rs.getString("jenis"));
                p.setMerk(rs.getString("merk"));
                p.setStock(rs.getInt("stock"));
                double harga = rs.getDouble("harga");
                p.setHarga("Rp " + String.format("%,.0f", harga).replace(",", "."));
                data.add(p);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data inventory:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getTotalPages() {
        return Math.max(1, (int) Math.ceil((double) data.size() / rowsPerPage));
    }

    void refreshTable() {
        tableModel.setRowCount(0);
        int start = (currentPage - 1) * rowsPerPage;
        int end = Math.min(start + rowsPerPage, data.size());
        for (int i = start; i < end; i++) {
            InventoryPerangkat p = data.get(i);
            tableModel.addRow(new Object[]{i + 1, p.getNama(), p.getJenis(), p.getMerk(), p.getStock(), p.getHarga(), ""});
        }
        if (lblPageInfo != null) {
            lblPageInfo.setText("Menampilkan " + (data.isEmpty() ? 0 : start + 1) + "-" + end + " dari " + data.size() + " data  |  Halaman " + currentPage + " / " + getTotalPages());
        }
    }

    static class CenterRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(new Font("SansSerif", Font.PLAIN, 12));
            l.setForeground(DesignConstants.TEXT_MUTED);
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }

    static class BoldRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setFont(new Font("SansSerif", Font.BOLD, 13));
            l.setForeground(DesignConstants.TEXT_COLOR);
            l.setBorder(new EmptyBorder(0, 8, 0, 0));
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }

    static class MutedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setFont(new Font("SansSerif", Font.PLAIN, 12));
            l.setForeground(DesignConstants.TEXT_MUTED);
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }

    static class MonoRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setFont(new Font("Monospaced", Font.PLAIN, 12));
            l.setForeground(new Color(55, 65, 81));
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }

    class ActionRenderer extends JPanel implements TableCellRenderer {
        ActionRenderer() {
            setLayout(new GridBagLayout());
            setOpaque(true);
            JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            btns.setOpaque(false);
            btns.add(makeBtn("\u270F\uFE0F", new Color(219, 234, 254), new Color(37, 99, 235)));
            btns.add(makeBtn("\uD83D\uDDD1\uFE0F", new Color(254, 226, 226), DesignConstants.DANGER_COLOR));
            add(btns, new GridBagConstraints());
        }
        JButton makeBtn(String t, Color bg, Color fg) {
            JButton b = new JButton(t);
            b.setFont(new Font("SansSerif", Font.PLAIN, 14));
            b.setBackground(bg); b.setForeground(fg);
            b.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            b.setFocusPainted(false); b.setOpaque(true);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return b;
        }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setBackground(s ? new Color(238, 242, 255) : (r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251)));
            return this;
        }
    }

    class ActionEditor extends AbstractCellEditor implements TableCellEditor {
        JPanel panel; int row;
        ActionEditor() {
            panel = new JPanel(new GridBagLayout());
            panel.setOpaque(true);
            JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            btns.setOpaque(false);
            JButton btnEdit = makeBtn("\u270F\uFE0F", new Color(219, 234, 254), new Color(37, 99, 235));
            JButton btnHapus = makeBtn("\uD83D\uDDD1\uFE0F", new Color(254, 226, 226), DesignConstants.DANGER_COLOR);
            btnEdit.addActionListener(e -> { fireEditingStopped(); editRow(); });
            btnHapus.addActionListener(e -> { fireEditingStopped(); deleteRow(); });
            btns.add(btnEdit);
            btns.add(btnHapus);
            panel.add(btns, new GridBagConstraints());
        }
        JButton makeBtn(String t, Color bg, Color fg) {
            JButton b = new JButton(t);
            b.setFont(new Font("SansSerif", Font.PLAIN, 14));
            b.setBackground(bg); b.setForeground(fg);
            b.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            b.setFocusPainted(false); b.setOpaque(true);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return b;
        }
        @Override public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
            row = r;
            panel.setBackground(s ? new Color(238, 242, 255) : DesignConstants.SURFACE_COLOR);
            return panel;
        }
        @Override public Object getCellEditorValue() { return ""; }
        @Override public boolean shouldSelectCell(EventObject e) { return false; }
        void editRow() {
            int index = (currentPage - 1) * rowsPerPage + row;
            if (index >= 0 && index < data.size()) {
                InventoryPerangkat p = data.get(index);
                new FormInventoryPerangkat((Frame) SwingUtilities.getWindowAncestor(DataInventoryPerangkatPanel.this), p, data, () -> { loadDataFromDB(); refreshTable(); });
            }
        }
        void deleteRow() {
            int index = (currentPage - 1) * rowsPerPage + row;
            if (index >= 0 && index < data.size()) {
                InventoryPerangkat p = data.get(index);
                if (JOptionPane.showConfirmDialog(DataInventoryPerangkatPanel.this,
                    "Apakah Anda yakin ingin menghapus perangkat \"" + p.getNama() + "\"?\nTindakan ini tidak dapat dibatalkan.",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                    try {
                        Connection conn = Koneksi.getConnection();
                        PreparedStatement ps = conn.prepareStatement("UPDATE data_barang SET is_delete = 1 WHERE id = ?");
                        ps.setInt(1, p.getId());
                        ps.executeUpdate();
                        ps.close();
                    } catch (SQLException e) {
                        JOptionPane.showMessageDialog(DataInventoryPerangkatPanel.this,
                            "Gagal menghapus: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                    }
                    loadDataFromDB();
                    refreshTable();
                }
            }
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        tableCard = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        spTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        paginationPanel = new javax.swing.JPanel();
        lblPageInfo = new javax.swing.JLabel();
        btnFirst = new javax.swing.JButton();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();
        btnLast = new javax.swing.JButton();

        setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        lblTitle.setText("Data Inventory Perangkat");

        lblSubtitle.setText("Kelola data inventory perangkat jaringan.");

        btnAdd.setText("+ Tambah Perangkat");

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle)
                    .addComponent(lblSubtitle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 364, Short.MAX_VALUE)
                .addComponent(btnAdd))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(headerPanelLayout.createSequentialGroup()
                        .addComponent(lblTitle)
                        .addGap(0, 0, 0)
                        .addComponent(lblSubtitle))
                    .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        tableCard.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        tableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));

        spTable.setBorder(null);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Nama", "Jenis", "Merk", "Stok", "Harga", "Aksi"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spTable.setViewportView(table);
        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setMaxWidth(60);
            table.getColumnModel().getColumn(4).setMaxWidth(80);
            table.getColumnModel().getColumn(6).setMinWidth(100);
            table.getColumnModel().getColumn(6).setPreferredWidth(110);
            table.getColumnModel().getColumn(6).setMaxWidth(120);
        }

        paginationPanel.setOpaque(false);

        lblPageInfo.setText("Page Info");

        btnFirst.setText("\u276A");

        btnPrev.setText("\u25C0");

        btnNext.setText("\u25B6");

        btnLast.setText("\u276B");

        javax.swing.GroupLayout paginationPanelLayout = new javax.swing.GroupLayout(paginationPanel);
        paginationPanel.setLayout(paginationPanelLayout);
        paginationPanelLayout.setHorizontalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paginationPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPageInfo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnFirst)
                .addGap(4, 4, 4)
                .addComponent(btnPrev)
                .addGap(4, 4, 4)
                .addComponent(btnNext)
                .addGap(4, 4, 4)
                .addComponent(btnLast)
                .addContainerGap())
        );
        paginationPanelLayout.setVerticalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paginationPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPageInfo)
                    .addComponent(btnFirst)
                    .addComponent(btnPrev)
                    .addComponent(btnNext)
                    .addComponent(btnLast))
                .addGap(4, 4, 4))
        );

        javax.swing.GroupLayout tableCardLayout = new javax.swing.GroupLayout(tableCard);
        tableCard.setLayout(tableCardLayout);
        tableCardLayout.setHorizontalGroup(
            tableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(spTable)
            .addComponent(paginationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        tableCardLayout.setVerticalGroup(
            tableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tableCardLayout.createSequentialGroup()
                .addComponent(spTable, javax.swing.GroupLayout.DEFAULT_SIZE, 346, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(paginationPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(tableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(tableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnFirst;
    private javax.swing.JButton btnLast;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblPageInfo;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel paginationPanel;
    private javax.swing.JScrollPane spTable;
    private javax.swing.JTable table;
    private isp.operating.system.RoundedPanel tableCard;
    // End of variables declaration//GEN-END:variables
}
