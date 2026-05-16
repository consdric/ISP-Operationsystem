package isp.operating.system.gangguan;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.DesignConstants;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Frame;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class FormGangguan extends JDialog {
    private final GangguanRepository gangguanRepository = new GangguanRepository();
    private final Gangguan existing;
    private final Runnable onSave;

    private CalendarDatePicker datePicker;
    private List<GangguanRepository.ComboItem> pelangganOptions = Collections.emptyList();
    private List<GangguanRepository.ComboItem> teknisiOptions = Collections.emptyList();

    public FormGangguan(Frame owner, Gangguan gangguan, Runnable onSave) {
        super(owner, gangguan == null ? "Tambah Gangguan" : "Ubah Gangguan", true);
        this.existing = gangguan;
        this.onSave = onSave;

        initComponents();
        setupForm();
    }

    private void setupForm() {
        getContentPane().setBackground(DesignConstants.SURFACE_COLOR);
        setupLabels();
        setupFields();
        setupButtons();
        setupDatePicker();
        loadOptions();
        fillForm();
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void setupLabels() {
        JLabel[] labels = {lPelanggan, lTeknisi, lTanggal, lKeterangan, lStatus};
        for (JLabel label : labels) {
            label.setFont(DesignConstants.FONT_LABEL);
            label.setForeground(DesignConstants.TEXT_MUTED);
        }
    }

    private void setupFields() {
        fPelanggan.setFont(DesignConstants.FONT_BODY);
        fTeknisi.setFont(DesignConstants.FONT_BODY);
        fStatus.setFont(DesignConstants.FONT_BODY);
        fPelanggan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        fTeknisi.setCursor(new Cursor(Cursor.HAND_CURSOR));
        fStatus.setCursor(new Cursor(Cursor.HAND_CURSOR));

        fKeterangan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignConstants.INPUT_BORDER),
            new EmptyBorder(8, 8, 8, 8)
        ));
    }

    private void setupButtons() {
        btnCancel.setFont(DesignConstants.FONT_BUTTON);
        btnCancel.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnCancel.setFocusPainted(false);

        btnSave.setFont(DesignConstants.FONT_BUTTON);
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(DesignConstants.PRIMARY_BLUE);
        btnSave.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnSave.setFocusPainted(false);
        btnSave.setOpaque(true);
    }

    private void setupDatePicker() {
        Date selectedDate = null;
        if (existing != null && existing.getTanggalLaporan() != null && !existing.getTanggalLaporan().isEmpty()) {
            try {
                selectedDate = new SimpleDateFormat("dd/MM/yyyy").parse(existing.getTanggalLaporan());
            } catch (Exception ignored) {
            }
        }
        datePicker = new CalendarDatePicker(selectedDate);
        pTanggal.setOpaque(false);
        pTanggal.add(datePicker, BorderLayout.CENTER);
    }

    private void loadOptions() {
        try {
            pelangganOptions = gangguanRepository.findPelangganOptions();
            teknisiOptions = gangguanRepository.findTeknisiOptions();
        } catch (SQLException e) {
            showDatabaseError("Gagal memuat pilihan data", e);
        }

        fillCombo(fPelanggan, pelangganOptions);
        fillCombo(fTeknisi, teknisiOptions);
    }

    private void fillCombo(javax.swing.JComboBox<GangguanRepository.ComboItem> comboBox,
                           List<GangguanRepository.ComboItem> items) {
        DefaultComboBoxModel<GangguanRepository.ComboItem> model = new DefaultComboBoxModel<>();
        for (GangguanRepository.ComboItem item : items) {
            model.addElement(item);
        }
        comboBox.setModel(model);
    }

    private void fillForm() {
        if (existing == null) {
            return;
        }

        selectComboItem(fPelanggan, existing.getIdPelanggan());
        selectComboItem(fTeknisi, existing.getIdTeknisi());
        fKeterangan.setText(existing.getKeterangan());
        fStatus.setSelectedItem(existing.getStatusGangguan());
    }

    private void selectComboItem(javax.swing.JComboBox<GangguanRepository.ComboItem> comboBox, int selectedId) {
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            GangguanRepository.ComboItem item = comboBox.getItemAt(i);
            if (item != null && item.getId() == selectedId) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private Gangguan readFormData() {
        Gangguan gangguan = new Gangguan();
        if (existing != null) {
            gangguan.setId(existing.getId());
        }

        GangguanRepository.ComboItem pelanggan = (GangguanRepository.ComboItem) fPelanggan.getSelectedItem();
        GangguanRepository.ComboItem teknisi = (GangguanRepository.ComboItem) fTeknisi.getSelectedItem();

        if (pelanggan != null) {
            gangguan.setIdPelanggan(pelanggan.getId());
            gangguan.setNamaPelanggan(pelanggan.getLabel());
        }
        if (teknisi != null) {
            gangguan.setIdTeknisi(teknisi.getId());
            gangguan.setNamaTeknisi(teknisi.getLabel());
        }

        gangguan.setTanggalLaporan(datePicker.getText().trim());
        gangguan.setKeterangan(fKeterangan.getText().trim());
        gangguan.setStatusGangguan((String) fStatus.getSelectedItem());
        return gangguan;
    }

    private boolean isInputValid(Gangguan gangguan) {
        if (gangguan.getIdPelanggan() == 0) {
            showWarning("Pilih pelanggan terlebih dulu.");
            fPelanggan.requestFocus();
            return false;
        }
        if (gangguan.getIdTeknisi() == 0) {
            showWarning("Pilih teknisi terlebih dulu.");
            fTeknisi.requestFocus();
            return false;
        }
        if (gangguan.getTanggalLaporan().isEmpty()) {
            showWarning("Tanggal laporan tidak boleh kosong.");
            datePicker.requestFocus();
            return false;
        }
        if (gangguan.getKeterangan().isEmpty()) {
            showWarning("Keterangan tidak boleh kosong.");
            fKeterangan.requestFocus();
            return false;
        }
        return true;
    }

    private void saveGangguan() {
        Gangguan gangguan = readFormData();
        if (!isInputValid(gangguan)) {
            return;
        }

        try {
            saveToDatabase(gangguan);
        } catch (SQLException e) {
            showDatabaseError("Gagal menyimpan", e);
            return;
        }

        if (onSave != null) {
            onSave.run();
        }
        dispose();
    }

    private void saveToDatabase(Gangguan gangguan) throws SQLException {
        if (existing != null) {
            gangguanRepository.update(gangguan);
            return;
        }
        gangguanRepository.insert(gangguan);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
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

        lPelanggan = new javax.swing.JLabel();
        fPelanggan = new javax.swing.JComboBox<>();
        lTeknisi = new javax.swing.JLabel();
        fTeknisi = new javax.swing.JComboBox<>();
        lTanggal = new javax.swing.JLabel();
        pTanggal = new javax.swing.JPanel();
        lKeterangan = new javax.swing.JLabel();
        fKeterangan = new javax.swing.JTextField();
        lStatus = new javax.swing.JLabel();
        fStatus = new javax.swing.JComboBox<>();
        btnCancel = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        lPelanggan.setText("Pelanggan");

        fPelanggan.setModel(new javax.swing.DefaultComboBoxModel<>(new GangguanRepository.ComboItem[] {}));

        lTeknisi.setText("Teknisi");

        fTeknisi.setModel(new javax.swing.DefaultComboBoxModel<>(new GangguanRepository.ComboItem[] {}));

        lTanggal.setText("Tanggal Laporan");

        pTanggal.setLayout(new java.awt.BorderLayout());

        lKeterangan.setText("Keterangan");

        lStatus.setText("Status");

        fStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Open", "On Process", "Resolved", "Closed" }));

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
                    .addComponent(lPelanggan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(fPelanggan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lTeknisi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(fTeknisi, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lKeterangan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(fKeterangan)
                    .addComponent(lStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(fStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                .addComponent(lPelanggan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lTeknisi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fTeknisi, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lTanggal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lKeterangan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lStatus)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancel)
                    .addComponent(btnSave))
                .addGap(24, 24, 24))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        saveGangguan();
    }//GEN-LAST:event_btnSaveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private javax.swing.JComboBox<GangguanRepository.ComboItem> fPelanggan;
    private javax.swing.JTextField fKeterangan;
    private javax.swing.JComboBox<String> fStatus;
    private javax.swing.JComboBox<GangguanRepository.ComboItem> fTeknisi;
    private javax.swing.JLabel lKeterangan;
    private javax.swing.JLabel lPelanggan;
    private javax.swing.JLabel lStatus;
    private javax.swing.JLabel lTeknisi;
    private javax.swing.JLabel lTanggal;
    private javax.swing.JPanel pTanggal;
    // End of variables declaration//GEN-END:variables
}
