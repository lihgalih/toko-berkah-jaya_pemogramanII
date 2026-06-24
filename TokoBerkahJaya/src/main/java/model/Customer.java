package model;

import javafx.beans.property.SimpleStringProperty;

/**
 * Model Customer - Merepresentasikan data pelanggan dari tabel tb_customer.
 * 
 * Menggunakan JavaFX Properties agar bisa langsung di-binding
 * ke komponen TableView dan ComboBox di JavaFX.
 * 
 * Format ID: CUS001, CUS002, dst (auto-generated)
 */
public class Customer {

    // JavaFX Properties untuk binding ke TableView
    private final SimpleStringProperty idCustomer;
    private final SimpleStringProperty namaCustomer;
    private final SimpleStringProperty alamat;
    private final SimpleStringProperty telepon;

    /**
     * Default constructor - membuat Customer kosong dengan nilai default.
     */
    public Customer() {
        this.idCustomer = new SimpleStringProperty("");
        this.namaCustomer = new SimpleStringProperty("");
        this.alamat = new SimpleStringProperty("");
        this.telepon = new SimpleStringProperty("");
    }

    /**
     * Full constructor - membuat Customer dengan semua field terisi.
     *
     * @param idCustomer    ID pelanggan (format: CUS001)
     * @param namaCustomer  Nama lengkap pelanggan
     * @param alamat        Alamat pelanggan
     * @param telepon       Nomor telepon pelanggan
     */
    public Customer(String idCustomer, String namaCustomer, String alamat, String telepon) {
        this.idCustomer = new SimpleStringProperty(idCustomer);
        this.namaCustomer = new SimpleStringProperty(namaCustomer);
        this.alamat = new SimpleStringProperty(alamat);
        this.telepon = new SimpleStringProperty(telepon);
    }

    // ======================== GETTER & SETTER ========================

    // --- idCustomer ---
    public String getIdCustomer() {
        return idCustomer.get();
    }

    public void setIdCustomer(String idCustomer) {
        this.idCustomer.set(idCustomer);
    }

    public SimpleStringProperty idCustomerProperty() {
        return idCustomer;
    }

    // --- namaCustomer ---
    public String getNamaCustomer() {
        return namaCustomer.get();
    }

    public void setNamaCustomer(String namaCustomer) {
        this.namaCustomer.set(namaCustomer);
    }

    public SimpleStringProperty namaCustomerProperty() {
        return namaCustomer;
    }

    // --- alamat ---
    public String getAlamat() {
        return alamat.get();
    }

    public void setAlamat(String alamat) {
        this.alamat.set(alamat);
    }

    public SimpleStringProperty alamatProperty() {
        return alamat;
    }

    // --- telepon ---
    public String getTelepon() {
        return telepon.get();
    }

    public void setTelepon(String telepon) {
        this.telepon.set(telepon);
    }

    public SimpleStringProperty teleponProperty() {
        return telepon;
    }

    // ======================== UTILITY METHODS ========================

    /**
     * Mengembalikan nama pelanggan untuk ditampilkan di ComboBox.
     *
     * @return nama pelanggan
     */
    @Override
    public String toString() {
        return getNamaCustomer();
    }
}
