package rs.raf.novosti.repositories.korisnik;

import rs.raf.novosti.config.DatabaseConfig;
import rs.raf.novosti.entities.Korisnik;
import rs.raf.novosti.entities.StatusKorisnika;
import rs.raf.novosti.entities.TipKorisnika;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySqlKorisnikRepository implements KorisnikRepository {

    @Override
    public List<Korisnik> findAll() {
        List<Korisnik> korisnici = new ArrayList<>();
        String sql = "SELECT * FROM korisnici";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                korisnici.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return korisnici;
    }

    @Override
    public Korisnik findById(Integer id) {
        String sql = "SELECT * FROM korisnici WHERE id = ?";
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
    public Korisnik findByEmail(String email) {
        String sql = "SELECT * FROM korisnici WHERE email = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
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
    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM korisnici WHERE email = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Korisnik save(Korisnik korisnik) {
        String sql = "INSERT INTO korisnici (ime, prezime, email, lozinka, tip, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, korisnik.getIme());
            ps.setString(2, korisnik.getPrezime());
            ps.setString(3, korisnik.getEmail());
            ps.setString(4, korisnik.getLozinka());
            ps.setString(5, korisnik.getTip().name());
            ps.setString(6, korisnik.getStatus().name());
            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    korisnik.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return korisnik;
    }

    @Override
    public Korisnik update(Korisnik korisnik) {
        String sql = "UPDATE korisnici SET ime = ?, prezime = ?, email = ?, lozinka = ?, tip = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, korisnik.getIme());
            ps.setString(2, korisnik.getPrezime());
            ps.setString(3, korisnik.getEmail());
            ps.setString(4, korisnik.getLozinka());
            ps.setString(5, korisnik.getTip().name());
            ps.setString(6, korisnik.getStatus().name());
            ps.setInt(7, korisnik.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return korisnik;
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM korisnici WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Korisnik mapRow(ResultSet rs) throws SQLException {
        Korisnik k = new Korisnik();
        k.setId(rs.getInt("id"));
        k.setIme(rs.getString("ime"));
        k.setPrezime(rs.getString("prezime"));
        k.setEmail(rs.getString("email"));
        k.setLozinka(rs.getString("lozinka"));
        k.setTip(TipKorisnika.valueOf(rs.getString("tip")));
        k.setStatus(StatusKorisnika.valueOf(rs.getString("status")));
        return k;
    }
}
