package controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import dao.BarangDAO;
import dao.KategoriDAO;
import dao.LogActivityDAO;
import model.Barang;
import model.Kategori;
import utils.AlertUtil;
import utils.AppLogger;
import utils.SessionManager;
import utils.ValidationUtil;

import java.net.URL;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Controller untuk halaman Kelola Barang.
 * Menangani CRUD barang, pencarian, filter kategori,
 * dan format harga Rupiah di tabel.
 */
public class BarangController implements Initializable {

    // ==================== Form Fields ====================
    @FXML private TextField txtIdBarang;
    @FXML private ComboBox<Kategori> cmbKategori;
    @FXML private TextField txtNamaBarang;
    @FXML private TextField txtSatuan;
    @FXML private TextField txtHargaJual;
    @FXML private TextField txtStok;
    @FXML private TextField txtStokMinimum;

    // ==================== Search & Filter ====================
    @FXML private TextField txtSearch;
    @FXML private ComboBox<Kategori> cmbFilterKategori;

    // ==================== Table ====================
    @FXML private TableView<Barang> tableBarang;
    @FXML private TableColumn<Barang, Integer> colNo;
    @FXML private TableColumn<Barang, String> colIdBarang;
    @FXML private TableColumn<Barang, String> colNamaBarang;
    @FXML private TableColumn<Barang, String> colKategori;
    @FXML private TableColumn<Barang, String> colSatuan;
    @FXML private TableColumn<Barang, String> colHargaJual;
    @FXML private TableColumn<Barang, Integer> colStok;
    @FXML private TableColumn<Barang, Integer> colStokMinimum;

    // ==================== Buttons ====================
    @FXML private Button btnSimpan;
    @FXML private Button btnUpdate;
    @FXML private Button btnHapus;
    @FXML private Button btnBatal;
    @FXML private Button btnRefresh;

    // DAO
    private final BarangDAO barangDAO = new BarangDAO();
    private final KategoriDAO kategoriDAO = new KategoriDAO();
    private final LogActivityDAO logActivityDAO = new LogActivityDAO();

    // Data
    private ObservableList<Barang> barangList = FXCollections.observableArrayList();
    private FilteredList<Barang> filteredList;

    // Formatter harga Rupiah
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // 1. Load kategori ke ComboBox
        loadKategori();

        // 2. Setup kolom tabel
        setupTable();

        // 3. Load data barang
        loadData();

        // 4. Generate ID baru
        generateNewId();

