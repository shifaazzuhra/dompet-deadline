package repository;

import model.Tugas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TugasRepository {

    /** Semua tugas beserta total biaya (jumlah semua pengeluaran yang terkait). */
    public List<Tugas> findAll() throws SQLException {
        String sql = "SELECT t.id, t.judul, t.mata_kuliah, t.tenggat, t.prioritas, t.selesai, "
                + "COALESCE(SUM(CASE WHEN k.jenis = 'PENGELUARAN' THEN x.jumlah END), 0) AS biaya "
                + "FROM tugas t "
                + "LEFT JOIN transaksi x ON x.tugas_id = t.id "
                + "LEFT JOIN kategori k ON k.id = x.kategori_id "
                + "GROUP BY t.id ORDER BY t.tenggat";
        List<Tugas> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Tugas t = new Tugas(rs.getInt("id"), rs.getString("judul"),
                        rs.getString("mata_kuliah"),
                        LocalDateTime.parse(rs.getString("tenggat")),
                        Tugas.Prioritas.valueOf(rs.getString("prioritas")),
                        rs.getInt("selesai") == 1);
                t.setTotalBiaya(rs.getLong("biaya"));
                hasil.add(t);
            }
        }
        return hasil;
    }

    public void insert(Tugas t) throws SQLException {
        String sql = "INSERT INTO tugas (judul, mata_kuliah, tenggat, prioritas, selesai) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, t);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) t.setId(keys.getInt(1));
            }
        }
    }

    public void update(Tugas t) throws SQLException {
        String sql = "UPDATE tugas SET judul = ?, mata_kuliah = ?, tenggat = ?, "
                + "prioritas = ?, selesai = ? WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, t);
            ps.setInt(6, t.getId());
            ps.executeUpdate();
        }
    }

    public void setSelesai(int id, boolean selesai) throws SQLException {
        String sql = "UPDATE tugas SET selesai = ? WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, selesai ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Transaksi terkait tidak ikut terhapus; tugas_id-nya menjadi kosong (ON DELETE SET NULL). */
    public void delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tugas WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void isiParameter(PreparedStatement ps, Tugas t) throws SQLException {
        ps.setString(1, t.getJudul());
        ps.setString(2, t.getMataKuliah());
        ps.setString(3, t.getTenggat().toString());
        ps.setString(4, t.getPrioritas().name());
        ps.setInt(5, t.isSelesai() ? 1 : 0);
    }
}
