package rs.raf.novosti.services;

import rs.raf.novosti.entities.Vest;
import rs.raf.novosti.repositories.tag.TagRepository;
import rs.raf.novosti.repositories.vest.VestRepository;

import javax.inject.Inject;
import java.util.List;

public class VestService {

    @Inject
    private VestRepository vestRepository;

    @Inject
    private TagRepository tagRepository;

    public List<Vest> findAll(int page, int size) {
        return vestRepository.findAll(page, size);
    }

    public Vest findById(Integer id) {
        Vest vest = vestRepository.findById(id);

        if (vest != null) {
            vest.setTagovi(tagRepository.findByVestId(id));
        }

        return vest;
    }

    public List<Vest> findByKategorija(Integer katId, int page, int size) {
        return vestRepository.findByKategorija(katId, page, size);
    }

    public List<Vest> search(String q, int page, int size) {
        return vestRepository.search(q, page, size);
    }

    public List<Vest> findTopByPosete(int limit, int daysBack) {
        return vestRepository.findTopByPosete(limit, daysBack);
    }
    public List<Vest> findTopByReakcije(int limit) {
        return vestRepository.findTopByReakcije(limit);
    }

    public Vest save(Vest vest, List<String> tagovi) {
        Vest saved = vestRepository.save(vest);
        if (tagovi != null && !tagovi.isEmpty()) {
            tagRepository.saveTagsForVest(saved.getId(), tagovi);
        }
        return saved;
    }

    public Vest update(Vest vest, List<String> tagovi) {
        Vest updated = vestRepository.update(vest);
        tagRepository.deleteTagsForVest(updated.getId());
        if (tagovi != null && !tagovi.isEmpty()) {
            tagRepository.saveTagsForVest(updated.getId(), tagovi);
        }
        return updated;
    }

    public void delete(Integer id) {
        tagRepository.deleteTagsForVest(id);
        vestRepository.delete(id);
    }

    public void registerPoseta(Integer vestId, String sessionId) {
        if (!vestRepository.existsPoseta(vestId, sessionId)) {
            vestRepository.savePoseta(vestId, sessionId);
            vestRepository.incrementPosete(vestId);
        }
    }

    public int count() {
        return vestRepository.count();
    }

    public int countByKategorija(Integer katId) {
        return vestRepository.countByKategorija(katId);
    }

    public int countSearch(String q) {
        return vestRepository.countSearch(q);
    }

    public List<Vest> findVestiByTag(String naziv, int page, int size) {
        return vestRepository.findByTag(naziv, page, size);
    }
}
