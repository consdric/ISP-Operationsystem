package isp.operating.system.paket_internet;

import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class FormPaketInternet extends javax.swing.JDialog {
    private final PaketInternet existing;
    private final List<PaketInternet> dataList;
    private final Runnable onSave;

    public FormPaketInternet(Frame owner, PaketInternet paket, List<PaketInternet> dataList, Runnable onSave) {
        super(owner, paket == null ? "Tambah Paket Baru" : "Ubah Paket Internet", true);
        this.existing = paket;
        this.dataList = dataList;
        this.onSave = onSave;

        initComponents();
        myInit();
    }

    private void myInit() {
        mainPanel.setBackground(DesignConstants.SURFACE_COLOR);
        mainPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        styleLabel(lblNama);
        styleLabel(lblKecepatan);
        styleLabel(lblHarga);
        styleLabel(lblDeskripsi);

        styleField(fNama);
        styleField(fKecepatan);
        styleField(fHarga);
        styleField(fDeskripsi);

        btnCancel.setFont(DesignConstants.FONT_BUTTON);
        btnCancel.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnCancel.setFocusPainted(false);

        btnSave.setFont(DesignConstants.FONT_BUTTON);
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(DesignConstants.PRIMARY_BLUE);
        btnSave.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnSave.setFocusPainted(false);
        btnSave.setOpaque(true);

        if (existing != null) {
            fNama.setText(existing.getNama());
            fKecepatan.setText(existing.getKecepatan());
            fHarga.setText(existing.getHarga());
            fDeskripsi.setText(existing.getDeskripsi());
        }

        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void styleLabel(JLabel l) {
        l.setFont(DesignConstants.FONT_LABEL);
        l.setForeground(DesignConstants.TEXT_MUTED);
    }

    private void styleField(JTextField f) {
        f.setFont(DesignConstants.FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignConstants.INPUT_BORDER),
            new EmptyBorder(8, 8, 8, 8)
        ));
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        lblNama = new javax.swing.JLabel();
        fNama = new javax.swing.JTextField();
        lblKecepatan = new javax.swing.JLabel();
        fKecepatan = new javax.swing.JTextField();
        lblHarga = new javax.swing.JLabel();
        fHarga = new javax.swing.JTextField();
        lblDeskripsi = new javax.swing.JLabel();
        fDeskripsi = new javax.swing.JTextField();
        btnSave = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblNama.setText("Nama Paket");

        lblKecepatan.setText("Kecepatan (Mbps)");

        lblHarga.setText("Harga Bulanan (Rp)");

        lblDeskripsi.setText("Deskripsi");

        btnSave.setText("Simpan");
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });

        btnCancel.setText("Batal");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNama)
                            .addComponent(fNama, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblKecepatan)
                            .addComponent(fKecepatan, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblHarga)
                            .addComponent(fHarga, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDeskripsi)
                            .addComponent(fDeskripsi, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(24, 24, 24))
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnCancel)
                        .addGap(8, 8, 8)
                        .addComponent(btnSave)
                        .addGap(24, 24, 24))))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lblNama)
                .addGap(4, 4, 4)
                .addComponent(fNama, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblKecepatan)
                .addGap(4, 4, 4)
                .addComponent(fKecepatan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblHarga)
                .addGap(4, 4, 4)
                .addComponent(fHarga, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblDeskripsi)
                .addGap(4, 4, 4)
                .addComponent(fDeskripsi, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        String nama = fNama.getText().trim();
        String kecepatan = fKecepatan.getText().trim();
        String hargaRaw = fHarga.getText().trim();
        String hargaClean = hargaRaw.replaceAll("[^0-9]", "");
        String deskripsi = fDeskripsi.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama paket tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection conn = Koneksi.getConnection();
            if (existing != null) {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE data_paket_internet SET nama = ?, kecepatan_internet = ?, harga = ?, deskripsi = ? WHERE id = ?");
                ps.setString(1, nama);
                ps.setString(2, kecepatan);
                ps.setString(3, hargaClean);
                ps.setString(4, deskripsi);
                ps.setInt(5, existing.getId());
                ps.executeUpdate();
                ps.close();
            } else {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO data_paket_internet (nama, kecepatan_internet, harga, deskripsi) VALUES (?, ?, ?, ?)");
                ps.setString(1, nama);
                ps.setString(2, kecepatan);
                ps.setString(3, hargaClean);
                ps.setString(4, deskripsi);
                ps.executeUpdate();
                ps.close();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            return;
        }
        onSave.run();
        dispose();
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private javax.swing.JTextField fDeskripsi;
    private javax.swing.JTextField fHarga;
    private javax.swing.JTextField fKecepatan;
    private javax.swing.JTextField fNama;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblHarga;
    private javax.swing.JLabel lblKecepatan;
    private javax.swing.JLabel lblNama;
    private javax.swing.JPanel mainPanel;
    // End of variables declaration//GEN-END:variables
}
