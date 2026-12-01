# Dompet Deadline

Dompet Deadline adalah aplikasi desktop berbasis **Java Swing** untuk membantu mahasiswa mengelola pemasukan, pengeluaran, dan tenggat tugas kuliah dalam satu tempat. Setiap transaksi pengeluaran dapat dihubungkan dengan tugas sehingga biaya aktual setiap tugas dapat diketahui.

## Fitur

- **Transaksi:** tambah, ubah, hapus, kategori pemasukan/pengeluaran, tanggal, catatan, dan tugas terkait (opsional). Tabel transaksi dapat diurutkan.
- **Kategori:** tambah kategori baru dan tentukan jenis pemasukan atau pengeluaran.
- **Tugas:** tambah, ubah, hapus, tandai selesai, tentukan tenggat dan prioritas. Tabel menampilkan total biaya pengeluaran terkait.
- **Dashboard:** sisa uang bulan berjalan, tiga tenggat terdekat yang belum selesai, dan total biaya tugas aktif.
- **Grafik:** grafik batang pengeluaran per kategori pada bulan yang dipilih, digambar langsung menggunakan `paintComponent`.
- **Pengingat:** pemeriksaan tenggat berkala; notifikasi melalui System Tray atau dialog cadangan. Tugas dengan tenggat yang sama tidak diingatkan berulang kali.
- **Ekspor CSV:** ekspor seluruh transaksi dengan kolom tanggal, kategori, jenis, jumlah, tugas terkait, dan catatan.
- **Penyimpanan permanen:** SQLite melalui JDBC. Database berada di folder pengguna (`~/.dompetdeadline/dompet.db` pada Linux/macOS atau folder home pengguna pada Windows), bukan di folder proyek.

## Tampilan aplikasi

Tambahkan tangkapan layar atau GIF demo aplikasi pada bagian ini sebelum mengumpulkan tugas. Rubrik modul meminta README memuat tangkapan layar atau GIF demo.

## Teknologi

- Java JDK 11 atau lebih baru
- Java Swing
- JDBC dan SQLite (Xerial SQLite JDBC)
- JUnit 5 untuk unit test
- Maven untuk build (opsional; bonus build)

## Cara menjalankan

### Dengan Maven (disarankan)

Pastikan JDK 11+ dan Maven sudah terpasang. Dari folder proyek jalankan:

```bash
mvn clean test
mvn package
java -jar target/DompetDeadline-1.0.0.jar
```

JAR hasil build menyertakan dependensi SQLite JDBC.

### Dengan VS Code / kompilasi manual

Proyek juga menyertakan driver SQLite di `lib/` dan pengaturan classpath VS Code di `.vscode/settings.json`. Kompilasi dan jalankan dari folder proyek:

**Windows (PowerShell):**

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;lib/*" Main
```

**Linux/macOS:**

```bash
mkdir -p out
 javac -cp 'lib/*' -d out $(find src -name '*.java')
java -cp 'out:lib/*' Main
```

## Struktur proyek

```text
DompetDeadline/
├── src/
│   ├── Main.java
│   ├── model/        # Kategori, Transaksi, Tugas
│   ├── repository/   # Koneksi SQLite dan operasi data (JDBC)
│   ├── service/      # Logika keuangan, tugas, pengingat, ekspor CSV
│   └── view/         # Seluruh tampilan Java Swing
├── test/             # Unit test JUnit
├── lib/              # Driver SQLite JDBC untuk kompilasi manual
├── pom.xml
└── README.md
```

## Database

Tabel utama mengikuti skema tugas: `kategori`, `tugas`, dan `transaksi`. Kolom `transaksi.tugas_id` boleh kosong dan menggunakan `ON DELETE SET NULL`, sehingga transaksi tidak hilang ketika tugas dihapus. Database dibuat otomatis saat aplikasi pertama kali dijalankan.

## Pengujian

Jalankan seluruh unit test dengan `mvn test`. Pengujian mencakup perhitungan sisa uang, pengeluaran per kategori, tenggat mendesak, pengingat yang tidak berulang, ekspor CSV, dan logika grafik.

## Catatan

Jangan mengunggah database pribadi (`*.db`). Data aplikasi tersimpan di folder pengguna masing-masing.
