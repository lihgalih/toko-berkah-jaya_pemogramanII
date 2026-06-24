package dao;

import config.DatabaseConnection;
import model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object untuk tabel tb_user.
 * Menangani operasi CRUD user dan autentikasi login dengan BCrypt.
 */
public class UserDAO {

    private static final Logger LOGGER = Logger.getLogger(UserDAO.class.getName());

    /**
     * Autentikasi login user.
     * Mencari user berdasarkan username, lalu memverifikasi password dengan BCrypt.
     *
     * @param username username yang diinput
     * @param password password plain text yang diinput
     * @return objek User jika login berhasil, null jika gagal
     */
    public User login(String username, String password) {
        String sql = "SELECT * FROM tb_user WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashedPassword = rs.getString("password");
                    // Verifikasi password dengan BCrypt
                    if (BCrypt.checkpw(password, hashedPassword)) {
                        User user = new User();
                        user.setIdUser(rs.getInt("id_user"));
                        user.setUsername(rs.getString("username"));
                        user.setPassword(hashedPassword);
                        user.setNamaLengkap(rs.getString("nama_lengkap"));
                        user.setLevel(rs.getString("level"));
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat login user: " + username, e);
        }
        return null;
    }

    /**
     * Mengambil semua data user dari database.
     *
     * @return daftar semua user
     */
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM tb_user ORDER BY id_user ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User();
                user.setIdUser(rs.getInt("id_user"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setNamaLengkap(rs.getString("nama_lengkap"));
                user.setLevel(rs.getString("level"));
                users.add(user);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil semua data user", e);
        }
        return users;
    }

    /**
     * Menambahkan user baru ke database.
     * Password akan di-hash menggunakan BCrypt sebelum disimpan.
     *
     * @param user objek User yang akan ditambahkan (password dalam plain text)
     * @return true jika berhasil, false jika gagal
     */
    public boolean insert(User user) {
        String sql = "INSERT INTO tb_user (username, password, nama_lengkap, level) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            // Hash password dengan BCrypt sebelum disimpan
            String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
            ps.setString(2, hashedPassword);
            ps.setString(3, user.getNamaLengkap());
            ps.setString(4, user.getLevel());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menambah user: " + user.getUsername(), e);
        }
        return false;
    }

    /**
     * Mengupdate data user (tanpa mengubah password).
     * Hanya mengubah username, nama_lengkap, dan level.
     *
     * @param user objek User dengan data terbaru
     * @return true jika berhasil, false jika gagal
     */
    public boolean update(User user) {
        String sql = "UPDATE tb_user SET username = ?, nama_lengkap = ?, level = ? WHERE id_user = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getNamaLengkap());
            ps.setString(3, user.getLevel());
            ps.setInt(4, user.getIdUser());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengupdate user id: " + user.getIdUser(), e);
        }
        return false;
    }

    /**
     * Mengupdate password user.
     * Password baru akan di-hash menggunakan BCrypt.
     *
     * @param idUser    ID user yang passwordnya akan diubah
     * @param newPassword password baru dalam plain text
     * @return true jika berhasil, false jika gagal
     */
    public boolean updatePassword(int idUser, String newPassword) {
        String sql = "UPDATE tb_user SET password = ? WHERE id_user = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            ps.setString(1, hashedPassword);
            ps.setInt(2, idUser);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengupdate password user id: " + idUser, e);
        }
        return false;
    }

    /**
     * Menghapus user berdasarkan ID.
     *
     * @param idUser ID user yang akan dihapus
     * @return true jika berhasil, false jika gagal
     */
    public boolean delete(int idUser) {
        String sql = "DELETE FROM tb_user WHERE id_user = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUser);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menghapus user id: " + idUser, e);
        }
        return false;
    }

    /**
     * Mengecek apakah username sudah digunakan oleh user lain.
     *
     * @param username username yang akan dicek
     * @return true jika username sudah ada, false jika belum
     */
    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM tb_user WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengecek username: " + username, e);
        }
        return false;
    }

    /**
     * Mengecek apakah username sudah digunakan oleh user lain,
     * kecuali user dengan ID tertentu (untuk keperluan edit/update).
     *
     * @param username username yang akan dicek
     * @param idUser   ID user yang dikecualikan dari pengecekan
     * @return true jika username sudah ada (selain milik user ini), false jika tidak
     */
    public boolean isUsernameExistsExcept(String username, int idUser) {
        String sql = "SELECT COUNT(*) FROM tb_user WHERE username = ? AND id_user != ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setInt(2, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengecek username (except): " + username, e);
        }
        return false;
    }
}
