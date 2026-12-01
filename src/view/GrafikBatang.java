
package view;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Grafik batang pengeluaran per kategori.
 * Menggunakan Java Swing tanpa library grafik tambahan.
 */
final class GrafikBatang extends JComponent {

    private static final Color[] WARNA = {
        new Color(0xC2457A),
        new Color(0xD98BAE),
        new Color(0x9E5A7A),
        new Color(0xE8B4C8),
        new Color(0x7D4561)
    };

    private static final int KIRI = 76;
    private static final int KANAN = 30;
    private static final int ATAS = 55;
    private static final int BAWAH = 65;
    private static final int LEBAR_SLOT_MIN = 115;

    private Map<String, Long> data = new LinkedHashMap<>();

    private final List<Rectangle> kotakBatang =
            new ArrayList<>();

    GrafikBatang() {
        setOpaque(false);
        setToolTipText("");
    }

    // -----------------------------------------
    // MEMASANG DATA GRAFIK
    // -----------------------------------------

    void setData(Map<String, Long> baru) {

        data = new LinkedHashMap<>(baru);

        kotakBatang.clear();

        revalidate();
        repaint();
    }

    // -----------------------------------------
    // UKURAN GRAFIK
    // -----------------------------------------

    @Override
    public Dimension getPreferredSize() {

        int jumlah = Math.max(data.size(), 3);

        int lebar = KIRI + KANAN
                + jumlah * LEBAR_SLOT_MIN;

        return new Dimension(lebar, 380);
    }

    // -----------------------------------------
    // MENENTUKAN SKALA SUMBU
    // -----------------------------------------

    static long langkahSumbu(long maks) {

        if (maks <= 0) return 1;

        double kasar = maks / 5.0;

        double pangkat = Math.pow(
                10,
                Math.floor(Math.log10(kasar))
        );

        double faktor = kasar / pangkat;

        double angka = faktor <= 1 ? 1
                : faktor <= 2 ? 2
                : faktor <= 5 ? 5
                : 10;

        return Math.max(
                1,
                (long) Math.ceil(angka * pangkat)
        );
    }

    // -----------------------------------------
    // MENGGAMBAR GRAFIK
    // -----------------------------------------

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        kotakBatang.clear();

        int w = getWidth();
        int h = getHeight();

        int x0 = KIRI;
        int x1 = w - KANAN;

        int y0 = ATAS;
        int y1 = h - BAWAH;

        int tinggiPlot = y1 - y0;

        Font dasar = getFont() != null
                ? getFont()
                : new Font("Dialog", Font.PLAIN, 12);

        // ---------------------------------
        // KONDISI DATA KOSONG
        // ---------------------------------

        if (data.isEmpty()) {

            g2.setFont(
                    dasar.deriveFont(Font.BOLD, 16f)
            );

            g2.setColor(Tema.AKSEN_TUA);

            String judul = "Belum ada pengeluaran";

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(
                    judul,
                    (w - fm.stringWidth(judul)) / 2,
                    h / 2 - 10
            );

            g2.setFont(
                    dasar.deriveFont(Font.PLAIN, 13f)
            );

            g2.setColor(Tema.TEKS_REDUP);

            String pesan =
                    "Tambahkan transaksi pengeluaran untuk melihat grafik.";

            fm = g2.getFontMetrics();

            g2.drawString(
                    pesan,
                    (w - fm.stringWidth(pesan)) / 2,
                    h / 2 + 18
            );

            g2.dispose();
            return;
        }

        // ---------------------------------
        // MENGHITUNG NILAI MAKSIMUM
        // ---------------------------------

        long maks = 0;

        for (long nilai : data.values()) {

            maks = Math.max(maks, Math.max(0, nilai));

        }

        if (maks == 0) maks = 1;

        long langkah = langkahSumbu(maks);

        long atasSumbu = (long) Math.ceil(
                (double) maks / langkah
        ) * langkah;

        if (atasSumbu <= 0) {
            atasSumbu = langkah;
        }

        // ---------------------------------
        // KETERANGAN GRAFIK
        // ---------------------------------

        g2.setFont(
                dasar.deriveFont(Font.PLAIN, 12f)
        );

        g2.setColor(Tema.TEKS_REDUP);

        g2.drawString(
                "Nominal pengeluaran (Rupiah)",
                x0,
                y0 - 25
        );

        // ---------------------------------
        // GARIS BANTU SUMBU Y
        // ---------------------------------

        FontMetrics fm = g2.getFontMetrics();

        for (long nilai = 0; nilai <= atasSumbu; ) {

            int y = y1 - (int) Math.round(
                    (double) nilai / atasSumbu
                    * tinggiPlot
            );

            g2.setStroke(
                    new BasicStroke(
                            nilai == 0 ? 1.8f : 1f
                    )
            );

            g2.setColor(
                    nilai == 0
                    ? Tema.TEKS_REDUP
                    : Tema.GARIS
            );

            g2.drawLine(x0, y, x1, y);

            String label = Format.singkat(nilai);

            g2.setColor(Tema.TEKS_REDUP);

            g2.drawString(
                    label,
                    x0 - 10 - fm.stringWidth(label),
                    y + fm.getAscent() / 2 - 1
            );

            if (atasSumbu - nilai < langkah) break;

            nilai += langkah;
        }

