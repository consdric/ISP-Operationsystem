package isp.operating.system.instalasi;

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
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.EventObject;
import java.util.List;
import java.util.Locale;

public class InstalasiPanel extends JPanel {
    final List<Instalasi> data = new ArrayList<>();
    private DefaultTableModel tableModel;
    private int currentPage = 1;
    private final int rowsPerPage = 15;
    private JTextField fSearch;
    private String searchKeyword = "";

    private static final DecimalFormat RP_FORMAT = new DecimalFormat("#,###", new DecimalFormatSymbols(new Locale("id", "ID")));

    public InstalasiPanel() {
        loadDataFromDB();
        initComponents();
        myInit();
    }

    private void myInit() {
        setBackground(DesignConstants.BACKGROUND_COLOR);
        setBorder(new EmptyBorder(24, 32, 24, 32));
        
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

        cardPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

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
        table.getColumnModel().getColumn(4).setCellRenderer(new MutedRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new MonoRenderer());

        TableColumn actionCol = table.getColumnModel().getColumn(6);
        actionCol.setCellRenderer(new ActionRenderer());
        actionCol.setCellEditor(new ActionEditor());

        jScrollPane1.getViewport().setBackground(DesignConstants.SURFACE_COLOR);

        lblPageInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPageInfo.setForeground(DesignConstants.TEXT_MUTED);

        stylePagBtn(btnFirst);
        stylePagBtn(btnPrev);
        stylePagBtn(btnNext);
        stylePagBtn(btnLast);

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

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        cardPanel = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        paginationPanel = new javax.swing.JPanel();
        lblPageInfo = new javax.swing.JLabel();
        btnFirst = new javax.swing.JButton();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();
        btnLast = new javax.swing.JButton();

        headerPanel.setOpaque(false);

        lblTitle.setText("Instalasi");

        lblSubtitle.setText("Kelola data instalasi dan pemasangan jaringan.");

        btnAdd.setText("+ Tambah Instalasi");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle)
                    .addComponent(lblSubtitle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnAdd))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addComponent(lblTitle)
                .addGap(0, 0, 0)
                .addComponent(lblSubtitle)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        cardPanel.setBackground(new java.awt.Color(255, 255, 255));

        jScrollPane1.setBorder(null);

        table.setModel(new javax.swing.table.DefaultTableModel(new Object [][] {}, new String [] { "No", "Pelanggan", "Paket", "Teknisi", "Tgl Pemasangan", "Biaya", "Aksi" }));
        jScrollPane1.setViewportView(table);
        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setMinWidth(50);
            table.getColumnModel().getColumn(0).setPreferredWidth(50);
            table.getColumnModel().getColumn(0).setMaxWidth(60);
            table.getColumnModel().getColumn(6).setMinWidth(100);
            table.getColumnModel().getColumn(6).setPreferredWidth(110);
            table.getColumnModel().getColumn(6).setMaxWidth(120);
        }

        paginationPanel.setOpaque(false);

        lblPageInfo.setText("Menampilkan 1-15 dari 24 data  |  Halaman 1 / 2");

        btnFirst.setText("\u27EA");
        btnFirst.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFirstActionPerformed(evt);
            }
        });

        btnPrev.setText("\u25C0");
        btnPrev.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrevActionPerformed(evt);
            }
        });

        btnNext.setText("\u25B6");
        btnNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNextActionPerformed(evt);
            }
        });

        btnLast.setText("\u27EB");
        btnLast.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLastActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout paginationPanelLayout = new javax.swing.GroupLayout(paginationPanel);
        paginationPanel.setLayout(paginationPanelLayout);
        paginationPanelLayout.setHorizontalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paginationPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPageInfo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnFirst)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPrev)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNext)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLast)
                .addContainerGap())
        );
        paginationPanelLayout.setVerticalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, paginationPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPageInfo)
                    .addComponent(btnFirst)
                    .addComponent(btnPrev)
                    .addComponent(btnNext)
                    .addComponent(btnLast))
                .addContainerGap())
        );

        javax.swing.GroupLayout cardPanelLayout = new javax.swing.GroupLayout(cardPanel);
        cardPanel.setLayout(cardPanelLayout);
        cardPanelLayout.setHorizontalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
            .addComponent(paginationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(paginationPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        new FormInstalasi((Frame) SwingUtilities.getWindowAncestor(this), null, data, () -> { loadDataFromDB(); refreshTable(); });
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnFirstActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFirstActionPerformed
        currentPage = 1; refreshTable();
    }//GEN-LAST:event_btnFirstActionPerformed

    private void btnPrevActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevActionPerformed
        if (currentPage > 1) { currentPage--; refreshTable(); }
    }//GEN-LAST:event_btnPrevActionPerformed

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextActionPerformed
        if (currentPage < getTotalPages()) { currentPage++; refreshTable(); }
    }//GEN-LAST:event_btnNextActionPerformed

    private void btnLastActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLastActionPerformed
        currentPage = getTotalPages(); refreshTable();
    }//GEN-LAST:event_btnLastActionPerformed

    private void loadDataFromDB() {
        data.clear();
        try {
            Connection conn = Koneksi.getConnection();
            String sql = "SELECT ins.id, ins.id_pelanggan, dp.nama_pelanggan, " +
                "ins.id_paket, dpi.nama as nama_paket, " +
                "ins.id_teknisi, dt.nama as nama_teknisi, " +
                "DATE_FORMAT(ins.tanggal_pemasangan, '%d/%m/%Y') as tgl, " +
                "ins.biaya_pemasangan, ins.keterangan " +
                "FROM installasi ins " +
                "JOIN data_pelanggan dp ON ins.id_pelanggan = dp.id " +
                "JOIN data_paket_internet dpi ON ins.id_paket = dpi.id " +
                "JOIN data_teknisi dt ON ins.id_teknisi = dt.id";
            if (!searchKeyword.isEmpty()) {
                sql += " WHERE (dp.nama_pelanggan LIKE ? OR dpi.nama LIKE ? OR dt.nama LIKE ?)";
            }
            sql += " ORDER BY ins.id DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            if (!searchKeyword.isEmpty()) {
                String like = "%" + searchKeyword + "%";
                ps.setString(1, like); ps.setString(2, like); ps.setString(3, like);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Instalasi ins = new Instalasi();
                ins.setId(rs.getInt("id"));
                ins.setIdPelanggan(rs.getInt("id_pelanggan"));
                ins.setNamaPelanggan(rs.getString("nama_pelanggan"));
                ins.setIdPaket(rs.getInt("id_paket"));
                ins.setNamaPaket(rs.getString("nama_paket"));
                ins.setIdTeknisi(rs.getInt("id_teknisi"));
                ins.setNamaTeknisi(rs.getString("nama_teknisi"));
                ins.setTanggalPemasangan(rs.getString("tgl"));
                ins.setBiayaPemasangan(rs.getString("biaya_pemasangan"));
                ins.setKeterangan(rs.getString("keterangan"));
                data.add(ins);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data instalasi:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getTotalPages() {
        return Math.max(1, (int) Math.ceil((double) data.size() / rowsPerPage));
    }

    static String formatRp(String val) {
        try {
            return "Rp " + RP_FORMAT.format((long) Double.parseDouble(val));
        } catch (Exception e) {
            return val;
        }
    }

    void refreshTable() {
        tableModel.setRowCount(0);
        int start = (currentPage - 1) * rowsPerPage;
        int end = Math.min(start + rowsPerPage, data.size());
        for (int i = start; i < end; i++) {
            Instalasi ins = data.get(i);
            tableModel.addRow(new Object[]{i + 1, ins.getNamaPelanggan(), ins.getNamaPaket(), ins.getNamaTeknisi(), ins.getTanggalPemasangan(), ins.getBiayaPemasangan(), ""});
        }
        lblPageInfo.setText("Menampilkan " + (data.isEmpty() ? 0 : start + 1) + "-" + end + " dari " + data.size() + " data  |  Halaman " + currentPage + " / " + getTotalPages());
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
            l.setText(formatRp(v != null ? v.toString() : ""));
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
                Instalasi ins = data.get(index);
                new FormInstalasi((Frame) SwingUtilities.getWindowAncestor(InstalasiPanel.this), ins, data, () -> { loadDataFromDB(); refreshTable(); });
            }
        }
        void deleteRow() {
            int index = (currentPage - 1) * rowsPerPage + row;
            if (index >= 0 && index < data.size()) {
                Instalasi ins = data.get(index);
                if (JOptionPane.showConfirmDialog(InstalasiPanel.this,
                    "Apakah Anda yakin ingin menghapus instalasi untuk \"" + ins.getNamaPelanggan() + "\"?\nTindakan ini tidak dapat dibatalkan.",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                    try {
                        Connection conn = Koneksi.getConnection();
                        PreparedStatement ps = conn.prepareStatement("DELETE FROM installasi WHERE id = ?");
                        ps.setInt(1, ins.getId());
                        ps.executeUpdate();
                        ps.close();
                    } catch (SQLException e) {
                        JOptionPane.showMessageDialog(InstalasiPanel.this,
                            "Gagal menghapus: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                    }
                    loadDataFromDB();
                    refreshTable();
                }
            }
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnFirst;
    private javax.swing.JButton btnLast;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private isp.operating.system.RoundedPanel cardPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblPageInfo;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel paginationPanel;
    private javax.swing.JTable table;
    // End of variables declaration//GEN-END:variables
}
