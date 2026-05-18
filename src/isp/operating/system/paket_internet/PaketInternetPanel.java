package isp.operating.system.paket_internet;

import isp.operating.system.DesignConstants;
import isp.operating.system.RefreshablePanel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaketInternetPanel extends javax.swing.JPanel implements RefreshablePanel {
    private final PaketInternetRepository paketRepository = new PaketInternetRepository();
    private final List<PaketInternet> paketList = new ArrayList<>();

    public PaketInternetPanel() {
        initComponents();
        initPage();
    }

    private void initPage() {
        setupHeader();
        setupCardContainer();
        refreshData();
    }

    @Override
    public void refreshPage() {
        refreshData();
    }

    private void setupHeader() {
        btnAdd.setFocusPainted(false);
        btnAdd.setOpaque(true);
        btnAdd.setContentAreaFilled(true);
    }

    private void setupCardContainer() {
        jScrollPane1.getVerticalScrollBar().setUnitIncrement(16);
    }

    private void refreshData() {
        loadPaketList();
        updatePaketCards();
    }

    private void loadPaketList() {
        paketList.clear();
        try {
            paketList.addAll(paketRepository.findAll());
        } catch (SQLException e) {
            showDatabaseError("Gagal memuat data paket", e);
        }
    }

    private void updatePaketCards() {
        paketCardContainer.removeAll();

        // Card dibuat berulang dari template GUI Builder sesuai jumlah data paket.
        for (int index = 0; index < paketList.size(); index++) {
            paketCardContainer.add(createPaketCard(paketList.get(index), index));
        }

        paketCardContainer.revalidate();
        paketCardContainer.repaint();
    }

    private PaketInternetCardPanel createPaketCard(PaketInternet paket, int index) {
        Color accentColor = DesignConstants.TIER_COLORS[index % DesignConstants.TIER_COLORS.length];
        PaketInternetCardPanel cardPanel = new PaketInternetCardPanel();
        cardPanel.showPaketData(paket, accentColor);
        cardPanel.setOnEdit(this::openForm);
        cardPanel.setOnDelete(this::deletePaket);
        return cardPanel;
    }

    private void openForm(PaketInternet paket) {
        new FormPaketInternet(
            (Frame) SwingUtilities.getWindowAncestor(this),
            paket,
            this::refreshData
        );
    }

    private void deletePaket(PaketInternet paket) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin menghapus paket \"" + paket.getNama() + "\"?\nTindakan ini tidak dapat dibatalkan.",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            paketRepository.softDelete(paket.getId());
            refreshData();
        } catch (SQLException e) {
            showDatabaseError("Gagal menghapus paket", e);
        }
    }

    private void showDatabaseError(String message, SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            message + ":\n" + e.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
        );
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        paketCardContainer = new javax.swing.JPanel();

        setBackground(DesignConstants.BACKGROUND_COLOR);
        setBorder(new javax.swing.border.EmptyBorder(24, 32, 24, 32));

        headerPanel.setOpaque(false);

        lblTitle.setFont(DesignConstants.FONT_TITLE);
        lblTitle.setForeground(DesignConstants.TEXT_COLOR);
        lblTitle.setText("Paket Internet");

        lblSubtitle.setFont(DesignConstants.FONT_SUBTITLE);
        lblSubtitle.setForeground(DesignConstants.TEXT_MUTED);
        lblSubtitle.setText("Kelola paket layanan internet yang tersedia.");

        btnAdd.setBackground(DesignConstants.PRIMARY_BLUE);
        btnAdd.setFont(DesignConstants.FONT_BUTTON);
        btnAdd.setForeground(java.awt.Color.WHITE);
        btnAdd.setText("Tambah Paket");
        btnAdd.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnAdd.setMinimumSize(new java.awt.Dimension(140, 40));
        btnAdd.setPreferredSize(new java.awt.Dimension(140, 40));
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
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
                .addComponent(btnAdd))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addComponent(lblTitle)
                .addGap(4, 4, 4)
                .addComponent(lblSubtitle)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jScrollPane1.setBorder(null);
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        paketCardContainer.setOpaque(false);
        paketCardContainer.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 4, 4, 4));
        paketCardContainer.setLayout(new java.awt.GridLayout(0, 3, 20, 20));
        jScrollPane1.setViewportView(paketCardContainer);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        openForm(null);
    }//GEN-LAST:event_btnAddActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel paketCardContainer;
    // End of variables declaration//GEN-END:variables
}
