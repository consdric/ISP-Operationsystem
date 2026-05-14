package isp.operating.system;

import isp.operating.system.dashboard.DashboardPanel;
import isp.operating.system.data_pelanggan.DataPelangganPanel;
import isp.operating.system.data_inventory_perangkat.DataInventoryPerangkatPanel;
import isp.operating.system.data_teknisi.DataTeknisiPanel;
import isp.operating.system.gangguan.GangguanPanel;
import isp.operating.system.instalasi.InstalasiPanel;
import isp.operating.system.paket_internet.PaketInternetPanel;
import isp.operating.system.penjualan_perangkat.PenjualanPerangkatPanel;
import isp.operating.system.report_data_pelanggan.ReportDataPelangganPanel;
import isp.operating.system.report_inventory_perangkat.ReportInventoryPerangkatPanel;
import isp.operating.system.report_instalasi.ReportInstalasiPanel;
import isp.operating.system.report_gangguan.ReportGangguanPanel;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends javax.swing.JFrame {
    private final Map<String, String> navItemToGroup = new HashMap<>();
    private String currentActive = "";

    public MainFrame() {
        initComponents();
        myInit();
    }

    private void myInit() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();

        int width = (int) (screenSize.width * 0.85);
        int height = (int) (screenSize.height * 0.85);

        int minWidth = 1024;
        int minHeight = 680;

        setSize(Math.max(width, minWidth), Math.max(height, minHeight));
        setMinimumSize(new Dimension(minWidth, minHeight));
        setLocationRelativeTo(null); // tetap di tengah layar

        sidebar.setOnNavigate(this::navigate);
        buildNavigation(sidebar);
        navigate("Dashboard");
    }

    private void buildNavigation(Sidebar sidebar) {
        sidebar.addGroup("Master Data");
        reg(sidebar, "\uD83C\uDFE0", "Dashboard", "Master Data", new DashboardPanel());
        reg(sidebar, "\uD83D\uDC65", "Data Pelanggan", "Master Data", new DataPelangganPanel());
        reg(sidebar, "\uD83C\uDF10", "Paket Internet", "Master Data", new PaketInternetPanel());
        reg(sidebar, "\uD83D\uDCE6", "Data Inventory Perangkat", "Master Data", new DataInventoryPerangkatPanel());
        reg(sidebar, "\uD83D\uDC77", "Data Teknisi", "Master Data", new DataTeknisiPanel());

        sidebar.addSpacer();
        sidebar.addGroup("Transaksi");
        reg(sidebar, "\uD83D\uDEE0", "Instalasi", "Transaksi", new InstalasiPanel());
        reg(sidebar, "\uD83D\uDED2", "Penjualan Perangkat", "Transaksi", new PenjualanPerangkatPanel());
        reg(sidebar, "\u26A0\uFE0F", "Gangguan", "Transaksi", new GangguanPanel());

        sidebar.addSpacer();
        sidebar.addGroup("Report");
        reg(sidebar, "\uD83D\uDCCA", "Report Data Pelanggan", "Report", new ReportDataPelangganPanel());
        reg(sidebar, "\uD83D\uDCCB", "Report Inventory Perangkat", "Report", new ReportInventoryPerangkatPanel());
        reg(sidebar, "\uD83D\uDCC8", "Report Instalasi", "Report", new ReportInstalasiPanel());
        reg(sidebar, "\uD83D\uDCC9", "Report Gangguan", "Report", new ReportGangguanPanel());
    }

    private void reg(Sidebar sidebar, String icon, String name, String group, JPanel panel) {
        sidebar.addItem(icon, name);
        contentPanel.add(panel, name);
        navItemToGroup.put(name, group);
    }

    void navigate(String page) {
        if (page.equals(currentActive)) return;
        headerTitleLabel.setText(navItemToGroup.getOrDefault(page, page));
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, page);
        currentActive = page;
    }

    String getCurrentActive() { return currentActive; }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidebar = new isp.operating.system.Sidebar();
        rightSide = new javax.swing.JPanel();
        topbar = new javax.swing.JPanel();
        headerTitleLabel = new javax.swing.JLabel();
        userPanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        avatar = new isp.operating.system.RoundedPanel(32, isp.operating.system.DesignConstants.PRIMARY_BLUE);
        contentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ISP Operating System");

        rightSide.setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        rightSide.setLayout(new java.awt.BorderLayout());

        topbar.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        topbar.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(241, 241, 241)), javax.swing.BorderFactory.createEmptyBorder(0, 32, 0, 32)));
        topbar.setPreferredSize(new java.awt.Dimension(1000, 64));
        topbar.setLayout(new java.awt.BorderLayout());

        headerTitleLabel.setFont(isp.operating.system.DesignConstants.FONT_HEADER);
        headerTitleLabel.setForeground(isp.operating.system.DesignConstants.TEXT_COLOR);
        headerTitleLabel.setText("Dashboard");
        topbar.add(headerTitleLabel, java.awt.BorderLayout.WEST);

        userPanel.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        userPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        jLabel1.setText("Admin User");
        userPanel.add(jLabel1);

        avatar.setPreferredSize(new java.awt.Dimension(32, 32));

        javax.swing.GroupLayout avatarLayout = new javax.swing.GroupLayout(avatar);
        avatar.setLayout(avatarLayout);
        avatarLayout.setHorizontalGroup(
            avatarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 32, Short.MAX_VALUE)
        );
        avatarLayout.setVerticalGroup(
            avatarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 32, Short.MAX_VALUE)
        );

        userPanel.add(avatar);

        topbar.add(userPanel, java.awt.BorderLayout.EAST);

        rightSide.add(topbar, java.awt.BorderLayout.NORTH);

        contentPanel.setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        contentPanel.setLayout(new java.awt.CardLayout());
        rightSide.add(contentPanel, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(sidebar, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(rightSide, javax.swing.GroupLayout.DEFAULT_SIZE, 1000, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(sidebar, javax.swing.GroupLayout.DEFAULT_SIZE, 800, Short.MAX_VALUE)
            .addComponent(rightSide, javax.swing.GroupLayout.DEFAULT_SIZE, 800, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private isp.operating.system.RoundedPanel avatar;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JLabel headerTitleLabel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel rightSide;
    private isp.operating.system.Sidebar sidebar;
    private javax.swing.JPanel topbar;
    private javax.swing.JPanel userPanel;
    // End of variables declaration//GEN-END:variables
}
