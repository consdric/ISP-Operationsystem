package isp.operating.system.dashboard;

import isp.operating.system.DesignConstants;

import java.awt.Color;

public class DashboardStockItemPanel extends javax.swing.JPanel {
    public DashboardStockItemPanel() {
        initComponents();
        setOpaque(false);
    }

    public void showItem(String itemName, int stock) {
        lblName.setText(itemName);
        lblStock.setText("Sisa " + stock + " unit");

        if (stock < 3) {
            lblStock.setBackground(new Color(254, 226, 226));
            lblStock.setForeground(DesignConstants.DANGER_COLOR);
        } else {
            lblStock.setBackground(new Color(255, 247, 237));
            lblStock.setForeground(DesignConstants.WARNING_COLOR);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblName = new javax.swing.JLabel();
        lblStock = new javax.swing.JLabel();
        separator = new javax.swing.JSeparator();

        lblName.setFont(DesignConstants.FONT_BODY);
        lblName.setForeground(DesignConstants.TEXT_COLOR);
        lblName.setText("Nama Barang");

        lblStock.setFont(new java.awt.Font("SansSerif", 1, 11)); // NOI18N
        lblStock.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStock.setText("Sisa 0 unit");
        lblStock.setOpaque(true);

        separator.setForeground(DesignConstants.BORDER_COLOR);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblName)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 111, Short.MAX_VALUE)
                .addComponent(lblStock, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addComponent(separator)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblName, javax.swing.GroupLayout.DEFAULT_SIZE, 24, Short.MAX_VALUE)
                    .addComponent(lblStock, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10, 10, 10)
                .addComponent(separator, javax.swing.GroupLayout.PREFERRED_SIZE, 1, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblStock;
    private javax.swing.JSeparator separator;
    // End of variables declaration//GEN-END:variables
}
