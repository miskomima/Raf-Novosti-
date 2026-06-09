package rs.raf.novosti.entities;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

public class Tag {

    private Integer id;

    @NotNull
    @NotEmpty
    private String naziv;

    public Tag() {}

    public Tag(Integer id, String naziv) {
        this.id = id;
        this.naziv = naziv;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }
}
