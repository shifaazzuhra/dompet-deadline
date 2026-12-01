
package view;

import model.Transaksi;
import model.Tugas;
import repository.TransaksiRepository;
import repository.TugasRepository;
import service.KeuanganService;
import service.TugasService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Dashboard Dompet Deadline.
 * Menampilkan ringkasan keuangan dan tiga tenggat terdekat.
 */
public class DashboardPanel extends JPanel {

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private final TransaksiRepository transaksiRepo =
            new TransaksiRepository();

    private final TugasRepository tugasRepo =
            new TugasRepository();

    private final KeuanganService keuangan =
            new KeuanganService();

    private final TugasService tugasService =
            new TugasService();

    private final JLabel sisaJudul =
            new JLabel("Sisa uang bulan ini");

    private final JLabel sisaAngka =
            new JLabel("-");

    private final JLabel sisaRincian =
            new JLabel(" ");

    private final JLabel biayaAngka =
            new JLabel("-");

    private final JLabel biayaRincian =
            new JLabel(" ");

    private final JPanel daftarTenggat =
            new JPanel();

    private final JButton tombolRefresh =
            new JButton("↻ Muat Ulang");

    public DashboardPanel() {

        super(new BorderLayout(14, 14));

        setOpaque(false);

        setBorder(BorderFactory.createEmptyBorder(
                14, 14, 14, 14
        ));

        // Kartu ringkasan
        JPanel atas = new JPanel(
                new GridLayout(1, 2, 14, 0)
        );

        atas.setOpaque(false);

        atas.add(kartuAngka(
                sisaJudul,
                sisaAngka,
                sisaRincian
        ));

        atas.add(kartuAngka(
                judulKecil("Total biaya tugas aktif"),
                biayaAngka,
                biayaRincian
        ));

        add(atas, BorderLayout.NORTH);

        // Daftar tenggat
        add(buatKartuTenggat(), BorderLayout.CENTER);

        // Tombol refresh
        tombolRefresh.addActionListener(e -> muatData());

        // Memperbarui dashboard ketika data berubah
        DataBerubah.dengar(this::muatData);

        muatData();
    }

    // -------------------------------------------------
    // KARTU RINGKASAN
    // -------------------------------------------------

    private JLabel judulKecil(String teks) {

        JLabel label = new JLabel(teks);

        label.setForeground(Tema.TEKS_REDUP);

        label.setFont(
                label.getFont().deriveFont(Font.BOLD, 14f)
        );

        return label;
    }

    private JPanel kartuAngka(
            JLabel judul,
            JLabel angka,
            JLabel rincian
    ) {

        judul.setForeground(Tema.TEKS_REDUP);

        judul.setFont(
                judul.getFont().deriveFont(Font.BOLD, 14f)
        );

        angka.setFont(
                angka.getFont().deriveFont(Font.BOLD, 34f)
        );

        angka.setForeground(Tema.TEKS);

        rincian.setForeground(Tema.TEKS_REDUP);

        KartuPanel kartu = new KartuPanel(
                new BorderLayout(0, 8), 18
        );

        kartu.setBorder(
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        );

        kartu.add(judul, BorderLayout.NORTH);
        kartu.add(angka, BorderLayout.CENTER);
        kartu.add(rincian, BorderLayout.SOUTH);

        return kartu;
    }

    // -------------------------------------------------
    // KARTU TENGGAT
    // -------------------------------------------------

    private JPanel buatKartuTenggat() {

        JLabel judul = new JLabel(
                "Tiga tenggat terdekat"
        );

        judul.setForeground(Tema.AKSEN_TUA);

        judul.setFont(
                judul.getFont().deriveFont(Font.BOLD, 18f)
        );

        tombolRefresh.setFocusPainted(false);
        tombolRefresh.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );

        tombolRefresh.setForeground(Tema.AKSEN_TUA);
        tombolRefresh.setBackground(Tema.LATAR);
        tombolRefresh.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Tema.GARIS),
                        BorderFactory.createEmptyBorder(7, 12, 7, 12)
                )
        );

        JPanel header = new JPanel(new BorderLayout());

        header.setOpaque(false);

        header.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        );

        header.add(judul, BorderLayout.WEST);
        header.add(tombolRefresh, BorderLayout.EAST);

        daftarTenggat.setOpaque(false);

        daftarTenggat.setLayout(
                new BoxLayout(daftarTenggat, BoxLayout.Y_AXIS)
        );

       
