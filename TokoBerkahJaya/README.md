# POS Toko Berkah Jaya

Aplikasi Point of Sale (POS) profesional yang dibangun dengan **JavaFX** dan **MySQL**, menggunakan arsitektur MVC, dirancang sepenuhnya untuk bisa dibuka secara langsung melalui **Apache NetBeans 18** sebagai proyek Maven.

## Persyaratan Sistem (Environment)
- **IDE**: Apache NetBeans IDE 18
- **Java**: JDK 16.0.2
- **Database**: XAMPP (MySQL/MariaDB pada localhost:3306)
- **OS**: Windows 10

## Cara Menjalankan Proyek di NetBeans 18

### 1. Import Database ke MySQL (XAMPP)
1. Buka **XAMPP Control Panel** dan start modul **MySQL** dan **Apache**.
2. Buka browser dan pergi ke `http://localhost/phpmyadmin/`.
3. Buat database baru dengan nama `db_toko_berkah_jaya`.
4. Pilih database tersebut, lalu klik tab **Import**.
5. Klik **Choose File** dan pilih file `database/database.sql` yang ada di dalam folder proyek ini.
6. Klik **Import** di bagian bawah halaman.

### 2. Membuka Proyek di NetBeans 18
1. Buka **Apache NetBeans 18**.
2. Pilih menu **File** -> **Open Project...** (atau tekan `Ctrl+Shift+O`).
3. Navigasikan ke folder `D:\Galih penting\Toko Berkah Jaya\TokoBerkahJaya` dan klik **Open Project**.
4. NetBeans akan mengenali ini sebagai proyek Maven (ikon berbentuk mangkuk 'M').
5. **Tunggu** beberapa saat hingga indikator di pojok kanan bawah selesai ("Background scanning of project"). NetBeans akan secara otomatis men-download semua dependencies Maven (JavaFX, MySQL, JasperReports, dll). Anda **tidak perlu** mengunduh JAR secara manual.

### 3. Konfigurasi (Opsional)
Jika Anda menggunakan username/password MySQL selain default XAMPP (`root` / *kosong*), ubah konfigurasinya pada file:
`src/main/resources/config.properties`

### 4. Menjalankan Aplikasi
1. Klik kanan pada proyek `TokoBerkahJaya` di panel **Projects**.
2. Pilih **Run** (atau tekan `F6`).
3. NetBeans akan meng-compile dan menjalankan file `Launcher.java` secara otomatis.

## Kredensial Login Default
Setelah aplikasi terbuka, silakan gunakan akun berikut untuk login:
- **Username**: `admin`
- **Password**: `admin123`
- **Hak Akses**: ADMIN

## Struktur Proyek
Proyek ini dibuat menggunakan standar Maven non-modular untuk mempermudah kompatibilitas library:
- `src/main/java/` : Source code program (Launcher, MainApp, Controllers, Models, DAOs).
- `src/main/resources/` : File UI (FXML), Styling (CSS), Konfigurasi (Properties), dan template cetak (JRXML).
- `database/` : File struktur dan data awal database.
- `pom.xml` : Pengaturan library Maven dan plugin kompilasi Java 16.

## Known Limitations
- Modul pencetakan (`struk_penjualan.jrxml` & `laporan_penjualan.jrxml`) hanya sebagai kerangka dasar desain.
- Peringatan "*Illegal reflective access*" mungkin muncul di log terminal NetBeans saat aplikasi dijalankan (terkait dengan library lawas yang berjalan di Java 16), namun tidak akan mempengaruhi performa maupun fungsionalitas UI.
