package rs.raf.novosti.services;

import rs.raf.novosti.entities.Reakcija;
import rs.raf.novosti.entities.TipReakcije;
import rs.raf.novosti.repositories.reakcija.ReakcijaRepository;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;

public class ReakcijaService {

    @Inject
    private ReakcijaRepository reakcijaRepository;

    public Reakcija save(Reakcija reakcija) {
        return reakcijaRepository.save(reakcija);
    }

    public Reakcija findReakcija(Integer vestId, Integer komentarId, String sessionId) {
        return reakcijaRepository.findReakcija(vestId, komentarId, sessionId);
    }

    public int countByVestIdAndTip(Integer vestId, TipReakcije tip) {
        return reakcijaRepository.countByVestIdAndTip(vestId, tip);
    }

    public int countByKomentarIdAndTip(Integer komentarId, TipReakcije tip) {
        return reakcijaRepository.countByKomentarIdAndTip(komentarId, tip);
    }

    public Map<String, Integer> getCounts(Integer id, String type) {
        Map<String, Integer> counts = new HashMap<>();
        if ("vest".equals(type)) {
            counts.put("like", reakcijaRepository.countByVestIdAndTip(id, TipReakcije.LIKE));
            counts.put("dislike", reakcijaRepository.countByVestIdAndTip(id, TipReakcije.DISLIKE));
        } else {
            counts.put("like", reakcijaRepository.countByKomentarIdAndTip(id, TipReakcije.LIKE));
            counts.put("dislike", reakcijaRepository.countByKomentarIdAndTip(id, TipReakcije.DISLIKE));
        }
        return counts;
    }
    public void react(Integer targetId, String sessionId, String tip, String tablePrefix) {
        Reakcija reakcija = new Reakcija();

        reakcija.setSessionId(sessionId);
        reakcija.setTip(TipReakcije.valueOf(tip));

        if ("vest".equals(tablePrefix)) {
            reakcija.setVestId(targetId);
            reakcija.setKomentarId(null);
        } else {
            reakcija.setVestId(null);
            reakcija.setKomentarId(targetId);
        }

        reakcijaRepository.save(reakcija);
    }

    public String getUserReakcija(Integer id, String sessionId, String type) {
        Reakcija r;
        if ("vest".equals(type)) {
            r = reakcijaRepository.findReakcija(id, null, sessionId);
        } else {
            r = reakcijaRepository.findReakcija(null, id, sessionId);
        }
        return r != null ? r.getTip().name() : null;
    }
}
