package isp.operating.system.report_data_pelanggan;

import isp.operating.system.DesignConstants;
import isp.operating.system.RefreshablePanel;
import isp.operating.system.util.ReportTableStyler;
import isp.operating.system.util.DialogHelper;
import isp.operating.system.util.ReportExporter;
import isp.operating.system.util.PaginationHelper;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import isp.operating.system.util.JasperReportManager;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportDataPelangganPanel extends JPanel implements RefreshablePanel {
    private static final int ROWS_PER_PAGE = 15;
    private javax.swing.JButton btnPrint;

    private DefaultTableModel tableModel;
    private final ReportPelangganRepository repository = new ReportPelangganRepository();
    private final List<ReportPelanggan> pelangganList = new ArrayList<>();
    private boolean loadingStatusOptions;
    private int currentPage = 1;
    private String statusLaporan = "Semua"; // filter status dari data yang sedang tampil

    public ReportDataPelangganPanel() {
        initComponents();
        initPage();
    }

    private void initPage() {
        setupButtons();
        setupTable();
        if (!java.beans.Beans.isDesignTime()) {
            loadStatusOptions();
            loadData(getSelectedStatus());
        }
    }

    @Override
    public void refreshPage() {
        loadStatusOptions();
        loadData(getSelectedStatus());
    }

    private void setupButtons() {
        styleHeaderButton(btnExport, DesignConstants.SUCCESS_COLOR, 120);

        btnPrint = new javax.swing.JButton("Print Report");
        styleHeaderButton(btnPrint, DesignConstants.PRIMARY_BLUE, 120);
        
        btnPrint.addActionListener(e -> {
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("JUDUL", "LAPORAN DATA PELANGGAN");
            parameters.put("KETERANGAN", "Status pelanggan: " + statusLaporan
                + "   •   Data per " + JasperReportManager.hariIni());
            parameters.put("USER_DIVISI", "Divisi IT Operational");
            parameters.put("USER_NAMA", "Administrator ISP");
            putJumlahPelanggan(parameters);
            // Use JRBeanCollectionDataSource to avoid "column0" index issues
            JasperReportManager.showReportWithCollection("data_pelanggan", parameters, pelangganList);
        });

        // Add btnPrint to headerPanel programmatically since initComponents is generated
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

    private void putJumlahPelanggan(Map<String, Object> parameters) {
        // Satu pelanggan bisa muncul di beberapa baris (satu baris per instalasi), jadi dihitung per id.
        Map<Integer, String> statusPerPelanggan = new LinkedHashMap<>();
        for (ReportPelanggan row : pelangganList) {
            statusPerPelanggan.put(row.getIdPelanggan(), row.getStatus());
        }
        parameters.put("JUMLAH_PELANGGAN", statusPerPelanggan.size());
        parameters.put("JUMLAH_AKTIF", (int) statusPerPelanggan.values().stream().filter("Aktif"::equals).count());
        parameters.put("JUMLAH_NONAKTIF", (int) statusPerPelanggan.values().stream().filter("Nonaktif"::equals).count());
    }

    private void styleHeaderButton(javax.swing.JButton button, java.awt.Color background, int width) {
        button.setBackground(background);
        button.setFont(DesignConstants.FONT_BUTTON);
        button.setForeground(java.awt.Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        button.setMinimumSize(new Dimension(width, 36));
        button.setPreferredSize(new Dimension(width, 36));
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) table.getModel();
        ReportTableStyler.apply(table, spTable);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(ReportTableStyler.createBoldRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(ReportTableStyler.createPelangganStatusRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(ReportTableStyler.createMutedRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(ReportTableStyler.createMutedRenderer());
    }

    private String getSelectedStatus() {
        Object value = cmbStatus.getSelectedItem();
        return value == null ? "Semua" : value.toString();
    }

    private void loadStatusOptions() {
        String selectedStatus = getSelectedStatus();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Semua");

        try {
            for (String status : repository.findStatusOptions()) {
                model.addElement(status);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        loadingStatusOptions = true;
        cmbStatus.setModel(model);
        cmbStatus.setSelectedItem(selectedStatus);
        if (cmbStatus.getSelectedIndex() < 0) {
            cmbStatus.setSelectedItem("Semua");
        }
        loadingStatusOptions = false;
    }

    private void loadData(String statusFilter) {
        try {
            List<ReportPelanggan> rows = repository.find(statusFilter);
            pelangganList.clear();
            pelangganList.addAll(rows);
            statusLaporan = statusFilter;
            currentPage = 1;
            updateTable();
        } catch (SQLException e) {
            DialogHelper.showDatabaseError(this, "Gagal memuat laporan pelanggan", e);
        }
    }

    private void updateTable() {
        tableModel.setRowCount(0);

        int startIndex = PaginationHelper.startIndex(currentPage, ROWS_PER_PAGE);
        int endIndex = PaginationHelper.endIndex(currentPage, ROWS_PER_PAGE, pelangganList.size());

        for (int i = startIndex; i < endIndex; i++) {
            tableModel.addRow(toTableRow(pelangganList.get(i)));
        }

        lblSummaryTotal.setText("Total Pelanggan: " + countPelanggan());
        updatePageInfo(startIndex, endIndex);
        updatePaginationButtons();
    }

    private Object[] toTableRow(ReportPelanggan row) {
        return new Object[]{
            row.getNo(),
            row.getNamaPelanggan(),
            row.getStatus(),
            row.getPaketInternet(),
            row.getTglPemasangan()
        };
    }

    private long countPelanggan() {
        // Pelanggan dengan beberapa instalasi muncul di beberapa baris, tetapi dihitung satu.
        return pelangganList.stream().map(ReportPelanggan::getIdPelanggan).distinct().count();
    }

    private void updatePageInfo(int startIndex, int endIndex) {
        lblPageInfo.setText(PaginationHelper.pageInfoText(
            startIndex, endIndex, pelangganList.size(), currentPage, getTotalPages()));
    }

    private int getTotalPages() {
        return PaginationHelper.totalPages(pelangganList.size(), ROWS_PER_PAGE);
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
        lblFilterStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox();
        btnExport = new javax.swing.JButton();
        cardPanel = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        spTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        paginationPanel = new javax.swing.JPanel();
        lblSummaryTotal = new javax.swing.JLabel();
        lblPageInfo = new javax.swing.JLabel();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();

        setBackground(DesignConstants.BACKGROUND_COLOR);
        setBorder(new javax.swing.border.EmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        lblTitle.setFont(DesignConstants.FONT_TITLE);
        lblTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblTitle.setText("Report Data Pelanggan");

        lblSubtitle.setFont(DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblSubtitle.setText("Laporan ringkasan pelanggan beserta paket internet dan tanggal pemasangan.");

        lblFilterStatus.setText("Status:");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Semua"}));
        cmbStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStatusActionPerformed(evt);
            }
        });

        btnExport.setBackground(DesignConstants.SUCCESS_COLOR);
        btnExport.setFont(DesignConstants.FONT_BUTTON);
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
                .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        cardPanel.setBackground(DesignConstants.SURFACE_COLOR);
        cardPanel.setBorder(new javax.swing.border.EmptyBorder(8, 8, 8, 8));

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Nama Pelanggan", "Status", "Paket Internet", "Tgl Pemasangan"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spTable.setViewportView(table);

        paginationPanel.setOpaque(false);

        lblSummaryTotal.setFont(DesignConstants.FONT_SMALL);
        lblSummaryTotal.setForeground(DesignConstants.TEXT_MUTED);
        lblSummaryTotal.setText("Total Pelanggan: 0");

        lblPageInfo.setFont(DesignConstants.FONT_SMALL);
        lblPageInfo.setForeground(DesignConstants.TEXT_MUTED);
        lblPageInfo.setText("Page Info");

        btnPrev.setBackground(DesignConstants.SURFACE_COLOR);
        btnPrev.setFont(DesignConstants.FONT_BODY);
        btnPrev.setForeground(DesignConstants.TEXT_COLOR);
        btnPrev.setText("\u25C0");
        btnPrev.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrevActionPerformed(evt);
            }
        });

        btnNext.setBackground(DesignConstants.SURFACE_COLOR);
        btnNext.setFont(DesignConstants.FONT_BODY);
        btnNext.setForeground(DesignConstants.TEXT_COLOR);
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
                .addComponent(lblSummaryTotal)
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
                    .addComponent(lblSummaryTotal)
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
                    .addGroup(cardPanelLayout.createSequentialGroup()
                        .addComponent(lblFilterStatus)
                        .addGap(8, 8, 8)
                        .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(spTable)
                    .addComponent(paginationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilterStatus)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(spTable)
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

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        if (loadingStatusOptions) {
            return;
        }
        loadData(getSelectedStatus());
    }//GEN-LAST:event_cmbStatusActionPerformed

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        ReportExporter.export(table, pelangganList, this::toTableRow, this);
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
    private javax.swing.JPanel cardPanel;
    private javax.swing.JComboBox cmbStatus;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblFilterStatus;
    private javax.swing.JLabel lblPageInfo;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblSummaryTotal;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel paginationPanel;
    private javax.swing.JScrollPane spTable;
    private javax.swing.JTable table;
    // End of variables declaration//GEN-END:variables
}
