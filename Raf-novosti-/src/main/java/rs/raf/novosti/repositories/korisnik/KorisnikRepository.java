package rs.raf.novosti.repositories.korisnik;

import rs.raf.novosti.entities.Korisnik;

import java.util.List;

public interface KorisnikRepository {

    List<Korisnik> findAll();

    Korisnik findById(Integer id);

    Korisnik findByEmail(String email);

    boolean existsByEmail(String email);

    Korisnik save(Korisnik korisnik);

    Korisnik update(Korisnik korisnik);

    void delete(Integer id);
}
