package model;

/** Kategori transaksi, misalnya "Makan" (pengeluaran) atau "Uang Saku" (pemasukan). */
public class Kategori {
    public enum Jenis { PEMASUKAN, PENGELUARAN }

    private final int id;
    private final String nama;
    private final Jenis jenis;

    public Kategori(int id, String nama, Jenis jenis) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public Jenis getJenis() { return jenis; }

    /** Dipakai JComboBox untuk menampilkan teks. */
    @Override
    public String toString() { return nama; }
}
