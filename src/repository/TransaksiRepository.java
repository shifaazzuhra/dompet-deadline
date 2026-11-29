package repository;

import model.Kategori;
import model.Transaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiRepository {

    public List<Transaksi> findAll() throws SQLException {
        String sql = "SELECT x.id, x.tanggal, x.jumlah, x.kategori_id, x.tugas_id, x.catatan, "
                + "k.nama AS kategori_nama, k.jenis AS jenis, t.judul AS tugas_judul "
                + "FROM transaksi x "
                + "JOIN kategori k ON k.id = x.kategori_id "
                + "LEFT JOIN tugas t ON t.id = x.tugas_id "
                + "ORDER BY x.tanggal DESC, x.id DESC";
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int tugasId = rs.getInt("tugas_id");
                Integer tugasIdBoleh = rs.wasNull() ? null : tugasId;
                Transaksi x = new Transaksi(rs.getInt("id"),
                        LocalDate.parse(rs.getString("tanggal")),
                        rs.getLong("jumlah"), rs.getInt("kategori_id"),
                        tugasIdBoleh, rs.getString("catatan"));
                x.setInfoTampilan(rs.getString("kategori_nama"),
                        Kategori.Jenis.valueOf(rs.getString("jenis")),
                        rs.getString("tugas_judul"));
                hasil.add(x);
            }
        }
        return hasil;
    }

    public void insert(Transaksi x) throws SQLException {
        String sql = "INSERT INTO transaksi (tanggal, jumlah, kategori_id, tugas_id, catatan) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, x);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) x.setId(keys.getInt(1));
            }
        }
    }

    public void update(Transaksi x) throws SQLException {
        String sql = "UPDATE transaksi SET tanggal = ?, jumlah = ?, kategori_id = ?, "
                + "tugas_id = ?, catatan = ? WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, x);
            ps.setInt(6, x.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM transaksi WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void isiParameter(PreparedStatement ps, Transaksi x) throws SQLException {
        ps.setString(1, x.getTanggal().toString());
        ps.setLong(2, x.getJumlah());
        ps.setInt(3, x.getKategoriId());
        if (x.getTugasId() == null) ps.setNull(4, Types.INTEGER);
        else ps.setInt(4, x.getTugasId());
        ps.setString(5, x.getCatatan());
    }
}
