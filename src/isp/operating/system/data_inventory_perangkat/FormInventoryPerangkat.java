package isp.operating.system.data_inventory_perangkat;

import isp.operating.system.DesignConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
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
        getContentPane().setBackground(DesignConstants.SURFACE_COLOR);
        setupLabels();
        setupFields();
        setupButtons();
        fillForm();
        fJenis.setFont(DesignConstants.FONT_BODY);
        fJenis.setCursor(new Cursor(Cursor.HAND_CURSOR));
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void setupLabels() {
        JLabel[] labels = {lblNama, lblJenis, lblMerk, lblStok, lblHarga};
        for (JLabel label : labels) {
            label.setFont(DesignConstants.FONT_LABEL);
            label.setForeground(DesignConstants.TEXT_MUTED);
        }
    }

    private void setupFields() {
        JTextField[] fields = {fNama, fMerk, fStok, fHarga};
        for (JTextField field : fields) {
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignConstants.INPUT_BORDER),
                new EmptyBorder(8, 8, 8, 8)
            ));
        }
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

    private void fillForm() {
        if (existing == null) {
            return;
        }
        fNama.setText(existing.getNama());
        fJenis.setSelectedItem(existing.getJenis());
        fMerk.setText(existing.getMerk());
        fStok.setText(String.valueOf(existing.getStock()));
        fHarga.setText(existing.getHarga());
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
            return 0;
        }
    }

    private boolean isInputValid(InventoryPerangkat perangkat) {
        if (!perangkat.getNama().isEmpty()) {
            return true;
        }
        JOptionPane.showMessageDialog(this, "Nama perangkat tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
        fNama.requestFocus();
        return false;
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
        JOptionPane.showMessageDialog(
            this,
            message + ":\n" + e.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
        );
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
                .addContainerGap(188, Short.MAX_VALUE)
                .addComponent(btnCancel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSave))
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

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
    }

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {
        savePerangkat();
    }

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
