package utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * ValidationUtil - Utility class untuk validasi input dan formatting angka.
 * 
 * Menyediakan method-method statis untuk:
 * - Validasi string kosong, numerik, positif, non-negatif
 * - Validasi format nomor telepon
 * - Formatting mata uang Rupiah (Rp) dan angka dengan pemisah ribuan
 * 
 * @author POS Toko Berkah Jaya
 */
public class ValidationUtil {

    // Locale Indonesia untuk formatting mata uang dan angka
    private static final Locale LOCALE_ID = new Locale("id", "ID");

    // Pattern regex untuk validasi nomor telepon:
    //   - Opsional diawali dengan "+"
    //   - Diikuti 10 sampai 15 digit angka
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?\\d{10,15}$");

    // NumberFormat untuk format Rupiah
    private static final NumberFormat RUPIAH_FORMAT;

    // NumberFormat untuk format angka biasa dengan pemisah ribuan
    private static final NumberFormat NUMBER_FORMAT;

    static {
        // Inisialisasi formatter Rupiah: Rp 1.000.000
        RUPIAH_FORMAT = NumberFormat.getCurrencyInstance(LOCALE_ID);
        // Hilangkan desimal untuk Rupiah (tidak pakai koma/sen)
        RUPIAH_FORMAT.setMaximumFractionDigits(0);
        RUPIAH_FORMAT.setMinimumFractionDigits(0);

        // Inisialisasi formatter angka biasa: 1.000.000
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(LOCALE_ID);
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        NUMBER_FORMAT = new DecimalFormat("#,##0", symbols);
    }

    // Private constructor — mencegah instansiasi
    private ValidationUtil() {
        // Utility class, tidak boleh diinstansiasi
    }

    /**
     * Mengecek apakah semua string yang diberikan tidak null dan tidak blank.
     * 
     * @param values satu atau lebih string yang akan dicek
     * @return true jika SEMUA string tidak null dan tidak kosong/blank
     */
    public static boolean isNotEmpty(String... values) {
        if (values == null || values.length == 0) {
            return false;
        }
        for (String value : values) {
            if (value == null || value.isBlank()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Mengecek apakah string merupakan angka valid (integer atau desimal).
     * Mendukung angka negatif dan desimal dengan titik.
     * 
     * @param value string yang akan dicek
     * @return true jika string adalah angka valid
     */
    public static boolean isNumeric(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            Double.parseDouble(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Mengecek apakah string merupakan angka positif (> 0).
     * 
     * @param value string yang akan dicek
     * @return true jika string adalah angka dan nilainya lebih besar dari 0
     */
    public static boolean isPositiveNumber(String value) {
        if (!isNumeric(value)) {
            return false;
        }
        try {
            double number = Double.parseDouble(value.trim());
            return number > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Mengecek apakah string merupakan bilangan bulat non-negatif (>= 0).
     * Tidak mengizinkan desimal, hanya integer murni.
     * 
     * @param value string yang akan dicek
     * @return true jika string adalah integer >= 0
     */
    public static boolean isNonNegativeInteger(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            int number = Integer.parseInt(value.trim());
            return number >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Memvalidasi format nomor telepon.
     * Format valid: 10-15 digit, boleh diawali dengan "+".
     * Contoh valid: "081234567890", "+6281234567890"
     * 
     * @param phone string nomor telepon yang akan divalidasi
     * @return true jika format nomor telepon valid
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return false;
        }
        // Hapus spasi dan strip sebelum validasi
        String cleanPhone = phone.trim().replaceAll("[\\s-]", "");
        return PHONE_PATTERN.matcher(cleanPhone).matches();
    }

    /**
     * Memformat angka menjadi format mata uang Rupiah Indonesia.
     * Contoh: 1500000.0 → "Rp 1.500.000"
     * 
     * @param amount jumlah uang yang akan diformat
     * @return string dalam format Rupiah (misal: "Rp 1.500.000")
     */
    public static String formatRupiah(double amount) {
        // Format menggunakan NumberFormat Indonesia
        String formatted = RUPIAH_FORMAT.format(amount);
        
        // Pastikan format "Rp " (dengan spasi) konsisten
        // NumberFormat Indonesia bisa menghasilkan "Rp" tanpa spasi di beberapa JDK
        if (formatted.startsWith("Rp") && !formatted.startsWith("Rp ")) {
            formatted = "Rp " + formatted.substring(2);
        }
        
        return formatted;
    }

    /**
     * Memformat angka dengan pemisah ribuan (titik) tanpa simbol mata uang.
     * Contoh: 1500000.0 → "1.500.000"
     * 
     * @param amount angka yang akan diformat
     * @return string angka dengan pemisah ribuan
     */
    public static String formatNumber(double amount) {
        return NUMBER_FORMAT.format(amount);
    }

    /**
     * Mengecek apakah panjang string berada dalam rentang yang ditentukan.
     * 
     * @param value string yang akan dicek
     * @param min   panjang minimum (inklusif)
     * @param max   panjang maksimum (inklusif)
     * @return true jika panjang string dalam rentang [min, max]
     */
    public static boolean isLengthInRange(String value, int min, int max) {
        if (value == null) {
            return false;
        }
        int length = value.trim().length();
        return length >= min && length <= max;
    }

    /**
     * Mengecek apakah string kosong atau null.
     */
    public static boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }

    /**
     * Mengecek apakah string dapat diparse menjadi double.
     */
    public static boolean isValidDouble(String value) {
        if (isEmpty(value)) return false;
        try {
            Double.parseDouble(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Mengecek apakah string dapat diparse menjadi integer.
     */
    public static boolean isValidInteger(String value) {
        if (isEmpty(value)) return false;
        try {
            Integer.parseInt(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
