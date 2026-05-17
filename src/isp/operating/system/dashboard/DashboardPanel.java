package isp.operating.system.dashboard;

import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DashboardPanel extends JPanel {
    private static final Color ROW_EVEN = new Color(249, 250, 251);
    private static final Color ROW_ODD = Color.WHITE;
    private static final Color CARD_SOFT_BLUE = new Color(239, 246, 255);
    private static final Color CARD_SOFT_RED = new Color(254, 242, 242);
    private static final Color CARD_SOFT_GREEN = new Color(240, 253, 244);
    private static final Color CARD_SOFT_PURPLE = new Color(245, 243, 255);

    public DashboardPanel() {
        initComponents();
        initPage();
    }

    private void initPage() {
        showTodayDate();
        setupStatCards();
        setupSectionPanels();
        setupActivityTable();

        if (!java.beans.Beans.isDesignTime()) {
            loadDashboardData();
        }
    }

    private void showTodayDate() {
        String today = new SimpleDateFormat("EEEE, dd MMMM yyyy", new java.util.Locale("id", "ID")).format(new Date());
        lblDate.setText(today);
    }

    private void loadDashboardData() {
        loadStatCards();
        loadLowStockItems();
        loadTechPerformanceItems();
        loadRecentActivity();
    }

    private void setupStatCards() {
        cardPelanggan.showCard("\uD83D\uDC65", "Pelanggan Aktif", "...", new Color(139, 92, 246), CARD_SOFT_PURPLE);
        cardTeknisi.showCard("\uD83D\uDD27", "Teknisi", "...", new Color(59, 130, 246), CARD_SOFT_BLUE);
        cardGangguanStat.showCard("\u26A0\uFE0F", "Gangguan Open", "...", new Color(220, 38, 38), CARD_SOFT_RED);
        cardPendapatan.showCard("\uD83D\uDCB0", "Pendapatan Bulan Ini", "...", new Color(22, 163, 74), CARD_SOFT_GREEN);
    }

    private void setupSectionPanels() {
        pnlLowStock.setPreferredSize(new Dimension(0, 250));
        pnlTechPerformance.setPreferredSize(new Dimension(0, 250));
    }

    private void setupActivityTable() {
        JTableHeader header = tableActivity.getTableHeader();
        header.setFont(DesignConstants.FONT_SMALL);
        header.setBackground(Color.WHITE);
        header.setForeground(DesignConstants.TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 42));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        spActivity.setBorder(BorderFactory.createEmptyBorder());
        spActivity.getViewport().setBackground(Color.WHITE);

        tableActivity.setAutoCreateRowSorter(false);
        tableActivity.setFillsViewportHeight(true);
        tableActivity.setRowHeight(44);
        tableActivity.setShowHorizontalLines(false);
        tableActivity.setShowVerticalLines(false);
        tableActivity.setFocusable(false);
        tableActivity.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tableActivity.getColumnModel().getColumn(0).setPreferredWidth(130);
        tableActivity.getColumnModel().getColumn(1).setPreferredWidth(200);
        tableActivity.getColumnModel().getColumn(2).setPreferredWidth(340);
        tableActivity.getColumnModel().getColumn(3).setPreferredWidth(120);
        tableActivity.getColumnModel().getColumn(4).setPreferredWidth(130);

        tableActivity.getColumnModel().getColumn(0).setCellRenderer(new TypeRenderer());
        tableActivity.getColumnModel().getColumn(1).setCellRenderer(new BoldCell());
        tableActivity.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());

        DefaultTableCellRenderer normalLeft = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setBorder(new EmptyBorder(0, 8, 0, 8));
                l.setForeground(DesignConstants.TEXT_COLOR);
                l.setBackground(s ? DesignConstants.SELECTION_BG : (r % 2 == 0 ? ROW_EVEN : ROW_ODD));
                return l;
            }
        };
        tableActivity.getColumnModel().getColumn(2).setCellRenderer(normalLeft);
        tableActivity.getColumnModel().getColumn(3).setCellRenderer(normalLeft);
    }

    private void loadStatCards() {
        try (Connection conn = Koneksi.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM data_pelanggan WHERE status_pelanggan = 'Aktif' AND (is_delete IS NULL OR is_delete != 1)");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) cardPelanggan.setValueText(String.format("%,d", rs.getInt(1)));
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM data_teknisi WHERE (is_delete IS NULL OR is_delete = 0)");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) cardTeknisi.setValueText(String.format("%,d", rs.getInt(1)));
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM gangguan WHERE status_gangguan IN ('Open','On Process')");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) cardGangguanStat.setValueText(String.format("%,d", rs.getInt(1)));
            }
            
            long total = 0;
            // Revenue current month using BETWEEN for better performance
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(biaya_pemasangan),0) FROM installasi " +
                    "WHERE tanggal_pemasangan BETWEEN DATE_FORMAT(CURDATE() ,'%Y-%m-01') AND LAST_DAY(CURDATE())");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) total += rs.getLong(1);
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(total_bayar),0) FROM transaksi_penjualan " +
                    "WHERE tanggal_transaksi BETWEEN DATE_FORMAT(CURDATE() ,'%Y-%m-01') AND LAST_DAY(CURDATE())");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) total += rs.getLong(1);
            }
            cardPendapatan.setValueText("Rp " + String.format("%,d", total));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadLowStockItems() {
        pnlLowStock.removeAll();
        pnlLowStock.setLayout(new BoxLayout(pnlLowStock, BoxLayout.Y_AXIS));
        pnlLowStock.setBorder(new EmptyBorder(16, 20, 16, 20));
        pnlLowStock.add(createSectionHeaderPanel("Stok Menipis", "Perangkat yang perlu segera direstok.", DesignConstants.DANGER_COLOR));
        pnlLowStock.add(Box.createVerticalStrut(14));

        String sql = "SELECT nama, stock FROM data_barang WHERE stock < 5 AND (is_delete IS NULL OR is_delete = 0) ORDER BY stock ASC";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                DashboardStockItemPanel itemPanel = new DashboardStockItemPanel();
                itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
                itemPanel.showItem(rs.getString("nama"), rs.getInt("stock"));
                pnlLowStock.add(itemPanel);
                pnlLowStock.add(Box.createVerticalStrut(10));
            }
            
            if (!hasData) {
                pnlLowStock.add(createEmptyStatePanel("Semua stok aman", "Belum ada perangkat dengan stok kritis."));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        pnlLowStock.revalidate();
        pnlLowStock.repaint();
    }

    private void loadTechPerformanceItems() {
        pnlTechPerformance.removeAll();
        pnlTechPerformance.setLayout(new BoxLayout(pnlTechPerformance, BoxLayout.Y_AXIS));
        pnlTechPerformance.setBorder(new EmptyBorder(16, 20, 16, 20));
        pnlTechPerformance.add(createSectionHeaderPanel("Performa Teknisi", "Produktivitas teknisi pada bulan berjalan.", DesignConstants.PRIMARY_BLUE));
        pnlTechPerformance.add(Box.createVerticalStrut(14));

        String sql = "SELECT dt.nama, " +
                     "(SELECT COUNT(*) FROM installasi ins WHERE ins.id_teknisi = dt.id " +
                     " AND ins.tanggal_pemasangan BETWEEN DATE_FORMAT(CURDATE() ,'%Y-%m-01') AND LAST_DAY(CURDATE())) + " +
                     "(SELECT COUNT(*) FROM gangguan g WHERE g.id_teknisi = dt.id AND g.status_gangguan = 'Closed' " +
                     " AND g.tanggal_laporan BETWEEN DATE_FORMAT(CURDATE() ,'%Y-%m-01') AND LAST_DAY(CURDATE())) as total " +
                     "FROM data_teknisi dt WHERE (dt.is_delete IS NULL OR dt.is_delete = 0) " +
                     "ORDER BY total DESC LIMIT 5";
        
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            List<Object[]> techData = new ArrayList<>();
            int maxTotal = 0;
            
            while (rs.next()) {
                String name = rs.getString("nama");
                int total = rs.getInt("total");
                techData.add(new Object[]{name, total});
                if (total > maxTotal) maxTotal = total;
            }
            
            if (maxTotal == 0) maxTotal = 1; // Prevent div by zero

            for (Object[] data : techData) {
                DashboardTechItemPanel itemPanel = new DashboardTechItemPanel();
                itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
                itemPanel.showItem((String) data[0], (int) data[1], maxTotal);
                pnlTechPerformance.add(itemPanel);
                pnlTechPerformance.add(Box.createVerticalStrut(12));
            }
            
            if (techData.isEmpty()) {
                pnlTechPerformance.add(createEmptyStatePanel("Belum ada aktivitas teknisi", "Belum ditemukan instalasi atau penanganan gangguan bulan ini."));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        pnlTechPerformance.revalidate();
        pnlTechPerformance.repaint();
    }

    private void loadRecentActivity() {
        DefaultTableModel model = (DefaultTableModel) tableActivity.getModel();
        model.setRowCount(0);

        String sql = "(SELECT 'Instalasi' as tipe, dp.nama_pelanggan, dpi.nama as keterangan, " +
                     "ins.tanggal_pemasangan as tgl, 'Selesai' as status " +
                     "FROM installasi ins " +
                     "JOIN data_pelanggan dp ON ins.id_pelanggan = dp.id " +
                     "JOIN data_paket_internet dpi ON ins.id_paket = dpi.id " +
                     "WHERE dp.is_delete = 0 OR dp.is_delete IS NULL) " +
                     "UNION ALL " +
                     "(SELECT 'Gangguan' as tipe, dp.nama_pelanggan, g.keterangan, " +
                     "g.tanggal_laporan as tgl, g.status_gangguan as status " +
                     "FROM gangguan g " +
                     "JOIN data_pelanggan dp ON g.id_pelanggan = dp.id " +
                     "WHERE dp.is_delete = 0 OR dp.is_delete IS NULL) " +
                     "ORDER BY tgl DESC LIMIT 10";

        SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfOutput = new SimpleDateFormat("dd MMM yyyy");

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                String tgl = rs.getString("tgl");
                try {
                    tgl = sdfOutput.format(sdfInput.parse(tgl));
                } catch (Exception e) {}

                model.addRow(new Object[]{
                    rs.getString("tipe"),
                    rs.getString("nama_pelanggan"),
                    rs.getString("keterangan"),
                    tgl,
                    rs.getString("status")
                });
            }

            if (model.getRowCount() == 0) {
                tableActivity.setEnabled(false);
                tableActivity.setModel(new DefaultTableModel(
                        new Object[][]{{"Belum ada aktivitas", "-", "-", "-", "-"}},
                        new String[]{"Tipe", "Pelanggan", "Keterangan", "Tanggal", "Status"}
                ) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                });
                setupActivityTable();
            } else {
                tableActivity.setEnabled(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private DashboardSectionHeaderPanel createSectionHeaderPanel(String titleText, String subtitleText, Color accent) {
        DashboardSectionHeaderPanel headerPanel = new DashboardSectionHeaderPanel();
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.showHeader(titleText, subtitleText, accent);
        return headerPanel;
    }

    private DashboardEmptyStatePanel createEmptyStatePanel(String titleText, String subtitleText) {
        DashboardEmptyStatePanel emptyPanel = new DashboardEmptyStatePanel();
        emptyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        emptyPanel.showMessage(titleText, subtitleText);
        return emptyPanel;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblDate = new javax.swing.JLabel();
        cardPelanggan = new isp.operating.system.dashboard.DashboardStatCardPanel();
        cardTeknisi = new isp.operating.system.dashboard.DashboardStatCardPanel();
        cardGangguanStat = new isp.operating.system.dashboard.DashboardStatCardPanel();
        cardPendapatan = new isp.operating.system.dashboard.DashboardStatCardPanel();
        pnlLowStock = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        pnlTechPerformance = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        cardActivity = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblActivityTitle = new javax.swing.JLabel();
        lblActivitySubtitle = new javax.swing.JLabel();
        spActivity = new javax.swing.JScrollPane();
        tableActivity = new javax.swing.JTable();

        setBackground(DesignConstants.BACKGROUND_COLOR);
        setBorder(new javax.swing.border.EmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        lblTitle.setFont(DesignConstants.FONT_TITLE);
        lblTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblTitle.setText("Dashboard");

        lblSubtitle.setFont(DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblSubtitle.setText("Ringkasan operasional Internet Service Provider.");

        lblDate.setText("Sabtu, 09 Mei 2026");

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle)
                    .addComponent(lblSubtitle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblDate))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addComponent(lblTitle)
                .addGap(4, 4, 4)
                .addComponent(lblSubtitle)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDate)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlLowStock.setBackground(DesignConstants.SURFACE_COLOR);

        javax.swing.GroupLayout pnlLowStockLayout = new javax.swing.GroupLayout(pnlLowStock);
        pnlLowStock.setLayout(pnlLowStockLayout);
        pnlLowStockLayout.setHorizontalGroup(
            pnlLowStockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnlLowStockLayout.setVerticalGroup(
            pnlLowStockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 200, Short.MAX_VALUE)
        );

        pnlTechPerformance.setBackground(DesignConstants.SURFACE_COLOR);

        javax.swing.GroupLayout pnlTechPerformanceLayout = new javax.swing.GroupLayout(pnlTechPerformance);
        pnlTechPerformance.setLayout(pnlTechPerformanceLayout);
        pnlTechPerformanceLayout.setHorizontalGroup(
            pnlTechPerformanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnlTechPerformanceLayout.setVerticalGroup(
            pnlTechPerformanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 200, Short.MAX_VALUE)
        );

        cardActivity.setBackground(DesignConstants.SURFACE_COLOR);

        lblActivityTitle.setFont(DesignConstants.FONT_HEADER);
        lblActivityTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblActivityTitle.setText("Aktivitas Terbaru");

        lblActivitySubtitle.setFont(DesignConstants.FONT_SMALL);
        lblActivitySubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblActivitySubtitle.setText("Instalasi dan gangguan terbaru dalam satu tampilan.");

        tableActivity.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"Tipe", "Pelanggan", "Keterangan", "Tanggal", "Status"}
        ));
        spActivity.setViewportView(tableActivity);

        javax.swing.GroupLayout cardActivityLayout = new javax.swing.GroupLayout(cardActivity);
        cardActivity.setLayout(cardActivityLayout);
        cardActivityLayout.setHorizontalGroup(
            cardActivityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardActivityLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(cardActivityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblActivityTitle)
                    .addComponent(lblActivitySubtitle)
                    .addComponent(spActivity))
                .addGap(20, 20, 20))
        );
        cardActivityLayout.setVerticalGroup(
            cardActivityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardActivityLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblActivityTitle)
                .addGap(4, 4, 4)
                .addComponent(lblActivitySubtitle)
                .addGap(12, 12, 12)
                .addComponent(spActivity, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(cardPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(cardTeknisi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(cardGangguanStat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(cardPendapatan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlLowStock, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(pnlTechPerformance, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(cardActivity, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cardPendapatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cardGangguanStat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cardTeknisi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cardPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlLowStock, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTechPerformance, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24)
                .addComponent(cardActivity, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private isp.operating.system.RoundedPanel cardActivity;
    private isp.operating.system.dashboard.DashboardStatCardPanel cardGangguanStat;
    private isp.operating.system.dashboard.DashboardStatCardPanel cardPelanggan;
    private isp.operating.system.dashboard.DashboardStatCardPanel cardPendapatan;
    private isp.operating.system.dashboard.DashboardStatCardPanel cardTeknisi;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblActivityTitle;
    private javax.swing.JLabel lblActivitySubtitle;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private isp.operating.system.RoundedPanel pnlLowStock;
    private isp.operating.system.RoundedPanel pnlTechPerformance;
    private javax.swing.JScrollPane spActivity;
    private javax.swing.JTable tableActivity;
    // End of variables declaration//GEN-END:variables

    // Renderer tabel tetap di Java karena JTable tidak nyaman diatur penuh lewat GUI Builder.
    static class BoldCell extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setFont(new Font("SansSerif", Font.BOLD, 12));
            l.setBorder(new EmptyBorder(0, 8, 0, 8));
            l.setBackground(s ? new Color(238, 242, 255) : (r % 2 == 0 ? ROW_EVEN : ROW_ODD));
            return l;
        }
    }

    static class TypeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            String val = String.valueOf(v);
            if (val.equals("Instalasi")) {
                l.setText("\uD83C\uDFE0 Instalasi");
                l.setForeground(new Color(59, 130, 246));
            } else {
                l.setText("\uD83D\uDEE0\uFE0F Gangguan");
                l.setForeground(new Color(220, 38, 38));
            }
            l.setFont(new Font("SansSerif", Font.BOLD, 12));
            l.setBorder(new EmptyBorder(0, 12, 0, 8));
            l.setBackground(s ? new Color(238, 242, 255) : (r % 2 == 0 ? ROW_EVEN : ROW_ODD));
            return l;
        }
    }

    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
            JLabel l = new JLabel(String.valueOf(v));
            l.setFont(DesignConstants.FONT_SMALL);
            l.setOpaque(true);
            l.setBorder(new EmptyBorder(2, 10, 2, 10));

            String status = String.valueOf(v);
            if (status.equalsIgnoreCase("Selesai") || status.equalsIgnoreCase("Closed")) {
                l.setBackground(new Color(220, 252, 231));
                l.setForeground(new Color(22, 163, 74));
            } else if (status.equalsIgnoreCase("On Process")) {
                l.setBackground(new Color(254, 243, 199));
                l.setForeground(new Color(217, 119, 6));
            } else {
                l.setBackground(new Color(243, 244, 246));
                l.setForeground(DesignConstants.TEXT_MUTED);
            }

            p.setBackground(s ? new Color(238, 242, 255) : (r % 2 == 0 ? ROW_EVEN : ROW_ODD));
            p.add(l);
            return p;
        }
    }
}
