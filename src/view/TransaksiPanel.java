package view;

import model.Kategori;
import model.Transaksi;
import model.Tugas;
import repository.KategoriRepository;
import repository.TransaksiRepository;
import repository.TugasRepository;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/** Layar Transaksi: form tambah/ubah/hapus di kiri, tabel yang bisa diurutkan di kanan. */
public class TransaksiPanel extends JPanel implements TombolUtama {
    private static final String TANPA_TUGAS = "(Tanpa tugas)";

    private final TransaksiRepository transaksiRepo = new TransaksiRepository();
    private final KategoriRepository kategoriRepo = new KategoriRepository();
    private final TugasRepository tugasRepo = new TugasRepository();

    private final TransaksiTableModel model = new TransaksiTableModel();
    private final JTable tabel = new JTable(model);

    private final JLabel judulForm = new JLabel("Tambah Transaksi");
    private final JSpinner tanggalSpinner = new SpinnerTanggal("dd-MM-yyyy");
    private final JComboBox<Kategori.Jenis> jenisCombo = new JComboBox<>(Kategori.Jenis.values());
    private final JComboBox<Kategori> kategoriCombo = new JComboBox<>();
    private final JTextField jumlahField = new JTextField(12);
    private final JComboBox<Object> tugasCombo = new JComboBox<>();
    private final JTextField catatanField = new JTextField(12);
    private final TombolManis kategoriBaruBtn = new TombolManis("Kategori Baru...", TombolManis.Gaya.LEMBUT);
    private final TombolManis simpanBtn = new TombolManis("Simpan", TombolManis.Gaya.UTAMA);
    private final TombolManis hapusBtn = new TombolManis("Hapus", TombolManis.Gaya.BAHAYA);
    private final TombolManis bersihkanBtn = new TombolManis("Bersihkan Form", TombolManis.Gaya.LEMBUT);
    private final JLabel petunjukForm = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");

    private List<Kategori> semuaKategori = new ArrayList<>();
    /** Transaksi yang sedang diubah; null berarti mode tambah. */
    private Transaksi sedangDiubah;

