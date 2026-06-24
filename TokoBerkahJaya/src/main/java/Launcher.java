import javafx.application.Application;

/**
 * Kelas Launcher digunakan sebagai titik masuk utama untuk menghindari error
 * "JavaFX runtime components are missing" saat dijalankan sebagai aplikasi
 * non-modular atau dari fat JAR di Java 11+.
 */
public class Launcher {
    public static void main(String[] args) {
        // Panggil main method dari MainApp yang meng-extend Application
        Application.launch(MainApp.class, args);
    }
}
