package isp.operating.system.util;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class CSVExporter {
    public static void exportToCSV(JTable table, JPanel parent) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan sebagai CSV");
        if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getParentFile(), file.getName() + ".csv");
            }
            try (FileWriter excel = new FileWriter(file)) {
                TableModel model = table.getModel();
                for (int i = 0; i < model.getColumnCount(); i++) {
                    excel.write(model.getColumnName(i) + (i == model.getColumnCount() - 1 ? "" : ","));
                }
                excel.write("\n");
                for (int i = 0; i < model.getRowCount(); i++) {
                    for (int j = 0; j < model.getColumnCount(); j++) {
                        String value = model.getValueAt(i, j) != null ? model.getValueAt(i, j).toString() : "";
                        // Handle commas and quotes in CSV
                        value = value.replace("\"", "\"\"");
                        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
                            value = "\"" + value + "\"";
                        }
                        excel.write(value + (j == model.getColumnCount() - 1 ? "" : ","));
                    }
                    excel.write("\n");
                }
                JOptionPane.showMessageDialog(parent, "Data berhasil diexport ke CSV!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent, "Gagal export data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
