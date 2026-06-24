package controller;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import utils.AppLogger;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller untuk Splash Screen - tampilan loading awal aplikasi.
 * Menampilkan progress bar animasi dan status loading selama 3 detik,
 * kemudian membuka halaman Login.
 */
public class SplashController implements Initializable {

    @FXML
    private ProgressBar progressBar;

    @FXML
    private Label lblStatus;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Mulai animasi splash screen
        startSplashAnimation();
    }

    /**
     * Membuat animasi Timeline dengan beberapa KeyFrame
     * untuk menampilkan progress loading dan pesan status.
     */
    private void startSplashAnimation() {
        // Timeline utama untuk animasi progress bar
        Timeline timeline = new Timeline();

        // KeyFrame 0 detik: Mulai loading
        KeyFrame kf0 = new KeyFrame(Duration.ZERO,
                event -> lblStatus.setText("Memuat konfigurasi..."),
                new KeyValue(progressBar.progressProperty(), 0.0)
        );

        // KeyFrame 1 detik: 33% progress - menghubungkan database
        KeyFrame kf1 = new KeyFrame(Duration.seconds(1),
                event -> lblStatus.setText("Menghubungkan database..."),
                new KeyValue(progressBar.progressProperty(), 0.33)
        );

        // KeyFrame 2 detik: 66% progress - menyiapkan antarmuka
        KeyFrame kf2 = new KeyFrame(Duration.seconds(2),
                event -> lblStatus.setText("Menyiapkan antarmuka..."),
                new KeyValue(progressBar.progressProperty(), 0.66)
        );

        // KeyFrame 3 detik: 100% progress - selesai
        KeyFrame kf3 = new KeyFrame(Duration.seconds(3),
                event -> {
                    lblStatus.setText("Selesai!");
                    // Tunggu sebentar lalu buka halaman login
                    openLoginScreen();
                },
                new KeyValue(progressBar.progressProperty(), 1.0)
        );

        timeline.getKeyFrames().addAll(kf0, kf1, kf2, kf3);
        timeline.play();
    }

    /**
     * Membuka halaman Login dan menutup splash screen.
     */
    private void openLoginScreen() {
        // Delay sedikit sebelum membuka login agar user melihat "Selesai!"
        Timeline delayTimeline = new Timeline(new KeyFrame(Duration.millis(500), event -> {
            try {
                // Load Login.fxml
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
                Parent loginRoot = loader.load();

                // Buat stage baru untuk login
                Stage loginStage = new Stage();
                loginStage.setTitle("POS Toko Berkah Jaya - Login");
                loginStage.setScene(new Scene(loginRoot));
                loginStage.setResizable(false);
                loginStage.initStyle(StageStyle.UNDECORATED);
                loginStage.centerOnScreen();
                loginStage.show();

                // Tutup splash screen
                Stage splashStage = (Stage) progressBar.getScene().getWindow();
                splashStage.close();

                AppLogger.info("Splash screen selesai, membuka halaman login");
            } catch (IOException e) {
                AppLogger.error("Gagal membuka halaman login: " + e.getMessage(), e);
                lblStatus.setText("Error: Gagal membuka halaman login!");
            }
        }));
        delayTimeline.play();
    }
}
