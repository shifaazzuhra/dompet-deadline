package view;

import model.Tugas;
import repository.TugasRepository;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JButton;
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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/** Layar Tugas: form tambah/ubah/hapus/tandai selesai di kiri, tabel tugas beserta total biaya di kanan. */
public class TugasPanel extends JPanel implements TombolUtama {
    private final TugasRepository repo = new TugasRepository();
    private final TugasTableModel model = new TugasTableModel();
    private final JTable tabel = new JTable(model);

    private final JLabel judulForm = new JLabel("Tambah Tugas");
    private final JLabel petunjukForm = new JLabel(" ");
    private final JTextField judulField = new JTextField(14);
    private final JTextField mataKuliahField = new JTextField(14);
    private final JSpinner tenggatSpinner = new SpinnerTanggal("dd-MM-yyyy HH:mm");
    private final JComboBox<Tugas.Prioritas> prioritasCombo = new JComboBox<>(Tugas.Prioritas.values());
    private final TombolManis simpanBtn = new TombolManis("Simpan", TombolManis.Gaya.UTAMA);
    private final TombolManis hapusBtn = new TombolManis("Hapus", TombolManis.Gaya.BAHAYA);
    private final TombolManis bersihkanBtn = new TombolManis("Bersihkan Form", TombolManis.Gaya.LEMBUT);
    private final TombolManis selesaiBtn = new TombolManis("Tandai Selesai", TombolManis.Gaya.LEMBUT);
    private final JLabel statusLabel = new JLabel(" ");

    /** Tugas yang sedang diubah; null berarti mode tambah. */
    private Tugas sedangDiubah;

