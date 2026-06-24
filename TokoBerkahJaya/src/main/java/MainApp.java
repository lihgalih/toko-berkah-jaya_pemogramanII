import javafx.application.Application;
import javafx.application.Platform;
import javafx.animation.PauseTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * MainApp - Kelas utama aplikasi POS Toko Berkah Jaya.
 */
public class MainApp extends Application {

    private static final Logger LOGGER = Logger.getLogger(MainApp.class.getName());

    private static final double WINDOW_WIDTH = 1280;
    private static final double WINDOW_HEIGHT = 720;
    private static final String APP_TITLE = "POS TOKO BERKAH JAYA";
    private static final double SPLASH_DURATION_SECONDS = 3.0;

    private static Stage primaryStage;

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        setupGlobalExceptionHandler();

        try {
            showSplashScreen(stage);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Gagal memulai aplikasi: " + e.getMessage(), e);
            Platform.exit();
        }
    }

    private void showSplashScreen(Stage stage) throws IOException {
        URL splashUrl = getClass().getResource("/view/SplashScreen.fxml");
        if (splashUrl == null) {
            LOGGER.log(Level.WARNING, "SplashScreen.fxml tidak ditemukan, langsung ke Login.");
            showLoginScreen(stage);
            return;
        }

        Parent splashRoot = FXMLLoader.load(splashUrl);
        Scene splashScene = new Scene(splashRoot);
        applyCss(splashScene);

        stage.setScene(splashScene);
        stage.setTitle(APP_TITLE);
        stage.setResizable(false);
        stage.centerOnScreen();
        
        stage.show();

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

    private void showLoginScreen(Stage stage) throws IOException {
        URL loginUrl = getClass().getResource("/view/Login.fxml");
        if (loginUrl == null) {
            LOGGER.log(Level.SEVERE, "Login.fxml tidak ditemukan! Aplikasi tidak bisa melanjutkan.");
            Platform.exit();
            return;
        }

        Parent loginRoot = FXMLLoader.load(loginUrl);
        Scene loginScene = new Scene(loginRoot, WINDOW_WIDTH, WINDOW_HEIGHT);
        applyCss(loginScene);

        stage.setScene(loginScene);
        stage.setTitle(APP_TITLE);
        stage.setResizable(true);
        stage.setMinWidth(1024);
        stage.setMinHeight(600);
        stage.centerOnScreen();

        LOGGER.log(Level.INFO, "Halaman Login ditampilkan.");
    }

    private void applyCss(Scene scene) {
        URL cssUrl = getClass().getResource("/style/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            LOGGER.log(Level.WARNING, "File style.css tidak ditemukan di /style/style.css");
        }
    }

    private void setupGlobalExceptionHandler() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            LOGGER.log(Level.SEVERE, "Uncaught exception di thread [" + thread.getName() + "]: " + throwable.getMessage(), throwable);
            Platform.runLater(() -> showErrorDialog(throwable));
        });
    }

    private void showErrorDialog(Throwable throwable) {
        try {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Error Aplikasi");
            alert.setHeaderText("Terjadi kesalahan yang tidak terduga");
            alert.setContentText("Detail: " + throwable.getMessage() + "\n\nSilakan hubungi administrator.");
            alert.showAndWait();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Gagal menampilkan dialog error: " + e.getMessage(), e);
        }
    }
}
