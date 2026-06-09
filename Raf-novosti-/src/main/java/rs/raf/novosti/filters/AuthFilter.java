package rs.raf.novosti.filters;

import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;

import javax.annotation.Priority;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthFilter implements ContainerRequestFilter {

    private static final String SECRET = "raf-novosti-secret-key-za-jwt-2026!!";

    private static final String[] PUBLIC_ROUTES = {
        "auth",
        "vesti",
        "kategorije",
        "komentari",
        "reakcije"
    };

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String path = requestContext.getUriInfo().getPath();

        for (String route : PUBLIC_ROUTES) {
            if (path.startsWith(route)) {
                return;
            }
        }

        String authHeader = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            requestContext.abortWith(Response.status(401).entity("Missing token").build());
            return;
        }

        String token = authHeader.substring("Bearer ".length()).trim();

        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWSVerifier verifier = new MACVerifier(SECRET.getBytes(StandardCharsets.UTF_8));

            if (!signedJWT.verify(verifier)) {
                requestContext.abortWith(Response.status(401).entity("Invalid token").build());
                return;
            }

            String tip = (String) signedJWT.getJWTClaimsSet().getClaim("tip");
            String sub = signedJWT.getJWTClaimsSet().getSubject();

            if ("CREATOR".equals(tip) && path.startsWith("korisnici")) {
                requestContext.abortWith(Response.status(403).entity("Forbidden").build());
                return;
            }

            requestContext.setProperty("userId", sub);
            requestContext.setProperty("tip", tip);

        } catch (Exception e) {
            requestContext.abortWith(Response.status(401).entity("Invalid token").build());
        }
    }
}
