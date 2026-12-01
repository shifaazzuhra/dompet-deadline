package view;

import model.Transaksi;
import repository.TransaksiRepository;
import service.CsvExporter;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

/** Alur ekspor transaksi ke berkas CSV lewat dialog pilih lokasi simpan. */
final class EksporCsv {
    private EksporCsv() { }

    static void jalankan(Component induk) {
        Background.jalankan(() -> new TransaksiRepository().findAll(), daftar -> {
            if (daftar.isEmpty()) {
                JOptionPane.showMessageDialog(induk,
                        "Belum ada transaksi untuk diekspor. Tambahkan transaksi di tab Transaksi dulu.",
                        "Ekspor CSV", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            pilihLokasiDanSimpan(induk, daftar);
        }, err -> JOptionPane.showMessageDialog(induk, "Gagal membaca transaksi:\n" + err.getMessage(),
                "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE));
    }

    private static void pilihLokasiDanSimpan(Component induk, List<Transaksi> daftar) {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Simpan Ekspor Transaksi");
        pemilih.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));
        pemilih.setSelectedFile(new File("transaksi-" + LocalDate.now() + ".csv"));
        if (pemilih.showSaveDialog(induk) != JFileChooser.APPROVE_OPTION) return;

        File berkas = pemilih.getSelectedFile();
        if (!berkas.getName().toLowerCase().endsWith(".csv")) {
            berkas = new File(berkas.getPath() + ".csv");
        }
        if (berkas.exists()) {
            Object[] pilihan = {"Timpa", "Batal"};
            int jawab = JOptionPane.showOptionDialog(induk,
                    "Berkas \"" + berkas.getName() + "\" sudah ada. Timpa dengan hasil ekspor ini?",
                    "Berkas Sudah Ada", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                    null, pilihan, pilihan[1]);
            if (jawab != 0) return;
        }

        File tujuan = berkas;
        Background.jalankan(() -> {
            // BOM di depan supaya Excel membaca UTF-8 dengan benar
            String isi = "\uFEFF" + new CsvExporter().buatCsv(daftar);
            Files.write(tujuan.toPath(), isi.getBytes(StandardCharsets.UTF_8));
            return daftar.size();
        }, jumlah -> JOptionPane.showMessageDialog(induk,
                jumlah + " transaksi berhasil diekspor ke:\n" + tujuan.getAbsolutePath(),
                "Ekspor Berhasil", JOptionPane.INFORMATION_MESSAGE),
           err -> JOptionPane.showMessageDialog(induk,
                "Gagal menyimpan berkas:\n" + err.getMessage() + "\nCoba pilih folder lain.",
                "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE));
    }
}
