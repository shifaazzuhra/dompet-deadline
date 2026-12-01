package view;

import model.Tugas;
import service.TugasService;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Model tabel tugas. Prioritas diurutkan menurut tingkatnya (tinggi dulu), bukan abjad. */
class TugasTableModel extends AbstractTableModel {
    private static final String[] KOLOM =
            {"Judul", "Mata Kuliah", "Tenggat", "Prioritas", "Status", "Total Biaya"};

    private final TugasService service = new TugasService();
    private List<Tugas> data = new ArrayList<>();

    void setData(List<Tugas> baru) {
        this.data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    Tugas getAt(int baris) {
        return data.get(baris);
    }

    /** Status untuk ditampilkan: Selesai, Terlambat, Mendesak, atau Aktif. */
    String status(Tugas t) {
        LocalDateTime sekarang = LocalDateTime.now();
        if (t.isSelesai()) return "Selesai";
        if (service.isTerlambat(t, sekarang)) return "Terlambat";
        if (service.isMendesak(t, sekarang)) return "Mendesak";
        return "Aktif";
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return KOLOM.length; }
    @Override public String getColumnName(int kolom) { return KOLOM[kolom]; }

    @Override
    public Class<?> getColumnClass(int kolom) {
        switch (kolom) {
            case 2: return LocalDateTime.class;
            case 3: return Tugas.Prioritas.class;
            case 5: return Long.class;
            default: return String.class;
        }
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Tugas t = data.get(baris);
        switch (kolom) {
            case 0: return t.getJudul();
            case 1: return t.getMataKuliah();
            case 2: return t.getTenggat();
            case 3: return t.getPrioritas();
            case 4: return status(t);
            default: return t.getTotalBiaya();
        }
    }
}
