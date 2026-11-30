package isp.operating.system.report_gangguan;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.DesignConstants;
import isp.operating.system.RefreshablePanel;
import isp.operating.system.RoundedPanel;
import isp.operating.system.util.ReportTableStyler;
import isp.operating.system.util.DialogHelper;
import isp.operating.system.util.ReportExporter;
import isp.operating.system.util.PaginationHelper;

import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import isp.operating.system.util.JasperReportManager;
import java.util.HashMap;

public class ReportGangguanPanel extends JPanel implements RefreshablePanel {
    private static final int ROWS_PER_PAGE = 15;

    private javax.swing.JButton btnPrint;

    private CalendarDatePicker dpDari;
    private CalendarDatePicker dpSampai;
    private DefaultTableModel tableModel;
    private final ReportGangguanRepository repository = new ReportGangguanRepository();
    private final List<ReportGangguan> gangguList = new ArrayList<>();
    private int currentPage = 1;
    // Periode data yang sedang tampil (bisa beda dengan isi date picker bila belum klik Tampilkan).
    private String periodeDari;
    private String periodeSampai;

    public ReportGangguanPanel() {
        initComponents();
        initPage();
    }

    private void initPage() {
        setupDateFilters();
        setupButtons();
        setupTable();
    }

    @Override
    public void refreshPage() {
        loadData(dpDari.getText(), dpSampai.getText());
    }

    private void setupDateFilters() {
        dpDari = new CalendarDatePicker(null);
        dpSampai = new CalendarDatePicker(null);
        pnlDari.setLayout(new BorderLayout());
        pnlDari.add(dpDari);
        pnlSampai.setLayout(new BorderLayout());
        pnlSampai.add(dpSampai);
    }

