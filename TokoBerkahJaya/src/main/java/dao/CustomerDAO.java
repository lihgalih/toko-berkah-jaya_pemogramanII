package dao;

import config.DatabaseConnection;
import model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object untuk tabel tb_customer.
 * Menangani operasi CRUD customer dengan auto-generate ID format CUS001.
 */
public class CustomerDAO {

    private static final Logger LOGGER = Logger.getLogger(CustomerDAO.class.getName());

    /**
     * Mengambil semua data customer dari database.
     *
     * @return daftar semua customer
     */
    public List<Customer> getAll() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_customer ORDER BY id_customer ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Customer c = new Customer();
                c.setIdCustomer(rs.getString("id_customer"));
                c.setNamaCustomer(rs.getString("nama_customer"));
                c.setAlamat(rs.getString("alamat"));
                c.setTelepon(rs.getString("telepon"));
                list.add(c);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil semua data customer", e);
        }
        return list;
    }

    /**
     * Menambahkan customer baru ke database.
     *
     * @param c objek Customer yang akan ditambahkan
     * @return true jika berhasil, false jika gagal
     */
    public boolean insert(Customer c) {
        String sql = "INSERT INTO tb_customer (id_customer, nama_customer, alamat, telepon) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getIdCustomer());
            ps.setString(2, c.getNamaCustomer());
            ps.setString(3, c.getAlamat());
            ps.setString(4, c.getTelepon());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menambah customer: " + c.getIdCustomer(), e);
        }
        return false;
    }

    /**
     * Mengupdate data customer.
     *
     * @param c objek Customer dengan data terbaru
     * @return true jika berhasil, false jika gagal
     */
    public boolean update(Customer c) {
        String sql = "UPDATE tb_customer SET nama_customer = ?, alamat = ?, telepon = ? WHERE id_customer = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getNamaCustomer());
            ps.setString(2, c.getAlamat());
            ps.setString(3, c.getTelepon());
            ps.setString(4, c.getIdCustomer());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengupdate customer: " + c.getIdCustomer(), e);
        }
        return false;
    }

    /**
     * Menghapus customer berdasarkan ID.
     *
     * @param id ID customer yang akan dihapus (format CUS001)
     * @return true jika berhasil, false jika gagal
     */
    public boolean delete(String id) {
        String sql = "DELETE FROM tb_customer WHERE id_customer = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menghapus customer: " + id, e);
        }
        return false;
    }

    /**
     * Mengambil satu customer berdasarkan ID.
     *
     * @param id ID customer yang dicari (format CUS001)
     * @return objek Customer jika ditemukan, null jika tidak
     */
    public Customer getById(String id) {
        String sql = "SELECT * FROM tb_customer WHERE id_customer = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Customer c = new Customer();
                    c.setIdCustomer(rs.getString("id_customer"));
                    c.setNamaCustomer(rs.getString("nama_customer"));
                    c.setAlamat(rs.getString("alamat"));
                    c.setTelepon(rs.getString("telepon"));
                    return c;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil customer: " + id, e);
        }
        return null;
    }

    /**
     * Generate ID customer berikutnya secara otomatis.
     * Format: CUS001, CUS002, CUS003, dst.
     * Mengambil MAX(id_customer) lalu increment bagian numeriknya.
     *
     * @return ID customer baru yang unik
     */
    public String generateId() {
        String sql = "SELECT MAX(id_customer) AS max_id FROM tb_customer";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                String maxId = rs.getString("max_id");
                if (maxId != null) {
                    // Parse bagian numerik dari ID (misal CUS005 -> 5)
                    int numericPart = Integer.parseInt(maxId.substring(3));
                    int nextNumber = numericPart + 1;
                    // Format dengan leading zeros 3 digit: CUS006
                    return String.format("CUS%03d", nextNumber);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat generate ID customer", e);
        }
        // Jika belum ada data atau terjadi error, mulai dari CUS001
        return "CUS001";
    }

    /**
     * Mencari customer berdasarkan keyword.
     * Pencarian dilakukan pada kolom nama_customer, alamat, dan telepon.
     *
     * @param keyword kata kunci pencarian
     * @return daftar customer yang cocok
     */
    public List<Customer> search(String keyword) {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_customer WHERE nama_customer LIKE ? OR alamat LIKE ? OR telepon LIKE ? ORDER BY id_customer ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Customer c = new Customer();
                    c.setIdCustomer(rs.getString("id_customer"));
                    c.setNamaCustomer(rs.getString("nama_customer"));
                    c.setAlamat(rs.getString("alamat"));
                    c.setTelepon(rs.getString("telepon"));
                    list.add(c);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mencari customer: " + keyword, e);
        }
        return list;
    }

    /**
     * Menghitung total jumlah customer.
     *
     * @return int total customer
     */
    public int getTotalCustomer() {
        String sql = "SELECT COUNT(*) AS total FROM tb_customer";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menghitung total customer", e);
        }
        return 0;
    }
}
