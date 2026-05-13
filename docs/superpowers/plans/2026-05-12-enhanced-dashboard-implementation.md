# Enhanced Dashboard Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Transform the Dashboard into an actionable command center with low stock alerts and technician performance visualization.

**Architecture:** Refactor the existing `DashboardPanel` into a 3-row grid layout. Rows 1 and 2 will use `RoundedPanel` for stats and insights, while Row 3 will contain a consolidated activity table.

**Tech Stack:** Java 25, Swing, FlatLaf, MySQL.

---

### Task 1: Data Logic Enhancement

**Files:**
- Modify: `src/isp/operating/system/dashboard/DashboardPanel.java`

- [ ] **Step 1: Add helper methods for new data queries**

```java
    private void loadLowStock() {
        // Implementation: Query data_barang where stock < 5
    }

    private void loadTechPerformance() {
        // Implementation: Query technician completions for current month
    }

    private void loadRecentActivity() {
        // Implementation: UNION ALL query for installations and trouble tickets
    }
```

- [ ] **Step 2: Update loadStats for more accuracy**

```java
    // Ensure monthly revenue logic uses BETWEEN for the current month
```

- [ ] **Step 3: Commit**

```bash
git add src/isp/operating/system/dashboard/DashboardPanel.java
git commit -m "feat(dashboard): add data loading logic for insights and activity"
```

### Task 2: UI Layout Transformation (.form)

**Files:**
- Modify: `src/isp/operating/system/dashboard/DashboardPanel.form`

- [ ] **Step 1: Update GroupLayout for 3 rows**
- Row 1: Existing 4 stat cards.
- Row 2: Two new panels (`pnlLowStock`, `pnlTechPerformance`) in a 1:1 split.
- Row 3: Single large card (`cardActivity`) containing the consolidated table.

- [ ] **Step 2: Add new components to the form XML**
- Add `pnlLowStock` (RoundedPanel).
- Add `pnlTechPerformance` (RoundedPanel).
- Add `tableActivity` (JTable) inside `cardActivity`.

- [ ] **Step 3: Commit**

```bash
git add src/isp/operating/system/dashboard/DashboardPanel.form
git commit -m "style(dashboard): refactor form layout to 3-row actionable grid"
```

### Task 3: Insights Components Implementation

**Files:**
- Modify: `src/isp/operating/system/dashboard/DashboardPanel.java`

- [ ] **Step 1: Implement custom rendering for Inventory list**
- Use `JLabel`s or a simple list to show item name and "Sisa X unit".

- [ ] **Step 2: Implement technician progress bars**
- Use `JProgressBar` inside the performance panel.
- Style with `DesignConstants.PRIMARY_BLUE`.

- [ ] **Step 3: Commit**

```bash
git commit -m "feat(dashboard): implement inventory and performance visual components"
```

### Task 4: Consolidated Activity Table

**Files:**
- Modify: `src/isp/operating/system/dashboard/DashboardPanel.java`

- [ ] **Step 1: Define table model and renderers**
- Columns: Tipe, Pelanggan, Keterangan, Waktu, Status.
- Add icons for "🏠 Instalasi" and "🛠️ Gangguan".

- [ ] **Step 2: Populate with UNION query data**

- [ ] **Step 3: Commit**

```bash
git commit -m "feat(dashboard): implement consolidated recent activity table"
```

### Task 5: Final Sync and Cleanup

**Files:**
- Modify: `src/isp/operating/system/dashboard/DashboardPanel.java`
- Modify: `src/isp/operating/system/dashboard/DashboardPanel.form`

- [ ] **Step 1: Sync initComponents()**
- Ensure all fonts and colors use `DesignConstants`.

- [ ] **Step 2: Remove old table logic (modelInstalasi, modelGangguan)**

- [ ] **Step 3: Final build check**

Run: `ant compile`
Expected: SUCCESS

- [ ] **Step 4: Commit**

```bash
git commit -m "chore(dashboard): final sync and cleanup of redundant UI code"
```
