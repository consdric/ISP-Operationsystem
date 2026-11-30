package isp.operating.system.data_inventory_perangkat;

import isp.operating.system.DesignConstants;
import isp.operating.system.util.DialogHelper;
import isp.operating.system.util.ModalStyleSupport;
import isp.operating.system.util.Rupiah;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class FormInventoryPerangkat extends JDialog {
    private final InventoryPerangkatRepository perangkatRepository = new InventoryPerangkatRepository();
    private final InventoryPerangkat existing;
    private final Runnable onSave;

    public FormInventoryPerangkat(Frame owner, InventoryPerangkat perangkat, Runnable onSave) {
        super(owner, perangkat == null ? "Tambah Perangkat" : "Ubah Perangkat", true);
        this.existing = perangkat;
        this.onSave = onSave;

        initComponents();
        setupForm();
    }

    private void setupForm() {
        ModalStyleSupport.styleDialog(this);
        ModalStyleSupport.styleDialogContent(mainPanel);

        ModalStyleSupport.styleLabels(lblNama, lblJenis, lblMerk, lblStok, lblHarga);
        ModalStyleSupport.styleTextFields(fNama, fMerk, fStok, fHarga);
        setupButtons();
        fillForm();
        ModalStyleSupport.styleComboBox(fJenis);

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
        selectJenis(existing.getJenis());
        fMerk.setText(existing.getMerk());
        fStok.setText(String.valueOf(existing.getStock()));
        fHarga.setText(existing.getHarga());
    }

    private void selectJenis(String jenis) {
        if (jenis == null || jenis.isEmpty()) {
            return;
        }
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) fJenis.getModel();
        if (model.getIndexOf(jenis) < 0) {
            // Jenis lama di luar pilihan standar (misal "ONT") tetap dipertahankan
            // supaya tidak berubah diam-diam menjadi "Router" saat disimpan.
            model.addElement(jenis);
        }
        fJenis.setSelectedItem(jenis);
    }

    private InventoryPerangkat readFormData() {
        InventoryPerangkat perangkat = new InventoryPerangkat();
        if (existing != null) {
            perangkat.setId(existing.getId());
        }
        perangkat.setNama(fNama.getText().trim());
        perangkat.setJenis((String) fJenis.getSelectedItem());
        perangkat.setMerk(fMerk.getText().trim());
        perangkat.setStock(readStock());
        perangkat.setHarga(fHarga.getText().trim());
        return perangkat;
    }

    private int readStock() {
        try {
            return Integer.parseInt(fStok.getText().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private boolean isInputValid(InventoryPerangkat perangkat) {
        if (perangkat.getNama().isEmpty()) {
            showWarning("Nama perangkat tidak boleh kosong.");
            fNama.requestFocus();
            return false;
        }
        if (perangkat.getStock() < 0) {
            showWarning("Stok harus berupa angka bulat, minimal 0.");
            fStok.requestFocus();
            return false;
        }
        if (Rupiah.parse(perangkat.getHarga()) == null) {
            showWarning("Harga harus berupa angka tanpa desimal, contoh 450000 atau 450.000.");
            fHarga.requestFocus();
            return false;
        }
        return true;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void savePerangkat() {
        InventoryPerangkat perangkat = readFormData();
        if (!isInputValid(perangkat)) {
            return;
        }

        try {
            saveToDatabase(perangkat);
        } catch (SQLException e) {
            showDatabaseError("Gagal menyimpan", e);
            return;
        }

        if (onSave != null) {
            onSave.run();
        }
        dispose();
    }

    private void saveToDatabase(InventoryPerangkat perangkat) throws SQLException {
        if (existing != null) {
            perangkatRepository.update(perangkat);
            return;
        }
        perangkatRepository.insert(perangkat);
    }

    private void showDatabaseError(String message, SQLException e) {
        DialogHelper.showDatabaseError(this, message, e);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        lblNama = new javax.swing.JLabel();
        fNama = new javax.swing.JTextField();
        lblJenis = new javax.swing.JLabel();
        fJenis = new javax.swing.JComboBox<>();
        lblMerk = new javax.swing.JLabel();
        fMerk = new javax.swing.JTextField();
        lblStok = new javax.swing.JLabel();
        fStok = new javax.swing.JTextField();
        lblHarga = new javax.swing.JLabel();
        fHarga = new javax.swing.JTextField();
        btnSave = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        mainPanel.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        mainPanel.setBorder(new javax.swing.border.EmptyBorder(24, 24, 24, 24));

        lblNama.setText("Nama Perangkat");

        lblJenis.setText("Jenis");

        fJenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Router", "Switch", "Kabel", "Modem", "Aksesori", "Lainnya" }));

        lblMerk.setText("Merk");

        lblStok.setText("Stok");

        lblHarga.setText("Harga");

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
            .addComponent(lblNama)
            .addComponent(fNama)
            .addComponent(lblJenis)
            .addComponent(fJenis, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblMerk)
            .addComponent(fMerk)
            .addComponent(lblStok)
            .addComponent(fStok)
            .addComponent(lblHarga)
            .addComponent(fHarga)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addComponent(lblNama)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fNama, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblJenis)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fJenis, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblMerk)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fMerk, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStok)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fStok, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblHarga)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fHarga, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSave)
                    .addComponent(btnCancel))
                .addGap(0, 0, Short.MAX_VALUE))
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
    }
    // </editor-fold>//GEN-END:initComponents

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        savePerangkat();
    }//GEN-LAST:event_btnSaveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private javax.swing.JTextField fHarga;
    private javax.swing.JComboBox<String> fJenis;
    private javax.swing.JTextField fMerk;
    private javax.swing.JTextField fNama;
    private javax.swing.JTextField fStok;
    private javax.swing.JLabel lblHarga;
    private javax.swing.JLabel lblJenis;
    private javax.swing.JLabel lblMerk;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblStok;
    private javax.swing.JPanel mainPanel;
    // End of variables declaration//GEN-END:variables
}
