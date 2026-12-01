package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import model.Tugas;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class PengingatServiceTest {
    private final PengingatService service = new PengingatService();
    private final LocalDateTime sekarang = LocalDateTime.of(2026, 11, 29, 10, 0);

    private Tugas buat(int id, LocalDateTime tenggat, boolean selesai) {
        return new Tugas(id, "Tugas " + id, "PBO", tenggat, Tugas.Prioritas.TINGGI, selesai);
    }

    @Test
    void tugasMendesakDiingatkanSekali() {
        Set<String> sudah = new HashSet<>();
        List<Tugas> daftar = Collections.singletonList(buat(1, sekarang.plusHours(3), false));
        assertEquals(1, service.yangPerluDiingatkan(daftar, sudah, sekarang).size());
        // pemeriksaan berikutnya untuk tugas yang sama tidak mengingatkan lagi
        assertTrue(service.yangPerluDiingatkan(daftar, sudah, sekarang.plusMinutes(1)).isEmpty());
    }

    @Test
    void tugasSelesaiDanTugasJauhTidakDiingatkan() {
        Set<String> sudah = new HashSet<>();
        List<Tugas> daftar = List.of(
                buat(1, sekarang.plusHours(3), true),
                buat(2, sekarang.plusDays(5), false));
        assertTrue(service.yangPerluDiingatkan(daftar, sudah, sekarang).isEmpty());
    }

    @Test
    void tenggatYangDiubahDiingatkanLagi() {
        Set<String> sudah = new HashSet<>();
        service.yangPerluDiingatkan(Collections.singletonList(buat(1, sekarang.plusHours(3), false)), sudah, sekarang);
        List<Tugas> diubah = Collections.singletonList(buat(1, sekarang.plusHours(6), false));
        assertEquals(1, service.yangPerluDiingatkan(diubah, sudah, sekarang).size());
    }
}
