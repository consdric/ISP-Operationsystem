package isp.operating.system;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");

                UIManager.put("defaultFont",
                        new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));

                UIManager.put("Table.selectionBackground",
                        new java.awt.Color(238, 242, 255));

                UIManager.put("Table.selectionForeground",
                        new java.awt.Color(26, 27, 34));

            } catch (Exception e) {
                e.printStackTrace();
            }

            // BUKA LOGIN DULU
            new LoginFrame().setVisible(true);
        });
    }
}
