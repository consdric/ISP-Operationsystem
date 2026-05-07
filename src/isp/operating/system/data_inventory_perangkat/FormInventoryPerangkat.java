package isp.operating.system.data_inventory_perangkat;

import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class FormInventoryPerangkat extends JDialog {
    private final InventoryPerangkat existing;
    private final List<InventoryPerangkat> dataList;
    private final Runnable onSave;

    public FormInventoryPerangkat(Frame owner, InventoryPerangkat perangkat, List<InventoryPerangkat> dataList, Runnable onSave) {
        super(owner, perangkat == null ? "Tambah Perangkat" : "Ubah Perangkat", true);
        this.existing = perangkat;
        this.dataList = dataList;
        this.onSave = onSave;

        initComponents();
        myInit();
    }

    private void myInit() {
        // Styling Labels
        styleLabel(lblNama);
        styleLabel(lblJenis);
        styleLabel(lblMerk);
        styleLabel(lblStok);
        styleLabel(lblHarga);

        // Styling Fields
        styleField(fNama);
        styleField(fMerk);
        styleField(fStok);
        styleField(fHarga);
        
        fJenis.setFont(DesignConstants.FONT_BODY);
        fJenis.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Styling Buttons
        btnCancel.setFont(DesignConstants.FONT_BUTTON);
        btnCancel.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dispose());

        btnSave.setFont(DesignConstants.FONT_BUTTON);
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(DesignConstants.PRIMARY_BLUE);
        btnSave.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnSave.setFocusPainted(false);
        btnSave.setOpaque(true);
        btnSave.addActionListener(e -> {
            String nama = fNama.getText().trim();
            String jenis = (String) fJenis.getSelectedItem();
            String merk = fMerk.getText().trim();
            int stok;
            try { stok = Integer.parseInt(fStok.getText().trim()); } catch (NumberFormatException ex) { stok = 0; }
            String hargaRaw = fHarga.getText().trim();
            String hargaClean = hargaRaw.replaceAll("[^0-9]", "");

            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama perangkat tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Connection conn = Koneksi.getConnection();
                if (existing != null) {
                    PreparedStatement ps = conn.prepareStatement(
                        "UPDATE data_barang SET nama = ?, jenis = ?, merk = ?, stock = ?, harga = ? WHERE id = ?");
                    ps.setString(1, nama);
                    ps.setString(2, jenis);
                    ps.setString(3, merk);
                    ps.setInt(4, stok);
                    ps.setString(5, hargaClean);
                    ps.setInt(6, existing.getId());
                    ps.executeUpdate();
                    ps.close();
                } else {
                    PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO data_barang (nama, jenis, merk, stock, harga) VALUES (?, ?, ?, ?, ?)");
                    ps.setString(1, nama);
                    ps.setString(2, jenis);
                    ps.setString(3, merk);
                    ps.setInt(4, stok);
                    ps.setString(5, hargaClean);
                    ps.executeUpdate();
                    ps.close();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
                return;
            }
            onSave.run();
            dispose();
        });

        // Set Values
        if (existing != null) {
            fNama.setText(existing.getNama());
            fJenis.setSelectedItem(existing.getJenis());
            fMerk.setText(existing.getMerk());
            fStok.setText(String.valueOf(existing.getStock()));
            fHarga.setText(existing.getHarga());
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

        btnCancel.setText("Batal");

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
