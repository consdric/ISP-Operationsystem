package isp.operating.system.report_data_pelanggan;

import isp.operating.system.DesignConstants;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class ReportDataPelangganPanel extends JPanel {
    private DefaultTableModel model;
    private JLabel lblSummaryTotal;

    public ReportDataPelangganPanel() {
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
        
        // Filter & Summary Bar
        JPanel northPanel = new JPanel(new BorderLayout(0, 12));
        northPanel.setOpaque(false);
        northPanel.setBorder(new EmptyBorder(8, 8, 16, 8));
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        filterPanel.setOpaque(false);
        
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Semua", "Aktif", "Non-Aktif"});
        cmbStatus.setPreferredSize(new Dimension(150, 36));
        cmbStatus.addActionListener(e -> loadData((String) cmbStatus.getSelectedItem()));
        
        JButton btnExport = new JButton("Export Data");
        btnExport.setFont(DesignConstants.FONT_BUTTON);
        btnExport.setForeground(Color.WHITE);
        btnExport.setBackground(DesignConstants.SUCCESS_COLOR);
        btnExport.setFocusPainted(false);
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.setPreferredSize(new Dimension(120, 36));
        btnExport.addActionListener(e -> isp.operating.system.util.ReportExporter.export(table, this));
        
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(cmbStatus);
        filterPanel.add(btnExport);
        
        lblSummaryTotal = new JLabel("Total Pelanggan: 0");
        lblSummaryTotal.setFont(DesignConstants.FONT_LABEL);
        lblSummaryTotal.setForeground(DesignConstants.TEXT_MUTED);
        
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.add(lblSummaryTotal);
        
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
        table.getColumnModel().getColumn(2).setCellRenderer(new StatusBadgeRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new MutedRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new MutedRenderer());
        
        spTable.setBorder(null);
        spTable.getViewport().setBackground(DesignConstants.SURFACE_COLOR);
        
        cardReport.add(northPanel, BorderLayout.NORTH);
        cardReport.add(spTable, BorderLayout.CENTER);
        
        cardReport.revalidate();
        cardReport.repaint();
        
        if (!java.beans.Beans.isDesignTime()) {
            loadData("Semua");
        }
    }

    private void loadData(String statusFilter) {
        if (model == null) return;
        model.setRowCount(0);
        String sql = "SELECT dp.nama_pelanggan, dp.status_pelanggan, pi.nama AS paket_internet, " +
                     "DATE_FORMAT(ins.tanggal_pemasangan, '%d/%m/%Y') AS tgl_pasang " +
                     "FROM data_pelanggan dp " +
                     "LEFT JOIN installasi ins ON dp.id = ins.id_pelanggan " +
                     "LEFT JOIN data_paket_internet pi ON ins.id_paket = pi.id ";
        boolean hasFilter = !"Semua".equals(statusFilter);
        if (hasFilter) sql += " WHERE dp.status_pelanggan = ?";
        
        try (java.sql.Connection conn = isp.operating.system.Koneksi.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasFilter) ps.setString(1, statusFilter);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                int i = 1;
                while (rs.next()) {
                    model.addRow(new Object[]{i++, rs.getString("nama_pelanggan"), rs.getString("status_pelanggan"), rs.getString("paket_internet"), rs.getString("tgl_pasang")});
                }
                lblSummaryTotal.setText("Total Pelanggan: " + (i - 1));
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

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "No", "Nama Pelanggan", "Status", "Paket Internet", "Tgl Pemasangan"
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
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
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
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setFont(new Font("SansSerif", Font.BOLD, 13));
            l.setForeground(DesignConstants.TEXT_COLOR);
            l.setBorder(new EmptyBorder(0, 8, 0, 0));
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }

    static class MutedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setFont(new Font("SansSerif", Font.PLAIN, 12));
            l.setForeground(DesignConstants.TEXT_MUTED);
            if (s) l.setBackground(new Color(238, 242, 255));
            else l.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return l;
        }
    }

    static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JPanel panel = new JPanel(new GridBagLayout());
            String status = v != null ? v.toString() : "";
            JLabel badge = new JLabel("  " + status + "  ");
            badge.setFont(new Font("SansSerif", Font.BOLD, 11));
            badge.setOpaque(true);
            badge.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

            if ("Aktif".equals(status)) {
                badge.setBackground(new Color(220, 252, 231));
                badge.setForeground(new Color(22, 163, 74));
            } else if ("Suspend".equals(status)) {
                badge.setBackground(new Color(254, 243, 199));
                badge.setForeground(new Color(161, 98, 7));
            } else if ("Nonaktif".equals(status)) {
                badge.setBackground(new Color(243, 244, 246));
                badge.setForeground(new Color(107, 114, 128));
            } else if ("Isolir".equals(status)) {
                badge.setBackground(new Color(254, 226, 226));
                badge.setForeground(new Color(220, 38, 38));
            } else {
                badge.setBackground(new Color(243, 244, 246));
                badge.setForeground(new Color(107, 114, 128));
            }

            panel.add(badge);
            panel.setOpaque(true);
            if (s) panel.setBackground(new Color(238, 242, 255));
            else panel.setBackground(r % 2 == 0 ? DesignConstants.SURFACE_COLOR : new Color(249, 250, 251));
            return panel;
        }
    }
}
