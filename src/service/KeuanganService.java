package service;

import model.Kategori;
import model.Transaksi;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Logika keuangan. Tidak menyentuh database maupun Swing, jadi mudah diuji. */
public class KeuanganService {

    public long totalPemasukan(List<Transaksi> daftar, YearMonth bulan) {
        return total(daftar, bulan, Kategori.Jenis.PEMASUKAN);
    }

    public long totalPengeluaran(List<Transaksi> daftar, YearMonth bulan) {
        return total(daftar, bulan, Kategori.Jenis.PENGELUARAN);
    }

    /** Sisa uang = total pemasukan dikurangi total pengeluaran pada bulan tersebut. */
    public long sisaUang(List<Transaksi> daftar, YearMonth bulan) {
        return totalPemasukan(daftar, bulan) - totalPengeluaran(daftar, bulan);
    }

    /**
     * Pengeluaran per nama kategori pada bulan tertentu, diurutkan dari yang terbesar.
     * Dipakai untuk grafik batang.
     */
    public Map<String, Long> pengeluaranPerKategori(List<Transaksi> daftar, YearMonth bulan) {
        Map<String, Long> hasil = new LinkedHashMap<>();
        List<Transaksi> pengeluaran = new ArrayList<>();
        for (Transaksi x : daftar) {
            if (x.getJenis() == Kategori.Jenis.PENGELUARAN && cocokBulan(x, bulan)) {
                pengeluaran.add(x);
            }
        }
        Map<String, Long> mentah = new LinkedHashMap<>();
        for (Transaksi x : pengeluaran) {
            mentah.merge(x.getKategoriNama(), x.getJumlah(), Long::sum);
        }
        mentah.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> hasil.put(e.getKey(), e.getValue()));
        return hasil;
    }

    private long total(List<Transaksi> daftar, YearMonth bulan, Kategori.Jenis jenis) {
        long jumlah = 0;
        for (Transaksi x : daftar) {
            if (x.getJenis() == jenis && cocokBulan(x, bulan)) {
                jumlah += x.getJumlah();
            }
        }
        return jumlah;
    }

    private boolean cocokBulan(Transaksi x, YearMonth bulan) {
        return YearMonth.from(x.getTanggal()).equals(bulan);
    }
}