    public TransaksiPanel() {
        super(new BorderLayout(12, 12));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));

        add(buatForm(), BorderLayout.WEST);
        add(buatTabel(), BorderLayout.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        add(statusLabel, BorderLayout.SOUTH);

        statusLabel.setForeground(Tema.TEKS_REDUP);
        jenisCombo.setSelectedItem(Kategori.Jenis.PENGELUARAN);
        pasangAksi();
        aturTugasCombo();
        aturMode();
        DataBerubah.dengar(() -> muatData(null));
        muatData(null);
    }

    @Override
    public JButton getTombolUtama() {
        return simpanBtn;
    }

    // ---------------------------------------------------------------- tampilan

    private JPanel buatForm() {
        KartuPanel form = new KartuPanel(new GridBagLayout(), 14);

        judulForm.setFont(judulForm.getFont().deriveFont(Font.BOLD, 18f));
        judulForm.setForeground(Tema.AKSEN_TUA);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(2, 4, 0, 4);
        form.add(judulForm, c);

        petunjukForm.setForeground(Tema.TEKS_REDUP);
        c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 1; c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 4, 12, 4);
        form.add(petunjukForm, c);

        jenisCombo.setRenderer(new LabelRenderer());
        tugasCombo.setRenderer(new LabelRenderer());
        simpanBtn.setMnemonic('S');
        hapusBtn.setMnemonic('H');
        bersihkanBtn.setMnemonic('B');
        kategoriBaruBtn.setMnemonic('K');

        JPanel kategoriBaris = new JPanel(new BorderLayout(6, 0));
        kategoriBaris.setOpaque(false);
        kategoriBaris.add(kategoriCombo, BorderLayout.CENTER);
        kategoriBaris.add(kategoriBaruBtn, BorderLayout.EAST);

        baris(form, 2, "Tanggal:", tanggalSpinner, 'T');
        baris(form, 3, "Jenis:", jenisCombo, 'J');
        baris(form, 4, "Kategori:", kategoriBaris, 'A');
        kategoriCombo.setToolTipText("Pilih kategori sesuai jenis transaksi");
        baris(form, 5, "Jumlah (Rp):", jumlahField, 'U');
        jumlahField.setToolTipText("Angka bulat dalam rupiah, contoh: 25000");
        baris(form, 6, "Tugas terkait:", tugasCombo, 'G');
        baris(form, 7, "Catatan:", catatanField, 'C');

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(simpanBtn);
        tombol.add(hapusBtn);
        tombol.add(bersihkanBtn);
        c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 8; c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(16, 0, 4, 4);
        form.add(tombol, c);

        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setOpaque(false);
        pembungkus.add(form, BorderLayout.NORTH);
        pembungkus.setPreferredSize(new Dimension(400, 10));
        return pembungkus;
    }

    private void baris(JPanel form, int y, String teks, Component isian, char mnemonic) {
        JLabel label = new JLabel(teks);
        label.setForeground(Tema.TEKS);
        label.setDisplayedMnemonic(mnemonic);
        if (isian instanceof JSpinner) {
            label.setLabelFor(((JSpinner.DefaultEditor) ((JSpinner) isian).getEditor()).getTextField());
        } else {
            label.setLabelFor(isian);
        }
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = y;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 8, 4, 8);
        form.add(label, c);

        c = new GridBagConstraints();
        c.gridx = 1; c.gridy = y;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 8);
        form.add(isian, c);
    }

    private JPanel buatTabel() {
        TabelGaya.atur(tabel);
        tabel.setDefaultRenderer(Long.class, new TabelGaya.SelRenderer(SwingConstants.RIGHT) {
            @Override String teks(JTable t, int baris, Object nilai) {
                return (pemasukan(t, baris) ? "+ " : "- ") + Format.rupiah((Long) nilai);
            }
            @Override Color warna(JTable t, int baris, Object nilai) {
                return pemasukan(t, baris) ? Tema.HIJAU : Tema.AKSEN_TUA;
            }
        });
        tabel.getColumnModel().getColumn(1).setCellRenderer(new TabelGaya.SelRenderer(SwingConstants.LEFT) {
            @Override Color warna(JTable t, int baris, Object nilai) {
                return pemasukan(t, baris) ? Tema.HIJAU : Tema.AKSEN_TUA;
            }
        });
        TabelGaya.aturLebar(tabel, new int[] {105, 115, 120, 135, 150, 190},
                new int[] {100, 105, 95, 125, 100, 100});

        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Color.WHITE);

        KartuPanel kartu = new KartuPanel(new BorderLayout(), 8);
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    private static boolean pemasukan(JTable t, int baris) {
        Object jenis = t.getModel().getValueAt(t.convertRowIndexToModel(baris), 1);
        return Format.label(Kategori.Jenis.PEMASUKAN).equals(jenis);
    }

    // ------------------------------------------------------------------- aksi

    private void pasangAksi() {
        simpanBtn.addActionListener(e -> simpan());
        hapusBtn.addActionListener(e -> hapus());
        bersihkanBtn.addActionListener(e -> bersihkanForm());
        kategoriBaruBtn.addActionListener(e -> tambahKategori());
        jenisCombo.addActionListener(e -> {
            isiKategoriCombo();
            aturTugasCombo();
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int baris = tabel.getSelectedRow();
            if (baris >= 0) {
                isiForm(model.getAt(tabel.convertRowIndexToModel(baris)));
            }
        });
    }

    private void simpan() {
        Long jumlah = bacaJumlah();
        if (jumlah == null) return;

        Kategori kategori = (Kategori) kategoriCombo.getSelectedItem();
        if (kategori == null) {
            peringatan("Kategori Belum Ada",
                    "Belum ada kategori untuk jenis ini. Klik \"Kategori Baru...\" untuk menambahkannya.");
            return;
        }
        Object tugasDipilih = tugasCombo.getSelectedItem();
        Integer tugasId = tugasDipilih instanceof Tugas ? ((Tugas) tugasDipilih).getId() : null;
        LocalDate tanggal = ((Date) tanggalSpinner.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();

        boolean ubah = sedangDiubah != null;
        Transaksi x = new Transaksi(ubah ? sedangDiubah.getId() : 0, tanggal, jumlah,
                kategori.getId(), tugasId, catatanField.getText().trim());

        simpanBtn.setEnabled(false);
        Background.jalankan(() -> {
            if (ubah) transaksiRepo.update(x); else transaksiRepo.insert(x);
            return null;
        }, hasil -> {
            simpanBtn.setEnabled(true);
            bersihkanForm();
            status(ubah ? "Transaksi berhasil diperbarui." : "Transaksi berhasil disimpan.");
            DataBerubah.umumkan();
        }, err -> {
            simpanBtn.setEnabled(true);
            kesalahan("Gagal menyimpan transaksi", err);
        });
    }

    private void hapus() {
        if (sedangDiubah == null) return;
        Transaksi x = sedangDiubah;
        String ringkas = Format.tanggal(x.getTanggal()) + " - " + x.getKategoriNama()
                + " - " + Format.rupiah(x.getJumlah());
        Object[] pilihan = {"Hapus", "Batal"};
        int jawab = JOptionPane.showOptionDialog(this,
                "Hapus transaksi ini?\n" + ringkas + "\n\nTindakan ini tidak bisa dibatalkan.",
                "Konfirmasi Hapus", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, pilihan, pilihan[1]);
        if (jawab != 0) return;

        Background.jalankan(() -> {
            transaksiRepo.delete(x.getId());
            return null;
        }, hasil -> {
            bersihkanForm();
            status("Transaksi berhasil dihapus.");
            DataBerubah.umumkan();
        }, err -> kesalahan("Gagal menghapus transaksi", err));
    }

    private void tambahKategori() {
        Kategori.Jenis jenis = (Kategori.Jenis) jenisCombo.getSelectedItem();
        String nama = JOptionPane.showInputDialog(this,
                "Nama kategori " + Format.label(jenis).toLowerCase() + " yang baru:",
                "Kategori Baru", JOptionPane.QUESTION_MESSAGE);
        if (nama == null) return;
        String namaBersih = nama.trim();
        if (namaBersih.isEmpty()) {
            peringatan("Nama Kosong", "Nama kategori tidak boleh kosong. Ketik nama, misalnya \"Buku\".");
            return;
        }
        Background.jalankan(() -> kategoriRepo.insert(namaBersih, jenis), baru -> {
            semuaKategori.add(baru);
            semuaKategori.sort(Comparator.comparing(k -> k.getNama().toLowerCase()));
            isiKategoriCombo();
            kategoriCombo.setSelectedItem(baru);
            status("Kategori \"" + baru.getNama() + "\" berhasil ditambahkan.");
        }, err -> {
            if (String.valueOf(err.getMessage()).contains("UNIQUE")) {
                peringatan("Kategori Sudah Ada",
                        "Kategori \"" + namaBersih + "\" sudah ada. Pilih dari daftar atau gunakan nama lain.");
            } else {
                kesalahan("Gagal menambah kategori", err);
            }
        });
    }

    // ----------------------------------------------------------------- data

    private static class Data {
        List<Transaksi> transaksi;
        List<Kategori> kategori;
        List<Tugas> tugas;
    }

    private void muatData(Runnable setelah) {
        Background.jalankan(() -> {
            Data d = new Data();
            d.transaksi = transaksiRepo.findAll();
            d.kategori = kategoriRepo.findAll();
            d.tugas = tugasRepo.findAll();
            return d;
        }, d -> {
            model.setData(d.transaksi);
            semuaKategori = new ArrayList<>(d.kategori);
            isiKategoriCombo();
            isiTugasCombo(d.tugas);
            if (setelah != null) setelah.run();
        }, err -> kesalahan("Gagal memuat data", err));
    }

    private void isiKategoriCombo() {
        Kategori.Jenis jenis = (Kategori.Jenis) jenisCombo.getSelectedItem();
        DefaultComboBoxModel<Kategori> m = new DefaultComboBoxModel<>();
        for (Kategori k : semuaKategori) {
            if (k.getJenis() == jenis) m.addElement(k);
        }
        kategoriCombo.setModel(m);
    }

    private void isiTugasCombo(List<Tugas> daftar) {
        DefaultComboBoxModel<Object> m = new DefaultComboBoxModel<>();
        m.addElement(TANPA_TUGAS);
        for (Tugas t : daftar) m.addElement(t);
        tugasCombo.setModel(m);
    }

    /** Tugas terkait hanya relevan untuk pengeluaran. */
    private void aturTugasCombo() {
        boolean pengeluaran = jenisCombo.getSelectedItem() == Kategori.Jenis.PENGELUARAN;
        tugasCombo.setEnabled(pengeluaran);
        if (!pengeluaran && tugasCombo.getItemCount() > 0) tugasCombo.setSelectedIndex(0);
    }

    // ------------------------------------------------------------------ form

    private void isiForm(Transaksi x) {
        sedangDiubah = x;
        tanggalSpinner.setValue(Date.from(x.getTanggal().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        jenisCombo.setSelectedItem(x.getJenis());
        isiKategoriCombo();
        for (int i = 0; i < kategoriCombo.getItemCount(); i++) {
            if (kategoriCombo.getItemAt(i).getId() == x.getKategoriId()) {
                kategoriCombo.setSelectedIndex(i);
                break;
            }
        }
        jumlahField.setText(String.valueOf(x.getJumlah()));
        tugasCombo.setSelectedIndex(0);
        for (int i = 1; i < tugasCombo.getItemCount(); i++) {
            Object item = tugasCombo.getItemAt(i);
            if (item instanceof Tugas && x.getTugasId() != null && ((Tugas) item).getId() == x.getTugasId()) {
                tugasCombo.setSelectedIndex(i);
                break;
            }
        }
        catatanField.setText(x.getCatatan());
        aturMode();
    }

    private void bersihkanForm() {
        sedangDiubah = null;
        tabel.clearSelection();
        tanggalSpinner.setValue(new Date());
        jenisCombo.setSelectedItem(Kategori.Jenis.PENGELUARAN);
        if (kategoriCombo.getItemCount() > 0) kategoriCombo.setSelectedIndex(0);
        jumlahField.setText("");
        if (tugasCombo.getItemCount() > 0) tugasCombo.setSelectedIndex(0);
        catatanField.setText("");
        aturMode();
        jumlahField.requestFocusInWindow();
    }

    private void aturMode() {
        boolean ubah = sedangDiubah != null;
        judulForm.setText(ubah ? "Ubah Transaksi" : "Tambah Transaksi");
        petunjukForm.setText(ubah
                ? "Ubah datanya lalu klik Simpan, atau klik Hapus."
                : "Isi data di bawah, lalu klik Simpan.");
        hapusBtn.setEnabled(ubah);
    }

    /** Membaca dan memvalidasi jumlah. Mengembalikan null (dan menampilkan pesan) jika tidak valid. */
    private Long bacaJumlah() {
        String teks = jumlahField.getText().trim()
                .replaceAll("(?i)rp", "").replace(".", "").replace(" ", "");
        if (teks.isEmpty()) {
            salahJumlah("Jumlah belum diisi. Ketik angka bulat dalam rupiah, contoh: 25000.");
            return null;
        }
        if (!teks.matches("\\d{1,12}")) {
            salahJumlah("Jumlah harus berupa angka bulat dalam rupiah, tanpa huruf atau koma. "
                    + "Contoh: 25000 atau 25.000.");
            return null;
        }
        long jumlah = Long.parseLong(teks);
        if (jumlah <= 0) {
            salahJumlah("Jumlah harus lebih dari 0. Isi dengan nominal transaksi, contoh: 25000.");
            return null;
        }
        return jumlah;
    }

    private void salahJumlah(String pesan) {
        peringatan("Jumlah Tidak Valid", pesan);
        jumlahField.requestFocusInWindow();
        jumlahField.selectAll();
    }

    // ------------------------------------------------------------------ pesan

    private void status(String teks) {
        statusLabel.setText(teks);
    }

    private void peringatan(String judul, String pesan) {
        JOptionPane.showMessageDialog(this, pesan, judul, JOptionPane.WARNING_MESSAGE);
    }

    private void kesalahan(String judul, Exception e) {
        JOptionPane.showMessageDialog(this, judul + ":\n" + e.getMessage(),
                "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
