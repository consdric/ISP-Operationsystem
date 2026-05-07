package isp.operating.system;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class Sidebar extends javax.swing.JPanel {
    private final Map<String, JPanel> buttons = new HashMap<>();
    private Consumer<String> onNavigate;
    private String active = "";

    public Sidebar() {
        initComponents();
        myInit();
    }

    public Sidebar(Consumer<String> onNavigate) {
        this();
        this.onNavigate = onNavigate;
    }

    public void setOnNavigate(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
    }

    private void myInit() {
        setBorder(new EmptyBorder(24, 0, 24, 0));
        brandLabel.setText("<html>ISP<br/>Operating System</html>");
        brandPanel.setBorder(BorderFactory.createEmptyBorder(32, 24, 24, 24));
    }

    public void addSpacer() {
        mainContainer.add(Box.createRigidArea(new Dimension(0, 16)));
    }

    public void addGroup(String title) {
        JLabel label = new JLabel(title.toUpperCase());
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(new Color(255, 255, 255, 150));

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(DesignConstants.PRIMARY_BLUE);
        panel.setBorder(new EmptyBorder(8, 24, 4, 24));
        panel.setMaximumSize(new Dimension(280, 32));
        panel.add(label);
        mainContainer.add(panel);
    }

    public void addItem(String icon, String title) {
        JPanel btn = new JPanel(new BorderLayout());
        btn.setBackground(DesignConstants.PRIMARY_BLUE);
        btn.setMaximumSize(new Dimension(280, 40));
        btn.setBorder(new EmptyBorder(10, 24, 10, 24));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        wrapper.setOpaque(false);

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 16));
        iconLbl.setForeground(DesignConstants.SIDEBAR_TEXT_COLOR);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(DesignConstants.FONT_BODY);
        titleLbl.setForeground(DesignConstants.SIDEBAR_TEXT_COLOR);

        wrapper.add(iconLbl);
        wrapper.add(titleLbl);
        btn.add(wrapper, BorderLayout.WEST);

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { if (!active.equals(title)) btn.setBackground(DesignConstants.HOVER_COLOR); }
            @Override public void mouseExited(MouseEvent e) { if (!active.equals(title)) btn.setBackground(DesignConstants.PRIMARY_BLUE); }
            @Override public void mouseClicked(MouseEvent e) { 
                setActive(title); 
                if (onNavigate != null) onNavigate.accept(title); 
            }
        });

        buttons.put(title, btn);
        mainContainer.add(btn);
    }

    public void setActive(String title) {
        if (buttons.containsKey(active)) buttons.get(active).setBackground(DesignConstants.PRIMARY_BLUE);
        active = title;
        if (buttons.containsKey(title)) buttons.get(title).setBackground(DesignConstants.ACTIVE_COLOR);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        brandPanel = new javax.swing.JPanel();
        brandLabel = new javax.swing.JLabel();
        mainContainer = new javax.swing.JPanel();

        setBackground(DesignConstants.PRIMARY_BLUE);
        setPreferredSize(new java.awt.Dimension(280, 800));

        brandPanel.setBackground(DesignConstants.PRIMARY_BLUE);
        brandPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 32, 24));
        brandPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        brandLabel.setFont(DesignConstants.FONT_BRAND);
        brandLabel.setForeground(DesignConstants.SIDEBAR_TEXT_COLOR);
        brandLabel.setText("ISP Operating System");
        brandPanel.add(brandLabel);

        mainContainer.setBackground(DesignConstants.PRIMARY_BLUE);
        mainContainer.setLayout(new javax.swing.BoxLayout(mainContainer, javax.swing.BoxLayout.Y_AXIS));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(brandPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
            .addComponent(mainContainer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(brandPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(mainContainer, javax.swing.GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel brandLabel;
    private javax.swing.JPanel brandPanel;
    private javax.swing.JPanel mainContainer;
    // End of variables declaration//GEN-END:variables
}
