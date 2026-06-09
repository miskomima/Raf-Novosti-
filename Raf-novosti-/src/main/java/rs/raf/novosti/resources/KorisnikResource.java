package rs.raf.novosti.resources;

import rs.raf.novosti.entities.Korisnik;
import rs.raf.novosti.entities.StatusKorisnika;
import rs.raf.novosti.entities.TipKorisnika;
import rs.raf.novosti.services.KorisnikService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Path("/korisnici")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class KorisnikResource {

    @Inject
    private KorisnikService korisnikService;

    @GET
    public Response findAll() {
        return Response.ok(korisnikService.findAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Integer id) {
        Korisnik korisnik = korisnikService.findById(id);

        if (korisnik == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Korisnik nije pronađen")
                    .build();
        }

        return Response.ok(korisnik).build();
    }

    @POST
    public Response save(Korisnik korisnik) {
        if (isBlank(korisnik.getIme()) ||
                isBlank(korisnik.getPrezime()) ||
                isBlank(korisnik.getEmail()) ||
                isBlank(korisnik.getLozinka()) ||
                korisnik.getTip() == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Sva polja su obavezna")
                    .build();
        }

        if (korisnikService.existsByEmail(korisnik.getEmail())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("Korisnik sa ovim emailom već postoji")
                    .build();
        }

        korisnik.setLozinka(hashPassword(korisnik.getLozinka()));

        if (korisnik.getStatus() == null) {
            korisnik.setStatus(StatusKorisnika.AKTIVAN);
        }

        Korisnik saved = korisnikService.save(korisnik);
        return Response.status(Response.Status.CREATED).entity(saved).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Integer id, Korisnik request) {
        Korisnik existing = korisnikService.findById(id);

        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Korisnik nije pronađen")
                    .build();
        }

        if (isBlank(request.getIme()) ||
                isBlank(request.getPrezime()) ||
                isBlank(request.getEmail()) ||
                request.getTip() == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Ime, prezime, email i tip su obavezni")
                    .build();
        }

        Korisnik userWithSameEmail = korisnikService.findByEmail(request.getEmail());
        if (userWithSameEmail != null && !userWithSameEmail.getId().equals(id)) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("Korisnik sa ovim emailom već postoji")
                    .build();
        }

        existing.setIme(request.getIme());
        existing.setPrezime(request.getPrezime());
        existing.setEmail(request.getEmail());
        existing.setTip(request.getTip());

        Korisnik updated = korisnikService.update(existing);
        return Response.ok(updated).build();
    }

    @PUT
    @Path("/{id}/status")
    public Response promeniStatus(@PathParam("id") Integer id) {
        Korisnik korisnik = korisnikService.findById(id);

        if (korisnik == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Korisnik nije pronađen")
                    .build();
        }

        if (korisnik.getTip() == TipKorisnika.ADMIN) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Administrator se ne može deaktivirati")
                    .build();
        }

        if (korisnik.getStatus() == StatusKorisnika.AKTIVAN) {
            korisnik.setStatus(StatusKorisnika.NEAKTIVAN);
        } else {
            korisnik.setStatus(StatusKorisnika.AKTIVAN);
        }

        Korisnik updated = korisnikService.update(korisnik);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Integer id) {
        Korisnik korisnik = korisnikService.findById(id);

        if (korisnik == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Korisnik nije pronađen")
                    .build();
        }

        korisnikService.delete(id);
        return Response.noContent().build();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Greška pri hashovanju lozinke");
        }
    }
}