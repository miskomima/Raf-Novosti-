package rs.raf.novosti.repositories.komentar;

import rs.raf.novosti.config.DatabaseConfig;
import rs.raf.novosti.entities.Komentar;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MySqlKomentarRepository implements KomentarRepository {

    @Override
    public List<Komentar> findByVestId(Integer vestId) {
        List<Komentar> komentari = new ArrayList<>();
        String sql = "SELECT * FROM komentari WHERE vest_id = ? ORDER BY datum DESC";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    komentari.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return komentari;
    }

    @Override
    public Komentar save(Komentar komentar) {
        String sql = "INSERT INTO komentari (ime_autora, tekst, datum, vest_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, komentar.getImeAutora());
            ps.setString(2, komentar.getTekst());
            ps.setTimestamp(3, komentar.getDatum() != null ? Timestamp.valueOf(komentar.getDatum()) : null);
            ps.setInt(4, komentar.getVestId());
            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    komentar.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return komentar;
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM komentari WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Komentar mapRow(ResultSet rs) throws SQLException {
        Komentar k = new Komentar();
        k.setId(rs.getInt("id"));
        k.setImeAutora(rs.getString("ime_autora"));
        k.setTekst(rs.getString("tekst"));
        Timestamp ts = rs.getTimestamp("datum");
        if (ts != null) {
            k.setDatum(ts.toLocalDateTime());
        }
        k.setVestId(rs.getInt("vest_id"));
        return k;
    }
}
