package isp.operating.system.data_teknisi;

import isp.operating.system.util.DialogHelper;
import isp.operating.system.util.ModalStyleSupport;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class FormTeknisi extends JDialog {
    private final TeknisiRepository teknisiRepository = new TeknisiRepository();
    private final Teknisi existing;
    private final Runnable onSave;

    public FormTeknisi(Frame owner, Teknisi teknisi, Runnable onSave) {
        super(owner, teknisi == null ? "Tambah Teknisi" : "Ubah Teknisi", true);
        this.existing = teknisi;
        this.onSave = onSave;

        initComponents();
        setupForm();
    }

    private void setupForm() {
        ModalStyleSupport.styleDialog(this);
        ModalStyleSupport.styleDialogContent(mainPanel);

        ModalStyleSupport.styleLabels(lNama, lTelp, lAlamat, lEmail);
        ModalStyleSupport.styleTextFields(fNama, fTelp, fAlamat, fEmail);
        setupButtons();
        fillForm();

        ModalStyleSupport.finishSetup(this);
    }

    private void setupButtons() {
        ModalStyleSupport.styleButtonRow(btnCancel, btnSave);
    }

    private void fillForm() {
        if (existing == null) {
            return;
        }

        fNama.setText(existing.getNama());
        fTelp.setText(existing.getNomorTelepon());
        fAlamat.setText(existing.getAlamat());
        fEmail.setText(existing.getEmail());
    }

    private Teknisi readFormData() {
        Teknisi teknisi = new Teknisi();
        if (existing != null) {
            teknisi.setId(existing.getId());
        }
        teknisi.setNama(fNama.getText().trim());
        teknisi.setNomorTelepon(fTelp.getText().trim());
        teknisi.setAlamat(fAlamat.getText().trim());
        teknisi.setEmail(fEmail.getText().trim());
        return teknisi;
    }

    private boolean isInputValid(Teknisi teknisi) {
        if (!teknisi.getNama().isEmpty()) {
            return true;
        }
        JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
        fNama.requestFocus();
        return false;
    }

    private void saveTeknisi() {
        Teknisi teknisi = readFormData();
        if (!isInputValid(teknisi)) {
            return;
        }

        try {
            saveToDatabase(teknisi);
        } catch (SQLException e) {
            showDatabaseError("Gagal menyimpan", e);
            return;
        }

        if (onSave != null) {
            onSave.run();
        }
        dispose();
    }

    private void saveToDatabase(Teknisi teknisi) throws SQLException {
        if (existing != null) {
            teknisiRepository.update(teknisi);
            return;
        }
        teknisiRepository.insert(teknisi);
    }

    private void showDatabaseError(String message, SQLException e) {
        DialogHelper.showDatabaseError(this, message, e);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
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

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lNama, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(fNama)
            .addComponent(lTelp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(fTelp)
            .addComponent(lAlamat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(fAlamat)
            .addComponent(lEmail, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(fEmail)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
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
        saveTeknisi();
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
    private javax.swing.JPanel mainPanel;
    // End of variables declaration//GEN-END:variables
}
