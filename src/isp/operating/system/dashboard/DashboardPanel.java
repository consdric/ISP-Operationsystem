package isp.operating.system.dashboard;

import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;
import isp.operating.system.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;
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
    private static final int SECTION_GAP = 24;

    public DashboardPanel() {
        initComponents();
        myInit();
    }

    private void myInit() {
        headerPanel.setOpaque(false);
        headerPanel.removeAll();

        String today = new SimpleDateFormat("EEEE, dd MMMM yyyy", new java.util.Locale("id", "ID")).format(new Date());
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

        styleStatCard(cardPelanggan, lblIcon1, "\uD83D\uDC65", lblStatTitle1, "Pelanggan Aktif", lblStatVal1, new Color(139, 92, 246), CARD_SOFT_PURPLE);
        styleStatCard(cardTeknisi, lblIcon2, "\uD83D\uDD27", lblStatTitle2, "Teknisi", lblStatVal2, new Color(59, 130, 246), CARD_SOFT_BLUE);
        styleStatCard(cardGangguanStat, lblIcon3, "\u26A0\uFE0F", lblStatTitle3, "Gangguan Open", lblStatVal3, new Color(220, 38, 38), CARD_SOFT_RED);
        styleStatCard(cardPendapatan, lblIcon4, "\uD83D\uDCB0", lblStatTitle4, "Pendapatan Bulan Ini", lblStatVal4, new Color(22, 163, 74), CARD_SOFT_GREEN);

        configureSectionPanels();
        configureActivityCard();
        configureActivityTable();
        rebuildDashboardLayout();

        if (!java.beans.Beans.isDesignTime()) {
            loadStats();
            loadLowStock();
            loadTechPerformance();
            loadRecentActivity();
        }
    }

    private void rebuildDashboardLayout() {
        JPanel contentStack = new JPanel();
        contentStack.setOpaque(false);
        contentStack.setBorder(new EmptyBorder(0, 0, 8, 0));
        contentStack.setLayout(new BoxLayout(contentStack, BoxLayout.Y_AXIS));

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 148));
        statsRow.add(cardPelanggan);
        statsRow.add(cardTeknisi);
        statsRow.add(cardGangguanStat);
        statsRow.add(cardPendapatan);

        JPanel insightRow = new JPanel(new GridLayout(1, 2, 16, 0));
        insightRow.setOpaque(false);
        insightRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        insightRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        insightRow.add(pnlLowStock);
        insightRow.add(pnlTechPerformance);

        cardActivity.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardActivity.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        contentStack.add(headerPanel);
        contentStack.add(Box.createVerticalStrut(SECTION_GAP));
        contentStack.add(statsRow);
        contentStack.add(Box.createVerticalStrut(SECTION_GAP));
        contentStack.add(insightRow);
        contentStack.add(Box.createVerticalStrut(SECTION_GAP));
        contentStack.add(cardActivity);

        JScrollPane rootScroll = new JScrollPane(contentStack);
        rootScroll.setBorder(BorderFactory.createEmptyBorder());
        rootScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rootScroll.getVerticalScrollBar().setUnitIncrement(16);
        rootScroll.getViewport().setBackground(DesignConstants.BACKGROUND_COLOR);

        removeAll();
        setLayout(new BorderLayout());
        add(rootScroll, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void styleStatCard(RoundedPanel card, JLabel icon, String emoji, JLabel title, String text, JLabel val, Color accent, Color softBackground) {
        card.setBackground(DesignConstants.SURFACE_COLOR);
        card.setPreferredSize(new Dimension(220, 148));
        card.setMinimumSize(new Dimension(180, 148));

        icon.setText(emoji);
        icon.setFont(new Font("SansSerif", Font.PLAIN, 24));
        icon.setOpaque(true);
        icon.setBackground(softBackground);
        icon.setForeground(accent);
        icon.setHorizontalAlignment(SwingConstants.CENTER);
        icon.setPreferredSize(new Dimension(48, 48));
        icon.setMaximumSize(new Dimension(48, 48));
        icon.setMinimumSize(new Dimension(48, 48));

        title.setText(text);
        title.setFont(DesignConstants.FONT_SMALL);
        title.setForeground(DesignConstants.TEXT_MUTED);

        val.setText("...");
        val.setFont(new Font("SansSerif", Font.BOLD, 22));
        val.setForeground(DesignConstants.TEXT_COLOR);

        card.removeAll();
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        card.setLayout(new BorderLayout(0, 14));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(icon, BorderLayout.WEST);

        JPanel middle = new JPanel();
        middle.setOpaque(false);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        middle.add(title);
        middle.add(Box.createVerticalStrut(6));
        middle.add(val);

        JLabel footer = new JLabel("Data diperbarui saat dashboard dibuka");
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setForeground(accent.darker());

        card.add(top, BorderLayout.NORTH);
        card.add(middle, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
    }

    private void configureSectionPanels() {
        pnlLowStock.setPreferredSize(new Dimension(0, 250));
        pnlTechPerformance.setPreferredSize(new Dimension(0, 250));
    }

    private void configureActivityCard() {
        cardActivity.removeAll();
        cardActivity.setBorder(new EmptyBorder(18, 20, 20, 20));
        cardActivity.setLayout(new BorderLayout(0, 16));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        lblActivityTitle.setText("Aktivitas Terbaru");
        lblActivityTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Instalasi dan gangguan terbaru dalam satu tampilan.");
        subtitle.setFont(DesignConstants.FONT_SMALL);
        subtitle.setForeground(DesignConstants.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleBox.add(lblActivityTitle);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);

        cardActivity.add(titleBox, BorderLayout.NORTH);
        cardActivity.add(spActivity, BorderLayout.CENTER);
    }

    private void configureActivityTable() {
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

    private void loadLowStock() {
        pnlLowStock.removeAll();
        pnlLowStock.setLayout(new BoxLayout(pnlLowStock, BoxLayout.Y_AXIS));
        pnlLowStock.setBorder(new EmptyBorder(16, 20, 16, 20));
        pnlLowStock.add(createSectionHeader("Stok Menipis", "Perangkat yang perlu segera direstok.", DesignConstants.DANGER_COLOR));
        pnlLowStock.add(Box.createVerticalStrut(14));

        String sql = "SELECT nama, stock FROM data_barang WHERE stock < 5 AND (is_delete IS NULL OR is_delete = 0) ORDER BY stock ASC";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                int stock = rs.getInt("stock");
                JPanel itemRow = new JPanel(new BorderLayout(12, 0));
                itemRow.setOpaque(false);
                itemRow.setBorder(BorderFactory.createCompoundBorder(
                        new MatteBorder(0, 0, 1, 0, DesignConstants.BORDER_COLOR),
                        new EmptyBorder(0, 0, 10, 0)
                ));
                itemRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
                
                JLabel nameLabel = new JLabel(rs.getString("nama"));
                nameLabel.setFont(DesignConstants.FONT_BODY);
                nameLabel.setForeground(DesignConstants.TEXT_COLOR);
                
                JLabel stockLabel = new JLabel("Sisa " + stock + " unit");
                stockLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
                stockLabel.setOpaque(true);
                stockLabel.setBorder(new EmptyBorder(4, 10, 4, 10));
                stockLabel.setBackground(stock < 3 ? new Color(254, 226, 226) : new Color(255, 247, 237));
                stockLabel.setForeground(stock < 3 ? DesignConstants.DANGER_COLOR : DesignConstants.WARNING_COLOR);
                
                itemRow.add(nameLabel, BorderLayout.WEST);
                itemRow.add(stockLabel, BorderLayout.EAST);
                
                pnlLowStock.add(itemRow);
                pnlLowStock.add(Box.createVerticalStrut(10));
            }
            
            if (!hasData) {
                pnlLowStock.add(createEmptyState("Semua stok aman", "Belum ada perangkat dengan stok kritis."));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        pnlLowStock.revalidate();
        pnlLowStock.repaint();
    }

    private void loadTechPerformance() {
        pnlTechPerformance.removeAll();
        pnlTechPerformance.setLayout(new BoxLayout(pnlTechPerformance, BoxLayout.Y_AXIS));
        pnlTechPerformance.setBorder(new EmptyBorder(16, 20, 16, 20));
        pnlTechPerformance.add(createSectionHeader("Performa Teknisi", "Produktivitas teknisi pada bulan berjalan.", DesignConstants.PRIMARY_BLUE));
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
                String name = (String) data[0];
                int total = (int) data[1];
                
                JPanel techRow = new JPanel();
                techRow.setLayout(new BoxLayout(techRow, BoxLayout.Y_AXIS));
                techRow.setOpaque(false);
                techRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
                
                JPanel labelRow = new JPanel(new BorderLayout());
                labelRow.setOpaque(false);
                JLabel nameLabel = new JLabel(name);
                nameLabel.setFont(DesignConstants.FONT_BODY);
                nameLabel.setForeground(DesignConstants.TEXT_COLOR);
                JLabel totalLabel = new JLabel(total + " task");
                totalLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
                totalLabel.setForeground(DesignConstants.TEXT_MUTED);
                labelRow.add(nameLabel, BorderLayout.WEST);
                labelRow.add(totalLabel, BorderLayout.EAST);
                
                JProgressBar bar = new JProgressBar(0, maxTotal);
                bar.setValue(total);
                bar.setForeground(DesignConstants.PRIMARY_BLUE);
                bar.setBackground(new Color(DesignConstants.PRIMARY_BLUE.getRed(), DesignConstants.PRIMARY_BLUE.getGreen(), DesignConstants.PRIMARY_BLUE.getBlue(), 30));
                bar.setBorderPainted(false);
                bar.setStringPainted(false);
                bar.setPreferredSize(new Dimension(100, 8));
                bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
                bar.setUI(new BasicProgressBarUI() {
                    @Override
                    protected Color getSelectionBackground() { return new Color(0, 0, 0, 0); }
                    @Override
                    protected Color getSelectionForeground() { return new Color(0, 0, 0, 0); }
                });
                
                techRow.add(labelRow);
                techRow.add(Box.createVerticalStrut(6));
                techRow.add(bar);
                
                pnlTechPerformance.add(techRow);
                pnlTechPerformance.add(Box.createVerticalStrut(12));
            }
            
            if (techData.isEmpty()) {
                pnlTechPerformance.add(createEmptyState("Belum ada aktivitas teknisi", "Belum ditemukan instalasi atau penanganan gangguan bulan ini."));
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
                configureActivityTable();
            } else {
                tableActivity.setEnabled(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JPanel createSectionHeader(String titleText, String subtitleText, Color accent) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel textWrap = new JPanel();
        textWrap.setOpaque(false);
        textWrap.setLayout(new BoxLayout(textWrap, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(titleText);
        title.setFont(DesignConstants.FONT_LABEL);
        title.setForeground(DesignConstants.TEXT_COLOR);

        JLabel subtitle = new JLabel(subtitleText);
        subtitle.setFont(DesignConstants.FONT_SMALL);
        subtitle.setForeground(DesignConstants.TEXT_MUTED);

        JPanel dot = new JPanel();
        dot.setOpaque(true);
        dot.setBackground(accent);
        dot.setPreferredSize(new Dimension(10, 10));
        dot.setMinimumSize(new Dimension(10, 10));
        dot.setMaximumSize(new Dimension(10, 10));

        textWrap.add(title);
        textWrap.add(Box.createVerticalStrut(4));
        textWrap.add(subtitle);

        header.add(dot, BorderLayout.WEST);
        header.add(textWrap, BorderLayout.CENTER);
        return header;
    }

    private JPanel createEmptyState(String titleText, String subtitleText) {
        JPanel empty = new JPanel();
        empty.setOpaque(false);
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        empty.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(titleText);
        title.setFont(DesignConstants.FONT_BODY);
        title.setForeground(DesignConstants.TEXT_COLOR);

        JLabel subtitle = new JLabel(subtitleText);
        subtitle.setFont(DesignConstants.FONT_SMALL);
        subtitle.setForeground(DesignConstants.TEXT_MUTED);

        empty.add(Box.createVerticalGlue());
        empty.add(title);
        empty.add(Box.createVerticalStrut(6));
        empty.add(subtitle);
        empty.add(Box.createVerticalGlue());
        return empty;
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
        pnlLowStock = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        pnlTechPerformance = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        cardActivity = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblActivityTitle = new javax.swing.JLabel();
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
                    .addComponent(spActivity))
                .addGap(20, 20, 20))
        );
        cardActivityLayout.setVerticalGroup(
            cardActivityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardActivityLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblActivityTitle)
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
    private RoundedPanel cardActivity;
    private RoundedPanel cardGangguanStat;
    private RoundedPanel cardPelanggan;
    private RoundedPanel cardPendapatan;
    private RoundedPanel cardTeknisi;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblActivityTitle;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblIcon1;
    private javax.swing.JLabel lblIcon2;
    private javax.swing.JLabel lblIcon3;
    private javax.swing.JLabel lblIcon4;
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
    private RoundedPanel pnlLowStock;
    private RoundedPanel pnlTechPerformance;
    private javax.swing.JScrollPane spActivity;
    private javax.swing.JTable tableActivity;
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
