package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import model.Kategori;
import model.Transaksi;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

class CsvExporterTest {
    private final CsvExporter exporter = new CsvExporter();

    private Transaksi buat(String kategori, Kategori.Jenis jenis, long jumlah, String tugas, String catatan) {
        Transaksi x = new Transaksi(1, LocalDate.of(2026, 11, 28), jumlah, 1, null, catatan);
        x.setInfoTampilan(kategori, jenis, tugas);
        return x;
    }

    @Test
    void barisPertamaAdalahHeader() {
        String csv = exporter.buatCsv(Collections.emptyList());
        assertEquals("Tanggal,Kategori,Jenis,Jumlah,Tugas Terkait,Catatan\r\n", csv);
    }

    @Test
    void barisDataMemuatSemuaKolom() {
        List<Transaksi> daftar = Collections.singletonList(
                buat("Cetak & ATK", Kategori.Jenis.PENGELUARAN, 50000, "Laporan PBO", "jilid"));
        String[] baris = exporter.buatCsv(daftar).split("\r\n");
        assertEquals("2026-11-28,Cetak & ATK,Pengeluaran,50000,Laporan PBO,jilid", baris[1]);
    }

    @Test
    void koma_kutip_danBarisBaruDibungkusDenganBenar() {
        List<Transaksi> daftar = Collections.singletonList(
                buat("Makan", Kategori.Jenis.PENGELUARAN, 25000, null, "nasi, \"ayam\"\nlalap"));
        String csv = exporter.buatCsv(daftar);
        assertTrue(csv.contains("\"nasi, \"\"ayam\"\"\nlalap\""));
        assertTrue(csv.contains(",Pengeluaran,25000,,"));   // tugas kosong
    }

    @Test
    void teksYangDiawaliRumusDinetralkan() {
        List<Transaksi> daftar = Collections.singletonList(
                buat("Lainnya", Kategori.Jenis.PEMASUKAN, 1000, null, "=1+1"));
        assertTrue(exporter.buatCsv(daftar).contains(",'=1+1"));
    }
}
