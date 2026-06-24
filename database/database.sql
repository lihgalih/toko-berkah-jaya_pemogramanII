-- ============================================================
-- DATABASE: POS TOKO BERKAH JAYA
-- Deskripsi: Script untuk membuat database dan semua tabel
--            yang dibutuhkan oleh aplikasi POS Toko Berkah Jaya
-- Author: Developer Team
-- Created: 2026-06-12
-- ============================================================

-- Buat database jika belum ada
CREATE DATABASE IF NOT EXISTS db_toko_berkah_jaya
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE db_toko_berkah_jaya;

-- ============================================================
-- TABEL 1: tb_user
-- Menyimpan data pengguna aplikasi (Admin & Kasir)
-- ============================================================
CREATE TABLE IF NOT EXISTS tb_user (
    id_user       INT             PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(50)     NOT NULL UNIQUE,
    password      VARCHAR(255)    NOT NULL COMMENT 'BCrypt hashed password',
    nama_lengkap  VARCHAR(100)    NOT NULL,
    level         ENUM('ADMIN', 'KASIR') NOT NULL DEFAULT 'KASIR',

    INDEX idx_user_username (username),
    INDEX idx_user_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  COMMENT='Tabel pengguna sistem POS';

-- ============================================================
-- TABEL 2: tb_customer
-- Menyimpan data pelanggan
-- ============================================================
CREATE TABLE IF NOT EXISTS tb_customer (
    id_customer    VARCHAR(10)    PRIMARY KEY COMMENT 'Format: CUS001',
    nama_customer  VARCHAR(100)   NOT NULL,
    alamat         TEXT           NULL,
    telepon        VARCHAR(15)    NULL,

    INDEX idx_customer_nama (nama_customer)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  COMMENT='Tabel data pelanggan';

-- ============================================================
-- TABEL 3: tb_kategori
-- Menyimpan kategori barang
-- ============================================================
CREATE TABLE IF NOT EXISTS tb_kategori (
    id_kategori    INT            PRIMARY KEY AUTO_INCREMENT,
    nama_kategori  VARCHAR(50)    NOT NULL,

    INDEX idx_kategori_nama (nama_kategori)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  COMMENT='Tabel kategori barang';

-- ============================================================
-- TABEL 4: tb_barang
-- Menyimpan data barang/produk
-- ============================================================
CREATE TABLE IF NOT EXISTS tb_barang (
    id_barang      VARCHAR(10)    PRIMARY KEY COMMENT 'Format: BRG001',
    id_kategori    INT            NOT NULL,
    nama_barang    VARCHAR(100)   NOT NULL,
    satuan         VARCHAR(20)    NOT NULL,
    harga_jual     DOUBLE         NOT NULL DEFAULT 0,
    stok           INT            NOT NULL DEFAULT 0,
    stok_minimum   INT            NOT NULL DEFAULT 5 COMMENT 'Batas minimum stok sebelum peringatan',

    INDEX idx_barang_nama (nama_barang),
    INDEX idx_barang_kategori (id_kategori),
    INDEX idx_barang_stok (stok),

    CONSTRAINT fk_barang_kategori
        FOREIGN KEY (id_kategori) REFERENCES tb_kategori(id_kategori)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  COMMENT='Tabel data barang/produk';

-- ============================================================
-- TABEL 5: tb_penjualan
-- Menyimpan header transaksi penjualan
-- ============================================================
CREATE TABLE IF NOT EXISTS tb_penjualan (
    id_jual         INT            PRIMARY KEY AUTO_INCREMENT,
    no_faktur       VARCHAR(20)    NOT NULL COMMENT 'Format: INV-YYYYMMDD-XXXX',
    tgl_transaksi   DATE           NOT NULL,
    id_customer     VARCHAR(10)    NULL COMMENT 'NULL jika pelanggan umum',
    total_bayar     DOUBLE         NOT NULL DEFAULT 0,
    id_user         INT            NOT NULL COMMENT 'Kasir yang melayani',

    UNIQUE INDEX idx_penjualan_faktur (no_faktur),
    INDEX idx_penjualan_tanggal (tgl_transaksi),
    INDEX idx_penjualan_customer (id_customer),
    INDEX idx_penjualan_user (id_user),

    CONSTRAINT fk_penjualan_customer
        FOREIGN KEY (id_customer) REFERENCES tb_customer(id_customer)
        ON UPDATE CASCADE ON DELETE SET NULL,

    CONSTRAINT fk_penjualan_user
        FOREIGN KEY (id_user) REFERENCES tb_user(id_user)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  COMMENT='Tabel header transaksi penjualan';

-- ============================================================
-- TABEL 6: tb_detail_penjualan
-- Menyimpan detail item per transaksi penjualan
-- ============================================================
CREATE TABLE IF NOT EXISTS tb_detail_penjualan (
    id_detail      INT            PRIMARY KEY AUTO_INCREMENT,
    id_jual        INT            NOT NULL,
    id_barang      VARCHAR(10)    NOT NULL,
    harga_satuan   DOUBLE         NOT NULL DEFAULT 0,
    jumlah_beli    INT            NOT NULL DEFAULT 1,
    subtotal       DOUBLE         NOT NULL DEFAULT 0,

    INDEX idx_detail_jual (id_jual),
    INDEX idx_detail_barang (id_barang),

    CONSTRAINT fk_detail_penjualan
        FOREIGN KEY (id_jual) REFERENCES tb_penjualan(id_jual)
        ON UPDATE CASCADE ON DELETE CASCADE,

    CONSTRAINT fk_detail_barang
        FOREIGN KEY (id_barang) REFERENCES tb_barang(id_barang)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  COMMENT='Tabel detail item transaksi penjualan';

-- ============================================================
-- TABEL 7: tb_log_activity
-- Menyimpan log aktivitas pengguna untuk audit trail
-- ============================================================
CREATE TABLE IF NOT EXISTS tb_log_activity (
    id_log      INT            PRIMARY KEY AUTO_INCREMENT,
    id_user     INT            NOT NULL,
    aktivitas   VARCHAR(255)   NOT NULL COMMENT 'Jenis aktivitas: LOGIN, LOGOUT, CRUD, dsb',
    keterangan  TEXT           NULL COMMENT 'Detail keterangan aktivitas',
    waktu       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_log_user (id_user),
    INDEX idx_log_waktu (waktu),
    INDEX idx_log_aktivitas (aktivitas),

    CONSTRAINT fk_log_user
        FOREIGN KEY (id_user) REFERENCES tb_user(id_user)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  COMMENT='Tabel log aktivitas pengguna untuk audit';

-- ============================================================
-- DATA AWAL (SEED DATA)
-- ============================================================

-- -----------------------------------------------------------
-- Insert default admin user
-- Password: admin123 (BCrypt hashed)
-- -----------------------------------------------------------
INSERT INTO tb_user (username, password, nama_lengkap, level) VALUES
    ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Administrator', 'ADMIN');

-- -----------------------------------------------------------
-- Insert sample kategori barang
-- -----------------------------------------------------------
INSERT INTO tb_kategori (nama_kategori) VALUES
    ('Makanan'),
    ('Minuman'),
    ('Snack'),
    ('Rokok'),
    ('ATK');

-- -----------------------------------------------------------
-- Insert sample customers
-- -----------------------------------------------------------
INSERT INTO tb_customer (id_customer, nama_customer, alamat, telepon) VALUES
    ('CUS001', 'Budi Santoso',    'Jl. Merdeka No. 10, Semarang',     '081234567890'),
    ('CUS002', 'Siti Aminah',     'Jl. Pahlawan No. 25, Semarang',    '082345678901'),
    ('CUS003', 'Ahmad Hidayat',   'Jl. Diponegoro No. 5, Semarang',   '083456789012');

-- -----------------------------------------------------------
-- Insert sample barang
-- -----------------------------------------------------------
INSERT INTO tb_barang (id_barang, id_kategori, nama_barang, satuan, harga_jual, stok, stok_minimum) VALUES
    ('BRG001', 1, 'Indomie Goreng',       'Pcs',    3500,   100, 10),
    ('BRG002', 2, 'Aqua 600ml',           'Botol',  4000,    80,  10),
    ('BRG003', 3, 'Chitato Original 68g',  'Pcs',   12000,   50,   5),
    ('BRG004', 5, 'Buku Tulis Sidu 58',   'Pcs',    5000,    60,   5),
    ('BRG005', 1, 'Mie Sedaap Goreng',    'Pcs',    3500,    90,  10);

-- ============================================================
-- SELESAI - Database siap digunakan
-- ============================================================
