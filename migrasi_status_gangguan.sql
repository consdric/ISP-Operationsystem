-- ============================================================
-- MIGRASI STATUS GANGGUAN (TANPA MENGHAPUS DATA)
-- Database: isp_db
--
-- Untuk database lama yang kolom gangguan.status_gangguan masih
-- ENUM('Open','On Process','Resolved','Closed'). Aplikasi sekarang hanya
-- memakai 'Proses' dan 'Selesai', sehingga tanpa migrasi ini menyimpan
-- gangguan gagal ("Data truncated for column 'status_gangguan'").
--
-- Berbeda dengan seed_dummy_data.sql, skrip ini TIDAK menghapus data.
-- Aman dijalankan berulang kali.
-- ============================================================

USE isp_db;
SET SQL_SAFE_UPDATES = 0;

-- 1. Sementara izinkan nilai lama dan nilai baru sekaligus
ALTER TABLE gangguan
    MODIFY COLUMN status_gangguan ENUM('Open','On Process','Resolved','Closed','Proses','Selesai') NULL DEFAULT 'Proses';

-- 2. Petakan nilai lama ke nilai baru
UPDATE gangguan SET status_gangguan = 'Selesai'
WHERE status_gangguan IN ('Resolved', 'Closed');

UPDATE gangguan SET status_gangguan = 'Proses'
WHERE status_gangguan IN ('Open', 'On Process') OR status_gangguan IS NULL;

-- 3. Kunci kolom hanya ke 'Proses' / 'Selesai' (sama seperti seed_dummy_data.sql)
ALTER TABLE gangguan
    MODIFY COLUMN status_gangguan ENUM('Proses','Selesai') NOT NULL DEFAULT 'Proses';

SELECT status_gangguan, COUNT(*) AS jumlah FROM gangguan GROUP BY status_gangguan;
