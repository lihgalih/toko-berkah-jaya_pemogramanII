package dao;

import config.DatabaseConnection;
import model.LogActivity;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object untuk tabel tb_log_activity.
 * Mencatat dan mengambil log aktivitas pengguna dalam sistem.
 */
public class LogActivityDAO {

    private static final Logger LOGGER = Logger.getLogger(LogActivityDAO.class.getName());

    /**
     * Menambahkan log aktivitas baru ke database.
     *
     * @param log objek LogActivity yang akan disimpan
     * @return true jika berhasil, false jika gagal
     */
    public boolean insert(LogActivity log) {
        String sql = "INSERT INTO tb_log_activity (id_user, aktivitas, keterangan, waktu) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, log.getIdUser());
            ps.setString(2, log.getAktivitas());
            ps.setString(3, log.getKeterangan());
            ps.setTimestamp(4, Timestamp.valueOf(log.getWaktu()));

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menyimpan log aktivitas", e);
        }
        return false;
    }

    /**
     * Mengambil semua log aktivitas beserta nama user.
     * Menggunakan JOIN ke tb_user untuk mendapatkan nama_lengkap.
     * Diurutkan berdasarkan waktu terbaru (DESC).
     *
     * @return daftar semua log aktivitas
     */
    public List<LogActivity> getAll() {
        List<LogActivity> list = new ArrayList<>();
        String sql = "SELECT l.*, u.nama_lengkap FROM tb_log_activity l "
                   + "LEFT JOIN tb_user u ON l.id_user = u.id_user "
                   + "ORDER BY l.waktu DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                LogActivity log = mapResultSetToLogActivity(rs);
                list.add(log);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil semua log aktivitas", e);
        }
        return list;
    }

    /**
     * Mengambil log aktivitas berdasarkan user tertentu.
     * Diurutkan berdasarkan waktu terbaru (DESC).
     *
     * @param idUser ID user yang log-nya ingin diambil
     * @return daftar log aktivitas user tersebut
     */
    public List<LogActivity> getByUser(int idUser) {
        List<LogActivity> list = new ArrayList<>();
        String sql = "SELECT l.*, u.nama_lengkap FROM tb_log_activity l "
                   + "LEFT JOIN tb_user u ON l.id_user = u.id_user "
                   + "WHERE l.id_user = ? "
                   + "ORDER BY l.waktu DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUser);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LogActivity log = mapResultSetToLogActivity(rs);
                    list.add(log);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil log aktivitas user: " + idUser, e);
        }
        return list;
    }

    /**
     * Method kemudahan (convenience) untuk mencatat log aktivitas.
     * Membuat objek LogActivity secara otomatis dengan waktu saat ini, lalu menyimpannya.
     *
     * @param idUser      ID user yang melakukan aktivitas
     * @param aktivitas   jenis aktivitas (misal: "LOGIN", "TAMBAH BARANG")
     * @param keterangan  keterangan tambahan tentang aktivitas
     */
    public void log(int idUser, String aktivitas, String keterangan) {
        LogActivity logActivity = new LogActivity();
        logActivity.setIdUser(idUser);
        logActivity.setAktivitas(aktivitas);
        logActivity.setKeterangan(keterangan);
        logActivity.setWaktu(LocalDateTime.now());

        boolean result = insert(logActivity);
        if (!result) {
            LOGGER.log(Level.WARNING, "Gagal mencatat log aktivitas: {0} - {1}",
                    new Object[]{aktivitas, keterangan});
        }
    }

    /**
     * Alias untuk method log()
     */
    public void insert(int idUser, String aktivitas, String keterangan) {
        log(idUser, aktivitas, keterangan);
    }

    /**
     * Helper method untuk mapping ResultSet ke objek LogActivity.
     *
     * @param rs ResultSet yang sudah diposisikan pada baris yang valid
     * @return objek LogActivity yang sudah terisi data
     * @throws SQLException jika terjadi error saat membaca ResultSet
     */
    private LogActivity mapResultSetToLogActivity(ResultSet rs) throws SQLException {
        LogActivity log = new LogActivity();
        log.setIdLog(rs.getInt("id_log"));
        log.setIdUser(rs.getInt("id_user"));
        log.setAktivitas(rs.getString("aktivitas"));
        log.setKeterangan(rs.getString("keterangan"));
        log.setWaktu(rs.getTimestamp("waktu").toLocalDateTime());
        log.setNamaUser(rs.getString("nama_lengkap"));
        return log;
    }
}
