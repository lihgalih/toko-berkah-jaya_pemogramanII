package config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DatabaseConnection - Singleton class untuk mengelola koneksi database MySQL.
 * 
 * Membaca konfigurasi dari file config.properties dan menyediakan
 * koneksi JDBC ke database MySQL.
 * 
 * Penggunaan:
 *   Connection conn = DatabaseConnection.getConnection();
 *   // ... gunakan koneksi ...
 *   DatabaseConnection.closeConnection(conn);
 */
public class DatabaseConnection {

    // Logger untuk mencatat error dan info koneksi database
    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());

    // Properties yang dimuat dari config.properties
    private static final Properties properties = new Properties();

    // JDBC URL yang dibangun dari properties
    private static String jdbcUrl;

    // Username dan password database
    private static String dbUser;
    private static String dbPassword;

    // Path ke MySQL bin directory (untuk backup/restore)
    private static String mysqlBinPath;

    // Static initializer - memuat konfigurasi saat class pertama kali diakses
    static {
        loadConfiguration();
    }

    // Private constructor - mencegah instansiasi dari luar (Singleton pattern)
    private DatabaseConnection() {
        // Tidak bisa diinstansiasi
    }

    /**
     * Memuat konfigurasi dari file config.properties.
     * File harus berada di classpath (src/config/config.properties).
     */
    private static void loadConfiguration() {
        try (InputStream input = DatabaseConnection.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                LOGGER.log(Level.SEVERE, "File config.properties tidak ditemukan di classpath!");
                // Gunakan default values sebagai fallback
                jdbcUrl = "jdbc:mysql://localhost:3306/db_toko_berkah_jaya?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
                dbUser = "root";
                dbPassword = "";
                mysqlBinPath = "C:/Program Files/MySQL/MySQL Server 8.0/bin";
                return;
            }

            // Muat properties dari file
            properties.load(input);

            // Baca konfigurasi database
            String host = properties.getProperty("db.host", "localhost");
            String port = properties.getProperty("db.port", "3306");
            String dbName = properties.getProperty("db.name", "db_toko_berkah_jaya");
            dbUser = properties.getProperty("db.user", "root");
            dbPassword = properties.getProperty("db.password", "");

            // Bangun JDBC URL
            jdbcUrl = String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true",
                host, port, dbName
            );

            // Baca path MySQL bin
            mysqlBinPath = properties.getProperty("mysql.bin.path", "C:/Program Files/MySQL/MySQL Server 8.0/bin");

            LOGGER.log(Level.INFO, "Konfigurasi database berhasil dimuat. URL: {0}", jdbcUrl);

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Gagal memuat file config.properties: " + e.getMessage(), e);
            // Set default values sebagai fallback jika gagal membaca file
            jdbcUrl = "jdbc:mysql://localhost:3306/db_toko_berkah_jaya?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
            dbUser = "root";
            dbPassword = "";
            mysqlBinPath = "C:/Program Files/MySQL/MySQL Server 8.0/bin";
        }
    }

    /**
     * Mendapatkan koneksi baru ke database MySQL.
     * Setiap pemanggilan membuat koneksi baru - caller bertanggung jawab
     * untuk menutup koneksi setelah selesai digunakan.
     *
     * @return Connection objek koneksi database
     * @throws SQLException jika gagal membuat koneksi
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Pastikan driver MySQL tersedia di classpath
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC Driver tidak ditemukan! Pastikan mysql-connector-j ada di classpath.", e);
            throw new SQLException("MySQL JDBC Driver tidak ditemukan.", e);
        }

        try {
            Connection connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);
            LOGGER.log(Level.FINE, "Koneksi database berhasil dibuat.");
            return connection;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Gagal membuat koneksi ke database: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Menutup koneksi database dengan aman.
     * Mengecek apakah koneksi tidak null dan belum ditutup sebelum menutup.
     *
     * @param conn koneksi yang akan ditutup
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    LOGGER.log(Level.FINE, "Koneksi database berhasil ditutup.");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Gagal menutup koneksi database: " + e.getMessage(), e);
            }
        }
    }

    /**
     * Mendapatkan path ke direktori bin MySQL.
     * Digunakan untuk fitur backup dan restore database.
     *
     * @return String path ke direktori bin MySQL
     */
    public static String getMysqlBinPath() {
        return mysqlBinPath;
    }

    /**
     * Mendapatkan nama aplikasi dari konfigurasi.
     *
     * @return String nama aplikasi
     */
    public static String getAppName() {
        return properties.getProperty("app.name", "POS TOKO BERKAH JAYA");
    }

    /**
     * Mendapatkan versi aplikasi dari konfigurasi.
     *
     * @return String versi aplikasi
     */
    public static String getAppVersion() {
        return properties.getProperty("app.version", "1.0.0");
    }

    /**
     * Menguji apakah koneksi database dapat dibuat.
     * Berguna untuk health check atau verifikasi konfigurasi.
     *
     * @return true jika koneksi berhasil, false jika gagal
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Test koneksi database gagal: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Mendapatkan username database dari konfigurasi.
     *
     * @return String dbUser
     */
    public static String getDbUser() {
        return dbUser;
    }

    /**
     * Mendapatkan password database dari konfigurasi.
     *
     * @return String dbPassword
     */
    public static String getDbPassword() {
        return dbPassword;
    }
}
