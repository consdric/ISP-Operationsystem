package isp.operating.system;

import isp.operating.system.dashboard.DashboardPanel;
import isp.operating.system.data_pelanggan.DataPelangganPanel;
import isp.operating.system.data_inventory_perangkat.DataInventoryPerangkatPanel;
import isp.operating.system.data_teknisi.DataTeknisiPanel;
import isp.operating.system.gangguan.GangguanPanel;
import isp.operating.system.instalasi.InstalasiPanel;
import isp.operating.system.login.LoginFrame;
import isp.operating.system.paket_internet.PaketInternetPanel;
import isp.operating.system.penjualan_perangkat.PenjualanPerangkatPanel;
import isp.operating.system.report_data_pelanggan.ReportDataPelangganPanel;
import isp.operating.system.report_inventory_perangkat.ReportInventoryPerangkatPanel;
import isp.operating.system.report_instalasi.ReportInstalasiPanel;
import isp.operating.system.report_gangguan.ReportGangguanPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends javax.swing.JFrame {
    private final Map<String, JButton> menuButtons = new HashMap<>();
    private final Map<String, JPanel> pages = new HashMap<>();
    private String currentPage = "";

    public MainFrame() {
        initComponents();
        initFrame();
    }

    private void initFrame() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();

        int width = (int) (screenSize.width * 0.85);
        int height = (int) (screenSize.height * 0.85);

        int minWidth = 1024;
        int minHeight = 680;

        setSize(Math.max(width, minWidth), Math.max(height, minHeight));
        setMinimumSize(new Dimension(minWidth, minHeight));
        setLocationRelativeTo(null);

        initMenuButtons();
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerPages();
        showPage("Dashboard");
    }

    private void initMenuButtons() {
        registerMenuButton(btnDashboard, "Dashboard");
        registerMenuButton(btnPelanggan, "Data Pelanggan");
        registerMenuButton(btnPaketInternet, "Paket Internet");
        registerMenuButton(btnInventory, "Data Inventory Perangkat");
        registerMenuButton(btnTeknisi, "Data Teknisi");
        registerMenuButton(btnInstalasi, "Instalasi");
        registerMenuButton(btnPenjualan, "Penjualan Perangkat");
        registerMenuButton(btnGangguan, "Gangguan");
        registerMenuButton(btnReportPelanggan, "Report Data Pelanggan");
        registerMenuButton(btnReportInventory, "Report Inventory Perangkat");
        registerMenuButton(btnReportInstalasi, "Report Instalasi");
        registerMenuButton(btnReportGangguan, "Report Gangguan");
    }

    private void registerPages() {
        reg("Dashboard", new DashboardPanel());
        reg("Data Pelanggan", new DataPelangganPanel());
        reg("Paket Internet", new PaketInternetPanel());
        reg("Data Inventory Perangkat", new DataInventoryPerangkatPanel());
        reg("Data Teknisi", new DataTeknisiPanel());
        reg("Instalasi", new InstalasiPanel());
        reg("Penjualan Perangkat", new PenjualanPerangkatPanel());
        reg("Gangguan", new GangguanPanel());
        reg("Report Data Pelanggan", new ReportDataPelangganPanel());
        reg("Report Inventory Perangkat", new ReportInventoryPerangkatPanel());
        reg("Report Instalasi", new ReportInstalasiPanel());
        reg("Report Gangguan", new ReportGangguanPanel());
    }

    private void registerMenuButton(JButton button, String pageName) {
        menuButtons.put(pageName, button);
        styleMenuButton(button);
        button.addActionListener(e -> showPage(pageName));
    }

    private void reg(String name, JPanel panel) {
        pages.put(name, panel);
        contentPanel.add(panel, name);
    }

    private void showPage(String page) {
        if (page.equals(currentPage)) {
            refreshPage(page);
            return;
        }

        headerTitleLabel.setText(page);
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, page);
        refreshPage(page);
        setActiveMenu(page);
        currentPage = page;
    }

    private void refreshPage(String page) {
        JPanel panel = pages.get(page);
        if (panel instanceof RefreshablePanel) {
            ((RefreshablePanel) panel).refreshPage();
        }
    }

    private void styleMenuButton(JButton button) {
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
        button.setBackground(DesignConstants.PRIMARY_BLUE);
        button.setForeground(DesignConstants.SIDEBAR_TEXT_COLOR);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(DesignConstants.FONT_BODY);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void setActiveMenu(String page) {
        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {
            JButton button = entry.getValue();
            boolean active = entry.getKey().equals(page);
            button.setBackground(active ? DesignConstants.ACTIVE_COLOR : DesignConstants.PRIMARY_BLUE);
        }
    }

    private void logout() {
        int jawaban = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin logout?",
            "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (jawaban != JOptionPane.YES_OPTION) {
            return;
        }

        // Halaman login dibuka lebih dulu supaya aplikasi tidak tertutup saat semua jendela lain ditutup.
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);

        // Tutup frame utama beserta jendela lain milik sesi ini (misal preview laporan Jasper).
        for (Window window : Window.getWindows()) {
            if (window != loginFrame && window.isDisplayable()) {
                window.dispose();
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        menuPanel = new javax.swing.JPanel();
        brandPanel = new javax.swing.JPanel();
        brandLabel = new javax.swing.JLabel();
        menuScrollPane = new javax.swing.JScrollPane();
        menuContainer = new javax.swing.JPanel();
        lblMasterData = new javax.swing.JLabel();
        btnDashboard = new javax.swing.JButton();
        btnPelanggan = new javax.swing.JButton();
        btnPaketInternet = new javax.swing.JButton();
        btnInventory = new javax.swing.JButton();
        btnTeknisi = new javax.swing.JButton();
        lblTransaksi = new javax.swing.JLabel();
        btnInstalasi = new javax.swing.JButton();
        btnPenjualan = new javax.swing.JButton();
        btnGangguan = new javax.swing.JButton();
        lblReport = new javax.swing.JLabel();
        btnReportPelanggan = new javax.swing.JButton();
        btnReportInventory = new javax.swing.JButton();
        btnReportInstalasi = new javax.swing.JButton();
        btnReportGangguan = new javax.swing.JButton();
        rightSide = new javax.swing.JPanel();
        topbar = new javax.swing.JPanel();
        headerTitleLabel = new javax.swing.JLabel();
        userPanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        avatar = new isp.operating.system.RoundedPanel(32, isp.operating.system.DesignConstants.PRIMARY_BLUE);
        btnLogout = new javax.swing.JButton();
        contentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ISP Operating System");

        menuPanel.setBackground(isp.operating.system.DesignConstants.PRIMARY_BLUE);
        menuPanel.setPreferredSize(new java.awt.Dimension(280, 800));

        brandPanel.setBackground(isp.operating.system.DesignConstants.PRIMARY_BLUE);
        brandPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(32, 24, 24, 24));
        brandPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));

        brandLabel.setFont(isp.operating.system.DesignConstants.FONT_BRAND);
        brandLabel.setForeground(isp.operating.system.DesignConstants.SIDEBAR_TEXT_COLOR);
        brandLabel.setText("<html>ISP<br/>Operating System</html>");
        brandPanel.add(brandLabel);

        menuScrollPane.setBorder(null);
        menuScrollPane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        menuContainer.setBackground(isp.operating.system.DesignConstants.PRIMARY_BLUE);
        menuContainer.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 24, 16));
        menuContainer.setLayout(new javax.swing.BoxLayout(menuContainer, javax.swing.BoxLayout.Y_AXIS));

        lblMasterData.setFont(new java.awt.Font("SansSerif", 1, 11)); // NOI18N
        lblMasterData.setForeground(new java.awt.Color(255, 255, 255));
        lblMasterData.setText("MASTER DATA");
        lblMasterData.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        menuContainer.add(lblMasterData);

        btnDashboard.setText("\uD83C\uDFE0  Dashboard");
        btnDashboard.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnDashboard.setContentAreaFilled(false);
        btnDashboard.setOpaque(true);
        menuContainer.add(btnDashboard);

        btnPelanggan.setText("\uD83D\uDC65  Data Pelanggan");
        btnPelanggan.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnPelanggan.setContentAreaFilled(false);
        btnPelanggan.setOpaque(true);
        menuContainer.add(btnPelanggan);

        btnPaketInternet.setText("\uD83C\uDF10  Paket Internet");
        btnPaketInternet.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnPaketInternet.setContentAreaFilled(false);
        btnPaketInternet.setOpaque(true);
        menuContainer.add(btnPaketInternet);

        btnInventory.setText("\uD83D\uDCE6  Data Inventory Perangkat");
        btnInventory.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnInventory.setContentAreaFilled(false);
        btnInventory.setOpaque(true);
        menuContainer.add(btnInventory);

        btnTeknisi.setText("\uD83D\uDC77  Data Teknisi");
        btnTeknisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnTeknisi.setContentAreaFilled(false);
        btnTeknisi.setOpaque(true);
        menuContainer.add(btnTeknisi);

        lblTransaksi.setFont(new java.awt.Font("SansSerif", 1, 11)); // NOI18N
        lblTransaksi.setForeground(new java.awt.Color(255, 255, 255));
        lblTransaksi.setText("TRANSAKSI");
        lblTransaksi.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 8, 8, 8));
        menuContainer.add(lblTransaksi);

        btnInstalasi.setText("\uD83D\uDEE0  Instalasi");
        btnInstalasi.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnInstalasi.setContentAreaFilled(false);
        btnInstalasi.setOpaque(true);
        menuContainer.add(btnInstalasi);

        btnPenjualan.setText("\uD83D\uDED2  Penjualan Perangkat");
        btnPenjualan.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnPenjualan.setContentAreaFilled(false);
        btnPenjualan.setOpaque(true);
        menuContainer.add(btnPenjualan);

        btnGangguan.setText("\u26A0\uFE0F  Gangguan");
        btnGangguan.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnGangguan.setContentAreaFilled(false);
        btnGangguan.setOpaque(true);
        menuContainer.add(btnGangguan);

        lblReport.setFont(new java.awt.Font("SansSerif", 1, 11)); // NOI18N
        lblReport.setForeground(new java.awt.Color(255, 255, 255));
        lblReport.setText("REPORT");
        lblReport.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 8, 8, 8));
        menuContainer.add(lblReport);

        btnReportPelanggan.setText("\uD83D\uDCCA  Report Data Pelanggan");
        btnReportPelanggan.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnReportPelanggan.setContentAreaFilled(false);
        btnReportPelanggan.setOpaque(true);
        menuContainer.add(btnReportPelanggan);

        btnReportInventory.setText("\uD83D\uDCCB  Report Inventory Perangkat");
        btnReportInventory.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnReportInventory.setContentAreaFilled(false);
        btnReportInventory.setOpaque(true);
        menuContainer.add(btnReportInventory);

        btnReportInstalasi.setText("\uD83D\uDCC8  Report Instalasi");
        btnReportInstalasi.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnReportInstalasi.setContentAreaFilled(false);
        btnReportInstalasi.setOpaque(true);
        menuContainer.add(btnReportInstalasi);

        btnReportGangguan.setText("\uD83D\uDCC9  Report Gangguan");
        btnReportGangguan.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnReportGangguan.setContentAreaFilled(false);
        btnReportGangguan.setOpaque(true);
        menuContainer.add(btnReportGangguan);

        menuScrollPane.setViewportView(menuContainer);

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

        btnLogout.setBackground(new java.awt.Color(254, 226, 226));
        btnLogout.setFont(isp.operating.system.DesignConstants.FONT_BUTTON);
        btnLogout.setForeground(isp.operating.system.DesignConstants.DANGER_COLOR);
        btnLogout.setText("Logout");
        btnLogout.setToolTipText("Keluar dan kembali ke halaman login");
        btnLogout.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btnLogout.setFocusPainted(false);
        btnLogout.setOpaque(true);
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        userPanel.add(btnLogout);

        topbar.add(userPanel, java.awt.BorderLayout.EAST);

        rightSide.add(topbar, java.awt.BorderLayout.NORTH);

        contentPanel.setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        contentPanel.setLayout(new java.awt.CardLayout());
        rightSide.add(contentPanel, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout menuPanelLayout = new javax.swing.GroupLayout(menuPanel);
        menuPanel.setLayout(menuPanelLayout);
        menuPanelLayout.setHorizontalGroup(
            menuPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(brandPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
            .addComponent(menuScrollPane)
        );
        menuPanelLayout.setVerticalGroup(
            menuPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(menuPanelLayout.createSequentialGroup()
                .addComponent(brandPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(menuScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 688, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(menuPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(rightSide, javax.swing.GroupLayout.DEFAULT_SIZE, 1000, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(menuPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 800, Short.MAX_VALUE)
            .addComponent(rightSide, javax.swing.GroupLayout.DEFAULT_SIZE, 800, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        logout();
    }//GEN-LAST:event_btnLogoutActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private isp.operating.system.RoundedPanel avatar;
    private javax.swing.JLabel brandLabel;
    private javax.swing.JPanel brandPanel;
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnGangguan;
    private javax.swing.JButton btnInstalasi;
    private javax.swing.JButton btnInventory;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPaketInternet;
    private javax.swing.JButton btnPelanggan;
    private javax.swing.JButton btnPenjualan;
    private javax.swing.JButton btnReportGangguan;
    private javax.swing.JButton btnReportInstalasi;
    private javax.swing.JButton btnReportInventory;
    private javax.swing.JButton btnReportPelanggan;
    private javax.swing.JButton btnTeknisi;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JLabel headerTitleLabel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel lblMasterData;
    private javax.swing.JLabel lblReport;
    private javax.swing.JLabel lblTransaksi;
    private javax.swing.JPanel menuContainer;
    private javax.swing.JPanel menuPanel;
    private javax.swing.JScrollPane menuScrollPane;
    private javax.swing.JPanel rightSide;
    private javax.swing.JPanel topbar;
    private javax.swing.JPanel userPanel;
    // End of variables declaration//GEN-END:variables
}
