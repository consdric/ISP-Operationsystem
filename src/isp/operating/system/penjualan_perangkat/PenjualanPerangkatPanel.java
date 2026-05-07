package isp.operating.system.penjualan_perangkat;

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

public class PenjualanPerangkatPanel extends javax.swing.JPanel {
    final List<PenjualanPerangkat> data = new ArrayList<>();
    private DefaultTableModel tableModel;
    private int currentPage = 1;
    private final int rowsPerPage = 15;
    private JTextField fSearch;
    private String searchKeyword = "";

    public PenjualanPerangkatPanel() {
        loadDataFromDB();
        initComponents();
        myInit();
    }

    private void myInit() {
        titleLabel.setFont(DesignConstants.FONT_TITLE);
        titleLabel.setForeground(DesignConstants.TEXT_COLOR);

        subtitleLabel.setFont(DesignConstants.FONT_SUBTITLE);
        subtitleLabel.setForeground(DesignConstants.TEXT_MUTED);

        btnTambah.setFont(DesignConstants.FONT_BUTTON);
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setBackground(DesignConstants.PRIMARY_BLUE);
        btnTambah.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnTambah.setFocusPainted(false);
        btnTambah.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTambah.setOpaque(true);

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

        javax.swing.JPanel headerPanel = new javax.swing.JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new java.awt.BorderLayout(16, 0));

        javax.swing.JPanel leftHeader = new javax.swing.JPanel();
        leftHeader.setLayout(new javax.swing.BoxLayout(leftHeader, javax.swing.BoxLayout.Y_AXIS));
        leftHeader.setOpaque(false);
        leftHeader.add(titleLabel);
        leftHeader.add(javax.swing.Box.createVerticalStrut(2));
        leftHeader.add(subtitleLabel);

        javax.swing.JPanel rightHeader = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(fSearch);
        rightHeader.add(btnTambah);

