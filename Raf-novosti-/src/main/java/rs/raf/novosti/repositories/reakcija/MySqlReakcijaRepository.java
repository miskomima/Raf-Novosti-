package rs.raf.novosti.repositories.reakcija;

import rs.raf.novosti.config.DatabaseConfig;
import rs.raf.novosti.entities.Reakcija;
import rs.raf.novosti.entities.TipReakcije;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MySqlReakcijaRepository implements ReakcijaRepository {

    @Override
    public Reakcija save(Reakcija reakcija) {
        Reakcija existing = findReakcija(
                reakcija.getVestId(),
                reakcija.getKomentarId(),
                reakcija.getSessionId()
        );

        boolean zaVest = reakcija.getVestId() != null;

        if (existing != null) {
            String sql = zaVest
                    ? "UPDATE reakcije_vesti SET tip = ? WHERE id = ?"
                    : "UPDATE reakcije_komentara SET tip = ? WHERE id = ?";

            try (Connection conn = DatabaseConfig.getInstance().getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, reakcija.getTip().name());
                ps.setInt(2, existing.getId());
                ps.executeUpdate();

            } catch (SQLException e) {
                e.printStackTrace();
            }

            reakcija.setId(existing.getId());

        } else {
            String sql = zaVest
                    ? "INSERT INTO reakcije_vesti (vest_id, session_id, tip) VALUES (?, ?, ?)"
                    : "INSERT INTO reakcije_komentara (komentar_id, session_id, tip) VALUES (?, ?, ?)";

            try (Connection conn = DatabaseConfig.getInstance().getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                if (zaVest) {
                    ps.setInt(1, reakcija.getVestId());
                } else {
                    ps.setInt(1, reakcija.getKomentarId());
                }

                ps.setString(2, reakcija.getSessionId());
                ps.setString(3, reakcija.getTip().name());

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        reakcija.setId(keys.getInt(1));
                    }
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return reakcija;
    }

    @Override
    public Reakcija findReakcija(Integer vestId, Integer komentarId, String sessionId) {
        boolean zaVest = vestId != null;

        String sql = zaVest
                ? "SELECT * FROM reakcije_vesti WHERE vest_id = ? AND session_id = ?"
                : "SELECT * FROM reakcije_komentara WHERE komentar_id = ? AND session_id = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (zaVest) {
                ps.setInt(1, vestId);
            } else {
                ps.setInt(1, komentarId);
            }

            ps.setString(2, sessionId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Reakcija r = new Reakcija();

                    r.setId(rs.getInt("id"));
                    r.setTip(TipReakcije.valueOf(rs.getString("tip")));
                    r.setSessionId(rs.getString("session_id"));

                    if (zaVest) {
                        r.setVestId(rs.getInt("vest_id"));
                        r.setKomentarId(null);
                    } else {
                        r.setVestId(null);
                        r.setKomentarId(rs.getInt("komentar_id"));
                    }

                    return r;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public int countByVestIdAndTip(Integer vestId, TipReakcije tip) {
        String sql = "SELECT COUNT(*) FROM reakcije_vesti WHERE vest_id = ? AND tip = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, vestId);
            ps.setString(2, tip.name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    @Override
    public int countByKomentarIdAndTip(Integer komentarId, TipReakcije tip) {
        String sql = "SELECT COUNT(*) FROM reakcije_komentara WHERE komentar_id = ? AND tip = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, komentarId);
            ps.setString(2, tip.name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}