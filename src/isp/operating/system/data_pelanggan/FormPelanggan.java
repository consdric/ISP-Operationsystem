package isp.operating.system.data_pelanggan;

import isp.operating.system.DesignConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

public class FormPelanggan extends javax.swing.JDialog {
    private final PelangganRepository pelangganRepository = new PelangganRepository();
    private final Pelanggan pelangganLama;
    private final Runnable setelahSimpan;

    public FormPelanggan(java.awt.Frame owner, Pelanggan pelanggan, Runnable onSave) {
        super(owner, pelanggan == null ? "Tambah Pelanggan Baru" : "Ubah Data Pelanggan", true);
        this.pelangganLama = pelanggan;
        this.setelahSimpan = onSave;

        initComponents();
        setupForm();
    }

    private void setupForm() {
        getContentPane().setBackground(DesignConstants.SURFACE_COLOR);
        setupStatusOptions();
        setupInputFields();
        fillForm();
        setupButtons();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void setupStatusOptions() {
        cmbStatus.setModel(new DefaultComboBoxModel<>(new String[]{"Aktif", "Nonaktif"}));
    }

    private void setupInputFields() {
        JTextField[] fields = {txtNama, txtEmail, txtTelepon, txtAlamat};
        for (JTextField field : fields) {
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignConstants.INPUT_BORDER),
                new EmptyBorder(8, 8, 8, 8)
            ));
        }
    }

    private void setupButtons() {
        btnSave.setBackground(DesignConstants.PRIMARY_BLUE);
        btnSave.setForeground(Color.WHITE);
    }

    private void fillForm() {
        if (pelangganLama == null) {
            return;
        }

        txtNama.setText(pelangganLama.getNama());
        txtEmail.setText(pelangganLama.getEmail());
        txtTelepon.setText(pelangganLama.getNoTelepon());
        txtAlamat.setText(pelangganLama.getAlamat());
        cmbStatus.setSelectedItem(pelangganLama.getStatus());
    }

    private Pelanggan readFormData() {
        Pelanggan pelanggan = new Pelanggan();
        if (pelangganLama != null) {
            pelanggan.setId(pelangganLama.getId());
        }

        pelanggan.setNama(txtNama.getText().trim());
        pelanggan.setEmail(txtEmail.getText().trim());
        pelanggan.setNoTelepon(txtTelepon.getText().trim());
        pelanggan.setAlamat(txtAlamat.getText().trim());
        pelanggan.setStatus((String) cmbStatus.getSelectedItem());
        return pelanggan;
    }

    private boolean isInputValid(Pelanggan pelanggan) {
        if (!pelanggan.getNama().isEmpty()) {
            return true;
        }

        JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
        txtNama.requestFocus();
        return false;
    }

    private void savePelanggan() {
        Pelanggan pelanggan = readFormData();

        if (!isInputValid(pelanggan)) {
            return;
        }

        try {
            saveToDatabase(pelanggan);
        } catch (SQLException e) {
            showDatabaseError("Gagal menyimpan", e);
            return;
        }

        setelahSimpan.run();
        dispose();
    }

    private void saveToDatabase(Pelanggan pelanggan) throws SQLException {
        if (pelangganLama != null) {
            pelangganRepository.update(pelanggan);
            return;
        }

        pelangganRepository.insert(pelanggan);
    }

    private void showDatabaseError(String message, SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            message + ":\n" + e.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
        );
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitleNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblTitleEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblTitleTelepon = new javax.swing.JLabel();
        txtTelepon = new javax.swing.JTextField();
        lblTitleStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        lblTitleAlamat = new javax.swing.JLabel();
        txtAlamat = new javax.swing.JTextField();
        btnSave = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        lblTitleNama.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblTitleNama.setText("Nama Lengkap");

        lblTitleEmail.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblTitleEmail.setText("Email");

        lblTitleTelepon.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblTitleTelepon.setText("Nomor Telepon");

        lblTitleStatus.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblTitleStatus.setText("Status Berlangganan");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "", "", "" }));

        lblTitleAlamat.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblTitleAlamat.setText("Alamat Pemasangan");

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

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(58, 58, 58)
                        .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(txtAlamat)
                    .addComponent(cmbStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTelepon)
                    .addComponent(txtEmail)
                    .addComponent(txtNama)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTitleAlamat)
                            .addComponent(lblTitleStatus)
                            .addComponent(lblTitleTelepon)
                            .addComponent(lblTitleEmail)
                            .addComponent(lblTitleNama))
                        .addGap(0, 222, Short.MAX_VALUE)))
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lblTitleNama)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTitleEmail)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTitleTelepon)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTitleStatus)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTitleAlamat)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        savePelanggan();
    }//GEN-LAST:event_btnSaveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel lblTitleAlamat;
    private javax.swing.JLabel lblTitleEmail;
    private javax.swing.JLabel lblTitleNama;
    private javax.swing.JLabel lblTitleStatus;
    private javax.swing.JLabel lblTitleTelepon;
    private javax.swing.JTextField txtAlamat;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtTelepon;
    // End of variables declaration//GEN-END:variables
}
