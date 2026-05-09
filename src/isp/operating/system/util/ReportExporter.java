package isp.operating.system.util;

import javax.swing.*;
import javax.swing.table.TableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class ReportExporter {

    public static void export(JTable table, JPanel parent) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Laporan");
        
        FileNameExtensionFilter csvFilter = new FileNameExtensionFilter("CSV Files (*.csv)", "csv");
        FileNameExtensionFilter excelFilter = new FileNameExtensionFilter("Excel Files (*.xls)", "xls");
        
        fileChooser.addChoosableFileFilter(excelFilter);
        fileChooser.addChoosableFileFilter(csvFilter);
        fileChooser.setFileFilter(excelFilter); // Default to Excel
        
        if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String extension = "";
            
            // Get selected filter
            javax.swing.filechooser.FileFilter selectedFilter = fileChooser.getFileFilter();
            if (selectedFilter == csvFilter) {
                extension = "csv";
            } else {
                extension = "xls";
            }
            
            // Ensure correct extension
            if (!file.getName().toLowerCase().endsWith("." + extension)) {
                file = new File(file.getParentFile(), file.getName() + "." + extension);
            }
            
            try {
                if (extension.equals("csv")) {
                    saveAsCSV(table, file);
                } else {
                    saveAsExcel(table, file);
                }
                JOptionPane.showMessageDialog(parent, "Data berhasil diexport ke " + extension.toUpperCase() + "!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent, "Gagal export data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static void saveAsCSV(JTable table, File file) throws IOException {
        try (FileWriter csv = new FileWriter(file)) {
            TableModel model = table.getModel();
            for (int i = 0; i < model.getColumnCount(); i++) {
                csv.write(model.getColumnName(i) + (i == model.getColumnCount() - 1 ? "" : ","));
            }
            csv.write("\n");
            for (int i = 0; i < model.getRowCount(); i++) {
                for (int j = 0; j < model.getColumnCount(); j++) {
                    String value = model.getValueAt(i, j) != null ? model.getValueAt(i, j).toString() : "";
                    value = value.replace("\"", "\"\"");
                    if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
                        value = "\"" + value + "\"";
                    }
                    csv.write(value + (j == model.getColumnCount() - 1 ? "" : ","));
                }
                csv.write("\n");
            }
        }
    }

    private static void saveAsExcel(JTable table, File file) throws IOException {
        // Use HTML trick to create Excel-compatible .xls file
        try (FileWriter excel = new FileWriter(file)) {
            TableModel model = table.getModel();
            excel.write("<html xmlns:o=\"urn:schemas-microsoft-com:office:office\" xmlns:x=\"urn:schemas-microsoft-com:office:excel\" xmlns=\"http://www.w3.org/TR/REC-html40\">");
            excel.write("<head><!--[if gte mso 9]><xml><x:ExcelWorkbook><x:ExcelWorksheets><x:ExcelWorksheet><x:Name>Laporan</x:Name><x:WorksheetOptions><x:DisplayGridlines/></x:WorksheetOptions></x:ExcelWorksheet></x:ExcelWorksheets></x:ExcelWorkbook></xml><![endif]--></head>");
            excel.write("<body><table border='1'>");
            
            // Headers
            excel.write("<tr style='background-color: #f3f4f6; font-weight: bold;'>");
            for (int i = 0; i < model.getColumnCount(); i++) {
                excel.write("<td>" + model.getColumnName(i) + "</td>");
            }
            excel.write("</tr>");
            
            // Rows
            for (int i = 0; i < model.getRowCount(); i++) {
                excel.write("<tr>");
                for (int j = 0; j < model.getColumnCount(); j++) {
                    String value = model.getValueAt(i, j) != null ? model.getValueAt(i, j).toString() : "";
                    excel.write("<td>" + value + "</td>");
                }
                excel.write("</tr>");
            }
            
            excel.write("</table></body></html>");
        }
    }
}
