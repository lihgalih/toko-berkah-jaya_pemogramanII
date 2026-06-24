package controller;

import dao.CustomerDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Customer;
import utils.AlertUtil;
import utils.AppLogger;
import utils.SessionManager;
import utils.ValidationUtil;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CustomerController implements Initializable {

    @FXML private TextField txtIdCustomer;
    @FXML private TextField txtNamaCustomer;
    @FXML private TextField txtTelepon;
    @FXML private TextArea txtAlamat;
    @FXML private TextField txtSearch;
    @FXML private TableView<Customer> tableCustomer;
    @FXML private TableColumn<Customer, String> colIdCustomer;
    @FXML private TableColumn<Customer, String> colNamaCustomer;
    @FXML private TableColumn<Customer, String> colTelepon;
    @FXML private TableColumn<Customer, String> colAlamat;
    @FXML private Button btnSimpan;
    @FXML private Button btnUpdate;
    @FXML private Button btnHapus;
    @FXML private Button btnBatal;
    @FXML private Button btnRefresh;

    private CustomerDAO customerDAO = new CustomerDAO();
    private ObservableList<Customer> customerList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTable();
        loadData();
        generateId();

        // Listen for table selection
        tableCustomer.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateForm(newSelection);
                    }
                }
        );

        // Listen for search
        txtSearch.textProperty().addListener((obs, oldText, newText) -> {
            searchData(newText);
        });

        // Real-time digit only for Telepon
        txtTelepon.addEventFilter(javafx.scene.input.KeyEvent.KEY_TYPED, event -> {
            String ch = event.getCharacter();
            if (!ch.matches("[0-9]") && !ch.isEmpty() && ch.charAt(0) >= 32) {
                event.consume();
                AlertUtil.showWarning("Validasi", "Nomor telepon hanya boleh berisi angka.");
            }
        });

        // Role restriction
        if (SessionManager.isKasir()) {
            btnHapus.setVisible(false);
            btnHapus.setManaged(false);
        }
    }

    private void setupTable() {
        colIdCustomer.setCellValueFactory(new PropertyValueFactory<>("idCustomer"));
        colNamaCustomer.setCellValueFactory(new PropertyValueFactory<>("namaCustomer"));
        colTelepon.setCellValueFactory(new PropertyValueFactory<>("telepon"));
        colAlamat.setCellValueFactory(new PropertyValueFactory<>("alamat"));
        tableCustomer.setItems(customerList);
    }

    private void loadData() {
        customerList.clear();
        customerList.addAll(customerDAO.getAll());
    }

    private void searchData(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            loadData();
        } else {
            customerList.clear();
            customerList.addAll(customerDAO.search(keyword));
        }
    }

    private void generateId() {
        txtIdCustomer.setText(customerDAO.generateId());
    }

    private void populateForm(Customer c) {
        txtIdCustomer.setText(c.getIdCustomer());
        txtNamaCustomer.setText(c.getNamaCustomer());
        txtTelepon.setText(c.getTelepon());
        txtAlamat.setText(c.getAlamat());
        
        btnSimpan.setDisable(true);
        btnUpdate.setDisable(false);
        btnHapus.setDisable(false);
    }

    private void clearForm() {
        txtNamaCustomer.clear();
        txtTelepon.clear();
        txtAlamat.clear();
        
        btnSimpan.setDisable(false);
        btnUpdate.setDisable(true);
        btnHapus.setDisable(true);
        
        generateId();
        tableCustomer.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        if (!validateInput()) return;

        Customer c = new Customer(
                txtIdCustomer.getText(),
                txtNamaCustomer.getText(),
                txtAlamat.getText(),
                txtTelepon.getText()
        );

        if (customerDAO.insert(c)) {
            AppLogger.info("Customer baru ditambahkan: " + c.getIdCustomer());
            AlertUtil.showSuccess("Data customer berhasil disimpan!");
            loadData();
            clearForm();
        } else {
            AlertUtil.showError("Gagal menyimpan data", "Terjadi kesalahan pada database.");
        }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        if (!validateInput()) return;

        Customer c = new Customer(
                txtIdCustomer.getText(),
                txtNamaCustomer.getText(),
                txtAlamat.getText(),
                txtTelepon.getText()
        );

        if (customerDAO.update(c)) {
            AppLogger.info("Customer diupdate: " + c.getIdCustomer());
            AlertUtil.showSuccess("Data customer berhasil diupdate!");
            loadData();
            clearForm();
        } else {
            AlertUtil.showError("Gagal update data", "Terjadi kesalahan pada database.");
        }
    }

    @FXML
    private void handleHapus(ActionEvent event) {
        String id = txtIdCustomer.getText();
        if (AlertUtil.showConfirmation("Hapus Customer", "Yakin ingin menghapus customer " + id + "?")) {
            if (customerDAO.delete(id)) {
                AppLogger.info("Customer dihapus: " + id);
                AlertUtil.showSuccess("Data customer berhasil dihapus!");
                loadData();
                clearForm();
            } else {
                AlertUtil.showError("Gagal hapus data", "Terjadi kesalahan. Data mungkin sedang digunakan.");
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

    private boolean validateInput() {
        if (!ValidationUtil.isNotEmpty(txtNamaCustomer.getText(), txtTelepon.getText(), txtAlamat.getText())) {
            AlertUtil.showWarning("Validasi", "Semua kolom wajib diisi!");
            return false;
        }
        if (!txtTelepon.getText().matches("\\d+")) {
            AlertUtil.showWarning("Validasi", "Nomor telepon hanya boleh berisi angka.");
            return false;
        }
        return true;
    }
}
