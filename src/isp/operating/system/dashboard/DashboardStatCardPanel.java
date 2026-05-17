package isp.operating.system.dashboard;

import isp.operating.system.DesignConstants;

import javax.swing.SwingConstants;
import java.awt.Color;

public class DashboardStatCardPanel extends javax.swing.JPanel {
    public DashboardStatCardPanel() {
        initComponents();
        setOpaque(false);
    }

    public void showCard(String iconText, String titleText, String valueText, Color accentColor, Color softColor) {
        lblIcon.setText(iconText);
        lblIcon.setForeground(accentColor);
        lblIcon.setBackground(softColor);
        lblTitle.setText(titleText);
        lblValue.setText(valueText);
        lblFooter.setForeground(accentColor.darker());
    }

    public void setValueText(String valueText) {
        lblValue.setText(valueText);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        cardPanel = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblIcon = new javax.swing.JLabel();
        lblTitle = new javax.swing.JLabel();
        lblValue = new javax.swing.JLabel();
        lblFooter = new javax.swing.JLabel();

        cardPanel.setBackground(DesignConstants.SURFACE_COLOR);
        cardPanel.setBorder(new javax.swing.border.EmptyBorder(18, 18, 18, 18));
        cardPanel.setPreferredSize(new java.awt.Dimension(220, 148));

        lblIcon.setBackground(new java.awt.Color(239, 246, 255));
        lblIcon.setFont(new java.awt.Font("SansSerif", 0, 24)); // NOI18N
        lblIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIcon.setText("👥");
        lblIcon.setOpaque(true);
        lblIcon.setPreferredSize(new java.awt.Dimension(48, 48));

        lblTitle.setFont(DesignConstants.FONT_SMALL);
        lblTitle.setForeground(DesignConstants.TEXT_MUTED);
        lblTitle.setText("Judul Statistik");

        lblValue.setFont(new java.awt.Font("SansSerif", 1, 22)); // NOI18N
        lblValue.setForeground(DesignConstants.TEXT_COLOR);
        lblValue.setText("...");

        lblFooter.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        lblFooter.setText("Data diperbarui saat dashboard dibuka");

        javax.swing.GroupLayout cardPanelLayout = new javax.swing.GroupLayout(cardPanel);
        cardPanel.setLayout(cardPanelLayout);
        cardPanelLayout.setHorizontalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTitle)
                    .addComponent(lblValue)
                    .addComponent(lblFooter))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblTitle)
                .addGap(6, 6, 6)
                .addComponent(lblValue)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblFooter))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private isp.operating.system.RoundedPanel cardPanel;
    private javax.swing.JLabel lblFooter;
    private javax.swing.JLabel lblIcon;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblValue;
    // End of variables declaration//GEN-END:variables
}
