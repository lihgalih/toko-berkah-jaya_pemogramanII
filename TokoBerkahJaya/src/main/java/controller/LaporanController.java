package controller;

import dao.CustomerDAO;
import dao.PenjualanDAO;
import dao.UserDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Customer;
import model.Penjualan;
import model.User;
import utils.AlertUtil;
import utils.ExcelExportUtil;
import utils.ReportUtil;
import utils.ValidationUtil;
import config.DatabaseConnection;

import java.net.URL;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class LaporanController implements Initializable {

    @FXML private DatePicker dpDari;
    @FXML private DatePicker dpSampai;
    @FXML private ComboBox<Customer> cmbCustomer;
    @FXML private ComboBox<User> cmbKasir;
    @FXML private TableView<Penjualan> tableLaporan;
    @FXML private TableColumn<Penjualan, Integer> colNo;
    @FXML private TableColumn<Penjualan, String> colNoFaktur;
    @FXML private TableColumn<Penjualan, String> colTanggal;
    @FXML private TableColumn<Penjualan, String> colCustomer;
    @FXML private TableColumn<Penjualan, String> colKasir;
    @FXML private TableColumn<Penjualan, String> colTotalBayar;
    @FXML private Label lblTotalTransaksi;
    @FXML private Label lblTotalPendapatan;

    private PenjualanDAO penjualanDAO = new PenjualanDAO();
    private CustomerDAO customerDAO = new CustomerDAO();
    private UserDAO userDAO = new UserDAO();
    private ObservableList<Penjualan> laporanList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupDatePickers();
        loadComboBoxes();
        setupTable();
        loadData();
    }

    private void setupDatePickers() {
        dpSampai.setValue(LocalDate.now());
        dpDari.setValue(LocalDate.now().withDayOfMonth(1)); // First day of current month
    }

    private void loadComboBoxes() {
        ObservableList<Customer> customers = FXCollections.observableArrayList();
        Customer semuaCustomer = new Customer();
        semuaCustomer.setIdCustomer("");
        semuaCustomer.setNamaCustomer("Semua Customer");
        customers.add(semuaCustomer);
        customers.addAll(customerDAO.getAll());
        cmbCustomer.setItems(customers);
        cmbCustomer.getSelectionModel().selectFirst();

        ObservableList<User> users = FXCollections.observableArrayList();
        User semuaUser = new User();
        semuaUser.setIdUser(0);
        semuaUser.setNamaLengkap("Semua Kasir");
        users.add(semuaUser);
        users.addAll(userDAO.getAll());
        cmbKasir.setItems(users);
        cmbKasir.getSelectionModel().selectFirst();
    }

    private void setupTable() {
        // Pseudo column for row number
        colNo.setCellValueFactory(column -> new javafx.beans.property.SimpleObjectProperty<>(tableLaporan.getItems().indexOf(column.getValue()) + 1));
        
        colNoFaktur.setCellValueFactory(new PropertyValueFactory<>("noFaktur"));
        colTanggal.setCellValueFactory(new PropertyValueFactory<>("tglTransaksi"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("namaCustomer"));
        colKasir.setCellValueFactory(new PropertyValueFactory<>("namaKasir"));
        
        // Format Currency
        colTotalBayar.setCellValueFactory(cellData -> 
            new SimpleStringProperty(ValidationUtil.formatRupiah(cellData.getValue().getTotalBayar()))
        );
        
        tableLaporan.setItems(laporanList);
    }

    private void loadData() {
        LocalDate dari = dpDari.getValue();
        LocalDate sampai = dpSampai.getValue();
        
        laporanList.clear();
        laporanList.addAll(penjualanDAO.getByDateRange(dari, sampai));
        
        // Client-side filtering for Customer and Kasir
        Customer c = cmbCustomer.getValue();
        User u = cmbKasir.getValue();
        
        ObservableList<Penjualan> filteredList = FXCollections.observableArrayList();
        for (Penjualan p : laporanList) {
            boolean matchCustomer = c == null || c.getIdCustomer().isEmpty() || p.getIdCustomer().equals(c.getIdCustomer());
            boolean matchKasir = u == null || u.getIdUser() == 0 || p.getIdUser() == u.getIdUser();
            
            if (matchCustomer && matchKasir) {
                filteredList.add(p);
            }
        }
        
        tableLaporan.setItems(filteredList);
        calculateTotals(filteredList);
    }

    private void calculateTotals(ObservableList<Penjualan> list) {
        int totalTransaksi = list.size();
        double totalPendapatan = 0;
        
        for (Penjualan p : list) {
            totalPendapatan += p.getTotalBayar();
        }
        
        lblTotalTransaksi.setText(String.valueOf(totalTransaksi));
        lblTotalPendapatan.setText(ValidationUtil.formatRupiah(totalPendapatan));
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        if (dpDari.getValue() == null || dpSampai.getValue() == null) {
            AlertUtil.showWarning("Filter", "Pilih tanggal awal dan akhir!");
            return;
        }
        if (dpDari.getValue().isAfter(dpSampai.getValue())) {
            AlertUtil.showWarning("Filter", "Tanggal awal tidak boleh lebih dari tanggal akhir!");
            return;
        }
        loadData();
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        setupDatePickers();
        cmbCustomer.getSelectionModel().selectFirst();
        cmbKasir.getSelectionModel().selectFirst();
        loadData();
    }

    @FXML
    private void handleExportPdf(ActionEvent event) {
        if (tableLaporan.getItems().isEmpty()) {
            AlertUtil.showWarning("Export", "Tidak ada data untuk di-export!");
            return;
        }
        
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("tglAwal", java.sql.Date.valueOf(dpDari.getValue()));
        parameters.put("tglAkhir", java.sql.Date.valueOf(dpSampai.getValue()));
        
        // This is a placeholder since jasper reports require actual jrxml files
        AlertUtil.showInfo("Export PDF", "Fitur export PDF akan membuka Jasper Viewer.");
        try {
            ReportUtil.showReport("/reports/laporan_penjualan.jrxml", parameters, DatabaseConnection.getConnection());
        } catch (Exception e) {
            // Ignored since jrxml is placeholder
        }
    }

    @FXML
    private void handleExportExcel(ActionEvent event) {
        if (tableLaporan.getItems().isEmpty()) {
            AlertUtil.showWarning("Export", "Tidak ada data untuk di-export!");
            return;
        }
        ExcelExportUtil.exportTableToExcel(tableLaporan, "Laporan_Penjualan_" + LocalDate.now() + ".xlsx");
    }

    @FXML
    private void handlePrint(ActionEvent event) {
        handleExportPdf(event);
    }
}
