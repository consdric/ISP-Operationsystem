# Analytics Dashboard & Reports Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement 1 Dashboard and 4 Report Modules focusing on analytics and summaries rather than raw data display.

**Architecture:** Use existing FlatLaf UI components (`RoundedPanel`, `CalendarDatePicker`) and standard `JTable` inside `JScrollPane`. Reports will feature Summary Cards at the top and analytical tables at the bottom, equipped with CSV export functionality. Data will be aggregated using JOINs and GROUP BY queries via `Koneksi.java`.

**Tech Stack:** Java, Swing, MySQL, FlatLaf

---

### Task 1: Implement Dashboard Analytics

**Files:**
- Modify: `src/isp/operating/system/dashboard/DashboardPanel.java`

- [ ] **Step 1: Write SQL Queries in UI logic to fetch aggregates**

```java
// Inside DashboardPanel.java, create a method loadData()
private void loadData() {
    try (java.sql.Connection conn = isp.operating.system.Koneksi.getConnection()) {
        // 1. Total Pelanggan Aktif
        try (java.sql.PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM data_pelanggan WHERE status_pelanggan = 'Aktif' AND (is_delete IS NULL OR is_delete = 0)");
             java.sql.ResultSet rs = ps.executeQuery()) {
            if (rs.next()) lblVal1.setText(String.format("%,d", rs.getInt(1)));
        }
        
        // 2. Total Gangguan Pending
        try (java.sql.PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM gangguan WHERE status_gangguan != 'Selesai' AND (is_delete IS NULL OR is_delete = 0)");
             java.sql.ResultSet rs = ps.executeQuery()) {
            if (rs.next()) lblVal2.setText(String.format("%,d", rs.getInt(1)));
        }
        
        // 3. Total Pendapatan
        long totalPendapatan = 0;
        try (java.sql.PreparedStatement ps = conn.prepareStatement("SELECT SUM(biaya_pemasangan) FROM installasi WHERE is_delete IS NULL OR is_delete = 0");
             java.sql.ResultSet rs = ps.executeQuery()) {
            if (rs.next()) totalPendapatan += rs.getLong(1);
        }
        try (java.sql.PreparedStatement ps = conn.prepareStatement("SELECT SUM(total_bayar) FROM transaksi_penjualan");
             java.sql.ResultSet rs = ps.executeQuery()) {
            if (rs.next()) totalPendapatan += rs.getLong(1);
        }
        lblVal3.setText(String.format("Rp %,d", totalPendapatan));
    } catch (Exception e) {
        e.printStackTrace();
    }
}
```

- [ ] **Step 2: Run test to verify Dashboard updates**

Run application and open Dashboard.
Expected: Card values should reflect data from database instead of static "1,284", "12", "Rp 245.5M".

- [ ] **Step 3: Commit**

```bash
git add src/isp/operating/system/dashboard/DashboardPanel.java
git commit -m "feat(dashboard): wire up summary cards to database"
```

### Task 2: Implement CSV Export Utility

**Files:**
- Create: `src/isp/operating/system/util/CSVExporter.java`

- [ ] **Step 1: Create CSV Exporter Utility**

```java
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
                JOptionPane.showMessageLabel(parent, "Data berhasil diexport ke CSV!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent, "Gagal export data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add src/isp/operating/system/util/CSVExporter.java
git commit -m "feat(util): add CSV export utility for reports"
```

### Task 3: Implement Report Data Pelanggan

**Files:**
- Modify: `src/isp/operating/system/report_data_pelanggan/ReportDataPelangganPanel.java`

- [ ] **Step 1: Redesign UI: Remove date filters, add Status filter, JTable, and Export Button**
*(Update NetBeans form logic to use `JComboBox` for status, `JTable`, and `JButton` for export. Due to `.form` file constraints, agent must manipulate the UI via code or carefully update form XML)*

```java
// Inside ReportDataPelangganPanel.java myInit()
// Replace contentLabel with Table
String[] columns = {"No", "Nama Pelanggan", "Status", "Paket Internet", "Tgl Pemasangan"};
javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(null, columns) {
    @Override public boolean isCellEditable(int row, int column) { return false; }
};
JTable table = new JTable(model);
JScrollPane sp = new JScrollPane(table);
// Setup Layout
pnlDari.setVisible(false); pnlSampai.setVisible(false); lblDari.setVisible(false); lblSampai.setVisible(false);
JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Semua", "Aktif", "Non-Aktif"});
// Add Export Button logic
JButton btnExport = new JButton("Export CSV");
btnExport.addActionListener(e -> isp.operating.system.util.CSVExporter.exportToCSV(table, this));
```

- [ ] **Step 2: Write Data Loading Logic with JOIN**

