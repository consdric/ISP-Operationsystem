# ISP Operating System

Management system for Internet Service Provider (ISP) business operations.

## Project Overview

- **Type:** Java Desktop Application (Swing)
- **Architecture:** Fat client with direct database connectivity.
- **Key Modules:**
  - Dashboard (Analytics & Summary)
  - Data Pelanggan (Customer Management)
  - Data Teknisi (Technician Management)
  - Data Inventory Perangkat (Equipment Inventory)
  - Gangguan (Trouble Tickets)
  - Instalasi (Installation Management)
  - Penjualan Perangkat (Equipment Sales)
  - Reports (Analytical Reports for all modules)

## Tech Stack

- **Language:** Java 25
- **UI Framework:** Java Swing with [FlatLaf](https://www.formdev.com/flatlaf/) (FlatLightLaf).
- **Database:** MySQL (local instance `isp_db`).
- **Build System:** Apache Ant (NetBeans project structure).
- **Libraries:**
  - `flatlaf-3.4.1.jar`: Modern UI look and feel.
  - `mysql-connector-j-9.6.0.jar`: Database driver.

## Building and Running

Commands are based on the Ant build script:

- **Clean and Build:** `ant clean jar`
- **Run Application:** `ant run`
- **Compile Only:** `ant compile`
- **Clean Only:** `ant clean`

## Development Conventions

### UI & Styling
- **NetBeans GUI Builder:** Most UI panels use `.form` files. Use NetBeans or careful XML editing for layout changes.
- **Design Constants:** Always use `isp.operating.system.DesignConstants` for colors and fonts to maintain visual consistency.
- **Custom Components:** Use `RoundedPanel` for card-like UI elements.
- **Table Rendering:** Use custom renderers found in panel classes (e.g., `StatusBadgeRenderer`, `MonoRenderer`) for consistent table aesthetics.

### Data Access
- **Connection:** Use `isp.operating.system.Koneksi.getConnection()` to get a database connection.
- **SQL Logic:** Currently, SQL queries are often embedded within UI panel logic (e.g., `loadData()` methods). Maintain this pattern unless a refactor to a DAO/Repository pattern is requested.
- **Soft Delete:** Use `is_delete = 0` or `is_delete IS NULL` in queries to respect soft-deleted records.

### Reports & Export
- **Export:** Use `isp.operating.system.util.ReportExporter` to export full report data to CSV or Excel.
- **Analytics:** Reports should focus on aggregated data (JOINs, GROUP BY) rather than simple raw data listings.

## Database Configuration

Read by `src/isp/operating/system/Koneksi.java` from `db.properties` in the project root (not in git, see `db.properties.example`). Defaults when the file is absent:
- **URL:** `jdbc:mysql://localhost:3306/isp_db`
- **User:** `root`
- **Password:** empty
