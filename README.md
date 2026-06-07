# SELS - Smart Gadget Store

**SELS (Smart Enterprise & Log System) - Smart Gadget Store** adalah aplikasi manajemen retail toko gadget berbasis CLI (command-line interface) yang dibangun menggunakan bahasa pemrograman Java dan terintegrasi dengan database PostgreSQL. Proyek ini dirancang sebagai proyek akhir individu (UAS) untuk mata kuliah Pemrograman Berorientasi Objek (PBO) dengan mengimplementasikan seluruh pilar PBO, design pattern, multithreading, hingga I/O logging.

---

## 🌟 Fitur Utama

1. **Manajemen Produk (Product CRUD)**
   - Mendukung dua jenis produk: **Produk Fisik (Physical Product)** dan **Produk Digital (DigitalProduct)**.
   - Perhitungan biaya tambahan (*additional cost*) otomatis secara polimorfis (biaya pengiriman berdasarkan berat untuk fisik, biaya lisensi/nol untuk digital).
   - In-memory caching menggunakan `HashMap` untuk mempercepat pencarian produk berdasarkan ID.

2. **Manajemen Pelanggan (Customer CRUD)**
   - Pencatatan informasi pelanggan lengkap dengan validasi format data (email unik, nama tidak boleh kosong, nomor telepon).

3. **Transaksi Penjualan (Sale Transactions)**
   - Pembelian produk multi-item dalam satu transaksi (relasi komposisi).
   - Pengurangan stok produk otomatis secara aman saat transaksi berhasil.
   - Validasi stok produk sebelum transaksi diproses (melempar `InsufficientStockException` jika stok tidak mencukupi).

4. **Laporan Langsung (Live Report Background Thread)**
   - Sinkronisasi data dan pembuatan laporan berkala secara *real-time* setiap 10 detik melalui background thread (`ReportGeneratorThread`).
   - Laporan mencakup: jumlah total produk, total pelanggan, total transaksi, dan daftar 3 produk terlaris (*trending products*).
   - Thread dijalankan secara aman dan dapat dihentikan kapan saja ketika pengguna keluar dari menu laporan.

5. **Sistem Logging File Otomatis**
   - Pencatatan kegagalan koneksi database atau error sistem yang tidak terduga ke file `system_log.txt` menggunakan `BufferedWriter` dengan stempel waktu (*timestamp*) tanpa menimpa log sebelumnya.

---

## 🏗️ Arsitektur Proyek (Layered Architecture)

Aplikasi ini menggunakan pendekatan arsitektur berlapis (*layered architecture*) standar industri untuk memisahkan tanggung jawab kode secara modular:

```text
Main (Bootstrap)
 │
 ▼
Presentation Layer (UI Menus) ──> ui package (BaseMenu, MainMenu, dll)
 │
 ▼
Service Layer ──────────────────> service package (ProductService, dll)
 │
 ▼
DAO Layer ──────────────────────> dao package (ProductDAO, CustomerDAO, dll)
 │
 ▼
PostgreSQL Database
```

Setiap layer memiliki tanggung jawab sebagai berikut:
- **Main Layer**: Bertanggung jawab penuh hanya untuk mem-bootstrap aplikasi (memanggil `MainMenu`).
- **Presentation Layer (UI)**: Menangani interaksi dengan pengguna (menampilkan menu, membaca input, memvalidasi tipe input console, dan menampilkan data). Tidak boleh berisi query SQL maupun aturan bisnis (*business rules*).
- **Service Layer**: Menangani validasi bisnis, alur kerja aplikasi (workflow), serta in-memory caching.
- **DAO (Data Access Object) Layer**: Berinteraksi langsung dengan database PostgreSQL menggunakan JDBC `PreparedStatement` untuk melakukan operasi CRUD. Tidak boleh berisi input/output console.
- **Database Layer**: Mengelola koneksi tunggal ke database PostgreSQL melalui pola Singleton.

---

## 💻 Implementasi Konsep PBO & Fitur Java

Proyek ini telah memenuhi seluruh kriteria penilaian UAS Pemrograman Berorientasi Objek:

| Kriteria UAS | Deskripsi Implementasi pada SELS | Berkas Terkait |
| :--- | :--- | :--- |
| **Main Class** | Berisi titik masuk (`main`) aplikasi untuk melakukan bootstrap. | `Main.java` |
| **Class & Object** | Representasi entitas dunia nyata menjadi class dan objek Java. | `Product.java`, `Customer.java`, `Transaction.java` |
| **Encapsulation** | Semua variabel bersifat `private`. Validasi input dilakukan ketat di dalam setter & konstruktor. | Semua model di package `model` |
| **Abstraction** | Penggunaan interface `Sellable` dan abstract class `Product`. | `Sellable.java`, `Product.java` |
| **Inheritance** | Hierarki produk di mana `PhysicalProduct` dan `DigitalProduct` mewarisi class `Product`. | `PhysicalProduct.java`, `DigitalProduct.java` |
| **Sealed Class** | Penerapan struktur kelas tertutup Java dengan kata kunci `sealed` dan `permits`. | `Product.java` |
| **Polymorphism** | **Overriding**: `calculateAdditionalCost()` di subclass produk.<br>**Overloading**: `searchProduct(int)` (cache) dan `searchProduct(String)` (DB) pada `ProductService`. | `ProductService.java`, `PhysicalProduct.java`, `DigitalProduct.java` |
| **Object Relationships** | Komposisi kuat antara `Transaction`, `TransactionItem`, dan `Product`. | `Transaction.java`, `TransactionItem.java` |
| **Collection Framework** | Penggunaan `ArrayList` untuk list data dan `HashMap` untuk in-memory cache pencarian produk. | `ProductService.java`, `Transaction.java` |
| **Exception Handling** | Penanganan `SQLException` secara global, serta pelemparan custom exception runtime. | package `exception` |
| **JDBC CRUD** | Manipulasi data database menggunakan `PreparedStatement` untuk mencegah SQL Injection. | package `dao` |
| **File Logging** | Menulis error database ke file `system_log.txt` menggunakan `BufferedWriter` secara append. | `SystemLogger.java` |
| **Singleton Pattern** | Pembatasan instansiasi koneksi database PostgreSQL agar hanya ada satu koneksi aktif. | `DatabaseConnection.java` |
| **Multithreading** | Penggunaan thread latar belakang (`Runnable`) untuk Live Report asinkronus setiap 10 detik. | `ReportGeneratorThread.java`, `LiveReportView.java` |

