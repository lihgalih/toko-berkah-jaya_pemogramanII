package dao;

import config.DatabaseConnection;
import model.Kategori;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object untuk tabel tb_kategori.
 * Menangani operasi CRUD kategori barang.
 */
public class KategoriDAO {

    private static final Logger LOGGER = Logger.getLogger(KategoriDAO.class.getName());

    /**
     * Mengambil semua data kategori dari database.
     *
     * @return daftar semua kategori
     */
    public List<Kategori> getAll() {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_kategori ORDER BY id_kategori ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Kategori k = new Kategori();
                k.setIdKategori(rs.getInt("id_kategori"));
                k.setNamaKategori(rs.getString("nama_kategori"));
                list.add(k);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil semua data kategori", e);
        }
        return list;
    }

    /**
     * Menambahkan kategori baru ke database.
     *
     * @param k objek Kategori yang akan ditambahkan
     * @return true jika berhasil, false jika gagal
     */
    public boolean insert(Kategori k) {
        String sql = "INSERT INTO tb_kategori (nama_kategori) VALUES (?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, k.getNamaKategori());
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menambah kategori: " + k.getNamaKategori(), e);
        }
        return false;
    }

    /**
     * Mengupdate data kategori.
     *
     * @param k objek Kategori dengan data terbaru
     * @return true jika berhasil, false jika gagal
     */
    public boolean update(Kategori k) {
        String sql = "UPDATE tb_kategori SET nama_kategori = ? WHERE id_kategori = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, k.getNamaKategori());
            ps.setInt(2, k.getIdKategori());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengupdate kategori id: " + k.getIdKategori(), e);
        }
        return false;
    }

    /**
     * Menghapus kategori berdasarkan ID.
     *
     * @param id ID kategori yang akan dihapus
     * @return true jika berhasil, false jika gagal
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM tb_kategori WHERE id_kategori = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menghapus kategori id: " + id, e);
        }
        return false;
    }

    /**
     * Mengambil satu kategori berdasarkan ID.
     *
     * @param id ID kategori yang dicari
     * @return objek Kategori jika ditemukan, null jika tidak
     */
    public Kategori getById(int id) {
        String sql = "SELECT * FROM tb_kategori WHERE id_kategori = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Kategori k = new Kategori();
                    k.setIdKategori(rs.getInt("id_kategori"));
                    k.setNamaKategori(rs.getString("nama_kategori"));
                    return k;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil kategori id: " + id, e);
        }
        return null;
    }

    /**
     * Mengambil nama kategori berdasarkan ID.
     *
     * @param id ID kategori
     * @return String nama kategori
     */
    public String getNamaKategoriById(int id) {
        Kategori k = getById(id);
        return k != null ? k.getNamaKategori() : "Unknown";
    }
}
