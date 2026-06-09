package rs.raf.novosti.repositories.kategorija;

import rs.raf.novosti.entities.Kategorija;
import java.util.List;

public interface KategorijaRepository {
    List<Kategorija> findAll();
    Kategorija findById(Integer id);
    Kategorija save(Kategorija kategorija);
    Kategorija update(Kategorija kategorija);
    void delete(Integer id);
    boolean hasVesti(Integer id);
    boolean existsByNaziv(String naziv);
}
