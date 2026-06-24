package utils;

import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * ExcelExportUtil - Utility class untuk mengekspor data ke file Excel (.xlsx).
 * 
 * Menyediakan dua method utama:
 * 1. exportTableToExcel  — ekspor langsung dari JavaFX TableView
 * 2. exportLaporanToExcel — ekspor dari data generik (List of Map)
 * 
 * Fitur:
 * - Header row dengan styling (background hijau #2E7D32, teks putih, bold)
 * - Auto-size kolom
 * - FileChooser dialog untuk memilih lokasi simpan
 * - Notifikasi sukses/error
 * 
 * Menggunakan Apache POI XSSF untuk format .xlsx (Excel 2007+).
 * 
 * @author POS Toko Berkah Jaya
 */
public class ExcelExportUtil {

    // Warna header: hijau primary (#2E7D32)
    private static final byte[] HEADER_BG_COLOR = new byte[]{(byte) 0x2E, (byte) 0x7D, (byte) 0x32};

    // Warna teks header: putih
    private static final byte[] HEADER_TEXT_COLOR = new byte[]{(byte) 0xFF, (byte) 0xFF, (byte) 0xFF};

    // Private constructor — mencegah instansiasi
    private ExcelExportUtil() {
        // Utility class, tidak boleh diinstansiasi
    }

    /**
     * Mengekspor data dari JavaFX TableView ke file Excel (.xlsx).
     * 
     * Alur:
     * 1. Membuat XSSFWorkbook baru
     * 2. Membuat sheet dengan nama "Data"
     * 3. Menulis header row dari nama-nama kolom TableView
     * 4. Menulis data row dari items TableView
     * 5. Auto-size semua kolom
     * 6. Menampilkan FileChooser untuk memilih lokasi simpan
     * 7. Menyimpan file dan menampilkan notifikasi
     * 
     * @param table    TableView yang akan diekspor (tipe wildcard)
     * @param fileName nama file default (tanpa ekstensi .xlsx)
     */
    @SuppressWarnings("unchecked")
    public static void exportTableToExcel(TableView<?> table, String fileName) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            // Buat sheet baru
            XSSFSheet sheet = workbook.createSheet("Data");

            // Buat style untuk header
            XSSFCellStyle headerStyle = createHeaderStyle(workbook);

            // Buat style untuk data
            XSSFCellStyle dataStyle = createDataStyle(workbook);

            // Ambil daftar kolom dari TableView
            ObservableList<? extends TableColumn<?, ?>> columns = table.getColumns();

            // === BARIS HEADER ===
            XSSFRow headerRow = sheet.createRow(0);
            for (int colIdx = 0; colIdx < columns.size(); colIdx++) {
                XSSFCell cell = headerRow.createCell(colIdx);
                cell.setCellValue(columns.get(colIdx).getText());
                cell.setCellStyle(headerStyle);
            }

            // === BARIS DATA ===
            ObservableList<?> items = table.getItems();
            for (int rowIdx = 0; rowIdx < items.size(); rowIdx++) {
                XSSFRow dataRow = sheet.createRow(rowIdx + 1);  // +1 karena baris 0 adalah header

                for (int colIdx = 0; colIdx < columns.size(); colIdx++) {
                    XSSFCell cell = dataRow.createCell(colIdx);
                    cell.setCellStyle(dataStyle);

                    // Ambil nilai sel menggunakan cell value factory dari kolom
                    TableColumn<?, ?> column = columns.get(colIdx);
                    Object cellValue = column.getCellData(rowIdx);

                    // Set nilai sel berdasarkan tipe data
                    if (cellValue == null) {
                        cell.setCellValue("");
                    } else if (cellValue instanceof Number) {
                        cell.setCellValue(((Number) cellValue).doubleValue());
                    } else {
                        cell.setCellValue(cellValue.toString());
                    }
                }
            }

            // === AUTO-SIZE KOLOM ===
            for (int colIdx = 0; colIdx < columns.size(); colIdx++) {
                sheet.autoSizeColumn(colIdx);
                // Tambahkan sedikit padding (500 unit = ~2 karakter)
                int currentWidth = sheet.getColumnWidth(colIdx);
                sheet.setColumnWidth(colIdx, currentWidth + 500);
            }

            // === SIMPAN FILE ===
            saveWorkbook(workbook, fileName);

        } catch (IOException e) {
            String errorMsg = "Gagal mengekspor data ke Excel: " + e.getMessage();
            AppLogger.error(errorMsg, e);
            AlertUtil.showError("Error Ekspor Excel", errorMsg);
        } catch (Exception e) {
            String errorMsg = "Terjadi kesalahan saat mengekspor Excel: " + e.getMessage();
            AppLogger.error(errorMsg, e);
            AlertUtil.showError("Error Ekspor Excel", errorMsg);
        }
    }

    /**
     * Mengekspor data generik (List of Map) ke file Excel (.xlsx).
     * 
     * Cocok untuk data yang bukan berasal dari TableView,
     * misalnya hasil query langsung dari database.
     * 
     * @param data     list berisi Map, setiap Map adalah satu baris data
     *                 dengan key = nama kolom, value = nilai sel
     * @param headers  array nama-nama kolom header (juga digunakan sebagai key Map)
     * @param fileName nama file default (tanpa ekstensi .xlsx)
     */
    public static void exportLaporanToExcel(List<Map<String, Object>> data,
                                            String[] headers, String fileName) {
        if (data == null || data.isEmpty()) {
            AlertUtil.showWarning("Peringatan", "Tidak ada data untuk diekspor.");
            return;
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            // Buat sheet baru
            XSSFSheet sheet = workbook.createSheet("Laporan");

            // Buat style untuk header dan data
            XSSFCellStyle headerStyle = createHeaderStyle(workbook);
            XSSFCellStyle dataStyle = createDataStyle(workbook);

            // === BARIS HEADER ===
            XSSFRow headerRow = sheet.createRow(0);
            for (int colIdx = 0; colIdx < headers.length; colIdx++) {
                XSSFCell cell = headerRow.createCell(colIdx);
                cell.setCellValue(headers[colIdx]);
                cell.setCellStyle(headerStyle);
            }

            // === BARIS DATA ===
            for (int rowIdx = 0; rowIdx < data.size(); rowIdx++) {
                XSSFRow dataRow = sheet.createRow(rowIdx + 1);
                Map<String, Object> rowData = data.get(rowIdx);

                for (int colIdx = 0; colIdx < headers.length; colIdx++) {
                    XSSFCell cell = dataRow.createCell(colIdx);
                    cell.setCellStyle(dataStyle);

                    // Ambil nilai dari Map menggunakan header sebagai key
                    Object value = rowData.get(headers[colIdx]);

                    if (value == null) {
                        cell.setCellValue("");
                    } else if (value instanceof Number) {
                        cell.setCellValue(((Number) value).doubleValue());
                    } else if (value instanceof java.util.Date) {
                        cell.setCellValue(value.toString());
                    } else {
                        cell.setCellValue(value.toString());
                    }
                }
            }

            // === AUTO-SIZE KOLOM ===
            for (int colIdx = 0; colIdx < headers.length; colIdx++) {
                sheet.autoSizeColumn(colIdx);
                int currentWidth = sheet.getColumnWidth(colIdx);
                sheet.setColumnWidth(colIdx, currentWidth + 500);
            }

            // === SIMPAN FILE ===
            saveWorkbook(workbook, fileName);

        } catch (IOException e) {
            String errorMsg = "Gagal mengekspor laporan ke Excel: " + e.getMessage();
            AppLogger.error(errorMsg, e);
            AlertUtil.showError("Error Ekspor Excel", errorMsg);
        } catch (Exception e) {
            String errorMsg = "Terjadi kesalahan saat mengekspor Excel: " + e.getMessage();
            AppLogger.error(errorMsg, e);
            AlertUtil.showError("Error Ekspor Excel", errorMsg);
        }
    }

    /**
     * Membuat CellStyle untuk header row.
     * Background hijau (#2E7D32), teks putih bold, center alignment, border tipis.
     * 
     * @param workbook workbook tempat style dibuat
     * @return XSSFCellStyle untuk header
     */
    private static XSSFCellStyle createHeaderStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();

        // Background color: hijau primary #2E7D32
        XSSFColor bgColor = new XSSFColor(HEADER_BG_COLOR, null);
        style.setFillForegroundColor(bgColor);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Font: bold, putih, ukuran 11
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setColor(new XSSFColor(HEADER_TEXT_COLOR, null));
        font.setFontHeightInPoints((short) 11);
        font.setFontName("Arial");
        style.setFont(font);

        // Alignment: center
        style.setAlignment(HorizontalAlignment.CENTER);

        // Border: thin di semua sisi
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        return style;
    }

    /**
     * Membuat CellStyle untuk data row.
     * Border tipis, font standar.
     * 
     * @param workbook workbook tempat style dibuat
     * @return XSSFCellStyle untuk data
     */
    private static XSSFCellStyle createDataStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();

        // Font standar
        XSSFFont font = workbook.createFont();
        font.setFontHeightInPoints((short) 10);
        font.setFontName("Arial");
        style.setFont(font);

        // Border: thin di semua sisi
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        return style;
    }

    /**
     * Menampilkan FileChooser dan menyimpan workbook ke file yang dipilih user.
     * 
     * @param workbook workbook yang akan disimpan
     * @param fileName nama file default (tanpa ekstensi)
     * @throws IOException jika gagal menulis file
     */
    private static void saveWorkbook(XSSFWorkbook workbook, String fileName) throws IOException {
        // Buat FileChooser untuk memilih lokasi simpan
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan File Excel");
        fileChooser.setInitialFileName(fileName + ".xlsx");

        // Filter ekstensi: hanya file .xlsx
        FileChooser.ExtensionFilter excelFilter =
                new FileChooser.ExtensionFilter("Excel Files (*.xlsx)", "*.xlsx");
        fileChooser.getExtensionFilters().add(excelFilter);

        // Set direktori awal ke Desktop user (jika tersedia)
        String userHome = System.getProperty("user.home");
        File desktopDir = new File(userHome, "Desktop");
        if (desktopDir.exists()) {
            fileChooser.setInitialDirectory(desktopDir);
        }

        // Tampilkan dialog save — perlu mendapatkan Stage aktif
        // Menggunakan null sebagai owner window (akan centered di screen)
        File selectedFile = fileChooser.showSaveDialog(null);

        if (selectedFile != null) {
            // Pastikan ekstensi .xlsx
            String filePath = selectedFile.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".xlsx")) {
                filePath += ".xlsx";
                selectedFile = new File(filePath);
            }

            // Tulis workbook ke file
            try (FileOutputStream fos = new FileOutputStream(selectedFile)) {
                workbook.write(fos);
            }

            AppLogger.info("Data berhasil diekspor ke: " + selectedFile.getAbsolutePath());
            AlertUtil.showSuccess("Data berhasil diekspor ke:\n" + selectedFile.getAbsolutePath());
        } else {
            // User membatalkan dialog simpan
            AppLogger.info("Ekspor Excel dibatalkan oleh user.");
        }
    }
}
