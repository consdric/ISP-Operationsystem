package isp.operating.system.report_inventory_perangkat;

import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;
import isp.operating.system.RoundedPanel;
import isp.operating.system.report_common.ReportTableStyler;
import isp.operating.system.util.ReportExporter;

import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReportInventoryPerangkatPanel extends JPanel {
    private DefaultTableModel tableModel;

    public ReportInventoryPerangkatPanel() {
        initComponents();
        initPage();
    }

    private void initPage() {
        setupButtons();
        setupTable();
        if (!java.beans.Beans.isDesignTime()) {
            loadData();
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
        table.getColumnModel().getColumn(2).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(ReportTableStyler.createCenterRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(ReportTableStyler.createBoldRenderer());
    }

    private void loadData() {
        tableModel.setRowCount(0);

        String sql =
            "SELECT db.nama, db.jenis, db.merk, db.stock, db.harga, " +
            "COALESCE(SUM(dp.jumlah_beli), 0) AS total_terjual " +
            "FROM data_barang db " +
            "LEFT JOIN detail_penjualan dp ON db.id = dp.id_barang " +
            "WHERE db.is_delete IS NULL OR db.is_delete != 1 " +
            "GROUP BY db.id, db.nama, db.jenis, db.merk, db.stock, db.harga";

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            int rowNumber = 1;
            long totalNilaiAset = 0;

            while (resultSet.next()) {
                int stock = resultSet.getInt("stock");
                long harga = resultSet.getLong("harga");
                long nilaiAset = (long) stock * harga;
                totalNilaiAset += nilaiAset;

                tableModel.addRow(new Object[]{
                    rowNumber++,
                    resultSet.getString("nama"),
                    resultSet.getString("jenis"),
                    resultSet.getString("merk"),
                    stock,
                    resultSet.getInt("total_terjual"),
                    String.format("Rp %,d", nilaiAset)
                });
            }

            lblTotalNilaiAset.setText("Total Nilai Aset: Rp " + String.format("%,d", totalNilaiAset));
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
        spTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        paginationPanel = new javax.swing.JPanel();
        lblTotalNilaiAset = new javax.swing.JLabel();

        setBackground(isp.operating.system.DesignConstants.BACKGROUND_COLOR);
        setBorder(new javax.swing.border.EmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        lblTitle.setFont(isp.operating.system.DesignConstants.FONT_TITLE);
        lblTitle.setForeground(isp.operating.system.DesignConstants.TEXT_COLOR);
        lblTitle.setText("Report Inventory Perangkat");

        lblSubtitle.setFont(isp.operating.system.DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblSubtitle.setText("Laporan stok, penjualan, dan estimasi nilai aset perangkat.");

        btnExport.setBackground(isp.operating.system.DesignConstants.SUCCESS_COLOR);
        btnExport.setFont(isp.operating.system.DesignConstants.FONT_BUTTON);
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
        cardPanel.setBorder(new javax.swing.border.EmptyBorder(8, 8, 8, 8));

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"No", "Nama Barang", "Jenis", "Merk", "Sisa Stok", "Total Terjual", "Estimasi Nilai Aset"}
        ));
        spTable.setViewportView(table);

        paginationPanel.setOpaque(false);

        lblTotalNilaiAset.setFont(isp.operating.system.DesignConstants.FONT_LABEL);
        lblTotalNilaiAset.setForeground(isp.operating.system.DesignConstants.TEXT_MUTED);
        lblTotalNilaiAset.setText("Total Nilai Aset: Rp 0");

        javax.swing.GroupLayout paginationPanelLayout = new javax.swing.GroupLayout(paginationPanel);
        paginationPanel.setLayout(paginationPanelLayout);
        paginationPanelLayout.setHorizontalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paginationPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblTotalNilaiAset)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        paginationPanelLayout.setVerticalGroup(
            paginationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(paginationPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblTotalNilaiAset)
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
                .addComponent(spTable, javax.swing.GroupLayout.DEFAULT_SIZE, 372, Short.MAX_VALUE)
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

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        ReportExporter.export(table, this);
    }//GEN-LAST:event_btnExportActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExport;
    private RoundedPanel cardPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotalNilaiAset;
    private javax.swing.JPanel paginationPanel;
    private javax.swing.JScrollPane spTable;
    private javax.swing.JTable table;
    // End of variables declaration//GEN-END:variables
}
