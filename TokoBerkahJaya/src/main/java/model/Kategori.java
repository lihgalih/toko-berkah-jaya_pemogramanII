package model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * Model Kategori - Merepresentasikan data kategori barang dari tabel tb_kategori.
 * 
 * Menggunakan JavaFX Properties agar bisa langsung di-binding
 * ke komponen TableView dan ComboBox di JavaFX.
 * 
 * Contoh kategori: Makanan, Minuman, Snack, Rokok, ATK
 */
public class Kategori {

    // JavaFX Properties untuk binding ke TableView
    private final SimpleIntegerProperty idKategori;
    private final SimpleStringProperty namaKategori;

    /**
     * Default constructor - membuat Kategori kosong dengan nilai default.
     */
    public Kategori() {
        this.idKategori = new SimpleIntegerProperty(0);
        this.namaKategori = new SimpleStringProperty("");
    }

    
    /**
     * Full constructor - membuat Kategori dengan semua field terisi.
     *
     * @param idKategori    ID kategori (auto increment)
     * @param namaKategori  Nama kategori barang
     */
    public Kategori(int idKategori, String namaKategori) {
        this.idKategori = new SimpleIntegerProperty(idKategori);
        this.namaKategori = new SimpleStringProperty(namaKategori);
    }

    // ======================== GETTER & SETTER ========================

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

    // --- namaKategori ---
    public String getNamaKategori() {
        return namaKategori.get();
    }


    
    public void setNamaKategori(String namaKategori) {
        this.namaKategori.set(namaKategori);
    }

    public SimpleStringProperty namaKategoriProperty() {
        return namaKategori;
    }

    // ======================== UTILITY METHODS ========================

    /**
     * Mengembalikan nama kategori untuk ditampilkan di ComboBox.
     *
     * @return nama kategori
     */
    @Override
    public String toString() {
        return getNamaKategori();
    }



}
