package isp.operating.system.penjualan_perangkat;

import isp.operating.system.DesignConstants;
import isp.operating.system.RefreshablePanel;

import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.Frame;

import isp.operating.system.util.DialogHelper;
import isp.operating.system.util.PaginationHelper;
import isp.operating.system.util.PanelStyleSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PenjualanPerangkatPanel extends JPanel implements RefreshablePanel {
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

    @Override
    public void refreshPage() {
        refreshData();
    }

    private void setupHeader() {
        PanelStyleSupport.styleSearchField(txtSearch, "Cari penjualan");
        PanelStyleSupport.styleAddButton(btnTambah);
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
            DialogHelper.showDatabaseError(this, "Gagal memuat data penjualan", e);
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

        int startIndex = PaginationHelper.startIndex(currentPage, ROWS_PER_PAGE);
        int endIndex = PaginationHelper.endIndex(currentPage, ROWS_PER_PAGE, penjualanList.size());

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
        lblPageInfo.setText(PaginationHelper.pageInfoText(
            startIndex, endIndex, penjualanList.size(), currentPage, getTotalPages()));
    }

    private int getTotalPages() {
        return PaginationHelper.totalPages(penjualanList.size(), ROWS_PER_PAGE);
    }

    private void updatePaginationButtons() {
        PaginationHelper.updateButtons(btnPrev, btnNext, currentPage, getTotalPages());
    }

    private void goToPage(int page) {
        currentPage = PaginationHelper.clampPage(page, getTotalPages());
        updateTable();
    }

    private void openForm(PenjualanPerangkat penjualan) {
        new FormPenjualanPerangkat(
            (Frame) SwingUtilities.getWindowAncestor(this),
            penjualan,
            this::refreshData
        );
    }

    private boolean confirmDelete(PenjualanPerangkat penjualan) {
        return DialogHelper.confirmDelete(this, "penjualan untuk pelanggan", penjualan.getNamaPelanggan());
    }

    private void deletePenjualan(PenjualanPerangkat penjualan) {
        if (!confirmDelete(penjualan)) {
            return;
        }

        try {
            penjualanRepository.delete(penjualan.getId());
            refreshData();
        } catch (SQLException e) {
            DialogHelper.showDatabaseError(this, "Gagal menghapus penjualan", e);
        }
    }

    private void showDatabaseError(String message, SQLException e) {
        DialogHelper.showDatabaseError(this, message, e);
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
        dialog.setSize(680, 420);
        dialog.setLocationRelativeTo(this);

        PenjualanPerangkatDetailPanel detailPanel = new PenjualanPerangkatDetailPanel();
        detailPanel.showDetail(penjualan);
        detailPanel.setCloseAction(dialog::dispose);
        dialog.setContentPane(detailPanel);

        dialog.setVisible(true);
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
