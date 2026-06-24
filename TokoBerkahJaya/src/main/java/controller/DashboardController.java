package controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import config.DatabaseConnection;
import dao.BarangDAO;
import dao.CustomerDAO;
import dao.LogActivityDAO;
import dao.PenjualanDAO;
import model.Barang;
import model.User;
import service.AuthService;
import utils.AlertUtil;
import utils.AppLogger;
import utils.SessionManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * Controller utama untuk Dashboard.
 * Mengelola sidebar navigasi, konten area, statistik,
 * chart penjualan, backup/restore, dan keyboard shortcuts.
 */
public class DashboardController implements Initializable {

    // ==================== Sidebar ====================
    @FXML private Label lblUserInfo;
    @FXML private Button btnDashboard;
    @FXML private Button btnBarang;
    @FXML private Button btnKategori;
    @FXML private Button btnCustomer;
    @FXML private Button btnUser;
    @FXML private Button btnTransaksi;
    @FXML private Button btnLaporan;
    @FXML private Button btnBackup;
    @FXML private Button btnRestore;
    @FXML private Button btnLogout;
    @FXML private VBox navContainer;

    // ==================== Header ====================
    @FXML private Label lblPageTitle;
    @FXML private Label lblDateTime;

    // ==================== Content Area ====================
    @FXML private StackPane contentArea;

    // ==================== Dashboard Stats ====================
    @FXML private Label lblTotalBarang;
    @FXML private Label lblTotalCustomer;
    @FXML private Label lblTransaksiHariIni;
    @FXML private Label lblPendapatan;

    // ==================== Chart ====================
    @FXML private BarChart<String, Number> chartPenjualan;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    // ==================== Stok Menipis ====================
    @FXML private ListView<String> listStokMenipis;

    // ==================== Dashboard Default Content ====================
    @FXML private VBox dashboardContent; // VBox yang berisi statistik, chart, stok menipis

    // DAO dan Service
    private final BarangDAO barangDAO = new BarangDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final PenjualanDAO penjualanDAO = new PenjualanDAO();
    private final LogActivityDAO logActivityDAO = new LogActivityDAO();
    private final AuthService authService = new AuthService();

    // Formatter
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss", new Locale("id", "ID"));

    // Timeline untuk clock
    private Timeline clockTimeline;

    // Daftar tombol navigasi untuk styling active
    private List<Button> navButtons;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Inisialisasi daftar tombol navigasi
        navButtons = List.of(btnDashboard, btnBarang, btnKategori, btnCustomer,
                btnUser, btnTransaksi, btnLaporan);

        // 1. Set info user dari SessionManager
        setupUserInfo();

        // 2. Sembunyikan menu admin jika user adalah KASIR
        setupMenuAccess();

        // 3. Load statistik dashboard
        loadDashboardStats();

        // 4. Load data chart penjualan
        loadChart();

        // 5. Load daftar stok menipis
        loadStokMenipis();

        // 6. Mulai clock untuk update waktu setiap detik
        startClock();

        // 7. Set dashboard sebagai halaman aktif
        setActiveButton(btnDashboard);
        lblPageTitle.setText("Dashboard");

        // 8. Setup keyboard shortcuts
        setupKeyboardShortcuts();

