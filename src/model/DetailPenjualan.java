package model;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * Model DetailPenjualan - Merepresentasikan detail item transaksi dari tabel tb_detail_penjualan.
 * 
 * Menggunakan JavaFX Properties agar bisa langsung di-binding
 * ke komponen TableView di JavaFX.
 * 
 * Setiap Penjualan (header) bisa memiliki banyak DetailPenjualan (items).
 * Field namaBarang adalah field transient untuk menampilkan nama barang di UI.
 */
public class DetailPenjualan {

    // JavaFX Properties untuk binding ke TableView
    private final SimpleIntegerProperty idDetail;
    private final SimpleIntegerProperty idJual;
    private final SimpleStringProperty idBarang;
    private final SimpleStringProperty namaBarang;    // Transient - untuk display di UI
    private final SimpleDoubleProperty hargaSatuan;
    private final SimpleIntegerProperty jumlahBeli;
    private final SimpleDoubleProperty subtotal;

    /**
     * Default constructor - membuat DetailPenjualan kosong dengan nilai default.
     */
    public DetailPenjualan() {
        this.idDetail = new SimpleIntegerProperty(0);
        this.idJual = new SimpleIntegerProperty(0);
        this.idBarang = new SimpleStringProperty("");
        this.namaBarang = new SimpleStringProperty("");
        this.hargaSatuan = new SimpleDoubleProperty(0);
        this.jumlahBeli = new SimpleIntegerProperty(0);
        this.subtotal = new SimpleDoubleProperty(0);
    }

    /**
     * Full constructor - membuat DetailPenjualan dengan semua field terisi.
     *
     * @param idDetail    ID detail (auto increment)
     * @param idJual      ID penjualan header (FK ke tb_penjualan)
     * @param idBarang    ID barang (FK ke tb_barang)
     * @param namaBarang  Nama barang (transient, untuk display)
     * @param hargaSatuan Harga per satuan saat transaksi
     * @param jumlahBeli  Jumlah barang yang dibeli
     * @param subtotal    Subtotal = hargaSatuan x jumlahBeli
     */
    public DetailPenjualan(int idDetail, int idJual, String idBarang,
                           String namaBarang, double hargaSatuan,
                           int jumlahBeli, double subtotal) {
        this.idDetail = new SimpleIntegerProperty(idDetail);
        this.idJual = new SimpleIntegerProperty(idJual);
        this.idBarang = new SimpleStringProperty(idBarang);
        this.namaBarang = new SimpleStringProperty(namaBarang);
        this.hargaSatuan = new SimpleDoubleProperty(hargaSatuan);
        this.jumlahBeli = new SimpleIntegerProperty(jumlahBeli);
        this.subtotal = new SimpleDoubleProperty(subtotal);
    }

    // ======================== GETTER & SETTER ========================

    // --- idDetail ---
    public int getIdDetail() {
        return idDetail.get();
    }

    public void setIdDetail(int idDetail) {
        this.idDetail.set(idDetail);
    }

    public SimpleIntegerProperty idDetailProperty() {
        return idDetail;
    }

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

    // --- idBarang ---
    public String getIdBarang() {
        return idBarang.get();
    }

    public void setIdBarang(String idBarang) {
        this.idBarang.set(idBarang);
    }

    public SimpleStringProperty idBarangProperty() {
        return idBarang;
    }

    // --- namaBarang (transient - untuk display) ---
    public String getNamaBarang() {
        return namaBarang.get();
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang.set(namaBarang);
    }

    public SimpleStringProperty namaBarangProperty() {
        return namaBarang;
    }

    // --- hargaSatuan ---
    public double getHargaSatuan() {
        return hargaSatuan.get();
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan.set(hargaSatuan);
    }

    public SimpleDoubleProperty hargaSatuanProperty() {
        return hargaSatuan;
    }

    // --- jumlahBeli ---
    public int getJumlahBeli() {
        return jumlahBeli.get();
    }

    public void setJumlahBeli(int jumlahBeli) {
        this.jumlahBeli.set(jumlahBeli);
    }

    public SimpleIntegerProperty jumlahBeliProperty() {
        return jumlahBeli;
    }

    // --- subtotal ---
    public double getSubtotal() {
        return subtotal.get();
    }

    public void setSubtotal(double subtotal) {
        this.subtotal.set(subtotal);
    }

    public SimpleDoubleProperty subtotalProperty() {
        return subtotal;
    }

    // ======================== UTILITY METHODS ========================

    /**
     * Menghitung ulang subtotal berdasarkan harga satuan dan jumlah beli.
     * Berguna saat mengubah jumlah beli di form transaksi.
     */
    public void hitungSubtotal() {
        this.subtotal.set(getHargaSatuan() * getJumlahBeli());
    }

    @Override
    public String toString() {
        return "DetailPenjualan{" +
                "idBarang='" + getIdBarang() + '\'' +
                ", namaBarang='" + getNamaBarang() + '\'' +
                ", jumlahBeli=" + getJumlahBeli() +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}
