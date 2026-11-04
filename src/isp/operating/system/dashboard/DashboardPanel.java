package isp.operating.system.dashboard;

import isp.operating.system.DesignConstants;
import isp.operating.system.RefreshablePanel;
import isp.operating.system.util.Rupiah;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class DashboardPanel extends JPanel implements RefreshablePanel {
    private static final Color ROW_EVEN = new Color(249, 250, 251);
    private static final Color ROW_ODD = Color.WHITE;
    private final DashboardRepository repository = new DashboardRepository();

    public DashboardPanel() {
        initComponents();
        initPage();
    }

    private void initPage() {
        showTodayDate();
        setupSectionPanels();
        setupActivityTable();

        if (!java.beans.Beans.isDesignTime()) {
            loadDashboardData();
        }
    }

    @Override
    public void refreshPage() {
        showTodayDate();
        loadDashboardData();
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

    private void setupSectionPanels() {
        pnlLowStockItems.setLayout(new BoxLayout(pnlLowStockItems, BoxLayout.Y_AXIS));
        pnlTechPerformanceItems.setLayout(new BoxLayout(pnlTechPerformanceItems, BoxLayout.Y_AXIS));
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
        tableActivity.setDefaultEditor(Object.class, null);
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
        try {
            lblPelangganValue.setText(String.format("%,d", repository.countPelangganAktif()));
            lblTeknisiValue.setText(String.format("%,d", repository.countTeknisi()));
            lblGangguanValue.setText(String.format("%,d", repository.countGangguanOpen()));
            lblPendapatanValue.setText(Rupiah.format(repository.revenueBulanIni()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadLowStockItems() {
        pnlLowStockItems.removeAll();
        pnlLowStockEmptyPanel.setVisible(false);

        try {
            List<DashboardRepository.LowStockItem> items = repository.findLowStock();
            for (DashboardRepository.LowStockItem item : items) {
                JPanel itemPanel = createStockItemPanel(item.getNama(), item.getStock());
                itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
                pnlLowStockItems.add(itemPanel);
                pnlLowStockItems.add(Box.createVerticalStrut(10));
            }
            pnlLowStockEmptyPanel.setVisible(items.isEmpty());
            pnlLowStockItems.setVisible(!items.isEmpty());
        } catch (Exception e) {
            e.printStackTrace();
        }
        pnlLowStockItems.revalidate();
        pnlLowStockItems.repaint();
        pnlLowStock.revalidate();
        pnlLowStock.repaint();
    }

    private void loadTechPerformanceItems() {
        pnlTechPerformanceItems.removeAll();
        pnlTechEmptyPanel.setVisible(false);

        try {
            List<DashboardRepository.TechPerformanceItem> items = repository.findTechPerformance();

            int maxTotal = 0;
            for (DashboardRepository.TechPerformanceItem item : items) {
                if (item.getTotal() > maxTotal) maxTotal = item.getTotal();
            }
            if (maxTotal == 0) maxTotal = 1;

            for (DashboardRepository.TechPerformanceItem item : items) {
                JPanel itemPanel = createTechItemPanel(item.getNama(), item.getTotal(), maxTotal);
                itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
                pnlTechPerformanceItems.add(itemPanel);
                pnlTechPerformanceItems.add(Box.createVerticalStrut(12));
            }
            pnlTechEmptyPanel.setVisible(items.isEmpty());
            pnlTechPerformanceItems.setVisible(!items.isEmpty());
        } catch (Exception e) {
            e.printStackTrace();
        }
        pnlTechPerformanceItems.revalidate();
        pnlTechPerformanceItems.repaint();
        pnlTechPerformance.revalidate();
        pnlTechPerformance.repaint();
    }

    private void loadRecentActivity() {
        DefaultTableModel model = (DefaultTableModel) tableActivity.getModel();
        model.setRowCount(0);

        SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfOutput = new SimpleDateFormat("dd MMM yyyy");

        try {
            List<DashboardRepository.RecentActivityItem> items = repository.findRecentActivity();

            for (DashboardRepository.RecentActivityItem item : items) {
                String tgl = item.getTanggal();
                try {
                    tgl = sdfOutput.format(sdfInput.parse(tgl));
                } catch (Exception e) {
                    // tanggal tidak valid, biarkan apa adanya
                }

                model.addRow(new Object[]{
                    item.getTipe(),
                    item.getNamaPelanggan(),
                    item.getKeterangan(),
                    tgl,
                    item.getStatus()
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

    private JPanel createStockItemPanel(String itemName, int stock) {
        JPanel itemPanel = new JPanel();
        itemPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(itemName);
        nameLabel.setFont(DesignConstants.FONT_BODY);
        nameLabel.setForeground(DesignConstants.TEXT_COLOR);

        JLabel stockLabel = new JLabel("Sisa " + stock + " unit", SwingConstants.CENTER);
        stockLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        stockLabel.setOpaque(true);
        if (stock < 3) {
            stockLabel.setBackground(new Color(254, 226, 226));
            stockLabel.setForeground(DesignConstants.DANGER_COLOR);
        } else {
            stockLabel.setBackground(new Color(255, 247, 237));
            stockLabel.setForeground(DesignConstants.WARNING_COLOR);
        }

        JSeparator separator = new JSeparator();
        separator.setForeground(DesignConstants.BORDER_COLOR);

        GroupLayout layout = new GroupLayout(itemPanel);
        itemPanel.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(nameLabel)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, 111, Short.MAX_VALUE)
                    .addComponent(stockLabel, GroupLayout.PREFERRED_SIZE, 84, GroupLayout.PREFERRED_SIZE))
                .addComponent(separator)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                        .addComponent(nameLabel, GroupLayout.DEFAULT_SIZE, 24, Short.MAX_VALUE)
                        .addComponent(stockLabel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGap(10)
                    .addComponent(separator, GroupLayout.PREFERRED_SIZE, 1, GroupLayout.PREFERRED_SIZE))
        );
        return itemPanel;
    }

    private JPanel createTechItemPanel(String techName, int totalTask, int maxTask) {
        JPanel itemPanel = new JPanel();
        itemPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(techName);
        nameLabel.setFont(DesignConstants.FONT_BODY);
        nameLabel.setForeground(DesignConstants.TEXT_COLOR);

        JLabel totalLabel = new JLabel(totalTask + " task", SwingConstants.RIGHT);
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        totalLabel.setForeground(DesignConstants.TEXT_MUTED);

        JProgressBar progressBar = new JProgressBar();
        progressBar.setForeground(DesignConstants.PRIMARY_BLUE);
        progressBar.setBorderPainted(false);
        progressBar.setStringPainted(false);
        progressBar.setMaximum(Math.max(maxTask, 1));
        progressBar.setValue(totalTask);

        GroupLayout layout = new GroupLayout(itemPanel);
        itemPanel.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(nameLabel)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, 127, Short.MAX_VALUE)
                    .addComponent(totalLabel))
                .addComponent(progressBar, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(nameLabel)
                        .addComponent(totalLabel))
                    .addGap(6)
                    .addComponent(progressBar, GroupLayout.PREFERRED_SIZE, 8, GroupLayout.PREFERRED_SIZE))
        );
        return itemPanel;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblDate = new javax.swing.JLabel();
        cardPelanggan = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        cardTeknisi = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        cardGangguanStat = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        cardPendapatan = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblPelangganIcon = new javax.swing.JLabel();
        lblPelangganTitle = new javax.swing.JLabel();
        lblPelangganValue = new javax.swing.JLabel();
        lblPelangganFooter = new javax.swing.JLabel();
        lblTeknisiIcon = new javax.swing.JLabel();
        lblTeknisiTitle = new javax.swing.JLabel();
        lblTeknisiValue = new javax.swing.JLabel();
        lblTeknisiFooter = new javax.swing.JLabel();
        lblGangguanIcon = new javax.swing.JLabel();
        lblGangguanTitle = new javax.swing.JLabel();
        lblGangguanValue = new javax.swing.JLabel();
        lblGangguanFooter = new javax.swing.JLabel();
        lblPendapatanIcon = new javax.swing.JLabel();
        lblPendapatanTitle = new javax.swing.JLabel();
        lblPendapatanValue = new javax.swing.JLabel();
        lblPendapatanFooter = new javax.swing.JLabel();
        pnlLowStock = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        pnlLowStockHeader = new javax.swing.JPanel();
        pnlLowStockDot = new javax.swing.JPanel();
        pnlLowStockHeaderText = new javax.swing.JPanel();
        lblLowStockTitle = new javax.swing.JLabel();
        lblLowStockSubtitle = new javax.swing.JLabel();
        pnlLowStockItems = new javax.swing.JPanel();
        pnlLowStockEmptyPanel = new javax.swing.JPanel();
        lblLowStockEmptyTitle = new javax.swing.JLabel();
        lblLowStockEmptySubtitle = new javax.swing.JLabel();
        pnlTechPerformance = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        pnlTechHeader = new javax.swing.JPanel();
        pnlTechDot = new javax.swing.JPanel();
        pnlTechHeaderText = new javax.swing.JPanel();
        lblTechTitle = new javax.swing.JLabel();
        lblTechSubtitle = new javax.swing.JLabel();
        pnlTechPerformanceItems = new javax.swing.JPanel();
        pnlTechEmptyPanel = new javax.swing.JPanel();
        lblTechEmptyTitle = new javax.swing.JLabel();
        lblTechEmptySubtitle = new javax.swing.JLabel();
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

        lblDate.setFont(DesignConstants.FONT_SMALL);
        lblDate.setForeground(DesignConstants.TEXT_MUTED);
        lblDate.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblDate.setText("Sabtu, 09 Mei 2026");

        cardPelanggan.setBackground(DesignConstants.SURFACE_COLOR);
        cardPelanggan.setBorder(new javax.swing.border.EmptyBorder(16, 18, 16, 18));
        cardPelanggan.setPreferredSize(new java.awt.Dimension(220, 132));

        lblPelangganIcon.setBackground(new java.awt.Color(245, 243, 255));
        lblPelangganIcon.setFont(new java.awt.Font("SansSerif", 0, 24)); // NOI18N
        lblPelangganIcon.setForeground(new java.awt.Color(139, 92, 246));
        lblPelangganIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPelangganIcon.setText("\uD83D\uDC65");
        lblPelangganIcon.setOpaque(true);
        lblPelangganIcon.setPreferredSize(new java.awt.Dimension(48, 48));

        lblPelangganTitle.setFont(DesignConstants.FONT_SMALL);
        lblPelangganTitle.setForeground(DesignConstants.TEXT_MUTED);
        lblPelangganTitle.setText("Pelanggan Aktif");

        lblPelangganValue.setFont(new java.awt.Font("SansSerif", 1, 22)); // NOI18N
        lblPelangganValue.setForeground(DesignConstants.TEXT_COLOR);
        lblPelangganValue.setText("...");

        lblPelangganFooter.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        lblPelangganFooter.setForeground(new java.awt.Color(97, 64, 172));
        lblPelangganFooter.setText("Data diperbarui saat dashboard dibuka");

        javax.swing.GroupLayout cardPelangganLayout = new javax.swing.GroupLayout(cardPelanggan);
        cardPelanggan.setLayout(cardPelangganLayout);
        cardPelangganLayout.setHorizontalGroup(
            cardPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPelangganLayout.createSequentialGroup()
                .addGroup(cardPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPelangganIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPelangganTitle)
                    .addComponent(lblPelangganValue)
                    .addComponent(lblPelangganFooter))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        cardPelangganLayout.setVerticalGroup(
            cardPelangganLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPelangganLayout.createSequentialGroup()
                .addComponent(lblPelangganIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblPelangganTitle)
                .addGap(6, 6, 6)
                .addComponent(lblPelangganValue)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addComponent(lblPelangganFooter))
        );

        cardTeknisi.setBackground(DesignConstants.SURFACE_COLOR);
        cardTeknisi.setBorder(new javax.swing.border.EmptyBorder(16, 18, 16, 18));
        cardTeknisi.setPreferredSize(new java.awt.Dimension(220, 132));

        lblTeknisiIcon.setBackground(new java.awt.Color(239, 246, 255));
        lblTeknisiIcon.setFont(new java.awt.Font("SansSerif", 0, 24)); // NOI18N
        lblTeknisiIcon.setForeground(new java.awt.Color(59, 130, 246));
        lblTeknisiIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTeknisiIcon.setText("\uD83D\uDD27");
        lblTeknisiIcon.setOpaque(true);
        lblTeknisiIcon.setPreferredSize(new java.awt.Dimension(48, 48));

        lblTeknisiTitle.setFont(DesignConstants.FONT_SMALL);
        lblTeknisiTitle.setForeground(DesignConstants.TEXT_MUTED);
        lblTeknisiTitle.setText("Teknisi");

        lblTeknisiValue.setFont(new java.awt.Font("SansSerif", 1, 22)); // NOI18N
        lblTeknisiValue.setForeground(DesignConstants.TEXT_COLOR);
        lblTeknisiValue.setText("...");

        lblTeknisiFooter.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        lblTeknisiFooter.setForeground(new java.awt.Color(41, 91, 172));
        lblTeknisiFooter.setText("Data diperbarui saat dashboard dibuka");

        javax.swing.GroupLayout cardTeknisiLayout = new javax.swing.GroupLayout(cardTeknisi);
        cardTeknisi.setLayout(cardTeknisiLayout);
        cardTeknisiLayout.setHorizontalGroup(
            cardTeknisiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTeknisiLayout.createSequentialGroup()
                .addGroup(cardTeknisiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTeknisiIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTeknisiTitle)
                    .addComponent(lblTeknisiValue)
                    .addComponent(lblTeknisiFooter))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        cardTeknisiLayout.setVerticalGroup(
            cardTeknisiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTeknisiLayout.createSequentialGroup()
                .addComponent(lblTeknisiIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblTeknisiTitle)
                .addGap(6, 6, 6)
                .addComponent(lblTeknisiValue)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addComponent(lblTeknisiFooter))
        );

        cardGangguanStat.setBackground(DesignConstants.SURFACE_COLOR);
        cardGangguanStat.setBorder(new javax.swing.border.EmptyBorder(16, 18, 16, 18));
        cardGangguanStat.setPreferredSize(new java.awt.Dimension(220, 132));

        lblGangguanIcon.setBackground(new java.awt.Color(254, 242, 242));
        lblGangguanIcon.setFont(new java.awt.Font("SansSerif", 0, 24)); // NOI18N
        lblGangguanIcon.setForeground(new java.awt.Color(220, 38, 38));
        lblGangguanIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblGangguanIcon.setText("\u26A0\uFE0F");
        lblGangguanIcon.setOpaque(true);
        lblGangguanIcon.setPreferredSize(new java.awt.Dimension(48, 48));

        lblGangguanTitle.setFont(DesignConstants.FONT_SMALL);
        lblGangguanTitle.setForeground(DesignConstants.TEXT_MUTED);
        lblGangguanTitle.setText("Gangguan Proses");

        lblGangguanValue.setFont(new java.awt.Font("SansSerif", 1, 22)); // NOI18N
        lblGangguanValue.setForeground(DesignConstants.TEXT_COLOR);
        lblGangguanValue.setText("...");

        lblGangguanFooter.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        lblGangguanFooter.setForeground(new java.awt.Color(154, 26, 26));
        lblGangguanFooter.setText("Data diperbarui saat dashboard dibuka");

        javax.swing.GroupLayout cardGangguanStatLayout = new javax.swing.GroupLayout(cardGangguanStat);
        cardGangguanStat.setLayout(cardGangguanStatLayout);
        cardGangguanStatLayout.setHorizontalGroup(
            cardGangguanStatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardGangguanStatLayout.createSequentialGroup()
                .addGroup(cardGangguanStatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblGangguanIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblGangguanTitle)
                    .addComponent(lblGangguanValue)
                    .addComponent(lblGangguanFooter))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        cardGangguanStatLayout.setVerticalGroup(
            cardGangguanStatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardGangguanStatLayout.createSequentialGroup()
                .addComponent(lblGangguanIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblGangguanTitle)
                .addGap(6, 6, 6)
                .addComponent(lblGangguanValue)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addComponent(lblGangguanFooter))
        );

        cardPendapatan.setBackground(DesignConstants.SURFACE_COLOR);
        cardPendapatan.setBorder(new javax.swing.border.EmptyBorder(16, 18, 16, 18));
        cardPendapatan.setPreferredSize(new java.awt.Dimension(220, 132));

        lblPendapatanIcon.setBackground(new java.awt.Color(240, 253, 244));
        lblPendapatanIcon.setFont(new java.awt.Font("SansSerif", 0, 24)); // NOI18N
        lblPendapatanIcon.setForeground(new java.awt.Color(22, 163, 74));
        lblPendapatanIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPendapatanIcon.setText("\uD83D\uDCB0");
        lblPendapatanIcon.setOpaque(true);
        lblPendapatanIcon.setPreferredSize(new java.awt.Dimension(48, 48));

        lblPendapatanTitle.setFont(DesignConstants.FONT_SMALL);
        lblPendapatanTitle.setForeground(DesignConstants.TEXT_MUTED);
        lblPendapatanTitle.setText("Pendapatan Bulan Ini");

        lblPendapatanValue.setFont(new java.awt.Font("SansSerif", 1, 22)); // NOI18N
        lblPendapatanValue.setForeground(DesignConstants.TEXT_COLOR);
        lblPendapatanValue.setText("...");

        lblPendapatanFooter.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        lblPendapatanFooter.setForeground(new java.awt.Color(15, 114, 51));
        lblPendapatanFooter.setText("Data diperbarui saat dashboard dibuka");

        javax.swing.GroupLayout cardPendapatanLayout = new javax.swing.GroupLayout(cardPendapatan);
        cardPendapatan.setLayout(cardPendapatanLayout);
        cardPendapatanLayout.setHorizontalGroup(
            cardPendapatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPendapatanLayout.createSequentialGroup()
                .addGroup(cardPendapatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPendapatanIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPendapatanTitle)
                    .addComponent(lblPendapatanValue)
                    .addComponent(lblPendapatanFooter))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        cardPendapatanLayout.setVerticalGroup(
            cardPendapatanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPendapatanLayout.createSequentialGroup()
                .addComponent(lblPendapatanIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblPendapatanTitle)
                .addGap(6, 6, 6)
                .addComponent(lblPendapatanValue)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addComponent(lblPendapatanFooter))
        );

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
        pnlLowStock.setBorder(new javax.swing.border.EmptyBorder(16, 20, 16, 20));

        pnlLowStockHeader.setOpaque(false);

        pnlLowStockDot.setBackground(DesignConstants.DANGER_COLOR);
        pnlLowStockDot.setPreferredSize(new java.awt.Dimension(10, 10));

        javax.swing.GroupLayout pnlLowStockDotLayout = new javax.swing.GroupLayout(pnlLowStockDot);
        pnlLowStockDot.setLayout(pnlLowStockDotLayout);
        pnlLowStockDotLayout.setHorizontalGroup(
            pnlLowStockDotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );
        pnlLowStockDotLayout.setVerticalGroup(
            pnlLowStockDotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );

        pnlLowStockHeaderText.setOpaque(false);

        lblLowStockTitle.setFont(DesignConstants.FONT_LABEL);
        lblLowStockTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblLowStockTitle.setText("Stok Menipis");

        lblLowStockSubtitle.setFont(DesignConstants.FONT_SMALL);
        lblLowStockSubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblLowStockSubtitle.setText("Perangkat yang perlu segera direstok.");

        javax.swing.GroupLayout pnlLowStockHeaderTextLayout = new javax.swing.GroupLayout(pnlLowStockHeaderText);
        pnlLowStockHeaderText.setLayout(pnlLowStockHeaderTextLayout);
        pnlLowStockHeaderTextLayout.setHorizontalGroup(
            pnlLowStockHeaderTextLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblLowStockTitle)
            .addComponent(lblLowStockSubtitle)
        );
        pnlLowStockHeaderTextLayout.setVerticalGroup(
            pnlLowStockHeaderTextLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLowStockHeaderTextLayout.createSequentialGroup()
                .addComponent(lblLowStockTitle)
                .addGap(4, 4, 4)
                .addComponent(lblLowStockSubtitle))
        );

        javax.swing.GroupLayout pnlLowStockHeaderLayout = new javax.swing.GroupLayout(pnlLowStockHeader);
        pnlLowStockHeader.setLayout(pnlLowStockHeaderLayout);
        pnlLowStockHeaderLayout.setHorizontalGroup(
            pnlLowStockHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLowStockHeaderLayout.createSequentialGroup()
                .addComponent(pnlLowStockDot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(pnlLowStockHeaderText, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlLowStockHeaderLayout.setVerticalGroup(
            pnlLowStockHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlLowStockHeaderText, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlLowStockHeaderLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addComponent(pnlLowStockDot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlLowStockItems.setOpaque(false);

        javax.swing.GroupLayout pnlLowStockItemsLayout = new javax.swing.GroupLayout(pnlLowStockItems);
        pnlLowStockItems.setLayout(pnlLowStockItemsLayout);
        pnlLowStockItemsLayout.setHorizontalGroup(
            pnlLowStockItemsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnlLowStockItemsLayout.setVerticalGroup(
            pnlLowStockItemsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        pnlLowStockEmptyPanel.setOpaque(false);

        lblLowStockEmptyTitle.setFont(DesignConstants.FONT_BODY);
        lblLowStockEmptyTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblLowStockEmptyTitle.setText("Semua stok aman");

        lblLowStockEmptySubtitle.setFont(DesignConstants.FONT_SMALL);
        lblLowStockEmptySubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblLowStockEmptySubtitle.setText("Belum ada perangkat dengan stok kritis.");

        javax.swing.GroupLayout pnlLowStockEmptyPanelLayout = new javax.swing.GroupLayout(pnlLowStockEmptyPanel);
        pnlLowStockEmptyPanel.setLayout(pnlLowStockEmptyPanelLayout);
        pnlLowStockEmptyPanelLayout.setHorizontalGroup(
            pnlLowStockEmptyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblLowStockEmptyTitle)
            .addComponent(lblLowStockEmptySubtitle)
        );
        pnlLowStockEmptyPanelLayout.setVerticalGroup(
            pnlLowStockEmptyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLowStockEmptyPanelLayout.createSequentialGroup()
                .addComponent(lblLowStockEmptyTitle)
                .addGap(6, 6, 6)
                .addComponent(lblLowStockEmptySubtitle))
        );

        javax.swing.GroupLayout pnlLowStockLayout = new javax.swing.GroupLayout(pnlLowStock);
        pnlLowStock.setLayout(pnlLowStockLayout);
        pnlLowStockLayout.setHorizontalGroup(
            pnlLowStockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlLowStockHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlLowStockItems, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlLowStockEmptyPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlLowStockLayout.setVerticalGroup(
            pnlLowStockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLowStockLayout.createSequentialGroup()
                .addComponent(pnlLowStockHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(pnlLowStockItems, javax.swing.GroupLayout.DEFAULT_SIZE, 98, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlLowStockEmptyPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pnlTechPerformance.setBackground(DesignConstants.SURFACE_COLOR);
        pnlTechPerformance.setBorder(new javax.swing.border.EmptyBorder(16, 20, 16, 20));

        pnlTechHeader.setOpaque(false);

        pnlTechDot.setBackground(DesignConstants.PRIMARY_BLUE);
        pnlTechDot.setPreferredSize(new java.awt.Dimension(10, 10));

        javax.swing.GroupLayout pnlTechDotLayout = new javax.swing.GroupLayout(pnlTechDot);
        pnlTechDot.setLayout(pnlTechDotLayout);
        pnlTechDotLayout.setHorizontalGroup(
            pnlTechDotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );
        pnlTechDotLayout.setVerticalGroup(
            pnlTechDotLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );

        pnlTechHeaderText.setOpaque(false);

        lblTechTitle.setFont(DesignConstants.FONT_LABEL);
        lblTechTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblTechTitle.setText("Performa Teknisi");

        lblTechSubtitle.setFont(DesignConstants.FONT_SMALL);
        lblTechSubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblTechSubtitle.setText("Produktivitas teknisi pada bulan berjalan.");

        javax.swing.GroupLayout pnlTechHeaderTextLayout = new javax.swing.GroupLayout(pnlTechHeaderText);
        pnlTechHeaderText.setLayout(pnlTechHeaderTextLayout);
        pnlTechHeaderTextLayout.setHorizontalGroup(
            pnlTechHeaderTextLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTechTitle)
            .addComponent(lblTechSubtitle)
        );
        pnlTechHeaderTextLayout.setVerticalGroup(
            pnlTechHeaderTextLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTechHeaderTextLayout.createSequentialGroup()
                .addComponent(lblTechTitle)
                .addGap(4, 4, 4)
                .addComponent(lblTechSubtitle))
        );

        javax.swing.GroupLayout pnlTechHeaderLayout = new javax.swing.GroupLayout(pnlTechHeader);
        pnlTechHeader.setLayout(pnlTechHeaderLayout);
        pnlTechHeaderLayout.setHorizontalGroup(
            pnlTechHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTechHeaderLayout.createSequentialGroup()
                .addComponent(pnlTechDot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(pnlTechHeaderText, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlTechHeaderLayout.setVerticalGroup(
            pnlTechHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlTechHeaderText, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlTechHeaderLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addComponent(pnlTechDot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlTechPerformanceItems.setOpaque(false);

        javax.swing.GroupLayout pnlTechPerformanceItemsLayout = new javax.swing.GroupLayout(pnlTechPerformanceItems);
        pnlTechPerformanceItems.setLayout(pnlTechPerformanceItemsLayout);
        pnlTechPerformanceItemsLayout.setHorizontalGroup(
            pnlTechPerformanceItemsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnlTechPerformanceItemsLayout.setVerticalGroup(
            pnlTechPerformanceItemsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        pnlTechEmptyPanel.setOpaque(false);

        lblTechEmptyTitle.setFont(DesignConstants.FONT_BODY);
        lblTechEmptyTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblTechEmptyTitle.setText("Belum ada aktivitas teknisi");

        lblTechEmptySubtitle.setFont(DesignConstants.FONT_SMALL);
        lblTechEmptySubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblTechEmptySubtitle.setText("Belum ditemukan instalasi atau penanganan gangguan bulan ini.");

        javax.swing.GroupLayout pnlTechEmptyPanelLayout = new javax.swing.GroupLayout(pnlTechEmptyPanel);
        pnlTechEmptyPanel.setLayout(pnlTechEmptyPanelLayout);
        pnlTechEmptyPanelLayout.setHorizontalGroup(
            pnlTechEmptyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTechEmptyTitle)
            .addComponent(lblTechEmptySubtitle)
        );
        pnlTechEmptyPanelLayout.setVerticalGroup(
            pnlTechEmptyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTechEmptyPanelLayout.createSequentialGroup()
                .addComponent(lblTechEmptyTitle)
                .addGap(6, 6, 6)
                .addComponent(lblTechEmptySubtitle))
        );

        javax.swing.GroupLayout pnlTechPerformanceLayout = new javax.swing.GroupLayout(pnlTechPerformance);
        pnlTechPerformance.setLayout(pnlTechPerformanceLayout);
        pnlTechPerformanceLayout.setHorizontalGroup(
            pnlTechPerformanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlTechHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlTechPerformanceItems, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlTechEmptyPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlTechPerformanceLayout.setVerticalGroup(
            pnlTechPerformanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTechPerformanceLayout.createSequentialGroup()
                .addComponent(pnlTechHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(pnlTechPerformanceItems, javax.swing.GroupLayout.DEFAULT_SIZE, 98, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlTechEmptyPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        cardActivity.setBackground(DesignConstants.SURFACE_COLOR);
        cardActivity.setBorder(new javax.swing.border.EmptyBorder(18, 20, 18, 20));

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
            .addComponent(lblActivityTitle)
            .addComponent(lblActivitySubtitle)
            .addComponent(spActivity)
        );
        cardActivityLayout.setVerticalGroup(
            cardActivityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardActivityLayout.createSequentialGroup()
                .addComponent(lblActivityTitle)
                .addGap(4, 4, 4)
                .addComponent(lblActivitySubtitle)
                .addGap(12, 12, 12)
                .addComponent(spActivity, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(cardPelanggan, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(cardTeknisi, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(cardGangguanStat, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(cardPendapatan, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE))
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
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cardPendapatan, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cardGangguanStat, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cardTeknisi, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cardPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlLowStock, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(pnlTechPerformance, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE))
                .addGap(20, 20, 20)
                .addComponent(cardActivity, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private isp.operating.system.RoundedPanel cardActivity;
    private isp.operating.system.RoundedPanel cardGangguanStat;
    private isp.operating.system.RoundedPanel cardPelanggan;
    private isp.operating.system.RoundedPanel cardPendapatan;
    private isp.operating.system.RoundedPanel cardTeknisi;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblActivityTitle;
    private javax.swing.JLabel lblActivitySubtitle;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblGangguanFooter;
    private javax.swing.JLabel lblGangguanIcon;
    private javax.swing.JLabel lblGangguanTitle;
    private javax.swing.JLabel lblGangguanValue;
    private javax.swing.JLabel lblLowStockEmptySubtitle;
    private javax.swing.JLabel lblLowStockEmptyTitle;
    private javax.swing.JLabel lblLowStockSubtitle;
    private javax.swing.JLabel lblLowStockTitle;
    private javax.swing.JLabel lblPelangganFooter;
    private javax.swing.JLabel lblPelangganIcon;
    private javax.swing.JLabel lblPelangganTitle;
    private javax.swing.JLabel lblPelangganValue;
    private javax.swing.JLabel lblPendapatanFooter;
    private javax.swing.JLabel lblPendapatanIcon;
    private javax.swing.JLabel lblPendapatanTitle;
    private javax.swing.JLabel lblPendapatanValue;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTechEmptySubtitle;
    private javax.swing.JLabel lblTechEmptyTitle;
    private javax.swing.JLabel lblTechSubtitle;
    private javax.swing.JLabel lblTechTitle;
    private javax.swing.JLabel lblTeknisiFooter;
    private javax.swing.JLabel lblTeknisiIcon;
    private javax.swing.JLabel lblTeknisiTitle;
    private javax.swing.JLabel lblTeknisiValue;
    private javax.swing.JLabel lblTitle;
    private isp.operating.system.RoundedPanel pnlLowStock;
    private javax.swing.JPanel pnlLowStockDot;
    private javax.swing.JPanel pnlLowStockEmptyPanel;
    private javax.swing.JPanel pnlLowStockHeader;
    private javax.swing.JPanel pnlLowStockHeaderText;
    private javax.swing.JPanel pnlLowStockItems;
    private javax.swing.JPanel pnlTechDot;
    private javax.swing.JPanel pnlTechEmptyPanel;
    private javax.swing.JPanel pnlTechHeader;
    private javax.swing.JPanel pnlTechHeaderText;
    private isp.operating.system.RoundedPanel pnlTechPerformance;
    private javax.swing.JPanel pnlTechPerformanceItems;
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
            if (status.equalsIgnoreCase("Selesai")) {
                l.setBackground(new Color(220, 252, 231));
                l.setForeground(new Color(22, 163, 74));
            } else if (status.equalsIgnoreCase("Proses")) {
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
