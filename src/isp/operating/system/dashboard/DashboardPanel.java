package isp.operating.system.dashboard;

import isp.operating.system.DesignConstants;
import isp.operating.system.RoundedPanel;

import javax.swing.*;

public class DashboardPanel extends javax.swing.JPanel {

    public DashboardPanel() {
        initComponents();
        loadData();
    }

    private void loadData() {
        try (java.sql.Connection conn = isp.operating.system.Koneksi.getConnection()) {
            // 1. Total Pelanggan Aktif
            try (java.sql.PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM data_pelanggan WHERE status_pelanggan = 'Aktif' AND (is_delete IS NULL OR is_delete = 0)");
                 java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) lblVal1.setText(String.format("%,d", rs.getInt(1)));
            }
            
            // 2. Total Gangguan Pending
            try (java.sql.PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM gangguan WHERE status_gangguan != 'Selesai' AND (is_delete IS NULL OR is_delete = 0)");
                 java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) lblVal2.setText(String.format("%,d", rs.getInt(1)));
            }
            
            // 3. Total Pendapatan
            long totalPendapatan = 0;
            try (java.sql.PreparedStatement ps = conn.prepareStatement("SELECT SUM(biaya_pemasangan) FROM installasi WHERE is_delete IS NULL OR is_delete = 0");
                 java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalPendapatan += rs.getLong(1);
            }
            try (java.sql.PreparedStatement ps = conn.prepareStatement("SELECT SUM(total_bayar) FROM transaksi_penjualan");
                 java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalPendapatan += rs.getLong(1);
            }
            lblVal3.setText(String.format("Rp %,d", totalPendapatan));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        welcomeLabel = new javax.swing.JLabel();
        card1 = new isp.operating.system.RoundedPanel(16, DesignConstants.SURFACE_COLOR);
        lblTitle1 = new javax.swing.JLabel();
        lblVal1 = new javax.swing.JLabel();
        card2 = new isp.operating.system.RoundedPanel(16, DesignConstants.SURFACE_COLOR);
        lblTitle2 = new javax.swing.JLabel();
        lblVal2 = new javax.swing.JLabel();
        card3 = new isp.operating.system.RoundedPanel(16, DesignConstants.SURFACE_COLOR);
        lblTitle3 = new javax.swing.JLabel();
        lblVal3 = new javax.swing.JLabel();

        setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));

        welcomeLabel.setFont(isp.operating.system.DesignConstants.FONT_HEADER);
        welcomeLabel.setForeground(isp.operating.system.DesignConstants.TEXT_COLOR);
        welcomeLabel.setText("Welcome back, Admin!");

        lblTitle1.setFont(isp.operating.system.DesignConstants.FONT_BODY);
        lblTitle1.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblTitle1.setText("Total Pelanggan");

        lblVal1.setFont(isp.operating.system.DesignConstants.FONT_HEADER);
        lblVal1.setText("1,284");

        javax.swing.GroupLayout card1Layout = new javax.swing.GroupLayout(card1);
        card1.setLayout(card1Layout);
        card1Layout.setHorizontalGroup(
            card1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(card1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(card1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblVal1)
                    .addComponent(lblTitle1))
                .addContainerGap(149, Short.MAX_VALUE))
        );
        card1Layout.setVerticalGroup(
            card1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(card1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblTitle1)
                .addGap(12, 12, 12)
                .addComponent(lblVal1)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        lblTitle2.setFont(isp.operating.system.DesignConstants.FONT_BODY);
        lblTitle2.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblTitle2.setText("Total Gangguan");

        lblVal2.setFont(isp.operating.system.DesignConstants.FONT_HEADER);
        lblVal2.setText("12");

        javax.swing.GroupLayout card2Layout = new javax.swing.GroupLayout(card2);
        card2.setLayout(card2Layout);
        card2Layout.setHorizontalGroup(
            card2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(card2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(card2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblVal2)
                    .addComponent(lblTitle2))
                .addContainerGap(157, Short.MAX_VALUE))
        );
        card2Layout.setVerticalGroup(
            card2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(card2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblTitle2)
                .addGap(12, 12, 12)
                .addComponent(lblVal2)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        lblTitle3.setFont(isp.operating.system.DesignConstants.FONT_BODY);
        lblTitle3.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblTitle3.setText("Total Pendapatan");

        lblVal3.setFont(isp.operating.system.DesignConstants.FONT_HEADER);
        lblVal3.setText("Rp 245.5M");

        javax.swing.GroupLayout card3Layout = new javax.swing.GroupLayout(card3);
        card3.setLayout(card3Layout);
        card3Layout.setHorizontalGroup(
            card3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(card3Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(card3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblVal3)
                    .addComponent(lblTitle3))
                .addContainerGap(141, Short.MAX_VALUE))
        );
        card3Layout.setVerticalGroup(
            card3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(card3Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblTitle3)
                .addGap(12, 12, 12)
                .addComponent(lblVal3)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(welcomeLabel)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(card1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)
                        .addComponent(card2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)
                        .addComponent(card3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(336, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(welcomeLabel)
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(card3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(card2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(card1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(382, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private isp.operating.system.RoundedPanel card1;
    private isp.operating.system.RoundedPanel card2;
    private isp.operating.system.RoundedPanel card3;
    private javax.swing.JLabel lblTitle1;
    private javax.swing.JLabel lblTitle2;
    private javax.swing.JLabel lblTitle3;
    private javax.swing.JLabel lblVal1;
    private javax.swing.JLabel lblVal2;
    private javax.swing.JLabel lblVal3;
    private javax.swing.JLabel welcomeLabel;
    // End of variables declaration//GEN-END:variables
}
