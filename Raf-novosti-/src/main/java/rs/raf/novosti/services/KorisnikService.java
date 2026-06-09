package rs.raf.novosti.services;

import rs.raf.novosti.entities.Korisnik;
import rs.raf.novosti.repositories.korisnik.KorisnikRepository;

import javax.inject.Inject;
import java.util.List;

public class KorisnikService {

    @Inject
    private KorisnikRepository korisnikRepository;

    public List<Korisnik> findAll() {
        return korisnikRepository.findAll();
    }

    public Korisnik findById(Integer id) {
        return korisnikRepository.findById(id);
    }

    public Korisnik findByEmail(String email) {
        return korisnikRepository.findByEmail(email);
    }

    public boolean existsByEmail(String email) {
        return korisnikRepository.existsByEmail(email);
    }

    public Korisnik save(Korisnik korisnik) {
        return korisnikRepository.save(korisnik);
    }

    public Korisnik update(Korisnik korisnik) {
        return korisnikRepository.update(korisnik);
    }

    public void delete(Integer id) {
        korisnikRepository.delete(id);
    }
}