        headerPanel.add(leftHeader, java.awt.BorderLayout.CENTER);
        headerPanel.add(rightHeader, java.awt.BorderLayout.EAST);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(cardTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(cardTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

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
        table.getColumnModel().getColumn(3).setCellRenderer(new MonoRenderer());

        TableColumn actionCol = table.getColumnModel().getColumn(4);
        actionCol.setCellRenderer(new ActionRenderer());
        actionCol.setCellEditor(new ActionEditor());

        jScrollPane1.getViewport().setBackground(DesignConstants.SURFACE_COLOR);

        lblPageInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPageInfo.setForeground(DesignConstants.TEXT_MUTED);

        setupPagBtn(btnFirst);
        setupPagBtn(btnPrev);
        setupPagBtn(btnNext);
        setupPagBtn(btnLast);

        refreshTable();
    }

    private void setupPagBtn(JButton btn) {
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

    private String formatAngka(double val) {
        return String.format("%,.0f", val).replace(",", ".");
    }

    private void loadDataFromDB() {
        data.clear();
        try {
            Connection conn = Koneksi.getConnection();
            String sql = "SELECT tp.id, tp.id_pelanggan, dp.nama_pelanggan, " +
                         "DATE_FORMAT(tp.tanggal_transaksi, '%d/%m/%Y') as tgl, " +
                         "tp.total_bayar " +
                         "FROM transaksi_penjualan tp " +
                         "JOIN data_pelanggan dp ON tp.id_pelanggan = dp.id";
            if (!searchKeyword.isEmpty()) {
                sql += " WHERE dp.nama_pelanggan LIKE ?";
            }
            sql += " ORDER BY tp.id DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            if (!searchKeyword.isEmpty()) {
                ps.setString(1, "%" + searchKeyword + "%");
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                PenjualanPerangkat p = new PenjualanPerangkat();
                p.setId(rs.getInt("id"));
                p.setIdPelanggan(rs.getInt("id_pelanggan"));
                p.setNamaPelanggan(rs.getString("nama_pelanggan"));
                p.setTanggalTransaksi(rs.getString("tgl"));
                double total = rs.getDouble("total_bayar");
                p.setTotalBayar("Rp " + formatAngka(total));
                loadDetails(conn, p);
                data.add(p);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data penjualan:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDetails(Connection conn, PenjualanPerangkat p) throws SQLException {
        String sql = "SELECT det.id, det.id_barang, db.nama, db.jenis, db.merk, " +
                     "det.jumlah_beli, det.harga_satuan, det.subtotal " +
                     "FROM detail_penjualan det " +
                     "JOIN data_barang db ON det.id_barang = db.id " +
                     "WHERE det.id_transaksi = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, p.getId());
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            DetailPenjualan d = new DetailPenjualan();
            d.setId(rs.getInt("id"));
            d.setIdBarang(rs.getInt("id_barang"));
            d.setNamaBarang(rs.getString("nama"));
            d.setJenis(rs.getString("jenis"));
            d.setMerk(rs.getString("merk"));
            d.setJumlah(rs.getInt("jumlah_beli"));
            d.setHargaSatuan("Rp " + formatAngka(rs.getDouble("harga_satuan")));
            d.setSubtotal("Rp " + formatAngka(rs.getDouble("subtotal")));
            p.getDetails().add(d);
        }

        rs.close();
        ps.close();
    }

    private int getTotalPages() {
        return Math.max(1, (int) Math.ceil((double) data.size() / rowsPerPage));
    }

    void refreshTable() {
        tableModel.setRowCount(0);
        int start = (currentPage - 1) * rowsPerPage;
        int end = Math.min(start + rowsPerPage, data.size());
        for (int i = start; i < end; i++) {
            PenjualanPerangkat p = data.get(i);
            tableModel.addRow(new Object[]{i + 1, p.getNamaPelanggan(), p.getTanggalTransaksi(), p.getTotalBayar(), ""});
        }
        lblPageInfo.setText("Menampilkan " + (data.isEmpty() ? 0 : start + 1) + "-" + end + " dari " + data.size() + " data  |  Halaman " + currentPage + " / " + getTotalPages());
    }

    private void showDetailDialog(PenjualanPerangkat p) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Detail Transaksi #" + p.getId(), true);
        dlg.setLayout(new BorderLayout(0, 0));
        dlg.setSize(680, 420);
        dlg.setLocationRelativeTo(this);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(DesignConstants.SURFACE_COLOR);
        top.setBorder(new EmptyBorder(20, 24, 12, 24));

        JLabel lblTitle = new JLabel("Detail Transaksi #" + p.getId());
        lblTitle.setFont(DesignConstants.FONT_TITLE);
        lblTitle.setForeground(DesignConstants.TEXT_COLOR);
        top.add(lblTitle, BorderLayout.NORTH);

        JPanel info = new JPanel(new GridLayout(1, 3, 24, 0));
        info.setBackground(DesignConstants.SURFACE_COLOR);
        info.add(infoLabel("Pelanggan", p.getNamaPelanggan()));
        info.add(infoLabel("Tanggal", p.getTanggalTransaksi()));
        info.add(infoLabel("Total", p.getTotalBayar()));
        top.add(info, BorderLayout.CENTER);

        dlg.add(top, BorderLayout.NORTH);

        String[] cols = {"No", "Nama Barang", "Jumlah", "Harga Satuan", "Subtotal"};
        DefaultTableModel dm = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        dm.setColumnIdentifiers(cols);
        int no = 1;
        for (DetailPenjualan d : p.getDetails()) {
            dm.addRow(new Object[]{no++, d.getNamaBarang(), d.getJumlah(), d.getHargaSatuan(), d.getSubtotal()});
        }

        JTable dt = new JTable(dm);
        dt.setRowHeight(40);
        dt.setIntercellSpacing(new Dimension(0, 1));
        dt.setShowHorizontalLines(true);
        dt.setShowVerticalLines(false);
        dt.setGridColor(new Color(243, 244, 246));
        dt.setFont(new Font("SansSerif", Font.PLAIN, 13));
        dt.setForeground(DesignConstants.TEXT_COLOR);
        dt.setBackground(DesignConstants.SURFACE_COLOR);
        dt.setSelectionBackground(new Color(238, 242, 255));

        JTableHeader dh = dt.getTableHeader();
        dh.setFont(new Font("SansSerif", Font.BOLD, 12));
        dh.setBackground(new Color(249, 250, 251));
        dh.setForeground(new Color(100, 116, 139));
        dh.setPreferredSize(new Dimension(100, 38));

        dt.getColumnModel().getColumn(0).setPreferredWidth(40);
        dt.getColumnModel().getColumn(0).setMaxWidth(50);
        dt.getColumnModel().getColumn(0).setCellRenderer(new DetailCenterRenderer());
        dt.getColumnModel().getColumn(1).setCellRenderer(new DetailBoldRenderer());
        dt.getColumnModel().getColumn(2).setPreferredWidth(60);
        dt.getColumnModel().getColumn(2).setMaxWidth(80);
        dt.getColumnModel().getColumn(2).setCellRenderer(new DetailCenterRenderer());
        dt.getColumnModel().getColumn(3).setCellRenderer(new DetailMonoRenderer());
        dt.getColumnModel().getColumn(4).setCellRenderer(new DetailMonoRenderer());

        JScrollPane sp = new JScrollPane(dt);
        sp.setBorder(null);
        sp.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
        dlg.add(sp, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(DesignConstants.SURFACE_COLOR);
        bottom.setBorder(new EmptyBorder(12, 24, 16, 24));
        JButton btnClose = new JButton("Tutup");
        btnClose.setFont(DesignConstants.FONT_BUTTON);
        btnClose.setForeground(DesignConstants.TEXT_COLOR);
        btnClose.setBackground(new Color(243, 244, 246));
        btnClose.setBorder(new EmptyBorder(8, 20, 8, 20));
        btnClose.setFocusPainted(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.setOpaque(true);
        btnClose.addActionListener(e -> dlg.dispose());
        bottom.add(btnClose);
        dlg.add(bottom, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    private JPanel infoLabel(String label, String value) {
        JPanel w = new JPanel(new BorderLayout(0, 2));
        w.setBackground(DesignConstants.SURFACE_COLOR);
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(DesignConstants.TEXT_MUTED);
        JLabel v = new JLabel(value);
        v.setFont(new Font("SansSerif", Font.BOLD, 13));
        v.setForeground(DesignConstants.TEXT_COLOR);
        w.add(l, BorderLayout.NORTH);
        w.add(v, BorderLayout.CENTER);
        return w;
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

    static class DetailCenterRenderer extends DefaultTableCellRenderer {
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

    static class DetailBoldRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setFont(new Font("SansSerif", Font.BOLD, 12));
            l.setForeground(DesignConstants.TEXT_COLOR);
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }

    static class DetailMonoRenderer extends DefaultTableCellRenderer {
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
            btns.add(makeBtn("\uD83D\uDCCB", new Color(240, 253, 244), new Color(22, 163, 74)));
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
            JButton btnDetail = makeBtn("\uD83D\uDCCB", new Color(240, 253, 244), new Color(22, 163, 74));
            JButton btnEdit = makeBtn("\u270F\uFE0F", new Color(219, 234, 254), new Color(37, 99, 235));
            JButton btnHapus = makeBtn("\uD83D\uDDD1\uFE0F", new Color(254, 226, 226), DesignConstants.DANGER_COLOR);
            btnDetail.addActionListener(e -> { fireEditingStopped(); detailRow(); });
            btnEdit.addActionListener(e -> { fireEditingStopped(); editRow(); });
            btnHapus.addActionListener(e -> { fireEditingStopped(); deleteRow(); });
            btns.add(btnDetail);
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
        void detailRow() {
            int index = (currentPage - 1) * rowsPerPage + row;
            if (index >= 0 && index < data.size()) {
                PenjualanPerangkat p = data.get(index);
                showDetailDialog(p);
            }
        }
        void editRow() {
            int index = (currentPage - 1) * rowsPerPage + row;
            if (index >= 0 && index < data.size()) {
                PenjualanPerangkat p = data.get(index);
                new FormPenjualanPerangkat((Frame) SwingUtilities.getWindowAncestor(PenjualanPerangkatPanel.this), p, data, () -> {
                    loadDataFromDB();
                    refreshTable();
                });
            }
        }
        void deleteRow() {
            int index = (currentPage - 1) * rowsPerPage + row;
            if (index >= 0 && index < data.size()) {
                PenjualanPerangkat p = data.get(index);
                if (JOptionPane.showConfirmDialog(PenjualanPerangkatPanel.this,
                    "Apakah Anda yakin ingin menghapus penjualan untuk pelanggan \"" + p.getNamaPelanggan() + "\"?\nTindakan ini tidak dapat dibatalkan.",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                    try {
                        Connection conn = Koneksi.getConnection();

                        PreparedStatement ps1 = conn.prepareStatement("DELETE FROM detail_penjualan WHERE id_transaksi = ?");
                        ps1.setInt(1, p.getId());
                        ps1.executeUpdate();
                        ps1.close();

                        PreparedStatement ps2 = conn.prepareStatement("DELETE FROM transaksi_penjualan WHERE id = ?");
                        ps2.setInt(1, p.getId());
                        ps2.executeUpdate();
                        ps2.close();
                    } catch (SQLException e) {
                        JOptionPane.showMessageDialog(PenjualanPerangkatPanel.this,
                            "Gagal menghapus: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                    }
                    loadDataFromDB();
                    refreshTable();
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        btnTambah = new javax.swing.JButton();
        cardTable = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        lblPageInfo = new javax.swing.JLabel();
        btnFirst = new javax.swing.JButton();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();
        btnLast = new javax.swing.JButton();

        setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));

        titleLabel.setText("Penjualan Perangkat");

        subtitleLabel.setText("Kelola data transaksi penjualan perangkat.");

        btnTambah.setText("+ Tambah Penjualan");
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        cardTable.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        cardTable.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));

        jScrollPane1.setBorder(null);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Pelanggan", "Tanggal Transaksi", "Total Bayar", "Aksi"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(table);
        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setPreferredWidth(50);
            table.getColumnModel().getColumn(0).setMaxWidth(60);
            table.getColumnModel().getColumn(4).setMinWidth(140);
            table.getColumnModel().getColumn(4).setPreferredWidth(160);
            table.getColumnModel().getColumn(4).setMaxWidth(170);
        }

        lblPageInfo.setText("Menampilkan 1-15 dari 25 data | Halaman 1 / 2");

        btnFirst.setText("\u276A");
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

        btnLast.setText("\u276B");
        btnLast.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLastActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout cardTableLayout = new javax.swing.GroupLayout(cardTable);
        cardTable.setLayout(cardTableLayout);
        cardTableLayout.setHorizontalGroup(
            cardTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 336, Short.MAX_VALUE)
            .addGroup(cardTableLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblPageInfo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnFirst)
                .addGap(4, 4, 4)
                .addComponent(btnPrev)
                .addGap(4, 4, 4)
                .addComponent(btnNext)
                .addGap(4, 4, 4)
                .addComponent(btnLast)
                .addGap(8, 8, 8))
        );
        cardTableLayout.setVerticalGroup(
            cardTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTableLayout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addGroup(cardTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPageInfo)
                    .addComponent(btnFirst)
                    .addComponent(btnPrev)
                    .addComponent(btnNext)
                    .addComponent(btnLast))
                .addGap(4, 4, 4))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(titleLabel)
                            .addComponent(subtitleLabel))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnTambah))
                    .addComponent(cardTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(titleLabel)
                        .addGap(4, 4, 4)
                        .addComponent(subtitleLabel))
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addComponent(cardTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        new FormPenjualanPerangkat((Frame) SwingUtilities.getWindowAncestor(this), null, data, () -> {
            loadDataFromDB();
            refreshTable();
        });
    }//GEN-LAST:event_btnTambahActionPerformed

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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnFirst;
    private javax.swing.JButton btnLast;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private javax.swing.JButton btnTambah;
    private isp.operating.system.RoundedPanel cardTable;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblPageInfo;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JTable table;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