        AppLogger.info("Dashboard berhasil diinisialisasi untuk user: " + SessionManager.getCurrentUser().getUsername());
    }

    // ==================== SETUP METHODS ====================

    /**
     * Menampilkan informasi user yang sedang login di sidebar.
     */
    private void setupUserInfo() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            lblUserInfo.setText(currentUser.getNamaLengkap() + "\n(" + currentUser.getLevel() + ")");
        }
    }

    /**
     * Mengatur akses menu berdasarkan level user.
     * KASIR tidak bisa mengakses: User Management, Kategori, Backup, Restore.
     */
    private void setupMenuAccess() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && "KASIR".equalsIgnoreCase(currentUser.getLevel())) {
            btnUser.setVisible(false);
            btnUser.setManaged(false);
            btnKategori.setVisible(false);
            btnKategori.setManaged(false);
            btnBackup.setVisible(false);
            btnBackup.setManaged(false);
            btnRestore.setVisible(false);
            btnRestore.setManaged(false);
        }
    }

    /**
     * Memulai clock yang memperbarui label waktu setiap detik.
     */
    private void startClock() {
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            lblDateTime.setText(LocalDateTime.now().format(dateTimeFormatter));
        }));
        clockTimeline.setCycleCount(Timeline.INDEFINITE);
        clockTimeline.play();

        // Set waktu awal
        lblDateTime.setText(LocalDateTime.now().format(dateTimeFormatter));
    }

    /**
     * Setup keyboard shortcuts untuk navigasi cepat.
     */
    private void setupKeyboardShortcuts() {
        // Shortcuts akan didaftarkan setelah scene tersedia
        contentArea.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(event -> {
                    if (event.isControlDown()) {
                        switch (event.getCode()) {
                            case DIGIT1 -> handleNavDashboard();       // Ctrl+1: Dashboard
                            case DIGIT2 -> handleNavBarang();          // Ctrl+2: Barang
                            case DIGIT3 -> handleNavCustomer();        // Ctrl+3: Customer
                            case T -> handleNavTransaksi();            // Ctrl+T: Transaksi
                            case L -> handleNavLaporan();              // Ctrl+L: Laporan
                            case Q -> handleLogout();                  // Ctrl+Q: Logout
                            default -> { /* No action */ }
                        }
                    }
                });
            }
        });
    }

    // ==================== DASHBOARD STATS ====================

    /**
     * Memuat statistik dashboard dari database.
     */
    private void loadDashboardStats() {
        try {
            // Total barang
            int totalBarang = barangDAO.getTotalBarang();
            lblTotalBarang.setText(String.valueOf(totalBarang));

            // Total customer
            int totalCustomer = customerDAO.getTotalCustomer();
            lblTotalCustomer.setText(String.valueOf(totalCustomer));

            // Total transaksi hari ini
            int totalTransaksi = penjualanDAO.getTotalTransaksiHariIni();
            lblTransaksiHariIni.setText(String.valueOf(totalTransaksi));

            // Total pendapatan hari ini
            double pendapatan = penjualanDAO.getPendapatanHariIni();
            lblPendapatan.setText(rupiahFormat.format(pendapatan));

        } catch (Exception e) {
            AppLogger.error("Gagal memuat statistik dashboard: " + e.getMessage(), e);
            lblTotalBarang.setText("0");
            lblTotalCustomer.setText("0");
            lblTransaksiHariIni.setText("0");
            lblPendapatan.setText("Rp 0");
        }
    }

    /**
     * Memuat data chart penjualan 7 hari terakhir.
     */
    private void loadChart() {
        try {
            chartPenjualan.getData().clear();

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Penjualan 7 Hari Terakhir");

            // Ambil data penjualan harian dari DAO
            Map<String, Double> penjualanHarian = penjualanDAO.getPenjualanHarian(7);

            DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("dd/MM");

            // Isi data chart - 7 hari terakhir
            for (int i = 6; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                String dateKey = date.toString(); // format yyyy-MM-dd
                String displayDate = date.format(displayFormatter);
                double total = penjualanHarian.getOrDefault(dateKey, 0.0);
                series.getData().add(new XYChart.Data<>(displayDate, total));
            }

            chartPenjualan.getData().add(series);
            chartPenjualan.setLegendVisible(true);

        } catch (Exception e) {
            AppLogger.error("Gagal memuat chart penjualan: " + e.getMessage(), e);
        }
    }

    /**
     * Memuat daftar barang dengan stok menipis (di bawah stok minimum).
     */
    private void loadStokMenipis() {
        try {
            ObservableList<String> stokList = FXCollections.observableArrayList();

            List<Barang> barangList = barangDAO.getStokMenipis();

            if (barangList.isEmpty()) {
                stokList.add("Semua stok barang aman ✓");
            } else {
                for (Barang b : barangList) {
                    stokList.add(String.format("⚠ %s (%s) - Sisa: %d (Min: %d)",
                            b.getNamaBarang(), b.getIdBarang(), b.getStok(), b.getStokMinimum()));
                }
            }

            listStokMenipis.setItems(stokList);

        } catch (Exception e) {
            AppLogger.error("Gagal memuat stok menipis: " + e.getMessage(), e);
        }
    }

    // ==================== NAVIGATION HANDLERS ====================

    /**
     * Navigasi ke halaman Dashboard (tampilkan konten default).
     */
    @FXML
    private void handleNavDashboard() {
        // Tampilkan kembali dashboard content
        contentArea.getChildren().clear();
        if (dashboardContent != null) {
            contentArea.getChildren().add(dashboardContent);
        }
        lblPageTitle.setText("Dashboard");
        setActiveButton(btnDashboard);

        // Reload data statistik
        loadDashboardStats();
        loadChart();
        loadStokMenipis();
    }

    /**
     * Navigasi ke halaman Kelola Barang.
     */
    @FXML
    private void handleNavBarang() {
        // Simpan dashboard content sebelum replace
        saveDashboardContent();
        loadPage("/view/Barang.fxml", "Kelola Barang");
        setActiveButton(btnBarang);
    }

    /**
     * Navigasi ke halaman Kelola Kategori (Admin only).
     */
    @FXML
    private void handleNavKategori() {
        saveDashboardContent();
        loadPage("/view/Kategori.fxml", "Kelola Kategori");
        setActiveButton(btnKategori);
    }

    /**
     * Navigasi ke halaman Kelola Customer.
     */
    @FXML
    private void handleNavCustomer() {
        saveDashboardContent();
        loadPage("/view/Customer.fxml", "Kelola Customer");
        setActiveButton(btnCustomer);
    }

    /**
     * Navigasi ke halaman Kelola User (Admin only).
     */
    @FXML
    private void handleNavUser() {
        saveDashboardContent();
        loadPage("/view/User.fxml", "Kelola User");
        setActiveButton(btnUser);
    }

    /**
     * Navigasi ke halaman Transaksi Penjualan.
     */
    @FXML
    private void handleNavTransaksi() {
        saveDashboardContent();
        loadPage("/view/Penjualan.fxml", "Transaksi Penjualan");
        setActiveButton(btnTransaksi);
    }

    /**
     * Navigasi ke halaman Laporan Penjualan.
     */
    @FXML
    private void handleNavLaporan() {
        saveDashboardContent();
        loadPage("/view/Laporan.fxml", "Laporan Penjualan");
        setActiveButton(btnLaporan);
    }

    // ==================== PAGE LOADING ====================

    // Menyimpan referensi dashboard content agar bisa di-restore
    private Node savedDashboardContent;

    /**
     * Menyimpan konten dashboard default sebelum navigasi ke halaman lain.
     */
    private void saveDashboardContent() {
        if (dashboardContent != null && contentArea.getChildren().contains(dashboardContent)) {
            savedDashboardContent = dashboardContent;
            contentArea.getChildren().remove(dashboardContent);
        }
    }

    /**
     * Memuat halaman FXML ke dalam content area.
     *
     * @param fxmlPath Path file FXML yang akan dimuat
     * @param title    Judul halaman untuk ditampilkan di header
     */
    private void loadPage(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent page = loader.load();

            contentArea.getChildren().clear();
            contentArea.getChildren().add(page);

            lblPageTitle.setText(title);

            AppLogger.info("Halaman dimuat: " + title);
        } catch (IOException e) {
            AppLogger.error("Gagal memuat halaman " + fxmlPath + ": " + e.getMessage(), e);
            AlertUtil.showError("Error", "Gagal memuat halaman " + title + ".\n" + e.getMessage());
        }
    }

    /**
     * Mengatur tombol navigasi yang aktif (styling).
     * Menghapus class 'active' dari semua tombol, lalu menambahkannya ke tombol yang dipilih.
     *
     * @param activeBtn Tombol yang sedang aktif
     */
    private void setActiveButton(Button activeBtn) {
        for (Button btn : navButtons) {
            btn.getStyleClass().remove("active");
        }
        if (!activeBtn.getStyleClass().contains("active")) {
            activeBtn.getStyleClass().add("active");
        }
    }

    // ==================== BACKUP & RESTORE ====================

    /**
     * Handler untuk backup database.
     * Menggunakan mysqldump untuk export database ke file SQL.
     */
    @FXML
    private void handleBackup() {
        try {
            // Pilih direktori tujuan backup
            DirectoryChooser dirChooser = new DirectoryChooser();
            dirChooser.setTitle("Pilih Direktori Backup");
            dirChooser.setInitialDirectory(new File(System.getProperty("user.home")));

            Stage stage = (Stage) contentArea.getScene().getWindow();
            File selectedDir = dirChooser.showDialog(stage);

            if (selectedDir == null) {
                return; // User membatalkan
            }

            // Buat nama file backup dengan timestamp
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String backupFileName = "backup_toko_berkah_jaya_" + timestamp + ".sql";
            File backupFile = new File(selectedDir, backupFileName);

            // Jalankan mysqldump
            String mysqlBinPath = DatabaseConnection.getMysqlBinPath();
            String dbName = "db_toko_berkah_jaya";
            String dbUser = DatabaseConnection.getDbUser();
            String dbPassword = DatabaseConnection.getDbPassword();

            // Buat command mysqldump
            ProcessBuilder processBuilder;
            if (dbPassword != null && !dbPassword.isEmpty()) {
                processBuilder = new ProcessBuilder(
                        mysqlBinPath + File.separator + "mysqldump",
                        "-u", dbUser,
                        "-p" + dbPassword,
                        dbName,
                        "--result-file=" + backupFile.getAbsolutePath()
                );
            } else {
                processBuilder = new ProcessBuilder(
                        mysqlBinPath + File.separator + "mysqldump",
                        "-u", dbUser,
                        dbName,
                        "--result-file=" + backupFile.getAbsolutePath()
                );
            }

            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            // Baca output proses
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();

            if (exitCode == 0 && backupFile.exists() && backupFile.length() > 0) {
                AlertUtil.showSuccess("Backup Berhasil",
                        "Database berhasil di-backup ke:\n" + backupFile.getAbsolutePath());

                // Log aktivitas
                logActivityDAO.insert(SessionManager.getCurrentUser().getIdUser(),
                        "BACKUP DATABASE",
                        "Backup berhasil disimpan ke: " + backupFile.getAbsolutePath());

                AppLogger.info("Backup database berhasil: " + backupFile.getAbsolutePath());
            } else {
                AlertUtil.showError("Backup Gagal",
                        "Proses backup gagal.\n" + output.toString());
                AppLogger.error("Backup database gagal. Exit code: " + exitCode + ". Output: " + output);
            }

        } catch (Exception e) {
            AppLogger.error("Error saat backup database: " + e.getMessage(), e);
            AlertUtil.showError("Error Backup", "Terjadi kesalahan saat backup:\n" + e.getMessage());
        }
    }

    /**
     * Handler untuk restore database.
     * Menggunakan mysql command untuk import file SQL.
     */
    @FXML
    private void handleRestore() {
        // Konfirmasi terlebih dahulu
        boolean confirmed = AlertUtil.showConfirmation("Konfirmasi Restore",
                "PERINGATAN: Restore database akan menimpa semua data yang ada.\n" +
                        "Pastikan Anda sudah melakukan backup sebelumnya.\n\n" +
                        "Apakah Anda yakin ingin melanjutkan?");

        if (!confirmed) {
            return;
        }

        try {
            // Pilih file SQL backup
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Pilih File Backup SQL");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("SQL Files", "*.sql")
            );
            fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));

            Stage stage = (Stage) contentArea.getScene().getWindow();
            File selectedFile = fileChooser.showOpenDialog(stage);

            if (selectedFile == null) {
                return; // User membatalkan
            }

            // Jalankan mysql restore
            String mysqlBinPath = DatabaseConnection.getMysqlBinPath();
            String dbName = "db_toko_berkah_jaya";
            String dbUser = DatabaseConnection.getDbUser();
            String dbPassword = DatabaseConnection.getDbPassword();

            // Buat command mysql restore
            ProcessBuilder processBuilder;
            if (dbPassword != null && !dbPassword.isEmpty()) {
                processBuilder = new ProcessBuilder(
                        mysqlBinPath + File.separator + "mysql",
                        "-u", dbUser,
                        "-p" + dbPassword,
                        dbName,
                        "-e", "source " + selectedFile.getAbsolutePath()
                );
            } else {
                processBuilder = new ProcessBuilder(
                        mysqlBinPath + File.separator + "mysql",
                        "-u", dbUser,
                        dbName,
                        "-e", "source " + selectedFile.getAbsolutePath()
                );
            }

            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            // Baca output proses
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                AlertUtil.showSuccess("Restore Berhasil",
                        "Database berhasil di-restore dari:\n" + selectedFile.getAbsolutePath());

                // Log aktivitas
                logActivityDAO.insert(SessionManager.getCurrentUser().getIdUser(),
                        "RESTORE DATABASE",
                        "Restore berhasil dari file: " + selectedFile.getAbsolutePath());

                AppLogger.info("Restore database berhasil: " + selectedFile.getAbsolutePath());

                // Reload dashboard data
                loadDashboardStats();
                loadChart();
                loadStokMenipis();
            } else {
                AlertUtil.showError("Restore Gagal",
                        "Proses restore gagal.\n" + output.toString());
                AppLogger.error("Restore database gagal. Exit code: " + exitCode + ". Output: " + output);
            }

        } catch (Exception e) {
            AppLogger.error("Error saat restore database: " + e.getMessage(), e);
            AlertUtil.showError("Error Restore", "Terjadi kesalahan saat restore:\n" + e.getMessage());
        }
    }

    // ==================== LOGOUT ====================

    /**
     * Handler untuk logout dari aplikasi.
     * Menampilkan konfirmasi sebelum logout.
     */
    @FXML
    private void handleLogout() {
        boolean confirmed = AlertUtil.showConfirmation("Konfirmasi Logout",
                "Apakah Anda yakin ingin keluar dari aplikasi?");

        if (!confirmed) {
            return;
        }

        try {
            // Log aktivitas logout
            User currentUser = SessionManager.getCurrentUser();
            if (currentUser != null) {
                logActivityDAO.insert(currentUser.getIdUser(), "LOGOUT",
                        "User " + currentUser.getUsername() + " logout");
                AppLogger.info("User " + currentUser.getUsername() + " logout");
            }

            // Logout melalui AuthService
            authService.logout();

            // Hentikan clock
            if (clockTimeline != null) {
                clockTimeline.stop();
            }

            // Buka halaman login
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
            Parent loginRoot = loader.load();

            Stage loginStage = new Stage();
            loginStage.setTitle("POS Toko Berkah Jaya - Login");
            loginStage.setScene(new Scene(loginRoot));
            loginStage.setResizable(false);
            loginStage.initStyle(StageStyle.UNDECORATED);
            loginStage.centerOnScreen();
            loginStage.show();

            // Tutup dashboard
            Stage dashboardStage = (Stage) contentArea.getScene().getWindow();
            dashboardStage.close();

        } catch (IOException e) {
            AppLogger.error("Gagal membuka halaman login setelah logout: " + e.getMessage(), e);
            AlertUtil.showError("Error", "Gagal membuka halaman login.");
        }
    }
}
