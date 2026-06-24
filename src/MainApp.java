import javafx.application.Application;
import javafx.application.Platform;
import javafx.animation.PauseTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * MainApp - Kelas utama aplikasi POS Toko Berkah Jaya.
 * 
 * Alur startup:
 * 1. Menampilkan SplashScreen selama 3 detik
 * 2. Setelah 3 detik, transisi ke halaman Login
 * 3. Setelah login berhasil, masuk ke Dashboard utama
 * 
 * Fitur:
 * - Global exception handler untuk menangkap error yang tidak tertangani
 * - Centralized CSS styling dari style.css
 * - Window dimensions: 1280x720, resizable
 */
public class MainApp extends Application {

    // Logger untuk mencatat aktivitas dan error aplikasi
    private static final Logger LOGGER = Logger.getLogger(MainApp.class.getName());

    // Konstanta dimensi window
    private static final double WINDOW_WIDTH = 1280;
    private static final double WINDOW_HEIGHT = 720;

    // Judul aplikasi
    private static final String APP_TITLE = "POS TOKO BERKAH JAYA";

    // Durasi splash screen (dalam detik)
    private static final double SPLASH_DURATION_SECONDS = 3.0;

    // Referensi ke primary stage agar bisa diakses dari controller lain
    private static Stage primaryStage;

    /**
     * Mendapatkan referensi ke primary stage.
     * Digunakan oleh controller untuk navigasi antar scene.
     *
     * @return Stage primary stage aplikasi
     */
    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // Setup global exception handler
        setupGlobalExceptionHandler();

