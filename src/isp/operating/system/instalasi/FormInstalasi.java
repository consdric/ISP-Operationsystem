package isp.operating.system.instalasi;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class FormInstalasi extends javax.swing.JDialog {
    private final Instalasi existing;
    private final List<Instalasi> dataList;
    private final Runnable onSave;

    private int[] pelangganIds;
    private int[] paketIds;
    private int[] teknisiIds;

    public FormInstalasi(Frame owner, Instalasi instalasi, List<Instalasi> dataList, Runnable onSave) {
        super(owner, instalasi == null ? "Tambah Instalasi" : "Ubah Instalasi", true);
        this.existing = instalasi;
        this.dataList = dataList;
        this.onSave = onSave;

        initComponents();
        myInit();
    }

    private void myInit() {
        mainPanel.setBackground(DesignConstants.SURFACE_COLOR);
        mainPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        styleLabel(lblPelanggan);
        styleLabel(lblPaket);
        styleLabel(lblTeknisi);
        styleLabel(lblTanggal);
        styleLabel(lblBiaya);
        styleLabel(lblKeterangan);

        styleCombo(fPelanggan);
        styleCombo(fPaket);
        styleCombo(fTeknisi);

        styleField(fBiaya);
        styleField(fKeterangan);

        btnCancel.setFont(DesignConstants.FONT_BUTTON);
        btnCancel.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnCancel.setFocusPainted(false);

        btnSave.setFont(DesignConstants.FONT_BUTTON);
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(DesignConstants.PRIMARY_BLUE);
        btnSave.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnSave.setFocusPainted(false);
        btnSave.setOpaque(true);

        loadPelangganFromDB();
        loadPaketFromDB();
        loadTeknisiFromDB();
        
        enableSearchableComboBox(fPelanggan);
        enableSearchableComboBox(fPaket);
        enableSearchableComboBox(fTeknisi);

        if (existing != null) {
            for (int i = 0; i < pelangganIds.length; i++) {
                if (pelangganIds[i] == existing.getIdPelanggan()) { fPelanggan.setSelectedIndex(i); break; }
            }
            for (int i = 0; i < paketIds.length; i++) {
                if (paketIds[i] == existing.getIdPaket()) { fPaket.setSelectedIndex(i); break; }
            }
            for (int i = 0; i < teknisiIds.length; i++) {
                if (teknisiIds[i] == existing.getIdTeknisi()) { fTeknisi.setSelectedIndex(i); break; }
            }
            fBiaya.setText(existing.getBiayaPemasangan());
            fKeterangan.setText(existing.getKeterangan());
            
            if (existing.getTanggalPemasangan() != null) {
                try {
                    Date date = new SimpleDateFormat("dd/MM/yyyy").parse(existing.getTanggalPemasangan());
                    dpTanggal.setDate(date);
                } catch (Exception e) {}
            }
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
        f.setFont(DesignConstants.FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignConstants.INPUT_BORDER),
            new EmptyBorder(8, 8, 8, 8)
        ));
    }

    private void styleCombo(JComboBox<?> c) {
        c.setFont(DesignConstants.FONT_BODY);
    }

    private void loadPelangganFromDB() {
        try {
            Connection conn = Koneksi.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT id, nama_pelanggan FROM data_pelanggan WHERE is_delete IS NULL OR is_delete = 0 ORDER BY nama_pelanggan");
            List<String> names = new ArrayList<>();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()) {
                ids.add(rs.getInt("id"));
                names.add(rs.getString("nama_pelanggan"));
            }
            rs.close(); stmt.close();
            pelangganIds = new int[ids.size()];
            for (int i = 0; i < ids.size(); i++) pelangganIds[i] = ids.get(i);
            fPelanggan.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pelanggan:\n" + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPaketFromDB() {
        try {
            Connection conn = Koneksi.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT id, nama, kecepatan_internet FROM data_paket_internet WHERE is_delete IS NULL OR is_delete = 0 ORDER BY id");
            List<String> display = new ArrayList<>();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()) {
                ids.add(rs.getInt("id"));
                display.add(rs.getString("nama") + " - " + rs.getString("kecepatan_internet"));
            }
            rs.close(); stmt.close();
            paketIds = new int[ids.size()];
            for (int i = 0; i < ids.size(); i++) paketIds[i] = ids.get(i);
            fPaket.setModel(new DefaultComboBoxModel<>(display.toArray(new String[0])));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat paket:\n" + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTeknisiFromDB() {
        try {
            Connection conn = Koneksi.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT id, nama FROM data_teknisi WHERE is_delete IS NULL OR is_delete = 0 ORDER BY nama");
            List<String> names = new ArrayList<>();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()) {
                ids.add(rs.getInt("id"));
                names.add(rs.getString("nama"));
            }
            rs.close(); stmt.close();
            teknisiIds = new int[ids.size()];
            for (int i = 0; i < ids.size(); i++) teknisiIds[i] = ids.get(i);
            fTeknisi.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat teknisi:\n" + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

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

        fPelanggan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Budi Santoso", "Siti Aminah", "Ahmad Ridwan", "Dewi Lestari", "Rizky Pratama" }));

        lblPaket.setText("Paket Internet");

        fPaket.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Home Basic - 10Mbps", "Home Standard - 30Mbps", "Home Ultra - 50Mbps", "Pro Business - 100Mbps" }));

        lblTeknisi.setText("Teknisi");

        fTeknisi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Andi Prasetya", "Bayu Surya", "Cahyo Wibowo" }));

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
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblPelanggan)
                            .addComponent(fPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblPaket)
                            .addComponent(fPaket, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTeknisi)
                            .addComponent(fTeknisi, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTanggal)
                            .addComponent(dpTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblBiaya)
                            .addComponent(fBiaya, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblKeterangan)
                            .addComponent(fKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(24, 24, 24))
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnCancel)
                        .addGap(8, 8, 8)
                        .addComponent(btnSave)
                        .addGap(24, 24, 24))))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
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
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24))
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
        int pelangganIdx = fPelanggan.getSelectedIndex();
        int paketIdx = fPaket.getSelectedIndex();
        int teknisiIdx = fTeknisi.getSelectedIndex();

        if (pelangganIdx < 0 || paketIdx < 0 || teknisiIdx < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan, paket, dan teknisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idPelanggan = pelangganIds[pelangganIdx];
        int idPaket = paketIds[paketIdx];
        int idTeknisi = teknisiIds[teknisiIdx];
        String tanggal = dpTanggal.getText();
        String biayaRaw = fBiaya.getText().trim();
        String biayaClean = biayaRaw.replaceAll("[^0-9]", "");
        String keterangan = fKeterangan.getText().trim();

        try {
            Connection conn = Koneksi.getConnection();
            if (existing != null) {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE installasi SET id_pelanggan = ?, id_paket = ?, id_teknisi = ?, " +
                    "tanggal_pemasangan = STR_TO_DATE(?, '%d/%m/%Y'), biaya_pemasangan = ?, keterangan = ? WHERE id = ?");
                ps.setInt(1, idPelanggan);
                ps.setInt(2, idPaket);
                ps.setInt(3, idTeknisi);
                ps.setString(4, tanggal);
                ps.setString(5, biayaClean);
                ps.setString(6, keterangan);
                ps.setInt(7, existing.getId());
                ps.executeUpdate();
                ps.close();
            } else {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO installasi (id_pelanggan, id_paket, id_teknisi, tanggal_pemasangan, biaya_pemasangan, keterangan) " +
                    "VALUES (?, ?, ?, STR_TO_DATE(?, '%d/%m/%Y'), ?, ?)");
                ps.setInt(1, idPelanggan);
                ps.setInt(2, idPaket);
                ps.setInt(3, idTeknisi);
                ps.setString(4, tanggal);
                ps.setString(5, biayaClean);
                ps.setString(6, keterangan);
                ps.executeUpdate();
                ps.close();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            return;
        }
        onSave.run();
        dispose();
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed
    private void enableSearchableComboBox(JComboBox<String> comboBox) {

        comboBox.setEditable(true);

        List<String> originalItems = new ArrayList<>();

        for (int i = 0; i < comboBox.getItemCount(); i++) {
            originalItems.add(comboBox.getItemAt(i));
        }

        JTextField textField =
            (JTextField) comboBox.getEditor().getEditorComponent();

        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {

                String text = textField.getText();

                DefaultComboBoxModel<String> model =
                    new DefaultComboBoxModel<>();

                for (String item : originalItems) {
                    if (item.toLowerCase().contains(text.toLowerCase())) {
                        model.addElement(item);
                    }
                }

                comboBox.setModel(model);

                textField.setText(text);

                comboBox.showPopup();
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private isp.operating.system.CalendarDatePicker dpTanggal;
    private javax.swing.JTextField fBiaya;
    private javax.swing.JTextField fKeterangan;
    private javax.swing.JComboBox<String> fPaket;
    private javax.swing.JComboBox<String> fPelanggan;
    private javax.swing.JComboBox<String> fTeknisi;
    private javax.swing.JLabel lblBiaya;
    private javax.swing.JLabel lblKeterangan;
    private javax.swing.JLabel lblPaket;
    private javax.swing.JLabel lblPelanggan;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel lblTeknisi;
    private javax.swing.JPanel mainPanel;
    // End of variables declaration//GEN-END:variables
}
