package dao;

import config.DatabaseConnection;
import model.DetailPenjualan;
import model.Penjualan;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object untuk tabel tb_penjualan dan tb_detail_penjualan.
 * Menangani transaksi penjualan lengkap dengan dukungan JDBC transaction.
 */
public class PenjualanDAO {

    private static final Logger LOGGER = Logger.getLogger(PenjualanDAO.class.getName());

    /**
     * Generate nomor faktur otomatis dengan format INV-YYYYMMDD-XXXX.
     * Menghitung jumlah transaksi pada hari ini, lalu increment untuk nomor berikutnya.
     * Contoh: INV-20260612-0001, INV-20260612-0002, dst.
     *
     * @return nomor faktur unik untuk transaksi baru
     */
    public String generateNoFaktur() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "INV-" + today + "-";
        String sql = "SELECT COUNT(*) AS jumlah FROM tb_penjualan WHERE no_faktur LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt("jumlah");
                    int nextNumber = count + 1;
                    return prefix + String.format("%04d", nextNumber);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat generate nomor faktur", e);
        }
        // Fallback: nomor pertama hari ini
        return prefix + "0001";
    }

    /**
     * Menyimpan transaksi penjualan secara lengkap menggunakan JDBC Transaction.
     * Proses:
     * 1. Menonaktifkan auto-commit
     * 2. INSERT ke tb_penjualan dan ambil generated id_jual
     * 3. INSERT setiap detail ke tb_detail_penjualan
     * 4. UPDATE stok barang untuk setiap item (stok = stok - jumlah_beli)
     * 5. COMMIT jika semua berhasil
     * 6. ROLLBACK jika ada kegagalan
     *
     * @param p       objek Penjualan (header transaksi)
     * @param details daftar DetailPenjualan (item-item yang dibeli)
     * @return true jika seluruh transaksi berhasil, false jika gagal (di-rollback)
     */
    public boolean simpanTransaksi(Penjualan p, List<DetailPenjualan> details) {
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            // === STEP 1: Nonaktifkan auto-commit untuk memulai transaksi ===
            conn.setAutoCommit(false);

            // === STEP 2: INSERT header penjualan ===
            String sqlPenjualan = "INSERT INTO tb_penjualan (no_faktur, tgl_transaksi, id_customer, total_bayar, id_user) "
                                + "VALUES (?, ?, ?, ?, ?)";

            int idJual;
            try (PreparedStatement psPenjualan = conn.prepareStatement(sqlPenjualan, Statement.RETURN_GENERATED_KEYS)) {
                psPenjualan.setString(1, p.getNoFaktur());
                psPenjualan.setDate(2, Date.valueOf(p.getTglTransaksi()));
                psPenjualan.setString(3, p.getIdCustomer());
                psPenjualan.setDouble(4, p.getTotalBayar());
                psPenjualan.setInt(5, p.getIdUser());

                int rowsInserted = psPenjualan.executeUpdate();
                if (rowsInserted == 0) {
                    throw new SQLException("Gagal menyimpan data penjualan, tidak ada baris yang terinsert.");
                }

                // Ambil generated key (id_jual)
                try (ResultSet generatedKeys = psPenjualan.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        idJual = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Gagal mendapatkan ID penjualan yang di-generate.");
                    }
                }
            }

            // === STEP 3: INSERT setiap detail penjualan ===
            String sqlDetail = "INSERT INTO tb_detail_penjualan (id_jual, id_barang, harga_satuan, jumlah_beli, subtotal) "
                             + "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail)) {
                for (DetailPenjualan detail : details) {
                    psDetail.setInt(1, idJual);
                    psDetail.setString(2, detail.getIdBarang());
                    psDetail.setDouble(3, detail.getHargaSatuan());
                    psDetail.setInt(4, detail.getJumlahBeli());
                    psDetail.setDouble(5, detail.getSubtotal());
                    psDetail.addBatch();
                }
                // Eksekusi batch insert
                int[] batchResults = psDetail.executeBatch();
                for (int result : batchResults) {
                    if (result == Statement.EXECUTE_FAILED) {
                        throw new SQLException("Gagal menyimpan salah satu detail penjualan.");
                    }
                }
            }

            // === STEP 4: UPDATE stok barang untuk setiap item ===
            String sqlUpdateStok = "UPDATE tb_barang SET stok = stok - ? WHERE id_barang = ? AND stok >= ?";

            try (PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {
                for (DetailPenjualan detail : details) {
                    psStok.setInt(1, detail.getJumlahBeli());
                    psStok.setString(2, detail.getIdBarang());
                    psStok.setInt(3, detail.getJumlahBeli()); // Pastikan stok mencukupi
                    int updatedRows = psStok.executeUpdate();

                    if (updatedRows == 0) {
                        throw new SQLException("Stok tidak mencukupi untuk barang: " + detail.getIdBarang());
                    }
                }
            }

            // === STEP 5: COMMIT transaksi ===
            conn.commit();
            LOGGER.log(Level.INFO, "Transaksi berhasil disimpan: " + p.getNoFaktur());
            return true;

        } catch (SQLException e) {
            // === STEP 6: ROLLBACK jika ada kegagalan ===
            LOGGER.log(Level.SEVERE, "Error saat menyimpan transaksi, melakukan ROLLBACK: " + p.getNoFaktur(), e);
            if (conn != null) {
                try {
                    conn.rollback();
                    LOGGER.log(Level.INFO, "ROLLBACK berhasil untuk transaksi: " + p.getNoFaktur());
                } catch (SQLException rollbackEx) {
                    LOGGER.log(Level.SEVERE, "Error saat ROLLBACK transaksi", rollbackEx);
                }
            }
            return false;

        } finally {
            // === STEP 7: Kembalikan auto-commit dan tutup connection ===
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    LOGGER.log(Level.SEVERE, "Error saat mengembalikan auto-commit", e);
                }
                try {
                    conn.close();
                } catch (SQLException e) {
                    LOGGER.log(Level.SEVERE, "Error saat menutup connection", e);
                }
            }
        }
    }

    /**
     * Mengambil semua data penjualan beserta nama customer dan nama kasir.
     * Menggunakan JOIN ke tb_customer dan tb_user.
     *
     * @return daftar semua penjualan
     */
    public List<Penjualan> getAll() {
        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nama_customer, u.nama_lengkap AS nama_kasir "
                   + "FROM tb_penjualan p "
                   + "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer "
                   + "LEFT JOIN tb_user u ON p.id_user = u.id_user "
                   + "ORDER BY p.id_jual DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Penjualan p = mapResultSetToPenjualan(rs);
                list.add(p);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil semua data penjualan", e);
        }
        return list;
    }

    /**
     * Mengambil data penjualan berdasarkan rentang tanggal.
     *
     * @param from tanggal awal (inclusive)
     * @param to   tanggal akhir (inclusive)
     * @return daftar penjualan dalam rentang tanggal
     */
    public List<Penjualan> getByDateRange(LocalDate from, LocalDate to) {
        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nama_customer, u.nama_lengkap AS nama_kasir "
                   + "FROM tb_penjualan p "
                   + "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer "
                   + "LEFT JOIN tb_user u ON p.id_user = u.id_user "
                   + "WHERE p.tgl_transaksi BETWEEN ? AND ? "
                   + "ORDER BY p.tgl_transaksi DESC, p.id_jual DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Penjualan p = mapResultSetToPenjualan(rs);
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil penjualan by date range", e);
        }
        return list;
    }

    /**
     * Mengambil penjualan berdasarkan No Faktur.
     *
     * @param noFaktur nomor faktur
     * @return objek Penjualan jika ditemukan, null jika tidak
     */
    public Penjualan getByNoFaktur(String noFaktur) {
        String sql = "SELECT p.*, c.nama_customer, u.nama_lengkap AS nama_kasir "
                   + "FROM tb_penjualan p "
                   + "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer "
                   + "LEFT JOIN tb_user u ON p.id_user = u.id_user "
                   + "WHERE p.no_faktur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, noFaktur);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPenjualan(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil penjualan by no_faktur", e);
        }
        return null;
    }

    /**
     * Mengambil data penjualan berdasarkan customer tertentu.
     *
     * @param idCustomer ID customer untuk filter
     * @return daftar penjualan oleh customer tersebut
     */
    public List<Penjualan> getByCustomer(String idCustomer) {
        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nama_customer, u.nama_lengkap AS nama_kasir "
                   + "FROM tb_penjualan p "
                   + "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer "
                   + "LEFT JOIN tb_user u ON p.id_user = u.id_user "
                   + "WHERE p.id_customer = ? "
                   + "ORDER BY p.id_jual DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idCustomer);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Penjualan p = mapResultSetToPenjualan(rs);
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil penjualan by customer: " + idCustomer, e);
        }
        return list;
    }

    /**
     * Mengambil data penjualan berdasarkan kasir tertentu.
     *
     * @param idUser ID user/kasir untuk filter
     * @return daftar penjualan oleh kasir tersebut
     */
    public List<Penjualan> getByKasir(int idUser) {
        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nama_customer, u.nama_lengkap AS nama_kasir "
                   + "FROM tb_penjualan p "
                   + "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer "
                   + "LEFT JOIN tb_user u ON p.id_user = u.id_user "
                   + "WHERE p.id_user = ? "
                   + "ORDER BY p.id_jual DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUser);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Penjualan p = mapResultSetToPenjualan(rs);
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil penjualan by kasir: " + idUser, e);
        }
        return list;
    }

    /**
     * Mengambil detail penjualan berdasarkan ID penjualan.
     * Termasuk nama barang dari JOIN ke tb_barang.
     *
     * @param idJual ID penjualan
     * @return daftar detail item dalam penjualan tersebut
     */
    public List<DetailPenjualan> getDetailByIdJual(int idJual) {
        List<DetailPenjualan> list = new ArrayList<>();
        String sql = "SELECT d.*, b.nama_barang FROM tb_detail_penjualan d "
                   + "LEFT JOIN tb_barang b ON d.id_barang = b.id_barang "
                   + "WHERE d.id_jual = ? ORDER BY d.id_detail ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idJual);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailPenjualan d = new DetailPenjualan();
                    d.setIdDetail(rs.getInt("id_detail"));
                    d.setIdJual(rs.getInt("id_jual"));
                    d.setIdBarang(rs.getString("id_barang"));
                    d.setHargaSatuan(rs.getDouble("harga_satuan"));
                    d.setJumlahBeli(rs.getInt("jumlah_beli"));
                    d.setSubtotal(rs.getDouble("subtotal"));
                    d.setNamaBarang(rs.getString("nama_barang"));
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil detail penjualan id_jual: " + idJual, e);
        }
        return list;
    }

    /**
     * Menghitung total transaksi yang terjadi pada hari ini.
     *
     * @return jumlah transaksi hari ini
     */
    public int getTotalTransaksiHariIni() {
        String sql = "SELECT COUNT(*) AS total FROM tb_penjualan WHERE tgl_transaksi = CURDATE()";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menghitung total transaksi hari ini", e);
        }
        return 0;
    }

    /**
     * Menghitung total pendapatan (SUM total_bayar) pada hari ini.
     *
     * @return total pendapatan hari ini
     */
    public double getPendapatanHariIni() {
        String sql = "SELECT COALESCE(SUM(total_bayar), 0) AS pendapatan FROM tb_penjualan WHERE tgl_transaksi = CURDATE()";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("pendapatan");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat menghitung pendapatan hari ini", e);
        }
        return 0.0;
    }

    /**
     * Mengambil data penjualan harian untuk N hari terakhir.
     * Digunakan untuk menampilkan grafik/chart penjualan harian di dashboard.
     * Menggunakan LinkedHashMap agar urutan tanggal tetap terjaga.
     *
     * @param days jumlah hari terakhir yang akan diambil datanya
     * @return map dengan key=tanggal (format yyyy-MM-dd), value=total penjualan
     */
    public Map<String, Double> getPenjualanHarian(int days) {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT tgl_transaksi, COALESCE(SUM(total_bayar), 0) AS total "
                   + "FROM tb_penjualan "
                   + "WHERE tgl_transaksi >= DATE_SUB(CURDATE(), INTERVAL ? DAY) "
                   + "GROUP BY tgl_transaksi "
                   + "ORDER BY tgl_transaksi ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, days - 1); // Termasuk hari ini

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tanggal = rs.getDate("tgl_transaksi").toLocalDate()
                                      .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    double total = rs.getDouble("total");
                    map.put(tanggal, total);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saat mengambil data penjualan harian", e);
        }
        return map;
    }

    /**
     * Helper method untuk mapping ResultSet ke objek Penjualan.
     * Mengurangi duplikasi kode pada method-method yang membaca data penjualan.
     *
     * @param rs ResultSet yang sudah diposisikan pada baris yang valid
     * @return objek Penjualan yang sudah terisi data
     * @throws SQLException jika terjadi error saat membaca ResultSet
     */
    private Penjualan mapResultSetToPenjualan(ResultSet rs) throws SQLException {
        Penjualan p = new Penjualan();
        p.setIdJual(rs.getInt("id_jual"));
        p.setNoFaktur(rs.getString("no_faktur"));
        p.setTglTransaksi(rs.getDate("tgl_transaksi").toLocalDate());
        p.setIdCustomer(rs.getString("id_customer"));
        p.setTotalBayar(rs.getDouble("total_bayar"));
        p.setIdUser(rs.getInt("id_user"));
        p.setNamaCustomer(rs.getString("nama_customer"));
        p.setNamaKasir(rs.getString("nama_kasir"));
        return p;
    }
}
