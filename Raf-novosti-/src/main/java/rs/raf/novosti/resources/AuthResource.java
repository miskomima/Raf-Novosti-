package rs.raf.novosti.resources;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import rs.raf.novosti.entities.Korisnik;
import rs.raf.novosti.entities.StatusKorisnika;
import rs.raf.novosti.requests.LoginRequest;
import rs.raf.novosti.services.KorisnikService;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private static final String SECRET = "raf-novosti-secret-key-za-jwt-2026!!";
    private static final long TOKEN_EXPIRY_MS = 24 * 60 * 60 * 1000L;

    @Inject
    private KorisnikService korisnikService;

    @POST
    @Path("/login")
    public Response login(LoginRequest request) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(request.getPassword().getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            String hashedPassword = hexString.toString();
            System.out.println("Input hash: " + hashedPassword);

            Korisnik korisnik = korisnikService.findByEmail(request.getEmail());
            System.out.println("DB hash: " + (korisnik != null ? korisnik.getLozinka() : "null"));
            System.out.println("Email found: " + (korisnik != null ? korisnik.getEmail() : "null"));

            if (korisnik == null || !korisnik.getLozinka().equals(hashedPassword)) {
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }

            if (korisnik.getStatus() == StatusKorisnika.NEAKTIVAN) {
                return Response.status(403).entity("Nalog je neaktivan").build();
            }

            System.out.println("Korisnik status: " + korisnik.getStatus());
            System.out.println("Korisnik tip: " + korisnik.getTip());

            try {
                JWSSigner signer = new MACSigner(SECRET.getBytes(StandardCharsets.UTF_8));
                JWTClaimsSet claims = new JWTClaimsSet.Builder()
                        .subject(String.valueOf(korisnik.getId()))
                        .claim("email", korisnik.getEmail())
                        .claim("tip", korisnik.getTip().name())
                        .expirationTime(new Date(System.currentTimeMillis() + TOKEN_EXPIRY_MS))
                        .build();
                SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
                signedJWT.sign(signer);

                Map<String, Object> korisnikInfo = new HashMap<>();
                korisnikInfo.put("id", korisnik.getId());
                korisnikInfo.put("ime", korisnik.getIme());
                korisnikInfo.put("prezime", korisnik.getPrezime());
                korisnikInfo.put("email", korisnik.getEmail());
                korisnikInfo.put("tip", korisnik.getTip().name());

                Map<String, Object> response = new HashMap<>();
                response.put("token", signedJWT.serialize());
                response.put("korisnik", korisnikInfo);
                return Response.ok(response).build();

            } catch (Exception e) {
                System.out.println("JWT ERROR: " + e.getMessage());
                e.printStackTrace();
                return Response.status(500).entity("JWT error: " + e.getMessage()).build();
            }

        } catch (Exception e) {
            return Response.serverError().build();
        }
    }
}
