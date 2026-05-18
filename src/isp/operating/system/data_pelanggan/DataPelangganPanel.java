package isp.operating.system.data_pelanggan;

import isp.operating.system.DesignConstants;
import isp.operating.system.RefreshablePanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DataPelangganPanel extends JPanel implements RefreshablePanel {
    private static final int ROWS_PER_PAGE = 15;

    private final PelangganRepository pelangganRepository = new PelangganRepository();
    private final List<Pelanggan> pelangganList = new ArrayList<>();

    private DefaultTableModel tableModel;
    private int currentPage = 1;

    public DataPelangganPanel() {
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
        txtSearch.setToolTipText("Cari pelanggan");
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
        PelangganTableStyler.apply(
            table,
            spTable,
            this::getPelangganByRow,
            this::editRow,
            this::deleteRow
        );
    }

    private void refreshData() {
        try {
            pelangganList.clear();
            pelangganList.addAll(loadPelangganList());
            currentPage = 1;
            updateTable();
        } catch (SQLException e) {
            showDatabaseError("Gagal memuat data pelanggan", e);
        }
    }

    private List<Pelanggan> loadPelangganList() throws SQLException {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            return pelangganRepository.findAll();
        }
        return pelangganRepository.search(keyword);
    }

    private void updateTable() {
        tableModel.setRowCount(0);

        int startIndex = (currentPage - 1) * ROWS_PER_PAGE;
        int endIndex = Math.min(startIndex + ROWS_PER_PAGE, pelangganList.size());

        for (int i = startIndex; i < endIndex; i++) {
            addTableRow(i);
        }

        updatePageInfo(startIndex, endIndex);
        updatePaginationButtons();
    }

    private void addTableRow(int dataIndex) {
        Pelanggan pelanggan = pelangganList.get(dataIndex);
        tableModel.addRow(new Object[]{
            dataIndex + 1,
            pelanggan.getNama(),
            pelanggan.getEmail(),
            pelanggan.getNoTelepon(),
            pelanggan.getAlamat(),
            pelanggan.getStatus(),
            ""
        });
    }

    private void updatePageInfo(int startIndex, int endIndex) {
        int firstRow = pelangganList.isEmpty() ? 0 : startIndex + 1;
        lblPageInfo.setText("Menampilkan " + firstRow + "-" + endIndex
            + " dari " + pelangganList.size() + " data  |  Halaman "
            + currentPage + " / " + getTotalPages());
    }

    private int getTotalPages() {
        return Math.max(1, (int) Math.ceil((double) pelangganList.size() / ROWS_PER_PAGE));
    }

    private void updatePaginationButtons() {
        btnPrev.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < getTotalPages());
    }

    private void goToPage(int page) {
        currentPage = Math.max(1, Math.min(page, getTotalPages()));
        updateTable();
    }

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {
        openForm(null);
    }

    private void btnPrevActionPerformed(java.awt.event.ActionEvent evt) {
        goToPage(currentPage - 1);
    }

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {
        goToPage(currentPage + 1);
    }

    private void txtSearchKeyReleased(java.awt.event.KeyEvent evt) {
        refreshData();
    }

    private void openForm(Pelanggan pelanggan) {
        new FormPelanggan(
            (Frame) SwingUtilities.getWindowAncestor(this),
            pelanggan,
            this::refreshData
        );
    }

    private void deletePelanggan(Pelanggan pelanggan) {
        if (!confirmDelete(pelanggan)) {
            return;
        }

        try {
            pelangganRepository.softDelete(pelanggan.getId());
            refreshData();
        } catch (SQLException e) {
            showDatabaseError("Gagal menghapus pelanggan", e);
        }
    }

    private boolean confirmDelete(Pelanggan pelanggan) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin menghapus pelanggan \"" + pelanggan.getNama() + "\"?\nTindakan ini tidak dapat dibatalkan.",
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

    private Pelanggan getPelangganByRow(int row) {
        int dataIndex = (currentPage - 1) * ROWS_PER_PAGE + row;
        if (dataIndex < 0 || dataIndex >= pelangganList.size()) {
            return null;
        }
        return pelangganList.get(dataIndex);
    }

    private void editRow(int row) {
        Pelanggan pelanggan = getPelangganByRow(row);
        if (pelanggan != null) {
            openForm(pelanggan);
        }
    }

    private void deleteRow(int row) {
        Pelanggan pelanggan = getPelangganByRow(row);
        if (pelanggan != null) {
            deletePelanggan(pelanggan);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        txtSearch = new javax.swing.JTextField();
        tableCard = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        spTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        paginationPanel = new javax.swing.JPanel();
        lblPageInfo = new javax.swing.JLabel();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();

        setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        lblTitle.setFont(isp.operating.system.DesignConstants.FONT_TITLE);
        lblTitle.setForeground(isp.operating.system.DesignConstants.TEXT_COLOR);
        lblTitle.setText("Master Pelanggan");

        lblSubtitle.setFont(isp.operating.system.DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblSubtitle.setText("Kelola data pelanggan dan informasi instalasi jaringan.");

        btnAdd.setBackground(isp.operating.system.DesignConstants.PRIMARY_BLUE);
        btnAdd.setFont(isp.operating.system.DesignConstants.FONT_BUTTON);
        btnAdd.setForeground(java.awt.Color.WHITE);
        btnAdd.setText("Tambah Pelanggan");
        btnAdd.setMinimumSize(new java.awt.Dimension(160, 36));
        btnAdd.setPreferredSize(new java.awt.Dimension(160, 36));
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        txtSearch.setFont(isp.operating.system.DesignConstants.FONT_BODY);
        txtSearch.setText("");
        txtSearch.setMinimumSize(new java.awt.Dimension(240, 36));
        txtSearch.setPreferredSize(new java.awt.Dimension(240, 36));
        txtSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchKeyReleased(evt);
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 364, Short.MAX_VALUE)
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

        tableCard.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        tableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));

        spTable.setBorder(null);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Nama", "Email", "No Telepon", "Alamat", "Status", "Aksi"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spTable.setViewportView(table);

        paginationPanel.setOpaque(false);

        lblPageInfo.setFont(isp.operating.system.DesignConstants.FONT_SMALL);
        lblPageInfo.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblPageInfo.setText("Page Info");

        btnPrev.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        btnPrev.setFont(isp.operating.system.DesignConstants.FONT_BODY);
        btnPrev.setForeground(isp.operating.system.DesignConstants.TEXT_COLOR);
        btnPrev.setText("◀");
        btnPrev.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrevActionPerformed(evt);
            }
        });

        btnNext.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        btnNext.setFont(isp.operating.system.DesignConstants.FONT_BODY);
        btnNext.setForeground(isp.operating.system.DesignConstants.TEXT_COLOR);
        btnNext.setText("▶");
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
                .addGap(4, 4, 4)
                .addComponent(btnNext)
                .addContainerGap())
        );
        paginationPanelLayout.setVerticalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paginationPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPageInfo)
                    .addComponent(btnPrev)
                    .addComponent(btnNext))
                .addGap(4, 4, 4))
        );

        javax.swing.GroupLayout tableCardLayout = new javax.swing.GroupLayout(tableCard);
        tableCard.setLayout(tableCardLayout);
        tableCardLayout.setHorizontalGroup(
            tableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(spTable)
            .addComponent(paginationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        tableCardLayout.setVerticalGroup(
            tableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tableCardLayout.createSequentialGroup()
                .addComponent(spTable, javax.swing.GroupLayout.DEFAULT_SIZE, 346, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(paginationPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(tableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(tableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblPageInfo;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel paginationPanel;
    private javax.swing.JScrollPane spTable;
    private javax.swing.JTable table;
    private isp.operating.system.RoundedPanel tableCard;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
