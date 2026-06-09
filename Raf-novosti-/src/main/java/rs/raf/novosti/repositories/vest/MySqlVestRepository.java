package rs.raf.novosti.repositories.vest;

import rs.raf.novosti.config.DatabaseConfig;
import rs.raf.novosti.entities.Vest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MySqlVestRepository implements VestRepository {

    @Override
    public List<Vest> findAll(int page, int pageSize) {
        List<Vest> vesti = new ArrayList<>();
        String sql = "SELECT * FROM vesti ORDER BY datum_objave DESC LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, (page - 1) * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vesti.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vesti;
    }

    @Override
    public List<Vest> findByKategorija(Integer kategorijaId, int page, int pageSize) {
        List<Vest> vesti = new ArrayList<>();
        String sql = "SELECT * FROM vesti WHERE kategorija_id = ? ORDER BY datum_objave DESC LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kategorijaId);
            ps.setInt(2, pageSize);
            ps.setInt(3, (page - 1) * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vesti.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vesti;
    }

    @Override
    public List<Vest> search(String query, int page, int pageSize) {
        List<Vest> vesti = new ArrayList<>();
        String sql = "SELECT * FROM vesti WHERE naslov LIKE ? OR tekst LIKE ? ORDER BY datum_objave DESC LIMIT ? OFFSET ?";
        String like = "%" + query + "%";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setInt(3, pageSize);
            ps.setInt(4, (page - 1) * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vesti.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vesti;
    }

    @Override
    public List<Vest> findTopByPosete(int limit, int daysBack) {
        List<Vest> vesti = new ArrayList<>();
        String sql = "SELECT * FROM vesti WHERE datum_objave >= NOW() - INTERVAL ? DAY ORDER BY broj_poseta DESC LIMIT ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, daysBack);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vesti.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vesti;
    }

    @Override
    public List<Vest> findTopByReakcije(int limit) {
        List<Vest> vesti = new ArrayList<>();

        String sql =
                "SELECT v.*, COUNT(rv.id) AS reakcije " +
                        "FROM vesti v " +
                        "LEFT JOIN reakcije_vesti rv ON v.id = rv.vest_id " +
                        "GROUP BY v.id " +
                        "ORDER BY reakcije DESC " +
                        "LIMIT ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vesti.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return vesti;
    }
    @Override
    public Vest findById(Integer id) {
        String sql =
                "SELECT v.*, k.ime, k.prezime " +
                        "FROM vesti v " +
                        "JOIN korisnici k ON v.autor_id = k.id " +
                        "WHERE v.id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Vest save(Vest vest) {
        String sql = "INSERT INTO vesti (naslov, tekst, datum_objave, broj_poseta, kategorija_id, autor_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, vest.getNaslov());
            ps.setString(2, vest.getTekst());
            ps.setTimestamp(3, vest.getDatumObjave() != null ? Timestamp.valueOf(vest.getDatumObjave()) : null);
            ps.setInt(4, vest.getBrojPoseta() != null ? vest.getBrojPoseta() : 0);
            ps.setInt(5, vest.getKategorijaId());
            ps.setInt(6, vest.getAutorId());
            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    vest.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vest;
    }

    @Override
    public Vest update(Vest vest) {
        String sql = "UPDATE vesti SET naslov = ?, tekst = ?, datum_objave = ?, broj_poseta = ?, kategorija_id = ?, autor_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vest.getNaslov());
            ps.setString(2, vest.getTekst());
            ps.setTimestamp(3, vest.getDatumObjave() != null ? Timestamp.valueOf(vest.getDatumObjave()) : null);
            ps.setInt(4, vest.getBrojPoseta() != null ? vest.getBrojPoseta() : 0);
            ps.setInt(5, vest.getKategorijaId());
            ps.setInt(6, vest.getAutorId());
            ps.setInt(7, vest.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vest;
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM vesti WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void incrementPosete(Integer id) {
        String sql = "UPDATE vesti SET broj_poseta = broj_poseta + 1 WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM vesti";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int countByKategorija(Integer kategorijaId) {
        String sql = "SELECT COUNT(*) FROM vesti WHERE kategorija_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kategorijaId);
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
    public int countSearch(String query) {
        String sql = "SELECT COUNT(*) FROM vesti WHERE naslov LIKE ? OR tekst LIKE ?";
        String like = "%" + query + "%";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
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
    public List<Vest> findByTag(String naziv, int page, int pageSize) {
        List<Vest> vesti = new ArrayList<>();
        String sql = "SELECT v.* FROM vesti v " +
                     "JOIN vest_tag vt ON v.id = vt.vest_id " +
                     "JOIN tagovi t ON vt.tag_id = t.id " +
                     "WHERE t.naziv = ? ORDER BY v.datum_objave DESC LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, naziv);
            ps.setInt(2, pageSize);
            ps.setInt(3, (page - 1) * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vesti.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vesti;
    }

    @Override
    public boolean existsPoseta(Integer vestId, String sessionId) {
        String sql = "SELECT COUNT(*) FROM posete_vesti WHERE vest_id = ? AND session_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vestId);
            ps.setString(2, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void savePoseta(Integer vestId, String sessionId) {
        String sql = "INSERT IGNORE INTO posete_vesti (vest_id, session_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vestId);
            ps.setString(2, sessionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Vest mapRow(ResultSet rs) throws SQLException {
        Vest v = new Vest();
        v.setId(rs.getInt("id"));
        v.setNaslov(rs.getString("naslov"));
        v.setTekst(rs.getString("tekst"));
        Timestamp ts = rs.getTimestamp("datum_objave");
        if (ts != null) {
            v.setDatumObjave(ts.toLocalDateTime());
        }
        v.setBrojPoseta(rs.getInt("broj_poseta"));
        v.setKategorijaId(rs.getInt("kategorija_id"));
        v.setAutorId(rs.getInt("autor_id"));
        try {
            v.setImeAutora(rs.getString("ime"));
            v.setPrezimeAutora(rs.getString("prezime"));
        } catch (Exception ignored) {
        }
        return v;
    }

}
