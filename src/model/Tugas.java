package model;

import java.time.LocalDateTime;

/** Tugas kuliah dengan tenggat dan prioritas. */
public class Tugas {
    public enum Prioritas { TINGGI, SEDANG, RENDAH }

    private int id;
    private String judul;
    private String mataKuliah;
    private LocalDateTime tenggat;
    private Prioritas prioritas;
    private boolean selesai;
    /** Total pengeluaran terkait tugas ini (rupiah). Diisi oleh repository, bukan kolom database. */
    private long totalBiaya;

    public Tugas(int id, String judul, String mataKuliah, LocalDateTime tenggat,
                 Prioritas prioritas, boolean selesai) {
        this.id = id;
        this.judul = judul;
        this.mataKuliah = mataKuliah;
        this.tenggat = tenggat;
        this.prioritas = prioritas;
        this.selesai = selesai;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getJudul() { return judul; }
    public String getMataKuliah() { return mataKuliah; }
    public LocalDateTime getTenggat() { return tenggat; }
    public Prioritas getPrioritas() { return prioritas; }
    public boolean isSelesai() { return selesai; }
    public long getTotalBiaya() { return totalBiaya; }
    public void setTotalBiaya(long totalBiaya) { this.totalBiaya = totalBiaya; }

    @Override
    public String toString() { return judul; }
}