    public TugasPanel() {
        super(new BorderLayout(12, 12));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));

        add(buatForm(), BorderLayout.WEST);
        add(buatTabel(), BorderLayout.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        statusLabel.setForeground(Tema.TEKS_REDUP);
        add(statusLabel, BorderLayout.SOUTH);

        pasangAksi();
        siapkanFormBaru();
        DataBerubah.dengar(this::muatData);
        muatData();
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

        prioritasCombo.setRenderer(new LabelRenderer());
        simpanBtn.setMnemonic('S');
        hapusBtn.setMnemonic('H');
        bersihkanBtn.setMnemonic('B');
        selesaiBtn.setMnemonic('E');
        judulField.setToolTipText("Contoh: Laporan Praktikum PBO");
        mataKuliahField.setToolTipText("Contoh: Pemrograman Berorientasi Objek");
        tenggatSpinner.setToolTipText("Format: hari-bulan-tahun jam:menit");

        baris(form, 2, "Judul tugas:", judulField, 'J');
        baris(form, 3, "Mata kuliah:", mataKuliahField, 'M');
        baris(form, 4, "Tenggat:", tenggatSpinner, 'T');
        baris(form, 5, "Prioritas:", prioritasCombo, 'P');

        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        baris1.setOpaque(false);
        baris1.add(simpanBtn);
        baris1.add(hapusBtn);
        baris1.add(bersihkanBtn);
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        baris2.setOpaque(false);
        baris2.add(selesaiBtn);

        JPanel tombol = new JPanel();
        tombol.setOpaque(false);
        tombol.setLayout(new BoxLayout(tombol, BoxLayout.Y_AXIS));
        baris1.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris2.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.add(baris1);
        tombol.add(Box.createVerticalStrut(8));
        tombol.add(baris2);

        c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 6; c.gridwidth = 2;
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
        tabel.getColumnModel().getColumn(3).setCellRenderer(new TabelGaya.SelRenderer(SwingConstants.LEFT) {
            @Override String teks(JTable t, int baris, Object nilai) {
                return Format.label((Tugas.Prioritas) nilai);
            }
            @Override Color warna(JTable t, int baris, Object nilai) {
                if (nilai == Tugas.Prioritas.TINGGI) return Tema.MERAH;
                return nilai == Tugas.Prioritas.RENDAH ? Tema.TEKS_REDUP : Tema.TEKS;
            }
        });
        tabel.getColumnModel().getColumn(4).setCellRenderer(new TabelGaya.SelRenderer(SwingConstants.LEFT) {
            @Override Color warna(JTable t, int baris, Object nilai) {
                if ("Selesai".equals(nilai)) return Tema.HIJAU;
                if ("Terlambat".equals(nilai)) return Tema.MERAH;
                return "Mendesak".equals(nilai) ? Tema.AKSEN_TUA : Tema.TEKS;
            }
        });
        TabelGaya.aturLebar(tabel, new int[] {190, 150, 135, 90, 95, 120},
                new int[] {110, 100, 130, 80, 90, 105});

        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Color.WHITE);

        KartuPanel kartu = new KartuPanel(new BorderLayout(), 8);
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    // ------------------------------------------------------------------- aksi

    private void pasangAksi() {
        simpanBtn.addActionListener(e -> simpan());
        hapusBtn.addActionListener(e -> hapus());
        bersihkanBtn.addActionListener(e -> bersihkanForm());
        selesaiBtn.addActionListener(e -> tandaiSelesai());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int baris = tabel.getSelectedRow();
            if (baris >= 0) {
                isiForm(model.getAt(tabel.convertRowIndexToModel(baris)));
            }
        });
    }

    private void simpan() {
        String judul = judulField.getText().trim();
        if (judul.isEmpty()) {
            salah("Judul Belum Diisi", "Judul tugas belum diisi. Ketik judulnya, misalnya \"Laporan Praktikum PBO\".", judulField);
            return;
        }
        String mataKuliah = mataKuliahField.getText().trim();
        if (mataKuliah.isEmpty()) {
            salah("Mata Kuliah Belum Diisi", "Mata kuliah belum diisi. Ketik nama mata kuliahnya, misalnya \"PBO\".", mataKuliahField);
            return;
        }
        LocalDateTime tenggat = ((Date) tenggatSpinner.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDateTime().withSecond(0).withNano(0);

        boolean ubah = sedangDiubah != null;
        if (!ubah && tenggat.isBefore(LocalDateTime.now())) {
            Object[] pilihan = {"Tetap Simpan", "Ubah Tenggat"};
            int jawab = JOptionPane.showOptionDialog(this,
                    "Tenggat yang kamu isi sudah lewat (" + Format.tanggalWaktu(tenggat) + ").\n"
                            + "Tugas ini akan langsung berstatus Terlambat.",
                    "Tenggat Sudah Lewat", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                    null, pilihan, pilihan[1]);
            if (jawab != 0) return;
        }

        Tugas t = new Tugas(ubah ? sedangDiubah.getId() : 0, judul, mataKuliah, tenggat,
                (Tugas.Prioritas) prioritasCombo.getSelectedItem(), ubah && sedangDiubah.isSelesai());
        simpanBtn.setEnabled(false);
        Background.jalankan(() -> {
            if (ubah) repo.update(t); else repo.insert(t);
            return null;
        }, hasil -> {
            simpanBtn.setEnabled(true);
            bersihkanForm();
            status(ubah ? "Tugas berhasil diperbarui." : "Tugas berhasil disimpan.");
            DataBerubah.umumkan();
        }, err -> {
            simpanBtn.setEnabled(true);
            kesalahan("Gagal menyimpan tugas", err);
        });
    }

    private void hapus() {
        if (sedangDiubah == null) return;
        Tugas t = sedangDiubah;
        Object[] pilihan = {"Hapus", "Batal"};
        int jawab = JOptionPane.showOptionDialog(this,
                "Hapus tugas \"" + t.getJudul() + "\"?\n\n"
                        + "Transaksi yang terkait tidak ikut terhapus, hanya terlepas dari tugas ini.\n"
                        + "Tindakan ini tidak bisa dibatalkan.",
                "Konfirmasi Hapus", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, pilihan, pilihan[1]);
        if (jawab != 0) return;

        Background.jalankan(() -> {
            repo.delete(t.getId());
            return null;
        }, hasil -> {
            bersihkanForm();
            status("Tugas berhasil dihapus.");
            DataBerubah.umumkan();
        }, err -> kesalahan("Gagal menghapus tugas", err));
    }

    private void tandaiSelesai() {
        if (sedangDiubah == null) return;
        Tugas t = sedangDiubah;
        boolean selesaiBaru = !t.isSelesai();
        Background.jalankan(() -> {
            repo.setSelesai(t.getId(), selesaiBaru);
            return null;
        }, hasil -> {
            bersihkanForm();
            status(selesaiBaru ? "Tugas ditandai selesai." : "Tugas dibuka kembali.");
            DataBerubah.umumkan();
        }, err -> kesalahan("Gagal mengubah status tugas", err));
    }

    // ----------------------------------------------------------------- data

    private void muatData() {
        Background.jalankan(repo::findAll, this::setData, err -> kesalahan("Gagal memuat tugas", err));
    }

    void setData(List<Tugas> daftar) {
        model.setData(daftar);
    }

    // ------------------------------------------------------------------ form

    private void isiForm(Tugas t) {
        sedangDiubah = t;
        judulField.setText(t.getJudul());
        mataKuliahField.setText(t.getMataKuliah());
        tenggatSpinner.setValue(Date.from(t.getTenggat().atZone(ZoneId.systemDefault()).toInstant()));
        prioritasCombo.setSelectedItem(t.getPrioritas());
        aturMode();
    }

    private void bersihkanForm() {
        tabel.clearSelection();
        siapkanFormBaru();
        judulField.requestFocusInWindow();
    }

    private void siapkanFormBaru() {
        sedangDiubah = null;
        judulField.setText("");
        mataKuliahField.setText("");
        LocalDateTime besok = LocalDateTime.now().plusDays(1).withHour(23).withMinute(59).withSecond(0).withNano(0);
        tenggatSpinner.setValue(Date.from(besok.atZone(ZoneId.systemDefault()).toInstant()));
        prioritasCombo.setSelectedItem(Tugas.Prioritas.SEDANG);
        aturMode();
    }

    private void aturMode() {
        boolean ubah = sedangDiubah != null;
        judulForm.setText(ubah ? "Ubah Tugas" : "Tambah Tugas");
        petunjukForm.setText(ubah
                ? "Ubah datanya lalu klik Simpan, atau pilih aksi lain."
                : "Isi data di bawah, lalu klik Simpan.");
        hapusBtn.setEnabled(ubah);
        selesaiBtn.setEnabled(ubah);
        selesaiBtn.setText(ubah && sedangDiubah.isSelesai() ? "Buka Kembali" : "Tandai Selesai");
    }

    // ------------------------------------------------------------------ pesan

    private void status(String teks) {
        statusLabel.setText(teks);
    }

    private void salah(String judul, String pesan, JTextField fokus) {
        JOptionPane.showMessageDialog(this, pesan, judul, JOptionPane.WARNING_MESSAGE);
        fokus.requestFocusInWindow();
    }

    private void kesalahan(String judul, Exception e) {
        JOptionPane.showMessageDialog(this, judul + ":\n" + e.getMessage(),
                "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
