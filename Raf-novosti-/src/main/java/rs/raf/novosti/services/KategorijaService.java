package rs.raf.novosti.services;

import rs.raf.novosti.entities.Kategorija;
import rs.raf.novosti.repositories.kategorija.KategorijaRepository;

import javax.inject.Inject;
import java.util.List;

public class KategorijaService {

    @Inject
    private KategorijaRepository kategorijaRepository;

    public List<Kategorija> findAll() {
        return kategorijaRepository.findAll();
    }

    public Kategorija findById(Integer id) {
        return kategorijaRepository.findById(id);
    }

    public Kategorija save(Kategorija kategorija) {
        return kategorijaRepository.save(kategorija);
    }

    public Kategorija update(Kategorija kategorija) {
        return kategorijaRepository.update(kategorija);
    }

    public void delete(Integer id) {
        if (kategorijaRepository.hasVesti(id)) {
            throw new RuntimeException("Ne mozete obrisati kategoriju koja ima vesti");
        }
        kategorijaRepository.delete(id);
    }
}
