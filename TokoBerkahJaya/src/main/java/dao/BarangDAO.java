package dao;

import config.DatabaseConnection;
import model.Barang;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object untuk tabel tb_barang.
 * Menangani operasi CRUD barang, pengelolaan stok, dan pencarian.
 */
public class BarangDAO {

    private static final Logger LOGGER = Logger.getLogger(BarangDAO.class.getName());

    /**
     * Mengambil semua data barang beserta nama kategorinya.
     * Menggunakan JOIN ke tb_kategori untuk mendapatkan nama_kategori.
     *
     * @return daftar semua barang
     */
    public List<Barang> getAll() {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b "
                   + "LEFT JOIN tb_kategori k ON b.id_kategori = k.id_kategori "
                   + "ORDER BY b.id_barang ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Barang b = mapResultSetToBarang(rs);
                list.add(b);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil semua data barang", e);
        }
        return list;
    }

    /**
     * Menambahkan barang baru ke database.
     *
     * @param b objek Barang yang akan ditambahkan
     * @return true jika berhasil, false jika gagal
     */
    public boolean insert(Barang b) {
        String sql = "INSERT INTO tb_barang (id_barang, id_kategori, nama_barang, satuan, harga_jual, stok, stok_minimum) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, b.getIdBarang());
            ps.setInt(2, b.getIdKategori());
            ps.setString(3, b.getNamaBarang());
            ps.setString(4, b.getSatuan());
            ps.setDouble(5, b.getHargaJual());
            ps.setInt(6, b.getStok());
            ps.setInt(7, b.getStokMinimum());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menambah barang: " + b.getIdBarang(), e);
        }
        return false;
    }

    /**
     * Mengupdate data barang.
     *
     * @param b objek Barang dengan data terbaru
     * @return true jika berhasil, false jika gagal
     */
    public boolean update(Barang b) {
        String sql = "UPDATE tb_barang SET id_kategori = ?, nama_barang = ?, satuan = ?, "
                   + "harga_jual = ?, stok = ?, stok_minimum = ? WHERE id_barang = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, b.getIdKategori());
            ps.setString(2, b.getNamaBarang());
            ps.setString(3, b.getSatuan());
            ps.setDouble(4, b.getHargaJual());
            ps.setInt(5, b.getStok());
            ps.setInt(6, b.getStokMinimum());
            ps.setString(7, b.getIdBarang());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengupdate barang: " + b.getIdBarang(), e);
        }
        return false;
    }

    /**
     * Menghapus barang berdasarkan ID.
     *
     * @param id ID barang yang akan dihapus (format BRG001)
     * @return true jika berhasil, false jika gagal
     */
    public boolean delete(String id) {
        String sql = "DELETE FROM tb_barang WHERE id_barang = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menghapus barang: " + id, e);
        }
        return false;
    }

    /**
     * Mengambil satu barang berdasarkan ID, termasuk nama kategori.
     *
     * @param id ID barang yang dicari (format BRG001)
     * @return objek Barang jika ditemukan, null jika tidak
     */
    public Barang getById(String id) {
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b "
                   + "LEFT JOIN tb_kategori k ON b.id_kategori = k.id_kategori "
                   + "WHERE b.id_barang = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBarang(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil barang: " + id, e);
        }
        return null;
    }

    /**
     * Generate ID barang berikutnya secara otomatis.
     * Format: BRG001, BRG002, BRG003, dst.
     * Mengambil MAX(id_barang) lalu increment bagian numeriknya.
     *
     * @return ID barang baru yang unik
     */
    public String generateId() {
        String sql = "SELECT MAX(id_barang) AS max_id FROM tb_barang";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                String maxId = rs.getString("max_id");
                if (maxId != null) {
                    // Parse bagian numerik dari ID (misal BRG005 -> 5)
                    int numericPart = Integer.parseInt(maxId.substring(3));
                    int nextNumber = numericPart + 1;
                    // Format dengan leading zeros 3 digit: BRG006
                    return String.format("BRG%03d", nextNumber);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat generate ID barang", e);
        }
        // Jika belum ada data atau terjadi error, mulai dari BRG001
        return "BRG001";
    }

    /**
     * Alias untuk generateId
     */
    public String generateNewId() {
        return generateId();
    }

    /**
     * Mengambil daftar barang berdasarkan kategori tertentu.
     *
     * @param idKategori ID kategori untuk filter
     * @return daftar barang dalam kategori tersebut
     */
    public List<Barang> getByKategori(int idKategori) {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b "
                   + "LEFT JOIN tb_kategori k ON b.id_kategori = k.id_kategori "
                   + "WHERE b.id_kategori = ? ORDER BY b.id_barang ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idKategori);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Barang b = mapResultSetToBarang(rs);
                    list.add(b);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil barang by kategori: " + idKategori, e);
        }
        return list;
    }

    /**
     * Mencari barang berdasarkan keyword.
     * Pencarian dilakukan pada kolom id_barang, nama_barang, dan satuan.
     *
     * @param keyword kata kunci pencarian
     * @return daftar barang yang cocok
     */
    public List<Barang> search(String keyword) {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b "
                   + "LEFT JOIN tb_kategori k ON b.id_kategori = k.id_kategori "
                   + "WHERE b.id_barang LIKE ? OR b.nama_barang LIKE ? OR b.satuan LIKE ? "
                   + "ORDER BY b.id_barang ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Barang b = mapResultSetToBarang(rs);
                    list.add(b);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mencari barang: " + keyword, e);
        }
        return list;
    }

    /**
     * Mengupdate stok barang (mengurangi sejumlah tertentu).
     * Method ini menerima Connection eksternal untuk mendukung transaksi database.
     * PENTING: Tidak menutup connection karena dikelola oleh pemanggil (caller).
     *
     * @param idBarang     ID barang yang stoknya akan dikurangi
     * @param jumlahKurang jumlah pengurangan stok
     * @param conn         Connection database eksternal (untuk transaksi)
     * @return true jika berhasil, false jika gagal
     */
    public boolean updateStok(String idBarang, int jumlahKurang, Connection conn) {
        String sql = "UPDATE tb_barang SET stok = stok - ? WHERE id_barang = ? AND stok >= ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlahKurang);
            ps.setString(2, idBarang);
            ps.setInt(3, jumlahKurang); // Pastikan stok cukup sebelum dikurangi

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengupdate stok barang: " + idBarang, e);
        }
        return false;
    }

    /**
     * Menghitung total jumlah barang yang terdaftar di database.
     *
     * @return jumlah total barang
     */
    public int getTotalBarang() {
        String sql = "SELECT COUNT(*) AS total FROM tb_barang";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menghitung total barang", e);
        }
        return 0;
    }

    /**
     * Mengambil daftar barang yang stoknya menipis (stok <= stok_minimum).
     * Digunakan untuk notifikasi peringatan stok rendah.
     *
     * @return daftar barang dengan stok menipis
     */
    public List<Barang> getStokMenipis() {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b "
                   + "LEFT JOIN tb_kategori k ON b.id_kategori = k.id_kategori "
                   + "WHERE b.stok <= b.stok_minimum ORDER BY b.stok ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Barang b = mapResultSetToBarang(rs);
                list.add(b);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil barang stok menipis", e);
        }
        return list;
    }

    /**
     * Helper method untuk mapping ResultSet ke objek Barang.
     * Mengurangi duplikasi kode pada semua method yang membaca data barang.
     *
     * @param rs ResultSet yang sudah diposisikan pada baris yang valid
     * @return objek Barang yang sudah terisi data
     * @throws SQLException jika terjadi error saat membaca ResultSet
     */
    private Barang mapResultSetToBarang(ResultSet rs) throws SQLException {
        Barang b = new Barang();
        b.setIdBarang(rs.getString("id_barang"));
        b.setIdKategori(rs.getInt("id_kategori"));
        b.setNamaBarang(rs.getString("nama_barang"));
        b.setSatuan(rs.getString("satuan"));
        b.setHargaJual(rs.getDouble("harga_jual"));
        b.setStok(rs.getInt("stok"));
        b.setStokMinimum(rs.getInt("stok_minimum"));
        b.setNamaKategori(rs.getString("nama_kategori"));
        return b;
    }
}
