package isp.operating.system.report_data_pelanggan;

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

public class ReportDataPelangganPanel extends JPanel {

    private DefaultTableModel tableModel;

    public ReportDataPelangganPanel() {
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

        lblFilterStatus.setFont(DesignConstants.FONT_LABEL);
        lblFilterStatus.setForeground(DesignConstants.TEXT_MUTED);

        cmbStatus.setFont(DesignConstants.FONT_BODY);
        cmbStatus.setPreferredSize(new Dimension(150, 36));

        btnExport.setFont(DesignConstants.FONT_BUTTON);
        btnExport.setForeground(Color.WHITE);
        btnExport.setBackground(DesignConstants.SUCCESS_COLOR);
        btnExport.setFocusPainted(false);
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.setPreferredSize(new Dimension(140, 36));
        btnExport.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnExport.setOpaque(true);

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

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setOpaque(false);
        filterRow.setBorder(new EmptyBorder(8, 8, 8, 8));
        filterRow.add(lblFilterStatus);
        filterRow.add(cmbStatus);

        cardPanel.removeAll();
        cardPanel.setLayout(new BorderLayout(0, 0));
        cardPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel tableArea = new JPanel(new BorderLayout(0, 0));
        tableArea.setOpaque(false);
        tableArea.add(spTable, BorderLayout.CENTER);
        tableArea.add(paginationPanel, BorderLayout.SOUTH);

        cardPanel.add(filterRow, BorderLayout.NORTH);
        cardPanel.add(tableArea, BorderLayout.CENTER);

        tableModel = (DefaultTableModel) table.getModel();
        styleTable();

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(new CenterRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(new BoldRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new StatusBadgeRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new MutedRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new MutedRenderer());

        spTable.setBorder(null);
        spTable.getViewport().setBackground(DesignConstants.SURFACE_COLOR);

        paginationPanel.setBackground(DesignConstants.SURFACE_COLOR);
        lblSummaryTotal.setFont(DesignConstants.FONT_LABEL);
        lblSummaryTotal.setForeground(DesignConstants.TEXT_MUTED);

        if (!java.beans.Beans.isDesignTime()) {
            loadData("Semua");
        }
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

    private void loadData(String statusFilter) {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        String sql = "SELECT dp.nama_pelanggan, dp.status_pelanggan, pi.nama AS paket_internet, " +
                     "DATE_FORMAT(ins.tanggal_pemasangan, '%d/%m/%Y') AS tgl_pasang " +
                     "FROM data_pelanggan dp " +
                     "LEFT JOIN installasi ins ON dp.id = ins.id_pelanggan " +
                     "LEFT JOIN data_paket_internet pi ON ins.id_paket = pi.id ";
        boolean hasFilter = !"Semua".equals(statusFilter);
        if (hasFilter) sql += " WHERE dp.status_pelanggan = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasFilter) ps.setString(1, statusFilter);
            try (ResultSet rs = ps.executeQuery()) {
                int i = 1;
                while (rs.next()) {
                    tableModel.addRow(new Object[]{i++, rs.getString("nama_pelanggan"), rs.getString("status_pelanggan"), rs.getString("paket_internet"), rs.getString("tgl_pasang")});
                }
                lblSummaryTotal.setText("Total Pelanggan: " + (i - 1));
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
        lblFilterStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox();
        btnExport = new javax.swing.JButton();
        cardPanel = new isp.operating.system.RoundedPanel();
        spTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        paginationPanel = new javax.swing.JPanel();
        lblSummaryTotal = new javax.swing.JLabel();

        headerPanel.setOpaque(false);

        lblTitle.setText("Report Data Pelanggan");

        lblSubtitle.setText("Laporan ringkasan pelanggan beserta paket internet dan tanggal pemasangan.");

        lblFilterStatus.setText("Status:");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Semua", "Aktif", "Non-Aktif"}));
        cmbStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStatusActionPerformed(evt);
            }
        });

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
                    .addComponent(lblSubtitle)
                    .addGroup(headerPanelLayout.createSequentialGroup()
                        .addComponent(lblFilterStatus)
                        .addGap(8, 8, 8)
                        .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnExport)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addComponent(lblTitle)
                .addGap(4, 4, 4)
                .addComponent(lblSubtitle)
                .addGap(12, 12, 12)
                .addGroup(headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilterStatus)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        cardPanel.setBackground(new java.awt.Color(255, 255, 255));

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

        lblSummaryTotal.setText("Total Pelanggan: 0");

        javax.swing.GroupLayout paginationPanelLayout = new javax.swing.GroupLayout(paginationPanel);
        paginationPanel.setLayout(paginationPanelLayout);
        paginationPanelLayout.setHorizontalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paginationPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblSummaryTotal)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        paginationPanelLayout.setVerticalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paginationPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblSummaryTotal)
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
                    .addComponent(paginationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(spTable)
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

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        loadData((String) cmbStatus.getSelectedItem());
    }//GEN-LAST:event_cmbStatusActionPerformed

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        ReportExporter.export(table, this);
    }//GEN-LAST:event_btnExportActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExport;
    private isp.operating.system.RoundedPanel cardPanel;
    private javax.swing.JComboBox cmbStatus;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblFilterStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblSummaryTotal;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel paginationPanel;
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
