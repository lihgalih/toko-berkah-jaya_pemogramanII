package utils;

import java.io.File;
import java.io.IOException;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * AppLogger - Centralized logging untuk aplikasi POS Toko Berkah Jaya.
 * 
 * Menggunakan java.util.logging dengan output ke:
 * 1. File: logs/app.log (append mode, max 5MB, 3 rotating files)
 * 2. Console: System.err (default)
 * 
 * Format log menggunakan SimpleFormatter untuk keterbacaan.
 * Direktori logs/ dibuat otomatis jika belum ada.
 * 
 * @author POS Toko Berkah Jaya
 */
public class AppLogger {

    // Nama logger aplikasi
    private static final String LOGGER_NAME = "POS_TOKO_BERKAH_JAYA";

    // Path file log
    private static final String LOG_FILE_PATH = "logs/app.log";

    // Ukuran maksimum file log (5 MB)
    private static final int MAX_LOG_SIZE = 5 * 1024 * 1024;

    // Jumlah file log rotasi
    private static final int LOG_FILE_COUNT = 3;

    // Instance Logger tunggal
    private static final Logger logger;

    // Flag apakah logger sudah diinisialisasi dengan benar
    private static boolean initialized = false;

    static {
        logger = Logger.getLogger(LOGGER_NAME);
        initializeLogger();
    }

    // Private constructor — mencegah instansiasi
    private AppLogger() {
        // Utility class, tidak boleh diinstansiasi
    }

    /**
     * Inisialisasi logger dengan FileHandler dan ConsoleHandler.
     * Membuat direktori logs/ jika belum ada.
     */
    private static void initializeLogger() {
        try {
            // Buat direktori logs jika belum ada
            File logDir = new File("logs");
            if (!logDir.exists()) {
                boolean created = logDir.mkdirs();
                if (!created) {
                    System.err.println("[AppLogger] Gagal membuat direktori logs/");
                }
            }

            // Hapus handler bawaan agar tidak duplikat
            logger.setUseParentHandlers(false);

            // Konfigurasi FileHandler dengan append mode dan rotasi
            FileHandler fileHandler = new FileHandler(
                    LOG_FILE_PATH, MAX_LOG_SIZE, LOG_FILE_COUNT, true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.ALL);
            logger.addHandler(fileHandler);

            // Konfigurasi ConsoleHandler untuk output ke console
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setFormatter(new SimpleFormatter());
            consoleHandler.setLevel(Level.ALL);
            logger.addHandler(consoleHandler);

            // Set level logger ke ALL agar semua pesan tercatat
            logger.setLevel(Level.ALL);

            initialized = true;
            logger.info("AppLogger berhasil diinisialisasi. Log file: " + LOG_FILE_PATH);

        } catch (IOException e) {
            System.err.println("[AppLogger] Gagal menginisialisasi FileHandler: " + e.getMessage());
            e.printStackTrace();

            // Fallback: gunakan ConsoleHandler saja jika FileHandler gagal
            try {
                logger.setUseParentHandlers(false);
                ConsoleHandler fallbackConsole = new ConsoleHandler();
                fallbackConsole.setFormatter(new SimpleFormatter());
                fallbackConsole.setLevel(Level.ALL);
                logger.addHandler(fallbackConsole);
                logger.setLevel(Level.ALL);
            } catch (Exception fallbackEx) {
                // Jika bahkan console handler gagal, gunakan parent handlers
                logger.setUseParentHandlers(true);
            }
        }
    }

    /**
     * Mencatat pesan informasi.
     * 
     * @param message pesan yang akan dicatat
     */
    public static void info(String message) {
        logger.info(message);
    }

    /**
     * Mencatat pesan peringatan.
     * 
     * @param message pesan peringatan
     */
    public static void warning(String message) {
        logger.warning(message);
    }

    /**
     * Mencatat pesan error beserta exception/throwable.
     * 
     * @param message pesan error
     * @param t       exception yang terjadi
     */
    public static void error(String message, Throwable t) {
        logger.log(Level.SEVERE, message, t);
    }

    /**
     * Mencatat pesan error tanpa exception.
     * 
     * @param message pesan error
     */
    public static void error(String message) {
        logger.severe(message);
    }

    /**
     * Mendapatkan instance Logger untuk penggunaan lanjutan.
     * 
     * @return objek Logger aplikasi
     */
    public static Logger getLogger() {
        return logger;
    }

    /**
     * Mengecek apakah logger telah diinisialisasi dengan benar.
     * 
     * @return true jika FileHandler berhasil dibuat
     */
    public static boolean isInitialized() {
        return initialized;
    }
}
