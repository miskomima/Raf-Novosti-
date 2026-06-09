package rs.raf.novosti.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public class Vest {

    private Integer id;

    @NotNull
    @NotEmpty
    private String naslov;

    @NotNull
    @NotEmpty
    private String tekst;

    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime datumObjave;
    private Integer brojPoseta;
    private Integer kategorijaId;
    private Integer autorId;
    private List<Tag> tagovi;
    private String imeAutora;
    private String prezimeAutora;

    public String getImeAutora() {
        return imeAutora;
    }

    public void setImeAutora(String imeAutora) {
        this.imeAutora = imeAutora;
    }

    public String getPrezimeAutora() {
        return prezimeAutora;
    }

    public void setPrezimeAutora(String prezimeAutora) {
        this.prezimeAutora = prezimeAutora;
    }

    public Vest() {}

    public List<Tag> getTagovi() {
        return tagovi;
    }

    public void setTagovi(List<Tag> tagovi) {
        this.tagovi = tagovi;
    }

    public Vest(Integer id, String naslov, String tekst, LocalDateTime datumObjave, Integer brojPoseta, Integer kategorijaId, Integer autorId, List<Tag> tagovi) {
        this.id = id;
        this.naslov = naslov;
        this.tekst = tekst;
        this.datumObjave = datumObjave;
        this.brojPoseta = brojPoseta;
        this.kategorijaId = kategorijaId;
        this.autorId = autorId;
        this.tagovi = tagovi;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNaslov() { return naslov; }
    public void setNaslov(String naslov) { this.naslov = naslov; }

    public String getTekst() { return tekst; }
    public void setTekst(String tekst) { this.tekst = tekst; }

    public LocalDateTime getDatumObjave() { return datumObjave; }
    public void setDatumObjave(LocalDateTime datumObjave) { this.datumObjave = datumObjave; }

    public Integer getBrojPoseta() { return brojPoseta; }
    public void setBrojPoseta(Integer brojPoseta) { this.brojPoseta = brojPoseta; }

    public Integer getKategorijaId() { return kategorijaId; }
    public void setKategorijaId(Integer kategorijaId) { this.kategorijaId = kategorijaId; }

    public Integer getAutorId() { return autorId; }
    public void setAutorId(Integer autorId) { this.autorId = autorId; }
}
