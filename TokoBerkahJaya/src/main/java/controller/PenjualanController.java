package controller;

import dao.BarangDAO;
import dao.CustomerDAO;
import dao.PenjualanDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import model.Barang;
import model.Customer;
import model.DetailPenjualan;
import model.Penjualan;
import service.PenjualanService;
import utils.AlertUtil;
import utils.AppLogger;
import utils.ReportUtil;
import utils.SessionManager;
import utils.ValidationUtil;
import config.DatabaseConnection;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class PenjualanController implements Initializable {

    @FXML private Label lblNoFaktur;
    @FXML private Label lblTanggal;
    @FXML private Label lblKasir;
    @FXML private ComboBox<Customer> cmbCustomer;
    
    @FXML private ComboBox<Barang> cmbBarang;
    @FXML private Label lblHarga;
    @FXML private Label lblStok;
    @FXML private Label lblSatuan;
    @FXML private TextField txtJumlah;
    @FXML private Button btnTambahItem;
    
    @FXML private TableView<DetailPenjualan> tableKeranjang;
    @FXML private TableColumn<DetailPenjualan, String> colKode;
    @FXML private TableColumn<DetailPenjualan, String> colNamaBarang;
    @FXML private TableColumn<DetailPenjualan, String> colHarga;
    @FXML private TableColumn<DetailPenjualan, Integer> colQty;
    @FXML private TableColumn<DetailPenjualan, String> colSubtotal;
    @FXML private TableColumn<DetailPenjualan, Void> colAksi;
    
    @FXML private Label lblJumlahItem;
    @FXML private Label lblTotalItem;
    @FXML private Label lblGrandTotal;
    
    @FXML private Label lblTotal;
    @FXML private TextField txtUangBayar;
    @FXML private Label lblKembalian;
    
    @FXML private Button btnSimpan;
    @FXML private Button btnCetak;
    @FXML private Button btnBaru;
    @FXML private Button btnHapusSemua;

    private CustomerDAO customerDAO = new CustomerDAO();
    private BarangDAO barangDAO = new BarangDAO();
    private PenjualanService penjualanService = new PenjualanService();
    
    private ObservableList<DetailPenjualan> keranjangList = FXCollections.observableArrayList();
    private double totalBelanja = 0;
    private int currentIdJual = 0;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupHeader();
        loadComboBoxes();
        setupTable();
        setupListeners();
    }

    private void setupHeader() {
        lblNoFaktur.setText(penjualanService.generateNoFaktur());
        lblTanggal.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        lblKasir.setText(SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getNamaLengkap() : "Kasir");
    }

    private void loadComboBoxes() {
        // Customer
        ObservableList<Customer> customers = FXCollections.observableArrayList(customerDAO.getAll());
        cmbCustomer.setItems(customers);
        if (!customers.isEmpty()) {
            cmbCustomer.getSelectionModel().selectFirst();
        }

        // Barang
        ObservableList<Barang> barangs = FXCollections.observableArrayList(barangDAO.getAll());
        cmbBarang.setItems(barangs);
    }

    private void setupTable() {
        colKode.setCellValueFactory(new PropertyValueFactory<>("idBarang"));
        colNamaBarang.setCellValueFactory(new PropertyValueFactory<>("namaBarang"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("jumlahBeli"));
        
        // Format Currency
        colHarga.setCellValueFactory(cellData -> 
            new SimpleStringProperty(ValidationUtil.formatRupiah(cellData.getValue().getHargaSatuan()))
        );
        colSubtotal.setCellValueFactory(cellData -> 
            new SimpleStringProperty(ValidationUtil.formatRupiah(cellData.getValue().getSubtotal()))
        );
        
        // Custom column for delete button
        colAksi.setCellFactory(param -> new TableCell<>() {
            private final Button btnDelete = new Button("?");
            {
                btnDelete.setStyle("-fx-background-color: #D32F2F; -fx-text-fill: white; -fx-padding: 2 5; -fx-cursor: hand;");
                btnDelete.setOnAction(event -> {
                    DetailPenjualan item = getTableView().getItems().get(getIndex());
                    keranjangList.remove(item);
                    updateTotals();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(btnDelete);
                    box.setStyle("-fx-alignment: center;");
                    setGraphic(box);
                }
            }
        });

        tableKeranjang.setItems(keranjangList);
    }

    private void setupListeners() {
        // Barang combobox listener
        cmbBarang.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                lblHarga.setText(ValidationUtil.formatRupiah(newVal.getHargaJual()));
                lblStok.setText(String.valueOf(newVal.getStok()));
                lblSatuan.setText(newVal.getSatuan());
                txtJumlah.setText("1");
                txtJumlah.requestFocus();
            } else {
                lblHarga.setText("Rp 0");
                lblStok.setText("0");
                lblSatuan.setText("-");
            }
        });

        // Uang bayar listener
        txtUangBayar.textProperty().addListener((obs, oldText, newText) -> {
            calculateKembalian();
        });
        
        // Hanya boleh angka di uang bayar
        txtUangBayar.addEventFilter(KeyEvent.KEY_TYPED, event -> {
            String ch = event.getCharacter();
            if (!ch.matches("[0-9]") && !ch.isEmpty() && ch.charAt(0) >= 32) {
                event.consume();
                AlertUtil.showWarning("Validasi", "Input uang bayar hanya boleh berisi angka bulat.");
            }
        });

        // Hanya boleh angka di jumlah item
        txtJumlah.addEventFilter(KeyEvent.KEY_TYPED, event -> {
            String ch = event.getCharacter();
            if (!ch.matches("[0-9]") && !ch.isEmpty() && ch.charAt(0) >= 32) {
                event.consume();
                AlertUtil.showWarning("Validasi", "Input jumlah hanya boleh berisi angka bulat.");
            }
        });
        
        // Enter key di jumlah untuk tambah ke keranjang
        txtJumlah.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleTambahItem(null);
            }
        });
    }

    @FXML
    private void handleTambahItem(ActionEvent event) {
        Barang b = cmbBarang.getValue();
        if (b == null) {
            AlertUtil.showWarning("Validasi", "Pilih barang terlebih dahulu!");
            return;
        }

        if (!ValidationUtil.isPositiveNumber(txtJumlah.getText())) {
            AlertUtil.showWarning("Validasi", "Jumlah harus berupa angka positif!");
            return;
        }

        int qty = Integer.parseInt(txtJumlah.getText());

        if (qty > b.getStok()) {
            AlertUtil.showWarning("Stok Tidak Cukup", "Stok barang hanya tersisa " + b.getStok());
            return;
        }

        // Cek apakah barang sudah ada di keranjang
        boolean found = false;
        for (DetailPenjualan dp : keranjangList) {
            if (dp.getIdBarang().equals(b.getIdBarang())) {
                int newQty = dp.getJumlahBeli() + qty;
                if (newQty > b.getStok()) {
                    AlertUtil.showWarning("Stok Tidak Cukup", "Total jumlah di keranjang melebihi stok yang ada!");
                    return;
                }
                dp.setJumlahBeli(newQty);
                dp.setSubtotal(penjualanService.hitungSubtotal(dp.getHargaSatuan(), newQty));
                found = true;
                break;
            }
        }

        // Jika belum ada, tambah item baru
        if (!found) {
            DetailPenjualan detail = new DetailPenjualan();
            detail.setIdBarang(b.getIdBarang());
            detail.setNamaBarang(b.getNamaBarang());
            detail.setHargaSatuan(b.getHargaJual());
            detail.setJumlahBeli(qty);
            detail.setSubtotal(penjualanService.hitungSubtotal(b.getHargaJual(), qty));
            
            keranjangList.add(detail);
        }

        tableKeranjang.refresh();
        updateTotals();
        
        // Reset input
        cmbBarang.getSelectionModel().clearSelection();
        cmbBarang.requestFocus();
    }

    private void updateTotals() {
        totalBelanja = penjualanService.hitungTotal(keranjangList);
        int totalItems = keranjangList.size();

        String formattedTotal = ValidationUtil.formatRupiah(totalBelanja);
        lblTotal.setText(formattedTotal);
        lblGrandTotal.setText(formattedTotal);
        lblJumlahItem.setText(totalItems + " item");
        lblTotalItem.setText("Total: " + totalItems + " item | ");

        calculateKembalian();
    }

    private void calculateKembalian() {
        try {
            if (txtUangBayar.getText().isEmpty()) {
                lblKembalian.setText("Rp 0");
                return;
            }
            
            double uangBayar = Double.parseDouble(txtUangBayar.getText());
            double kembalian = penjualanService.hitungKembalian(totalBelanja, uangBayar);
            
            if (kembalian < 0) {
                lblKembalian.setText("-"); // Belum cukup
            } else {
                lblKembalian.setText(ValidationUtil.formatRupiah(kembalian));
            }
        } catch (NumberFormatException e) {
            lblKembalian.setText("Rp 0");
        }
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        if (keranjangList.isEmpty()) {
            AlertUtil.showWarning("Validasi", "Keranjang belanja masih kosong!");
            return;
        }

        Customer customer = cmbCustomer.getValue();
        if (customer == null) {
            AlertUtil.showWarning("Validasi", "Pilih customer terlebih dahulu!");
            return;
        }

        double uangBayar = 0;
        try {
            uangBayar = Double.parseDouble(txtUangBayar.getText());
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Validasi", "Uang bayar tidak valid!");
            return;
        }

        if (uangBayar < totalBelanja) {
            AlertUtil.showWarning("Pembayaran Kurang", "Uang bayar lebih kecil dari total belanja!");
            return;
        }

        // Buat objek penjualan
        Penjualan p = new Penjualan();
        p.setNoFaktur(lblNoFaktur.getText());
        p.setTglTransaksi(LocalDate.now());
        p.setIdCustomer(customer.getIdCustomer());
        p.setTotalBayar(totalBelanja);
        p.setIdUser(SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getIdUser() : 1);

        // Proses ke service (Transaction)
        boolean success = penjualanService.prosesTransaksi(p, keranjangList);

        if (success) {
            // Karena kita butuh idJual untuk cetak struk, kita ambil idJual dari faktur terakhir
            Penjualan saved = new PenjualanDAO().getByNoFaktur(p.getNoFaktur());
            if (saved != null) {
                currentIdJual = saved.getIdJual();
            }
            
            AppLogger.info("Transaksi berhasil: " + p.getNoFaktur());
            AlertUtil.showSuccess("Transaksi Berhasil!");
            
            // Enable cetak, disable simpan
            btnCetak.setDisable(false);
            btnSimpan.setDisable(true);
            btnTambahItem.setDisable(true);
            
            // Tanya apakah mau cetak struk
            if (AlertUtil.showConfirmation("Cetak Struk", "Apakah Anda ingin mencetak struk transaksi ini?")) {
                handleCetak(null);
            }
        } else {
            AlertUtil.showError("Gagal Transaksi", "Terjadi kesalahan saat menyimpan transaksi ke database.");
        }
    }

    @FXML
    private void handleCetak(ActionEvent event) {
        if (currentIdJual == 0) return;
        
        try {
            double uangBayar = Double.parseDouble(txtUangBayar.getText());
            double kembalian = uangBayar - totalBelanja;
            
            Map<String, Object> params = new HashMap<>();
            params.put("idJual", currentIdJual);
            params.put("noFaktur", lblNoFaktur.getText());
            params.put("tglTransaksi", lblTanggal.getText());
            params.put("kasir", lblKasir.getText());
            params.put("customer", cmbCustomer.getValue().getNamaCustomer());
            params.put("totalBayar", totalBelanja);
            params.put("uangBayar", uangBayar);
            params.put("kembalian", kembalian);
            
            // Placeholder: Call ReportUtil
            AlertUtil.showInfo("Cetak Struk", "Struk akan dicetak. (Simulasi ReportUtil)");
            ReportUtil.showReport("/reports/struk_penjualan.jrxml", params, DatabaseConnection.getConnection());
            
        } catch (Exception e) {
            AppLogger.error("Gagal mencetak struk: " + e.getMessage(), e);
        }
    }

    @FXML
    private void handleBaru(ActionEvent event) {
        keranjangList.clear();
        updateTotals();
        
        txtUangBayar.clear();
        txtJumlah.setText("1");
        
        setupHeader();
        
        // Reload barang stok
        ObservableList<Barang> barangs = FXCollections.observableArrayList(barangDAO.getAll());
        cmbBarang.setItems(barangs);
        
        btnSimpan.setDisable(false);
        btnCetak.setDisable(true);
        btnTambahItem.setDisable(false);
        
        currentIdJual = 0;
    }

    @FXML
    private void handleHapusSemua(ActionEvent event) {
        if (keranjangList.isEmpty()) return;
        
        if (AlertUtil.showConfirmation("Hapus Semua", "Yakin ingin mengosongkan keranjang belanja?")) {
            keranjangList.clear();
            updateTotals();
        }
    }
}