        try {
            // Tampilkan splash screen terlebih dahulu
            showSplashScreen(stage);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Gagal memulai aplikasi: " + e.getMessage(), e);
            Platform.exit();
        }
    }

    /**
     * Menampilkan splash screen dan mengatur transisi ke login.
     * Splash screen ditampilkan tanpa dekorasi window (undecorated)
     * selama SPLASH_DURATION_SECONDS detik, kemudian otomatis
     * berpindah ke halaman Login.
     *
     * @param stage primary stage
     * @throws IOException jika file FXML tidak ditemukan
     */
    private void showSplashScreen(Stage stage) throws IOException {
        // Muat FXML splash screen
        URL splashUrl = getClass().getResource("/view/SplashScreen.fxml");
        if (splashUrl == null) {
            LOGGER.log(Level.WARNING, "SplashScreen.fxml tidak ditemukan, langsung ke Login.");
            showLoginScreen(stage);
            return;
        }

        Parent splashRoot = FXMLLoader.load(splashUrl);
        Scene splashScene = new Scene(splashRoot);

        // Terapkan CSS jika tersedia
        applyCss(splashScene);

        // Konfigurasi stage untuk splash screen (tanpa dekorasi)
        stage.setScene(splashScene);
        stage.setTitle(APP_TITLE);
        stage.setResizable(false);
        stage.centerOnScreen();

        // Coba set icon aplikasi jika tersedia
        loadAppIcon(stage);

        stage.show();

        LOGGER.log(Level.INFO, "Splash screen ditampilkan. Menunggu {0} detik...",
                SPLASH_DURATION_SECONDS);

        // Timer untuk transisi dari splash ke login
        PauseTransition splashPause = new PauseTransition(Duration.seconds(SPLASH_DURATION_SECONDS));
        splashPause.setOnFinished(event -> {
            try {
                showLoginScreen(stage);
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "Gagal memuat halaman Login: " + e.getMessage(), e);
                Platform.exit();
            }
        });
        splashPause.play();
    }

    /**
     * Menampilkan halaman login setelah splash screen selesai.
     * Mengubah stage dari undecorated menjadi decorated dan resizable.
     *
     * @param stage primary stage
     * @throws IOException jika file FXML tidak ditemukan
     */
    private void showLoginScreen(Stage stage) throws IOException {
        URL loginUrl = getClass().getResource("/view/Login.fxml");
        if (loginUrl == null) {
            LOGGER.log(Level.SEVERE, "Login.fxml tidak ditemukan! Aplikasi tidak bisa melanjutkan.");
            Platform.exit();
            return;
        }

        Parent loginRoot = FXMLLoader.load(loginUrl);
        Scene loginScene = new Scene(loginRoot, WINDOW_WIDTH, WINDOW_HEIGHT);

        // Terapkan CSS
        applyCss(loginScene);

        // Konfigurasi ulang stage untuk halaman login
        stage.setScene(loginScene);
        stage.setTitle(APP_TITLE);
        stage.setResizable(true);
        stage.setMinWidth(1024);
        stage.setMinHeight(600);
        stage.centerOnScreen();

        LOGGER.log(Level.INFO, "Halaman Login ditampilkan.");
    }

    /**
     * Menerapkan stylesheet CSS ke scene.
     * Mencari file style.css di resource /style/style.css.
     *
     * @param scene scene yang akan diberi CSS
     */
    private void applyCss(Scene scene) {
        URL cssUrl = getClass().getResource("/style/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
            LOGGER.log(Level.FINE, "CSS berhasil diterapkan.");
        } else {
            LOGGER.log(Level.WARNING, "File style.css tidak ditemukan di /style/style.css");
        }
    }

    /**
     * Memuat icon aplikasi jika tersedia.
     *
     * @param stage stage yang akan diberi icon
     */
    private void loadAppIcon(Stage stage) {
        try {
            URL iconUrl = getClass().getResource("/images/icon.png");
            if (iconUrl != null) {
                stage.getIcons().add(new Image(iconUrl.toExternalForm()));
                LOGGER.log(Level.FINE, "Icon aplikasi berhasil dimuat.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "Icon aplikasi tidak ditemukan, menggunakan icon default.");
        }
    }

    /**
     * Mengatur global exception handler untuk menangkap
     * semua exception yang tidak tertangani di thread manapun.
     * 
     * Ini mencegah aplikasi crash tanpa pesan error yang jelas.
     */
    private void setupGlobalExceptionHandler() {
        // Handler untuk thread non-JavaFX
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            LOGGER.log(Level.SEVERE,
                    "Uncaught exception di thread [" + thread.getName() + "]: " + throwable.getMessage(),
                    throwable);

            // Tampilkan dialog error di JavaFX thread
            Platform.runLater(() -> showErrorDialog(throwable));
        });

        LOGGER.log(Level.INFO, "Global exception handler telah diaktifkan.");
    }

    /**
     * Menampilkan dialog error sederhana menggunakan JavaFX Alert.
     * Dipanggil oleh global exception handler saat terjadi error yang tidak tertangani.
     *
     * @param throwable exception yang terjadi
     */
    private void showErrorDialog(Throwable throwable) {
        try {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR
            );
            alert.setTitle("Error Aplikasi");
            alert.setHeaderText("Terjadi kesalahan yang tidak terduga");
            alert.setContentText("Detail: " + throwable.getMessage() +
                    "\n\nSilakan hubungi administrator.");
            alert.showAndWait();
        } catch (Exception e) {
            // Jika dialog error juga gagal, log saja
            LOGGER.log(Level.SEVERE, "Gagal menampilkan dialog error: " + e.getMessage(), e);
        }
    }

    /**
     * Method yang dipanggil saat aplikasi ditutup.
     * Membersihkan resource yang digunakan.
     */
    @Override
    public void stop() {
        LOGGER.log(Level.INFO, "Aplikasi POS Toko Berkah Jaya ditutup.");
    }

    /**
     * Entry point aplikasi.
     *
     * @param args argumen command line
     */
    public static void main(String[] args) {
        LOGGER.log(Level.INFO, "Memulai aplikasi POS Toko Berkah Jaya...");
        launch(args);
    }
}
