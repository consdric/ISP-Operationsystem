-- ============================================================
-- HAPUS SEMUA DATA + INSERT DUMMY DATA
-- Database: isp_db
--
-- Bisa dijalankan di MySQL yang masih kosong: database dan tabel
-- dibuat otomatis bila belum ada. Tabel yang sudah ada tidak diubah
-- strukturnya (kecuali kolom status gangguan, lihat di bawah).
-- Tabel users TIDAK dikosongkan; akun admin / 12345 hanya dibuat
-- bila belum ada.
-- ============================================================

CREATE DATABASE IF NOT EXISTS isp_db;
USE isp_db;
SET SQL_SAFE_UPDATES = 0;

-- ============================================================
-- STRUKTUR TABEL (hanya dibuat bila belum ada)
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
  id int NOT NULL AUTO_INCREMENT,
  username varchar(50) DEFAULT NULL,
  password varchar(50) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS data_pelanggan (
  id int NOT NULL AUTO_INCREMENT,
  nama_pelanggan varchar(100) NOT NULL,
  alamat text,
  nomor_telepon varchar(20) DEFAULT NULL,
  email varchar(100) DEFAULT NULL,
  status_pelanggan enum('Aktif','Nonaktif') DEFAULT 'Aktif',
  is_delete tinyint(1) DEFAULT '0',
  PRIMARY KEY (id),
  UNIQUE KEY email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS data_teknisi (
  id int NOT NULL AUTO_INCREMENT,
  nama varchar(100) NOT NULL,
  nomor_telepon varchar(20) DEFAULT NULL,
  alamat text,
  is_delete tinyint(1) DEFAULT '0',
  email varchar(100) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS data_paket_internet (
  id int NOT NULL AUTO_INCREMENT,
  nama varchar(50) NOT NULL,
  kecepatan_internet varchar(20) DEFAULT NULL,
  harga decimal(10,0) DEFAULT NULL,
  deskripsi text,
  is_delete tinyint(1) DEFAULT '0',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS data_barang (
  id int NOT NULL AUTO_INCREMENT,
  nama varchar(100) NOT NULL,
  jenis varchar(50) DEFAULT NULL,
  merk varchar(50) DEFAULT NULL,
  stock int DEFAULT '0',
  harga decimal(10,0) DEFAULT NULL,
  is_delete tinyint(1) DEFAULT '0',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS gangguan (
  id int NOT NULL AUTO_INCREMENT,
  id_pelanggan int DEFAULT NULL,
  id_teknisi int DEFAULT NULL,
  tanggal_laporan datetime DEFAULT CURRENT_TIMESTAMP,
  keterangan varchar(225) DEFAULT NULL,
  status_gangguan enum('Proses','Selesai') NOT NULL DEFAULT 'Proses',
  PRIMARY KEY (id),
  KEY id_pelanggan (id_pelanggan),
  KEY id_teknisi (id_teknisi),
  CONSTRAINT gangguan_ibfk_1 FOREIGN KEY (id_pelanggan) REFERENCES data_pelanggan (id),
  CONSTRAINT gangguan_ibfk_2 FOREIGN KEY (id_teknisi) REFERENCES data_teknisi (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS installasi (
  id int NOT NULL AUTO_INCREMENT,
  id_pelanggan int DEFAULT NULL,
  id_paket int DEFAULT NULL,
  id_teknisi int DEFAULT NULL,
  tanggal_pemasangan date DEFAULT NULL,
  biaya_pemasangan decimal(12,2) DEFAULT NULL,
  keterangan text,
  PRIMARY KEY (id),
  KEY id_pelanggan (id_pelanggan),
  KEY id_paket (id_paket),
  KEY id_teknisi (id_teknisi),
  CONSTRAINT installasi_ibfk_1 FOREIGN KEY (id_pelanggan) REFERENCES data_pelanggan (id),
  CONSTRAINT installasi_ibfk_2 FOREIGN KEY (id_paket) REFERENCES data_paket_internet (id),
  CONSTRAINT installasi_ibfk_3 FOREIGN KEY (id_teknisi) REFERENCES data_teknisi (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS transaksi_penjualan (
  id int NOT NULL AUTO_INCREMENT,
  id_pelanggan int DEFAULT NULL,
  tanggal_transaksi datetime DEFAULT CURRENT_TIMESTAMP,
  total_bayar decimal(12,2) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY id_pelanggan (id_pelanggan),
  CONSTRAINT transaksi_penjualan_ibfk_1 FOREIGN KEY (id_pelanggan) REFERENCES data_pelanggan (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS detail_penjualan (
  id int NOT NULL AUTO_INCREMENT,
  id_transaksi int DEFAULT NULL,
  id_barang int DEFAULT NULL,
  jumlah_beli int DEFAULT NULL,
  harga_satuan decimal(12,2) DEFAULT NULL,
  subtotal decimal(12,2) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY id_transaksi (id_transaksi),
  KEY id_barang (id_barang),
  CONSTRAINT detail_penjualan_ibfk_1 FOREIGN KEY (id_transaksi) REFERENCES transaksi_penjualan (id),
  CONSTRAINT detail_penjualan_ibfk_2 FOREIGN KEY (id_barang) REFERENCES data_barang (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Akun login default, hanya ditambahkan bila belum ada (akun yang sudah ada tidak diubah)
INSERT INTO users (username, password)
SELECT 'admin', '12345' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

-- ============================================================
-- KOSONGKAN DATA LAMA
-- ============================================================

-- Hapus detail dan transaksi dulu (FK constraint)
DELETE FROM detail_penjualan;
ALTER TABLE detail_penjualan AUTO_INCREMENT = 1;
DELETE FROM transaksi_penjualan;
ALTER TABLE transaksi_penjualan AUTO_INCREMENT = 1;

-- Hapus installasi & gangguan (FK ke master)
DELETE FROM installasi;
ALTER TABLE installasi AUTO_INCREMENT = 1;
DELETE FROM gangguan;
ALTER TABLE gangguan AUTO_INCREMENT = 1;

-- Sesuaikan pilihan status gangguan: hanya 'Proses' & 'Selesai'
ALTER TABLE gangguan
    MODIFY COLUMN status_gangguan ENUM('Proses','Selesai') NOT NULL DEFAULT 'Proses';

-- Hapus master tables
DELETE FROM data_pelanggan;
ALTER TABLE data_pelanggan AUTO_INCREMENT = 1;
DELETE FROM data_teknisi;
ALTER TABLE data_teknisi AUTO_INCREMENT = 1;
DELETE FROM data_paket_internet;
ALTER TABLE data_paket_internet AUTO_INCREMENT = 1;
DELETE FROM data_barang;
ALTER TABLE data_barang AUTO_INCREMENT = 1;

-- ============================================================
-- INSERT DATA MASTER
-- ============================================================

-- data_pelanggan (30 data)
INSERT INTO data_pelanggan (nama_pelanggan, email, nomor_telepon, alamat, status_pelanggan) VALUES
('Andi Prasetyo', 'andi.prasetyo@gmail.com', '081234567801', 'Jl. Merdeka No.12, Jakarta Pusat', 'Aktif'),
('Siti Nurhaliza', 'siti.nurhaliza@gmail.com', '081234567802', 'Jl. Mawar Indah No.5, Bandung', 'Aktif'),
('Budi Santoso', 'budi.santoso@yahoo.com', '081234567803', 'Jl. Diponegoro No.88, Surabaya', 'Aktif'),
('Dewi Lestari', 'dewi.lestari@gmail.com', '081234567804', 'Jl. Kenanga Blok A3, Semarang', 'Aktif'),
('Rizky Ramadhan', 'rizky.ramadhan@gmail.com', '081234567805', 'Jl. Veteran No.45, Medan', 'Aktif'),
('Ayu Wulandari', 'ayu.wulandari@yahoo.com', '081234567806', 'Jl. Melati No.22, Yogyakarta', 'Aktif'),
('Hendra Gunawan', 'hendra.gunawan@gmail.com', '081234567807', 'Jl. Sudirman No.100, Jakarta Selatan', 'Aktif'),
('Fitriani Putri', 'fitriani.putri@gmail.com', '081234567808', 'Jl. Ahmad Yani No.7, Makassar', 'Aktif'),
('Doni Kurniawan', 'doni.kurniawan@yahoo.com', '081234567809', 'Jl. Raya Cileungsi No.33, Bogor', 'Aktif'),
('Ratna Sari', 'ratna.sari@gmail.com', '081234567810', 'Jl. Pemuda No.15, Depok', 'Aktif'),
('Ahmad Fauzi', 'ahmad.fauzi@gmail.com', '081234567811', 'Jl. Gatot Subroto No.50, Tangerang', 'Aktif'),
('Mega Permata', 'mega.permata@yahoo.com', '081234567812', 'Jl. Cempaka Putih No.8, Bekasi', 'Aktif'),
('Bayu Anggara', 'bayu.anggara@gmail.com', '081234567813', 'Jl. Pahlawan No.30, Malang', 'Nonaktif'),
('Citra Dewanti', 'citra.dewanti@gmail.com', '081234567814', 'Jl. Cendrawasih No.18, Denpasar', 'Aktif'),
('Eko Saputro', 'eko.saputro@yahoo.com', '081234567815', 'Jl. Imam Bonjol No.25, Palembang', 'Aktif'),
('Rina Marlina', 'rina.marlina@gmail.com', '081234567816', 'Jl. Bunga Raya No.9, Balikpapan', 'Nonaktif'),
('Wahyu Hidayat', 'wahyu.hidayat@gmail.com', '081234567817', 'Jl. Thamrin No.41, Pekanbaru', 'Aktif'),
('Dian Permata', 'dian.permata@yahoo.com', '081234567818', 'Jl. Ahmad Dahlan No.11, Solo', 'Aktif'),
('Arif Rachman', 'arif.rachman@gmail.com', '081234567819', 'Jl. Dipatiukur No.60, Bandung', 'Aktif'),
('Lina Anggraini', 'lina.anggraini@gmail.com', '081234567820', 'Jl. Kebon Jeruk No.13, Jakarta Barat', 'Nonaktif'),
('Fajar Nugroho', 'fajar.nugroho@yahoo.com', '081234567821', 'Jl. Anggrek No.27, Cirebon', 'Aktif'),
('Putri Rahmawati', 'putri.rahmawati@gmail.com', '081234567822', 'Jl. Leuwigajah No.3, Cimahi', 'Aktif'),
('Galih Wicaksono', 'galih.wicaksono@gmail.com', '081234567823', 'Jl. Raya Darmo No.72, Surabaya', 'Aktif'),
('Novita Sari', 'novita.sari@yahoo.com', '081234567824', 'Jl. HOS Cokroaminoto No.8, Pontianak', 'Aktif'),
('Irfan Setiawan', 'irfan.setiawan@gmail.com', '081234567825', 'Jl. Pemuda No.55, Banjarmasin', 'Nonaktif'),
('Yuli Hastuti', 'yuli.hastuti@gmail.com', '081234567826', 'Jl. Sam Ratulangi No.19, Manado', 'Aktif'),
('Rendy Pratama', 'rendy.pratama@yahoo.com', '081234567827', 'Jl. Kartini No.36, Lampung', 'Aktif'),
('Tia Febriani', 'tia.febriani@gmail.com', '081234567828', 'Jl. Pandanaran No.44, Semarang', 'Aktif'),
('Aditya Permana', 'aditya.permana@gmail.com', '081234567829', 'Jl. Juanda No.101, Batam', 'Aktif'),
('Sari Indahsari', 'sari.indahsari@yahoo.com', '081234567830', 'Jl. Cihampelas No.20, Bandung', 'Aktif');

-- data_teknisi (10 data)
INSERT INTO data_teknisi (nama, nomor_telepon, alamat, email) VALUES
('Herman Kusuma', '085612345601', 'Jl. Teknik No.1, Jakarta Timur', 'herman.kusuma@ispkita.co.id'),
('Yusuf Hamzah', '085612345602', 'Jl. Fiber Optik No.3, Tangerang', 'yusuf.hamzah@ispkita.co.id'),
('Rio Ferdiansyah', '085612345603', 'Jl. Kabel Bawah Tanah No.7, Bekasi', 'rio.ferdiansyah@ispkita.co.id'),
('Slamet Riyadi', '085612345604', 'Jl. Tower Provider No.5, Bogor', 'slamet.riyadi@ispkita.co.id'),
('Agus Supriyono', '085612345605', 'Jl. Akses Point No.9, Depok', 'agus.supriyono@ispkita.co.id'),
('Dimas Ardiansyah', '085612345606', 'Jl. Router Raya No.2, Jakarta Pusat', 'dimas.ardiansyah@ispkita.co.id'),
('Faizal Rahman', '085612345607', 'Jl. Jaringan No.14, Bandung', 'faizal.rahman@ispkita.co.id'),
('Roni Maulana', '085612345608', 'Jl. Bandwidth No.6, Surabaya', 'roni.maulana@ispkita.co.id'),
('Teguh Prasetya', '085612345609', 'Jl. Sinyal No.11, Semarang', 'teguh.prasetya@ispkita.co.id'),
('Hendro Susanto', '085612345610', 'Jl. Provider No.4, Medan', 'hendro.susanto@ispkita.co.id');

-- data_paket_internet (8 data)
INSERT INTO data_paket_internet (nama, kecepatan_internet, harga, deskripsi) VALUES
('Paket Starter', '10 Mbps', 150000, 'Cocok untuk browsing dan media sosial rumahan'),
('Paket Basic', '20 Mbps', 250000, 'Ideal untuk streaming HD dan kerja remote'),
('Paket Hemat', '25 Mbps', 200000, 'Paket promo terbatas untuk pelajar & mahasiswa'),
('Paket Keluarga', '30 Mbps', 350000, 'Untuk keluarga dengan 5-8 perangkat terhubung'),
('Paket Pro', '50 Mbps', 500000, 'Streaming 4K, gaming, dan download cepat'),
('Paket Gamer', '75 Mbps', 750000, 'Latency rendah khusus gaming dan live streaming'),
('Paket Bisnis', '100 Mbps', 1000000, 'Untuk UMKM, kantor kecil, dan coworking space'),
('Paket Corporate', '200 Mbps', 2000000, 'Dedicated bandwidth untuk perusahaan menengah');

-- data_barang (20 data inventori perangkat)
INSERT INTO data_barang (nama, jenis, merk, stock, harga) VALUES
('Router RB951Ui-2HnD', 'Router', 'MikroTik', 25, 450000),
('Router hAP ax3', 'Router', 'MikroTik', 15, 1200000),
('Router Archer C80', 'Router', 'TP-Link', 30, 350000),
('Router RT-AX55', 'Router', 'ASUS', 10, 850000),
('Switch SG-108E', 'Switch', 'TP-Link', 40, 180000),
('Switch TL-SG1016DE', 'Switch', 'TP-Link', 20, 750000),
('Switch CSS610-8G-2S+IN', 'Switch', 'MikroTik', 8, 2500000),
('Kabel UTP Cat6 305m', 'Kabel', 'Belden', 50, 1200000),
('Kabel Fiber Optik 100m', 'Kabel', 'Nexans', 20, 350000),
('Kabel Patch Cord Cat6 2m', 'Kabel', 'Vention', 100, 25000),
('Modem HG8245H5', 'Modem', 'Huawei', 35, 300000),
('Modem G-240W-A', 'Modem', 'Nokia', 25, 280000),
('Modem ZXHN F609', 'Modem', 'ZTE', 30, 250000),
('Konektor RJ45 Cat6 (box)', 'Aksesori', 'Amphenol', 60, 85000),
('Crimping Tool Pro', 'Aksesori', 'Stanley', 15, 150000),
('LAN Tester Digital', 'Aksesori', 'Vention', 12, 120000),
('SFP Module 1.25G', 'Aksesori', 'MikroTik', 40, 200000),
('Fiber Optic Connector SC', 'Aksesori', 'Nexans', 80, 15000),
('Patch Panel 24 Port Cat6', 'Lainnya', 'NEX1', 10, 350000),
('UPS APC 650VA', 'Lainnya', 'APC', 8, 750000);

-- ============================================================
-- INSERT DATA TRANSAKSIONAL
-- ============================================================

-- gangguan (25 data) - id_pelanggan 1-30, id_teknisi 1-10
INSERT INTO gangguan (id_pelanggan, id_teknisi, tanggal_laporan, keterangan, status_gangguan) VALUES
(1, 1, STR_TO_DATE('01/03/2026', '%d/%m/%Y'), 'Internet putus sejak pagi, lampu LOS merah berkedip', 'Selesai'),
(3, 2, STR_TO_DATE('02/03/2026', '%d/%m/%Y'), 'Koneksi lambat, speedtest hanya 2 Mbps padahal langganan 20 Mbps', 'Selesai'),
(5, 3, STR_TO_DATE('05/03/2026', '%d/%m/%Y'), 'WiFi tidak muncul di daftar jaringan', 'Selesai'),
(7, 4, STR_TO_DATE('08/03/2026', '%d/%m/%Y'), 'Indikator PON mati total', 'Selesai'),
(2, 1, STR_TO_DATE('10/03/2026', '%d/%m/%Y'), 'Sering RTO (Request Time Out) saat browsing', 'Selesai'),
(9, 5, STR_TO_DATE('12/03/2026', '%d/%m/%Y'), 'Kabel fiber optik putus kena pohon tumbang', 'Selesai'),
(11, 6, STR_TO_DATE('15/03/2026', '%d/%m/%Y'), 'Bandwidth tidak sesuai, upload lebih besar dari download', 'Selesai'),
(13, 2, STR_TO_DATE('18/03/2026', '%d/%m/%Y'), 'Pelanggan komplain tidak bisa akses game online padahal paket gamer', 'Selesai'),
(4, 7, STR_TO_DATE('20/03/2026', '%d/%m/%Y'), 'Modem sering restart sendiri setiap 30 menit', 'Proses'),
(15, 8, STR_TO_DATE('22/03/2026', '%d/%m/%Y'), 'Kecepatan turun drastis di jam sibuk malam', 'Proses'),
(17, 3, STR_TO_DATE('25/03/2026', '%d/%m/%Y'), 'IP address tidak bisa didapatkan (APIPA)', 'Selesai'),
(6, 9, STR_TO_DATE('28/03/2026', '%d/%m/%Y'), 'Tidak bisa streaming Netflix, buffering terus', 'Selesai'),
(19, 4, STR_TO_DATE('01/04/2026', '%d/%m/%Y'), 'Ada suara bising di line telepon (jika pakai VoIP)', 'Proses'),
(8, 5, STR_TO_DATE('03/04/2026', '%d/%m/%Y'), 'Koneksi terputus saat hujan deras', 'Proses'),
(21, 10, STR_TO_DATE('06/04/2026', '%d/%m/%Y'), 'Pelanggan pindah rumah, minta pemindahan jalur', 'Proses'),
(10, 1, STR_TO_DATE('09/04/2026', '%d/%m/%Y'), 'Paket internet tidak sesuai, bandwidth dibatasi', 'Selesai'),
(23, 6, STR_TO_DATE('12/04/2026', '%d/%m/%Y'), 'Modem tidak bisa login ke web admin', 'Selesai'),
(12, 2, STR_TO_DATE('15/04/2026', '%d/%m/%Y'), 'Indikator internet warna merah, tidak bisa browsing', 'Proses'),
(14, 7, STR_TO_DATE('18/04/2026', '%d/%m/%Y'), 'Pelanggan minta upgrade kecepatan dari 10 ke 20 Mbps', 'Proses'),
(25, 8, STR_TO_DATE('20/04/2026', '%d/%m/%Y'), 'Ping tinggi ke server game, di atas 300ms', 'Proses'),
(16, 9, STR_TO_DATE('22/04/2026', '%d/%m/%Y'), 'Rekening bulan lalu belum tercatat di sistem', 'Selesai'),
(18, 10, STR_TO_DATE('25/04/2026', '%d/%m/%Y'), 'Koneksi intermitten, kadang nyala kadang mati', 'Proses'),
(20, 3, STR_TO_DATE('28/04/2026', '%d/%m/%Y'), 'Streaming Youtube sering buffer di resolusi 1080p', 'Proses'),
(22, 4, STR_TO_DATE('01/05/2026', '%d/%m/%Y'), 'Ada penurunan kecepatan setelah upgrade firmware modem', 'Proses'),
(24, 5, STR_TO_DATE('03/05/2026', '%d/%m/%Y'), 'Semua lampu indikator modem mati, tidak ada power', 'Proses');

-- installasi (20 data) - id_pelanggan 1-30, id_paket 1-8, id_teknisi 1-10
INSERT INTO installasi (id_pelanggan, id_paket, id_teknisi, tanggal_pemasangan, biaya_pemasangan, keterangan) VALUES
(1, 1, 1, STR_TO_DATE('10/01/2026', '%d/%m/%Y'), 350000, 'Instalasi baru. Kabel drop 30m. Router MikroTik hAP lite. Sinyal -22dBm bagus.'),
(2, 4, 2, STR_TO_DATE('15/01/2026', '%d/%m/%Y'), 350000, 'Instalasi baru. Gunakan tiang existing. Power adapter outdoor.'),
(3, 2, 3, STR_TO_DATE('20/01/2026', '%d/%m/%Y'), 300000, 'Instalasi baru. Rumah 2 lantai, perlu 2 titik access.'),
(4, 3, 4, STR_TO_DATE('01/02/2026', '%d/%m/%Y'), 250000, 'Instalasi promo pelajar. Kabel indoor 15m.'),
(5, 5, 5, STR_TO_DATE('05/02/2026', '%d/%m/%Y'), 400000, 'Instalasi baru. Pemasangan ODP lantai 3 apartemen.'),
(6, 2, 6, STR_TO_DATE('10/02/2026', '%d/%m/%Y'), 300000, 'Instalasi baru. Perumahan cluster, jalur pipa sudah ada.'),
(7, 6, 7, STR_TO_DATE('15/02/2026', '%d/%m/%Y'), 450000, 'Instalasi gaming. Prioritas QoS. Router khusus gaming.'),
(8, 4, 8, STR_TO_DATE('20/02/2026', '%d/%m/%Y'), 350000, 'Instalasi baru. Perlu pengeboran tembok.'),
(9, 1, 9, STR_TO_DATE('01/03/2026', '%d/%m/%Y'), 350000, 'Instalasi baru. Kabel FO drop 40m dari tiang.'),
(10, 7, 10, STR_TO_DATE('05/03/2026', '%d/%m/%Y'), 500000, 'Instalasi bisnis. Gedung ruko 3 lantai, 5 AP.'),
(11, 5, 1, STR_TO_DATE('10/03/2026', '%d/%m/%Y'), 400000, 'Instalasi baru. Komplek perumahan elite.'),
(12, 2, 2, STR_TO_DATE('15/03/2026', '%d/%m/%Y'), 300000, 'Instalasi baru. Apartemen lantai 7.'),
(14, 8, 3, STR_TO_DATE('20/03/2026', '%d/%m/%Y'), 750000, 'Instalasi corporate. Perkantoran 10 lantai. Dedicated line.'),
(15, 3, 4, STR_TO_DATE('25/03/2026', '%d/%m/%Y'), 250000, 'Instalasi baru. Mahasiswa kos-kosan.'),
(17, 4, 5, STR_TO_DATE('01/04/2026', '%d/%m/%Y'), 350000, 'Instalasi baru. Rumah biasa, sinyal cukup bagus.'),
(18, 6, 6, STR_TO_DATE('05/04/2026', '%d/%m/%Y'), 450000, 'Instalasi gamer. SFP langsung ke PC.'),
(19, 1, 7, STR_TO_DATE('10/04/2026', '%d/%m/%Y'), 350000, 'Instalasi baru. Perumahan padat penduduk.'),
(21, 2, 8, STR_TO_DATE('15/04/2026', '%d/%m/%Y'), 300000, 'Instalasi baru. Area semi urban.'),
(22, 5, 9, STR_TO_DATE('20/04/2026', '%d/%m/%Y'), 400000, 'Instalasi baru. Rumah 2 lantai paket Pro.'),
(24, 7, 10, STR_TO_DATE('25/04/2026', '%d/%m/%Y'), 500000, 'Instalasi bisnis. Warung kopi + coworking. 30 seat.');

-- transaksi_penjualan (12 data) - id_pelanggan 1-30
INSERT INTO transaksi_penjualan (id_pelanggan, tanggal_transaksi, total_bayar) VALUES
(1, STR_TO_DATE('11/01/2026', '%d/%m/%Y'), 645000),
(3, STR_TO_DATE('21/01/2026', '%d/%m/%Y'), 1200000),
(5, STR_TO_DATE('06/02/2026', '%d/%m/%Y'), 435000),
(7, STR_TO_DATE('16/02/2026', '%d/%m/%Y'), 3300000),
(9, STR_TO_DATE('02/03/2026', '%d/%m/%Y'), 450000),
(2, STR_TO_DATE('16/01/2026', '%d/%m/%Y'), 2170000),
(11, STR_TO_DATE('11/03/2026', '%d/%m/%Y'), 750000),
(14, STR_TO_DATE('21/03/2026', '%d/%m/%Y'), 405000),
(17, STR_TO_DATE('02/04/2026', '%d/%m/%Y'), 520000),
(20, STR_TO_DATE('29/04/2026', '%d/%m/%Y'), 1910000),
(23, STR_TO_DATE('13/04/2026', '%d/%m/%Y'), 350000),
(26, STR_TO_DATE('30/04/2026', '%d/%m/%Y'), 1250000);

-- detail_penjualan (28 data) - id_transaksi 1-12, id_barang 1-20
INSERT INTO detail_penjualan (id_transaksi, id_barang, jumlah_beli, harga_satuan, subtotal) VALUES
-- Transaksi 1 (Andi - beli patch cord + konektor)
(1, 10, 5, 25000, 125000),
(1, 14, 2, 85000, 170000),
(1, 3, 1, 350000, 350000),
-- Transaksi 2 (Budi - beli router)
(2, 2, 1, 1200000, 1200000),
-- Transaksi 3 (Rizky - beli kabel + alat)
(3, 9, 1, 350000, 350000),
(3, 14, 1, 85000, 85000),
-- Transaksi 4 (Hendra - beli switch + SFP)
(4, 7, 1, 2500000, 2500000),
(4, 17, 4, 200000, 800000),
-- Transaksi 5 (Doni - beli modem)
(5, 11, 1, 300000, 300000),
(5, 10, 6, 25000, 150000),
-- Transaksi 6 (Siti - beli banyak alat)
(6, 1, 2, 450000, 900000),
(6, 4, 1, 850000, 850000),
(6, 15, 2, 150000, 300000),
(6, 16, 1, 120000, 120000),
-- Transaksi 7 (Ahmad - beli switch)
(7, 6, 1, 750000, 750000),
-- Transaksi 8 (Citra - beli modem + kabel)
(8, 12, 1, 280000, 280000),
(8, 10, 5, 25000, 125000),
-- Transaksi 9 (Wahyu - beli router + konektor)
(9, 3, 1, 350000, 350000),
(9, 14, 2, 85000, 170000),
-- Transaksi 10 (Lina - beli banyak)
(10, 5, 2, 180000, 360000),
(10, 10, 10, 25000, 250000),
(10, 11, 1, 300000, 300000),
(10, 17, 5, 200000, 1000000),
-- Transaksi 11 (Galih - beli modem + patch cord)
(11, 13, 1, 250000, 250000),
(11, 10, 4, 25000, 100000),
-- Transaksi 12 (Yuli - beli kabel + UPS)
(12, 9, 1, 350000, 350000),
(12, 10, 6, 25000, 150000),
(12, 20, 1, 750000, 750000);

-- ============================================================
-- VERIFIKASI JUMLAH DATA
-- ============================================================
SELECT 'data_pelanggan' AS tabel, COUNT(*) AS jumlah FROM data_pelanggan
UNION ALL
SELECT 'data_teknisi', COUNT(*) FROM data_teknisi
UNION ALL
SELECT 'data_paket_internet', COUNT(*) FROM data_paket_internet
UNION ALL
SELECT 'data_barang', COUNT(*) FROM data_barang
UNION ALL
SELECT 'gangguan', COUNT(*) FROM gangguan
UNION ALL
SELECT 'installasi', COUNT(*) FROM installasi
UNION ALL
SELECT 'transaksi_penjualan', COUNT(*) FROM transaksi_penjualan
UNION ALL
SELECT 'detail_penjualan', COUNT(*) FROM detail_penjualan;
