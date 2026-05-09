package isp.operating.system.report_inventory_perangkat;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.DesignConstants;
import isp.operating.system.RoundedPanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ReportInventoryPerangkatPanel extends JPanel {
    private CalendarDatePicker dpDari;
    private CalendarDatePicker dpSampai;
    private JTable table;
    private DefaultTableModel model;
    private JLabel lblTotalNilaiAset;
    private JButton btnExport;

    public ReportInventoryPerangkatPanel() {
        initComponents();
        myInit();
    }

    private void myInit() {
        titleLabel.setFont(DesignConstants.FONT_TITLE);
        titleLabel.setForeground(DesignConstants.TEXT_COLOR);
        
        // Hide date filters as per requirement
        lblDari.setVisible(false);
        lblSampai.setVisible(false);
        pnlDari.setVisible(false);
        pnlSampai.setVisible(false);
        btnTampilkan.setVisible(false);
        contentLabel.setVisible(false);
        
        // Setup table
        String[] columns = {"No", "Nama Barang", "Jenis", "Merk", "Sisa Stok", "Total Terjual", "Estimasi Nilai Aset"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(40);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(DesignConstants.BORDER_COLOR);
        table.setSelectionBackground(DesignConstants.SELECTION_BG);
        table.setSelectionForeground(DesignConstants.TEXT_COLOR);
        table.setFont(DesignConstants.FONT_BODY);
        table.setForeground(DesignConstants.TEXT_COLOR);
        table.setBackground(DesignConstants.SURFACE_COLOR);

        javax.swing.table.JTableHeader hdr = table.getTableHeader();
        hdr.setFont(DesignConstants.FONT_LABEL);
        hdr.setBackground(DesignConstants.BACKGROUND_COLOR);
        hdr.setForeground(DesignConstants.TEXT_MUTED);
        hdr.setPreferredSize(new Dimension(100, 40));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DesignConstants.BORDER_COLOR));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        // Summary Label
        lblTotalNilaiAset = new JLabel("Total Nilai Aset: Rp 0");
        lblTotalNilaiAset.setFont(DesignConstants.FONT_SUBTITLE);
        lblTotalNilaiAset.setForeground(DesignConstants.TEXT_COLOR);
        
        // Export Button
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
        
        // Layout in cardReport
        cardReport.setLayout(new BorderLayout(0, 20));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(lblTotalNilaiAset, BorderLayout.WEST);
        headerPanel.add(btnExport, BorderLayout.EAST);
        
        cardReport.removeAll();
        cardReport.add(headerPanel, BorderLayout.NORTH);
        cardReport.add(scrollPane, BorderLayout.CENTER);
        
        cardReport.revalidate();
        cardReport.repaint();
        
        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        long totalNilaiAsetAll = 0;
        
        String sql = "SELECT db.nama, db.jenis, db.merk, db.stock, db.harga, " +
                     "COALESCE(SUM(dtp.jumlah), 0) AS total_terjual " +
                     "FROM data_barang db " +
                     "LEFT JOIN detail_transaksi_penjualan dtp ON db.id = dtp.id_barang " +
                     "GROUP BY db.id, db.nama, db.jenis, db.merk, db.stock, db.harga";
        
        try (java.sql.Connection conn = isp.operating.system.Koneksi.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
             
            int i = 1;
            while (rs.next()) {
                int stock = rs.getInt("stock");
                long harga = rs.getLong("harga");
                long nilaiAset = stock * harga;
                
                totalNilaiAsetAll += nilaiAset;
                
                model.addRow(new Object[]{
                    i++, 
                    rs.getString("nama"), 
                    rs.getString("jenis"), 
                    rs.getString("merk"), 
                    stock, 
                    rs.getInt("total_terjual"), 
                    String.format("Rp %,d", nilaiAset)
                });
            }
            
            lblTotalNilaiAset.setText("Total Nilai Aset: Rp " + String.format("%,d", totalNilaiAsetAll));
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

        titleLabel.setText("Report Inventory Perangkat");

        cardReport.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        cardReport.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblDari.setText("Dari Tanggal");

        pnlDari.setOpaque(false);
        pnlDari.setLayout(new java.awt.BorderLayout());

        lblSampai.setText("Sampai Tanggal");

        pnlSampai.setOpaque(false);
        pnlSampai.setLayout(new java.awt.BorderLayout());

        btnTampilkan.setText("Tampilkan");

        contentLabel.setText("Modul Report Inventory Perangkat belum diimplementasikan.");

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
