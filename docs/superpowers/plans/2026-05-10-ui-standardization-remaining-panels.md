# UI Standardization Remaining Panels Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Standardize the UI of 9 remaining panels to match the project's design system using Option B (moving styles to .form and cleaning up .java).

**Architecture:** 
1. Use NetBeans `.form` (XML) to define component properties (Font, Foreground, Background, Border) using `isp.operating.system.DesignConstants` via Custom Code.
2. Adjust root layout margins and vertical gaps in `.form`.
3. Remove redundant styling code from `.java` files (constructor/myInit).

**Tech Stack:** Java Swing, NetBeans GUI Builder (.form), FlatLaf.

---

### Task 1: DashboardPanel Standardization

**Files:**
- Modify: `src/isp/operating/system/dashboard/DashboardPanel.form`
- Modify: `src/isp/operating/system/dashboard/DashboardPanel.java`

- [ ] **Step 1: Update .form with DesignConstants and Margins**
    - Set `lblTitle` Font to `DesignConstants.FONT_TITLE` and Foreground to `DesignConstants.TEXT_COLOR`.
    - Set `lblSubtitle` Font to `DesignConstants.FONT_SUBTITLE` and Foreground to `DesignConstants.TEXT_MUTED`.
    - Ensure Root Border is `EmptyBorder(24, 32, 24, 32)`.
    - Ensure Vertical Gap between `headerPanel` and cards is `24`.

- [ ] **Step 2: Clean up .java styling code**
    - Remove manual `setBackground`, `setBorder`, `setFont`, `setForeground` for `lblTitle`, `lblSubtitle`, etc. in `myInit()`.

### Task 2: GangguanPanel Standardization

**Files:**
- Modify: `src/isp/operating/system/gangguan/GangguanPanel.form`
- Modify: `src/isp/operating/system/gangguan/GangguanPanel.java`

- [ ] **Step 1: Update .form with DesignConstants and Margins**
    - Set Root Border to `EmptyBorder(24, 32, 24, 32)`.
    - Set Vertical Gap between `headerPanel` and `tableCard` to `24`.
    - Use `DesignConstants` for `lblTitle`, `lblSubtitle`, `btnAdd`, `tableCard`, `lblPageInfo`, and pagination buttons.

- [ ] **Step 2: Clean up .java styling code**
    - Remove redundant styling in `myInit()` or constructor.

### Task 3: InstalasiPanel Standardization

**Files:**
- Modify: `src/isp/operating/system/instalasi/InstalasiPanel.form`
- Modify: `src/isp/operating/system/instalasi/InstalasiPanel.java`

- [ ] **Step 1: Update .form with DesignConstants and Margins**
    - Set Root Border to `EmptyBorder(24, 32, 24, 32)`.
    - Set Vertical Gap between `headerPanel` and `tableCard` to `24`.
    - Use `DesignConstants` for standard components.

- [ ] **Step 2: Clean up .java styling code**

### Task 4: PaketInternetPanel Standardization

**Files:**
- Modify: `src/isp/operating/system/paket_internet/PaketInternetPanel.form`
- Modify: `src/isp/operating/system/paket_internet/PaketInternetPanel.java`

- [ ] **Step 1: Update .form with DesignConstants and Margins**

- [ ] **Step 2: Clean up .java styling code**

### Task 5: PenjualanPerangkatPanel Standardization

**Files:**
- Modify: `src/isp/operating/system/penjualan_perangkat/PenjualanPerangkatPanel.form`
- Modify: `src/isp/operating/system/penjualan_perangkat/PenjualanPerangkatPanel.java`

- [ ] **Step 1: Update .form with DesignConstants and Margins**

- [ ] **Step 2: Clean up .java styling code**

### Task 6: ReportDataPelangganPanel Standardization

**Files:**
- Modify: `src/isp/operating/system/report_data_pelanggan/ReportDataPelangganPanel.form`
- Modify: `src/isp/operating/system/report_data_pelanggan/ReportDataPelangganPanel.java`

- [ ] **Step 1: Update .form with DesignConstants and Margins**

- [ ] **Step 2: Clean up .java styling code**

### Task 7: ReportGangguanPanel Standardization

**Files:**
- Modify: `src/isp/operating/system/report_gangguan/ReportGangguanPanel.form`
- Modify: `src/isp/operating/system/report_gangguan/ReportGangguanPanel.java`

- [ ] **Step 1: Update .form with DesignConstants and Margins**

- [ ] **Step 2: Clean up .java styling code**

### Task 8: ReportInstalasiPanel Standardization

**Files:**
- Modify: `src/isp/operating/system/report_instalasi/ReportInstalasiPanel.form`
- Modify: `src/isp/operating/system/report_instalasi/ReportInstalasiPanel.java`

- [ ] **Step 1: Update .form with DesignConstants and Margins**

- [ ] **Step 2: Clean up .java styling code**

### Task 9: ReportInventoryPerangkatPanel Standardization

**Files:**
- Modify: `src/isp/operating/system/report_inventory_perangkat/ReportInventoryPerangkatPanel.form`
- Modify: `src/isp/operating/system/report_inventory_perangkat/ReportInventoryPerangkatPanel.java`

- [ ] **Step 1: Update .form with DesignConstants and Margins**

- [ ] **Step 2: Clean up .java styling code**
