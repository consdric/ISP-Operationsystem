package isp.operating.system.dashboard;

import isp.operating.system.DesignConstants;

import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.Color;

public class DashboardTechItemPanel extends javax.swing.JPanel {
    public DashboardTechItemPanel() {
        initComponents();
        setOpaque(false);
        progressBar.setUI(new BasicProgressBarUI() {
            @Override
            protected Color getSelectionBackground() { return new Color(0, 0, 0, 0); }

            @Override
            protected Color getSelectionForeground() { return new Color(0, 0, 0, 0); }
        });
    }

    public void showItem(String techName, int totalTask, int maxTask) {
        lblName.setText(techName);
        lblTotal.setText(totalTask + " task");
        progressBar.setMaximum(Math.max(maxTask, 1));
        progressBar.setValue(totalTask);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblName = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        progressBar = new javax.swing.JProgressBar();

        lblName.setFont(DesignConstants.FONT_BODY);
        lblName.setForeground(DesignConstants.TEXT_COLOR);
        lblName.setText("Nama Teknisi");

        lblTotal.setFont(new java.awt.Font("SansSerif", 1, 11)); // NOI18N
        lblTotal.setForeground(DesignConstants.TEXT_MUTED);
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotal.setText("0 task");

        progressBar.setForeground(DesignConstants.PRIMARY_BLUE);
        progressBar.setBorderPainted(false);
        progressBar.setStringPainted(false);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblName)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 127, Short.MAX_VALUE)
                .addComponent(lblTotal))
            .addComponent(progressBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblName)
                    .addComponent(lblTotal))
                .addGap(6, 6, 6)
                .addComponent(progressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JProgressBar progressBar;
    // End of variables declaration//GEN-END:variables
}
