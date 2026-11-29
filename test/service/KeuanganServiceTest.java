package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import model.Kategori;
import model.Transaksi;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

class KeuanganServiceTest {
    private final KeuanganService service = new KeuanganService();
    private final YearMonth november = YearMonth.of(2026, 11);

    private Transaksi buat(String tanggal, long jumlah, String kategori, Kategori.Jenis jenis) {
        Transaksi x = new Transaksi(0, LocalDate.parse(tanggal), jumlah, 1, null, "");
        x.setInfoTampilan(kategori, jenis, null);
        return x;
    }

    @Test
    void sisaUang_pemasukanDikurangiPengeluaran() {
        List<Transaksi> daftar = Arrays.asList(
                buat("2026-11-01", 1_000_000, "Uang Saku", Kategori.Jenis.PEMASUKAN),
                buat("2026-11-05", 250_000, "Makan", Kategori.Jenis.PENGELUARAN),
                buat("2026-11-10", 50_000, "Cetak & ATK", Kategori.Jenis.PENGELUARAN));
        assertEquals(700_000, service.sisaUang(daftar, november));
    }

    @Test
    void sisaUang_mengabaikanBulanLain() {
        List<Transaksi> daftar = Arrays.asList(
                buat("2026-10-31", 500_000, "Uang Saku", Kategori.Jenis.PEMASUKAN),
                buat("2026-11-02", 100_000, "Makan", Kategori.Jenis.PENGELUARAN));
        assertEquals(-100_000, service.sisaUang(daftar, november));
    }

    @Test
    void sisaUang_daftarKosongAdalahNol() {
        assertEquals(0, service.sisaUang(Collections.emptyList(), november));
    }

    @Test
    void pengeluaranPerKategori_dijumlahkanDanDiurutkanDariTerbesar() {
        List<Transaksi> daftar = Arrays.asList(
                buat("2026-11-01", 20_000, "Transport", Kategori.Jenis.PENGELUARAN),
                buat("2026-11-02", 30_000, "Makan", Kategori.Jenis.PENGELUARAN),
                buat("2026-11-03", 25_000, "Makan", Kategori.Jenis.PENGELUARAN),
                buat("2026-11-04", 900_000, "Uang Saku", Kategori.Jenis.PEMASUKAN));
        Map<String, Long> hasil = service.pengeluaranPerKategori(daftar, november);
        assertEquals(2, hasil.size());
        assertEquals(55_000, hasil.get("Makan").longValue());
        assertEquals("Makan", hasil.keySet().iterator().next());
        assertTrue(!hasil.containsKey("Uang Saku"));
    }
}
