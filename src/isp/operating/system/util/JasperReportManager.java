package isp.operating.system.util;

import isp.operating.system.Koneksi;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.data.JRTableModelDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.util.Collection;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.TableModel;

public class JasperReportManager {

    /**
     * Shows a report using a Collection of Beans as data source.
     * 
     * @param reportName The name of the report file (without .jrxml/.jasper extension)
     * @param parameters Map of parameters to pass to the report
     * @param collection The Collection containing the bean data
     */
    public static void showReportWithCollection(String reportName, Map<String, Object> parameters, Collection<?> collection) {
        if (collection == null || collection.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Tidak ada data untuk dicetak.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            // Look for the report in the package path
            String reportPath = "/isp/operating/system/reports/" + reportName + ".jrxml";
            InputStream reportStream = JasperReportManager.class.getResourceAsStream(reportPath);
            
            if (reportStream == null) {
                JOptionPane.showMessageDialog(null, "Template laporan tidak ditemukan: " + reportPath, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Compile the report
            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
            
            // Create data source from Collection
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(collection);

            // Format angka pada laporan mengikuti Indonesia (Rp 1.250.000)
            parameters.put(JRParameter.REPORT_LOCALE, Rupiah.LOCALE_ID);
            
            // Fill the report
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
            
            // View the report
            JasperViewer.viewReport(jasperPrint, false);
            
        } catch (JRException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal menampilkan laporan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Terjadi kesalahan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Shows a report using a TableModel as data source.
     * 
     * @param reportName The name of the report file (without .jrxml/.jasper extension)
     * @param parameters Map of parameters to pass to the report
     * @param tableModel The TableModel containing the data
     */
    public static void showReportWithDataSource(String reportName, Map<String, Object> parameters, TableModel tableModel) {
        try {
            // Look for the report in the package path
            String reportPath = "/isp/operating/system/reports/" + reportName + ".jrxml";
            InputStream reportStream = JasperReportManager.class.getResourceAsStream(reportPath);
            
            if (reportStream == null) {
                JOptionPane.showMessageDialog(null, "Template laporan tidak ditemukan: " + reportPath, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Compile the report
            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
            
            // Create data source from TableModel
            JRTableModelDataSource dataSource = new JRTableModelDataSource(tableModel);
            
            // Fill the report
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
            
            // View the report
            JasperViewer.viewReport(jasperPrint, false);
            
        } catch (JRException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal menampilkan laporan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Terjadi kesalahan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Shows a report in the JasperViewer using SQL connection.
     * 
     * @param reportName The name of the report file (without .jrxml/.jasper extension)
     * @param parameters Map of parameters to pass to the report
     */
    public static void showReport(String reportName, Map<String, Object> parameters) {
        try {
            Connection conn = Koneksi.getConnection();
            
            // Look for the report in the package path
            String reportPath = "/isp/operating/system/reports/" + reportName + ".jrxml";
            InputStream reportStream = JasperReportManager.class.getResourceAsStream(reportPath);
            
            if (reportStream == null) {
                JOptionPane.showMessageDialog(null, "Template laporan tidak ditemukan: " + reportPath, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Compile the report
            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
            
            // Fill the report
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, conn);
            
            // View the report
            JasperViewer.viewReport(jasperPrint, false);
            
        } catch (JRException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal menampilkan laporan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Terjadi kesalahan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
