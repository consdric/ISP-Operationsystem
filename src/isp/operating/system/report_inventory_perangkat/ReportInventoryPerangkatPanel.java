package isp.operating.system.report_inventory_perangkat;

import isp.operating.system.DesignConstants;
import isp.operating.system.RefreshablePanel;
import isp.operating.system.RoundedPanel;
import isp.operating.system.util.ReportTableStyler;
import isp.operating.system.util.DialogHelper;
import isp.operating.system.util.ReportExporter;
import isp.operating.system.util.PaginationHelper;
import isp.operating.system.util.Rupiah;

import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import isp.operating.system.util.JasperReportManager;
import java.util.HashMap;

public class ReportInventoryPerangkatPanel extends JPanel implements RefreshablePanel {
    private static final int ROWS_PER_PAGE = 15;

    private javax.swing.JButton btnPrint;

    private DefaultTableModel tableModel;
    private final ReportInventoryRepository repository = new ReportInventoryRepository();
    private final List<ReportInventory> inventoryList = new ArrayList<>();
    private int currentPage = 1;

    public ReportInventoryPerangkatPanel() {
        initComponents();
        initPage();
    }

    private void initPage() {
        setupButtons();
        setupTable();
        if (!java.beans.Beans.isDesignTime()) {
            loadData();
        }
    }

    @Override
    public void refreshPage() {
        loadData();
    }

    private void setupButtons() {
        styleHeaderButton(btnExport, DesignConstants.SUCCESS_COLOR);

        btnPrint = new javax.swing.JButton("Print Report");
        styleHeaderButton(btnPrint, DesignConstants.PRIMARY_BLUE);
        
        btnPrint.addActionListener(e -> {
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("JUDUL", "LAPORAN INVENTORY PERANGKAT");
            parameters.put("KETERANGAN", "Posisi stok per " + JasperReportManager.hariIni());
            parameters.put("USER_DIVISI", "Divisi Warehouse");
            parameters.put("USER_NAMA", "Staff Inventory");
            JasperReportManager.showReportWithCollection("report_inventory", parameters, inventoryList);
        });

        // Add btnPrint to headerPanel programmatically
        javax.swing.GroupLayout headerPanelLayout = (javax.swing.GroupLayout) headerPanel.getLayout();
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle)
                    .addComponent(lblSubtitle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addComponent(lblTitle)
                .addGap(4, 4, 4)
                .addComponent(lblSubtitle)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }

