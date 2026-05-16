package isp.operating.system.report_data_pelanggan;

import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;
import isp.operating.system.report_common.ReportTableStyler;
import isp.operating.system.util.ReportExporter;

import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReportDataPelangganPanel extends JPanel {
    private DefaultTableModel tableModel;

    public ReportDataPelangganPanel() {
        initComponents();
        initPage();
    }

    private void initPage() {
        setupButtons();
        setupTable();
        if (!java.beans.Beans.isDesignTime()) {
            loadData(getSelectedStatus());
        }
    }

    private void setupButtons() {
        btnExport.setFocusPainted(false);
        btnExport.setOpaque(true);
        btnExport.setContentAreaFilled(true);
        btnExport.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnExport.setMinimumSize(new Dimension(120, 36));
        btnExport.setPreferredSize(new Dimension(120, 36));
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) table.getModel();
        ReportTableStyler.apply(table, spTable);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(ReportTableStyler.createBoldRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(ReportTableStyler.createPelangganStatusRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(ReportTableStyler.createMutedRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(ReportTableStyler.createMutedRenderer());
    }

    private String getSelectedStatus() {
        Object value = cmbStatus.getSelectedItem();
        return value == null ? "Semua" : value.toString();
    }

    private void loadData(String statusFilter) {
        tableModel.setRowCount(0);

        String sql =
            "SELECT dp.nama_pelanggan, dp.status_pelanggan, pi.nama AS paket_internet, " +
            "DATE_FORMAT(ins.tanggal_pemasangan, '%d/%m/%Y') AS tgl_pasang " +
            "FROM data_pelanggan dp " +
            "LEFT JOIN installasi ins ON dp.id = ins.id_pelanggan " +
            "LEFT JOIN data_paket_internet pi ON ins.id_paket = pi.id ";

        boolean useFilter = !"Semua".equals(statusFilter);
        if (useFilter) {
            sql += "WHERE dp.status_pelanggan = ?";
        }

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (useFilter) {
                statement.setString(1, statusFilter);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                int rowNumber = 1;
                while (resultSet.next()) {
                    tableModel.addRow(new Object[]{
                        rowNumber++,
                        resultSet.getString("nama_pelanggan"),
                        resultSet.getString("status_pelanggan"),
                        resultSet.getString("paket_internet"),
                        resultSet.getString("tgl_pasang")
                    });
                }
                lblSummaryTotal.setText("Total Pelanggan: " + (rowNumber - 1));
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
        cardPanel = new isp.operating.system.RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        spTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        paginationPanel = new javax.swing.JPanel();
        lblSummaryTotal = new javax.swing.JLabel();

        setBackground(DesignConstants.BACKGROUND_COLOR);
        setBorder(new javax.swing.border.EmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        lblTitle.setFont(DesignConstants.FONT_TITLE);
        lblTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblTitle.setText("Report Data Pelanggan");

        lblSubtitle.setFont(DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblSubtitle.setText("Laporan ringkasan pelanggan beserta paket internet dan tanggal pemasangan.");

        lblFilterStatus.setText("Status:");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Semua", "Aktif", "Non-Aktif"}));
        cmbStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStatusActionPerformed(evt);
            }
        });

        btnExport.setBackground(DesignConstants.SUCCESS_COLOR);
        btnExport.setFont(DesignConstants.FONT_BUTTON);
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
                .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        cardPanel.setBackground(DesignConstants.SURFACE_COLOR);
        cardPanel.setBorder(new javax.swing.border.EmptyBorder(8, 8, 8, 8));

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

        lblSummaryTotal.setFont(DesignConstants.FONT_SMALL);
        lblSummaryTotal.setForeground(DesignConstants.TEXT_MUTED);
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
                    .addGroup(cardPanelLayout.createSequentialGroup()
                        .addComponent(lblFilterStatus)
                        .addGap(8, 8, 8)
                        .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(spTable)
                    .addComponent(paginationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilterStatus)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(spTable)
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

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        loadData(getSelectedStatus());
    }//GEN-LAST:event_cmbStatusActionPerformed

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        ReportExporter.export(table, this);
    }//GEN-LAST:event_btnExportActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExport;
    private javax.swing.JPanel cardPanel;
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
}