```java
private void loadData(String statusFilter) {
    model.setRowCount(0);
    String sql = "SELECT dp.nama_pelanggan, dp.status_pelanggan, pi.nama AS paket_internet, " +
                 "DATE_FORMAT(ins.tanggal_pemasangan, '%d/%m/%Y') AS tgl_pasang " +
                 "FROM data_pelanggan dp " +
                 "LEFT JOIN installasi ins ON dp.id = ins.id_pelanggan " +
                 "LEFT JOIN data_paket_internet pi ON ins.id_paket = pi.id " +
                 "WHERE (dp.is_delete IS NULL OR dp.is_delete = 0) ";
    if (!"Semua".equals(statusFilter)) {
        sql += " AND dp.status_pelanggan = '" + statusFilter + "'";
    }
    
    try (java.sql.Connection conn = isp.operating.system.Koneksi.getConnection();
         java.sql.PreparedStatement ps = conn.prepareStatement(sql);
         java.sql.ResultSet rs = ps.executeQuery()) {
        int i = 1;
        while (rs.next()) {
            model.addRow(new Object[]{i++, rs.getString("nama_pelanggan"), rs.getString("status_pelanggan"), rs.getString("paket_internet"), rs.getString("tgl_pasang")});
        }
    } catch (Exception e) { e.printStackTrace(); }
}
```

- [ ] **Step 3: Commit**

```bash
git add src/isp/operating/system/report_data_pelanggan/ReportDataPelangganPanel.java src/isp/operating/system/report_data_pelanggan/ReportDataPelangganPanel.form
git commit -m "feat(report): implement pelanggan analytical report with export"
```

### Task 4: Implement Report Gangguan

**Files:**
- Modify: `src/isp/operating/system/report_gangguan/ReportGangguanPanel.java`

- [ ] **Step 1: Set up Table and summary cards**

- Create Table: `No`, `Teknisi`, `Total Laporan`, `Selesai`, `Pending`.
- Load summary logic (Count total laporan where `tanggal_laporan` between dates).

- [ ] **Step 2: Write Analytical SQL Query**

```java
private void loadData(String dari, String sampai) {
    model.setRowCount(0);
    String sql = "SELECT dt.nama AS teknisi, COUNT(g.id) AS total_laporan, " +
                 "SUM(CASE WHEN g.status_gangguan = 'Selesai' THEN 1 ELSE 0 END) AS selesai, " +
                 "SUM(CASE WHEN g.status_gangguan != 'Selesai' THEN 1 ELSE 0 END) AS pending " +
                 "FROM data_teknisi dt " +
                 "LEFT JOIN gangguan g ON dt.id = g.id_teknisi " +
                 "WHERE g.tanggal_laporan BETWEEN STR_TO_DATE(?, '%d/%m/%Y') AND STR_TO_DATE(?, '%d/%m/%Y') " +
                 "GROUP BY dt.id, dt.nama";
    // execute and populate table
}
```

- [ ] **Step 3: Commit**

```bash
git add src/isp/operating/system/report_gangguan/ReportGangguanPanel.java src/isp/operating/system/report_gangguan/ReportGangguanPanel.form
git commit -m "feat(report): implement gangguan analytical report"
```

### Task 5: Implement Report Instalasi

**Files:**
- Modify: `src/isp/operating/system/report_instalasi/ReportInstalasiPanel.java`

- [ ] **Step 1: Set up Table and summary labels**

- Create Table: `No`, `Nama Paket`, `Jumlah Instalasi`, `Total Pendapatan`.

- [ ] **Step 2: Write Analytical SQL Query**

```java
private void loadData(String dari, String sampai) {
    model.setRowCount(0);
    String sql = "SELECT pi.nama AS paket, COUNT(ins.id) AS jumlah, SUM(ins.biaya_pemasangan) AS total_pendapatan " +
                 "FROM data_paket_internet pi " +
                 "LEFT JOIN installasi ins ON pi.id = ins.id_paket " +
                 "WHERE ins.tanggal_pemasangan BETWEEN STR_TO_DATE(?, '%d/%m/%Y') AND STR_TO_DATE(?, '%d/%m/%Y') " +
                 "GROUP BY pi.id, pi.nama";
    // execute and populate table
}
```

- [ ] **Step 3: Commit**

```bash
git add src/isp/operating/system/report_instalasi/ReportInstalasiPanel.java src/isp/operating/system/report_instalasi/ReportInstalasiPanel.form
git commit -m "feat(report): implement instalasi revenue report"
```

### Task 6: Implement Report Inventory Perangkat

**Files:**
- Modify: `src/isp/operating/system/report_inventory_perangkat/ReportInventoryPerangkatPanel.java`

- [ ] **Step 1: Redesign UI (Remove date filters, add export)**

- Create Table: `No`, `Nama Barang`, `Jenis`, `Merk`, `Sisa Stok`, `Total Terjual`, `Estimasi Nilai Aset`.

- [ ] **Step 2: Write Analytical SQL Query**

```java
private void loadData() {
    model.setRowCount(0);
    String sql = "SELECT db.nama, db.jenis, db.merk, db.stock, db.harga, " +
                 "COALESCE(SUM(dtp.jumlah), 0) AS total_terjual " +
                 "FROM data_barang db " +
                 "LEFT JOIN detail_transaksi_penjualan dtp ON db.id = dtp.id_barang " +
                 "GROUP BY db.id, db.nama, db.jenis, db.merk, db.stock, db.harga";
    
    // Calculate Aset: rs.getInt("stock") * rs.getLong("harga");
    // populate table
}
```

- [ ] **Step 3: Commit**

```bash
git add src/isp/operating/system/report_inventory_perangkat/ReportInventoryPerangkatPanel.java src/isp/operating/system/report_inventory_perangkat/ReportInventoryPerangkatPanel.form
git commit -m "feat(report): implement inventory stock and asset report"
```