    private void styleHeaderButton(javax.swing.JButton button, java.awt.Color background) {
        button.setBackground(background);
        button.setFont(DesignConstants.FONT_BUTTON);
        button.setForeground(java.awt.Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        button.setMinimumSize(new Dimension(120, 36));
        button.setPreferredSize(new Dimension(120, 36));
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) table.getModel();
        ReportTableStyler.apply(table, spTable);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(ReportTableStyler.createBoldRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(ReportTableStyler.createBoldRenderer());
    }

    private void loadData() {
        try {
            List<ReportInventory> rows = repository.findAll();
            inventoryList.clear();
            inventoryList.addAll(rows);
            currentPage = 1;

            long totalNilaiAset = 0;
            for (ReportInventory row : inventoryList) {
                totalNilaiAset += row.getEstimasiNilaiAset();
            }

            lblTotalNilaiAset.setText("Total Nilai Aset: " + Rupiah.format(totalNilaiAset));
            updateTable();
        } catch (SQLException e) {
            DialogHelper.showDatabaseError(this, "Gagal memuat laporan inventory", e);
        }
    }

    private void updateTable() {
        tableModel.setRowCount(0);

        int startIndex = PaginationHelper.startIndex(currentPage, ROWS_PER_PAGE);
        int endIndex = PaginationHelper.endIndex(currentPage, ROWS_PER_PAGE, inventoryList.size());

        for (int i = startIndex; i < endIndex; i++) {
            tableModel.addRow(toTableRow(inventoryList.get(i)));
        }

        updatePageInfo(startIndex, endIndex);
        updatePaginationButtons();
    }

    private Object[] toTableRow(ReportInventory row) {
        return new Object[]{
            row.getNo(),
            row.getNamaBarang(),
            row.getJenis(),
            row.getMerk(),
            row.getSisaStok(),
            row.getTotalTerjual(),
            Rupiah.format(row.getEstimasiNilaiAset())
        };
    }

    private void updatePageInfo(int startIndex, int endIndex) {
        lblPageInfo.setText(PaginationHelper.pageInfoText(
            startIndex, endIndex, inventoryList.size(), currentPage, getTotalPages()));
    }

    private int getTotalPages() {
        return PaginationHelper.totalPages(inventoryList.size(), ROWS_PER_PAGE);
    }

    private void updatePaginationButtons() {
        PaginationHelper.updateButtons(btnPrev, btnNext, currentPage, getTotalPages());
    }

    private void goToPage(int page) {
        currentPage = PaginationHelper.clampPage(page, getTotalPages());
        updateTable();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        btnExport = new javax.swing.JButton();
        cardPanel = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        spTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        paginationPanel = new javax.swing.JPanel();
        lblTotalNilaiAset = new javax.swing.JLabel();
        lblPageInfo = new javax.swing.JLabel();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();

        setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        setBorder(new javax.swing.border.EmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        lblTitle.setFont(isp.operating.system.DesignConstants.FONT_TITLE);
        lblTitle.setForeground(isp.operating.system.DesignConstants.TEXT_COLOR);
        lblTitle.setText("Report Inventory Perangkat");

        lblSubtitle.setFont(isp.operating.system.DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblSubtitle.setText("Laporan stok, penjualan, dan estimasi nilai aset perangkat.");

        btnExport.setBackground(isp.operating.system.DesignConstants.SUCCESS_COLOR);
        btnExport.setFont(isp.operating.system.DesignConstants.FONT_BUTTON);
        btnExport.setForeground(java.awt.Color.WHITE);
        btnExport.setText("Export Data");
        btnExport.setMinimumSize(new java.awt.Dimension(120, 36));
        btnExport.setPreferredSize(new java.awt.Dimension(120, 36));
        btnExport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportActionPerformed(evt);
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnExport))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addComponent(lblTitle)
                .addGap(4, 4, 4)
                .addComponent(lblSubtitle)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        cardPanel.setBackground(DesignConstants.SURFACE_COLOR);
        cardPanel.setBorder(new javax.swing.border.EmptyBorder(8, 8, 8, 8));

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"No", "Nama Barang", "Jenis", "Merk", "Sisa Stok", "Total Terjual", "Estimasi Nilai Aset"}
        ));
        spTable.setViewportView(table);

        paginationPanel.setOpaque(false);

        lblTotalNilaiAset.setFont(isp.operating.system.DesignConstants.FONT_LABEL);
        lblTotalNilaiAset.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblTotalNilaiAset.setText("Total Nilai Aset: Rp 0");

        lblPageInfo.setFont(isp.operating.system.DesignConstants.FONT_SMALL);
        lblPageInfo.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblPageInfo.setText("Page Info");

        btnPrev.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        btnPrev.setFont(isp.operating.system.DesignConstants.FONT_BODY);
        btnPrev.setForeground(isp.operating.system.DesignConstants.TEXT_COLOR);
        btnPrev.setText("\u25C0");
        btnPrev.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrevActionPerformed(evt);
            }
        });

        btnNext.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        btnNext.setFont(isp.operating.system.DesignConstants.FONT_BODY);
        btnNext.setForeground(isp.operating.system.DesignConstants.TEXT_COLOR);
        btnNext.setText("\u25B6");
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
                .addGap(8, 8, 8)
                .addComponent(lblTotalNilaiAset)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                    .addComponent(lblTotalNilaiAset)
                    .addComponent(lblPageInfo)
                    .addComponent(btnPrev)
                    .addComponent(btnNext))
                .addGap(4, 4, 4))
        );

        javax.swing.GroupLayout cardPanelLayout = new javax.swing.GroupLayout(cardPanel);
        cardPanel.setLayout(cardPanelLayout);
        cardPanelLayout.setHorizontalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(spTable)
                    .addComponent(paginationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(spTable, javax.swing.GroupLayout.DEFAULT_SIZE, 372, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(paginationPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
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

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        ReportExporter.export(table, inventoryList, this::toTableRow, this);
    }//GEN-LAST:event_btnExportActionPerformed

    private void btnPrevActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevActionPerformed
        goToPage(currentPage - 1);
    }//GEN-LAST:event_btnPrevActionPerformed

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextActionPerformed
        goToPage(currentPage + 1);
    }//GEN-LAST:event_btnNextActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private RoundedPanel cardPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblPageInfo;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotalNilaiAset;
    private javax.swing.JPanel paginationPanel;
    private javax.swing.JScrollPane spTable;
    private javax.swing.JTable table;
    // End of variables declaration//GEN-END:variables
}
