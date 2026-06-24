package service;

import dao.BarangDAO;
import dao.PenjualanDAO;
import model.Barang;
import model.DetailPenjualan;
import model.Penjualan;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service layer untuk proses penjualan/transaksi.
 * Menyediakan validasi bisnis dan kalkulasi sebelum menyimpan transaksi ke database.
 */
public class PenjualanService {

    private static final Logger LOGGER = Logger.getLogger(PenjualanService.class.getName());

    private final PenjualanDAO penjualanDAO;
    private final BarangDAO barangDAO;

    /**
     * Constructor dengan dependency injection.
     */
    public PenjualanService() {
        this.penjualanDAO = new PenjualanDAO();
        this.barangDAO = new BarangDAO();
    }

    /**
     * Generate nomor faktur baru.
     * Mendelegasikan ke PenjualanDAO.
     *
     * @return nomor faktur unik format INV-YYYYMMDD-XXXX
     */
    public String generateNoFaktur() {
        return penjualanDAO.generateNoFaktur();
    }

    /**
     * Memproses transaksi penjualan secara lengkap.
     * Melakukan validasi bisnis sebelum menyimpan ke database:
     * 1. Daftar item tidak boleh kosong
     * 2. Semua stok barang harus mencukupi
     * 3. Total bayar harus lebih dari 0
     *
     * @param p       objek Penjualan (header transaksi)
     * @param details daftar DetailPenjualan (item-item yang dibeli)
     * @return true jika transaksi berhasil, false jika gagal validasi atau penyimpanan
     */
    public boolean prosesTransaksi(Penjualan p, List<DetailPenjualan> details) {
        try {
            // === Validasi 1: Daftar item tidak boleh kosong ===
            if (details == null || details.isEmpty()) {
                LOGGER.log(Level.WARNING, "Transaksi ditolak: daftar item kosong");
                return false;
            }

            // === Validasi 2: Semua stok barang harus mencukupi ===
            for (DetailPenjualan detail : details) {
                if (!validateStok(detail.getIdBarang(), detail.getJumlahBeli())) {
                    LOGGER.log(Level.WARNING,
                            "Transaksi ditolak: stok tidak cukup untuk barang {0}, dibutuhkan {1}",
                            new Object[]{detail.getIdBarang(), detail.getJumlahBeli()});
                    return false;
                }
            }

            // === Validasi 3: Total bayar harus lebih dari 0 ===
            if (p.getTotalBayar() <= 0) {
                LOGGER.log(Level.WARNING, "Transaksi ditolak: total bayar <= 0");
                return false;
            }

            // === Simpan transaksi ke database (delegasi ke DAO) ===
            boolean result = penjualanDAO.simpanTransaksi(p, details);

            if (result) {
                LOGGER.log(Level.INFO, "Transaksi berhasil diproses: {0}", p.getNoFaktur());
            } else {
                LOGGER.log(Level.WARNING, "Transaksi gagal diproses: {0}", p.getNoFaktur());
            }

            return result;

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saat memproses transaksi: " + p.getNoFaktur(), e);
            return false;
        }
    }

    /**
     * Memvalidasi apakah stok barang mencukupi untuk jumlah pembelian yang diminta.
     *
     * @param idBarang   ID barang yang akan dicek stoknya
     * @param jumlahBeli jumlah yang ingin dibeli
     * @return true jika stok mencukupi (stok >= jumlahBeli), false jika tidak
     */
    public boolean validateStok(String idBarang, int jumlahBeli) {
        try {
            Barang barang = barangDAO.getById(idBarang);
            if (barang == null) {
                LOGGER.log(Level.WARNING, "Barang tidak ditemukan: {0}", idBarang);
                return false;
            }
            return barang.getStok() >= jumlahBeli;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saat validasi stok: " + idBarang, e);
            return false;
        }
    }

    /**
     * Menghitung subtotal untuk satu item (harga x quantity).
     *
     * @param harga harga satuan barang
     * @param qty   jumlah barang yang dibeli
     * @return hasil perkalian harga x qty
     */
    public double hitungSubtotal(double harga, int qty) {
        return harga * qty;
    }

    /**
     * Menghitung total seluruh transaksi dari daftar detail penjualan.
     * Menjumlahkan semua subtotal dari setiap item.
     *
     * @param details daftar DetailPenjualan
     * @return total keseluruhan transaksi
     */
    public double hitungTotal(List<DetailPenjualan> details) {
        if (details == null || details.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (DetailPenjualan detail : details) {
            total += detail.getSubtotal();
        }
        return total;
    }

    /**
     * Menghitung uang kembalian.
     *
     * @param totalBayar total yang harus dibayar
     * @param uangBayar  uang yang diberikan pembeli
     * @return uang kembalian (uangBayar - totalBayar)
     */
    public double hitungKembalian(double totalBayar, double uangBayar) {
        return uangBayar - totalBayar;
    }
}
