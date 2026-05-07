package isp.operating.system.paket_internet;

import isp.operating.system.DesignConstants;
import isp.operating.system.Koneksi;
import isp.operating.system.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PaketInternetPanel extends javax.swing.JPanel {
    final List<PaketInternet> data = new ArrayList<>();

    public PaketInternetPanel() {
        loadDataFromDB();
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
        
        btnAdd.setFont(DesignConstants.FONT_BUTTON);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBackground(DesignConstants.PRIMARY_BLUE);
        btnAdd.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.setOpaque(true);

        jScrollPane1.getVerticalScrollBar().setUnitIncrement(16);
        jScrollPane1.setBackground(DesignConstants.BACKGROUND_COLOR);
        jScrollPane1.getViewport().setBackground(DesignConstants.BACKGROUND_COLOR);

        refreshCards();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        gridPanel = new javax.swing.JPanel();

        headerPanel.setOpaque(false);

        lblTitle.setText("Paket Internet");

        lblSubtitle.setText("Kelola paket layanan internet yang tersedia.");

        btnAdd.setText("Tambah Paket");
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
                .addGap(0, 0, 0)
                .addComponent(lblSubtitle)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jScrollPane1.setBorder(null);
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        gridPanel.setOpaque(false);
        gridPanel.setLayout(new java.awt.GridLayout(0, 3, 16, 16));
        jScrollPane1.setViewportView(gridPanel);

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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        new FormPaketInternet((Frame) SwingUtilities.getWindowAncestor(this), null, data, () -> { loadDataFromDB(); refreshCards(); });
    }//GEN-LAST:event_btnAddActionPerformed

    private void loadDataFromDB() {
        data.clear();
        try {
            Connection conn = Koneksi.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT id, nama, kecepatan_internet, harga, deskripsi FROM data_paket_internet " +
                "WHERE is_delete IS NULL OR is_delete = 0 ORDER BY id DESC");
            while (rs.next()) {
                PaketInternet p = new PaketInternet();
                p.setId(rs.getInt("id"));
                p.setNama(rs.getString("nama"));
                p.setKecepatan(rs.getString("kecepatan_internet"));
                double harga = rs.getDouble("harga");
                p.setHarga("Rp" + String.format("%,.0f", harga).replace(",", "."));
                p.setDeskripsi(rs.getString("deskripsi"));
                p.setBadge(p.getKecepatan() + " Mbps");
                data.add(p);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data paket:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buildCards() {
        gridPanel.removeAll();
        for (int i = 0; i < data.size(); i++) {
            gridPanel.add(createCard(data.get(i), i));
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private RoundedPanel createCard(PaketInternet paket, int index) {
        Color tierColor = DesignConstants.TIER_COLORS[index % DesignConstants.TIER_COLORS.length];

        RoundedPanel card = new RoundedPanel(12, DesignConstants.SURFACE_COLOR);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(0, 300));

        JPanel stripe = new JPanel();
        stripe.setPreferredSize(new Dimension(0, 6));
        stripe.setBackground(tierColor);
        card.add(stripe, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BorderLayout(0, 8));
        body.setBackground(DesignConstants.SURFACE_COLOR);
        body.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topInfo = new JPanel(new BorderLayout());
        topInfo.setBackground(DesignConstants.SURFACE_COLOR);

        JLabel lblBadge = new JLabel(paket.getBadge());
        lblBadge.setFont(DesignConstants.FONT_SMALL);
        lblBadge.setForeground(tierColor);
        topInfo.add(lblBadge, BorderLayout.NORTH);

        JLabel lblNama = new JLabel(paket.getNama());
        lblNama.setFont(DesignConstants.FONT_HEADER);
        lblNama.setForeground(DesignConstants.TEXT_COLOR);
        topInfo.add(lblNama, BorderLayout.CENTER);

        body.add(topInfo, BorderLayout.NORTH);

        JPanel centerInfo = new JPanel();
        centerInfo.setLayout(new BoxLayout(centerInfo, BoxLayout.Y_AXIS));
        centerInfo.setBackground(DesignConstants.SURFACE_COLOR);

        JLabel lblSpeed = new JLabel(paket.getKecepatan() + " Mbps");
        lblSpeed.setFont(DesignConstants.FONT_TITLE);
        lblSpeed.setForeground(tierColor);
        centerInfo.add(lblSpeed);

        centerInfo.add(Box.createVerticalStrut(8));

        JLabel lblDesc = new JLabel("<html>" + paket.getDeskripsi() + "</html>");
        lblDesc.setFont(DesignConstants.FONT_BODY);
        lblDesc.setForeground(DesignConstants.TEXT_MUTED);
        centerInfo.add(lblDesc);

        body.add(centerInfo, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(DesignConstants.SURFACE_COLOR);
        bottom.setBorder(new EmptyBorder(12, 0, 0, 0));

        JLabel lblHarga = new JLabel(paket.getHarga() + "/bulan");
        lblHarga.setFont(DesignConstants.FONT_LABEL);
        lblHarga.setForeground(DesignConstants.TEXT_COLOR);
        bottom.add(lblHarga, BorderLayout.NORTH);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnRow.setBackground(DesignConstants.SURFACE_COLOR);

        JButton btnUbah = new JButton("\u270F\uFE0F Ubah");
        btnUbah.setFont(DesignConstants.FONT_SMALL);
        btnUbah.setBackground(new Color(219, 234, 254));
        btnUbah.setForeground(new Color(37, 99, 235));
        btnUbah.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        btnUbah.setFocusPainted(false);
        btnUbah.setOpaque(true);
        btnUbah.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnUbah.addActionListener(e -> new FormPaketInternet(
                (Frame) SwingUtilities.getWindowAncestor(this), paket, data, () -> { loadDataFromDB(); refreshCards(); }));

        JButton btnHapus = new JButton("\uD83D\uDDD1\uFE0F Hapus");
        btnHapus.setFont(DesignConstants.FONT_SMALL);
        btnHapus.setBackground(new Color(254, 226, 226));
        btnHapus.setForeground(DesignConstants.DANGER_COLOR);
        btnHapus.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        btnHapus.setFocusPainted(false);
        btnHapus.setOpaque(true);
        btnHapus.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnHapus.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this,
                    "Apakah Anda yakin ingin menghapus paket \"" + paket.getNama() + "\"?\nTindakan ini tidak dapat dibatalkan.",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                try {
                    Connection conn = Koneksi.getConnection();
                    PreparedStatement ps = conn.prepareStatement("UPDATE data_paket_internet SET is_delete = 1 WHERE id = ?");
                    ps.setInt(1, paket.getId());
                    ps.executeUpdate();
                    ps.close();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
                loadDataFromDB();
                refreshCards();
            }
        });

        btnRow.add(btnUbah);
        btnRow.add(btnHapus);
        bottom.add(btnRow, BorderLayout.CENTER);

        body.add(bottom, BorderLayout.SOUTH);
        card.add(body, BorderLayout.CENTER);

        return card;
    }

    void refreshCards() {
        buildCards();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JPanel gridPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    // End of variables declaration//GEN-END:variables
}
