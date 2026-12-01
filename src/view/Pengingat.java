package view;

import model.Tugas;
import repository.TugasRepository;
import service.PengingatService;

import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.awt.AWTException;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pengingat tenggat: Timer memeriksa tugas tiap menit. Tugas yang belum selesai dan tenggatnya
 * dalam 24 jam memicu notifikasi SystemTray (atau dialog jika SystemTray tidak didukung).
 * Tugas yang sama tidak diingatkan berulang kali.
 */
final class Pengingat {
    private static final int PERIODE_MS = 60_000;
    private static final int TUNDA_AWAL_MS = 3_000;

    private final TugasRepository repo = new TugasRepository();
    private final PengingatService service = new PengingatService();
    private final Set<String> sudahDiingatkan = new HashSet<>();
    private final Component induk;
    private final Timer timer;
    private TrayIcon ikon;

    Pengingat(Component induk) {
        this.induk = induk;
        this.timer = new Timer(PERIODE_MS, e -> periksa());
        this.timer.setInitialDelay(TUNDA_AWAL_MS);
    }

    void mulai() {
        siapkanTray();
        DataBerubah.dengar(this::periksa);
        timer.start();
    }

    void berhenti() {
        timer.stop();
        if (ikon != null) {
            SystemTray.getSystemTray().remove(ikon);
            ikon = null;
        }
    }

    private void periksa() {
        Background.jalankan(repo::findAll, daftar -> {
            List<Tugas> baru = service.yangPerluDiingatkan(daftar, sudahDiingatkan, LocalDateTime.now());
            if (!baru.isEmpty()) tampilkan(baru);
        }, err -> {
            // pemeriksaan berikutnya akan mencoba lagi; tidak perlu mengganggu pengguna
        });
    }

    private void tampilkan(List<Tugas> tugas) {
        String pesan;
        if (tugas.size() == 1) {
            Tugas t = tugas.get(0);
            pesan = t.getJudul() + " (" + t.getMataKuliah() + ") - tenggat "
                    + Format.tanggalWaktu(t.getTenggat());
        } else {
            StringBuilder sb = new StringBuilder(tugas.size() + " tugas mendekati tenggat:");
            for (Tugas t : tugas) {
                sb.append("\n- ").append(t.getJudul()).append(" (").append(Format.tanggalWaktu(t.getTenggat())).append(")");
            }
            pesan = sb.toString();
        }
        if (ikon != null) {
            ikon.displayMessage("Tenggat tugas sudah dekat", pesan, TrayIcon.MessageType.WARNING);
        } else {
            JOptionPane.showMessageDialog(induk, pesan, "Pengingat Tenggat", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void siapkanTray() {
        if (!SystemTray.isSupported()) return;
        try {
            TrayIcon baru = new TrayIcon(gambarIkon(), "Dompet Deadline");
            baru.setImageAutoSize(true);
            SystemTray.getSystemTray().add(baru);
            ikon = baru;
        } catch (AWTException | RuntimeException e) {
            ikon = null;   // pakai dialog sebagai cadangan
        }
    }

    private BufferedImage gambarIkon() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Tema.AKSEN);
        g.fillOval(1, 1, 30, 30);
        g.setColor(java.awt.Color.WHITE);
        g.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 20));
        g.drawString("D", 9, 24);
        g.dispose();
        return img;
    }
}
