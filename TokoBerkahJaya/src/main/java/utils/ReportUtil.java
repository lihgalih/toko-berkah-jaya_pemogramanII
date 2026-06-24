package utils;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
import net.sf.jasperreports.view.JasperViewer;

import java.io.InputStream;
import java.sql.Connection;
import java.util.Map;

/**
 * ReportUtil - Utility class untuk operasi JasperReports.
 * 
 * Menyediakan method statis untuk:
 * - Menampilkan report dalam JasperViewer (preview)
 * - Mengekspor report ke file PDF
 * - Mengirim report langsung ke printer
 * 
 * Semua method memerlukan:
 * - Path JRXML (relatif ke classpath, misal: "/reports/struk_penjualan.jrxml")
 * - Parameter report dalam bentuk Map<String, Object>
 * - Koneksi database aktif
 * 
 * @author POS Toko Berkah Jaya
 */
public class ReportUtil {

    // Private constructor — mencegah instansiasi
    private ReportUtil() {
        // Utility class, tidak boleh diinstansiasi
    }

    /**
     * Menampilkan report dalam JasperViewer (jendela preview).
     * 
     * Alur:
     * 1. Compile JRXML dari classpath menjadi JasperReport
     * 2. Fill report dengan parameter dan koneksi database
     * 3. Tampilkan dalam JasperViewer (non-exit-on-close)
     * 
     * @param jrxmlPath  path JRXML relatif ke classpath (misal: "/reports/struk_penjualan.jrxml")
     * @param parameters parameter report (bisa null jika tidak ada)
     * @param conn       koneksi database aktif
     */
    public static void showReport(String jrxmlPath, Map<String, Object> parameters, Connection conn) {
        try {
            // Compile dan isi report
            JasperPrint jasperPrint = compileAndFillReport(jrxmlPath, parameters, conn);

            // Tampilkan dalam JasperViewer
            // false = jangan keluar aplikasi saat viewer ditutup
            JasperViewer viewer = new JasperViewer(jasperPrint, false);
            viewer.setTitle("Laporan - Toko Berkah Jaya");
            viewer.setVisible(true);

            AppLogger.info("Report berhasil ditampilkan: " + jrxmlPath);

        } catch (JRException e) {
            String errorMsg = "Gagal menampilkan laporan: " + e.getMessage();
            AppLogger.error(errorMsg, e);
            AlertUtil.showError("Error Laporan", errorMsg);
        } catch (Exception e) {
            String errorMsg = "Terjadi kesalahan saat memproses laporan: " + e.getMessage();
            AppLogger.error(errorMsg, e);
            AlertUtil.showError("Error Laporan", errorMsg);
        }
    }

    /**
     * Mengekspor report ke file PDF.
     * 
     * @param jrxmlPath  path JRXML relatif ke classpath
     * @param parameters parameter report
     * @param conn       koneksi database aktif
     * @param outputPath path lengkap file PDF output (misal: "D:/laporan/penjualan.pdf")
     */
    public static void exportToPdf(String jrxmlPath, Map<String, Object> parameters,
                                   Connection conn, String outputPath) {
        try {
            // Compile dan isi report
            JasperPrint jasperPrint = compileAndFillReport(jrxmlPath, parameters, conn);

            // Ekspor menggunakan JRPdfExporter (API modern)
            JRPdfExporter exporter = new JRPdfExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputPath));

            // Konfigurasi PDF opsional
            SimplePdfExporterConfiguration config = new SimplePdfExporterConfiguration();
            config.setMetadataAuthor("Toko Berkah Jaya");
            config.setMetadataTitle("Laporan Toko Berkah Jaya");
            exporter.setConfiguration(config);

            exporter.exportReport();

            AppLogger.info("Report berhasil diekspor ke PDF: " + outputPath);
            AlertUtil.showSuccess("Laporan berhasil diekspor ke:\n" + outputPath);

        } catch (JRException e) {
            String errorMsg = "Gagal mengekspor laporan ke PDF: " + e.getMessage();
            AppLogger.error(errorMsg, e);
            AlertUtil.showError("Error Ekspor PDF", errorMsg);
        } catch (Exception e) {
            String errorMsg = "Terjadi kesalahan saat mengekspor PDF: " + e.getMessage();
            AppLogger.error(errorMsg, e);
            AlertUtil.showError("Error Ekspor PDF", errorMsg);
        }
    }

    /**
     * Mengirim report langsung ke printer default.
     * 
     * @param jrxmlPath  path JRXML relatif ke classpath
     * @param parameters parameter report
     * @param conn       koneksi database aktif
     */
    public static void printReport(String jrxmlPath, Map<String, Object> parameters, Connection conn) {
        try {
            // Compile dan isi report
            JasperPrint jasperPrint = compileAndFillReport(jrxmlPath, parameters, conn);

            // Cetak langsung ke printer
            // withPrintDialog = true agar user bisa memilih printer
            net.sf.jasperreports.engine.JasperPrintManager.printReport(
                    jasperPrint, true);

            AppLogger.info("Report berhasil dikirim ke printer: " + jrxmlPath);

        } catch (JRException e) {
            String errorMsg = "Gagal mencetak laporan: " + e.getMessage();
            AppLogger.error(errorMsg, e);
            AlertUtil.showError("Error Cetak", errorMsg);
        } catch (Exception e) {
            String errorMsg = "Terjadi kesalahan saat mencetak: " + e.getMessage();
            AppLogger.error(errorMsg, e);
            AlertUtil.showError("Error Cetak", errorMsg);
        }
    }

    /**
     * Method internal untuk meng-compile JRXML dan mengisi report dengan data.
     * 
     * @param jrxmlPath  path JRXML relatif ke classpath
     * @param parameters parameter report
     * @param conn       koneksi database aktif
     * @return objek JasperPrint yang sudah terisi data
     * @throws JRException jika terjadi error saat compile atau fill
     */
    private static JasperPrint compileAndFillReport(String jrxmlPath,
                                                     Map<String, Object> parameters,
                                                     Connection conn) throws JRException {
        // Load JRXML dari classpath sebagai InputStream
        InputStream jrxmlStream = ReportUtil.class.getResourceAsStream(jrxmlPath);
        if (jrxmlStream == null) {
            throw new JRException("File JRXML tidak ditemukan di classpath: " + jrxmlPath);
        }

        // Compile JRXML menjadi JasperReport
        AppLogger.info("Mengcompile report: " + jrxmlPath);
        JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

        // Isi report dengan parameter dan data dari database
        AppLogger.info("Mengisi report dengan data...");
        JasperPrint jasperPrint = JasperFillManager.fillReport(
                jasperReport, parameters, conn);

        return jasperPrint;
    }
}
