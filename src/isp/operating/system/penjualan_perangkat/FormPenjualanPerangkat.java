package isp.operating.system.penjualan_perangkat;

import isp.operating.system.DesignConstants;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FormPenjualanPerangkat extends JDialog {
    private final PenjualanPerangkatRepository penjualanRepository = new PenjualanPerangkatRepository();
    private final PenjualanPerangkat existing;
    private final Runnable onSave;

    private final List<Integer> selectedBarangIds = new ArrayList<>();
    private List<PenjualanPerangkatRepository.PelangganOption> pelangganOptions = new ArrayList<>();
    private List<PenjualanPerangkatRepository.BarangOption> barangOptions = new ArrayList<>();

    public FormPenjualanPerangkat(Frame owner, PenjualanPerangkat existing, Runnable onSave) {
        super(owner, existing == null ? "Tambah Penjualan" : "Ubah Penjualan", true);
        this.existing = existing;
        this.onSave = onSave;

        initComponents();
        setupForm();
    }

    private void setupForm() {
        setupLabels();
        setupFields();
        setupButtons();
        setupItemTable();
        loadOptions();
        fillForm();
        setMinimumSize(new Dimension(660, 600));
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void setupLabels() {
        lblPelanggan.setFont(DesignConstants.FONT_LABEL);
        lblPelanggan.setForeground(DesignConstants.TEXT_MUTED);
        lblTanggal.setFont(DesignConstants.FONT_LABEL);
        lblTanggal.setForeground(DesignConstants.TEXT_MUTED);
        lblBarangTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        lblBarangTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblTotal.setFont(DesignConstants.FONT_LABEL);
        lblTotal.setForeground(DesignConstants.TEXT_MUTED);
        lblTotalValue.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        lblTotalValue.setForeground(DesignConstants.TEXT_COLOR);
    }

    private void setupFields() {
        fPelanggan.setFont(DesignConstants.FONT_BODY);
        fBarang.setFont(DesignConstants.FONT_BODY);
        fPelanggan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        fBarang.setCursor(new Cursor(Cursor.HAND_CURSOR));
        fJumlah.setModel(new SpinnerNumberModel(1, 1, 999, 1));
        fJumlah.setFont(DesignConstants.FONT_BODY);
    }

    private void setupButtons() {
        btnTambahBarang.setFont(DesignConstants.FONT_BUTTON);
        btnTambahBarang.setForeground(Color.WHITE);
        btnTambahBarang.setBackground(DesignConstants.PRIMARY_BLUE);
        btnTambahBarang.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnTambahBarang.setFocusPainted(false);
        btnTambahBarang.setOpaque(true);
        btnTambahBarang.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnHapusBarang.setFont(DesignConstants.FONT_BUTTON);
        btnHapusBarang.setForeground(DesignConstants.DANGER_COLOR);
        btnHapusBarang.setBackground(new Color(254, 226, 226));
        btnHapusBarang.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnHapusBarang.setFocusPainted(false);
        btnHapusBarang.setOpaque(true);
        btnHapusBarang.setCursor(new Cursor(Cursor.HAND_CURSOR));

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
    }

    private void setupItemTable() {
        itemTable.setRowHeight(36);
        itemTable.setIntercellSpacing(new Dimension(0, 1));
        itemTable.setShowHorizontalLines(true);
        itemTable.setShowVerticalLines(false);
        itemTable.setGridColor(new Color(243, 244, 246));
        itemTable.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        itemTable.setForeground(DesignConstants.TEXT_COLOR);
        itemTable.setBackground(DesignConstants.SURFACE_COLOR);
        itemTable.setSelectionBackground(new Color(238, 242, 255));
        itemTable.setSelectionForeground(DesignConstants.TEXT_COLOR);

        JTableHeader header = itemTable.getTableHeader();
        header.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
        header.setBackground(new Color(249, 250, 251));
        header.setForeground(new Color(100, 116, 139));
        header.setPreferredSize(new Dimension(100, 32));
        header.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        itemTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        itemTable.getColumnModel().getColumn(0).setMaxWidth(40);
        itemTable.getColumnModel().getColumn(5).setPreferredWidth(60);
        itemTable.getColumnModel().getColumn(5).setMaxWidth(70);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        itemTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        itemTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        scrollTable.setBorder(BorderFactory.createLineBorder(DesignConstants.BORDER_COLOR));
        scrollTable.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
    }

    private void loadOptions() {
        try {
            pelangganOptions = penjualanRepository.findPelangganOptions();
            barangOptions = penjualanRepository.findBarangOptions();
        } catch (SQLException e) {
            showDatabaseError("Gagal memuat pilihan data", e);
            pelangganOptions = new ArrayList<>();
            barangOptions = new ArrayList<>();
        }

        fillPelangganCombo();
        fillBarangCombo();
    }

    private void fillPelangganCombo() {
        DefaultComboBoxModel<PenjualanPerangkatRepository.PelangganOption> model = new DefaultComboBoxModel<>();
        for (PenjualanPerangkatRepository.PelangganOption option : pelangganOptions) {
            model.addElement(option);
        }
        fPelanggan.setModel(model);
    }

    private void fillBarangCombo() {
        DefaultComboBoxModel<PenjualanPerangkatRepository.BarangOption> model = new DefaultComboBoxModel<>();
        for (PenjualanPerangkatRepository.BarangOption option : barangOptions) {
            model.addElement(option);
        }
        fBarang.setModel(model);
    }

    private void fillForm() {
        if (existing == null) {
            return;
        }

        selectPelanggan(existing.getIdPelanggan());

        DefaultTableModel itemTableModel = (DefaultTableModel) itemTable.getModel();
        for (DetailPenjualan detail : existing.getDetails()) {
            selectedBarangIds.add(detail.getIdBarang());
            itemTableModel.addRow(new Object[]{
                itemTableModel.getRowCount() + 1,
                detail.getNamaBarang(),
                detail.getJenis(),
                detail.getMerk(),
                detail.getHargaSatuan(),
                detail.getJumlah(),
                detail.getSubtotal()
            });
        }
        recalculateTotal();
    }

    private void selectPelanggan(int pelangganId) {
        for (int i = 0; i < fPelanggan.getItemCount(); i++) {
            PenjualanPerangkatRepository.PelangganOption option = fPelanggan.getItemAt(i);
            if (option != null && option.getId() == pelangganId) {
                fPelanggan.setSelectedIndex(i);
                return;
            }
        }
    }

    private void addBarang() {
        PenjualanPerangkatRepository.BarangOption option =
            (PenjualanPerangkatRepository.BarangOption) fBarang.getSelectedItem();
        if (option == null) {
            return;
        }

        int jumlah = Integer.parseInt(fJumlah.getValue().toString());
        double subtotal = option.getHarga() * jumlah;

        selectedBarangIds.add(option.getId());
        DefaultTableModel itemTableModel = (DefaultTableModel) itemTable.getModel();
        itemTableModel.addRow(new Object[]{
            itemTableModel.getRowCount() + 1,
            option.getNama(),
            option.getJenis(),
            option.getMerk(),
            formatRupiah(option.getHarga()),
            jumlah,
            formatRupiah(subtotal)
        });

        recalculateTotal();
        fJumlah.setValue(1);
    }

    private void removeBarang() {
        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ((DefaultTableModel) itemTable.getModel()).removeRow(selectedRow);
        selectedBarangIds.remove(selectedRow);
        renumberRows();
        recalculateTotal();
    }

    private void renumberRows() {
        DefaultTableModel itemTableModel = (DefaultTableModel) itemTable.getModel();
        for (int i = 0; i < itemTableModel.getRowCount(); i++) {
            itemTableModel.setValueAt(i + 1, i, 0);
        }
    }

    private void recalculateTotal() {
        DefaultTableModel itemTableModel = (DefaultTableModel) itemTable.getModel();
        int total = 0;
        for (int i = 0; i < itemTableModel.getRowCount(); i++) {
            total += cleanRupiah(itemTableModel.getValueAt(i, 6).toString());
        }
        lblTotalValue.setText(formatRupiah(total));
    }

    private PenjualanPerangkat readFormData() {
        PenjualanPerangkat penjualan = new PenjualanPerangkat();
        if (existing != null) {
            penjualan.setId(existing.getId());
        }

        PenjualanPerangkatRepository.PelangganOption pelanggan =
            (PenjualanPerangkatRepository.PelangganOption) fPelanggan.getSelectedItem();
        if (pelanggan != null) {
            penjualan.setIdPelanggan(pelanggan.getId());
            penjualan.setNamaPelanggan(pelanggan.toString());
        }

        penjualan.setTanggalTransaksi(dpTanggal.getText().trim());
        penjualan.setTotalBayar(lblTotalValue.getText());
        return penjualan;
    }

    private boolean isInputValid() {
        if (fPelanggan.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (dpTanggal.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal transaksi tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (((DefaultTableModel) itemTable.getModel()).getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal satu barang.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void savePenjualan() {
        if (!isInputValid()) {
            return;
        }

        try {
            penjualanRepository.save(readFormData(), (DefaultTableModel) itemTable.getModel(), selectedBarangIds);
        } catch (SQLException e) {
            showDatabaseError("Gagal menyimpan", e);
            return;
        }

        if (onSave != null) {
            onSave.run();
        }
        dispose();
    }

    private void showDatabaseError(String message, SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            message + ":\n" + e.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private String formatRupiah(double value) {
        return "Rp " + String.format("%,.0f", value).replace(",", ".");
    }

    private int cleanRupiah(String value) {
        String numberOnly = value == null ? "" : value.replaceAll("[^0-9]", "");
        if (numberOnly.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(numberOnly);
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
                .addComponent(fBarang, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
        addBarang();
    }//GEN-LAST:event_btnTambahBarangActionPerformed

    private void btnHapusBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusBarangActionPerformed
        removeBarang();
    }//GEN-LAST:event_btnHapusBarangActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        savePenjualan();
    }//GEN-LAST:event_btnSaveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnHapusBarang;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnTambahBarang;
    private isp.operating.system.CalendarDatePicker dpTanggal;
    private javax.swing.JComboBox<PenjualanPerangkatRepository.BarangOption> fBarang;
    private javax.swing.JComboBox<PenjualanPerangkatRepository.PelangganOption> fPelanggan;
    private javax.swing.JSpinner fJumlah;
    private javax.swing.JTable itemTable;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel lblBarangTitle;
    private javax.swing.JLabel lblPelanggan;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalValue;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JScrollPane scrollTable;
    // End of variables declaration//GEN-END:variables
}
