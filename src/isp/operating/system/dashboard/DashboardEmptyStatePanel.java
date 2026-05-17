package isp.operating.system.dashboard;

import isp.operating.system.DesignConstants;

public class DashboardEmptyStatePanel extends javax.swing.JPanel {
    public DashboardEmptyStatePanel() {
        initComponents();
        setOpaque(false);
    }

    public void showMessage(String titleText, String subtitleText) {
        lblTitle.setText(titleText);
        lblSubtitle.setText(subtitleText);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();

        lblTitle.setFont(DesignConstants.FONT_BODY);
        lblTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblTitle.setText("Judul Empty State");

        lblSubtitle.setFont(DesignConstants.FONT_SMALL);
        lblSubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblSubtitle.setText("Subjudul empty state");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTitle)
            .addComponent(lblSubtitle)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblTitle)
                .addGap(6, 6, 6)
                .addComponent(lblSubtitle))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    // End of variables declaration//GEN-END:variables
}
