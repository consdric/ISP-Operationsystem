package isp.operating.system.report_instalasi;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.DesignConstants;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class ReportInstalasiPanel extends JPanel {
    private CalendarDatePicker dpDari;
    private CalendarDatePicker dpSampai;
    private DefaultTableModel model;
    private JLabel lblTotalInstalasi;
    private JLabel lblTotalPendapatan;

    public ReportInstalasiPanel() {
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
        
        dpDari = new CalendarDatePicker(null);
        dpSampai = new CalendarDatePicker(null);
        
        JPanel p1 = new JPanel(new BorderLayout(0, 4));
        p1.setOpaque(false);
        JLabel l1 = new JLabel("Dari Tanggal");
        l1.setFont(DesignConstants.FONT_LABEL);
        l1.setForeground(DesignConstants.TEXT_MUTED);
        p1.add(l1, BorderLayout.NORTH);
        p1.add(dpDari, BorderLayout.CENTER);
        dpDari.setPreferredSize(new Dimension(180, 36));
        
        JPanel p2 = new JPanel(new BorderLayout(0, 4));
        p2.setOpaque(false);
        JLabel l2 = new JLabel("Sampai Tanggal");
        l2.setFont(DesignConstants.FONT_LABEL);
        l2.setForeground(DesignConstants.TEXT_MUTED);
        p2.add(l2, BorderLayout.NORTH);
        p2.add(dpSampai, BorderLayout.CENTER);
        dpSampai.setPreferredSize(new Dimension(180, 36));
        
        JButton btnTampilkanNow = new JButton("Tampilkan");
        btnTampilkanNow.setFont(DesignConstants.FONT_BUTTON);
        btnTampilkanNow.setForeground(Color.WHITE);
        btnTampilkanNow.setBackground(DesignConstants.PRIMARY_BLUE);
        btnTampilkanNow.setFocusPainted(false);
        btnTampilkanNow.setPreferredSize(new Dimension(120, 36));
        btnTampilkanNow.addActionListener(e -> loadData(dpDari.getText(), dpSampai.getText()));
        
        JButton btnExport = new JButton("Export Data");
        btnExport.setFont(DesignConstants.FONT_BUTTON);
        btnExport.setForeground(Color.WHITE);
        btnExport.setBackground(DesignConstants.SUCCESS_COLOR);
        btnExport.setFocusPainted(false);
        btnExport.setPreferredSize(new Dimension(120, 36));
        btnExport.addActionListener(e -> isp.operating.system.util.ReportExporter.export(table, this));
        
        JPanel p3 = new JPanel(new BorderLayout(0, 4));
        p3.setOpaque(false);
        p3.add(new JLabel(" "), BorderLayout.NORTH);
        p3.add(btnTampilkanNow, BorderLayout.CENTER);
        
        JPanel p4 = new JPanel(new BorderLayout(0, 4));
        p4.setOpaque(false);
        p4.add(new JLabel(" "), BorderLayout.NORTH);
        p4.add(btnExport, BorderLayout.CENTER);
        
        filterPanel.add(p1);
        filterPanel.add(p2);
        filterPanel.add(p3);
        filterPanel.add(p4);
        
        // Summary Bar
        lblTotalInstalasi = new JLabel("Total Instalasi: 0");
        lblTotalInstalasi.setFont(DesignConstants.FONT_LABEL);
        lblTotalInstalasi.setForeground(DesignConstants.TEXT_MUTED);
        lblTotalPendapatan = new JLabel("Total Pendapatan: Rp 0");
        lblTotalPendapatan.setFont(DesignConstants.FONT_LABEL);
        lblTotalPendapatan.setForeground(DesignConstants.TEXT_MUTED);
        
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.add(lblTotalInstalasi);
        summaryPanel.add(lblTotalPendapatan);
        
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
        table.getColumnModel().getColumn(3).setCellRenderer(new MonoRenderer());
        
        spTable.setBorder(null);
        spTable.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
        
        cardReport.add(northPanel, BorderLayout.NORTH);
        cardReport.add(spTable, BorderLayout.CENTER);
        
        cardReport.revalidate();
        cardReport.repaint();
    }

    private void loadData(String dari, String sampai) {
        if (model == null) return;
        model.setRowCount(0);
        String sql = "SELECT pi.nama AS paket, COUNT(ins.id) AS jumlah, COALESCE(SUM(ins.biaya_pemasangan), 0) AS total_pendapatan " +
                     "FROM data_paket_internet pi " +
                     "LEFT JOIN installasi ins ON pi.id = ins.id_paket " +
                     "  AND ins.tanggal_pemasangan BETWEEN STR_TO_DATE(?, '%d/%m/%Y') AND STR_TO_DATE(?, '%d/%m/%Y') " +
                     "GROUP BY pi.id, pi.nama";
        
        try (java.sql.Connection conn = isp.operating.system.Koneksi.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dari);
            ps.setString(2, sampai);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                int i = 1;
                int sumTotal = 0;
                long sumPendapatan = 0;
                while (rs.next()) {
                    int qty = rs.getInt("jumlah");
                    long rev = rs.getLong("total_pendapatan");
                    sumTotal += qty; sumPendapatan += rev;
                    model.addRow(new Object[]{i++, rs.getString("paket"), qty, String.format("Rp %,d", rev)});
                }
                lblTotalInstalasi.setText("Total Instalasi: " + sumTotal);
                lblTotalPendapatan.setText("Total Pendapatan: Rp " + String.format("%,d", sumPendapatan));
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
        spTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();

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

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "No", "Nama Paket", "Jumlah Instalasi", "Total Pendapatan"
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

    static class CenterRenderer extends javax.swing.table.DefaultTableCellRenderer {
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

    static class BoldRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setFont(new Font("SansSerif", Font.BOLD, 13));
            l.setForeground(DesignConstants.TEXT_COLOR);
            l.setBorder(new javax.swing.border.EmptyBorder(0, 8, 0, 0));
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }

    static class MonoRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setFont(new Font("Monospaced", Font.PLAIN, 12));
            l.setForeground(new Color(55, 65, 81));
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }
}
