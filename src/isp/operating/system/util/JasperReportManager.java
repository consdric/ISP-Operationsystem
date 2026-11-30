package isp.operating.system.util;

import isp.operating.system.Koneksi;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.data.JRTableModelDataSource;

import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import javax.swing.table.TableModel;

public class JasperReportManager {

    /**
     * Data KOP (kepala surat) yang sama untuk semua laporan: identitas perusahaan dan logo.
     * Panel cukup mengisi parameter khusus laporannya (JUDUL, KETERANGAN, dst).
     */
    private static void addKopParameters(Map<String, Object> parameters) {
        parameters.put("PERUSAHAAN_NAMA", ProfilPerusahaan.NAMA);
        parameters.put("PERUSAHAAN_TAGLINE", ProfilPerusahaan.TAGLINE);
        parameters.put("PERUSAHAAN_ALAMAT", ProfilPerusahaan.ALAMAT);
        parameters.put("PERUSAHAAN_KONTAK", ProfilPerusahaan.KONTAK);
        parameters.put("PERUSAHAAN_KOTA", ProfilPerusahaan.KOTA);
        parameters.put("PERUSAHAAN_LOGO", loadLogo());
    }

    private static Image loadLogo() {
        URL logoUrl = JasperReportManager.class.getResource(ProfilPerusahaan.LOGO);
        if (logoUrl == null) {
            return null; // laporan tetap bisa dicetak, hanya tanpa logo
        }
        try {
            return ImageIO.read(logoUrl);
        } catch (IOException e) {
            return null;
        }
    }

    private static String viewerTitle(Map<String, Object> parameters) {
        Object judul = parameters.get("JUDUL");
        String nama = judul == null ? "Laporan" : judul.toString();
        return nama + " - " + ProfilPerusahaan.NAMA;
    }

    /** "01/01/2026", "31/03/2026" menjadi "Periode: 01 Januari 2026 s.d. 31 Maret 2026". */
    public static String formatPeriode(String dari, String sampai) {
        return "Periode: " + formatTanggalPanjang(dari) + " s.d. " + formatTanggalPanjang(sampai);
    }

    /** "31/03/2026" menjadi "31 Maret 2026"; teks yang tidak bisa dibaca dikembalikan apa adanya. */
    public static String formatTanggalPanjang(String ddMMyyyy) {
        try {
            Date tanggal = new SimpleDateFormat("dd/MM/yyyy").parse(ddMMyyyy);
            return new SimpleDateFormat("dd MMMM yyyy", Rupiah.LOCALE_ID).format(tanggal);
        } catch (ParseException | NullPointerException e) {
            return String.valueOf(ddMMyyyy);
        }
    }

    /** Tanggal hari ini dalam format panjang, misal "30 November 2026". */
    public static String hariIni() {
        return new SimpleDateFormat("dd MMMM yyyy", Rupiah.LOCALE_ID).format(new Date());
    }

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

        // Look for the report in the package path
        String reportPath = "/isp/operating/system/reports/" + reportName + ".jrxml";
        try (InputStream reportStream = JasperReportManager.class.getResourceAsStream(reportPath)) {

            if (reportStream == null) {
                JOptionPane.showMessageDialog(null, "Template laporan tidak ditemukan: " + reportPath, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Compile the report
            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

            // Create data source from Collection
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(collection);

            // Format angka & tanggal pada laporan mengikuti Indonesia (Rp 1.250.000, "30 November 2026")
            parameters.put(JRParameter.REPORT_LOCALE, Rupiah.LOCALE_ID);
            addKopParameters(parameters);

            // Fill the report
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

            // View the report
            JasperViewer viewer = new JasperViewer(jasperPrint, false);
            viewer.setTitle(viewerTitle(parameters));
            viewer.setVisible(true);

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
