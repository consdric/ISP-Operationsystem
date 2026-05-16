package isp.operating.system.penjualan_perangkat;

import isp.operating.system.DesignConstants;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PenjualanPerangkatPanel extends JPanel {
    private static final int ROWS_PER_PAGE = 15;

    private final PenjualanPerangkatRepository penjualanRepository = new PenjualanPerangkatRepository();
    private final List<PenjualanPerangkat> penjualanList = new ArrayList<>();

    private DefaultTableModel tableModel;
    private int currentPage = 1;

    public PenjualanPerangkatPanel() {
        initComponents();
        initPage();
    }

    private void initPage() {
        setupHeader();
        setupTable();
        refreshData();
    }

    private void setupHeader() {
        txtSearch.setText("");
        txtSearch.setToolTipText("Cari penjualan");
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219)),
            BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));

        btnTambah.setFocusPainted(false);
        btnTambah.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnTambah.setOpaque(true);
        btnTambah.setContentAreaFilled(true);
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) table.getModel();
        PenjualanPerangkatTableStyler.apply(
            table,
            jScrollPane1,
            this::detailRow,
            this::editRow,
            this::deleteRow
        );
    }

    private void refreshData() {
        try {
            penjualanList.clear();
            penjualanList.addAll(loadPenjualanList());
            currentPage = 1;
            updateTable();
        } catch (SQLException e) {
            showDatabaseError("Gagal memuat data penjualan", e);
        }
    }

    private List<PenjualanPerangkat> loadPenjualanList() throws SQLException {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            return penjualanRepository.findAll();
        }
        return penjualanRepository.search(keyword);
    }

    private void updateTable() {
        tableModel.setRowCount(0);

        int startIndex = (currentPage - 1) * ROWS_PER_PAGE;
        int endIndex = Math.min(startIndex + ROWS_PER_PAGE, penjualanList.size());

        for (int i = startIndex; i < endIndex; i++) {
            addTableRow(i);
        }

        updatePageInfo(startIndex, endIndex);
        updatePaginationButtons();
    }

    private void addTableRow(int dataIndex) {
        PenjualanPerangkat penjualan = penjualanList.get(dataIndex);
        tableModel.addRow(new Object[]{
            dataIndex + 1,
            penjualan.getNamaPelanggan(),
            penjualan.getTanggalTransaksi(),
            penjualan.getTotalBayar(),
            ""
        });
    }

    private void updatePageInfo(int startIndex, int endIndex) {
        int firstRow = penjualanList.isEmpty() ? 0 : startIndex + 1;
        lblPageInfo.setText("Menampilkan " + firstRow + "-" + endIndex
            + " dari " + penjualanList.size() + " data | Halaman "
            + currentPage + " / " + getTotalPages());
    }

    private int getTotalPages() {
        return Math.max(1, (int) Math.ceil((double) penjualanList.size() / ROWS_PER_PAGE));
    }

    private void updatePaginationButtons() {
        btnPrev.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < getTotalPages());
    }

    private void goToPage(int page) {
        currentPage = Math.max(1, Math.min(page, getTotalPages()));
        updateTable();
    }

    private void openForm(PenjualanPerangkat penjualan) {
        new FormPenjualanPerangkat(
            (Frame) SwingUtilities.getWindowAncestor(this),
            penjualan,
            this::refreshData
        );
    }

    private void deletePenjualan(PenjualanPerangkat penjualan) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin menghapus penjualan untuk pelanggan \"" + penjualan.getNamaPelanggan() + "\"?\nTindakan ini tidak dapat dibatalkan.",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            penjualanRepository.delete(penjualan.getId());
            refreshData();
        } catch (SQLException e) {
            showDatabaseError("Gagal menghapus penjualan", e);
        }
    }

    private void showDatabaseError(String message, SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            message + ":\n" + e.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private PenjualanPerangkat getPenjualanByRow(int row) {
        int dataIndex = (currentPage - 1) * ROWS_PER_PAGE + row;
        if (dataIndex < 0 || dataIndex >= penjualanList.size()) {
            return null;
        }
        return penjualanList.get(dataIndex);
    }

    private void showDetailDialog(PenjualanPerangkat penjualan) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Detail Transaksi #" + penjualan.getId(), true);
        dialog.setLayout(new BorderLayout(0, 0));
        dialog.setSize(680, 420);
        dialog.setLocationRelativeTo(this);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(DesignConstants.SURFACE_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));

        JLabel title = new JLabel("Detail Transaksi #" + penjualan.getId());
        title.setFont(DesignConstants.FONT_TITLE);
        title.setForeground(DesignConstants.TEXT_COLOR);
        topPanel.add(title, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new GridLayout(1, 3, 24, 0));
        infoPanel.setBackground(DesignConstants.SURFACE_COLOR);
        infoPanel.add(createInfoLabel("Pelanggan", penjualan.getNamaPelanggan()));
        infoPanel.add(createInfoLabel("Tanggal", penjualan.getTanggalTransaksi()));
        infoPanel.add(createInfoLabel("Total", penjualan.getTotalBayar()));
        topPanel.add(infoPanel, BorderLayout.CENTER);
        dialog.add(topPanel, BorderLayout.NORTH);

        JTable detailTable = createDetailTable(penjualan);
        JScrollPane scrollPane = new JScrollPane(detailTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
        dialog.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(DesignConstants.SURFACE_COLOR);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(12, 24, 16, 24));
        JButton btnClose = new JButton("Tutup");
        btnClose.setFont(DesignConstants.FONT_BUTTON);
        btnClose.setForeground(DesignConstants.TEXT_COLOR);
        btnClose.setBackground(new Color(243, 244, 246));
        btnClose.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnClose.setFocusPainted(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.setOpaque(true);
        btnClose.addActionListener(event -> dialog.dispose());
        bottomPanel.add(btnClose);
        dialog.add(bottomPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JPanel createInfoLabel(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setBackground(DesignConstants.SURFACE_COLOR);

        JLabel lblName = new JLabel(label);
        lblName.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblName.setForeground(DesignConstants.TEXT_MUTED);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblValue.setForeground(DesignConstants.TEXT_COLOR);

        panel.add(lblName, BorderLayout.NORTH);
        panel.add(lblValue, BorderLayout.CENTER);
        return panel;
    }

    private JTable createDetailTable(PenjualanPerangkat penjualan) {
        DefaultTableModel detailModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        detailModel.setColumnIdentifiers(new String[]{"No", "Nama Barang", "Jumlah", "Harga Satuan", "Subtotal"});

        int no = 1;
        for (DetailPenjualan detail : penjualan.getDetails()) {
            detailModel.addRow(new Object[]{
                no++,
                detail.getNamaBarang(),
                detail.getJumlah(),
                detail.getHargaSatuan(),
                detail.getSubtotal()
            });
        }

        JTable detailTable = new JTable(detailModel);
        detailTable.setRowHeight(40);
        detailTable.setIntercellSpacing(new Dimension(0, 1));
        detailTable.setShowHorizontalLines(true);
        detailTable.setShowVerticalLines(false);
        detailTable.setGridColor(new Color(243, 244, 246));
        detailTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        detailTable.setForeground(DesignConstants.TEXT_COLOR);
        detailTable.setBackground(DesignConstants.SURFACE_COLOR);
        detailTable.setSelectionBackground(new Color(238, 242, 255));

        JTableHeader header = detailTable.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(249, 250, 251));
        header.setForeground(new Color(100, 116, 139));
        header.setPreferredSize(new Dimension(100, 38));
        ((javax.swing.table.DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        detailTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        detailTable.getColumnModel().getColumn(0).setMaxWidth(50);
        return detailTable;
    }

    private void detailRow(int row) {
        PenjualanPerangkat penjualan = getPenjualanByRow(row);
        if (penjualan != null) {
            showDetailDialog(penjualan);
        }
    }

    private void editRow(int row) {
        PenjualanPerangkat penjualan = getPenjualanByRow(row);
        if (penjualan != null) {
            openForm(penjualan);
        }
    }

    private void deleteRow(int row) {
        PenjualanPerangkat penjualan = getPenjualanByRow(row);
        if (penjualan != null) {
            deletePenjualan(penjualan);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        cardTable = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        lblPageInfo = new javax.swing.JLabel();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();

        setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        titleLabel.setFont(DesignConstants.FONT_TITLE);
        titleLabel.setForeground(DesignConstants.TEXT_COLOR);
        titleLabel.setText("Penjualan Perangkat");

        subtitleLabel.setFont(DesignConstants.FONT_SUBTITLE);
        subtitleLabel.setForeground(DesignConstants.TEXT_MUTED);
        subtitleLabel.setText("Kelola data transaksi penjualan perangkat.");

        txtSearch.setFont(DesignConstants.FONT_BODY);
        txtSearch.setMinimumSize(new java.awt.Dimension(240, 36));
        txtSearch.setPreferredSize(new java.awt.Dimension(240, 36));
        txtSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchKeyReleased(evt);
            }
        });

        btnTambah.setBackground(DesignConstants.PRIMARY_BLUE);
        btnTambah.setFont(DesignConstants.FONT_BUTTON);
        btnTambah.setForeground(java.awt.Color.WHITE);
        btnTambah.setText("Tambah Penjualan");
        btnTambah.setMinimumSize(new java.awt.Dimension(160, 36));
        btnTambah.setPreferredSize(new java.awt.Dimension(160, 36));
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        cardTable.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        cardTable.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));

        jScrollPane1.setBorder(null);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Pelanggan", "Tanggal Transaksi", "Total Bayar", "Aksi"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(table);
        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setPreferredWidth(50);
            table.getColumnModel().getColumn(0).setMaxWidth(60);
            table.getColumnModel().getColumn(4).setMinWidth(140);
            table.getColumnModel().getColumn(4).setPreferredWidth(160);
            table.getColumnModel().getColumn(4).setMaxWidth(170);
        }

        lblPageInfo.setFont(DesignConstants.FONT_SMALL);
        lblPageInfo.setForeground(DesignConstants.TEXT_MUTED);
        lblPageInfo.setText("Menampilkan 1-15 dari 25 data | Halaman 1 / 2");

        btnPrev.setBackground(DesignConstants.SURFACE_COLOR);
        btnPrev.setFont(DesignConstants.FONT_BODY);
        btnPrev.setForeground(DesignConstants.TEXT_COLOR);
        btnPrev.setText("\u25c0");
        btnPrev.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrevActionPerformed(evt);
            }
        });

        btnNext.setBackground(DesignConstants.SURFACE_COLOR);
        btnNext.setFont(DesignConstants.FONT_BODY);
        btnNext.setForeground(DesignConstants.TEXT_COLOR);
        btnNext.setText("\u25b6");
        btnNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNextActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout cardTableLayout = new javax.swing.GroupLayout(cardTable);
        cardTable.setLayout(cardTableLayout);
        cardTableLayout.setHorizontalGroup(
            cardTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 336, Short.MAX_VALUE)
            .addGroup(cardTableLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblPageInfo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnPrev)
                .addGap(4, 4, 4)
                .addComponent(btnNext)
                .addGap(8, 8, 8))
        );
        cardTableLayout.setVerticalGroup(
            cardTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTableLayout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addGroup(cardTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPageInfo)
                    .addComponent(btnPrev)
                    .addComponent(btnNext))
                .addGap(4, 4, 4))
        );

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(titleLabel)
                    .addComponent(subtitleLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 332, Short.MAX_VALUE)
                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(headerPanelLayout.createSequentialGroup()
                        .addComponent(titleLabel)
                        .addGap(0, 0, 0)
                        .addComponent(subtitleLabel))
                    .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(cardTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(cardTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        openForm(null);
    }//GEN-LAST:event_btnTambahActionPerformed

    private void txtSearchKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchKeyReleased
        refreshData();
    }//GEN-LAST:event_txtSearchKeyReleased

    private void btnPrevActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevActionPerformed
        goToPage(currentPage - 1);
    }//GEN-LAST:event_btnPrevActionPerformed

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextActionPerformed
        goToPage(currentPage + 1);
    }//GEN-LAST:event_btnNextActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private javax.swing.JButton btnTambah;
    private isp.operating.system.RoundedPanel cardTable;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblPageInfo;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JTable table;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
