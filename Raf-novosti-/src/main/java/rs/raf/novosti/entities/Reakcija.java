package rs.raf.novosti.entities;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

public class Reakcija {

    private Integer id;
    private TipReakcije tip;
    private Integer vestId;
    private Integer komentarId;

    @NotNull
    @NotEmpty
    private String sessionId;

    public Reakcija() {}

    public Reakcija(Integer id, TipReakcije tip, Integer vestId, Integer komentarId, String sessionId) {
        this.id = id;
        this.tip = tip;
        this.vestId = vestId;
        this.komentarId = komentarId;
        this.sessionId = sessionId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public TipReakcije getTip() { return tip; }
    public void setTip(TipReakcije tip) { this.tip = tip; }

    public Integer getVestId() { return vestId; }
    public void setVestId(Integer vestId) { this.vestId = vestId; }

    public Integer getKomentarId() { return komentarId; }
    public void setKomentarId(Integer komentarId) { this.komentarId = komentarId; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
