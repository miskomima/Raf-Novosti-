package rs.raf.novosti.repositories.vest;

import rs.raf.novosti.entities.Vest;

import java.util.List;

public interface VestRepository {

    List<Vest> findAll(int page, int pageSize);

    List<Vest> findByKategorija(Integer kategorijaId, int page, int pageSize);

    List<Vest> search(String query, int page, int pageSize);

    List<Vest> findTopByPosete(int limit, int daysBack);

    Vest findById(Integer id);

    Vest save(Vest vest);

    Vest update(Vest vest);

    void delete(Integer id);

    void incrementPosete(Integer id);

    int count();

    int countByKategorija(Integer kategorijaId);

    int countSearch(String query);

    List<Vest> findByTag(String naziv, int page, int pageSize);

    boolean existsPoseta(Integer vestId, String sessionId);

    void savePoseta(Integer vestId, String sessionId);
    List<Vest> findTopByReakcije(int limit);
}
