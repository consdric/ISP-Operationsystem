# ISP Operating System

Aplikasi desktop Java Swing untuk manajemen operasional **Internet Service Provider** (ISP).
Dibangun dengan **NetBeans IDE** dan **GUI Builder**, menggunakan database **MySQL**.

---

## Daftar Isi

- [Cara Menjalankan](#cara-menjalankan)
- [Struktur Folder](#struktur-folder)
- [Arsitektur Aplikasi](#arsitektur-aplikasi)
- [Penjelasan Tiap File](#penjelasan-tiap-file)
  - [Root Package](#1-root-package-ispsystem)
  - [Login](#2-login)
  - [Dashboard](#3-dashboard)
  - [Data Pelanggan](#4-data-pelanggan)
  - [Data Teknisi](#5-data-teknisi)
  - [Data Inventory Perangkat](#6-data-inventory-perangkat)
  - [Paket Internet](#7-paket-internet)
  - [Instalasi](#8-instalasi)
  - [Gangguan](#9-gangguan)
  - [Penjualan Perangkat](#10-penjualan-perangkat)
  - [Report / Laporan](#11-report-laporan)
  - [Utilities](#12-utilities)
- [Pola Desain (Design Pattern)](#pola-desain-design-pattern)
- [Tips Belajar untuk Mahasiswa](#tips-belajar-untuk-mahasiswa)

---

## Cara Menjalankan

### Prasyarat
1. **NetBeans IDE** dengan JDK 25
2. **MySQL Server** (XAMPP / Laragon / standalone)
3. Jalankan `seed_dummy_data.sql`. Database `isp_db` dan semua tabelnya dibuat otomatis
   bila belum ada, lalu diisi data contoh. Script ini menghapus data lama, kecuali tabel `users`.
   Akun login default **admin / 12345** dibuat bila belum ada.
4. Punya database lama yang ingin datanya dipertahankan? Jika status gangguan masih
   `Open / On Process / Resolved / Closed`, jalankan `migrasi_status_gangguan.sql`
   (tidak menghapus data) supaya cocok dengan status aplikasi `Proses / Selesai`.

### Langkah
1. Buka NetBeans → `File → Open Project` → pilih folder project ini
2. Salin `db.properties.example` menjadi `db.properties`, lalu sesuaikan dengan MySQL di komputer masing-masing.
   File ini tidak ikut git, jadi password tiap anggota tim tidak saling menimpa.
3. Klik kanan project → `Clean and Build`
4. Klik kanan project → `Run`

---

## Struktur Folder

```
src/isp/operating/system/
│
├── Main.java                     # Entry point aplikasi
├── MainFrame.java / .form        # Frame utama dengan sidebar + content panel
├── LoginFrame.java / .form       # Halaman login
│
├── DesignConstants.java          # Konstanta warna, font, ukuran
├── Koneksi.java                  # Koneksi ke database MySQL
├── RefreshablePanel.java         # Interface untuk refresh data tiap panel
├── RoundedPanel.java             # Custom JPanel dengan sudut membulat
├── CalendarDatePicker.java/.form # Custom komponen date picker
│
├── dashboard/                    # Dashboard (ringkasan data bisnis)
├── data_pelanggan/               # CRUD data pelanggan
├── data_teknisi/                 # CRUD data teknisi
├── data_inventory_perangkat/     # CRUD inventory perangkat
├── paket_internet/               # CRUD paket internet
├── instalasi/                    # CRUD instalasi
├── gangguan/                     # CRUD laporan gangguan
├── penjualan_perangkat/          # CRUD penjualan perangkat
│
├── report_data_pelanggan/        # Laporan data pelanggan
├── report_gangguan/              # Laporan gangguan per teknisi
├── report_instalasi/             # Laporan instalasi & pendapatan
├── report_inventory_perangkat/   # Laporan inventory & nilai aset
│
└── util/                         # Utility / helper classes
```

---

## Arsitektur Aplikasi

Aplikasi ini menggunakan arsitektur **Model-View sederhana** (tanpa Controller terpisah):

```
┌─────────────────────────────────────────────┐
│  MainFrame (JFrame)                         │
│  ┌──────────┐  ┌──────────────────────────┐ │
│  │ Sidebar  │  │  Content Panel           │ │
│  │ (menu)   │  │  (CardLayout)            │ │
│  │          │  │                          │ │
│  │ ◾Dashboard│  │  ┌────────────────────┐ │ │
│  │ ◾Pelanggan│  │  │ DashboardPanel     │ │ │
│  │ ◾Paket   │  │  │ DataPelangganPanel │ │ │
│  │ ◾...     │  │  │ ...                │ │ │
│  └──────────┘  │  └────────────────────┘ │ │
│                └──────────────────────────┘ │
└─────────────────────────────────────────────┘
```

**Navigasi:** Sidebar menggunakan `CardLayout` untuk mengganti panel tanpa membuka jendela baru.

**Pola tiap modul data:**
```
Panel (JPanel)  →  menampilkan tabel + tombol Tambah / Hapus
  └─ TableStyler  →  styling tabel (warna, font, kolom aksi)
  └─ Repository   →  query SQL ke database  
  └─ Form (JDialog) → form popup untuk Tambah / Ubah data
  └─ Model/Entity (POJO) → representasi 1 baris data
```

**GUI:** Semua layout dibuat di **NetBeans GUI Builder** (`.form` file).
**Java code** hanya berisi: event handler, database query, validasi, navigasi.

---

## Penjelasan Tiap File

### 1. Root Package (`isp.operating.system`)

#### `Main.java`
Entry point aplikasi. Fungsi `main()` menjalankan `LoginFrame` di Event Dispatch Thread (EDT).
```java
java.awt.EventQueue.invokeLater(() -> new LoginFrame().setVisible(true));
```

#### `MainFrame.java` + `MainFrame.form`
Frame utama aplikasi setelah login berhasil.
- **Sidebar kiri:** menu navigasi (Dashboard, Pelanggan, Paket Internet, dll.)
- **Content panel kanan:** menggunakan `CardLayout` untuk menampilkan 12 panel
- Method `showPage()` mengganti panel yang tampil
- Method `refreshPage()` memanggil `refreshPage()` pada panel yang aktif (via interface `RefreshablePanel`)
- Tombol **Logout** di pojok kanan atas: minta konfirmasi, menutup frame utama beserta jendela
  preview laporan yang masih terbuka, lalu kembali ke `LoginFrame`

#### `DesignConstants.java`
Menyimpan semua konstanta desain dalam satu tempat:
- **Warna:** `PRIMARY_BLUE`, `SURFACE_COLOR`, `TEXT_COLOR`, `DANGER_COLOR`, dll.
- **Font:** `FONT_TITLE`, `FONT_BODY`, `FONT_BUTTON`, dll.
- Tujuan: kalau mau ganti warna tema, cukup ubah satu file ini.

#### `Koneksi.java`
Mengelola koneksi ke database MySQL.
- Method `getConnection()` mengembalikan `java.sql.Connection`
- Konfigurasi dibaca dari `db.properties` (`db.url`, `db.user`, `db.password`) di folder project
- Dipanggil oleh semua Repository class

#### `RefreshablePanel.java`
Interface dengan satu method: `void refreshPage()`.
Semua panel yang implement interface ini bisa di-refresh oleh `MainFrame` saat pengguna pindah menu.

#### `RoundedPanel.java`
Custom `JPanel` dengan sudut membulat (rounded corner).
- Constructor menerima `radius` (sudut) dan `bgColor` (warna background)
- Method `paintComponent()` menggambar panel dengan efek rounded
- Dipakai di semua card/panel putih yang tampilannya membulat

#### `CalendarDatePicker.java` + `CalendarDatePicker.form`
Custom komponen date picker (pemilih tanggal ala kalender).
- Komponen utama: text field + tombol kalender (dari `.form`)
- Popup kalender dibangun dinamis (hari/tanggal berubah tiap bulan)
- Digunakan di Form Gangguan, Form Instalasi, Form Penjualan

---

### 2. Login

#### `login/LoginFrame.java` + `login/LoginFrame.form`
Halaman login. Layout split kiri-kanan:
- **Kiri:** brand image (logo ISP)
- **Kanan:** form login (username, password, tombol Masuk)

Method `login()`:
1. Validasi input tidak kosong
2. Query `SELECT password FROM users WHERE username=?`, lalu password dicocokkan di Java
   (case-sensitive; collation MySQL tidak membedakan huruf besar/kecil)
3. Jika cocok → buka `MainFrame`, tutup login
4. Jika salah → tampilkan error

Asset gambar: `Login.png`, `LoginFull.png`, `LoginSmall.png`

---

### 3. Dashboard

#### `dashboard/DashboardPanel.java` + `dashboard/DashboardPanel.form`
Halaman utama setelah login. Menampilkan ringkasan bisnis:
- **4 kartu statistik:** Pelanggan Aktif, Teknisi, Gangguan Proses, Pendapatan Bulan Ini
- **Stok Menipis:** daftar perangkat dengan stok < 5 (dibangun dinamis)
- **Performa Teknisi:** progress bar jumlah task tiap teknisi (dibangun dinamis)
- **Aktivitas Terbaru:** tabel instalasi & gangguan terkini

#### `dashboard/DashboardRepository.java`
Query SQL untuk dashboard:
- `countPelangganAktif()` — hitung pelanggan status Aktif
- `countTeknisi()` — hitung total teknisi
- `countGangguanOpen()` — hitung gangguan berstatus Proses
- `revenueBulanIni()` — total pendapatan instalasi + penjualan bulan ini
- `findLowStock()` — daftar barang stok < 5
- `findTechPerformance()` — jumlah task per teknisi
- `findRecentActivity()` — 20 aktivitas terbaru

#### `dashboard/DashboardModel.java`
POJO (Plain Old Java Object) untuk data statistik dashboard.
Atribut: `pelangganAktif`, `totalTeknisi`, `gangguanOpen`, `pendapatanBulanIni`.

---

### 4. Data Pelanggan

#### `data_pelanggan/Pelanggan.java`
Model/Entity untuk data pelanggan.
Atribut: `id`, `nama`, `email`, `noTelepon`, `alamat`, `status`.

#### `data_pelanggan/PelangganRepository.java`
Akses database untuk tabel `data_pelanggan`:
- `findAll()` — ambil semua pelanggan (filter soft-delete)
- `search(keyword)` — cari pelanggan berdasarkan nama/email/telepon/alamat
- `insert(Pelanggan)` — tambah pelanggan baru
- `update(Pelanggan)` — ubah data pelanggan
- `softDelete(id)` — hapus lunak (set `is_delete = 1`)

#### `data_pelanggan/DataPelangganPanel.java` + `.form`
Panel daftar pelanggan (tabel + pagination):
- Tabel 7 kolom: No, Nama, Email, No Telepon, Alamat, Status, Aksi
- Pagination 15 baris per halaman
- Search field di header
- Tombol "Tambah Pelanggan" → buka FormPelanggan

#### `data_pelanggan/FormPelanggan.java` + `.form`
Form dialog untuk Tambah / Ubah pelanggan.
- Input: Nama, Email, No Telepon, Alamat, Status (dropdown: Aktif/Nonaktif)
- Validasi: Nama tidak boleh kosong
- Tombol: Simpan / Batal

#### `data_pelanggan/PelangganTableStyler.java`
Styling khusus untuk tabel pelanggan:
- Renderer untuk kolom Status (badge warna: Aktif=hijau, Nonaktif=abu-abu, Isolir=merah)
- Kolom Aksi (Edit/Hapus) menggunakan `TableStyleSupport`

---

### 5. Data Teknisi

#### `data_teknisi/Teknisi.java`
Model/Entity: `id`, `nama`, `nomorTelepon`, `alamat`, `email`.

#### `data_teknisi/TeknisiRepository.java`
CRUD untuk tabel `data_teknisi`.
Pattern sama dengan PelangganRepository.

#### `data_teknisi/DataTeknisiPanel.java` + `.form`
Panel daftar teknisi.
Pattern sama dengan DataPelangganPanel.

#### `data_teknisi/FormTeknisi.java` + `.form`
Form Tambah/Ubah teknisi.
Input: Nama, No Telepon, Alamat, Email.

#### `data_teknisi/TeknisiTableStyler.java`
Styling tabel teknisi: kolom No center, Nama bold, Telepon monospace.

---

### 6. Data Inventory Perangkat

#### `data_inventory_perangkat/InventoryPerangkat.java`
Model/Entity: `id`, `nama`, `jenis`, `merk`, `stock`, `harga`.

#### `data_inventory_perangkat/InventoryPerangkatRepository.java`
CRUD untuk tabel `data_barang`.

#### `data_inventory_perangkat/DataInventoryPerangkatPanel.java` + `.form`
Panel daftar inventory perangkat.

#### `data_inventory_perangkat/FormInventoryPerangkat.java` + `.form`
Form Tambah/Ubah perangkat.
Input: Nama, Jenis (dropdown), Merk, Stok, Harga.

#### `data_inventory_perangkat/InventoryPerangkatTableStyler.java`
Styling tabel inventory: kolom Harga format Rupiah monospace.

---

### 7. Paket Internet

#### `paket_internet/PaketInternet.java`
Model/Entity: `id`, `nama`, `kecepatan`, `harga`, `deskripsi`.

#### `paket_internet/PaketInternetRepository.java`
CRUD untuk tabel `paket_internet`.

#### `paket_internet/PaketInternetPanel.java` + `.form`
Panel daftar paket internet.
- Berbeda dengan modul lain: menggunakan **card layout** (bukan tabel)
- Setiap paket ditampilkan sebagai kartu (`PaketInternetCardPanel`)

#### `paket_internet/PaketInternetCardPanel.java` + `.form`
Komponen kartu untuk satu paket internet.
Menampilkan: nama paket, badge tier, kecepatan, harga, deskripsi.

#### `paket_internet/FormPaketInternet.java` + `.form`
Form Tambah/Ubah paket.
Input: Nama Paket, Kecepatan (Mbps), Harga Bulanan, Deskripsi.

---

### 8. Instalasi

#### `instalasi/Instalasi.java`
Model/Entity: `id`, `idPelanggan`, `namaPelanggan`, `idPaket`, `namaPaket`,
`idTeknisi`, `namaTeknisi`, `tanggalPemasangan`, `biayaPemasangan`, `keterangan`.

#### `instalasi/InstalasiRepository.java`
CRUD + query khusus untuk tabel `installasi`:
- `findAll()` / `search()` dengan JOIN ke pelanggan, paket, teknisi
- `findPelangganOptions()` — dropdown pilihan pelanggan
- `findPaketOptions()` — dropdown pilihan paket
- `findTeknisiOptions()` — dropdown pilihan teknisi
- Inner class `ComboItem` untuk data dropdown

#### `instalasi/InstalasiPanel.java` + `.form`
Panel daftar instalasi.

#### `instalasi/FormInstalasi.java` + `.form`
Form Tambah/Ubah instalasi.
Input: Pelanggan (dropdown), Paket (dropdown), Teknisi (dropdown),
Tanggal Pemasangan (CalendarDatePicker), Biaya, Keterangan.
Validasi: semua field wajib diisi.

#### `instalasi/InstalasiTableStyler.java`
Styling tabel instalasi: kolom Biaya format Rupiah dengan `DecimalFormat`.

---

### 9. Gangguan

#### `gangguan/Gangguan.java`
Model/Entity: `id`, `idPelanggan`, `namaPelanggan`, `idTeknisi`, `namaTeknisi`,
`tanggalLaporan`, `keterangan`, `statusGangguan`.

#### `gangguan/GangguanRepository.java`
CRUD + query khusus:
- `findAll()` / `search()` dengan JOIN
- `findPelangganOptions()` / `findTeknisiOptions()`
- Inner class `ComboItem`

#### `gangguan/GangguanPanel.java` + `.form`
Panel daftar gangguan.

#### `gangguan/FormGangguan.java` + `.form`
Form Tambah/Ubah gangguan.
Input: Pelanggan, Teknisi, Tanggal Laporan (CalendarDatePicker),
Keterangan, Status (Proses / Selesai).

#### `gangguan/GangguanTableStyler.java`
Styling tabel gangguan: kolom Status dengan badge warna
(Proses=kuning, Selesai=hijau).

---

### 10. Penjualan Perangkat

#### `penjualan_perangkat/PenjualanPerangkat.java`
Model/Entity: `id`, `idPelanggan`, `namaPelanggan`, `tanggalTransaksi`,
`totalBayar`, `details` (list `DetailPenjualan`).

#### `penjualan_perangkat/DetailPenjualan.java`
Model untuk detail transaksi: `idBarang`, `namaBarang`, `jenis`, `merk`,
`hargaSatuan`, `jumlah`, `subtotal`.

#### `penjualan_perangkat/PenjualanPerangkatRepository.java`
Repository paling kompleks — transaksi dengan detail:
- `findAll()` / `search()` dengan JOIN ke pelanggan
- `findPelangganOptions()` / `findBarangOptions()`
- `save()` — insert transaksi + detail barang + update stok (dalam satu transaksi DB)
- `delete()` — hapus transaksi + kembalikan stok

#### `penjualan_perangkat/PenjualanPerangkatPanel.java` + `.form`
Panel daftar penjualan.
- Tabel 5 kolom: No, Pelanggan, Tanggal, Total Bayar, Aksi
- Kolom Aksi punya 3 tombol: Detail, Edit, Hapus

#### `penjualan_perangkat/FormPenjualanPerangkat.java` + `.form`
Form Tambah/Ubah penjualan.
- Input: Pelanggan (dropdown), Tanggal (date picker)
- Tabel detail barang: tambah/hapus barang, jumlah (spinner), subtotal otomatis
- Total bayar dihitung otomatis

#### `penjualan_perangkat/PenjualanPerangkatDetailPanel.java` + `.form`
Panel detail transaksi (read-only). Menampilkan:
- Info pelanggan, tanggal, total
- Tabel detail barang yang dibeli

#### `penjualan_perangkat/PenjualanPerangkatTableStyler.java`
Styling tabel penjualan dengan aksi 3 tombol (Detail + Edit + Hapus).
Menggunakan custom `ActionCellRenderer` dan `ActionCellEditor`.

---

### 11. Report / Laporan

#### `report_data_pelanggan/`
Laporan data pelanggan.
- **ReportDataPelangganPanel** — tabel + filter status (Semua/Aktif/Nonaktif/Isolir)
- **ReportPelanggan** — model data report
- **ReportPelangganRepository** — query laporan

#### `report_gangguan/`
Laporan gangguan per teknisi.
- **ReportGangguanPanel** — filter tanggal (dari-sampai), tabel ringkasan per teknisi
- **ReportGangguan** — model: teknisi, total laporan, selesai, pending
- **ReportGangguanRepository** — query dengan GROUP BY teknisi

#### `report_instalasi/`
Laporan instalasi per paket.
- **ReportInstalasiPanel** — filter tanggal, tabel ringkasan per paket
- **ReportInstalasi** — model: nama paket, jumlah instalasi, total pendapatan
- **ReportInstalasiRepository** — query dengan GROUP BY paket

#### `report_inventory_perangkat/`
Laporan inventory perangkat.
- **ReportInventoryPerangkatPanel** — tabel lengkap + total nilai aset
- **ReportInventory** — model dengan estimasi nilai aset
- **ReportInventoryRepository** — query inventory

Semua report panel memiliki:
- Filter / dropdown / date picker di bagian atas
- Tabel data dengan pagination (15 baris/halaman)
- Tombol **Export Data** (CSV / Excel)
- Tombol **Print Report** (JasperReports, folder `reports/*.jrxml`)
- Label ringkasan (total / agregat)

Format cetak (sama untuk keempat laporan, A4 portrait):
- **Kop surat resmi PT. Akses Satu Nusantara** di setiap halaman: logo SAT-1 + garis kop di atas,
  watermark globe, dan kaki kop (email, telepon, alamat, pita biru-oranye) di bawah
- Judul laporan + keterangan (periode / filter / posisi stok) + tanggal cetak
- Tabel dengan header biru, baris selang-seling, dan baris **TOTAL**, rata dengan garis kop
- Catatan ringkas; bagian bawah tiap halaman: "Jakarta, <tanggal>", divisi, dan nama
- Halaman 2 dst. menampilkan judul + keterangan laporan di bawah kop

---

### 12. Utilities

#### `util/DialogHelper.java`
Helper untuk dialog konfirmasi dan error:
- `confirmDelete()` — dialog "Yakin ingin menghapus?" (Yes/No)
- `showDatabaseError()` — dialog error dengan pesan SQLException

#### `util/ModalStyleSupport.java`
Helper styling untuk semua form dialog (Tambah/Ubah).
Method utama:
- `styleDialog()` — background + minimum width dialog
- `styleDialogContent()` — padding 24px + background putih
- `styleLabel()` / `styleTextField()` / `styleComboBox()` — styling field
- `stylePrimaryButton()` / `styleCancelButton()` / `styleDangerButton()`
- `styleButtonRow(cancel, save)` — styling sepasang tombol Batal+Simpan
- `finishSetup()` — pack, center, show dialog

#### `util/PanelStyleSupport.java`
Helper styling untuk panel daftar (list panels):
- `styleSearchField()` — border + tooltip search field
- `styleAddButton()` — tombol "Tambah" biru
- `styleTitleLabel()` / `styleSubtitleLabel()`
- `stylePageInfoLabel()` / `stylePaginationButton()`

#### `util/PaginationHelper.java`
Helper perhitungan pagination (stateless):
- `totalPages(listSize, rowsPerPage)` — jumlah halaman
- `clampPage(page, totalPages)` — batasi halaman ke [1..total]
- `startIndex(page, rowsPerPage)` — index awal data
- `endIndex(page, rowsPerPage, listSize)` — index akhir data
- `updateButtons(prev, next, page, total)` — enable/disable tombol
- `pageInfoText(...)` — teks "Menampilkan 1-15 dari 42 data | Halaman 1 / 3"

#### `util/TableStyleSupport.java`
Helper styling tabel (digunakan oleh semua TableStyler):
- `styleTable()` — row height, grid color, selection color
- `styleHeader()` — header font, background
- `styleScrollPane()` — border, background
- `rowBackground(row)` — warna selang-seling (zebra stripe)
- `ActionCellRenderer` — renderer kolom Aksi (Edit + Hapus)
- `ActionCellEditor` — editor kolom Aksi (handle klik tombol)

#### `util/ReportTableStyler.java`
Styling khusus untuk tabel report (lebih sederhana dari TableStyleSupport):
- `apply()` — setup tabel report lengkap
- `createCenterRenderer()` / `createBoldRenderer()` / `createMutedRenderer()` / `createMonoRenderer()`

#### `util/ReportExporter.java`
Export data tabel ke file:
- `export(table, rows, toRow, parent)` — tampilkan dialog Save As dan ekspor seluruh data laporan (bukan hanya halaman yang tampil)
- Format: CSV (nilai dipisah koma) atau XLS (HTML table untuk Excel)
- Method `saveAsCSV()` dan `saveAsExcel()`

#### `util/Rupiah.java`
Format uang dengan titik sebagai pemisah ribuan, apa pun bahasa komputer pengguna.

#### `util/ProfilPerusahaan.java`
Nama perusahaan dan lokasi gambar kop surat. Kop diambil dari template resmi perusahaan
lalu dipotong jadi tiga gambar di `reports/`: `kop_header.png` (logo + garis),
`kop_watermark.png` (globe), dan `kop_footer.png` (kontak + pita). Untuk mengganti kop,
timpa ketiga file itu dengan ukuran yang sama.

#### `util/JasperReportManager.java`
Compile template `.jrxml`, isi data, lalu tampilkan preview. Parameter kop surat
(`KOP_HEADER`, `KOP_WATERMARK`, `KOP_FOOTER`) ditambahkan otomatis untuk semua laporan;
panel hanya mengisi `JUDUL`, `KETERANGAN`, dan data khusus laporannya.

---

## Pola Desain (Design Pattern)

### 1. Repository Pattern
Setiap modul memiliki class Repository yang mengisolasi semua query SQL.
Panel dan Form tidak menyentuh database langsung — selalu lewat Repository.
```
Panel → Repository → Koneksi → MySQL
```

### 2. Interface RefreshablePanel
`MainFrame` tidak tahu detail tiap panel. Cukup panggil `refreshPage()`.
Ini disebut **Polymorphism** — satu kode bekerja untuk banyak tipe panel.

### 3. Utility / Helper Pattern
Code yang dipakai berulang di banyak tempat dikumpulkan di folder `util/`:
- `DialogHelper` — dialog konfirmasi (dipakai semua panel)
- `PaginationHelper` — hitungan halaman (dipakai semua panel tabel)
- `ModalStyleSupport` — styling form (dipakai semua Form dialog)
- `TableStyleSupport` — styling tabel (dipakai semua TableStyler)

### 4. GUI Builder (.form)
Semua layout UI dibuat visual di NetBeans GUI Builder.
Java code hanya berisi logic: event, database, validasi.
Ini memisahkan **tampilan** (`.form`) dari **perilaku** (`.java`).

---

## Tips Belajar untuk Mahasiswa

### Urutan belajar yang disarankan:
1. **`Main.java`** → pahami entry point
2. **`Koneksi.java`** → pahami koneksi database
3. **`DesignConstants.java`** → lihat semua warna & font
4. **`data_pelanggan/Pelanggan.java`** → model paling sederhana
5. **`data_pelanggan/PelangganRepository.java`** → CRUD dasar
6. **`data_pelanggan/FormPelanggan.java` + `.form`** → form Tambah/Ubah
7. **`data_pelanggan/DataPelangganPanel.java` + `.form`** → panel daftar + tabel
8. **`MainFrame.java`** → navigasi sidebar + CardLayout
9. Lanjut ke modul lain (pattern sama, data berbeda)

### Konsep Java yang dipakai:
| Konsep | Contoh di Project |
|--------|------------------|
| **Class & Object** | `Pelanggan p = new Pelanggan()` |
| **Inheritance** | `RoundedPanel extends JPanel` |
| **Interface** | `RefreshablePanel`, `implements` |
| **Encapsulation** | Getter/setter di model class |
| **JDBC** | `Connection`, `PreparedStatement`, `ResultSet` |
| **Swing GUI** | `JFrame`, `JPanel`, `JTable`, `JDialog`, `JButton` |
| **Swing Layout** | `GroupLayout` (via GUI Builder), `CardLayout`, `BorderLayout` |
| **Event Handling** | `ActionListener` pada tombol |
| **Lambda Expression** | `btn -> goToPage(currentPage - 1)` |
| **Generics** | `List<Pelanggan>`, `JComboBox<String>` |
| **Exception Handling** | `try-catch (SQLException e)` |
| **Singleton Pattern** | `Koneksi` — satu class untuk semua koneksi DB |
| **Static Method** | Semua helper di `util/` |
