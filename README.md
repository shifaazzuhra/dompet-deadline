# Dompet Deadline

Dompet Deadline adalah aplikasi desktop berbasis **Java Swing** untuk membantu mahasiswa mengelola pemasukan, pengeluaran, dan tenggat tugas kuliah dalam satu tempat. Setiap transaksi pengeluaran dapat dihubungkan dengan tugas sehingga biaya aktual setiap tugas dapat diketahui.

## Masalah yang diselesaikan

Mahasiswa sering kehabisan dua hal sekaligus di akhir bulan: uang dan waktu. Uang biasanya dicatat di satu tempat dan tugas di tempat lain, sehingga tidak terlihat **berapa biaya sebenarnya dari setiap tugas** (cetak laporan, fotokopi, ongkos ke kampus, dan sebagainya).

Dompet Deadline menghubungkan keduanya. Saat mencatat pengeluaran, pengguna dapat memilih tugas terkait, lalu aplikasi menjumlahkan biaya per tugas dan menampilkannya di tabel tugas dan dashboard.

## Tampilan aplikasi

![Demo penggunaan](docs/demo.gif)

| Dashboard | Transaksi |
|---|---|
| ![Dashboard](docs/screenshots/dashboard.png) | ![Transaksi](docs/screenshots/transaksi.png) |

| Tugas | Grafik |
|---|---|
| ![Tugas](docs/screenshots/tugas.png) | ![Grafik](docs/screenshots/grafik.png) |

## Fitur

- **Transaksi:** tambah, ubah, hapus, kategori pemasukan/pengeluaran, tanggal, catatan, dan tugas terkait (opsional). Tabel transaksi dapat diurutkan.
- **Kategori:** tambah kategori baru dan tentukan jenis pemasukan atau pengeluaran.
- **Tugas:** tambah, ubah, hapus, tandai selesai, tentukan tenggat dan prioritas. Tabel menampilkan total biaya pengeluaran terkait.
- **Dashboard:** sisa uang bulan berjalan, tiga tenggat terdekat yang belum selesai, dan total biaya tugas aktif.
- **Grafik:** grafik batang pengeluaran per kategori pada bulan yang dipilih, digambar langsung menggunakan `paintComponent`.
- **Pengingat:** pemeriksaan tenggat berkala; notifikasi melalui System Tray atau dialog cadangan. Tugas dengan tenggat yang sama tidak diingatkan berulang kali.
- **Ekspor CSV:** ekspor seluruh transaksi dengan kolom tanggal, kategori, jenis, jumlah, tugas terkait, dan catatan.
- **Penyimpanan permanen:** SQLite melalui JDBC. Database berada di folder pengguna (`~/.dompetdeadline/dompet.db`; pada Windows di folder home pengguna), bukan di folder proyek.

## Teknologi

- Java JDK 11 atau lebih baru
- Java Swing
- JDBC dan SQLite (Xerial SQLite JDBC)
- JUnit 5 untuk unit test
- Maven untuk build

## Cara menjalankan

### Dari berkas JAR (paling mudah)

1. Unduh `DompetDeadline-1.0.0.jar` dari halaman [Releases](../../releases) repositori ini.
2. Pastikan Java 11 atau lebih baru terpasang (`java -version`).
3. Jalankan:

```bash
java -jar DompetDeadline-1.0.0.jar
```

### Dengan Maven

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
dompet-deadline/
├── src/
│   ├── Main.java
│   ├── model/        # Kategori, Transaksi, Tugas
│   ├── repository/   # Koneksi SQLite dan operasi data (JDBC)
│   ├── service/      # Logika keuangan, tugas, pengingat, ekspor CSV
│   └── view/         # Seluruh tampilan Java Swing
├── test/             # Unit test JUnit
├── lib/              # Driver SQLite JDBC untuk kompilasi manual
├── docs/             # Tangkapan layar dan GIF demo
├── pom.xml
├── LICENSE
└── README.md
```

Kode dibuat berlapis: kelas tampilan (`view`) tidak berisi SQL, query hanya ada di `repository`, dan logika yang bisa diuji dipisahkan di `service`.

## Database

Tabel utama mengikuti skema tugas: `kategori`, `tugas`, dan `transaksi`. Kolom `transaksi.tugas_id` boleh kosong dan menggunakan `ON DELETE SET NULL`, sehingga transaksi tidak hilang ketika tugas dihapus. Database dibuat otomatis saat aplikasi pertama kali dijalankan.

## Pengujian

Jalankan seluruh unit test dengan `mvn test`. Pengujian mencakup perhitungan sisa uang, pengeluaran per kategori, tenggat mendesak, pengingat yang tidak berulang, ekspor CSV, dan logika grafik.

## Catatan

- Uang disimpan sebagai bilangan bulat rupiah (`long`), bukan `double`.
- Semua query yang membawa input pengguna memakai `PreparedStatement`.
- Jangan mengunggah database pribadi (`*.db`). Data aplikasi tersimpan di folder pengguna masing-masing.

## Lisensi

Lihat berkas [LICENSE](LICENSE).