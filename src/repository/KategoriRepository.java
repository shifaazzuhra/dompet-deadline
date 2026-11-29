package repository;

import model.Kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class KategoriRepository {

    public List<Kategori> findAll() throws SQLException {
        List<Kategori> hasil = new ArrayList<>();
        String sql = "SELECT id, nama, jenis FROM kategori ORDER BY jenis, nama";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Kategori(rs.getInt("id"), rs.getString("nama"),
                        Kategori.Jenis.valueOf(rs.getString("jenis"))));
            }
        }
        return hasil;
    }

    public Kategori insert(String nama, Kategori.Jenis jenis) throws SQLException {
        String sql = "INSERT INTO kategori (nama, jenis) VALUES (?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, jenis.name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Kategori(keys.getInt(1), nama, jenis);
            }
        }
    }
}