    private void setupButtons() {
        styleHeaderButton(btnExport, DesignConstants.SUCCESS_COLOR, 120);
        styleHeaderButton(btnTampilkan, DesignConstants.PRIMARY_BLUE, 100);

        btnPrint = new javax.swing.JButton("Print Report");
        styleHeaderButton(btnPrint, DesignConstants.PRIMARY_BLUE, 120);
        
        btnPrint.addActionListener(e -> {
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("JUDUL", "LAPORAN GANGGUAN PER TEKNISI");
            parameters.put("KETERANGAN", JasperReportManager.formatPeriode(periodeDari, periodeSampai));
            parameters.put("USER_DIVISI", "Divisi IT Operational");
            parameters.put("USER_NAMA", "Administrator ISP");
            JasperReportManager.showReportWithCollection("report_gangguan", parameters, gangguList);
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
        table.getColumnModel().getColumn(2).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(ReportTableStyler.createCenterRenderer());
    }

    private void loadData(String dari, String sampai) {
        try {
            List<ReportGangguan> rows = repository.findInRange(dari, sampai);
            gangguList.clear();
            gangguList.addAll(rows);
            periodeDari = dari;
            periodeSampai = sampai;
            currentPage = 1;

            int totalLaporan = 0;
            int totalSelesai = 0;
            int totalPending = 0;
            for (ReportGangguan row : gangguList) {
                totalLaporan += row.getTotalLaporan();
                totalSelesai += row.getSelesai();
                totalPending += row.getPending();
            }

            lblSummaryTotalLaporan.setText("Total Laporan: " + totalLaporan);
            lblSummarySelesai.setText("Selesai: " + totalSelesai);
            lblSummaryPending.setText("Pending: " + totalPending);

            updateTable();
        } catch (SQLException e) {
            DialogHelper.showDatabaseError(this, "Gagal memuat laporan gangguan", e);
        }
    }

    private void updateTable() {
        tableModel.setRowCount(0);

        int startIndex = PaginationHelper.startIndex(currentPage, ROWS_PER_PAGE);
        int endIndex = PaginationHelper.endIndex(currentPage, ROWS_PER_PAGE, gangguList.size());

        for (int i = startIndex; i < endIndex; i++) {
            tableModel.addRow(toTableRow(gangguList.get(i)));
        }

        updatePageInfo(startIndex, endIndex);
        updatePaginationButtons();
    }

    private Object[] toTableRow(ReportGangguan row) {
        return new Object[]{
            row.getNo(),
            row.getNamaTeknisi(),
            row.getTotalLaporan(),
            row.getSelesai(),
            row.getPending()
        };
    }

    private void updatePageInfo(int startIndex, int endIndex) {
        lblPageInfo.setText(PaginationHelper.pageInfoText(
            startIndex, endIndex, gangguList.size(), currentPage, getTotalPages()));
    }

    private int getTotalPages() {
        return PaginationHelper.totalPages(gangguList.size(), ROWS_PER_PAGE);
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
        pnlDari = new javax.swing.JPanel();
        pnlSampai = new javax.swing.JPanel();
        lblDari = new javax.swing.JLabel();
        lblSampai = new javax.swing.JLabel();
        btnTampilkan = new javax.swing.JButton();
        spTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        paginationPanel = new javax.swing.JPanel();
        lblSummaryTotalLaporan = new javax.swing.JLabel();
        lblSummarySelesai = new javax.swing.JLabel();
        lblSummaryPending = new javax.swing.JLabel();
        lblPageInfo = new javax.swing.JLabel();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();

        setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        setBorder(new javax.swing.border.EmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        lblTitle.setFont(isp.operating.system.DesignConstants.FONT_TITLE);
        lblTitle.setForeground(isp.operating.system.DesignConstants.TEXT_COLOR);
        lblTitle.setText("Report Gangguan");

        lblSubtitle.setFont(isp.operating.system.DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblSubtitle.setText("Laporan jumlah gangguan per teknisi dalam rentang tanggal tertentu.");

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

        pnlDari.setOpaque(false);
        pnlDari.setLayout(new java.awt.BorderLayout());

        pnlSampai.setOpaque(false);
        pnlSampai.setLayout(new java.awt.BorderLayout());

        lblDari.setText("Dari Tanggal");
        lblSampai.setText("Sampai Tanggal");

        btnTampilkan.setText("Tampilkan");
        btnTampilkan.setMaximumSize(new java.awt.Dimension(100, 36));
        btnTampilkan.setMinimumSize(new java.awt.Dimension(100, 36));
        btnTampilkan.setPreferredSize(new java.awt.Dimension(100, 36));
        btnTampilkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTampilkanActionPerformed(evt);
            }
        });

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"No", "Teknisi", "Total Laporan", "Selesai", "Pending"}
        ));
        spTable.setViewportView(table);

        paginationPanel.setOpaque(false);

        lblSummaryTotalLaporan.setFont(isp.operating.system.DesignConstants.FONT_LABEL);
        lblSummaryTotalLaporan.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblSummaryTotalLaporan.setText("Total Laporan: 0");

        lblSummarySelesai.setFont(isp.operating.system.DesignConstants.FONT_LABEL);
        lblSummarySelesai.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblSummarySelesai.setText("Selesai: 0");

        lblSummaryPending.setFont(isp.operating.system.DesignConstants.FONT_LABEL);
        lblSummaryPending.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblSummaryPending.setText("Pending: 0");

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
                .addComponent(lblSummaryTotalLaporan)
                .addGap(24, 24, 24)
                .addComponent(lblSummarySelesai)
                .addGap(24, 24, 24)
                .addComponent(lblSummaryPending)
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
                    .addComponent(lblSummaryTotalLaporan)
                    .addComponent(lblSummarySelesai)
                    .addComponent(lblSummaryPending)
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
                    .addComponent(paginationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(cardPanelLayout.createSequentialGroup()
                        .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDari)
                            .addComponent(pnlDari, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(16, 16, 16)
                        .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblSampai)
                            .addGroup(cardPanelLayout.createSequentialGroup()
                                .addComponent(pnlSampai, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(16, 16, 16)
                                .addComponent(btnTampilkan)))))
                .addContainerGap())
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDari)
                    .addComponent(lblSampai))
                .addGap(4, 4, 4)
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnTampilkan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlSampai, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlDari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12)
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
        ReportExporter.export(table, gangguList, this::toTableRow, this);
    }//GEN-LAST:event_btnExportActionPerformed

    private void btnTampilkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanActionPerformed
        if (!DialogHelper.checkDateRange(this, dpDari.getText(), dpSampai.getText())) {
            return;
        }
        loadData(dpDari.getText(), dpSampai.getText());
    }//GEN-LAST:event_btnTampilkanActionPerformed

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
    private javax.swing.JButton btnTampilkan;
    private RoundedPanel cardPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblDari;
    private javax.swing.JLabel lblPageInfo;
    private javax.swing.JLabel lblSampai;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblSummaryPending;
    private javax.swing.JLabel lblSummarySelesai;
    private javax.swing.JLabel lblSummaryTotalLaporan;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel paginationPanel;
    private javax.swing.JPanel pnlDari;
    private javax.swing.JPanel pnlSampai;
    private javax.swing.JScrollPane spTable;
    private javax.swing.JTable table;
    // End of variables declaration//GEN-END:variables
}