        // 5. Listener saat baris tabel dipilih
        tableBarang.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        populateForm(newVal);
                    }
                }
        );

        // 6. Listener pencarian realtime
        txtSearch.setOnKeyReleased(event -> filterData());

        // 7. Listener filter kategori
        cmbFilterKategori.setOnAction(event -> filterData());

        // 8. Cek role user - KASIR tidak bisa CRUD
        checkUserAccess();

        // 9. Set ID field readonly
        txtIdBarang.setEditable(false);

        // 10. Real-time number validation
        javafx.event.EventHandler<javafx.scene.input.KeyEvent> numericFilter = event -> {
            String ch = event.getCharacter();
            if (!ch.matches("[0-9]") && !ch.isEmpty() && ch.charAt(0) >= 32) {
                event.consume();
                AlertUtil.showWarning("Validasi", "Input stok hanya boleh berisi angka bulat.");
            }
        };
        javafx.event.EventHandler<javafx.scene.input.KeyEvent> decimalFilter = event -> {
            String ch = event.getCharacter();
            if (!ch.matches("[0-9.]") && !ch.isEmpty() && ch.charAt(0) >= 32) {
                event.consume();
                AlertUtil.showWarning("Validasi", "Input harga hanya boleh berisi angka atau titik.");
            }
        };
        txtHargaJual.addEventFilter(javafx.scene.input.KeyEvent.KEY_TYPED, decimalFilter);
        txtStok.addEventFilter(javafx.scene.input.KeyEvent.KEY_TYPED, numericFilter);
        txtStokMinimum.addEventFilter(javafx.scene.input.KeyEvent.KEY_TYPED, numericFilter);

        AppLogger.info("BarangController berhasil diinisialisasi");
    }

    // ==================== SETUP METHODS ====================

    /**
     * Memuat daftar kategori ke ComboBox.
     */
    private void loadKategori() {
        try {
            List<Kategori> kategoriList = kategoriDAO.getAll();

            // ComboBox form
            cmbKategori.setItems(FXCollections.observableArrayList(kategoriList));

            // ComboBox filter (tambah opsi "Semua Kategori")
            ObservableList<Kategori> filterList = FXCollections.observableArrayList();
            Kategori semuaKategori = new Kategori();
            semuaKategori.setIdKategori(0);
            semuaKategori.setNamaKategori("Semua Kategori");
            filterList.add(semuaKategori);
            filterList.addAll(kategoriList);
            cmbFilterKategori.setItems(filterList);
            cmbFilterKategori.getSelectionModel().selectFirst();

            // Custom string converter untuk menampilkan nama kategori
            javafx.util.StringConverter<Kategori> converter = new javafx.util.StringConverter<>() {
                @Override
                public String toString(Kategori k) {
                    return k == null ? "" : k.getNamaKategori();
                }

                @Override
                public Kategori fromString(String s) {
                    return null;
                }
            };
            cmbKategori.setConverter(converter);
            cmbFilterKategori.setConverter(converter);

        } catch (Exception e) {
            AppLogger.error("Gagal memuat data kategori: " + e.getMessage(), e);
        }
    }

    /**
     * Konfigurasi kolom-kolom tabel barang.
     */
    private void setupTable() {
        // Kolom nomor urut
        colNo.setCellValueFactory(cellData -> {
            int index = tableBarang.getItems().indexOf(cellData.getValue()) + 1;
            return new SimpleIntegerProperty(index).asObject();
        });

        // Kolom data barang
        colIdBarang.setCellValueFactory(new PropertyValueFactory<>("idBarang"));
        colNamaBarang.setCellValueFactory(new PropertyValueFactory<>("namaBarang"));

        // Kolom kategori - tampilkan nama kategori
        colKategori.setCellValueFactory(cellData -> {
            Barang barang = cellData.getValue();
            String namaKategori = kategoriDAO.getNamaKategoriById(barang.getIdKategori());
            return new SimpleStringProperty(namaKategori != null ? namaKategori : "-");
        });

        colSatuan.setCellValueFactory(new PropertyValueFactory<>("satuan"));

        // Kolom harga dengan format Rupiah
        colHargaJual.setCellValueFactory(cellData -> {
            double harga = cellData.getValue().getHargaJual();
            return new SimpleStringProperty(rupiahFormat.format(harga));
        });

        colStok.setCellValueFactory(new PropertyValueFactory<>("stok"));
        colStokMinimum.setCellValueFactory(new PropertyValueFactory<>("stokMinimum"));

        // Highlight stok menipis dengan warna merah
        colStok.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.valueOf(item));
                    Barang barang = getTableView().getItems().get(getIndex());
                    if (barang != null && item <= barang.getStokMinimum()) {
                        setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
    }

    /**
     * Memuat semua data barang dari database ke tabel.
     */
    private void loadData() {
        try {
            barangList.clear();
            barangList.addAll(barangDAO.getAll());

            // Buat FilteredList untuk pencarian dan filter
            filteredList = new FilteredList<>(barangList, p -> true);
            tableBarang.setItems(filteredList);

            AppLogger.info("Data barang berhasil dimuat: " + barangList.size() + " item");
        } catch (Exception e) {
            AppLogger.error("Gagal memuat data barang: " + e.getMessage(), e);
            AlertUtil.showError("Error", "Gagal memuat data barang.");
        }
    }

    /**
     * Filter data berdasarkan kata kunci pencarian dan kategori yang dipilih.
     */
    private void filterData() {
        if (filteredList == null) return;

        String keyword = txtSearch.getText().trim().toLowerCase();
        Kategori selectedKategori = cmbFilterKategori.getValue();

        filteredList.setPredicate(barang -> {
            // Filter berdasarkan pencarian
            boolean matchSearch = keyword.isEmpty() ||
                    barang.getIdBarang().toLowerCase().contains(keyword) ||
                    barang.getNamaBarang().toLowerCase().contains(keyword);

            // Filter berdasarkan kategori
            boolean matchKategori = selectedKategori == null ||
                    selectedKategori.getIdKategori() == 0 ||
                    barang.getIdKategori() == selectedKategori.getIdKategori();

            return matchSearch && matchKategori;
        });
    }

    /**
     * Generate ID barang baru berdasarkan ID terakhir di database.
     * Format: BRG001, BRG002, dst.
     */
    private void generateNewId() {
        try {
            String newId = barangDAO.generateNewId();
            txtIdBarang.setText(newId);
        } catch (Exception e) {
            AppLogger.error("Gagal generate ID barang baru: " + e.getMessage(), e);
            txtIdBarang.setText("BRG001");
        }
    }

    /**
     * Mengisi form dengan data barang yang dipilih di tabel.
     *
     * @param b Objek Barang yang dipilih
     */
    private void populateForm(Barang b) {
        txtIdBarang.setText(b.getIdBarang());
        txtNamaBarang.setText(b.getNamaBarang());
        txtSatuan.setText(b.getSatuan());
        txtHargaJual.setText(String.valueOf(b.getHargaJual()));
        txtStok.setText(String.valueOf(b.getStok()));
        txtStokMinimum.setText(String.valueOf(b.getStokMinimum()));

        // Set kategori yang sesuai di ComboBox
        for (Kategori k : cmbKategori.getItems()) {
            if (k.getIdKategori() == b.getIdKategori()) {
                cmbKategori.setValue(k);
                break;
            }
        }

        btnSimpan.setDisable(true);
        btnUpdate.setDisable(false);
        btnHapus.setDisable(false);

        checkUserAccess();
    }

    /**
     * Mengosongkan semua field form.
     */
    private void clearForm() {
        txtNamaBarang.clear();
        txtSatuan.clear();
        txtHargaJual.clear();
        txtStok.clear();
        txtStokMinimum.clear();
        cmbKategori.getSelectionModel().clearSelection();
        cmbKategori.setValue(null);
        tableBarang.getSelectionModel().clearSelection();
        generateNewId();
        
        btnSimpan.setDisable(false);
        btnUpdate.setDisable(true);
        btnHapus.setDisable(true);

        checkUserAccess();

        txtNamaBarang.requestFocus();
    }

    /**
     * Cek apakah user adalah KASIR dan batasi akses CRUD.
     */
    private void checkUserAccess() {
        if (SessionManager.getCurrentUser() != null &&
                "KASIR".equalsIgnoreCase(SessionManager.getCurrentUser().getLevel())) {
            btnSimpan.setDisable(true);
            btnUpdate.setDisable(true);
            btnHapus.setDisable(true);
        }
    }

    // ==================== ACTION HANDLERS ====================

    /**
     * Handler untuk menyimpan barang baru ke database.
     */
    @FXML
    private void handleSimpan() {
        // Validasi input
        if (!validateForm()) return;

        try {
            Barang barang = new Barang();
            barang.setIdBarang(txtIdBarang.getText().trim());
            barang.setIdKategori(cmbKategori.getValue().getIdKategori());
            barang.setNamaBarang(txtNamaBarang.getText().trim());
            barang.setSatuan(txtSatuan.getText().trim());
            barang.setHargaJual(Double.parseDouble(txtHargaJual.getText().trim()));
            barang.setStok(Integer.parseInt(txtStok.getText().trim()));
            barang.setStokMinimum(Integer.parseInt(txtStokMinimum.getText().trim()));

            boolean success = barangDAO.insert(barang);

            if (success) {
                AlertUtil.showSuccess("Berhasil", "Barang berhasil disimpan.");

                // Log aktivitas
                logActivityDAO.insert(SessionManager.getCurrentUser().getIdUser(),
                        "TAMBAH BARANG",
                        "Menambahkan barang: " + barang.getIdBarang() + " - " + barang.getNamaBarang());

                loadData();
                clearForm();
            } else {
                AlertUtil.showError("Gagal", "Gagal menyimpan data barang.");
            }
        } catch (NumberFormatException e) {
            AlertUtil.showError("Error", "Format angka tidak valid pada harga, stok, atau stok minimum.");
        } catch (Exception e) {
            AppLogger.error("Error saat menyimpan barang: " + e.getMessage(), e);
            AlertUtil.showError("Error", "Terjadi kesalahan: " + e.getMessage());
        }
    }

    /**
     * Handler untuk mengupdate data barang yang sudah ada.
     */
    @FXML
    private void handleUpdate() {
        Barang selected = tableBarang.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Peringatan", "Pilih barang yang akan diupdate dari tabel.");
            return;
        }

        if (!validateForm()) return;

        try {
            Barang barang = new Barang();
            barang.setIdBarang(txtIdBarang.getText().trim());
            barang.setIdKategori(cmbKategori.getValue().getIdKategori());
            barang.setNamaBarang(txtNamaBarang.getText().trim());
            barang.setSatuan(txtSatuan.getText().trim());
            barang.setHargaJual(Double.parseDouble(txtHargaJual.getText().trim()));
            barang.setStok(Integer.parseInt(txtStok.getText().trim()));
            barang.setStokMinimum(Integer.parseInt(txtStokMinimum.getText().trim()));

            boolean success = barangDAO.update(barang);

            if (success) {
                AlertUtil.showSuccess("Berhasil", "Data barang berhasil diupdate.");

                logActivityDAO.insert(SessionManager.getCurrentUser().getIdUser(),
                        "UPDATE BARANG",
                        "Mengupdate barang: " + barang.getIdBarang() + " - " + barang.getNamaBarang());

                loadData();
                clearForm();
            } else {
                AlertUtil.showError("Gagal", "Gagal mengupdate data barang.");
            }
        } catch (NumberFormatException e) {
            AlertUtil.showError("Error", "Format angka tidak valid.");
        } catch (Exception e) {
            AppLogger.error("Error saat update barang: " + e.getMessage(), e);
            AlertUtil.showError("Error", "Terjadi kesalahan: " + e.getMessage());
        }
    }

    /**
     * Handler untuk menghapus data barang dari database.
     */
    @FXML
    private void handleHapus() {
        Barang selected = tableBarang.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Peringatan", "Pilih barang yang akan dihapus dari tabel.");
            return;
        }

        boolean confirmed = AlertUtil.showConfirmation("Konfirmasi Hapus",
                "Apakah Anda yakin ingin menghapus barang:\n" +
                        selected.getIdBarang() + " - " + selected.getNamaBarang() + "?");

        if (!confirmed) return;

        try {
            boolean success = barangDAO.delete(selected.getIdBarang());

            if (success) {
                AlertUtil.showSuccess("Berhasil", "Barang berhasil dihapus.");

                logActivityDAO.insert(SessionManager.getCurrentUser().getIdUser(),
                        "HAPUS BARANG",
                        "Menghapus barang: " + selected.getIdBarang() + " - " + selected.getNamaBarang());

                loadData();
                clearForm();
            } else {
                AlertUtil.showError("Gagal", "Gagal menghapus barang. Pastikan barang tidak digunakan di transaksi.");
            }
        } catch (Exception e) {
            AppLogger.error("Error saat hapus barang: " + e.getMessage(), e);
            AlertUtil.showError("Error", "Terjadi kesalahan: " + e.getMessage());
        }
    }

    /**
     * Handler untuk membatalkan input dan mengosongkan form.
     */
    @FXML
    private void handleBatal() {
        clearForm();
    }

    /**
     * Handler untuk me-refresh data di tabel.
     */
    @FXML
    private void handleRefresh() {
        loadKategori();
        loadData();
        clearForm();
        txtSearch.clear();
        cmbFilterKategori.getSelectionModel().selectFirst();
        AppLogger.info("Data barang di-refresh");
    }

    /**
     * Validasi semua field form sebelum simpan/update.
     *
     * @return true jika valid, false jika ada error
     */
    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (ValidationUtil.isEmpty(txtIdBarang.getText())) {
            errors.append("- ID Barang harus diisi\n");
        }
        if (cmbKategori.getValue() == null) {
            errors.append("- Kategori harus dipilih\n");
        }
        if (ValidationUtil.isEmpty(txtNamaBarang.getText())) {
            errors.append("- Nama Barang harus diisi\n");
        }
        if (ValidationUtil.isEmpty(txtSatuan.getText())) {
            errors.append("- Satuan harus diisi\n");
        }
        if (ValidationUtil.isEmpty(txtHargaJual.getText())) {
            errors.append("- Harga Jual harus diisi\n");
        } else if (!ValidationUtil.isValidDouble(txtHargaJual.getText())) {
            errors.append("- Harga Jual harus berupa angka\n");
        } else if (Double.parseDouble(txtHargaJual.getText().trim()) <= 0) {
            errors.append("- Harga Jual harus lebih dari 0\n");
        }
        if (ValidationUtil.isEmpty(txtStok.getText())) {
            errors.append("- Stok harus diisi\n");
        } else if (!ValidationUtil.isValidInteger(txtStok.getText())) {
            errors.append("- Stok harus berupa angka bulat\n");
        } else if (Integer.parseInt(txtStok.getText().trim()) < 0) {
            errors.append("- Stok tidak boleh negatif\n");
        }
        if (ValidationUtil.isEmpty(txtStokMinimum.getText())) {
            errors.append("- Stok Minimum harus diisi\n");
        } else if (!ValidationUtil.isValidInteger(txtStokMinimum.getText())) {
            errors.append("- Stok Minimum harus berupa angka bulat\n");
        }

        if (errors.length() > 0) {
            AlertUtil.showWarning("Validasi Gagal", errors.toString());
            return false;
        }
        return true;
    }
}
