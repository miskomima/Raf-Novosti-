package rs.raf.novosti.services;

import rs.raf.novosti.entities.Komentar;
import rs.raf.novosti.repositories.komentar.KomentarRepository;

import javax.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;

public class KomentarService {

    @Inject
    private KomentarRepository komentarRepository;

    public List<Komentar> findByVestId(Integer vestId) {
        return komentarRepository.findByVestId(vestId);
    }

    public Komentar save(Komentar k) {
        k.setDatum(LocalDateTime.now());
        return komentarRepository.save(k);
    }

    public void delete(Integer id) {
        komentarRepository.delete(id);
    }
}
