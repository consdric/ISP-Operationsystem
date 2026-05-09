package isp.operating.system.report_instalasi;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.DesignConstants;
import isp.operating.system.RoundedPanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import javax.swing.table.DefaultTableModel;

public class ReportInstalasiPanel extends JPanel {
    private CalendarDatePicker dpDari;
    private CalendarDatePicker dpSampai;
    private DefaultTableModel model;
    private JTable table;
    private JLabel lblTotalInstalasi;
    private JLabel lblTotalPendapatan;

    public ReportInstalasiPanel() {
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

        contentLabel.setVisible(false);

        String[] columns = {"No", "Nama Paket", "Jumlah Instalasi", "Total Pendapatan"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(32);
        table.getTableHeader().setFont(DesignConstants.FONT_LABEL);
        table.getTableHeader().setBackground(DesignConstants.SURFACE_COLOR);
        table.setFont(DesignConstants.FONT_BODY);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignConstants.DIVIDER_COLOR));
        scrollPane.getViewport().setBackground(DesignConstants.SURFACE_COLOR);

        lblTotalInstalasi = new JLabel("Total Instalasi: 0");
        lblTotalInstalasi.setFont(DesignConstants.FONT_LABEL.deriveFont(Font.BOLD));
        lblTotalInstalasi.setForeground(DesignConstants.TEXT_COLOR);
        
        lblTotalPendapatan = new JLabel("Total Pendapatan: Rp 0");
        lblTotalPendapatan.setFont(DesignConstants.FONT_LABEL.deriveFont(Font.BOLD));
        lblTotalPendapatan.setForeground(DesignConstants.TEXT_COLOR);
        
        JPanel pnlSummary = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        pnlSummary.setOpaque(false);
        pnlSummary.add(lblTotalInstalasi);
        pnlSummary.add(lblTotalPendapatan);

        JButton btnExport = new JButton("Export CSV");
        btnExport.setFont(DesignConstants.FONT_BUTTON);
        btnExport.setForeground(DesignConstants.TEXT_COLOR);
        btnExport.setBackground(DesignConstants.SURFACE_COLOR);
        btnExport.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignConstants.DIVIDER_COLOR),
            new EmptyBorder(8, 16, 8, 16)
        ));
        btnExport.setFocusPainted(false);
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.addActionListener(e -> {
            isp.operating.system.util.CSVExporter.exportToCSV(table, this);
        });
        
        JPanel pnlTopAction = new JPanel(new BorderLayout());
        pnlTopAction.setOpaque(false);
        pnlTopAction.add(pnlSummary, BorderLayout.WEST);
        pnlTopAction.add(btnExport, BorderLayout.EAST);
        pnlTopAction.setBorder(new EmptyBorder(24, 0, 16, 0));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        topPanel.setOpaque(false);

        JPanel p1 = new JPanel(new BorderLayout(0, 4));
        p1.setOpaque(false);
        p1.add(lblDari, BorderLayout.NORTH);
        p1.add(pnlDari, BorderLayout.CENTER);
        pnlDari.setPreferredSize(new Dimension(200, 36));

        JPanel p2 = new JPanel(new BorderLayout(0, 4));
        p2.setOpaque(false);
        p2.add(lblSampai, BorderLayout.NORTH);
        p2.add(pnlSampai, BorderLayout.CENTER);
        pnlSampai.setPreferredSize(new Dimension(200, 36));

        JPanel p3 = new JPanel(new BorderLayout(0, 4));
        p3.setOpaque(false);
        p3.add(new JLabel(" "), BorderLayout.NORTH);
        p3.add(btnTampilkan, BorderLayout.CENTER);

        topPanel.add(p1);
        topPanel.add(p2);
        topPanel.add(p3);

        cardReport.removeAll();
        cardReport.setLayout(new BorderLayout(0, 0));
        cardReport.add(topPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(pnlTopAction, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        cardReport.add(centerPanel, BorderLayout.CENTER);
        cardReport.revalidate();
        cardReport.repaint();

        btnTampilkan.addActionListener(e -> loadData(dpDari.getText(), dpSampai.getText()));
    }

    private void loadData(String dari, String sampai) {
        model.setRowCount(0);
        long totalPendapatanAll = 0;
        int totalInstalasiAll = 0;
        
        String sql = "SELECT pi.nama AS paket, COUNT(ins.id) AS jumlah, COALESCE(SUM(ins.biaya_pemasangan), 0) AS total_pendapatan " +
                     "FROM data_paket_internet pi " +
                     "LEFT JOIN installasi ins ON pi.id = ins.id_paket " +
                     "WHERE ins.tanggal_pemasangan BETWEEN STR_TO_DATE(?, '%d/%m/%Y') AND STR_TO_DATE(?, '%d/%m/%Y') " +
                     "GROUP BY pi.id, pi.nama";
                     
        try (java.sql.Connection conn = isp.operating.system.Koneksi.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dari);
            ps.setString(2, sampai);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                int i = 1;
                while (rs.next()) {
                    int jumlah = rs.getInt("jumlah");
                    long pendapatan = rs.getLong("total_pendapatan");
                    
                    totalInstalasiAll += jumlah;
                    totalPendapatanAll += pendapatan;
                    
                    model.addRow(new Object[]{
                        i++, 
                        rs.getString("paket"), 
                        jumlah, 
                        String.format("Rp %,d", pendapatan)
                    });
                }
                
                lblTotalInstalasi.setText("Total Instalasi: " + totalInstalasiAll);
                lblTotalPendapatan.setText("Total Pendapatan: Rp " + String.format("%,d", totalPendapatanAll));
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

        titleLabel.setText("Report Instalasi");

        cardReport.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        cardReport.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblDari.setText("Dari Tanggal");

        pnlDari.setOpaque(false);
        pnlDari.setLayout(new java.awt.BorderLayout());

        lblSampai.setText("Sampai Tanggal");

        pnlSampai.setOpaque(false);
        pnlSampai.setLayout(new java.awt.BorderLayout());

        btnTampilkan.setText("Tampilkan");

        contentLabel.setText("Modul Report Instalasi belum diimplementasikan.");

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
