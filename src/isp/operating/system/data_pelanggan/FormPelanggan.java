package isp.operating.system.data_pelanggan;

import isp.operating.system.DesignConstants;
import isp.operating.system.util.DialogHelper;
import isp.operating.system.util.ModalStyleSupport;

import javax.swing.*;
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
        ModalStyleSupport.styleDialog(this);
        ModalStyleSupport.styleDialogContent(mainPanel);

        setupStatusOptions();
        ModalStyleSupport.styleLabels(lblTitleNama, lblTitleEmail, lblTitleTelepon, lblTitleStatus, lblTitleAlamat);
        ModalStyleSupport.styleTextFields(txtNama, txtEmail, txtTelepon, txtAlamat);
        setupButtons();
        fillForm();

        ModalStyleSupport.finishSetup(this);
    }

    private void setupStatusOptions() {
        cmbStatus.setModel(new DefaultComboBoxModel<>(new String[]{"Aktif", "Nonaktif"}));
    }

    private void setupButtons() {
        ModalStyleSupport.styleButtonRow(btnCancel, btnSave);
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
            if (pelangganRepository.isEmailUsedByOther(pelanggan.getEmail(), pelanggan.getId())) {
                JOptionPane.showMessageDialog(this, "Email sudah dipakai pelanggan lain.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                txtEmail.requestFocus();
                return;
            }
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
        DialogHelper.showDatabaseError(this, message, e);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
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

        lblTitleNama.setText("Nama Lengkap");

        lblTitleEmail.setText("Email");

        lblTitleTelepon.setText("Nomor Telepon");

        lblTitleStatus.setText("Status Berlangganan");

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

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTitleNama)
            .addComponent(txtNama)
            .addComponent(lblTitleEmail)
            .addComponent(txtEmail)
            .addComponent(lblTitleTelepon)
            .addComponent(txtTelepon)
            .addComponent(lblTitleStatus)
            .addComponent(cmbStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblTitleAlamat)
            .addComponent(txtAlamat)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addComponent(lblTitleNama)
                .addGap(4, 4, 4)
                .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTitleEmail)
                .addGap(4, 4, 4)
                .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTitleTelepon)
                .addGap(4, 4, 4)
                .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTitleStatus)
                .addGap(4, 4, 4)
                .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTitleAlamat)
                .addGap(4, 4, 4)
                .addComponent(txtAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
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
    private javax.swing.JPanel mainPanel;
    private javax.swing.JTextField txtAlamat;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtTelepon;
    // End of variables declaration//GEN-END:variables
}
