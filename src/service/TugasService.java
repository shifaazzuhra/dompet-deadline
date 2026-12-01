package service;

import model.Tugas;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Logika tugas: tenggat terdekat, total biaya tugas aktif, dan penentuan tugas mendesak. */
public class TugasService {
    /** Batas "mendesak": tenggat dalam 24 jam ke depan. */
    public static final Duration BATAS_MENDESAK = Duration.ofHours(24);

    /** Tugas yang belum selesai, diurutkan dari tenggat terdekat, maksimal sebanyak {@code jumlah}. */
    public List<Tugas> tenggatTerdekat(List<Tugas> daftar, int jumlah) {
        List<Tugas> aktif = tugasAktif(daftar);
        aktif.sort(Comparator.comparing(Tugas::getTenggat));
        return new ArrayList<>(aktif.subList(0, Math.min(Math.max(0, jumlah), aktif.size())));
    }

    /** Jumlah biaya dari tugas yang masih aktif (belum selesai). */
    public long totalBiayaTugasAktif(List<Tugas> daftar) {
        long total = 0;
        for (Tugas t : tugasAktif(daftar)) {
            total += t.getTotalBiaya();
        }
        return total;
    }

    /** Mendesak: belum selesai dan tenggatnya antara sekarang sampai 24 jam lagi. */
    public boolean isMendesak(Tugas t, LocalDateTime sekarang) {
        if (t.isSelesai()) return false;
        LocalDateTime batas = sekarang.plus(BATAS_MENDESAK);
        return !t.getTenggat().isBefore(sekarang) && !t.getTenggat().isAfter(batas);
    }

    /** Terlambat: belum selesai tetapi tenggatnya sudah lewat. */
    public boolean isTerlambat(Tugas t, LocalDateTime sekarang) {
        return !t.isSelesai() && t.getTenggat().isBefore(sekarang);
    }

    public List<Tugas> tugasMendesak(List<Tugas> daftar, LocalDateTime sekarang) {
        List<Tugas> hasil = new ArrayList<>();
        for (Tugas t : daftar) {
            if (isMendesak(t, sekarang)) hasil.add(t);
        }
        return hasil;
    }

    private List<Tugas> tugasAktif(List<Tugas> daftar) {
        List<Tugas> aktif = new ArrayList<>();
        for (Tugas t : daftar) {
            if (!t.isSelesai()) aktif.add(t);
        }
        return aktif;
    }
}
