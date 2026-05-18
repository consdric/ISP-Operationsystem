package isp.operating.system;

import isp.operating.system.login.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                UIManager.put("defaultFont",
                        new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));

                UIManager.put("Table.selectionBackground",
                        new java.awt.Color(238, 242, 255));

                UIManager.put("Table.selectionForeground",
                        new java.awt.Color(26, 27, 34));

            } catch (Exception e) {
                e.printStackTrace();
            }

            new LoginFrame().setVisible(true);
        });
    }
}
