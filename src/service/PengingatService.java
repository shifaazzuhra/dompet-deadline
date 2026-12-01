package service;

import model.Tugas;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Menentukan tugas mana yang perlu diingatkan. Setiap tugas hanya diingatkan sekali untuk
 * tenggat yang sama; jika tenggatnya diubah, tugas itu boleh diingatkan lagi.
 */
public class PengingatService {
    private final TugasService tugasService = new TugasService();

    /**
     * @param sudahDiingatkan kumpulan kunci tugas yang sudah pernah diingatkan (diperbarui di sini)
     * @return tugas mendesak yang belum pernah diingatkan
     */
    public List<Tugas> yangPerluDiingatkan(List<Tugas> daftar, Set<String> sudahDiingatkan,
                                           LocalDateTime sekarang) {
        List<Tugas> hasil = new ArrayList<>();
        for (Tugas t : daftar) {
            if (tugasService.isMendesak(t, sekarang) && sudahDiingatkan.add(kunci(t))) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    private String kunci(Tugas t) {
        return t.getId() + "@" + t.getTenggat();
    }
}
