package utils;

import model.User;

/**
 * SessionManager - Singleton pattern untuk menyimpan data user yang sedang login.
 * 
 * Menyediakan akses global ke informasi sesi user aktif,
 * termasuk pengecekan role (ADMIN/KASIR) dan status login.
 * 
 * @author POS Toko Berkah Jaya
 */
public class SessionManager {

    // Instance user yang sedang login (null jika belum login)
    private static User currentUser = null;

    // Private constructor — mencegah instansiasi langsung
    private SessionManager() {
        // Utility class, tidak boleh diinstansiasi
    }

    /**
     * Menyimpan data user yang berhasil login ke dalam sesi.
     * 
     * @param user objek User yang berhasil terotentikasi
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
        if (user != null) {
            AppLogger.info("Session dimulai untuk user: " + user.getUsername() 
                    + " [" + user.getLevel() + "]");
        }
    }

    /**
     * Mengambil objek User yang sedang login.
     * 
     * @return objek User aktif, atau null jika belum login
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Menghapus semua data sesi (logout).
     * Mengembalikan currentUser ke null.
     */
    public static void clearSession() {
        if (currentUser != null) {
            AppLogger.info("Session dihapus untuk user: " + currentUser.getUsername());
        }
        currentUser = null;
    }

    /**
     * Mengecek apakah user yang login memiliki level ADMIN.
     * 
     * @return true jika user aktif adalah ADMIN
     */
    public static boolean isAdmin() {
        return currentUser != null 
                && "ADMIN".equalsIgnoreCase(currentUser.getLevel());
    }

    /**
     * Mengecek apakah user yang login memiliki level KASIR.
     * 
     * @return true jika user aktif adalah KASIR
     */
    public static boolean isKasir() {
        return currentUser != null 
                && "KASIR".equalsIgnoreCase(currentUser.getLevel());
    }

    /**
     * Mengecek apakah ada user yang sedang login.
     * 
     * @return true jika sesi aktif (user tidak null)
     */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Mengambil ID user yang sedang login.
     * 
     * @return id_user atau -1 jika belum login
     */
    public static int getIdUser() {
        return currentUser != null ? currentUser.getIdUser() : -1;
    }

    /**
     * Mengambil username user yang sedang login.
     * 
     * @return username atau string kosong jika belum login
     */
    public static String getUsername() {
        return currentUser != null ? currentUser.getUsername() : "";
    }

    /**
     * Mengambil nama lengkap user yang sedang login.
     * 
     * @return nama_lengkap atau string kosong jika belum login
     */
    public static String getNamaLengkap() {
        return currentUser != null ? currentUser.getNamaLengkap() : "";
    }

    /**
     * Mengambil level/role user yang sedang login.
     * 
     * @return level (ADMIN/KASIR) atau string kosong jika belum login
     */
    public static String getLevel() {
        return currentUser != null ? currentUser.getLevel() : "";
    }
}
