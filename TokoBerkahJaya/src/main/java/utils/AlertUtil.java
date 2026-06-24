package utils;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * AlertUtil - Utility class untuk menampilkan dialog Alert JavaFX.
 * 
 * Semua alert menggunakan styling konsisten dari application stylesheet,
 * header text null untuk tampilan lebih bersih, dan ikon aplikasi.
 * 
 * @author POS Toko Berkah Jaya
 */
public class AlertUtil {

    // Path CSS stylesheet aplikasi
    private static final String STYLESHEET_PATH = "/styles/application.css";

    // Private constructor — mencegah instansiasi
    private AlertUtil() {
        // Utility class, tidak boleh diinstansiasi
    }

    /**
     * Menampilkan alert informasi.
     * 
     * @param title   judul dialog
     * @param message isi pesan yang ditampilkan
     */
    public static void showInfo(String title, String message) {
        showAlert(AlertType.INFORMATION, title, message);
    }

    /**
     * Menampilkan alert peringatan (warning).
     * 
     * @param title   judul dialog
     * @param message isi pesan peringatan
     */
    public static void showWarning(String title, String message) {
        showAlert(AlertType.WARNING, title, message);
    }

    /**
     * Menampilkan alert error.
     * 
     * @param title   judul dialog
     * @param message isi pesan error
     */
    public static void showError(String title, String message) {
        showAlert(AlertType.ERROR, title, message);
    }

    /**
     * Menampilkan alert sukses dengan judul "Berhasil".
     * 
     * @param message isi pesan keberhasilan
     */
    public static void showSuccess(String message) {
        showAlert(AlertType.INFORMATION, "Berhasil", message);
    }

    /**
     * Menampilkan alert sukses dengan judul kustom.
     * 
     * @param title   judul dialog
     * @param message isi pesan keberhasilan
     */
    public static void showSuccess(String title, String message) {
        showAlert(AlertType.INFORMATION, title, message);
    }

    /**
     * Menampilkan dialog konfirmasi dengan tombol OK dan Cancel.
     * 
     * @param title   judul dialog konfirmasi
     * @param message isi pesan konfirmasi
     * @return true jika user menekan OK, false jika Cancel atau menutup dialog
     */
    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);  // Header null untuk tampilan bersih
        alert.setContentText(message);

        // Terapkan stylesheet aplikasi
        applyStylesheet(alert);

        // Tampilkan dan tunggu respons user
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Method internal untuk menampilkan alert dengan tipe tertentu.
     * 
     * @param type    tipe alert (INFORMATION, WARNING, ERROR)
     * @param title   judul dialog
     * @param message isi pesan
     */
    private static void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);  // Header null untuk tampilan lebih bersih
        alert.setContentText(message);

        // Terapkan stylesheet aplikasi
        applyStylesheet(alert);

        // Tampilkan dialog dan tunggu user menutupnya
        alert.showAndWait();
    }

    /**
     * Menerapkan stylesheet CSS aplikasi ke dialog alert.
     * Juga mencoba menerapkan ikon aplikasi ke jendela dialog.
     * 
     * @param alert objek Alert yang akan di-styling
     */
    private static void applyStylesheet(Alert alert) {
        try {
            DialogPane dialogPane = alert.getDialogPane();

            // Coba load stylesheet dari classpath
            var stylesheetUrl = AlertUtil.class.getResource(STYLESHEET_PATH);
            if (stylesheetUrl != null) {
                dialogPane.getStylesheets().add(stylesheetUrl.toExternalForm());
            }

            // Coba set ikon aplikasi pada jendela dialog
            Stage stage = (Stage) dialogPane.getScene().getWindow();
            var iconUrl = AlertUtil.class.getResourceAsStream("/images/icon.png");
            if (iconUrl != null) {
                stage.getIcons().add(new Image(iconUrl));
                iconUrl.close();
            }
        } catch (Exception e) {
            // Jika gagal menerapkan stylesheet/ikon, abaikan saja
            // Dialog tetap bisa ditampilkan tanpa styling khusus
        }
    }
}
