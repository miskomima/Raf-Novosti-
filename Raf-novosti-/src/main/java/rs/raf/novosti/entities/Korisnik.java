package rs.raf.novosti.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Korisnik {

    private Integer id;

    @NotNull
    @NotEmpty
    private String ime;

    @NotNull
    @NotEmpty
    private String prezime;

    @NotNull
    @NotEmpty
    private String email;

    @NotNull
    @NotEmpty
    private String lozinka;

    private TipKorisnika tip;

    private StatusKorisnika status;

    public Korisnik() {}

    public Korisnik(Integer id, String ime, String prezime, String email, String lozinka, TipKorisnika tip, StatusKorisnika status) {
        this.id = id;
        this.ime = ime;
        this.prezime = prezime;
        this.email = email;
        this.lozinka = lozinka;
        this.tip = tip;
        this.status = status;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getIme() { return ime; }
    public void setIme(String ime) { this.ime = ime; }

    public String getPrezime() { return prezime; }
    public void setPrezime(String prezime) { this.prezime = prezime; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getLozinka() { return lozinka; }
    public void setLozinka(String lozinka) { this.lozinka = lozinka; }

    public TipKorisnika getTip() { return tip; }
    public void setTip(TipKorisnika tip) { this.tip = tip; }

    public StatusKorisnika getStatus() { return status; }
    public void setStatus(StatusKorisnika status) { this.status = status; }
}
