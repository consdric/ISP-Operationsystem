package isp.operating.system.penjualan_perangkat;

import isp.operating.system.DesignConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class PenjualanPerangkatDetailPanel extends JPanel {
    private Runnable closeAction;

    public PenjualanPerangkatDetailPanel() {
        initComponents();
        setupTable();
    }

    public void setCloseAction(Runnable closeAction) {
        this.closeAction = closeAction;
    }

    public void showDetail(PenjualanPerangkat penjualan) {
        lblTransactionNumber.setText("#" + penjualan.getId());
        lblPelangganValue.setText(penjualan.getNamaPelanggan());
        lblTanggalValue.setText(penjualan.getTanggalTransaksi());
        lblTotalValue.setText(penjualan.getTotalBayar());

        DefaultTableModel model = (DefaultTableModel) detailTable.getModel();
        model.setRowCount(0);

        int no = 1;
        for (DetailPenjualan detail : penjualan.getDetails()) {
            model.addRow(new Object[]{
                no++,
                detail.getNamaBarang(),
                detail.getJumlah(),
                detail.getHargaSatuan(),
                detail.getSubtotal()
            });
        }
    }

    private void setupTable() {
        detailTable.setRowHeight(40);
        detailTable.setIntercellSpacing(new Dimension(0, 1));
        detailTable.setShowHorizontalLines(true);
        detailTable.setShowVerticalLines(false);
        detailTable.setGridColor(new Color(243, 244, 246));
        detailTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        detailTable.setForeground(DesignConstants.TEXT_COLOR);
        detailTable.setBackground(DesignConstants.SURFACE_COLOR);
        detailTable.setSelectionBackground(new Color(238, 242, 255));

        JTableHeader header = detailTable.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(249, 250, 251));
        header.setForeground(new Color(100, 116, 139));
        header.setPreferredSize(new Dimension(100, 38));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        detailTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        detailTable.getColumnModel().getColumn(0).setMaxWidth(50);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titlePanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblTransactionNumber = new javax.swing.JLabel();
        infoPanel = new javax.swing.JPanel();
        pelangganPanel = new javax.swing.JPanel();
        lblPelangganTitle = new javax.swing.JLabel();
        lblPelangganValue = new javax.swing.JLabel();
        tanggalPanel = new javax.swing.JPanel();
        lblTanggalTitle = new javax.swing.JLabel();
        lblTanggalValue = new javax.swing.JLabel();
        totalPanel = new javax.swing.JPanel();
        lblTotalTitle = new javax.swing.JLabel();
        lblTotalValue = new javax.swing.JLabel();
        scrollPane = new javax.swing.JScrollPane();
        detailTable = new javax.swing.JTable();
        footerPanel = new javax.swing.JPanel();
        btnClose = new javax.swing.JButton();

        setBackground(DesignConstants.SURFACE_COLOR);
        setLayout(new java.awt.BorderLayout());

        headerPanel.setBackground(DesignConstants.SURFACE_COLOR);
        headerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 12, 24));
        headerPanel.setLayout(new java.awt.BorderLayout());

        titlePanel.setOpaque(false);

        lblTitle.setFont(DesignConstants.FONT_TITLE);
        lblTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblTitle.setText("Detail Transaksi");

        lblTransactionNumber.setFont(DesignConstants.FONT_TITLE);
        lblTransactionNumber.setForeground(DesignConstants.TEXT_COLOR);
        lblTransactionNumber.setText("#0");

        javax.swing.GroupLayout titlePanelLayout = new javax.swing.GroupLayout(titlePanel);
        titlePanel.setLayout(titlePanelLayout);
        titlePanelLayout.setHorizontalGroup(
            titlePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(titlePanelLayout.createSequentialGroup()
                .addComponent(lblTitle)
                .addGap(6, 6, 6)
                .addComponent(lblTransactionNumber))
        );
        titlePanelLayout.setVerticalGroup(
            titlePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(titlePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(lblTitle)
                .addComponent(lblTransactionNumber))
        );

        headerPanel.add(titlePanel, java.awt.BorderLayout.NORTH);

        infoPanel.setBackground(DesignConstants.SURFACE_COLOR);
        infoPanel.setLayout(new java.awt.GridLayout(1, 3, 24, 0));

        pelangganPanel.setBackground(DesignConstants.SURFACE_COLOR);
        pelangganPanel.setLayout(new java.awt.BorderLayout(0, 2));

        lblPelangganTitle.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        lblPelangganTitle.setForeground(DesignConstants.TEXT_MUTED);
        lblPelangganTitle.setText("Pelanggan");
        pelangganPanel.add(lblPelangganTitle, java.awt.BorderLayout.NORTH);

        lblPelangganValue.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblPelangganValue.setForeground(DesignConstants.TEXT_COLOR);
        lblPelangganValue.setText("-");
        pelangganPanel.add(lblPelangganValue, java.awt.BorderLayout.CENTER);

        infoPanel.add(pelangganPanel);

        tanggalPanel.setBackground(DesignConstants.SURFACE_COLOR);
        tanggalPanel.setLayout(new java.awt.BorderLayout(0, 2));

        lblTanggalTitle.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        lblTanggalTitle.setForeground(DesignConstants.TEXT_MUTED);
        lblTanggalTitle.setText("Tanggal");
        tanggalPanel.add(lblTanggalTitle, java.awt.BorderLayout.NORTH);

        lblTanggalValue.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblTanggalValue.setForeground(DesignConstants.TEXT_COLOR);
        lblTanggalValue.setText("-");
        tanggalPanel.add(lblTanggalValue, java.awt.BorderLayout.CENTER);

        infoPanel.add(tanggalPanel);

        totalPanel.setBackground(DesignConstants.SURFACE_COLOR);
        totalPanel.setLayout(new java.awt.BorderLayout(0, 2));

        lblTotalTitle.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        lblTotalTitle.setForeground(DesignConstants.TEXT_MUTED);
        lblTotalTitle.setText("Total");
        totalPanel.add(lblTotalTitle, java.awt.BorderLayout.NORTH);

        lblTotalValue.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblTotalValue.setForeground(DesignConstants.TEXT_COLOR);
        lblTotalValue.setText("Rp 0");
        totalPanel.add(lblTotalValue, java.awt.BorderLayout.CENTER);

        infoPanel.add(totalPanel);

        headerPanel.add(infoPanel, java.awt.BorderLayout.CENTER);

        add(headerPanel, java.awt.BorderLayout.NORTH);

        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(DesignConstants.SURFACE_COLOR);

        detailTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No", "Nama Barang", "Jumlah", "Harga Satuan", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPane.setViewportView(detailTable);

        add(scrollPane, java.awt.BorderLayout.CENTER);

        footerPanel.setBackground(DesignConstants.SURFACE_COLOR);
        footerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 24, 16, 24));
        footerPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnClose.setBackground(new java.awt.Color(243, 244, 246));
        btnClose.setFont(DesignConstants.FONT_BUTTON);
        btnClose.setForeground(DesignConstants.TEXT_COLOR);
        btnClose.setText("Tutup");
        btnClose.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnClose.setFocusPainted(false);
        btnClose.setOpaque(true);
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });
        footerPanel.add(btnClose);

        add(footerPanel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        if (closeAction != null) {
            closeAction.run();
        }
    }//GEN-LAST:event_btnCloseActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JTable detailTable;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel infoPanel;
    private javax.swing.JLabel lblPelangganTitle;
    private javax.swing.JLabel lblPelangganValue;
    private javax.swing.JLabel lblTanggalTitle;
    private javax.swing.JLabel lblTanggalValue;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotalTitle;
    private javax.swing.JLabel lblTotalValue;
    private javax.swing.JLabel lblTransactionNumber;
    private javax.swing.JPanel pelangganPanel;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel tanggalPanel;
    private javax.swing.JPanel titlePanel;
    private javax.swing.JPanel totalPanel;
    // End of variables declaration//GEN-END:variables
}
