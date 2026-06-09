package rs.raf.novosti.requests;

import java.time.LocalDateTime;
import java.util.List;

public class VestRequest {

    private String naslov;
    private String tekst;
    private LocalDateTime datumObjave;
    private Integer kategorijaId;
    private Integer autorId;
    private List<String> tagovi;

    public VestRequest() {}

    public String getNaslov() { return naslov; }
    public void setNaslov(String naslov) { this.naslov = naslov; }

    public String getTekst() { return tekst; }
    public void setTekst(String tekst) { this.tekst = tekst; }

    public LocalDateTime getDatumObjave() { return datumObjave; }
    public void setDatumObjave(LocalDateTime datumObjave) { this.datumObjave = datumObjave; }

    public Integer getKategorijaId() { return kategorijaId; }
    public void setKategorijaId(Integer kategorijaId) { this.kategorijaId = kategorijaId; }

    public Integer getAutorId() { return autorId; }
    public void setAutorId(Integer autorId) { this.autorId = autorId; }

    public List<String> getTagovi() { return tagovi; }
    public void setTagovi(List<String> tagovi) { this.tagovi = tagovi; }
}