JScrollPane scroll = new JScrollPane(daftarTenggat);

// Hilangkan seluruh garis bawaan JScrollPane
scroll.setBorder(BorderFactory.createEmptyBorder());
scroll.setViewportBorder(null);
scroll.setOpaque(false);

// Hilangkan garis pada viewport
scroll.getViewport().setOpaque(false);
scroll.getViewport().setBorder(null);

// Hilangkan garis horizontal
scroll.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
);

// Scroll hanya muncul jika diperlukan
scroll.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
);

scroll.getVerticalScrollBar().setUnitIncrement(16);


        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar().setUnitIncrement(16);

        KartuPanel kartu = new KartuPanel(
                new BorderLayout(0, 8), 18
        );

        kartu.setBorder(
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        );

        kartu.add(header, BorderLayout.NORTH);
        kartu.add(scroll, BorderLayout.CENTER);

        return kartu;
    }

    // -------------------------------------------------
    // MEMUAT DATA
    // -------------------------------------------------

    private static class Data {

        List<Transaksi> transaksi;
        List<Tugas> tugas;
    }

    private void muatData() {

        tombolRefresh.setEnabled(false);

        tombolRefresh.setText("Memuat...");

        Background.jalankan(() -> {

            Data data = new Data();

            data.transaksi = transaksiRepo.findAll();

            data.tugas = tugasRepo.findAll();

            return data;

        }, data -> {

            tampilkan(
                    data.transaksi,
                    data.tugas,
                    YearMonth.now(),
                    LocalDateTime.now()
            );

            tombolRefresh.setEnabled(true);

            tombolRefresh.setText("↻ Muat Ulang");

        }, err -> {

            sisaRincian.setText(
                    "Gagal memuat data: " + err.getMessage()
            );

            tombolRefresh.setEnabled(true);

            tombolRefresh.setText("↻ Muat Ulang");

        });
    }

    // -------------------------------------------------
    // MENAMPILKAN RINGKASAN
    // -------------------------------------------------

    void tampilkan(
            List<Transaksi> transaksi,
            List<Tugas> tugas,
            YearMonth bulan,
            LocalDateTime sekarang
    ) {

        // Menghitung pemasukan dan pengeluaran
        long masuk = keuangan.totalPemasukan(
                transaksi, bulan
        );

        long keluar = keuangan.totalPengeluaran(
                transaksi, bulan
        );

        long sisa = masuk - keluar;

        sisaJudul.setText(
                "Sisa uang bulan ini ("
                + bulan.getMonth().getDisplayName(
                        TextStyle.FULL, ID
                )
                + " " + bulan.getYear() + ")"
        );

        sisaAngka.setText(
                (sisa < 0 ? "- " : "")
                + Format.rupiah(Math.abs(sisa))
        );

        sisaAngka.setForeground(
                sisa < 0 ? Tema.MERAH : Tema.HIJAU
        );

        sisaRincian.setText(
                "Pemasukan " + Format.rupiah(masuk)
                + "   |   Pengeluaran " + Format.rupiah(keluar)
        );

        // Menghitung biaya tugas aktif
        long biaya = tugasService.totalBiayaTugasAktif(tugas);

        long aktif = tugas.stream()
                .filter(t -> !t.isSelesai())
                .count();

        biayaAngka.setText(Format.rupiah(biaya));

        biayaRincian.setText(
                "dari " + aktif + " tugas yang belum selesai"
        );

        // Memperbarui daftar tenggat
        daftarTenggat.removeAll();

        List<Tugas> terdekat =
                tugasService.tenggatTerdekat(tugas, 3);

        if (terdekat.isEmpty()) {

            JLabel kosong = new JLabel(
                    "Belum ada tugas aktif. Yuk, tambahkan tugas!"
            );

            kosong.setForeground(Tema.TEKS_REDUP);

            kosong.setFont(
                    kosong.getFont().deriveFont(14f)
            );

            kosong.setBorder(
                    BorderFactory.createEmptyBorder(15, 2, 15, 2)
            );

            daftarTenggat.add(kosong);

        } else {

            for (int i = 0; i < terdekat.size(); i++) {

                daftarTenggat.add(
                        barisTugas(
                                terdekat.get(i),
                                sekarang,
                                i < terdekat.size() - 1
                        )
                );
            }
        }

        daftarTenggat.revalidate();
        daftarTenggat.repaint();
    }

    // -------------------------------------------------
    // BARIS TUGAS
    // -------------------------------------------------

    private JPanel barisTugas(
            Tugas tugas,
            LocalDateTime sekarang,
            boolean garisBawah
    ) {

        JLabel judul = new JLabel(tugas.getJudul());

        judul.setFont(
                judul.getFont().deriveFont(Font.BOLD, 15f)
        );

        judul.setForeground(Tema.TEKS);

        JLabel mataKuliah = new JLabel(
                tugas.getMataKuliah()
                + "  |  Prioritas "
                + Format.label(tugas.getPrioritas()).toLowerCase()
        );

        mataKuliah.setForeground(Tema.TEKS_REDUP);

        JPanel kiri = new JPanel();

        kiri.setOpaque(false);

        kiri.setLayout(
                new BoxLayout(kiri, BoxLayout.Y_AXIS)
        );

        kiri.add(judul);

        kiri.add(Box.createVerticalStrut(4));

        kiri.add(mataKuliah);

        // Memeriksa kondisi tenggat
        boolean lewat = tugasService.isTerlambat(
                tugas, sekarang
        );

        boolean mendesak = tugasService.isMendesak(
                tugas, sekarang
        );

        JLabel status = new JLabel(
                lewat ? "TERLAMBAT"
                : mendesak ? "SEGERA"
                : "MENDATANG"
        );

        status.setFont(
                status.getFont().deriveFont(Font.BOLD, 11f)
        );

        status.setForeground(
                lewat ? Tema.MERAH
                : mendesak ? Tema.AKSEN_TUA
                : Tema.HIJAU
        );

        status.setBorder(
                BorderFactory.createEmptyBorder(2, 0, 3, 0)
        );

        JLabel sisa = new JLabel(
                Format.sisaWaktu(
                        tugas.getTenggat(), sekarang
                ),
                JLabel.RIGHT
        );

        sisa.setFont(
                sisa.getFont().deriveFont(Font.BOLD, 15f)
        );

        sisa.setForeground(
                lewat ? Tema.MERAH
                : mendesak ? Tema.AKSEN_TUA
                : Tema.TEKS
        );

        JLabel tenggat = new JLabel(
                Format.tanggalWaktu(tugas.getTenggat()),
                JLabel.RIGHT
        );

        tenggat.setForeground(Tema.TEKS_REDUP);

        JPanel kanan = new JPanel();

        kanan.setOpaque(false);

        kanan.setLayout(
                new BoxLayout(kanan, BoxLayout.Y_AXIS)
        );

        status.setAlignmentX(Component.RIGHT_ALIGNMENT);
        sisa.setAlignmentX(Component.RIGHT_ALIGNMENT);
        tenggat.setAlignmentX(Component.RIGHT_ALIGNMENT);

        kanan.add(status);

        kanan.add(sisa);

        kanan.add(Box.createVerticalStrut(3));

        kanan.add(tenggat);

        JPanel baris = new JPanel(
                new BorderLayout(12, 0)
        );

        baris.setOpaque(false);

        baris.setBorder(
                BorderFactory.createCompoundBorder(
                        garisBawah
                        ? BorderFactory.createMatteBorder(
                                0, 0, 1, 0, Tema.GARIS
                          )
                        : BorderFactory.createEmptyBorder(),

                        BorderFactory.createEmptyBorder(
                                12, 2, 12, 2
                        )
                )
        );

        baris.add(kiri, BorderLayout.CENTER);

        baris.add(kanan, BorderLayout.EAST);

        baris.setAlignmentX(Component.LEFT_ALIGNMENT);

        baris.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 85)
        );

        return baris;
    }
}
