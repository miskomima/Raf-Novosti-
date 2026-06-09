package rs.raf.novosti.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class Komentar {

    private Integer id;

    @NotNull
    @NotEmpty
    private String imeAutora;

    @NotNull
    @NotEmpty
    private String tekst;

    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime datum;
    private Integer vestId;

    public Komentar() {}

    public Komentar(Integer id, String imeAutora, String tekst, LocalDateTime datum, Integer vestId) {
        this.id = id;
        this.imeAutora = imeAutora;
        this.tekst = tekst;
        this.datum = datum;
        this.vestId = vestId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getImeAutora() { return imeAutora; }
    public void setImeAutora(String imeAutora) { this.imeAutora = imeAutora; }

    public String getTekst() { return tekst; }
    public void setTekst(String tekst) { this.tekst = tekst; }

    public LocalDateTime getDatum() { return datum; }
    public void setDatum(LocalDateTime datum) { this.datum = datum; }

    public Integer getVestId() { return vestId; }
    public void setVestId(Integer vestId) { this.vestId = vestId; }
}
