package repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Koneksi dan skema SQLite. Berkas database disimpan di folder pengguna
 * (~/.dompetdeadline/dompet.db), bukan di folder kode.
 */
public final class Database {
    private static final Path DB_PATH =
            Paths.get(System.getProperty("user.home"), ".dompetdeadline", "dompet.db");

    private Database() { }

    public static Connection getConnection() throws SQLException {
        try {
            Files.createDirectories(DB_PATH.getParent());
        } catch (IOException e) {
            throw new SQLException("Tidak bisa membuat folder database: " + e.getMessage(), e);
        }
        Connection c = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH);
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    /** Membuat tabel jika belum ada dan mengisi kategori awal. Aman dipanggil berulang. */
    public static void init() throws SQLException {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS kategori ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "nama TEXT NOT NULL UNIQUE,"
                    + "jenis TEXT NOT NULL CHECK (jenis IN ('PEMASUKAN','PENGELUARAN')))");
            st.execute("CREATE TABLE IF NOT EXISTS tugas ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "judul TEXT NOT NULL,"
                    + "mata_kuliah TEXT NOT NULL,"
                    + "tenggat TEXT NOT NULL,"
                    + "prioritas TEXT NOT NULL CHECK (prioritas IN ('TINGGI','SEDANG','RENDAH')),"
                    + "selesai INTEGER NOT NULL DEFAULT 0)");
            st.execute("CREATE TABLE IF NOT EXISTS transaksi ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "tanggal TEXT NOT NULL,"
                    + "jumlah INTEGER NOT NULL CHECK (jumlah > 0),"
                    + "kategori_id INTEGER NOT NULL REFERENCES kategori(id),"
                    + "tugas_id INTEGER REFERENCES tugas(id) ON DELETE SET NULL,"
                    + "catatan TEXT NOT NULL DEFAULT '')");

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM kategori")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.execute("INSERT INTO kategori (nama, jenis) VALUES "
                            + "('Uang Saku','PEMASUKAN'),('Beasiswa','PEMASUKAN'),"
                            + "('Makan','PENGELUARAN'),('Transport','PENGELUARAN'),"
                            + "('Cetak & ATK','PENGELUARAN'),('Lainnya','PENGELUARAN')");
                }
            }
        }
    }
}
