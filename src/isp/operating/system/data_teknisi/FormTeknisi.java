package isp.operating.system.data_teknisi;

import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class FormTeknisi extends JDialog {
    private final Teknisi existing;
    private final List<Teknisi> dataList;
    private final Runnable onSave;

    public FormTeknisi(Frame owner, Teknisi teknisi, java.util.List<Teknisi> dataList, Runnable onSave) {
        super(owner, teknisi == null ? "Tambah Teknisi" : "Ubah Teknisi", true);
        this.existing = teknisi;
        this.dataList = dataList;
        this.onSave = onSave;

        initComponents();
        myInit();
    }

    private void myInit() {
        getContentPane().setBackground(DesignConstants.SURFACE_COLOR);
        
        styleLabel(lNama);
        styleField(fNama);

        styleLabel(lTelp);
        styleField(fTelp);

        styleLabel(lAlamat);
        styleField(fAlamat);

        styleLabel(lEmail);
        styleField(fEmail);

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
            fTelp.setText(existing.getNomorTelepon());
            fAlamat.setText(existing.getAlamat());
            fEmail.setText(existing.getEmail());
        }

        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void styleLabel(JLabel lbl) {
        lbl.setFont(DesignConstants.FONT_LABEL);
        lbl.setForeground(DesignConstants.TEXT_MUTED);
    }

    private void styleField(JTextField fld) {
        fld.setPreferredSize(new Dimension(300, 36));
        fld.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignConstants.INPUT_BORDER),
            new EmptyBorder(8, 8, 8, 8)
        ));
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lNama = new javax.swing.JLabel();
        fNama = new javax.swing.JTextField();
        lTelp = new javax.swing.JLabel();
        fTelp = new javax.swing.JTextField();
        lAlamat = new javax.swing.JLabel();
        fAlamat = new javax.swing.JTextField();
        lEmail = new javax.swing.JLabel();
        fEmail = new javax.swing.JTextField();
        btnCancel = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        lNama.setText("Nama Lengkap");

        lTelp.setText("No Telepon");

        lAlamat.setText("Alamat");

        lEmail.setText("Email");

        btnCancel.setText("Batal");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });

        btnSave.setText("Simpan");
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lNama, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(fNama)
                    .addComponent(lTelp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(fTelp)
                    .addComponent(lAlamat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(fAlamat)
                    .addComponent(lEmail, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(fEmail)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnCancel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSave)))
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lNama)
                .addGap(4, 4, 4)
                .addComponent(fNama, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lTelp)
                .addGap(4, 4, 4)
                .addComponent(fTelp, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lAlamat)
                .addGap(4, 4, 4)
                .addComponent(fAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lEmail)
                .addGap(4, 4, 4)
                .addComponent(fEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        String nama = fNama.getText().trim();
        String telp = fTelp.getText().trim();
        String alamat = fAlamat.getText().trim();
        String email = fEmail.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection conn = Koneksi.getConnection();
            if (existing != null) {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE data_teknisi SET nama = ?, nomor_telepon = ?, alamat = ?, email = ? WHERE id = ?");
                ps.setString(1, nama);
                ps.setString(2, telp);
                ps.setString(3, alamat);
                ps.setString(4, email);
                ps.setInt(5, existing.getId());
                ps.executeUpdate();
                ps.close();
            } else {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO data_teknisi (nama, nomor_telepon, alamat, email) VALUES (?, ?, ?, ?)");
                ps.setString(1, nama);
                ps.setString(2, telp);
                ps.setString(3, alamat);
                ps.setString(4, email);
                ps.executeUpdate();
                ps.close();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (onSave != null) onSave.run();
        dispose();
    }//GEN-LAST:event_btnSaveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private javax.swing.JTextField fAlamat;
    private javax.swing.JTextField fEmail;
    private javax.swing.JTextField fNama;
    private javax.swing.JTextField fTelp;
    private javax.swing.JLabel lAlamat;
    private javax.swing.JLabel lEmail;
    private javax.swing.JLabel lNama;
    private javax.swing.JLabel lTelp;
    // End of variables declaration//GEN-END:variables
}