---

## 📁 Struktur Direktori Proyek

```text
com.reza.sels
├── Main.java                        # Entry point aplikasi
├── dao/                             # Layer Akses Data (JDBC & SQL)
│   ├── CustomerDAO.java
│   ├── ProductDAO.java
│   └── TransactionDAO.java
├── database/                        # Konfigurasi Koneksi Database
│   └── DatabaseConnection.java      # Singleton Connection
├── exception/                       # Custom Exception Hierarchy
│   ├── CustomerNotFoundException.java
│   ├── InsufficientStockException.java
│   ├── ProductNotFoundException.java
│   └── ValidationException.java
├── logger/                          # Utilitas File Logging
│   └── SystemLogger.java
├── model/                           # Entitas & Hierarki Domain Model
│   ├── customer/
│   │   └── Customer.java
│   ├── product/
│   │   ├── DigitalProduct.java
│   │   ├── PhysicalProduct.java
│   │   ├── Product.java             # Sealed Abstract Class
│   │   └── Sellable.java            # Interface
│   └── transaction/
│       ├── Transaction.java
│       └── TransactionItem.java
├── service/                         # Layer Aturan Bisnis & Validasi
│   ├── CustomerService.java
│   ├── ProductService.java
│   └── TransactionService.java
├── thread/                          # Thread Latar Belakang
│   └── ReportGeneratorThread.java   # Runnable Live Report
└── ui/                              # Layer UI/Tampilan CLI
    ├── BaseMenu.java                # Abstract base class dengan helper input
    ├── CustomerMenu.java
    ├── LiveReportView.java          # Pengendali daur hidup background thread
    ├── MainMenu.java                # Navigasi utama
    ├── ProductMenu.java
    └── TransactionMenu.java
```

---

## 🗄️ Skema Database (PostgreSQL)

Skema database terdiri dari 4 tabel utama dengan relasi sebagai berikut:

![Diagram Database](public/postgres-sels_db-public.svg)

Script inisialisasi tabel dapat ditemukan pada berkas `schema.sql` dan data benih awal pada `seeder.sql`.

---

## 🚀 Panduan Instalasi & Cara Menjalankan

### Prasyarat
- **Java Development Kit (JDK)**: Versi 21 atau versi yang lebih baru (Disarankan JDK 25).
- **Database**: PostgreSQL (Berjalan di lokal atau cloud).
- **IDE**: VS Code (dengan ekstensi *Extension Pack for Java*) atau editor teks pilihan Anda.

### Langkah 1: Setup Database PostgreSQL
1. Masuk ke PostgreSQL server Anda:
   ```bash
   psql -U postgres
   ```
2. Buat database baru bernama `sels_db`:
   ```sql
   CREATE DATABASE sels_db;
   ```
3. Hubungkan ke database tersebut dan jalankan berkas `schema.sql` serta `seeder.sql`:
   ```bash
   psql -U postgres -d sels_db -f schema.sql
   psql -U postgres -d sels_db -f seeder.sql
   ```

### Langkah 2: Konfigurasi Kredensial Database
Sesuaikan konfigurasi database Anda pada berkas `config/db.properties`:
```properties
db.host=localhost
db.port=5432
db.name=sels_db
db.user=username_postgresql_anda
db.password=password_postgresql_anda
```

### Langkah 3: Menyiapkan Driver JDBC
Pastikan driver PostgreSQL JDBC (`.jar`) berada di dalam folder `lib/`. IDE modern seperti VS Code akan mendeteksi driver tersebut secara otomatis apabila diletakkan di sana.

### Langkah 4: Kompilasi dan Jalankan Aplikasi
Jika menggunakan terminal/CLI:
1. Kompilasi seluruh berkas Java:
   ```bash
   javac -d out -cp "lib/*" src/com/reza/sels/Main.java src/com/reza/sels/*/*.java src/com/reza/sels/*/*/*.java
   ```
2. Jalankan aplikasi:
   ```bash
   java -cp "out:lib/*" com.reza.sels.Main
   ```
*Catatan: Bagi pengguna VS Code, Anda cukup membuka berkas `Main.java` lalu menekan tombol **Run** atau **Debug** di pojok kanan atas.*

---

## 📝 Contoh File Log (`system_log.txt`)
Apabila koneksi database terputus atau terjadi kesalahan sistem yang fatal, log kesalahan akan tercatat seperti contoh di bawah ini tanpa menyebabkan aplikasi berhenti bekerja mendadak:
```text
2026-06-07 13:10:05
Database connection failed: Connection to localhost:5432 refused. Check that the hostname and port are correct and that the postmaster is accepting TCP/IP connections.

2026-06-07 13:15:22
ReportGeneratorThread error: FATAL: connection limit exceeded for non-superusers
```
