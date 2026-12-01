package view;

import model.Transaksi;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Model tabel transaksi. Tipe kolom dibuat tepat agar pengurutan benar (tanggal dan angka). */
class TransaksiTableModel extends AbstractTableModel {
    private static final String[] KOLOM =
            {"Tanggal", "Jenis", "Kategori", "Jumlah", "Tugas Terkait", "Catatan"};

    private List<Transaksi> data = new ArrayList<>();

    void setData(List<Transaksi> baru) {
        this.data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    Transaksi getAt(int baris) {
        return data.get(baris);
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return KOLOM.length; }
    @Override public String getColumnName(int kolom) { return KOLOM[kolom]; }

    @Override
    public Class<?> getColumnClass(int kolom) {
        switch (kolom) {
            case 0: return LocalDate.class;
            case 3: return Long.class;
            default: return String.class;
        }
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Transaksi x = data.get(baris);
        switch (kolom) {
            case 0: return x.getTanggal();
            case 1: return Format.label(x.getJenis());
            case 2: return x.getKategoriNama();
            case 3: return x.getJumlah();
            case 4: return x.getTugasJudul() == null ? "-" : x.getTugasJudul();
            default: return x.getCatatan();
        }
    }
}
