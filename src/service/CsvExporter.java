package service;

import model.Kategori;
import model.Transaksi;

import java.util.List;

/** Mengubah daftar transaksi menjadi teks CSV. Tidak menyentuh berkas maupun Swing. */
public class CsvExporter {
    private static final String[] KOLOM =
            {"Tanggal", "Kategori", "Jenis", "Jumlah", "Tugas Terkait", "Catatan"};
    private static final String BARIS_BARU = "\r\n";

    public String buatCsv(List<Transaksi> daftar) {
        StringBuilder sb = new StringBuilder();
        sb.append(gabung(KOLOM)).append(BARIS_BARU);
        for (Transaksi x : daftar) {
            String jenis = x.getJenis() == Kategori.Jenis.PEMASUKAN ? "Pemasukan" : "Pengeluaran";
            sb.append(gabung(
                    x.getTanggal().toString(),
                    aman(x.getKategoriNama()),
                    jenis,
                    String.valueOf(x.getJumlah()),
                    aman(x.getTugasJudul()),
                    aman(x.getCatatan())))
              .append(BARIS_BARU);
        }
        return sb.toString();
    }

    private String gabung(String... sel) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sel.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(kutip(sel[i]));
        }
        return sb.toString();
    }

    /** Membungkus dengan tanda kutip jika berisi koma, kutip, atau baris baru. */
    private String kutip(String nilai) {
        if (nilai.contains(",") || nilai.contains("\"") || nilai.contains("\n") || nilai.contains("\r")) {
            return "\"" + nilai.replace("\"", "\"\"") + "\"";
        }
        return nilai;
    }

    /**
     * Teks yang diawali = + - @ bisa dibaca Excel sebagai rumus. Diberi awalan petik satu
     * supaya tampil sebagai teks biasa.
     */
    private String aman(String teks) {
        if (teks == null) return "";
        if (!teks.isEmpty() && "=+-@".indexOf(teks.charAt(0)) >= 0) {
            return "'" + teks;
        }
        return teks;
    }
}
