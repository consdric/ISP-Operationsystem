package isp.operating.system.report_gangguan;

import isp.operating.system.CalendarDatePicker;
import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;
import isp.operating.system.RoundedPanel;
import isp.operating.system.util.ReportExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReportGangguanPanel extends JPanel {

    private CalendarDatePicker dpDari;
    private CalendarDatePicker dpSampai;
    private DefaultTableModel tableModel;

    public ReportGangguanPanel() {
        initComponents();
        myInit();
    }

    private void myInit() {
        setBackground(DesignConstants.BACKGROUND_COLOR);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        lblTitle.setFont(DesignConstants.FONT_TITLE);
        lblTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblSubtitle.setFont(DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(DesignConstants.TEXT_MUTED);

        lblDari.setFont(DesignConstants.FONT_LABEL);
        lblDari.setForeground(DesignConstants.TEXT_MUTED);
        lblSampai.setFont(DesignConstants.FONT_LABEL);
        lblSampai.setForeground(DesignConstants.TEXT_MUTED);

        btnTampilkan.setFont(DesignConstants.FONT_BUTTON);
        btnTampilkan.setForeground(Color.WHITE);
        btnTampilkan.setBackground(DesignConstants.PRIMARY_BLUE);
        btnTampilkan.setFocusPainted(false);
        btnTampilkan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTampilkan.setPreferredSize(new Dimension(120, 36));
        btnTampilkan.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnTampilkan.setOpaque(true);

        btnExport.setFont(DesignConstants.FONT_BUTTON);
        btnExport.setForeground(Color.WHITE);
        btnExport.setBackground(DesignConstants.SUCCESS_COLOR);
        btnExport.setFocusPainted(false);
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.setPreferredSize(new Dimension(140, 36));
        btnExport.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnExport.setOpaque(true);

        dpDari = new CalendarDatePicker(null);
        dpSampai = new CalendarDatePicker(null);
        dpDari.setPreferredSize(new Dimension(180, 36));
        dpSampai.setPreferredSize(new Dimension(180, 36));
        pnlDari.setLayout(new BorderLayout());
        pnlDari.add(dpDari);
        pnlSampai.setLayout(new BorderLayout());
        pnlSampai.add(dpSampai);

        headerPanel.removeAll();
        headerPanel.setOpaque(false);

        JPanel leftHeader = new JPanel();
        leftHeader.setLayout(new BoxLayout(leftHeader, BoxLayout.Y_AXIS));
        leftHeader.setOpaque(false);
        leftHeader.add(lblTitle);
        leftHeader.add(Box.createVerticalStrut(2));
        leftHeader.add(lblSubtitle);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(btnExport);

        headerPanel.setLayout(new BorderLayout(16, 0));
        headerPanel.add(leftHeader, BorderLayout.CENTER);
        headerPanel.add(rightHeader, BorderLayout.EAST);

        cardPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        tableModel = (DefaultTableModel) table.getModel();
        styleTable();

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(new BoldRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new CenterRenderer());

        spTable.setBorder(null);
        spTable.getViewport().setBackground(DesignConstants.SURFACE_COLOR);

        paginationPanel.setBackground(DesignConstants.SURFACE_COLOR);
        lblSummaryTotalLaporan.setFont(DesignConstants.FONT_LABEL);
        lblSummaryTotalLaporan.setForeground(DesignConstants.TEXT_MUTED);
        lblSummarySelesai.setFont(DesignConstants.FONT_LABEL);
        lblSummarySelesai.setForeground(DesignConstants.SUCCESS_COLOR);
        lblSummaryPending.setFont(DesignConstants.FONT_LABEL);
        lblSummaryPending.setForeground(DesignConstants.DANGER_COLOR);
    }

    private void styleTable() {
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
    }

    private void loadData(String dari, String sampai) {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        String sql = "SELECT dt.nama AS teknisi, COUNT(g.id) AS total_laporan, " +
                     "SUM(CASE WHEN g.status_gangguan = 'Selesai' THEN 1 ELSE 0 END) AS selesai, " +
                     "SUM(CASE WHEN g.status_gangguan != 'Selesai' THEN 1 ELSE 0 END) AS pending " +
                     "FROM data_teknisi dt " +
                     "LEFT JOIN gangguan g ON dt.id = g.id_teknisi " +
                     "WHERE g.tanggal_laporan BETWEEN STR_TO_DATE(?, '%d/%m/%Y') AND STR_TO_DATE(?, '%d/%m/%Y') " +
                     "GROUP BY dt.id, dt.nama";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dari);
            ps.setString(2, sampai);
            try (ResultSet rs = ps.executeQuery()) {
                int i = 1;
                int sumTotal = 0, sumSelesai = 0, sumPending = 0;
                while (rs.next()) {
                    int total = rs.getInt("total_laporan");
                    int selesai = rs.getInt("selesai");
                    int pending = rs.getInt("pending");
                    sumTotal += total;
                    sumSelesai += selesai;
                    sumPending += pending;
                    tableModel.addRow(new Object[]{i++, rs.getString("teknisi"), total, selesai, pending});
                }
                lblSummaryTotalLaporan.setText("Total Laporan: " + sumTotal);
                lblSummarySelesai.setText("Selesai: " + sumSelesai);
                lblSummaryPending.setText("Pending: " + sumPending);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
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

        headerPanel.setOpaque(false);

        lblTitle.setText("Report Gangguan");
        lblSubtitle.setText("Laporan jumlah gangguan per teknisi dalam rentang tanggal tertentu.");

        btnExport.setText("Export Data");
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

        pnlDari.setOpaque(false);
        pnlDari.setLayout(new java.awt.BorderLayout());

        pnlSampai.setOpaque(false);
        pnlSampai.setLayout(new java.awt.BorderLayout());

        lblDari.setText("Dari Tanggal");
        lblSampai.setText("Sampai Tanggal");

        btnTampilkan.setText("Tampilkan");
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

        lblSummaryTotalLaporan.setText("Total Laporan: 0");
        lblSummarySelesai.setText("Selesai: 0");
        lblSummaryPending.setText("Pending: 0");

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
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        paginationPanelLayout.setVerticalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paginationPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSummaryTotalLaporan)
                    .addComponent(lblSummarySelesai)
                    .addComponent(lblSummaryPending))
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
            .addGroup(layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(32, 32, 32))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(24, 24, 24))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        ReportExporter.export(table, this);
    }//GEN-LAST:event_btnExportActionPerformed

    private void btnTampilkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanActionPerformed
        loadData(dpDari.getText(), dpSampai.getText());
    }//GEN-LAST:event_btnTampilkanActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnTampilkan;
    private RoundedPanel cardPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblDari;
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
}
