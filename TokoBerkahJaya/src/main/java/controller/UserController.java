package controller;

import dao.UserDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.User;
import org.mindrot.jbcrypt.BCrypt;
import utils.AlertUtil;
import utils.AppLogger;
import utils.SessionManager;
import utils.ValidationUtil;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class UserController implements Initializable {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtNamaLengkap;
    @FXML private ComboBox<String> cmbRole;
    @FXML private Label lblPassword;
    @FXML private TableView<User> tableUser;
    @FXML private TableColumn<User, Integer> colIdUser;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colNamaLengkap;
    @FXML private TableColumn<User, String> colRole;
    @FXML private Button btnSimpan;
    @FXML private Button btnUpdate;
    @FXML private Button btnHapus;
    @FXML private Button btnBatal;
    @FXML private Button btnRefresh;
    @FXML private Button btnResetPassword;

    private UserDAO userDAO = new UserDAO();
    private ObservableList<User> userList = FXCollections.observableArrayList();
    private int selectedId = 0;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Init combobox
        cmbRole.setItems(FXCollections.observableArrayList("ADMIN", "KASIR"));
        
        setupTable();
        loadData();

        // Listen for table selection
        tableUser.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateForm(newSelection);
                    }
                }
        );
    }

    private void setupTable() {
        colIdUser.setCellValueFactory(new PropertyValueFactory<>("idUser"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colNamaLengkap.setCellValueFactory(new PropertyValueFactory<>("namaLengkap"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("level"));
        tableUser.setItems(userList);
    }

    private void loadData() {
        userList.clear();
        userList.addAll(userDAO.getAll());
    }

    private void populateForm(User u) {
        selectedId = u.getIdUser();
        txtUsername.setText(u.getUsername());
        txtNamaLengkap.setText(u.getNamaLengkap());
        cmbRole.setValue(u.getLevel());
        
        // Hide password field on edit
        txtPassword.setVisible(false);
        txtPassword.setManaged(false);
        lblPassword.setVisible(false);
        lblPassword.setManaged(false);
        
        btnSimpan.setDisable(true);
        btnUpdate.setDisable(false);
        btnHapus.setDisable(false);
        btnResetPassword.setDisable(false);
    }

    private void clearForm() {
        selectedId = 0;
        txtUsername.clear();
        txtPassword.clear();
        txtNamaLengkap.clear();
        cmbRole.getSelectionModel().clearSelection();
        
        // Show password field
        txtPassword.setVisible(true);
        txtPassword.setManaged(true);
        lblPassword.setVisible(true);
        lblPassword.setManaged(true);
        
        btnSimpan.setDisable(false);
        btnUpdate.setDisable(true);
        btnHapus.setDisable(true);
        btnResetPassword.setDisable(true);
        
        tableUser.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        if (!validateInput(true)) return;
        
        // Check duplicate username
        if (userDAO.isUsernameExists(txtUsername.getText())) {
            AlertUtil.showWarning("Validasi", "Username sudah digunakan!");
            return;
        }

        User u = new User(
                0,
                txtUsername.getText(),
                txtPassword.getText(), // akan di-hash di DAO
                txtNamaLengkap.getText(),
                cmbRole.getValue()
        );

        if (userDAO.insert(u)) {
            AppLogger.info("User baru ditambahkan: " + u.getUsername());
            AlertUtil.showSuccess("Data user berhasil disimpan!");
            loadData();
            clearForm();
        } else {
            AlertUtil.showError("Gagal menyimpan data", "Terjadi kesalahan pada database.");
        }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        if (selectedId == 0) return;
        if (!validateInput(false)) return;
        
        // Check duplicate username except self
        if (userDAO.isUsernameExistsExcept(txtUsername.getText(), selectedId)) {
            AlertUtil.showWarning("Validasi", "Username sudah digunakan oleh user lain!");
            return;
        }

        User u = new User();
        u.setIdUser(selectedId);
        u.setUsername(txtUsername.getText());
        u.setNamaLengkap(txtNamaLengkap.getText());
        u.setLevel(cmbRole.getValue());

        if (userDAO.update(u)) {
            AppLogger.info("User diupdate: " + selectedId);
            AlertUtil.showSuccess("Data user berhasil diupdate!");
            
            // Jika user yang sedang login mengubah datanya sendiri, update session
            if (SessionManager.getCurrentUser() != null && SessionManager.getCurrentUser().getIdUser() == selectedId) {
                SessionManager.getCurrentUser().setUsername(u.getUsername());
                SessionManager.getCurrentUser().setNamaLengkap(u.getNamaLengkap());
            }
            
            loadData();
            clearForm();
        } else {
            AlertUtil.showError("Gagal update data", "Terjadi kesalahan pada database.");
        }
    }

    @FXML
    private void handleResetPassword(ActionEvent event) {
        if (selectedId == 0) return;
        
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reset Password");
        dialog.setHeaderText("Reset password untuk user: " + txtUsername.getText());
        dialog.setContentText("Masukkan password baru:");
        
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newPassword -> {
            if (newPassword.trim().isEmpty() || newPassword.trim().length() < 6) {
                AlertUtil.showWarning("Validasi", "Password minimal 6 karakter!");
                return;
            }
            
            String hashed = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            if (userDAO.updatePassword(selectedId, hashed)) {
                AppLogger.info("Password direset untuk user: " + selectedId);
                AlertUtil.showSuccess("Password berhasil direset!");
            } else {
                AlertUtil.showError("Error", "Gagal reset password!");
            }
        });
    }

    @FXML
    private void handleHapus(ActionEvent event) {
        if (selectedId == 0) return;
        
        // Prevent deleting currently logged in user
        if (SessionManager.getCurrentUser() != null && SessionManager.getCurrentUser().getIdUser() == selectedId) {
            AlertUtil.showError("Akses Ditolak", "Anda tidak dapat menghapus akun Anda sendiri yang sedang aktif!");
            return;
        }
        
        if (AlertUtil.showConfirmation("Hapus User", "Yakin ingin menghapus user " + txtUsername.getText() + "?")) {
            if (userDAO.delete(selectedId)) {
                AppLogger.info("User dihapus: " + selectedId);
                AlertUtil.showSuccess("Data user berhasil dihapus!");
                loadData();
                clearForm();
            } else {
                AlertUtil.showError("Gagal hapus data", "Terjadi kesalahan pada database.");
            }
        }
    }

    @FXML
    private void handleBatal(ActionEvent event) {
        clearForm();
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadData();
    }

    private boolean validateInput(boolean isNew) {
        if (!ValidationUtil.isNotEmpty(txtUsername.getText(), txtNamaLengkap.getText())) {
            AlertUtil.showWarning("Validasi", "Username dan Nama Lengkap wajib diisi!");
            return false;
        }
        if (txtUsername.getText().trim().length() < 4) {
            AlertUtil.showWarning("Validasi", "Username minimal 4 karakter!");
            return false;
        }
        if (cmbRole.getValue() == null) {
            AlertUtil.showWarning("Validasi", "Role wajib dipilih!");
            return false;
        }
        if (isNew) {
            if (!ValidationUtil.isNotEmpty(txtPassword.getText())) {
                AlertUtil.showWarning("Validasi", "Password wajib diisi!");
                return false;
            }
            if (txtPassword.getText().trim().length() < 6) {
                AlertUtil.showWarning("Validasi", "Password minimal 6 karakter!");
                return false;
            }
        }
        return true;
    }
}
