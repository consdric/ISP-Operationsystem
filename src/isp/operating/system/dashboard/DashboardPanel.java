package isp.operating.system.dashboard;

import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;
import isp.operating.system.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DashboardPanel extends JPanel {

    private DefaultTableModel modelInstalasi;
    private DefaultTableModel modelGangguan;

    public DashboardPanel() {
        initComponents();
        myInit();
    }

    private void myInit() {
        headerPanel.setOpaque(false);
        headerPanel.removeAll();

        String today = new SimpleDateFormat("EEEE, dd MMMM yyyy", new java.util.Locale("id", "ID")).format(new Date());
        lblDate.setFont(DesignConstants.FONT_SMALL);
        lblDate.setForeground(DesignConstants.TEXT_MUTED);
        lblDate.setText(today);

        JPanel leftHeader = new JPanel();
        leftHeader.setLayout(new BoxLayout(leftHeader, BoxLayout.Y_AXIS));
        leftHeader.setOpaque(false);
        leftHeader.add(lblTitle);
        leftHeader.add(Box.createVerticalStrut(2));
        leftHeader.add(lblSubtitle);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(lblDate);

        headerPanel.setLayout(new BorderLayout(16, 0));
        headerPanel.add(leftHeader, BorderLayout.CENTER);
        headerPanel.add(rightHeader, BorderLayout.EAST);

        styleStatCard(cardPelanggan, lblIcon1, "\uD83D\uDC65", lblStatTitle1, "Pelanggan Aktif", lblStatVal1, new Color(139, 92, 246));
        styleStatCard(cardTeknisi, lblIcon2, "\uD83D\uDD27", lblStatTitle2, "Teknisi", lblStatVal2, new Color(59, 130, 246));
        styleStatCard(cardGangguanStat, lblIcon3, "\u26A0\uFE0F", lblStatTitle3, "Gangguan Open", lblStatVal3, new Color(220, 38, 38));
        styleStatCard(cardPendapatan, lblIcon4, "\uD83D\uDCB0", lblStatTitle4, "Pendapatan Bulan Ini", lblStatVal4, new Color(22, 163, 74));

        styleInstalasiTable();
        styleGangguanTable();

        if (!java.beans.Beans.isDesignTime()) {
            loadStats();
            loadLowStock();
            loadTechPerformance();
            loadRecentActivity();
            loadRecentInstalasi();
            loadRecentGangguan();
        }
    }

    private void styleStatCard(RoundedPanel card, JLabel icon, String emoji, JLabel title, String text, JLabel val, Color accent) {
        card.setBackground(DesignConstants.SURFACE_COLOR);
        card.setMaximumSize(new Dimension(260, 130));

        icon.setText(emoji);
        icon.setFont(new Font("SansSerif", Font.PLAIN, 24));
        icon.setOpaque(true);
        icon.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 20));
        icon.setHorizontalAlignment(SwingConstants.CENTER);
        icon.setPreferredSize(new Dimension(40, 40));
        icon.setMaximumSize(new Dimension(40, 40));
        icon.setMinimumSize(new Dimension(40, 40));

        title.setText(text);
        title.setFont(DesignConstants.FONT_SMALL);
        title.setForeground(DesignConstants.TEXT_MUTED);

        val.setText("...");
        val.setFont(new Font("SansSerif", Font.BOLD, 22));
        val.setForeground(DesignConstants.TEXT_COLOR);

        card.removeAll();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        top.add(icon);
        top.setMaximumSize(new Dimension(260, 44));

        JPanel mid = new JPanel();
        mid.setOpaque(false);
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.add(Box.createVerticalStrut(8));
        mid.add(title);
        mid.add(Box.createVerticalStrut(2));
        mid.add(val);

        card.add(Box.createVerticalStrut(16));
        card.add(top);
        card.add(mid);
        card.add(Box.createVerticalStrut(16));
    }

    private static final Color ROW_EVEN = new Color(249, 250, 251);
    private static final Color ROW_ODD = Color.WHITE;

    private void styleInstalasiTable() {
        tableInstalasi.setRowHeight(38);
        tableInstalasi.setShowHorizontalLines(true);
        tableInstalasi.setShowVerticalLines(false);
        tableInstalasi.setGridColor(new Color(243, 244, 246));
        tableInstalasi.setSelectionBackground(new Color(238, 242, 255));
        tableInstalasi.setSelectionForeground(DesignConstants.TEXT_COLOR);
        tableInstalasi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tableInstalasi.setForeground(DesignConstants.TEXT_COLOR);
        tableInstalasi.setIntercellSpacing(new Dimension(0, 0));
        tableInstalasi.setFillsViewportHeight(true);

        JTableHeader hdr = tableInstalasi.getTableHeader();
        hdr.setFont(new Font("SansSerif", Font.BOLD, 11));
        hdr.setBackground(new Color(249, 250, 251));
        hdr.setForeground(new Color(100, 116, 139));
        hdr.setPreferredSize(new Dimension(100, 34));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)));

        tableInstalasi.getColumnModel().getColumn(0).setPreferredWidth(35);
        tableInstalasi.getColumnModel().getColumn(0).setMaxWidth(40);
        tableInstalasi.getColumnModel().getColumn(1).setPreferredWidth(130);
        tableInstalasi.getColumnModel().getColumn(2).setPreferredWidth(100);
        tableInstalasi.getColumnModel().getColumn(3).setPreferredWidth(100);
        tableInstalasi.getColumnModel().getColumn(4).setPreferredWidth(90);
        tableInstalasi.getColumnModel().getColumn(5).setPreferredWidth(110);

        tableInstalasi.getColumnModel().getColumn(0).setCellRenderer(new CenterCell());
        tableInstalasi.getColumnModel().getColumn(1).setCellRenderer(new BoldCell());
        tableInstalasi.getColumnModel().getColumn(4).setCellRenderer(new CenterCell());
        tableInstalasi.getColumnModel().getColumn(5).setCellRenderer(new RightCell());

        modelInstalasi = (DefaultTableModel) tableInstalasi.getModel();

        spInstalasi.setBorder(null);
        spInstalasi.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
    }

    private void styleGangguanTable() {
        tableGangguan.setRowHeight(38);
        tableGangguan.setShowHorizontalLines(true);
        tableGangguan.setShowVerticalLines(false);
        tableGangguan.setGridColor(new Color(243, 244, 246));
        tableGangguan.setSelectionBackground(new Color(238, 242, 255));
        tableGangguan.setSelectionForeground(DesignConstants.TEXT_COLOR);
        tableGangguan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tableGangguan.setForeground(DesignConstants.TEXT_COLOR);
        tableGangguan.setIntercellSpacing(new Dimension(0, 0));
        tableGangguan.setFillsViewportHeight(true);

        JTableHeader hdr = tableGangguan.getTableHeader();
        hdr.setFont(new Font("SansSerif", Font.BOLD, 11));
        hdr.setBackground(new Color(249, 250, 251));
        hdr.setForeground(new Color(100, 116, 139));
        hdr.setPreferredSize(new Dimension(100, 34));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)));

        tableGangguan.getColumnModel().getColumn(0).setPreferredWidth(35);
        tableGangguan.getColumnModel().getColumn(0).setMaxWidth(40);
        tableGangguan.getColumnModel().getColumn(1).setPreferredWidth(120);
        tableGangguan.getColumnModel().getColumn(2).setPreferredWidth(100);
        tableGangguan.getColumnModel().getColumn(3).setPreferredWidth(150);
        tableGangguan.getColumnModel().getColumn(4).setPreferredWidth(90);
        tableGangguan.getColumnModel().getColumn(5).setPreferredWidth(85);

        tableGangguan.getColumnModel().getColumn(0).setCellRenderer(new CenterCell());
        tableGangguan.getColumnModel().getColumn(1).setCellRenderer(new BoldCell());
        tableGangguan.getColumnModel().getColumn(4).setCellRenderer(new CenterCell());
        tableGangguan.getColumnModel().getColumn(5).setCellRenderer(new CenterCell());

        modelGangguan = (DefaultTableModel) tableGangguan.getModel();

        spGangguan.setBorder(null);
        spGangguan.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
    }

    private void loadStats() {
        try (Connection conn = Koneksi.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM data_pelanggan WHERE status_pelanggan = 'Aktif' AND (is_delete IS NULL OR is_delete != 1)");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) lblStatVal1.setText(String.format("%,d", rs.getInt(1)));
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM data_teknisi WHERE (is_delete IS NULL OR is_delete = 0)");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) lblStatVal2.setText(String.format("%,d", rs.getInt(1)));
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM gangguan WHERE status_gangguan IN ('Open','On Process')");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) lblStatVal3.setText(String.format("%,d", rs.getInt(1)));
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
            lblStatVal4.setText("Rp " + String.format("%,d", total));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRecentInstalasi() {
        if (modelInstalasi == null) return;
        modelInstalasi.setRowCount(0);
        String sql = "SELECT dp.nama_pelanggan, dpi.nama AS paket, dt.nama AS teknisi, " +
                     "DATE_FORMAT(ins.tanggal_pemasangan, '%d/%m/%Y') AS tgl, ins.biaya_pemasangan " +
                     "FROM installasi ins " +
                     "JOIN data_pelanggan dp ON ins.id_pelanggan = dp.id " +
                     "JOIN data_paket_internet dpi ON ins.id_paket = dpi.id " +
                     "JOIN data_teknisi dt ON ins.id_teknisi = dt.id " +
                     "ORDER BY ins.id DESC LIMIT 5";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int i = 1;
            while (rs.next()) {
                modelInstalasi.addRow(new Object[]{i++,
                    rs.getString("nama_pelanggan"), rs.getString("paket"),
                    rs.getString("teknisi"), rs.getString("tgl"),
                    "Rp " + String.format("%,d", rs.getLong("biaya_pemasangan"))});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRecentGangguan() {
        if (modelGangguan == null) return;
        modelGangguan.setRowCount(0);
        String sql = "SELECT dp.nama_pelanggan, dt.nama AS teknisi, g.keterangan, " +
                     "DATE_FORMAT(g.tanggal_laporan, '%d/%m/%Y') AS tgl, g.status_gangguan " +
                     "FROM gangguan g " +
                     "JOIN data_pelanggan dp ON g.id_pelanggan = dp.id " +
                     "JOIN data_teknisi dt ON g.id_teknisi = dt.id " +
                     "ORDER BY g.id DESC LIMIT 5";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int i = 1;
            while (rs.next()) {
                modelGangguan.addRow(new Object[]{i++,
                    rs.getString("nama_pelanggan"), rs.getString("teknisi"),
                    rs.getString("keterangan"), rs.getString("tgl"),
                    rs.getString("status_gangguan")});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadLowStock() {
        // Implementation: Query data_barang where stock < 5
        String sql = "SELECT nama, stock FROM data_barang WHERE stock < 5 AND (is_delete IS NULL OR is_delete = 0)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // Task 3 will implement rendering
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTechPerformance() {
        // Implementation: Query technician completions for current month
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
            // Task 3 will implement rendering
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRecentActivity() {
        // Implementation: UNION ALL query for installations and trouble tickets
        String sql = "(SELECT 'Instalasi' as tipe, dp.nama_pelanggan, dpi.nama as keterangan, " +
                     "ins.tanggal_pemasangan as tgl, 'Selesai' as status " +
                     "FROM installasi ins " +
                     "JOIN data_pelanggan dp ON ins.id_pelanggan = dp.id " +
                     "JOIN data_paket_internet dpi ON ins.id_paket = dpi.id) " +
                     "UNION ALL " +
                     "(SELECT 'Gangguan' as tipe, dp.nama_pelanggan, g.keterangan, " +
                     "g.tanggal_laporan as tgl, g.status_gangguan as status " +
                     "FROM gangguan g " +
                     "JOIN data_pelanggan dp ON g.id_pelanggan = dp.id) " +
                     "ORDER BY tgl DESC LIMIT 10";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // Task 4 will implement rendering
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblDate = new javax.swing.JLabel();
        cardPelanggan = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblIcon1 = new javax.swing.JLabel();
        lblStatTitle1 = new javax.swing.JLabel();
        lblStatVal1 = new javax.swing.JLabel();
        cardTeknisi = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblIcon2 = new javax.swing.JLabel();
        lblStatTitle2 = new javax.swing.JLabel();
        lblStatVal2 = new javax.swing.JLabel();
        cardGangguanStat = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblIcon3 = new javax.swing.JLabel();
        lblStatTitle3 = new javax.swing.JLabel();
        lblStatVal3 = new javax.swing.JLabel();
        cardPendapatan = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblIcon4 = new javax.swing.JLabel();
        lblStatTitle4 = new javax.swing.JLabel();
        lblStatVal4 = new javax.swing.JLabel();
        cardInstalasi = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblInstalasiTitle = new javax.swing.JLabel();
        spInstalasi = new javax.swing.JScrollPane();
        tableInstalasi = new javax.swing.JTable();
        cardGangguan = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblGangguanTitle = new javax.swing.JLabel();
        spGangguan = new javax.swing.JScrollPane();
        tableGangguan = new javax.swing.JTable();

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

        cardPelanggan.setPreferredSize(new java.awt.Dimension(260, 130));

        javax.swing.GroupLayout cardPelangganLayout = new javax.swing.GroupLayout(cardPelanggan);
        cardPelanggan.setLayout(cardPelangganLayout);
        cardPelangganLayout.setHorizontalGroup(
            cardPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        cardPelangganLayout.setVerticalGroup(
            cardPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        cardTeknisi.setPreferredSize(new java.awt.Dimension(260, 130));

        javax.swing.GroupLayout cardTeknisiLayout = new javax.swing.GroupLayout(cardTeknisi);
        cardTeknisi.setLayout(cardTeknisiLayout);
        cardTeknisiLayout.setHorizontalGroup(
            cardTeknisiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        cardTeknisiLayout.setVerticalGroup(
            cardTeknisiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        cardGangguanStat.setPreferredSize(new java.awt.Dimension(260, 130));

        javax.swing.GroupLayout cardGangguanStatLayout = new javax.swing.GroupLayout(cardGangguanStat);
        cardGangguanStat.setLayout(cardGangguanStatLayout);
        cardGangguanStatLayout.setHorizontalGroup(
            cardGangguanStatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        cardGangguanStatLayout.setVerticalGroup(
            cardGangguanStatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        cardPendapatan.setPreferredSize(new java.awt.Dimension(260, 130));

        javax.swing.GroupLayout cardPendapatanLayout = new javax.swing.GroupLayout(cardPendapatan);
        cardPendapatan.setLayout(cardPendapatanLayout);
        cardPendapatanLayout.setHorizontalGroup(
            cardPendapatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        cardPendapatanLayout.setVerticalGroup(
            cardPendapatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        cardInstalasi.setBackground(DesignConstants.SURFACE_COLOR);

        lblInstalasiTitle.setFont(DesignConstants.FONT_HEADER);
        lblInstalasiTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblInstalasiTitle.setText("Instalasi Terbaru");

        tableInstalasi.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"No", "Pelanggan", "Paket", "Teknisi", "Tanggal", "Biaya"}
        ));
        spInstalasi.setViewportView(tableInstalasi);

        javax.swing.GroupLayout cardInstalasiLayout = new javax.swing.GroupLayout(cardInstalasi);
        cardInstalasi.setLayout(cardInstalasiLayout);
        cardInstalasiLayout.setHorizontalGroup(
            cardInstalasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardInstalasiLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(cardInstalasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblInstalasiTitle)
                    .addComponent(spInstalasi))
                .addGap(20, 20, 20))
        );
        cardInstalasiLayout.setVerticalGroup(
            cardInstalasiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardInstalasiLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblInstalasiTitle)
                .addGap(12, 12, 12)
                .addComponent(spInstalasi, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        cardGangguan.setBackground(DesignConstants.SURFACE_COLOR);

        lblGangguanTitle.setFont(DesignConstants.FONT_HEADER);
        lblGangguanTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblGangguanTitle.setText("Gangguan Terbaru");

        tableGangguan.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"No", "Pelanggan", "Teknisi", "Keterangan", "Tanggal", "Status"}
        ));
        spGangguan.setViewportView(tableGangguan);

        javax.swing.GroupLayout cardGangguanLayout = new javax.swing.GroupLayout(cardGangguan);
        cardGangguan.setLayout(cardGangguanLayout);
        cardGangguanLayout.setHorizontalGroup(
            cardGangguanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardGangguanLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(cardGangguanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblGangguanTitle)
                    .addComponent(spGangguan))
                .addGap(20, 20, 20))
        );
        cardGangguanLayout.setVerticalGroup(
            cardGangguanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardGangguanLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblGangguanTitle)
                .addGap(12, 12, 12)
                .addComponent(spGangguan, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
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
                .addComponent(cardInstalasi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(cardGangguan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
                    .addComponent(cardInstalasi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cardGangguan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private RoundedPanel cardGangguan;
    private RoundedPanel cardGangguanStat;
    private RoundedPanel cardInstalasi;
    private RoundedPanel cardPelanggan;
    private RoundedPanel cardPendapatan;
    private RoundedPanel cardTeknisi;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblGangguanTitle;
    private javax.swing.JLabel lblIcon1;
    private javax.swing.JLabel lblIcon2;
    private javax.swing.JLabel lblIcon3;
    private javax.swing.JLabel lblIcon4;
    private javax.swing.JLabel lblInstalasiTitle;
    private javax.swing.JLabel lblStatTitle1;
    private javax.swing.JLabel lblStatTitle2;
    private javax.swing.JLabel lblStatTitle3;
    private javax.swing.JLabel lblStatTitle4;
    private javax.swing.JLabel lblStatVal1;
    private javax.swing.JLabel lblStatVal2;
    private javax.swing.JLabel lblStatVal3;
    private javax.swing.JLabel lblStatVal4;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JScrollPane spGangguan;
    private javax.swing.JScrollPane spInstalasi;
    private javax.swing.JTable tableGangguan;
    private javax.swing.JTable tableInstalasi;
    // End of variables declaration//GEN-END:variables

    static class CenterCell extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setBorder(new EmptyBorder(0, 8, 0, 8));
            l.setBackground(s ? new Color(238, 242, 255) : (r % 2 == 0 ? ROW_EVEN : ROW_ODD));
            return l;
        }
    }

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

    static class RightCell extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setHorizontalAlignment(SwingConstants.RIGHT);
            l.setBorder(new EmptyBorder(0, 8, 0, 8));
            l.setBackground(s ? new Color(238, 242, 255) : (r % 2 == 0 ? ROW_EVEN : ROW_ODD));
            return l;
        }
    }
}
