package isp.operating.system.paket_internet;

import isp.operating.system.DesignConstants;

import javax.swing.BorderFactory;
import java.awt.Color;
import java.util.function.Consumer;

public class PaketInternetCardPanel extends javax.swing.JPanel {
    private PaketInternet paket;
    private Consumer<PaketInternet> onEdit;
    private Consumer<PaketInternet> onDelete;

    public PaketInternetCardPanel() {
        initComponents();
        setupCard();
    }

    private void setupCard() {
        btnEdit.setFocusPainted(false);
        btnEdit.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        btnEdit.setOpaque(true);
        btnDelete.setFocusPainted(false);
        btnDelete.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        btnDelete.setOpaque(true);
    }

    public void showPaketData(PaketInternet paket, Color accentColor) {
        this.paket = paket;
        stripePanel.setBackground(accentColor);
        lblBadge.setForeground(accentColor);
        lblKecepatan.setForeground(accentColor);
        lblBadge.setText(paket.getBadgeText());
        lblNama.setText(paket.getNama());
        lblKecepatan.setText(paket.getKecepatan() + " Mbps");
        lblDeskripsi.setText("<html>" + paket.getDeskripsi() + "</html>");
        lblHarga.setText(paket.getHargaDisplay() + "/bulan");
    }

    public void setOnEdit(Consumer<PaketInternet> onEdit) {
        this.onEdit = onEdit;
    }

    public void setOnDelete(Consumer<PaketInternet> onDelete) {
        this.onDelete = onDelete;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        cardPanel = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        stripePanel = new javax.swing.JPanel();
        contentPanel = new javax.swing.JPanel();
        lblBadge = new javax.swing.JLabel();
        lblNama = new javax.swing.JLabel();
        lblKecepatan = new javax.swing.JLabel();
        lblDeskripsi = new javax.swing.JLabel();
        lblHarga = new javax.swing.JLabel();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();

        setOpaque(false);

        cardPanel.setBackground(DesignConstants.SURFACE_COLOR);

        stripePanel.setBackground(DesignConstants.PRIMARY_BLUE);

        javax.swing.GroupLayout stripePanelLayout = new javax.swing.GroupLayout(stripePanel);
        stripePanel.setLayout(stripePanelLayout);
        stripePanelLayout.setHorizontalGroup(
            stripePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 320, Short.MAX_VALUE)
        );
        stripePanelLayout.setVerticalGroup(
            stripePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 6, Short.MAX_VALUE)
        );

        contentPanel.setBackground(DesignConstants.SURFACE_COLOR);
        contentPanel.setBorder(new javax.swing.border.EmptyBorder(20, 20, 20, 20));

        lblBadge.setFont(DesignConstants.FONT_SMALL);
        lblBadge.setForeground(DesignConstants.PRIMARY_BLUE);
        lblBadge.setText("0 Mbps");

        lblNama.setFont(DesignConstants.FONT_HEADER);
        lblNama.setForeground(DesignConstants.TEXT_COLOR);
        lblNama.setText("Nama Paket");

        lblKecepatan.setFont(DesignConstants.FONT_TITLE);
        lblKecepatan.setForeground(DesignConstants.PRIMARY_BLUE);
        lblKecepatan.setText("0 Mbps");

        lblDeskripsi.setFont(DesignConstants.FONT_BODY);
        lblDeskripsi.setForeground(DesignConstants.TEXT_MUTED);
        lblDeskripsi.setText("Deskripsi paket internet");
        lblDeskripsi.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        lblHarga.setFont(DesignConstants.FONT_LABEL);
        lblHarga.setForeground(DesignConstants.TEXT_COLOR);
        lblHarga.setText("Rp0/bulan");

        btnEdit.setBackground(new java.awt.Color(219, 234, 254));
        btnEdit.setFont(DesignConstants.FONT_SMALL);
        btnEdit.setForeground(new java.awt.Color(37, 99, 235));
        btnEdit.setText("Ubah");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });

        btnDelete.setBackground(new java.awt.Color(254, 226, 226));
        btnDelete.setFont(DesignConstants.FONT_SMALL);
        btnDelete.setForeground(DesignConstants.DANGER_COLOR);
        btnDelete.setText("Hapus");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout contentPanelLayout = new javax.swing.GroupLayout(contentPanel);
        contentPanel.setLayout(contentPanelLayout);
        contentPanelLayout.setHorizontalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblBadge)
            .addComponent(lblNama)
            .addComponent(lblKecepatan)
            .addComponent(lblDeskripsi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblHarga)
            .addGroup(contentPanelLayout.createSequentialGroup()
                .addComponent(btnEdit)
                .addGap(8, 8, 8)
                .addComponent(btnDelete)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        contentPanelLayout.setVerticalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(contentPanelLayout.createSequentialGroup()
                .addComponent(lblBadge)
                .addGap(8, 8, 8)
                .addComponent(lblNama)
                .addGap(12, 12, 12)
                .addComponent(lblKecepatan)
                .addGap(8, 8, 8)
                .addComponent(lblDeskripsi, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 24, Short.MAX_VALUE)
                .addComponent(lblHarga)
                .addGap(12, 12, 12)
                .addGroup(contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        javax.swing.GroupLayout cardPanelLayout = new javax.swing.GroupLayout(cardPanel);
        cardPanel.setLayout(cardPanelLayout);
        cardPanelLayout.setHorizontalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(stripePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addComponent(stripePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        if (onEdit != null && paket != null) {
            onEdit.accept(paket);
        }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        if (onDelete != null && paket != null) {
            onDelete.accept(paket);
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnEdit;
    private isp.operating.system.RoundedPanel cardPanel;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JLabel lblBadge;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblHarga;
    private javax.swing.JLabel lblKecepatan;
    private javax.swing.JLabel lblNama;
    private javax.swing.JPanel stripePanel;
    // End of variables declaration//GEN-END:variables
}
