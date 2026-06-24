package service;

import dao.LogActivityDAO;
import dao.UserDAO;
import model.User;
import utils.SessionManager;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service layer untuk autentikasi pengguna.
 * Mengkoordinasikan proses login/logout dengan SessionManager dan pencatatan log aktivitas.
 */
public class AuthService {

    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());

    private final UserDAO userDAO;
    private final LogActivityDAO logActivityDAO;

    /**
     * Constructor dengan dependency injection.
     */
    public AuthService() {
        this.userDAO = new UserDAO();
        this.logActivityDAO = new LogActivityDAO();
    }

    /**
     * Melakukan proses login user.
     * Jika autentikasi berhasil, menyimpan data user ke SessionManager dan mencatat log.
     *
     * @param username username yang diinput
     * @param password password plain text yang diinput
     * @return objek User jika login berhasil, null jika gagal
     */
    public User login(String username, String password) {
        try {
            User user = userDAO.login(username, password);

            if (user != null) {
                // Simpan session user yang sedang login
                SessionManager.setCurrentUser(user);

                // Catat log aktivitas login
                logActivityDAO.log(user.getIdUser(), "LOGIN",
                        "User " + user.getNamaLengkap() + " berhasil login sebagai " + user.getLevel());

                LOGGER.log(Level.INFO, "Login berhasil: {0} ({1})",
                        new Object[]{user.getUsername(), user.getLevel()});
            } else {
                LOGGER.log(Level.WARNING, "Login gagal untuk username: {0}", username);
            }

            return user;

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saat proses login: " + username, e);
            return null;
        }
    }

    /**
     * Melakukan proses logout user.
     * Mencatat log aktivitas sebelum menghapus session.
     */
    public void logout() {
        try {
            User currentUser = SessionManager.getCurrentUser();

            if (currentUser != null) {
                // Catat log aktivitas logout sebelum clear session
                logActivityDAO.log(currentUser.getIdUser(), "LOGOUT",
                        "User " + currentUser.getNamaLengkap() + " logout dari sistem");

                LOGGER.log(Level.INFO, "Logout berhasil: {0}", currentUser.getUsername());
            }

            // Hapus session
            SessionManager.clearSession();

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saat proses logout", e);
            // Tetap clear session meskipun terjadi error pencatatan log
            SessionManager.clearSession();
        }
    }

    /**
     * Mengecek apakah user yang sedang login memiliki role ADMIN.
     *
     * @return true jika user saat ini adalah ADMIN, false jika KASIR atau tidak ada session
     */
    public boolean isAdmin() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            return "ADMIN".equalsIgnoreCase(currentUser.getLevel());
        }
        return false;
    }
}
