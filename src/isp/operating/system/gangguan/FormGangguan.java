package isp.operating.system.gangguan;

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
import java.util.ArrayList;
import java.util.List;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;

public class FormGangguan extends JDialog {
    private final Gangguan existing;
    private final List<Gangguan> dataList;
    private final Runnable onSave;
    
    private CalendarDatePicker datePicker;

    private Map<String, Integer> pelangganMap = new HashMap<>();
    private Map<String, Integer> teknisiMap = new HashMap<>();

    public FormGangguan(Frame owner, Gangguan gangguan, java.util.List<Gangguan> dataList, Runnable onSave) {
        super(owner, gangguan == null ? "Tambah Gangguan" : "Ubah Gangguan", true);
        this.existing = gangguan;
        this.dataList = dataList;
        this.onSave = onSave;

        initComponents();
        myInit();
    }

    private void myInit() {
        getContentPane().setBackground(DesignConstants.SURFACE_COLOR);
        
        styleLabel(lPelanggan);
        fPelanggan.setPreferredSize(new Dimension(300, 36));
        fPelanggan.setFont(DesignConstants.FONT_BODY);
        fPelanggan.setCursor(new Cursor(Cursor.HAND_CURSOR));

        styleLabel(lTeknisi);
        fTeknisi.setPreferredSize(new Dimension(300, 36));
        fTeknisi.setFont(DesignConstants.FONT_BODY);
        fTeknisi.setCursor(new Cursor(Cursor.HAND_CURSOR));

        styleLabel(lTanggal);
        
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
        java.util.Date date = null;
        if (existing != null && existing.getTanggalLaporan() != null && !existing.getTanggalLaporan().isEmpty()) {
            try { date = sdf.parse(existing.getTanggalLaporan()); } catch (Exception e) { date = null; }
        }
        datePicker = new CalendarDatePicker(date);
        pTanggal.setOpaque(false);
        pTanggal.add(datePicker, BorderLayout.CENTER);

        styleLabel(lKeterangan);
        fKeterangan.setPreferredSize(new Dimension(300, 36));
        fKeterangan.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(DesignConstants.INPUT_BORDER), new EmptyBorder(8, 8, 8, 8)));

        styleLabel(lStatus);
        fStatus.setModel(new DefaultComboBoxModel<>(new String[]{"Open", "On Process", "Resolved", "Closed"}));
        fStatus.setPreferredSize(new Dimension(300, 36));
        fStatus.setFont(DesignConstants.FONT_BODY);
        fStatus.setCursor(new Cursor(Cursor.HAND_CURSOR));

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
        loadTeknisiFromDB();

        enableSearchableComboBox(fPelanggan);
        enableSearchableComboBox(fTeknisi);

        if (existing != null) {
            for (Map.Entry<String, Integer> entry : pelangganMap.entrySet()) {

                if (entry.getValue() == existing.getIdPelanggan()) {
                    fPelanggan.setSelectedItem(entry.getKey());
                    break;
                }
            }

            for (Map.Entry<String, Integer> entry : teknisiMap.entrySet()) {

                if (entry.getValue() == existing.getIdTeknisi()) {
                    fTeknisi.setSelectedItem(entry.getKey());
                    break;
                }
            }
            fKeterangan.setText(existing.getKeterangan());
            fStatus.setSelectedItem(existing.getStatusGangguan());
        }

        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void styleLabel(JLabel lbl) {
        lbl.setFont(DesignConstants.FONT_LABEL);
        lbl.setForeground(DesignConstants.TEXT_MUTED);
    }

    private void loadPelangganFromDB() {
        try {
            Connection conn = Koneksi.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT id, nama_pelanggan FROM data_pelanggan WHERE is_delete IS NULL OR is_delete = 0 ORDER BY nama_pelanggan");
            List<String> names = new ArrayList<>();
            while (rs.next()) {
                String nama = rs.getString("nama_pelanggan");

                names.add(nama);

                pelangganMap.put(nama, rs.getInt("id"));
            }
            rs.close(); stmt.close();
            fPelanggan.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pelanggan:\n" + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTeknisiFromDB() {
        try {
            Connection conn = Koneksi.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT id, nama FROM data_teknisi WHERE is_delete IS NULL OR is_delete = 0 ORDER BY nama");
            List<String> names = new ArrayList<>();
            while (rs.next()) {
               String nama = rs.getString("nama");

                names.add(nama);

                teknisiMap.put(nama, rs.getInt("id"));
            }
            rs.close(); stmt.close();
            
            fTeknisi.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat teknisi:\n" + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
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

        fPelanggan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Budi Santoso", "Siti Aminah", "Ahmad Ridwan", "Dewi Lestari", "Rizky Pratama" }));

        lTeknisi.setText("Teknisi");

        fTeknisi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Andi Prasetya", "Bayu Surya", "Cahyo Wibowo" }));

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
                .addGap(4, 4, 4)
                .addComponent(fPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lTeknisi)
                .addGap(4, 4, 4)
                .addComponent(fTeknisi, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lTanggal)
                .addGap(4, 4, 4)
                .addComponent(pTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lKeterangan)
                .addGap(4, 4, 4)
                .addComponent(fKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lStatus)
                .addGap(4, 4, 4)
                .addComponent(fStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        String pelanggan = (String) fPelanggan.getSelectedItem();
        String teknisi = (String) fTeknisi.getSelectedItem();

        if (pelanggan == null || teknisi == null){
            JOptionPane.showMessageDialog(this, "Pilih pelanggan dan teknisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idPelanggan = pelangganMap.get(pelanggan);
        int idTeknisi = teknisiMap.get(teknisi);
        String tanggal = datePicker.getText();
        String keterangan = fKeterangan.getText().trim();
        String status = (String) fStatus.getSelectedItem();

        try {
            Connection conn = Koneksi.getConnection();
            if (existing != null) {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE gangguan SET id_pelanggan = ?, id_teknisi = ?, " +
                    "tanggal_laporan = STR_TO_DATE(?, '%d/%m/%Y'), keterangan = ?, status_gangguan = ? WHERE id = ?");
                ps.setInt(1, idPelanggan);
                ps.setInt(2, idTeknisi);
                ps.setString(3, tanggal);
                ps.setString(4, keterangan);
                ps.setString(5, status);
                ps.setInt(6, existing.getId());
                ps.executeUpdate();
                ps.close();
            } else {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO gangguan (id_pelanggan, id_teknisi, tanggal_laporan, keterangan, status_gangguan) " +
                    "VALUES (?, ?, STR_TO_DATE(?, '%d/%m/%Y'), ?, ?)");
                ps.setInt(1, idPelanggan);
                ps.setInt(2, idTeknisi);
                ps.setString(3, tanggal);
                ps.setString(4, keterangan);
                ps.setString(5, status);
                ps.executeUpdate();
                ps.close();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (onSave != null) onSave.run();
        dispose();
    }//GEN-LAST:event_btnSaveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private javax.swing.JTextField fKeterangan;
    private javax.swing.JComboBox<String> fPelanggan;
    private javax.swing.JComboBox<String> fStatus;
    private javax.swing.JComboBox<String> fTeknisi;
    private javax.swing.JLabel lKeterangan;
    private javax.swing.JLabel lPelanggan;
    private javax.swing.JLabel lStatus;
    private javax.swing.JLabel lTanggal;
    private javax.swing.JLabel lTeknisi;
    private javax.swing.JPanel pTanggal;
    // End of variables declaration//GEN-END:variables
}