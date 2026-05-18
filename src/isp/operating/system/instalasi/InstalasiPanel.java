package isp.operating.system.instalasi;

import isp.operating.system.DesignConstants;
import isp.operating.system.RefreshablePanel;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstalasiPanel extends JPanel implements RefreshablePanel {
    private static final int ROWS_PER_PAGE = 15;

    private final InstalasiRepository instalasiRepository = new InstalasiRepository();
    private final List<Instalasi> instalasiList = new ArrayList<>();

    private DefaultTableModel tableModel;
    private int currentPage = 1;

    public InstalasiPanel() {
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
        txtSearch.setText("");
        txtSearch.setToolTipText("Cari instalasi");
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219)),
            BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));

        btnAdd.setFocusPainted(false);
        btnAdd.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnAdd.setOpaque(true);
        btnAdd.setContentAreaFilled(true);
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) table.getModel();
        InstalasiTableStyler.apply(
            table,
            jScrollPane1,
            this::getInstalasiByRow,
            this::editRow,
            this::deleteRow
        );
    }

    private void refreshData() {
        try {
            instalasiList.clear();
            instalasiList.addAll(loadInstalasiList());
            currentPage = 1;
            updateTable();
        } catch (SQLException e) {
            showDatabaseError("Gagal memuat data instalasi", e);
        }
    }

    private List<Instalasi> loadInstalasiList() throws SQLException {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            return instalasiRepository.findAll();
        }
        return instalasiRepository.search(keyword);
    }

    private void updateTable() {
        tableModel.setRowCount(0);

        int startIndex = (currentPage - 1) * ROWS_PER_PAGE;
        int endIndex = Math.min(startIndex + ROWS_PER_PAGE, instalasiList.size());

        for (int i = startIndex; i < endIndex; i++) {
            addTableRow(i);
        }

        updatePageInfo(startIndex, endIndex);
        updatePaginationButtons();
    }

    private void addTableRow(int dataIndex) {
        Instalasi instalasi = instalasiList.get(dataIndex);
        tableModel.addRow(new Object[]{
            dataIndex + 1,
            instalasi.getNamaPelanggan(),
            instalasi.getNamaPaket(),
            instalasi.getNamaTeknisi(),
            instalasi.getTanggalPemasangan(),
            instalasi.getBiayaPemasangan(),
            ""
        });
    }

    private void updatePageInfo(int startIndex, int endIndex) {
        int firstRow = instalasiList.isEmpty() ? 0 : startIndex + 1;
        lblPageInfo.setText("Menampilkan " + firstRow + "-" + endIndex
            + " dari " + instalasiList.size() + " data  |  Halaman "
            + currentPage + " / " + getTotalPages());
    }

    private int getTotalPages() {
        return Math.max(1, (int) Math.ceil((double) instalasiList.size() / ROWS_PER_PAGE));
    }

    private void updatePaginationButtons() {
        btnPrev.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < getTotalPages());
    }

    private void goToPage(int page) {
        currentPage = Math.max(1, Math.min(page, getTotalPages()));
        updateTable();
    }

    private void openForm(Instalasi instalasi) {
        new FormInstalasi(
            (Frame) SwingUtilities.getWindowAncestor(this),
            instalasi,
            this::refreshData
        );
    }

    private void deleteInstalasi(Instalasi instalasi) {
        if (!confirmDelete(instalasi)) {
            return;
        }

        try {
            instalasiRepository.delete(instalasi.getId());
            refreshData();
        } catch (SQLException e) {
            showDatabaseError("Gagal menghapus instalasi", e);
        }
    }

    private boolean confirmDelete(Instalasi instalasi) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin menghapus instalasi untuk \"" + instalasi.getNamaPelanggan() + "\"?\nTindakan ini tidak dapat dibatalkan.",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        return confirm == JOptionPane.YES_OPTION;
    }

    private void showDatabaseError(String message, SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            message + ":\n" + e.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private Instalasi getInstalasiByRow(int row) {
        int dataIndex = (currentPage - 1) * ROWS_PER_PAGE + row;
        if (dataIndex < 0 || dataIndex >= instalasiList.size()) {
            return null;
        }
        return instalasiList.get(dataIndex);
    }

    private void editRow(int row) {
        Instalasi instalasi = getInstalasiByRow(row);
        if (instalasi != null) {
            openForm(instalasi);
        }
    }

    private void deleteRow(int row) {
        Instalasi instalasi = getInstalasiByRow(row);
        if (instalasi != null) {
            deleteInstalasi(instalasi);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnAdd = new javax.swing.JButton();
        cardPanel = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        paginationPanel = new javax.swing.JPanel();
        lblPageInfo = new javax.swing.JLabel();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();

        setBackground(DesignConstants.BACKGROUND_COLOR);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        lblTitle.setFont(DesignConstants.FONT_TITLE);
        lblTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblTitle.setText("Instalasi");

        lblSubtitle.setFont(DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblSubtitle.setText("Kelola data instalasi dan pemasangan jaringan.");

        txtSearch.setFont(DesignConstants.FONT_BODY);
        txtSearch.setText("");
        txtSearch.setMinimumSize(new java.awt.Dimension(240, 36));
        txtSearch.setPreferredSize(new java.awt.Dimension(240, 36));
        txtSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchKeyReleased(evt);
            }
        });

        btnAdd.setBackground(DesignConstants.PRIMARY_BLUE);
        btnAdd.setFont(DesignConstants.FONT_BUTTON);
        btnAdd.setForeground(java.awt.Color.WHITE);
        btnAdd.setText("Tambah Instalasi");
        btnAdd.setMinimumSize(new java.awt.Dimension(160, 36));
        btnAdd.setPreferredSize(new java.awt.Dimension(160, 36));
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle)
                    .addComponent(lblSubtitle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 426, Short.MAX_VALUE)
                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(headerPanelLayout.createSequentialGroup()
                        .addComponent(lblTitle)
                        .addGap(0, 0, 0)
                        .addComponent(lblSubtitle))
                    .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        cardPanel.setBackground(DesignConstants.SURFACE_COLOR);
        cardPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));

        jScrollPane1.setBorder(null);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Pelanggan", "Paket", "Teknisi", "Tgl Pemasangan", "Biaya", "Aksi"
            }
        ));
        jScrollPane1.setViewportView(table);
        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setMinWidth(50);
            table.getColumnModel().getColumn(0).setPreferredWidth(50);
            table.getColumnModel().getColumn(0).setMaxWidth(60);
            table.getColumnModel().getColumn(6).setMinWidth(100);
            table.getColumnModel().getColumn(6).setPreferredWidth(110);
            table.getColumnModel().getColumn(6).setMaxWidth(120);
        }

        paginationPanel.setOpaque(false);

        lblPageInfo.setFont(DesignConstants.FONT_SMALL);
        lblPageInfo.setForeground(DesignConstants.TEXT_MUTED);
        lblPageInfo.setText("Menampilkan 1-15 dari 24 data  |  Halaman 1 / 2");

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

        javax.swing.GroupLayout paginationPanelLayout = new javax.swing.GroupLayout(paginationPanel);
        paginationPanel.setLayout(paginationPanelLayout);
        paginationPanelLayout.setHorizontalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paginationPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPageInfo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnPrev)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNext)
                .addContainerGap())
        );
        paginationPanelLayout.setVerticalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, paginationPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPageInfo)
                    .addComponent(btnPrev)
                    .addComponent(btnNext))
                .addContainerGap())
        );

        javax.swing.GroupLayout cardPanelLayout = new javax.swing.GroupLayout(cardPanel);
        cardPanel.setLayout(cardPanelLayout);
        cardPanelLayout.setHorizontalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
            .addComponent(paginationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(paginationPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        openForm(null);
    }//GEN-LAST:event_btnAddActionPerformed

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
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private isp.operating.system.RoundedPanel cardPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblPageInfo;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel paginationPanel;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
