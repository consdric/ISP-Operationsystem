package isp.operating.system.paket_internet;

import isp.operating.system.util.DialogHelper;
import isp.operating.system.util.ModalStyleSupport;
import isp.operating.system.util.Rupiah;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import java.awt.Frame;
import java.sql.SQLException;

public class FormPaketInternet extends JDialog {
    private final PaketInternetRepository paketRepository = new PaketInternetRepository();
    private final PaketInternet paketLama;
    private final Runnable setelahSimpan;

    public FormPaketInternet(Frame owner, PaketInternet paket, Runnable onSave) {
        super(owner, paket == null ? "Tambah Paket Baru" : "Ubah Paket Internet", true);
        this.paketLama = paket;
        this.setelahSimpan = onSave;

        initComponents();
        setupForm();
    }

    private void setupForm() {
        ModalStyleSupport.styleDialog(this);
        ModalStyleSupport.styleDialogContent(mainPanel);

        ModalStyleSupport.styleLabels(lblNama, lblKecepatan, lblHarga, lblDeskripsi);
        ModalStyleSupport.styleTextFields(fNama, fKecepatan, fHarga, fDeskripsi);
        setupButtons();
        fillForm();

        ModalStyleSupport.finishSetup(this);
    }

    private void setupButtons() {
        ModalStyleSupport.styleButtonRow(btnCancel, btnSave);
    }

    private void fillForm() {
        if (paketLama == null) {
            return;
        }

        fNama.setText(paketLama.getNama());
        fKecepatan.setText(paketLama.getKecepatan());
        fHarga.setText(paketLama.getHarga());
        fDeskripsi.setText(paketLama.getDeskripsi());
    }

    private boolean isInputValid() {
        if (fNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama paket tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (Rupiah.parse(fHarga.getText()) == null) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka tanpa desimal, contoh 150000 atau 150.000.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            fHarga.requestFocus();
            return false;
        }

        return true;
    }

    private PaketInternet readFormData() {
        PaketInternet paket = new PaketInternet();
        if (paketLama != null) {
            paket.setId(paketLama.getId());
        }

        paket.setNama(fNama.getText().trim());
        paket.setKecepatan(fKecepatan.getText().trim());
        paket.setHarga(fHarga.getText().trim().replaceAll("[^0-9]", ""));
        paket.setDeskripsi(fDeskripsi.getText().trim());
        return paket;
    }

    private void saveToDatabase() {
        PaketInternet paket = readFormData();

        if (!isInputValid()) {
            return;
        }

        try {
            savePaket(paket);
        } catch (SQLException e) {
            DialogHelper.showDatabaseError(this, "Gagal menyimpan data paket", e);
            return;
        }

        setelahSimpan.run();
        dispose();
    }

    private void savePaket(PaketInternet paket) throws SQLException {
        if (paketLama == null) {
            paketRepository.insert(paket);
            return;
        }

        paketRepository.update(paket);
    }

    @SuppressWarnings("unchecked")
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
            .addComponent(lblNama)
            .addComponent(fNama)
            .addComponent(lblKecepatan)
            .addComponent(fKecepatan)
            .addComponent(lblHarga)
            .addComponent(fHarga)
            .addComponent(lblDeskripsi)
            .addComponent(fDeskripsi)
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
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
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
        saveToDatabase();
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
