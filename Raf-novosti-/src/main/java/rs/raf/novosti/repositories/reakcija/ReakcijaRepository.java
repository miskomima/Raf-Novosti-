package rs.raf.novosti.repositories.reakcija;

import rs.raf.novosti.entities.Reakcija;
import rs.raf.novosti.entities.TipReakcije;

public interface ReakcijaRepository {

    Reakcija save(Reakcija reakcija);

    Reakcija findReakcija(Integer vestId, Integer komentarId, String sessionId);

    int countByVestIdAndTip(Integer vestId, TipReakcije tip);

    int countByKomentarIdAndTip(Integer komentarId, TipReakcije tip);
}
