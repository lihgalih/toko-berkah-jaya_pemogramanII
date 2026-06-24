package model;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * Model Barang - Merepresentasikan data barang/produk dari tabel tb_barang.
 * 
 * Menggunakan JavaFX Properties agar bisa langsung di-binding
 * ke komponen TableView dan ComboBox di JavaFX.
 * 
 * Field namaKategori adalah field transient (tidak ada di DB)
 * yang digunakan untuk menampilkan nama kategori di UI tanpa
 * harus melakukan JOIN setiap kali.
 * 
 * Format ID: BRG001, BRG002, dst (auto-generated)
 */
public class Barang {

    // JavaFX Properties untuk binding ke TableView
    private final SimpleStringProperty idBarang;
    private final SimpleIntegerProperty idKategori;
    private final SimpleStringProperty namaKategori;   // Transient - untuk display di UI
    private final SimpleStringProperty namaBarang;
    private final SimpleStringProperty satuan;
    private final SimpleDoubleProperty hargaJual;
    private final SimpleIntegerProperty stok;
    private final SimpleIntegerProperty stokMinimum;

    /**
     * Default constructor - membuat Barang kosong dengan nilai default.
     */
    public Barang() {
        this.idBarang = new SimpleStringProperty("");
        this.idKategori = new SimpleIntegerProperty(0);
        this.namaKategori = new SimpleStringProperty("");
        this.namaBarang = new SimpleStringProperty("");
        this.satuan = new SimpleStringProperty("");
        this.hargaJual = new SimpleDoubleProperty(0);
        this.stok = new SimpleIntegerProperty(0);
        this.stokMinimum = new SimpleIntegerProperty(5);
    }

    /**
     * Full constructor - membuat Barang dengan semua field terisi.
     *
     * @param idBarang      ID barang (format: BRG001)
     * @param idKategori    ID kategori (FK ke tb_kategori)
     * @param namaKategori  Nama kategori (transient, untuk display)
     * @param namaBarang    Nama barang
     * @param satuan        Satuan barang (Pcs, Botol, Kg, dll)
     * @param hargaJual     Harga jual per satuan
     * @param stok          Jumlah stok saat ini
     * @param stokMinimum   Batas minimum stok sebelum peringatan
     */
    public Barang(String idBarang, int idKategori, String namaKategori,
                  String namaBarang, String satuan, double hargaJual,
                  int stok, int stokMinimum) {
        this.idBarang = new SimpleStringProperty(idBarang);
        this.idKategori = new SimpleIntegerProperty(idKategori);
        this.namaKategori = new SimpleStringProperty(namaKategori);
        this.namaBarang = new SimpleStringProperty(namaBarang);
        this.satuan = new SimpleStringProperty(satuan);
        this.hargaJual = new SimpleDoubleProperty(hargaJual);
        this.stok = new SimpleIntegerProperty(stok);
        this.stokMinimum = new SimpleIntegerProperty(stokMinimum);
    }

    // ======================== GETTER & SETTER ========================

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

    // --- idKategori ---
    public int getIdKategori() {
        return idKategori.get();
    }

    public void setIdKategori(int idKategori) {
        this.idKategori.set(idKategori);
    }

    public SimpleIntegerProperty idKategoriProperty() {
        return idKategori;
    }

    // --- namaKategori (transient - untuk display) ---
    public String getNamaKategori() {
        return namaKategori.get();
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori.set(namaKategori);
    }

    public SimpleStringProperty namaKategoriProperty() {
        return namaKategori;
    }

    // --- namaBarang ---
    public String getNamaBarang() {
        return namaBarang.get();
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang.set(namaBarang);
    }

    public SimpleStringProperty namaBarangProperty() {
        return namaBarang;
    }

    // --- satuan ---
    public String getSatuan() {
        return satuan.get();
    }

    public void setSatuan(String satuan) {
        this.satuan.set(satuan);
    }

    public SimpleStringProperty satuanProperty() {
        return satuan;
    }

    // --- hargaJual ---
    public double getHargaJual() {
        return hargaJual.get();
    }

    public void setHargaJual(double hargaJual) {
        this.hargaJual.set(hargaJual);
    }

    public SimpleDoubleProperty hargaJualProperty() {
        return hargaJual;
    }

    // --- stok ---
    public int getStok() {
        return stok.get();
    }

    public void setStok(int stok) {
        this.stok.set(stok);
    }

    public SimpleIntegerProperty stokProperty() {
        return stok;
    }

    // --- stokMinimum ---
    public int getStokMinimum() {
        return stokMinimum.get();
    }

    public void setStokMinimum(int stokMinimum) {
        this.stokMinimum.set(stokMinimum);
    }

    public SimpleIntegerProperty stokMinimumProperty() {
        return stokMinimum;
    }

    // ======================== UTILITY METHODS ========================

    /**
     * Mengecek apakah stok barang sudah di bawah batas minimum.
     *
     * @return true jika stok <= stokMinimum
     */
    public boolean isStokRendah() {
        return getStok() <= getStokMinimum();
    }

    /**
     * Mengembalikan nama barang untuk ditampilkan di ComboBox.
     *
     * @return nama barang
     */
    @Override
    public String toString() {
        return getNamaBarang();
    }
}
