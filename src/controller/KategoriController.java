package controller;

import dao.KategoriDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Kategori;
import utils.AlertUtil;
import utils.AppLogger;
import utils.ValidationUtil;

import java.net.URL;
import java.util.ResourceBundle;

public class KategoriController implements Initializable {

    @FXML private TextField txtIdKategori;
    @FXML private TextField txtNamaKategori;
    @FXML private TextField txtSearch;
    @FXML private TableView<Kategori> tableKategori;
    @FXML private TableColumn<Kategori, Integer> colIdKategori;
    @FXML private TableColumn<Kategori, String> colNamaKategori;
    @FXML private Button btnSimpan;
    @FXML private Button btnUpdate;
    @FXML private Button btnHapus;
    @FXML private Button btnBatal;
    @FXML private Button btnRefresh;

    private KategoriDAO kategoriDAO = new KategoriDAO();
    private ObservableList<Kategori> kategoriList = FXCollections.observableArrayList();
    private int selectedId = 0;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTable();
        loadData();

        // Listen for table selection
        tableKategori.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateForm(newSelection);
                    }
                }
        );

        // Simple client-side search since Kategori data is usually small
        txtSearch.textProperty().addListener((obs, oldText, newText) -> {
            if (newText == null || newText.trim().isEmpty()) {
                tableKategori.setItems(kategoriList);
            } else {
                ObservableList<Kategori> filtered = FXCollections.observableArrayList();
                for (Kategori k : kategoriList) {
                    if (k.getNamaKategori().toLowerCase().contains(newText.toLowerCase())) {
                        filtered.add(k);
                    }
                }
                tableKategori.setItems(filtered);
            }
        });
    }

    private void setupTable() {
        colIdKategori.setCellValueFactory(new PropertyValueFactory<>("idKategori"));
        colNamaKategori.setCellValueFactory(new PropertyValueFactory<>("namaKategori"));
        tableKategori.setItems(kategoriList);
    }

    private void loadData() {
        kategoriList.clear();
        kategoriList.addAll(kategoriDAO.getAll());
        tableKategori.setItems(kategoriList);
    }

    private void populateForm(Kategori k) {
        selectedId = k.getIdKategori();
        txtIdKategori.setText(String.valueOf(k.getIdKategori()));
        txtNamaKategori.setText(k.getNamaKategori());
        
        btnSimpan.setDisable(true);
        btnUpdate.setDisable(false);
        btnHapus.setDisable(false);
    }

    private void clearForm() {
        selectedId = 0;
        txtIdKategori.clear();
        txtNamaKategori.clear();
        
        btnSimpan.setDisable(false);
        btnUpdate.setDisable(true);
        btnHapus.setDisable(true);
        
        tableKategori.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        if (!ValidationUtil.isNotEmpty(txtNamaKategori.getText())) {
            AlertUtil.showWarning("Validasi", "Nama kategori wajib diisi!");
            return;
        }

        Kategori k = new Kategori(0, txtNamaKategori.getText());

        if (kategoriDAO.insert(k)) {
            AppLogger.info("Kategori baru ditambahkan: " + k.getNamaKategori());
            AlertUtil.showSuccess("Data kategori berhasil disimpan!");
            loadData();
            clearForm();
        } else {
            AlertUtil.showError("Gagal menyimpan data", "Terjadi kesalahan pada database.");
        }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        if (selectedId == 0) return;
        if (!ValidationUtil.isNotEmpty(txtNamaKategori.getText())) {
            AlertUtil.showWarning("Validasi", "Nama kategori wajib diisi!");
            return;
        }

        Kategori k = new Kategori(selectedId, txtNamaKategori.getText());

        if (kategoriDAO.update(k)) {
            AppLogger.info("Kategori diupdate: " + selectedId);
            AlertUtil.showSuccess("Data kategori berhasil diupdate!");
            loadData();
            clearForm();
        } else {
            AlertUtil.showError("Gagal update data", "Terjadi kesalahan pada database.");
        }
    }

    @FXML
    private void handleHapus(ActionEvent event) {
        if (selectedId == 0) return;
        
        if (AlertUtil.showConfirmation("Hapus Kategori", "Yakin ingin menghapus kategori ini?")) {
            if (kategoriDAO.delete(selectedId)) {
                AppLogger.info("Kategori dihapus: " + selectedId);
                AlertUtil.showSuccess("Data kategori berhasil dihapus!");
                loadData();
                clearForm();
            } else {
                AlertUtil.showError("Gagal hapus data", "Terjadi kesalahan. Data mungkin sedang digunakan oleh tabel barang.");
            }
        }
    }

    @FXML
    private void handleBatal(ActionEvent event) {
        clearForm();
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        txtSearch.clear();
        loadData();
    }
}
