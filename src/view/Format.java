package view;

import model.Kategori;
import model.Tugas;

import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Pemformat teks untuk tampilan: tanggal, rupiah, dan label jenis. */
final class Format {
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TANGGAL_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final NumberFormat RIBUAN =
            NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));

    private Format() { }

    static String tanggal(LocalDate d) {
        return TANGGAL.format(d);
    }

    static String rupiah(long jumlah) {
        return "Rp " + RIBUAN.format(jumlah);
    }

    static String tanggalWaktu(LocalDateTime t) {
        return TANGGAL_WAKTU.format(t);
    }

    static String label(Tugas.Prioritas p) {
        switch (p) {
            case TINGGI: return "Tinggi";
            case SEDANG: return "Sedang";
            default: return "Rendah";
        }
    }

    /** Angka ringkas untuk sumbu dan label grafik: 500, 50 rb, 1,5 jt. */
    static String singkat(long nilai) {
        if (nilai >= 1_000_000) return desimal(nilai / 1_000_000.0) + " jt";
        if (nilai >= 1_000) return desimal(nilai / 1_000.0) + " rb";
        return String.valueOf(nilai);
    }

    private static String desimal(double v) {
        String teks = String.format(Locale.forLanguageTag("id-ID"), "%.1f", v);
        return teks.endsWith(",0") ? teks.substring(0, teks.length() - 2) : teks;
    }

    /** Teks sisa waktu ke tenggat, misalnya "3 jam lagi" atau "Terlambat 2 hari". */
    static String sisaWaktu(LocalDateTime tenggat, LocalDateTime sekarang) {
        Duration d = Duration.between(sekarang, tenggat);
        boolean lewat = d.isNegative();
        long menit = Math.abs(d.toMinutes());
        String jarak;
        if (menit < 60) jarak = Math.max(menit, 1) + " menit";
        else if (menit < 24 * 60) jarak = (menit / 60) + " jam";
        else jarak = (menit / (24 * 60)) + " hari";
        return lewat ? "Terlambat " + jarak : jarak + " lagi";
    }

    static String label(Kategori.Jenis jenis) {
        return jenis == Kategori.Jenis.PEMASUKAN ? "Pemasukan" : "Pengeluaran";
    }
}
