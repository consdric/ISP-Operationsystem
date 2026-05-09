package isp.operating.system.report_data_pelanggan;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.DesignConstants;
import isp.operating.system.RoundedPanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ReportDataPelangganPanel extends JPanel {
    private javax.swing.table.DefaultTableModel model;
    private JTable table;

    public ReportDataPelangganPanel() {
        initComponents();
        myInit();
    }

    private void myInit() {
        titleLabel.setFont(DesignConstants.FONT_TITLE);
        titleLabel.setForeground(DesignConstants.TEXT_COLOR);
        
        pnlDari.setVisible(false); 
        pnlSampai.setVisible(false); 
        lblDari.setVisible(false); 
        lblSampai.setVisible(false);
        btnTampilkan.setVisible(false);
        contentLabel.setVisible(false);

        String[] columns = {"No", "Nama Pelanggan", "Status", "Paket Internet", "Tgl Pemasangan"};
        model = new javax.swing.table.DefaultTableModel(null, columns) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);

        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Semua", "Aktif", "Non-Aktif"});
        JButton btnExport = new JButton("Export CSV");
        btnExport.addActionListener(e -> isp.operating.system.util.CSVExporter.exportToCSV(table, this));

        cardReport.removeAll();
        cardReport.setLayout(new BorderLayout(10, 10));
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setOpaque(false);
        topPanel.add(new JLabel("Status:"));
        topPanel.add(cmbStatus);
        topPanel.add(btnExport);
        cardReport.add(topPanel, BorderLayout.NORTH);
        cardReport.add(sp, BorderLayout.CENTER);
        cardReport.revalidate();
        cardReport.repaint();

        cmbStatus.addActionListener(e -> loadData((String) cmbStatus.getSelectedItem()));

        loadData("Semua");
    }

    private void loadData(String statusFilter) {
        model.setRowCount(0);
        String sql = "SELECT dp.nama_pelanggan, dp.status_pelanggan, pi.nama AS paket_internet, " +
                     "DATE_FORMAT(ins.tanggal_pemasangan, '%d/%m/%Y') AS tgl_pasang " +
                     "FROM data_pelanggan dp " +
                     "LEFT JOIN installasi ins ON dp.id = ins.id_pelanggan " +
                     "LEFT JOIN data_paket_internet pi ON ins.id_paket = pi.id " +
                     "WHERE (dp.is_delete IS NULL OR dp.is_delete = 0) ";
        if (!"Semua".equals(statusFilter)) {
            sql += " AND dp.status_pelanggan = '" + statusFilter + "'";
        }
        
        try (java.sql.Connection conn = isp.operating.system.Koneksi.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            int i = 1;
            while (rs.next()) {
                model.addRow(new Object[]{i++, rs.getString("nama_pelanggan"), rs.getString("status_pelanggan"), rs.getString("paket_internet"), rs.getString("tgl_pasang")});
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

        titleLabel.setText("Report Data Pelanggan");

        cardReport.setBackground(isp.operating.system.DesignConstants.SURFACE_COLOR);
        cardReport.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblDari.setText("Dari Tanggal");

        pnlDari.setOpaque(false);
        pnlDari.setLayout(new java.awt.BorderLayout());

        lblSampai.setText("Sampai Tanggal");

        pnlSampai.setOpaque(false);
        pnlSampai.setLayout(new java.awt.BorderLayout());

        btnTampilkan.setText("Tampilkan");

        contentLabel.setText("Modul Report Data Pelanggan belum diimplementasikan.");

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
