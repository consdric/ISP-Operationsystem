package isp.operating.system.instalasi;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.util.DialogHelper;
import isp.operating.system.util.ModalStyleSupport;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import java.awt.Frame;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class FormInstalasi extends JDialog {
    private final InstalasiRepository instalasiRepository = new InstalasiRepository();
    private final Instalasi existing;
    private final Runnable onSave;

    private List<InstalasiRepository.ComboItem> pelangganOptions;
    private List<InstalasiRepository.ComboItem> paketOptions;
    private List<InstalasiRepository.ComboItem> teknisiOptions;

    public FormInstalasi(Frame owner, Instalasi instalasi, Runnable onSave) {
        super(owner, instalasi == null ? "Tambah Instalasi" : "Ubah Instalasi", true);
        this.existing = instalasi;
        this.onSave = onSave;

        initComponents();
        setupForm();
    }

    private void setupForm() {
        ModalStyleSupport.styleDialog(this);
        ModalStyleSupport.styleDialogContent(mainPanel);

        ModalStyleSupport.styleLabels(lblPelanggan, lblPaket, lblTeknisi, lblTanggal, lblBiaya, lblKeterangan);
        ModalStyleSupport.styleComboBoxes(fPelanggan, fPaket, fTeknisi);
        ModalStyleSupport.styleTextFields(fBiaya, fKeterangan);
        setupButtons();
        loadOptions();
        fillForm();

        ModalStyleSupport.finishSetup(this);
    }

    private void setupButtons() {
        ModalStyleSupport.styleButtonRow(btnCancel, btnSave);
    }

    private void loadOptions() {
        try {
            pelangganOptions = instalasiRepository.findPelangganOptions();
            paketOptions = instalasiRepository.findPaketOptions();
            teknisiOptions = instalasiRepository.findTeknisiOptions();
        } catch (SQLException e) {
            showDatabaseError("Gagal memuat pilihan data", e);
            pelangganOptions = java.util.Collections.emptyList();
            paketOptions = java.util.Collections.emptyList();
            teknisiOptions = java.util.Collections.emptyList();
        }

        fillCombo(fPelanggan, pelangganOptions);
        fillCombo(fPaket, paketOptions);
        fillCombo(fTeknisi, teknisiOptions);
    }

    private void fillCombo(javax.swing.JComboBox<InstalasiRepository.ComboItem> comboBox,
                           List<InstalasiRepository.ComboItem> items) {
        DefaultComboBoxModel<InstalasiRepository.ComboItem> model = new DefaultComboBoxModel<>();
        for (InstalasiRepository.ComboItem item : items) {
            model.addElement(item);
        }
        comboBox.setModel(model);
    }

    private void fillForm() {
        if (existing == null) {
            return;
        }

        selectComboItem(fPelanggan, existing.getIdPelanggan(), existing.getNamaPelanggan());
        selectComboItem(fPaket, existing.getIdPaket(), existing.getNamaPaket());
        selectComboItem(fTeknisi, existing.getIdTeknisi(), existing.getNamaTeknisi());
        fBiaya.setText(existing.getBiayaPemasangan());
        fKeterangan.setText(existing.getKeterangan());

        if (existing.getTanggalPemasangan() != null && !existing.getTanggalPemasangan().isEmpty()) {
            try {
                Date date = new SimpleDateFormat("dd/MM/yyyy").parse(existing.getTanggalPemasangan());
                dpTanggal.setDate(date);
            } catch (Exception ignored) {
            }
        }
    }

    private void selectComboItem(javax.swing.JComboBox<InstalasiRepository.ComboItem> comboBox,
                                 int selectedId, String label) {
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            InstalasiRepository.ComboItem item = comboBox.getItemAt(i);
            if (item != null && item.getId() == selectedId) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }

        // Data lama sudah dihapus (soft delete) sehingga tidak ada di pilihan. Tetap
        // dipertahankan supaya relasinya tidak berganti diam-diam saat disimpan.
        comboBox.addItem(new InstalasiRepository.ComboItem(selectedId, label + " (dihapus)"));
        comboBox.setSelectedIndex(comboBox.getItemCount() - 1);
    }

    private Instalasi readFormData() {
        Instalasi instalasi = new Instalasi();
        if (existing != null) {
            instalasi.setId(existing.getId());
        }

        InstalasiRepository.ComboItem pelanggan = (InstalasiRepository.ComboItem) fPelanggan.getSelectedItem();
        InstalasiRepository.ComboItem paket = (InstalasiRepository.ComboItem) fPaket.getSelectedItem();
        InstalasiRepository.ComboItem teknisi = (InstalasiRepository.ComboItem) fTeknisi.getSelectedItem();

        if (pelanggan != null) {
            instalasi.setIdPelanggan(pelanggan.getId());
            instalasi.setNamaPelanggan(pelanggan.getLabel());
        }
        if (paket != null) {
            instalasi.setIdPaket(paket.getId());
            instalasi.setNamaPaket(paket.getLabel());
        }
        if (teknisi != null) {
            instalasi.setIdTeknisi(teknisi.getId());
            instalasi.setNamaTeknisi(teknisi.getLabel());
        }

        instalasi.setTanggalPemasangan(dpTanggal.getText().trim());
        instalasi.setBiayaPemasangan(fBiaya.getText().trim());
        instalasi.setKeterangan(fKeterangan.getText().trim());
        return instalasi;
    }

    private boolean isInputValid(Instalasi instalasi) {
        if (instalasi.getIdPelanggan() == 0) {
            showWarning("Pilih pelanggan terlebih dulu.");
            fPelanggan.requestFocus();
            return false;
        }
        if (instalasi.getIdPaket() == 0) {
            showWarning("Pilih paket internet terlebih dulu.");
            fPaket.requestFocus();
            return false;
        }
        if (instalasi.getIdTeknisi() == 0) {
            showWarning("Pilih teknisi terlebih dulu.");
            fTeknisi.requestFocus();
            return false;
        }
        if (instalasi.getTanggalPemasangan().isEmpty()) {
            showWarning("Tanggal pemasangan tidak boleh kosong.");
            dpTanggal.requestFocus();
            return false;
        }
        if (cleanBiaya(instalasi.getBiayaPemasangan()).isEmpty()) {
            showWarning("Biaya pemasangan tidak boleh kosong.");
            fBiaya.requestFocus();
            return false;
        }
        return true;
    }

    private void saveInstalasi() {
        Instalasi instalasi = readFormData();
        if (!isInputValid(instalasi)) {
            return;
        }

        try {
            saveToDatabase(instalasi);
        } catch (SQLException e) {
            showDatabaseError("Gagal menyimpan", e);
            return;
        }

        if (onSave != null) {
            onSave.run();
        }
        dispose();
    }

    private void saveToDatabase(Instalasi instalasi) throws SQLException {
        if (existing != null) {
            instalasiRepository.update(instalasi);
            return;
        }
        instalasiRepository.insert(instalasi);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void showDatabaseError(String message, SQLException e) {
        DialogHelper.showDatabaseError(this, message, e);
    }

    private String cleanBiaya(String biaya) {
        return biaya == null ? "" : biaya.replaceAll("[^0-9]", "");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        lblPelanggan = new javax.swing.JLabel();
        fPelanggan = new javax.swing.JComboBox<>();
        lblPaket = new javax.swing.JLabel();
        fPaket = new javax.swing.JComboBox<>();
        lblTeknisi = new javax.swing.JLabel();
        fTeknisi = new javax.swing.JComboBox<>();
        lblTanggal = new javax.swing.JLabel();
        dpTanggal = new isp.operating.system.CalendarDatePicker();
        lblBiaya = new javax.swing.JLabel();
        fBiaya = new javax.swing.JTextField();
        lblKeterangan = new javax.swing.JLabel();
        fKeterangan = new javax.swing.JTextField();
        btnSave = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblPelanggan.setText("Pelanggan");

        fPelanggan.setModel(new javax.swing.DefaultComboBoxModel<>(new InstalasiRepository.ComboItem[] {}));

        lblPaket.setText("Paket Internet");

        fPaket.setModel(new javax.swing.DefaultComboBoxModel<>(new InstalasiRepository.ComboItem[] {}));

        lblTeknisi.setText("Teknisi");

        fTeknisi.setModel(new javax.swing.DefaultComboBoxModel<>(new InstalasiRepository.ComboItem[] {}));

        lblTanggal.setText("Tanggal Pemasangan");

        lblBiaya.setText("Biaya Pemasangan");

        lblKeterangan.setText("Keterangan");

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
            .addComponent(lblPelanggan)
            .addComponent(fPelanggan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblPaket)
            .addComponent(fPaket, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblTeknisi)
            .addComponent(fTeknisi, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblTanggal)
            .addComponent(dpTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblBiaya)
            .addComponent(fBiaya)
            .addComponent(lblKeterangan)
            .addComponent(fKeterangan)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addComponent(lblPelanggan)
                .addGap(4, 4, 4)
                .addComponent(fPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblPaket)
                .addGap(4, 4, 4)
                .addComponent(fPaket, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTeknisi)
                .addGap(4, 4, 4)
                .addComponent(fTeknisi, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTanggal)
                .addGap(4, 4, 4)
                .addComponent(dpTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblBiaya)
                .addGap(4, 4, 4)
                .addComponent(fBiaya, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblKeterangan)
                .addGap(4, 4, 4)
                .addComponent(fKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        saveInstalasi();
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private isp.operating.system.CalendarDatePicker dpTanggal;
    private javax.swing.JTextField fBiaya;
    private javax.swing.JTextField fKeterangan;
    private javax.swing.JComboBox<InstalasiRepository.ComboItem> fPaket;
    private javax.swing.JComboBox<InstalasiRepository.ComboItem> fPelanggan;
    private javax.swing.JComboBox<InstalasiRepository.ComboItem> fTeknisi;
    private javax.swing.JLabel lblBiaya;
    private javax.swing.JLabel lblKeterangan;
    private javax.swing.JLabel lblPaket;
    private javax.swing.JLabel lblPelanggan;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel lblTeknisi;
    private javax.swing.JPanel mainPanel;
    // End of variables declaration//GEN-END:variables
}
