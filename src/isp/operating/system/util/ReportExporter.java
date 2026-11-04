package isp.operating.system.util;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Function;

public class ReportExporter {

    /**
     * Mengekspor seluruh data laporan. Tabel di layar hanya berisi satu halaman,
     * jadi baris diambil dari list lengkap dan tabel hanya dipakai untuk nama kolomnya.
     *
     * @param table  tabel laporan, sumber nama kolom
     * @param rows   seluruh baris laporan
     * @param toRow  pengubah satu data menjadi satu baris tabel
     * @param parent panel induk untuk dialog
     */
    public static <T> void export(JTable table, List<T> rows, Function<T, Object[]> toRow, JPanel parent) {
        DefaultTableModel exportModel = new DefaultTableModel(readColumnNames(table.getModel()), 0);
        for (T row : rows) {
            exportModel.addRow(toRow.apply(row));
        }
        export(exportModel, parent);
    }

    private static Object[] readColumnNames(TableModel model) {
        Object[] columnNames = new Object[model.getColumnCount()];
        for (int i = 0; i < columnNames.length; i++) {
            columnNames[i] = model.getColumnName(i);
        }
        return columnNames;
    }

    private static void export(TableModel model, JPanel parent) {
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
            
            javax.swing.filechooser.FileFilter selectedFilter = fileChooser.getFileFilter();
            if (selectedFilter == csvFilter) {
                extension = "csv";
            } else {
                extension = "xls";
            }
            
            if (!file.getName().toLowerCase().endsWith("." + extension)) {
                file = new File(file.getParentFile(), file.getName() + "." + extension);
            }

            if (file.exists() && !confirmOverwrite(file, parent)) {
                return;
            }
            
            try {
                if (extension.equals("csv")) {
                    saveAsCSV(model, file);
                } else {
                    saveAsExcel(model, file);
                }
                JOptionPane.showMessageDialog(parent, "Data berhasil diexport ke " + extension.toUpperCase() + "!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent, "Gagal export data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static boolean confirmOverwrite(File file, JPanel parent) {
        int answer = JOptionPane.showConfirmDialog(
            parent,
            "File \"" + file.getName() + "\" sudah ada. Timpa file tersebut?",
            "Konfirmasi Export",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        return answer == JOptionPane.YES_OPTION;
    }

    private static void saveAsCSV(TableModel model, File file) throws IOException {
        try (FileWriter csv = new FileWriter(file, StandardCharsets.UTF_8)) {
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

    private static void saveAsExcel(TableModel model, File file) throws IOException {
        // Use HTML trick to create Excel-compatible .xls file
        try (FileWriter excel = new FileWriter(file, StandardCharsets.UTF_8)) {
            excel.write("<html xmlns:o=\"urn:schemas-microsoft-com:office:office\" xmlns:x=\"urn:schemas-microsoft-com:office:excel\" xmlns=\"http://www.w3.org/TR/REC-html40\">");
            excel.write("<head><meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\"><!--[if gte mso 9]><xml><x:ExcelWorkbook><x:ExcelWorksheets><x:ExcelWorksheet><x:Name>Laporan</x:Name><x:WorksheetOptions><x:DisplayGridlines/></x:WorksheetOptions></x:ExcelWorksheet></x:ExcelWorksheets></x:ExcelWorkbook></xml><![endif]--></head>");
            excel.write("<body><table border='1'>");
            
            excel.write("<tr style='background-color: #f3f4f6; font-weight: bold;'>");
            for (int i = 0; i < model.getColumnCount(); i++) {
                excel.write("<td>" + escapeHtml(model.getColumnName(i)) + "</td>");
            }
            excel.write("</tr>");
            
            for (int i = 0; i < model.getRowCount(); i++) {
                excel.write("<tr>");
                for (int j = 0; j < model.getColumnCount(); j++) {
                    String value = model.getValueAt(i, j) != null ? model.getValueAt(i, j).toString() : "";
                    excel.write("<td>" + escapeHtml(value) + "</td>");
                }
                excel.write("</tr>");
            }
            
            excel.write("</table></body></html>");
        }
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
