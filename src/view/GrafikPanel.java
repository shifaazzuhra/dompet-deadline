
package view;

import model.Transaksi;
import repository.TransaksiRepository;
import service.KeuanganService;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.Comparator;
import java.util.Map.Entry;

/**
 * Layar Grafik:
 * Menampilkan pengeluaran per kategori pada bulan yang dipilih.
 */
public class GrafikPanel extends JPanel {

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private final TransaksiRepository repo = new TransaksiRepository();

    private final KeuanganService keuangan = new KeuanganService();

    private final GrafikBatang grafik = new GrafikBatang();

    private final JComboBox<YearMonth> bulanCombo = new JComboBox<>();

    private final JLabel ringkasan = new JLabel(" ");

    private final JLabel jumlahKategori = new JLabel(" ");

    private final JLabel kategoriTerbesar = new JLabel(" ");

    private List<Transaksi> semua = new ArrayList<>();

    private boolean sedangMengisi;

    public GrafikPanel() {

        super(new BorderLayout(12, 12));

        setOpaque(false);

        setBorder(
                BorderFactory.createEmptyBorder(
                        14, 14, 14, 14));

        // ---------------------------------
        // FILTER BULAN
        // ---------------------------------

        JLabel label = new JLabel("Bulan:");

        label.setForeground(Tema.TEKS);

        label.setDisplayedMnemonic('B');

        label.setLabelFor(bulanCombo);

        bulanCombo.setRenderer(
                new DefaultListCellRenderer() {

                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list,
                            Object nilai,
                            int indeks,
                            boolean dipilih,
                            boolean fokus) {

                        super.getListCellRendererComponent(
                                list, nilai, indeks, dipilih, fokus);

                        if (nilai instanceof YearMonth) {

                            setText(namaBulan((YearMonth) nilai));

                        }

                        return this;
                    }
                });

        bulanCombo.addActionListener(e -> {

            if (!sedangMengisi) {
                gambar();
            }

        });

        // ---------------------------------
        // RINGKASAN
        // ---------------------------------

        ringkasan.setForeground(Tema.AKSEN_TUA);

        ringkasan.setFont(
                ringkasan.getFont().deriveFont(
                        Font.BOLD, 14f));

        jumlahKategori.setForeground(Tema.TEKS_REDUP);

        kategoriTerbesar.setForeground(Tema.TEKS_REDUP);

        JPanel kontrol = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));

        kontrol.setOpaque(false);

        kontrol.add(label);
        kontrol.add(bulanCombo);
        kontrol.add(ringkasan);

        JPanel ringkasanBawah = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 2));

        ringkasanBawah.setOpaque(false);

        ringkasanBawah.add(jumlahKategori);
        ringkasanBawah.add(kategoriTerbesar);

        JPanel bagianAtas = new JPanel(
                new BorderLayout(0, 5));

        bagianAtas.setOpaque(false);

        bagianAtas.add(kontrol, BorderLayout.NORTH);

        bagianAtas.add(
                ringkasanBawah,
                BorderLayout.CENTER);

        add(bagianAtas, BorderLayout.NORTH);

        // ---------------------------------
        // GRAFIK
        // ---------------------------------

        JScrollPane gulir = new JScrollPane(grafik);

        gulir.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        gulir.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.setViewportBorder(null);
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);

        gulir.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        gulir.getVerticalScrollBar().setUnitIncrement(16);

        KartuPanel kartu = new KartuPanel(
                new BorderLayout(), 10);

        kartu.add(gulir, BorderLayout.CENTER);

        add(kartu, BorderLayout.CENTER);

        // ---------------------------------
        // DATA
        // ---------------------------------

        DataBerubah.dengar(this::muatData);

        muatData();
    }

    // ---------------------------------
    // FORMAT NAMA BULAN
    // ---------------------------------

    private static String namaBulan(YearMonth ym) {

        return ym.getMonth().getDisplayName(
                TextStyle.FULL, ID) + " " + ym.getYear();

    }

    // ---------------------------------
    // MEMUAT DATA
    // ---------------------------------

    private void muatData() {

        Background.jalankan(
                repo::findAll,

                this::setData,

                err -> ringkasan.setText(
                        "Gagal memuat data: "
                                + err.getMessage()));
    }

    // ---------------------------------
    // MENGATUR FILTER BULAN
    // ---------------------------------

    void setData(List<Transaksi> daftar) {

        this.semua = new ArrayList<>(daftar);

        YearMonth dipilih = (YearMonth) bulanCombo.getSelectedItem();

        TreeSet<YearMonth> bulan = new TreeSet<>(Collections.reverseOrder());

        bulan.add(YearMonth.now());

        for (Transaksi x : semua) {

            bulan.add(
                    YearMonth.from(x.getTanggal()));

        }

        sedangMengisi = true;

        bulanCombo.setModel(
                new DefaultComboBoxModel<>(
                        bulan.toArray(new YearMonth[0])));

        bulanCombo.setSelectedItem(
                dipilih != null && bulan.contains(dipilih)
                        ? dipilih
                        : YearMonth.now());

        sedangMengisi = false;

        gambar();
    }

    // ---------------------------------
    // MENAMPILKAN GRAFIK DAN RINGKASAN
    // ---------------------------------

    private void gambar() {

        YearMonth bulan = (YearMonth) bulanCombo.getSelectedItem();

        if (bulan == null) {
            return;
        }

        Map<String, Long> data = keuangan.pengeluaranPerKategori(
                semua, bulan);

        // Perbarui grafik
        grafik.setData(data);

        // Hitung total pengeluaran
        long total = keuangan.totalPengeluaran(
                semua, bulan);

        ringkasan.setText(
                "Total pengeluaran "
                        + namaBulan(bulan)
                        + ": "
                        + Format.rupiah(total));

        // Jumlah kategori
        int jumlah = data.size();

        jumlahKategori.setText(
                "Jumlah kategori: " + jumlah);

        // Cari kategori dengan pengeluaran terbesar
        if (data.isEmpty()) {

            kategoriTerbesar.setText(
                    "Belum ada pengeluaran pada bulan ini");

        } else {

            Entry<String, Long> terbesar = Collections.max(
                    data.entrySet(),
                    Comparator.comparingLong(
                            Entry::getValue));

            kategoriTerbesar.setText(
                    "Pengeluaran terbesar: "
                            + terbesar.getKey()
                            + " ("
                            + Format.rupiah(terbesar.getValue())
                            + ")");

        }
    }
}
