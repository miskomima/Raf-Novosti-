package rs.raf.novosti.repositories.tag;

import rs.raf.novosti.config.DatabaseConfig;
import rs.raf.novosti.entities.Tag;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySqlTagRepository implements TagRepository {

    @Override
    public List<Tag> findByVestId(Integer vestId) {
        List<Tag> tagovi = new ArrayList<>();
        String sql = "SELECT t.* FROM tagovi t JOIN vest_tag vt ON t.id = vt.tag_id WHERE vt.vest_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tagovi.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tagovi;
    }

    @Override
    public void saveTagsForVest(Integer vestId, List<String> tagovi) {
        String findTag = "SELECT id FROM tagovi WHERE naziv = ?";
        String insertTag = "INSERT INTO tagovi (naziv) VALUES (?)";
        String insertLink = "INSERT INTO vest_tag (vest_id, tag_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection()) {
            for (String naziv : tagovi) {
                int tagId = -1;
                try (PreparedStatement ps = conn.prepareStatement(findTag)) {
                    ps.setString(1, naziv);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tagId = rs.getInt("id");
                        }
                    }
                }
                if (tagId == -1) {
                    try (PreparedStatement ps = conn.prepareStatement(insertTag, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, naziv);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) {
                                tagId = keys.getInt(1);
                            }
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(insertLink)) {
                    ps.setInt(1, vestId);
                    ps.setInt(2, tagId);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteTagsForVest(Integer vestId) {
        String sql = "DELETE FROM vest_tag WHERE vest_id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vestId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Tag mapRow(ResultSet rs) throws SQLException {
        Tag t = new Tag();
        t.setId(rs.getInt("id"));
        t.setNaziv(rs.getString("naziv"));
        return t;
    }
}
