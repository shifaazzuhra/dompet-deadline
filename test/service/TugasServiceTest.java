package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import model.Tugas;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

class TugasServiceTest {
    private final TugasService service = new TugasService();
    private final LocalDateTime sekarang = LocalDateTime.of(2026, 11, 29, 10, 0);

    private Tugas buat(String judul, LocalDateTime tenggat, boolean selesai, long biaya) {
        Tugas t = new Tugas(0, judul, "PBO", tenggat, Tugas.Prioritas.SEDANG, selesai);
        t.setTotalBiaya(biaya);
        return t;
    }

    @Test
    void isMendesak_trueUntukTenggatDalam24Jam() {
        assertTrue(service.isMendesak(buat("A", sekarang.plusHours(5), false, 0), sekarang));
        assertTrue(service.isMendesak(buat("B", sekarang.plusHours(24), false, 0), sekarang));
    }

    @Test
    void isMendesak_falseUntukTugasSelesaiAtauJauhAtauLewat() {
        assertFalse(service.isMendesak(buat("A", sekarang.plusHours(5), true, 0), sekarang));
        assertFalse(service.isMendesak(buat("B", sekarang.plusHours(25), false, 0), sekarang));
        assertFalse(service.isMendesak(buat("C", sekarang.minusHours(1), false, 0), sekarang));
        assertTrue(service.isTerlambat(buat("C", sekarang.minusHours(1), false, 0), sekarang));
    }

    @Test
    void tenggatTerdekat_hanyaTugasAktifDanMaksimalTiga() {
        List<Tugas> daftar = Arrays.asList(
                buat("Jauh", sekarang.plusDays(10), false, 0),
                buat("Selesai", sekarang.plusDays(1), true, 0),
                buat("Dekat", sekarang.plusDays(2), false, 0),
                buat("Sedang", sekarang.plusDays(5), false, 0),
                buat("Paling Jauh", sekarang.plusDays(20), false, 0));
        List<Tugas> hasil = service.tenggatTerdekat(daftar, 3);
        assertEquals(3, hasil.size());
        assertEquals("Dekat", hasil.get(0).getJudul());
        assertEquals("Sedang", hasil.get(1).getJudul());
        assertEquals("Jauh", hasil.get(2).getJudul());
    }

    @Test
    void totalBiayaTugasAktif_mengabaikanTugasSelesai() {
        List<Tugas> daftar = Arrays.asList(
                buat("A", sekarang.plusDays(1), false, 15_000),
                buat("B", sekarang.plusDays(2), false, 35_000),
                buat("C", sekarang.plusDays(3), true, 99_000));
        assertEquals(50_000, service.totalBiayaTugasAktif(daftar));
    }
}
