package rs.raf.novosti;

import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;
import rs.raf.novosti.repositories.korisnik.KorisnikRepository;
import rs.raf.novosti.repositories.korisnik.MySqlKorisnikRepository;
import rs.raf.novosti.repositories.komentar.KomentarRepository;
import rs.raf.novosti.repositories.komentar.MySqlKomentarRepository;
import rs.raf.novosti.repositories.reakcija.MySqlReakcijaRepository;
import rs.raf.novosti.repositories.reakcija.ReakcijaRepository;
import rs.raf.novosti.repositories.tag.MySqlTagRepository;
import rs.raf.novosti.repositories.tag.TagRepository;
import rs.raf.novosti.repositories.kategorija.KategorijaRepository;
import rs.raf.novosti.repositories.kategorija.MySqlKategorijaRepository;
import rs.raf.novosti.repositories.vest.MySqlVestRepository;
import rs.raf.novosti.repositories.vest.VestRepository;
import rs.raf.novosti.services.KategorijaService;
import rs.raf.novosti.services.KomentarService;
import rs.raf.novosti.services.KorisnikService;
import rs.raf.novosti.services.ReakcijaService;
import rs.raf.novosti.services.VestService;

import javax.inject.Singleton;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/api")
public class RafNovostiApplication extends ResourceConfig {

    public RafNovostiApplication() {
        AbstractBinder binder = new AbstractBinder() {
            @Override
            protected void configure() {
                bind(MySqlKorisnikRepository.class).to(KorisnikRepository.class).in(Singleton.class);
                bind(MySqlVestRepository.class).to(VestRepository.class).in(Singleton.class);
                bind(MySqlKomentarRepository.class).to(KomentarRepository.class).in(Singleton.class);
                bind(MySqlTagRepository.class).to(TagRepository.class).in(Singleton.class);
                bind(MySqlReakcijaRepository.class).to(ReakcijaRepository.class).in(Singleton.class);

                bind(KorisnikService.class).to(KorisnikService.class).in(Singleton.class);
                bind(VestService.class).to(VestService.class).in(Singleton.class);
                bind(KomentarService.class).to(KomentarService.class).in(Singleton.class);
                bind(ReakcijaService.class).to(ReakcijaService.class).in(Singleton.class);
                bind(MySqlKategorijaRepository.class).to(KategorijaRepository.class).in(Singleton.class);
                bind(KategorijaService.class).to(KategorijaService.class).in(Singleton.class);
            }
        };
        register(binder);
        property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);
        packages("rs.raf.novosti.resources", "rs.raf.novosti.filters");
    }
}
