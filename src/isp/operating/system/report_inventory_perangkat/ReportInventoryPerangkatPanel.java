package isp.operating.system.report_inventory_perangkat;

import isp.operating.system.DesignConstants;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class ReportInventoryPerangkatPanel extends JPanel {
    private DefaultTableModel model;
    private JLabel lblTotalNilaiAset;

    public ReportInventoryPerangkatPanel() {
        initComponents();
        myInit();
    }

    private void myInit() {
        titleLabel.setFont(DesignConstants.FONT_TITLE);
        titleLabel.setForeground(DesignConstants.TEXT_COLOR);
        
        // Setup Content Panel
        cardReport.removeAll();
        cardReport.setLayout(new BorderLayout(0, 16));
        cardReport.setBorder(new EmptyBorder(8, 8, 8, 8));
        
        // Filter Bar
        JPanel northPanel = new JPanel(new BorderLayout(0, 12));
        northPanel.setOpaque(false);
        northPanel.setBorder(new EmptyBorder(8, 8, 16, 8));
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        filterPanel.setOpaque(false);
        
        JButton btnExport = new JButton("Export Data");
        btnExport.setFont(DesignConstants.FONT_BUTTON);
        btnExport.setForeground(Color.WHITE);
        btnExport.setBackground(DesignConstants.SUCCESS_COLOR);
        btnExport.setFocusPainted(false);
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.setPreferredSize(new Dimension(120, 36));
        btnExport.addActionListener(e -> isp.operating.system.util.ReportExporter.export(table, this));
        
        filterPanel.add(btnExport);
        
        lblTotalNilaiAset = new JLabel("Total Nilai Aset: Rp 0");
        lblTotalNilaiAset.setFont(DesignConstants.FONT_LABEL);
        lblTotalNilaiAset.setForeground(DesignConstants.TEXT_MUTED);
        
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.add(lblTotalNilaiAset);
        
        northPanel.add(filterPanel, BorderLayout.NORTH);
        northPanel.add(summaryPanel, BorderLayout.CENTER);
        
        // Table Styling
        model = (DefaultTableModel) table.getModel();
        table.setRowHeight(52);
        table.setRowMargin(6);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(243, 244, 246));
        table.setSelectionBackground(new Color(238, 242, 255));
        table.setSelectionForeground(DesignConstants.TEXT_COLOR);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(DesignConstants.TEXT_COLOR);
        table.setBackground(DesignConstants.SURFACE_COLOR);
        
        JTableHeader hdr = table.getTableHeader();
        hdr.setFont(new Font("SansSerif", Font.BOLD, 12));
        hdr.setBackground(new Color(249, 250, 251));
        hdr.setForeground(new Color(100, 116, 139));
        hdr.setPreferredSize(new Dimension(100, 44));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(229, 231, 235)));
        ((DefaultTableCellRenderer) hdr.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(new BoldRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new BoldRenderer());
        
        spTable.setBorder(null);
        spTable.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
        
        cardReport.add(northPanel, BorderLayout.NORTH);
        cardReport.add(spTable, BorderLayout.CENTER);
        
        cardReport.revalidate();
        cardReport.repaint();
        
        if (!java.beans.Beans.isDesignTime()) {
            loadData();
        }
    }

    private void loadData() {
        if (model == null) return;
        model.setRowCount(0);
        long totalNilaiAsetAll = 0;
        String sql = "SELECT db.nama, db.jenis, db.merk, db.stock, db.harga, " +
                     "COALESCE(SUM(dp.jumlah_beli), 0) AS total_terjual " +
                     "FROM data_barang db " +
                     "LEFT JOIN detail_penjualan dp ON db.id = dp.id_barang " +
                     "GROUP BY db.id, db.nama, db.jenis, db.merk, db.stock, db.harga";
        
        try (java.sql.Connection conn = isp.operating.system.Koneksi.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            int i = 1;
            while (rs.next()) {
                int stock = rs.getInt("stock");
                long harga = rs.getLong("harga");
                long nilaiAset = (long)stock * harga;
                totalNilaiAsetAll += nilaiAset;
                model.addRow(new Object[]{i++, rs.getString("nama"), rs.getString("jenis"), rs.getString("merk"), stock, rs.getInt("total_terjual"), String.format("Rp %,d", nilaiAset)});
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
        spTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();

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

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "No", "Nama Barang", "Jenis", "Merk", "Sisa Stok", "Total Terjual", "Estimasi Nilai Aset"
            }
        ));
        spTable.setViewportView(table);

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
            .addComponent(spTable)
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(spTable, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE))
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
    private javax.swing.JScrollPane spTable;
    private javax.swing.JTable table;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables

    static class CenterRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(new Font("SansSerif", Font.PLAIN, 12));
            l.setForeground(DesignConstants.TEXT_MUTED);
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }

    static class BoldRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setFont(new Font("SansSerif", Font.BOLD, 13));
            l.setForeground(DesignConstants.TEXT_COLOR);
            l.setBorder(new EmptyBorder(0, 8, 0, 0));
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }
}
