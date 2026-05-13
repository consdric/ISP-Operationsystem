# Enhanced Dashboard Design

## Objective
Transform the current static Dashboard into an actionable command center for ISP administrators. The new design focuses on operational awareness, providing alerts for low inventory and visualizing technician performance.

## UI Structure
The dashboard will be organized into three rows of cards, maintaining a consistent `[24, 32, 24, 32]` margin and `24px` vertical gaps.

### Row 1: Key Performance Indicators (Stat Cards)
- **Pelanggan Aktif**: Total customers where `is_delete = 0` and `status = 'Aktif'`.
- **Teknisi**: Total active technicians.
- **Gangguan Open**: Count of tickets with status 'Open' or 'On Process'.
- **Pendapatan Bulan Ini**: Aggregated sum from installations and device sales for the current month.

### Row 2: Operational Insights (Split 1:1)
#### Left: Low Stock Alert
- **Component**: A custom-styled list inside a `RoundedPanel`.
- **Logic**: Query `data_barang` for items with `stock < 5`.
- **Display**: Item name and remaining units (highlighted in red if < 3).

#### Right: Technician Performance (Monthly)
- **Component**: List of technicians with horizontal progress bars.
- **Logic**: Query `gangguan` and `data_teknisi`, counting 'Selesai' status grouped by technician for the current month.
- **Display**: Technician name, progress bar (relative to the top performer), and total count.

### Row 3: Recent Activity (Full Width)
- **Component**: A single `JTable` inside a `RoundedPanel` titled "Aktivitas Terbaru".
- **Logic**: A `UNION ALL` query fetching the latest 5 installations and latest 5 trouble tickets, sorted by date descending.
- **Columns**: Tipe (Icon + Text), Pelanggan, Keterangan/Paket, Waktu, Status.

## Implementation Details

### Data Access (SQL)
1. **Inventory**: `SELECT nama, stock FROM data_barang WHERE stock < 5 AND is_delete = 0 ORDER BY stock ASC`
2. **Performance**: 
   ```sql
   SELECT dt.nama, COUNT(g.id) as total 
   FROM data_teknisi dt 
   JOIN gangguan g ON dt.id = g.id_teknisi 
   WHERE g.status_gangguan = 'Selesai' 
     AND MONTH(g.tanggal_laporan) = MONTH(CURRENT_DATE)
   GROUP BY dt.id 
   ORDER BY total DESC LIMIT 3
   ```
3. **Activity**: Combined query using `UNION` between `installasi` and `gangguan`.

### Component Customization
- Use `RoundedPanel` for all containers.
- Standardize all text using `DesignConstants`.
- For progress bars in Java Swing, use `JProgressBar` with customized FlatLaf properties or custom painting.

## Success Criteria
- Admin can identify which items need reordering within 2 seconds of opening the app.
- Clear visibility into which technician is leading the monthly performance.
- Consolidated activity view reduces vertical scrolling.
- All styles strictly follow `DesignConstants`.
