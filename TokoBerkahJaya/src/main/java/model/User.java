package model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * Model User - Merepresentasikan data pengguna dari tabel tb_user.
 * 
 * Menggunakan JavaFX Properties agar bisa langsung di-binding
 * ke komponen TableView di JavaFX.
 * 
 * Level pengguna:
 * - ADMIN  : Memiliki akses penuh ke semua fitur
 * - KASIR  : Hanya bisa melakukan transaksi penjualan
 */
public class User {

    // JavaFX Properties untuk binding ke TableView
    private final SimpleIntegerProperty idUser;
    private final SimpleStringProperty username;
    private final SimpleStringProperty password;
    private final SimpleStringProperty namaLengkap;
    private final SimpleStringProperty level;

    /**
     * Default constructor - membuat User kosong dengan nilai default.
     */
    public User() {
        this.idUser = new SimpleIntegerProperty(0);
        this.username = new SimpleStringProperty("");
        this.password = new SimpleStringProperty("");
        this.namaLengkap = new SimpleStringProperty("");
        this.level = new SimpleStringProperty("KASIR");
    }

    /**
     * Full constructor - membuat User dengan semua field terisi.
     *
     * @param idUser       ID unik pengguna (auto increment)
     * @param username     Username untuk login (unik)
     * @param password     Password yang sudah di-hash dengan BCrypt
     * @param namaLengkap  Nama lengkap pengguna
     * @param level        Level akses: ADMIN atau KASIR
     */
    public User(int idUser, String username, String password, String namaLengkap, String level) {
        this.idUser = new SimpleIntegerProperty(idUser);
        this.username = new SimpleStringProperty(username);
        this.password = new SimpleStringProperty(password);
        this.namaLengkap = new SimpleStringProperty(namaLengkap);
        this.level = new SimpleStringProperty(level);
    }

    // ======================== GETTER & SETTER ========================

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

    // --- username ---
    public String getUsername() {
        return username.get();
    }

    public void setUsername(String username) {
        this.username.set(username);
    }

    public SimpleStringProperty usernameProperty() {
        return username;
    }

    // --- password ---
    public String getPassword() {
        return password.get();
    }

    public void setPassword(String password) {
        this.password.set(password);
    }

    public SimpleStringProperty passwordProperty() {
        return password;
    }

    // --- namaLengkap ---
    public String getNamaLengkap() {
        return namaLengkap.get();
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap.set(namaLengkap);
    }

    public SimpleStringProperty namaLengkapProperty() {
        return namaLengkap;
    }

    // --- level ---
    public String getLevel() {
        return level.get();
    }

    public void setLevel(String level) {
        this.level.set(level);
    }

    public SimpleStringProperty levelProperty() {
        return level;
    }

    // ======================== UTILITY METHODS ========================

    /**
     * Mengecek apakah user adalah Admin.
     *
     * @return true jika level adalah ADMIN
     */
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(getLevel());
    }

    /**
     * Mengecek apakah user adalah Kasir.
     *
     * @return true jika level adalah KASIR
     */
    public boolean isKasir() {
        return "KASIR".equalsIgnoreCase(getLevel());
    }

    @Override
    public String toString() {
        return "User{" +
                "idUser=" + getIdUser() +
                ", username='" + getUsername() + '\'' +
                ", namaLengkap='" + getNamaLengkap() + '\'' +
                ", level='" + getLevel() + '\'' +
                '}';
    }
}
