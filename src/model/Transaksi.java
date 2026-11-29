package model;

import java.time.LocalDate;

/** Satu catatan pemasukan atau pengeluaran. Uang disimpan sebagai bilangan bulat rupiah. */
public class Transaksi {
    private int id;
    private LocalDate tanggal;
    private long jumlah;
    private int kategoriId;
    private Integer tugasId;      // boleh null
    private String catatan;

    // Hanya untuk tampilan (hasil JOIN), tidak disimpan langsung.
    private String kategoriNama;
    private Kategori.Jenis jenis;
    private String tugasJudul;

    public Transaksi(int id, LocalDate tanggal, long jumlah, int kategoriId,
                     Integer tugasId, String catatan) {
        this.id = id;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.kategoriId = kategoriId;
        this.tugasId = tugasId;
        this.catatan = catatan;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getTanggal() { return tanggal; }
    public long getJumlah() { return jumlah; }
    public int getKategoriId() { return kategoriId; }
    public Integer getTugasId() { return tugasId; }
    public String getCatatan() { return catatan; }

    public String getKategoriNama() { return kategoriNama; }
    public Kategori.Jenis getJenis() { return jenis; }
    public String getTugasJudul() { return tugasJudul; }

    public void setInfoTampilan(String kategoriNama, Kategori.Jenis jenis, String tugasJudul) {
        this.kategoriNama = kategoriNama;
        this.jenis = jenis;
        this.tugasJudul = tugasJudul;
    }
}
