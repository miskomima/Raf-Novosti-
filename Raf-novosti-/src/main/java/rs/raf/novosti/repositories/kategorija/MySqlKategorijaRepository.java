package rs.raf.novosti.repositories.kategorija;

import rs.raf.novosti.config.DatabaseConfig;
import rs.raf.novosti.entities.Kategorija;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySqlKategorijaRepository implements KategorijaRepository {

    @Override
    public List<Kategorija> findAll() {
        List<Kategorija> lista = new ArrayList<>();
        String sql = "SELECT * FROM kategorije";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    @Override
    public Kategorija findById(Integer id) {
        String sql = "SELECT * FROM kategorije WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public Kategorija save(Kategorija kategorija) {
        String sql = "INSERT INTO kategorije (naziv, opis) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kategorija.getNaziv());
            ps.setString(2, kategorija.getOpis());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) kategorija.setId(keys.getInt(1));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return kategorija;
    }

    @Override
    public Kategorija update(Kategorija kategorija) {
        String sql = "UPDATE kategorije SET naziv = ?, opis = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kategorija.getNaziv());
            ps.setString(2, kategorija.getOpis());
            ps.setInt(3, kategorija.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        return kategorija;
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM kategorije WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public boolean hasVesti(Integer id) {
        String sql = "SELECT COUNT(*) FROM vesti WHERE kategorija_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    @Override
    public boolean existsByNaziv(String naziv) {
        String sql = "SELECT COUNT(*) FROM kategorije WHERE naziv = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, naziv);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Kategorija mapRow(ResultSet rs) throws SQLException {
        Kategorija k = new Kategorija();
        k.setId(rs.getInt("id"));
        k.setNaziv(rs.getString("naziv"));
        k.setOpis(rs.getString("opis"));
        return k;
    }
}
