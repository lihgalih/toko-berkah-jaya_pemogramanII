package model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model LogActivity - Merepresentasikan log aktivitas pengguna dari tabel tb_log_activity.
 * 
 * Menggunakan JavaFX Properties agar bisa langsung di-binding
 * ke komponen TableView di JavaFX.
 * 
 * Digunakan untuk audit trail - mencatat semua aktivitas penting
 * yang dilakukan pengguna di sistem seperti:
 * - LOGIN / LOGOUT
 * - CRUD data (tambah, ubah, hapus)
 * - Transaksi penjualan
 * - Backup / Restore database
 * 
 * Field namaUser adalah field transient untuk menampilkan nama user di UI.
 */
public class LogActivity {

    // Format waktu untuk display di UI
    public static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    // JavaFX Properties untuk binding ke TableView
    private final SimpleIntegerProperty idLog;
    private final SimpleIntegerProperty idUser;
    private final SimpleStringProperty namaUser;       // Transient - untuk display di UI
    private final SimpleStringProperty aktivitas;
    private final SimpleStringProperty keterangan;
    private final SimpleObjectProperty<LocalDateTime> waktu;

    /**
     * Default constructor - membuat LogActivity kosong dengan nilai default.
     */
    public LogActivity() {
        this.idLog = new SimpleIntegerProperty(0);
        this.idUser = new SimpleIntegerProperty(0);
        this.namaUser = new SimpleStringProperty("");
        this.aktivitas = new SimpleStringProperty("");
        this.keterangan = new SimpleStringProperty("");
        this.waktu = new SimpleObjectProperty<>(LocalDateTime.now());
    }

    /**
     * Full constructor - membuat LogActivity dengan semua field terisi.
     *
     * @param idLog       ID log (auto increment)
     * @param idUser      ID user yang melakukan aktivitas (FK ke tb_user)
     * @param namaUser    Nama user (transient, untuk display)
     * @param aktivitas   Jenis aktivitas (LOGIN, LOGOUT, TAMBAH_BARANG, dll)
     * @param keterangan  Detail keterangan aktivitas
     * @param waktu       Waktu aktivitas dilakukan
     */
    public LogActivity(int idLog, int idUser, String namaUser,
                       String aktivitas, String keterangan, LocalDateTime waktu) {
        this.idLog = new SimpleIntegerProperty(idLog);
        this.idUser = new SimpleIntegerProperty(idUser);
        this.namaUser = new SimpleStringProperty(namaUser);
        this.aktivitas = new SimpleStringProperty(aktivitas);
        this.keterangan = new SimpleStringProperty(keterangan);
        this.waktu = new SimpleObjectProperty<>(waktu);
    }

    // ======================== GETTER & SETTER ========================

    // --- idLog ---
    public int getIdLog() {
        return idLog.get();
    }

    public void setIdLog(int idLog) {
        this.idLog.set(idLog);
    }

    public SimpleIntegerProperty idLogProperty() {
        return idLog;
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

    // --- namaUser (transient - untuk display) ---
    public String getNamaUser() {
        return namaUser.get();
    }

    public void setNamaUser(String namaUser) {
        this.namaUser.set(namaUser);
    }

    public SimpleStringProperty namaUserProperty() {
        return namaUser;
    }

    // --- aktivitas ---
    public String getAktivitas() {
        return aktivitas.get();
    }

    public void setAktivitas(String aktivitas) {
        this.aktivitas.set(aktivitas);
    }

    public SimpleStringProperty aktivitasProperty() {
        return aktivitas;
    }

    // --- keterangan ---
    public String getKeterangan() {
        return keterangan.get();
    }

    public void setKeterangan(String keterangan) {
        this.keterangan.set(keterangan);
    }

    public SimpleStringProperty keteranganProperty() {
        return keterangan;
    }

    // --- waktu ---
    public LocalDateTime getWaktu() {
        return waktu.get();
    }

    public void setWaktu(LocalDateTime waktu) {
        this.waktu.set(waktu);
    }

    public SimpleObjectProperty<LocalDateTime> waktuProperty() {
        return waktu;
    }

    // ======================== UTILITY METHODS ========================

    /**
     * Mengembalikan waktu dalam format yang mudah dibaca.
     * Format: dd-MM-yyyy HH:mm:ss
     *
     * @return String waktu yang diformat
     */
    public String getWaktuFormatted() {
        LocalDateTime w = getWaktu();
        if (w != null) {
            return w.format(DISPLAY_FORMAT);
        }
        return "";
    }

    @Override
    public String toString() {
        return "LogActivity{" +
                "aktivitas='" + getAktivitas() + '\'' +
                ", keterangan='" + getKeterangan() + '\'' +
                ", waktu=" + getWaktuFormatted() +
                '}';
    }
}
