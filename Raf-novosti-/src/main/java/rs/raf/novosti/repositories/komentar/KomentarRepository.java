package rs.raf.novosti.repositories.komentar;

import rs.raf.novosti.entities.Komentar;

import java.util.List;

public interface KomentarRepository {

    List<Komentar> findByVestId(Integer vestId);

    Komentar save(Komentar komentar);

    void delete(Integer id);
}
