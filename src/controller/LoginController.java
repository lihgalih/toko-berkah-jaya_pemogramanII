package controller;

import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.User;
import service.AuthService;
import utils.AlertUtil;
import utils.AppLogger;
import utils.SessionManager;
import dao.LogActivityDAO;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller untuk halaman Login.
 * Menangani autentikasi user dengan validasi input,
 * animasi shake pada error, dan keyboard shortcut.
 */
public class LoginController implements Initializable {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Button btnLogin;

    @FXML
    private Label lblError;

    @FXML
    private VBox loginCard; // Container utama form login untuk animasi shake

    // Service dan DAO
    private final AuthService authService = new AuthService();
    private final LogActivityDAO logActivityDAO = new LogActivityDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Sembunyikan label error saat pertama kali
        lblError.setVisible(false);
        lblError.setManaged(false);

        // Handler Enter key pada password field untuk trigger login
        txtPassword.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleLogin();
            }
        });

        // Handler Enter key pada username field untuk pindah ke password
        txtUsername.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                txtPassword.requestFocus();
            }
        });

        // Handler klik tombol login
        btnLogin.setOnAction(event -> handleLogin());

        // Fokus ke username saat pertama kali
        txtUsername.requestFocus();
    }

    /**
     * Handler untuk proses login.
     * Validasi input, autentikasi, dan navigasi ke dashboard.
     */
    @FXML
    private void handleLogin() {
        // Reset error label
        lblError.setVisible(false);
        lblError.setManaged(false);

        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        // Validasi input tidak boleh kosong
        if (username.isEmpty() || password.isEmpty()) {
            showError("Username dan password harus diisi!");
            return;
        }

        try {
            // Autentikasi menggunakan AuthService
            User user = authService.login(username, password);

            if (user != null) {
                // Login berhasil - simpan session
                SessionManager.setCurrentUser(user);

                // Log aktivitas login
                logActivityDAO.insert(user.getIdUser(), "LOGIN",
                        "User " + user.getUsername() + " berhasil login sebagai " + user.getLevel());

                AppLogger.info("User " + user.getUsername() + " berhasil login");

                // Buka halaman dashboard
                openDashboard();
            } else {
                // Login gagal
                showError("Username atau password salah!");
                txtPassword.clear();
                txtPassword.requestFocus();
            }
        } catch (Exception e) {
            AppLogger.error("Error saat proses login: " + e.getMessage(), e);
            showError("Terjadi kesalahan sistem. Silakan coba lagi.");
        }
    }

    /**
     * Menampilkan pesan error dengan animasi shake pada login card.
     *
     * @param message Pesan error yang ditampilkan
     */
    private void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
        lblError.setManaged(true);

        // Animasi shake pada login card
        playShakeAnimation();
    }

    /**
     * Animasi shake (goyang kiri-kanan) pada login card
     * untuk memberikan feedback visual saat login gagal.
     */
    private void playShakeAnimation() {
        if (loginCard == null) return;

        TranslateTransition shake = new TranslateTransition(Duration.millis(50), loginCard);
        shake.setFromX(0);
        shake.setToX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.setOnFinished(event -> loginCard.setTranslateX(0));
        shake.play();
    }

    /**
     * Membuka halaman Dashboard dan menutup halaman Login.
     */
    private void openDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Dashboard.fxml"));
            Parent dashboardRoot = loader.load();

            // Buat stage baru untuk dashboard
            Stage dashboardStage = new Stage();
            dashboardStage.setTitle("POS Toko Berkah Jaya - Dashboard");
            dashboardStage.setScene(new Scene(dashboardRoot));
            dashboardStage.setMaximized(true);
            dashboardStage.setMinWidth(1200);
            dashboardStage.setMinHeight(700);
            dashboardStage.centerOnScreen();
            dashboardStage.show();

            // Tutup login stage
            Stage loginStage = (Stage) btnLogin.getScene().getWindow();
            loginStage.close();
        } catch (IOException e) {
            AppLogger.error("Gagal membuka halaman dashboard: " + e.getMessage(), e);
            AlertUtil.showError("Error", "Gagal membuka dashboard. Silakan coba lagi.");
        }
    }
}
