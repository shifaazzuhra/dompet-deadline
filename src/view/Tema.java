package view;

import javax.swing.JComponent;
import javax.swing.Painter;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;

/** Warna dan pengaturan tampilan: tema dusty rose yang kalem. Teks gelap agar kontrasnya jelas. */
public final class Tema {
    static final Color LATAR = new Color(0xFBF5F8);         // latar jendela
    static final Color ZEBRA = new Color(0xFCF7FA);         // baris selang-seling tabel
    static final Color GARIS = new Color(0xEBD5DF);         // garis dan tepi kartu
    static final Color HEADER = new Color(0xF4E0E8);        // header tabel dan tab terpilih
    static final Color SELEKSI = new Color(0xF3CADB);       // baris terpilih
    static final Color AKSEN = new Color(0xC2457A);         // tombol utama (putih di atasnya: kontras 4.7)
    static final Color AKSEN_TUA = new Color(0x8E2A55);     // judul dan teks aksen
    static final Color TEKS = new Color(0x3D2233);          // teks utama
    static final Color TEKS_REDUP = new Color(0x6B4A5C);    // teks pendukung
    static final Color HIJAU = new Color(0x2E7D32);         // pemasukan
    static final Color MERAH = new Color(0xC62828);         // hapus dan terlambat
    static final Color TEPI_INPUT = new Color(0xB97A98);    // tepi kolom isian
    static final Color LEMBUT = new Color(0xF8E8EF);        // tombol sekunder
    static final Color LEMBUT_SOROT = new Color(0xF3D9E5);
    static final Color LEMBUT_TEKAN = new Color(0xEBC5D6);
    static final Color TEPI_LEMBUT = new Color(0xE3BDD0);

    private Tema() { }

    public static void terapkan() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.put("nimbusBase", new Color(0xB5617F));
                    UIManager.put("nimbusBlueGrey", new Color(0xB79BA8));
                    UIManager.put("control", LATAR);
                    UIManager.put("nimbusLightBackground", Color.WHITE);
                    UIManager.put("text", TEKS);
                    UIManager.put("nimbusSelectionBackground", SELEKSI);
                    UIManager.put("nimbusSelectedText", TEKS);
                    UIManager.put("nimbusFocus", AKSEN);
                    UIManager.put("nimbusDisabledText", new Color(0x8F7384));
                    UIManager.put("defaultFont", new FontUIResource(new Font("Segoe UI", Font.PLAIN, 13)));
                    UIManager.setLookAndFeel(info.getClassName());
                    gayaNimbus();
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // pakai tampilan bawaan Swing jika gagal
        }
    }

    /** Mengganti painter bawaan Nimbus: isian dan combo membulat, tab dan menu bar lebih bersih. */
    private static void gayaNimbus() {
        UIDefaults d = UIManager.getLookAndFeelDefaults();
        Painter<JComponent> kosong = (g, c, w, h) -> { };
        Color matiIsi = new Color(0xF1E9ED);
        Color matiTepi = new Color(0xDCCBD3);

        for (Object kunci : new ArrayList<>(d.keySet())) {
            String k = String.valueOf(kunci);
            if (!k.endsWith("Painter")) continue;
            boolean mati = k.contains("[Disabled");

            boolean isian = k.startsWith("TextField[") || k.startsWith("FormattedTextField[")
                    || k.contains("Spinner.formattedTextField");
            if (isian) {
                if (k.endsWith("borderPainter")) {
                    d.put(kunci, k.contains("[Focused]") ? new Kotak(null, AKSEN, 2f) : kosong);
                } else if (k.contains("[Focused")) {
                    d.put(kunci, new Kotak(Color.WHITE, AKSEN, 2f));
                } else {
                    d.put(kunci, mati ? new Kotak(matiIsi, matiTepi, 1f) : new Kotak(Color.WHITE, TEPI_INPUT, 1f));
                }
            } else if (k.startsWith("ComboBox[") && !k.contains("Editable")) {
                if (mati) d.put(kunci, new Kotak(matiIsi, matiTepi, 1f));
                else if (k.contains("Focused")) d.put(kunci, new Kotak(Color.WHITE, AKSEN, 2f));
                else if (k.contains("MouseOver") || k.contains("Pressed")) d.put(kunci, new Kotak(LEMBUT, TEPI_INPUT, 1f));
                else d.put(kunci, new Kotak(Color.WHITE, TEPI_INPUT, 1f));
            } else if (k.startsWith("TabbedPane:TabbedPaneTabArea")) {
                d.put(kunci, kosong);
            } else if (k.startsWith("TabbedPane:TabbedPaneTab[")) {
                d.put(kunci, new TabLembut(k.contains("Selected")));
            } else if (k.equals("MenuBar[Enabled].backgroundPainter")) {
                d.put(kunci, new Kotak(HEADER, null, 0f));
            } else if (k.equals("MenuBar[Enabled].borderPainter")) {
                d.put(kunci, kosong);
            }
        }
    }

    /** Kotak membulat dengan isi dan tepi (keduanya boleh kosong). */
    private static final class Kotak implements Painter<JComponent> {
        private final Color isi;
        private final Color tepi;
        private final float tebal;

        Kotak(Color isi, Color tepi, float tebal) {
            this.isi = isi;
            this.tepi = tepi;
            this.tebal = tebal;
        }

        @Override
        public void paint(Graphics2D g, JComponent c, int w, int h) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float t = Math.max(tebal, 0f);
            float arc = tebal == 0f ? 0 : 14;
            RoundRectangle2D r = new RoundRectangle2D.Float(t / 2f, t / 2f, w - t - 0.01f, h - t - 0.01f, arc, arc);
            if (isi != null) {
                g.setColor(isi);
                g.fill(r);
            }
            if (tepi != null && tebal > 0f) {
                g.setColor(tepi);
                g.setStroke(new BasicStroke(tebal));
                g.draw(r);
            }
        }
    }

    /** Tab: yang terpilih berlatar lembut dengan garis bawah aksen, yang lain transparan. */
    private static final class TabLembut implements Painter<JComponent> {
        private final boolean terpilih;

        TabLembut(boolean terpilih) {
            this.terpilih = terpilih;
        }

        @Override
        public void paint(Graphics2D g, JComponent c, int w, int h) {
            if (!terpilih) return;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(HEADER);
            g.fill(new RoundRectangle2D.Float(0, 0, w, h + 14, 18, 18));
            g.setColor(AKSEN);
            g.fillRect(0, h - 3, w, 3);
        }
    }
}
