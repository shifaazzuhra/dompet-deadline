package view;

import model.Kategori;
import model.Tugas;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.Component;

/** Menampilkan label yang enak dibaca untuk Jenis, Prioritas, dan Tugas di combo box. */
final class LabelRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object nilai, int indeks,
                                                  boolean dipilih, boolean fokus) {
        super.getListCellRendererComponent(list, nilai, indeks, dipilih, fokus);
        if (nilai instanceof Kategori.Jenis) {
            setText(Format.label((Kategori.Jenis) nilai));
        } else if (nilai instanceof Tugas.Prioritas) {
            setText(Format.label((Tugas.Prioritas) nilai));
        } else if (nilai instanceof Tugas) {
            Tugas t = (Tugas) nilai;
            setText(t.getJudul() + " - " + t.getMataKuliah());
        }
        return this;
    }
}