        // Garis vertikal
        g2.setColor(Tema.TEKS_REDUP);

        g2.setStroke(new BasicStroke(1.5f));

        g2.drawLine(x0, y0, x0, y1);

        // ---------------------------------
        // MENGGAMBAR BATANG
        // ---------------------------------

        int jumlah = data.size();

        double slot = (double) (x1 - x0) / jumlah;

        int indeks = 0;

        for (Map.Entry<String, Long> e : data.entrySet()) {

            long nilai = Math.max(0, e.getValue());

            double lebarBatang = Math.min(
                    slot * 0.55,
                    68
            );

            int bx = (int) Math.round(
                    x0 + slot * indeks
                    + (slot - lebarBatang) / 2
            );

            int bw = Math.max(
                    1,
                    (int) Math.round(lebarBatang)
            );

            int bh = (int) Math.round(
                    (double) nilai / atasSumbu
                    * tinggiPlot
            );

            // Berikan tinggi minimum agar nilai kecil tetap terlihat
            if (nilai > 0) {
                bh = Math.max(3, bh);
            }

            int by = y1 - bh;

            // Warna batang
            Color warna = WARNA[
                    indeks % WARNA.length
            ];

            g2.setColor(warna);

            g2.fill(
                    new RoundRectangle2D.Float(
                            bx,
                            by,
                            bw,
                            Math.max(6, bh + 6),
                            12,
                            12
                    )
            );

            // Garis dasar batang
            g2.setColor(Tema.AKSEN_TUA);

            g2.fillRect(
                    bx - 1,
                    y1 - 1,
                    bw + 2,
                    2
            );

            // Simpan area batang untuk tooltip
            kotakBatang.add(
                    new Rectangle(
                            bx,
                            Math.min(by, y1 - 1),
                            bw,
                            Math.max(6, bh + 2)
                    )
            );

            // ---------------------------------
            // NOMINAL DI ATAS BATANG
            // ---------------------------------

            g2.setFont(
                    dasar.deriveFont(Font.BOLD, 13f)
            );

            FontMetrics fb = g2.getFontMetrics();

            String nilaiTeks = Format.rupiah(nilai);

            g2.setColor(Tema.TEKS);

            int teksX = bx + (bw - fb.stringWidth(nilaiTeks)) / 2;

            // Pastikan tulisan tetap berada dalam area komponen
            teksX = Math.max(
                    x0,
                    Math.min(
                            teksX,
                            x1 - fb.stringWidth(nilaiTeks)
                    )
            );

            g2.drawString(
                    nilaiTeks,
                    teksX,
                    Math.max(
                            fb.getAscent() + 5,
                            by - 9
                    )
            );

            // ---------------------------------
            // NAMA KATEGORI
            // ---------------------------------

            g2.setFont(
                    dasar.deriveFont(Font.PLAIN, 12f)
            );

            FontMetrics fn = g2.getFontMetrics();

            String nama = potong(
                    e.getKey(),
                    fn,
                    (int) slot - 12
            );

            g2.setColor(Tema.TEKS);

            int namaX = (int) Math.round(
                    x0 + slot * indeks
                    + (slot - fn.stringWidth(nama)) / 2.0
            );

            g2.drawString(
                    nama,
                    namaX,
                    y1 + 25
            );

            indeks++;
        }

        g2.dispose();
    }

    // -----------------------------------------
    // MEMOTONG NAMA KATEGORI YANG PANJANG
    // -----------------------------------------

    private String potong(
            String teks,
            FontMetrics fm,
            int lebarMaks
    ) {

        if (fm.stringWidth(teks) <= lebarMaks) {
            return teks;
        }

        String titik = "...";

        String hasil = teks;

        while (
                hasil.length() > 1
                && fm.stringWidth(hasil + titik) > lebarMaks
        ) {

            hasil = hasil.substring(
                    0,
                    hasil.length() - 1
            );

        }

        return hasil + titik;
    }

    // -----------------------------------------
    // TOOLTIP SAAT KURSOR DIARAHKAN KE BATANG
    // -----------------------------------------

    @Override
    public String getToolTipText(MouseEvent e) {

        int indeks = 0;

        for (Map.Entry<String, Long> entri
                : data.entrySet()) {

            if (
                    indeks < kotakBatang.size()
                    && kotakBatang.get(indeks).contains(
                            e.getPoint()
                    )
            ) {

                return entri.getKey()
                        + ": "
                        + Format.rupiah(entri.getValue());

            }

            indeks++;
        }

        return null;
    }
}
