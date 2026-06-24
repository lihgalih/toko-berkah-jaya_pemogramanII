package model;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

import java.time.LocalDate;

/**
 * Model Penjualan - Merepresentasikan header transaksi penjualan dari tabel tb_penjualan.
 * 
 * Menggunakan JavaFX Properties agar bisa langsung di-binding
 * ke komponen TableView di JavaFX.
 * 
 * Field namaCustomer dan namaKasir adalah field transient (tidak ada di DB)
 * yang digunakan untuk menampilkan nama di UI tanpa JOIN berulang.
 * 
 * Format No Faktur: INV-YYYYMMDD-XXXX (contoh: INV-20260612-0001)
 */
public class Penjualan {

    // JavaFX Properties untuk binding ke TableView
    private final SimpleIntegerProperty idJual;
    private final SimpleStringProperty noFaktur;
    private final SimpleObjectProperty<LocalDate> tglTransaksi;
    private final SimpleStringProperty idCustomer;
    private final SimpleStringProperty namaCustomer;   // Transient - untuk display di UI
    private final SimpleDoubleProperty totalBayar;
    private final SimpleIntegerProperty idUser;
    private final SimpleStringProperty namaKasir;      // Transient - untuk display di UI

    /**
     * Default constructor - membuat Penjualan kosong dengan nilai default.
     */
    public Penjualan() {
        this.idJual = new SimpleIntegerProperty(0);
        this.noFaktur = new SimpleStringProperty("");
        this.tglTransaksi = new SimpleObjectProperty<>(LocalDate.now());
        this.idCustomer = new SimpleStringProperty("");
        this.namaCustomer = new SimpleStringProperty("");
        this.totalBayar = new SimpleDoubleProperty(0);
        this.idUser = new SimpleIntegerProperty(0);
        this.namaKasir = new SimpleStringProperty("");
    }

    /**
     * Full constructor - membuat Penjualan dengan semua field terisi.
     *
     * @param idJual        ID penjualan (auto increment)
     * @param noFaktur      Nomor faktur (format: INV-YYYYMMDD-XXXX)
     * @param tglTransaksi  Tanggal transaksi
     * @param idCustomer    ID pelanggan (FK ke tb_customer, bisa null)
     * @param namaCustomer  Nama pelanggan (transient, untuk display)
     * @param totalBayar    Total bayar transaksi
     * @param idUser        ID kasir yang melayani (FK ke tb_user)
     * @param namaKasir     Nama kasir (transient, untuk display)
     */
    public Penjualan(int idJual, String noFaktur, LocalDate tglTransaksi,
                     String idCustomer, String namaCustomer, double totalBayar,
                     int idUser, String namaKasir) {
        this.idJual = new SimpleIntegerProperty(idJual);
        this.noFaktur = new SimpleStringProperty(noFaktur);
        this.tglTransaksi = new SimpleObjectProperty<>(tglTransaksi);
        this.idCustomer = new SimpleStringProperty(idCustomer);
        this.namaCustomer = new SimpleStringProperty(namaCustomer);
        this.totalBayar = new SimpleDoubleProperty(totalBayar);
        this.idUser = new SimpleIntegerProperty(idUser);
        this.namaKasir = new SimpleStringProperty(namaKasir);
    }

    // ======================== GETTER & SETTER ========================

    // --- idJual ---
    public int getIdJual() {
        return idJual.get();
    }

    public void setIdJual(int idJual) {
        this.idJual.set(idJual);
    }

    public SimpleIntegerProperty idJualProperty() {
        return idJual;
    }

    // --- noFaktur ---
    public String getNoFaktur() {
        return noFaktur.get();
    }

    public void setNoFaktur(String noFaktur) {
        this.noFaktur.set(noFaktur);
    }

    public SimpleStringProperty noFakturProperty() {
        return noFaktur;
    }

    // --- tglTransaksi ---
    public LocalDate getTglTransaksi() {
        return tglTransaksi.get();
    }

    public void setTglTransaksi(LocalDate tglTransaksi) {
        this.tglTransaksi.set(tglTransaksi);
    }

    public SimpleObjectProperty<LocalDate> tglTransaksiProperty() {
        return tglTransaksi;
    }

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

    // --- namaCustomer (transient - untuk display) ---
    public String getNamaCustomer() {
        return namaCustomer.get();
    }

    public void setNamaCustomer(String namaCustomer) {
        this.namaCustomer.set(namaCustomer);
    }

    public SimpleStringProperty namaCustomerProperty() {
        return namaCustomer;
    }

    // --- totalBayar ---
    public double getTotalBayar() {
        return totalBayar.get();
    }

    public void setTotalBayar(double totalBayar) {
        this.totalBayar.set(totalBayar);
    }

    public SimpleDoubleProperty totalBayarProperty() {
        return totalBayar;
    }

    // --- idUser ---
    public int getIdUser() {
        return idUser.get();
    }

    public void setIdUser(int idUser) {
        this.idUser.set(idUser);
    }

    public SimpleIntegerProperty idUserProperty() {
        return idUser;
    }

    // --- namaKasir (transient - untuk display) ---
    public String getNamaKasir() {
        return namaKasir.get();
    }

    public void setNamaKasir(String namaKasir) {
        this.namaKasir.set(namaKasir);
    }

    public SimpleStringProperty namaKasirProperty() {
        return namaKasir;
    }

    // ======================== UTILITY METHODS ========================

    @Override
    public String toString() {
        return "Penjualan{" +
                "noFaktur='" + getNoFaktur() + '\'' +
                ", tglTransaksi=" + getTglTransaksi() +
                ", totalBayar=" + getTotalBayar() +
                '}';
    }
}
