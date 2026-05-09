package isp.operating.system.report_gangguan;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.DesignConstants;
import isp.operating.system.RoundedPanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class ReportGangguanPanel extends JPanel {
    private CalendarDatePicker dpDari;
    private CalendarDatePicker dpSampai;
    private JTable table;
    private DefaultTableModel model;
    private JButton btnExport;
    private JLabel lblSummaryTotalLaporan;
    private JLabel lblSummarySelesai;
    private JLabel lblSummaryPending;

    public ReportGangguanPanel() {
        initComponents();
        myInit();
    }

    private void myInit() {
        titleLabel.setFont(DesignConstants.FONT_TITLE);
        titleLabel.setForeground(DesignConstants.TEXT_COLOR);
        
        lblDari.setFont(DesignConstants.FONT_LABEL);
        lblDari.setForeground(DesignConstants.TEXT_MUTED);
        
        lblSampai.setFont(DesignConstants.FONT_LABEL);
        lblSampai.setForeground(DesignConstants.TEXT_MUTED);
        
        dpDari = new CalendarDatePicker(null);
        pnlDari.add(dpDari, BorderLayout.CENTER);
        
        dpSampai = new CalendarDatePicker(null);
        pnlSampai.add(dpSampai, BorderLayout.CENTER);
        
        btnTampilkan.setFont(DesignConstants.FONT_BUTTON);
        btnTampilkan.setForeground(Color.WHITE);
        btnTampilkan.setBackground(DesignConstants.PRIMARY_BLUE);
        btnTampilkan.setBorder(new EmptyBorder(0, 20, 0, 20));
        btnTampilkan.setFocusPainted(false);
        btnTampilkan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTampilkan.setOpaque(true);
        btnTampilkan.setPreferredSize(new Dimension(120, 36));
        btnTampilkan.addActionListener(e -> loadData(dpDari.getText(), dpSampai.getText()));

        contentLabel.setFont(DesignConstants.FONT_BODY);
        contentLabel.setForeground(DesignConstants.TEXT_MUTED);
        contentLabel.setVisible(false);
        
        cardReport.setLayout(new BorderLayout(0, 16));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        topPanel.setOpaque(false);
        
        JPanel pnlLeftDari = new JPanel(new BorderLayout(0, 4));
        pnlLeftDari.setOpaque(false);
        pnlLeftDari.add(lblDari, BorderLayout.NORTH);
        pnlDari.setPreferredSize(new Dimension(200, 36));
        pnlLeftDari.add(pnlDari, BorderLayout.CENTER);
        
        JPanel pnlLeftSampai = new JPanel(new BorderLayout(0, 4));
        pnlLeftSampai.setOpaque(false);
        pnlLeftSampai.add(lblSampai, BorderLayout.NORTH);
        pnlSampai.setPreferredSize(new Dimension(200, 36));
        pnlLeftSampai.add(pnlSampai, BorderLayout.CENTER);
        
        JPanel pnlAction = new JPanel(new BorderLayout(0, 4));
        pnlAction.setOpaque(false);
        pnlAction.add(new JLabel(" "), BorderLayout.NORTH); // Spacer
        
        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionButtons.setOpaque(false);
        actionButtons.add(btnTampilkan);
        
        btnExport = new JButton("Export CSV");
        btnExport.setFont(DesignConstants.FONT_BUTTON);
        btnExport.setForeground(Color.WHITE);
        btnExport.setBackground(DesignConstants.SUCCESS_COLOR);
        btnExport.setBorder(new EmptyBorder(0, 20, 0, 20));
        btnExport.setFocusPainted(false);
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.setOpaque(true);
        btnExport.setPreferredSize(new Dimension(120, 36));
        btnExport.addActionListener(e -> isp.operating.system.util.CSVExporter.exportToCSV(table, this));
        actionButtons.add(btnExport);
        
        pnlAction.add(actionButtons, BorderLayout.CENTER);
        
        topPanel.add(pnlLeftDari);
        topPanel.add(pnlLeftSampai);
        topPanel.add(pnlAction);
        
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        summaryPanel.setOpaque(false);
        
        lblSummaryTotalLaporan = new JLabel("Total Laporan: 0");
        lblSummaryTotalLaporan.setFont(DesignConstants.FONT_LABEL);
        lblSummaryTotalLaporan.setForeground(DesignConstants.TEXT_COLOR);
        
        lblSummarySelesai = new JLabel("Selesai: 0");
        lblSummarySelesai.setFont(DesignConstants.FONT_LABEL);
        lblSummarySelesai.setForeground(DesignConstants.SUCCESS_COLOR);
        
        lblSummaryPending = new JLabel("Pending: 0");
        lblSummaryPending.setFont(DesignConstants.FONT_LABEL);
        lblSummaryPending.setForeground(DesignConstants.DANGER_COLOR);
        
        summaryPanel.add(lblSummaryTotalLaporan);
        summaryPanel.add(lblSummarySelesai);
        summaryPanel.add(lblSummaryPending);
        
        JPanel northPanel = new JPanel(new BorderLayout(0, 16));
        northPanel.setOpaque(false);
        northPanel.add(topPanel, BorderLayout.NORTH);
        northPanel.add(summaryPanel, BorderLayout.CENTER);
        
        cardReport.removeAll();
        cardReport.add(northPanel, BorderLayout.NORTH);
        
        table = new JTable();
        model = new DefaultTableModel(
            new Object [][] {},
            new String [] {
                "No", "Teknisi", "Total Laporan", "Selesai", "Pending"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        };
        table.setModel(model);
        table.setRowHeight(40);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(DesignConstants.BORDER_COLOR);
        table.setSelectionBackground(DesignConstants.PRIMARY_BLUE.brighter());
        table.setSelectionForeground(DesignConstants.TEXT_COLOR);
        table.setFont(DesignConstants.FONT_BODY);
        table.setForeground(DesignConstants.TEXT_COLOR);
        table.setBackground(DesignConstants.SURFACE_COLOR);

        JTableHeader hdr = table.getTableHeader();
        hdr.setFont(DesignConstants.FONT_LABEL);
        hdr.setBackground(DesignConstants.BACKGROUND_COLOR);
        hdr.setForeground(DesignConstants.TEXT_MUTED);
        hdr.setPreferredSize(new Dimension(100, 40));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DesignConstants.BORDER_COLOR));
        ((DefaultTableCellRenderer) hdr.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
        cardReport.add(scrollPane, BorderLayout.CENTER);
        
        cardReport.revalidate();
        cardReport.repaint();
    }

    private void loadData(String dari, String sampai) {
        model.setRowCount(0);
        String sql = "SELECT dt.nama AS teknisi, COUNT(g.id) AS total_laporan, " +
                     "SUM(CASE WHEN g.status_gangguan = 'Selesai' THEN 1 ELSE 0 END) AS selesai, " +
                     "SUM(CASE WHEN g.status_gangguan != 'Selesai' THEN 1 ELSE 0 END) AS pending " +
                     "FROM data_teknisi dt " +
                     "LEFT JOIN gangguan g ON dt.id = g.id_teknisi " +
                     "WHERE g.tanggal_laporan BETWEEN STR_TO_DATE(?, '%d/%m/%Y') AND STR_TO_DATE(?, '%d/%m/%Y') " +
                     "GROUP BY dt.id, dt.nama";
        
        try (java.sql.Connection conn = isp.operating.system.Koneksi.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dari);
            ps.setString(2, sampai);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                int i = 1;
                int sumTotal = 0;
                int sumSelesai = 0;
                int sumPending = 0;
                while (rs.next()) {
                    int tLaporan = rs.getInt("total_laporan");
                    int sSelesai = rs.getInt("selesai");
                    int sPending = rs.getInt("pending");
                    
                    sumTotal += tLaporan;
                    sumSelesai += sSelesai;
                    sumPending += sPending;
                    
                    model.addRow(new Object[]{
                        i++, 
                        rs.getString("teknisi"), 
                        tLaporan, 
                        sSelesai, 
                        sPending
                    });
                }
                
                if (lblSummaryTotalLaporan != null) lblSummaryTotalLaporan.setText("Total Laporan: " + sumTotal);
                if (lblSummarySelesai != null) lblSummarySelesai.setText("Selesai: " + sumSelesai);
                if (lblSummaryPending != null) lblSummaryPending.setText("Pending: " + sumPending);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titleLabel = new javax.swing.JLabel();
        cardReport = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        lblDari = new javax.swing.JLabel();
        pnlDari = new javax.swing.JPanel();
        lblSampai = new javax.swing.JLabel();
        pnlSampai = new javax.swing.JPanel();
        btnTampilkan = new javax.swing.JButton();
        contentLabel = new javax.swing.JLabel();

        setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));

        titleLabel.setText("Report Gangguan");

        cardReport.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        cardReport.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblDari.setText("Dari Tanggal");

        pnlDari.setOpaque(false);
        pnlDari.setLayout(new java.awt.BorderLayout());

        lblSampai.setText("Sampai Tanggal");

        pnlSampai.setOpaque(false);
        pnlSampai.setLayout(new java.awt.BorderLayout());

        btnTampilkan.setText("Tampilkan");

        contentLabel.setText("Modul Report Gangguan belum diimplementasikan.");

        javax.swing.GroupLayout cardReportLayout = new javax.swing.GroupLayout(cardReport);
        cardReport.setLayout(cardReportLayout);
        cardReportLayout.setHorizontalGroup(
            cardReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardReportLayout.createSequentialGroup()
                .addGroup(cardReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(contentLabel)
                    .addGroup(cardReportLayout.createSequentialGroup()
                        .addGroup(cardReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDari)
                            .addComponent(pnlDari, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(16, 16, 16)
                        .addGroup(cardReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblSampai)
                            .addGroup(cardReportLayout.createSequentialGroup()
                                .addComponent(pnlSampai, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(16, 16, 16)
                                .addComponent(btnTampilkan)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        cardReportLayout.setVerticalGroup(
            cardReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardReportLayout.createSequentialGroup()
                .addGroup(cardReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDari)
                    .addComponent(lblSampai))
                .addGap(4, 4, 4)
                .addGroup(cardReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnTampilkan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlSampai, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlDari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24)
                .addComponent(contentLabel)
                .addContainerGap(160, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(titleLabel)
                    .addComponent(cardReport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(titleLabel)
                .addGap(24, 24, 24)
                .addComponent(cardReport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTampilkan;
    private isp.operating.system.RoundedPanel cardReport;
    private javax.swing.JLabel contentLabel;
    private javax.swing.JLabel lblDari;
    private javax.swing.JLabel lblSampai;
    private javax.swing.JPanel pnlDari;
    private javax.swing.JPanel pnlSampai;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
