package isp.operating.system.penjualan_perangkat;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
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

public class FormPenjualanPerangkat extends javax.swing.JDialog {
    private final PenjualanPerangkat existing;
    private final List<PenjualanPerangkat> dataList;
    private final Runnable onSave;
    private java.util.Map<String, Integer> barangIdMap = new java.util.HashMap<>();
    private java.util.Map<String, Double> barangHargaMap = new java.util.HashMap<>();

    private int[] pelangganIds;
    private int[] barangIds;
    private double[] barangHarga;
    private List<Integer> addedBarangIds = new ArrayList<>();

    public FormPenjualanPerangkat(java.awt.Frame owner, PenjualanPerangkat existing, List<PenjualanPerangkat> dataList, Runnable onSave) {
        super(owner, existing == null ? "Tambah Penjualan" : "Ubah Penjualan", true);
        this.existing = existing;
        this.dataList = dataList;
        this.onSave = onSave;

        initComponents();
        myInit();
    }
    

    private void myInit() {
        lblPelanggan.setFont(DesignConstants.FONT_LABEL);
        lblPelanggan.setForeground(DesignConstants.TEXT_MUTED);

        fPelanggan.setFont(DesignConstants.FONT_BODY);
        fPelanggan.setCursor(new Cursor(Cursor.HAND_CURSOR));

        lblTanggal.setFont(DesignConstants.FONT_LABEL);
        lblTanggal.setForeground(DesignConstants.TEXT_MUTED);

        lblBarangTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblBarangTitle.setForeground(DesignConstants.TEXT_COLOR);

        fBarang.setFont(DesignConstants.FONT_BODY);
        fBarang.setCursor(new Cursor(Cursor.HAND_CURSOR));

        fJumlah.setModel(new SpinnerNumberModel(1, 1, 999, 1));
        fJumlah.setFont(DesignConstants.FONT_BODY);

        btnTambahBarang.setFont(DesignConstants.FONT_BUTTON);
        btnTambahBarang.setForeground(Color.WHITE);
        btnTambahBarang.setBackground(DesignConstants.PRIMARY_BLUE);
        btnTambahBarang.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnTambahBarang.setFocusPainted(false);
        btnTambahBarang.setOpaque(true);
        btnTambahBarang.setCursor(new Cursor(Cursor.HAND_CURSOR));

        itemTable.setRowHeight(36);
        itemTable.setIntercellSpacing(new Dimension(0, 1));
        itemTable.setShowHorizontalLines(true);
        itemTable.setShowVerticalLines(false);
        itemTable.setGridColor(new Color(243, 244, 246));
        itemTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        itemTable.setForeground(DesignConstants.TEXT_COLOR);
        itemTable.setBackground(DesignConstants.SURFACE_COLOR);
        itemTable.setSelectionBackground(new Color(238, 242, 255));
        itemTable.setSelectionForeground(DesignConstants.TEXT_COLOR);

        JTableHeader hdr = itemTable.getTableHeader();
        hdr.setFont(new Font("SansSerif", Font.BOLD, 11));
        hdr.setBackground(new Color(249, 250, 251));
        hdr.setForeground(new Color(100, 116, 139));
        hdr.setPreferredSize(new Dimension(100, 32));
        hdr.setReorderingAllowed(false);

        itemTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        itemTable.getColumnModel().getColumn(0).setMaxWidth(40);
        itemTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        itemTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        itemTable.getColumnModel().getColumn(3).setPreferredWidth(60);
        itemTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        itemTable.getColumnModel().getColumn(5).setPreferredWidth(50);
        itemTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        itemTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        itemTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer boldRenderer = new DefaultTableCellRenderer();
        boldRenderer.setFont(new Font("SansSerif", Font.BOLD, 12));
        itemTable.getColumnModel().getColumn(1).setCellRenderer(boldRenderer);

        DefaultTableCellRenderer monoRenderer = new DefaultTableCellRenderer();
        monoRenderer.setFont(new Font("Monospaced", Font.PLAIN, 12));
        monoRenderer.setForeground(new Color(55, 65, 81));
        itemTable.getColumnModel().getColumn(4).setCellRenderer(monoRenderer);
        itemTable.getColumnModel().getColumn(6).setCellRenderer(monoRenderer);

        scrollTable.setBorder(BorderFactory.createLineBorder(DesignConstants.BORDER_COLOR));
        scrollTable.getViewport().setBackground(DesignConstants.SURFACE_COLOR);

        btnHapusBarang.setFont(DesignConstants.FONT_BUTTON);
        btnHapusBarang.setForeground(DesignConstants.DANGER_COLOR);
        btnHapusBarang.setBackground(new Color(254, 226, 226));
        btnHapusBarang.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnHapusBarang.setFocusPainted(false);
        btnHapusBarang.setOpaque(true);
        btnHapusBarang.setCursor(new Cursor(Cursor.HAND_CURSOR));

        lblTotal.setFont(DesignConstants.FONT_LABEL);
        lblTotal.setForeground(DesignConstants.TEXT_MUTED);

        lblTotalValue.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTotalValue.setForeground(DesignConstants.TEXT_COLOR);

        btnCancel.setFont(DesignConstants.FONT_BUTTON);
        btnCancel.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnCancel.setFocusPainted(false);
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnSave.setFont(DesignConstants.FONT_BUTTON);
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(DesignConstants.PRIMARY_BLUE);
        btnSave.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnSave.setFocusPainted(false);
        btnSave.setOpaque(true);
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loadPelangganFromDB();
        loadBarangFromDB();
        
        enableSearchableComboBox(fPelanggan);
        enableSearchableComboBox(fBarang);

        if (existing != null) {
            populateForEdit();
        }

        setMinimumSize(new Dimension(660, 600));
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void loadPelangganFromDB() {
        try {
            Connection conn = Koneksi.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT id, nama_pelanggan FROM data_pelanggan " +
                "WHERE is_delete IS NULL OR is_delete = 0 " +
                "ORDER BY nama_pelanggan");

            List<String> names = new ArrayList<>();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()) {
                ids.add(rs.getInt("id"));
                names.add(rs.getString("nama_pelanggan"));
            }
            rs.close();
            stmt.close();

            pelangganIds = new int[ids.size()];
            for (int i = 0; i < ids.size(); i++) {
                pelangganIds[i] = ids.get(i);
            }
            fPelanggan.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pelanggan:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadBarangFromDB() {
        try {
            Connection conn = Koneksi.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT id, nama, jenis, merk, harga FROM data_barang " +
                "WHERE is_delete IS NULL OR is_delete = 0 " +
                "ORDER BY nama");

            List<Integer> ids = new ArrayList<>();
            List<String> display = new ArrayList<>();
            List<Double> prices = new ArrayList<>();
            while (rs.next()) {
                ids.add(rs.getInt("id"));
                String nama = rs.getString("nama");
                String merk = rs.getString("merk");
                String jenis = rs.getString("jenis");
                display.add(nama + " - " + merk + " (" + jenis + ")");
                prices.add(rs.getDouble("harga"));
            }
            rs.close();
            stmt.close();

            barangIds = new int[ids.size()];
            barangHarga = new double[prices.size()];
            for (int i = 0; i < ids.size(); i++) {
                barangIds[i] = ids.get(i);
                barangHarga[i] = prices.get(i);
            }
            for (int i = 0; i < ids.size(); i++) {

                String text = display.get(i);

                fBarang.addItem(text);

                barangIdMap.put(text, ids.get(i));
                barangHargaMap.put(text, prices.get(i));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat barang:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateForEdit() {
        for (int i = 0; i < pelangganIds.length; i++) {
            if (pelangganIds[i] == existing.getIdPelanggan()) {
                fPelanggan.setSelectedIndex(i);
                break;
            }
        }

        DefaultTableModel tm = (DefaultTableModel) itemTable.getModel();
        for (DetailPenjualan d : existing.getDetails()) {
            int no = tm.getRowCount() + 1;
            addedBarangIds.add(d.getIdBarang());
            tm.addRow(new Object[]{no, d.getNamaBarang(), d.getJenis(), d.getMerk(), d.getHargaSatuan(), d.getJumlah(), d.getSubtotal()});
        }
        recalcTotal();
    }

    private void tambahBarang() {
        String displayText = (String) fBarang.getSelectedItem();

        if (displayText == null) return;

        int idBarang = barangIdMap.get(displayText);
        double harga = barangHargaMap.get(displayText);
        String[] parts = displayText.split(" - ");
        String nama = parts[0];
        String merk = parts.length > 1 ? parts[1].replaceAll("[()]", "").trim() : "";
        String jenis = "";
        int jumlah = (int) fJumlah.getValue();
        double subtotal = harga * jumlah;

        DefaultTableModel tm = (DefaultTableModel) itemTable.getModel();
        int no = tm.getRowCount() + 1;
        addedBarangIds.add(idBarang);
        tm.addRow(new Object[]{no, nama, jenis, merk, formatRupiah(harga), jumlah, formatRupiah(subtotal)});

        recalcTotal();
        fJumlah.setValue(1);
    }

    private void hapusBarang() {
        int row = itemTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DefaultTableModel tm = (DefaultTableModel) itemTable.getModel();
        tm.removeRow(row);
        addedBarangIds.remove(row);
        renumberRows();
        recalcTotal();
    }

    private void renumberRows() {
        DefaultTableModel tm = (DefaultTableModel) itemTable.getModel();
        for (int i = 0; i < tm.getRowCount(); i++) {
            tm.setValueAt(i + 1, i, 0);
        }
    }

    private void recalcTotal() {
        DefaultTableModel tm = (DefaultTableModel) itemTable.getModel();
        long total = 0;
        for (int i = 0; i < tm.getRowCount(); i++) {
            String sub = (String) tm.getValueAt(i, 6);
            total += parseRupiah(sub);
        }
        lblTotalValue.setText(formatRupiah(total));
    }

    private String formatRupiah(double val) {
        return "Rp " + String.format("%,.0f", val).replace(",", ".");
    }

    private int parseRupiah(String s) {
        if (s == null || s.isEmpty()) return 0;
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void simpan() {
        DefaultTableModel tm = (DefaultTableModel) itemTable.getModel();
        if (tm.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal satu barang.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int pelangganIdx = fPelanggan.getSelectedIndex();
        if (pelangganIdx < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idPelanggan = pelangganIds[pelangganIdx];
        String tanggal = dpTanggal.getText();
        int totalBayar = parseRupiah(lblTotalValue.getText());

        try {
            Connection conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            if (existing != null) {
                // UPDATE transaksi_penjualan
                PreparedStatement psUpdate = conn.prepareStatement(
                    "UPDATE transaksi_penjualan SET id_pelanggan = ?, tanggal_transaksi = STR_TO_DATE(?, '%d/%m/%Y'), total_bayar = ? WHERE id = ?");
                psUpdate.setInt(1, idPelanggan);
                psUpdate.setString(2, tanggal);
                psUpdate.setInt(3, totalBayar);
                psUpdate.setInt(4, existing.getId());
                psUpdate.executeUpdate();
                psUpdate.close();

                // Hapus detail lama
                PreparedStatement psDelDetail = conn.prepareStatement("DELETE FROM detail_penjualan WHERE id_transaksi = ?");
                psDelDetail.setInt(1, existing.getId());
                psDelDetail.executeUpdate();
                psDelDetail.close();

                // Insert detail baru
                insertDetails(conn, existing.getId(), tm);
            } else {
                // INSERT transaksi_penjualan
                PreparedStatement psInsert = conn.prepareStatement(
                    "INSERT INTO transaksi_penjualan (id_pelanggan, tanggal_transaksi, total_bayar) VALUES (?, STR_TO_DATE(?, '%d/%m/%Y'), ?)",
                    Statement.RETURN_GENERATED_KEYS);
                psInsert.setInt(1, idPelanggan);
                psInsert.setString(2, tanggal);
                psInsert.setInt(3, totalBayar);
                psInsert.executeUpdate();

                int idTransaksi = 0;
                ResultSet generatedKeys = psInsert.getGeneratedKeys();
                if (generatedKeys.next()) {
                    idTransaksi = generatedKeys.getInt(1);
                }
                generatedKeys.close();
                psInsert.close();

                // Insert detail
                insertDetails(conn, idTransaksi, tm);
            }

            conn.commit();
            conn.setAutoCommit(true);
        } catch (SQLException e) {
            try {
                Koneksi.getConnection().rollback();
                Koneksi.getConnection().setAutoCommit(true);
            } catch (SQLException ex) { }
            JOptionPane.showMessageDialog(this, "Gagal menyimpan:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            return;
        }

        onSave.run();
        dispose();
    }

    private void insertDetails(Connection conn, int idTransaksi, DefaultTableModel tm) throws SQLException {
        String sql = "INSERT INTO detail_penjualan (id_transaksi, id_barang, jumlah_beli, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);

        for (int i = 0; i < tm.getRowCount(); i++) {
            int idBarang = addedBarangIds.get(i);
            int jumlah = (int) tm.getValueAt(i, 5);
            int hargaSatuan = parseRupiah((String) tm.getValueAt(i, 4));
            int subtotal = parseRupiah((String) tm.getValueAt(i, 6));

            ps.setInt(1, idTransaksi);
            ps.setInt(2, idBarang);
            ps.setInt(3, jumlah);
            ps.setInt(4, hargaSatuan);
            ps.setInt(5, subtotal);
            ps.executeUpdate();
        }

        ps.close();
    }
    private void enableSearchableComboBox(JComboBox<String> comboBox) {

        comboBox.setEditable(true);

        List<String> originalItems = new ArrayList<>();

        for (int i = 0; i < comboBox.getItemCount(); i++) {
            originalItems.add(comboBox.getItemAt(i));
        }

        JTextField textField =
            (JTextField) comboBox.getEditor().getEditorComponent();

        textField.addKeyListener(new java.awt.event.KeyAdapter() {

            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {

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
    

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlContent = new javax.swing.JPanel();
        lblPelanggan = new javax.swing.JLabel();
        fPelanggan = new javax.swing.JComboBox<>();
        lblTanggal = new javax.swing.JLabel();
        dpTanggal = new isp.operating.system.CalendarDatePicker();
        jSeparator1 = new javax.swing.JSeparator();
        lblBarangTitle = new javax.swing.JLabel();
        fBarang = new javax.swing.JComboBox<>();
        fJumlah = new javax.swing.JSpinner();
        btnTambahBarang = new javax.swing.JButton();
        scrollTable = new javax.swing.JScrollPane();
        itemTable = new javax.swing.JTable();
        btnHapusBarang = new javax.swing.JButton();
        lblTotal = new javax.swing.JLabel();
        lblTotalValue = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        btnCancel = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        pnlContent.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        pnlContent.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblPelanggan.setText("Pelanggan");

        lblTanggal.setText("Tanggal Transaksi");

        lblBarangTitle.setText("Daftar Barang");

        btnTambahBarang.setText("+ Tambah");
        btnTambahBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahBarangActionPerformed(evt);
            }
        });

        itemTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Nama Barang", "Jenis", "Merk", "Harga Satuan", "Jumlah", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollTable.setViewportView(itemTable);

        btnHapusBarang.setText("Hapus Barang");
        btnHapusBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusBarangActionPerformed(evt);
            }
        });

        lblTotal.setText("Total Bayar");

        lblTotalValue.setText("Rp 0");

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

        javax.swing.GroupLayout pnlContentLayout = new javax.swing.GroupLayout(pnlContent);
        pnlContent.setLayout(pnlContentLayout);
        pnlContentLayout.setHorizontalGroup(
            pnlContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblPelanggan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(fPelanggan, 0, 312, Short.MAX_VALUE)
            .addComponent(lblTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(dpTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jSeparator1)
            .addComponent(lblBarangTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlContentLayout.createSequentialGroup()
                .addComponent(fBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnTambahBarang))
            .addComponent(scrollTable)
            .addComponent(btnHapusBarang)
            .addGroup(pnlContentLayout.createSequentialGroup()
                .addComponent(lblTotal)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(lblTotalValue))
            .addComponent(jSeparator2)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlContentLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnCancel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSave))
        );
        pnlContentLayout.setVerticalGroup(
            pnlContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContentLayout.createSequentialGroup()
                .addComponent(lblPelanggan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblTanggal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(dpTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblBarangTitle)
                .addGap(8, 8, 8)
                .addGroup(pnlContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(fBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(fJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambahBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(scrollTable, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnHapusBarang)
                .addGap(16, 16, 16)
                .addGroup(pnlContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotal)
                    .addComponent(lblTotalValue))
                .addGap(16, 16, 16)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(pnlContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlContent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlContent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahBarangActionPerformed
        tambahBarang();
    }//GEN-LAST:event_btnTambahBarangActionPerformed

    private void btnHapusBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusBarangActionPerformed
        hapusBarang();
    }//GEN-LAST:event_btnHapusBarangActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        simpan();
    }//GEN-LAST:event_btnSaveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnHapusBarang;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnTambahBarang;
    private javax.swing.JComboBox<String> fBarang;
    private javax.swing.JComboBox<String> fPelanggan;
    private javax.swing.JSpinner fJumlah;
    private javax.swing.JTable itemTable;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private isp.operating.system.CalendarDatePicker dpTanggal;
    private javax.swing.JLabel lblBarangTitle;
    private javax.swing.JLabel lblPelanggan;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalValue;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JScrollPane scrollTable;
    // End of variables declaration//GEN-END:variables
}
