package rs.raf.novosti.repositories.tag;

import rs.raf.novosti.entities.Tag;

import java.util.List;

public interface TagRepository {

    List<Tag> findByVestId(Integer vestId);

    void saveTagsForVest(Integer vestId, List<String> tagovi);

    void deleteTagsForVest(Integer vestId);
}
