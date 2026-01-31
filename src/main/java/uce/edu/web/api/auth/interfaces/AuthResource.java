package uce.edu.web.api.auth.interfaces;

import java.time.Instant;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import io.smallrye.jwt.build.Jwt;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @ConfigProperty(name = "auth.issuer")
    String issuer;

    @ConfigProperty(name = "auth.token.ttl")
    Long ttl;

    @GET
    @Path("/token")
    public TokenResponse token(
            @QueryParam("user") @DefaultValue("estudiante1") String user,
            @QueryParam("password") @DefaultValue("1234") String password,
            @QueryParam("role") @DefaultValue("user") String role) {

        if (!validarUsuario(user, password)) {
            throw new jakarta.ws.rs.WebApplicationException(jakarta.ws.rs.core.Response.Status.UNAUTHORIZED);
        }

        Instant now = Instant.now();
        Instant exp = now.plusSeconds(ttl);

        String jwt = Jwt.issuer(issuer)
                .subject(user)
                .groups(Set.of(role)) // roles: user / admin
                .issuedAt(now)
                .expiresAt(exp)
                .sign();

        return new TokenResponse(jwt, exp.getEpochSecond(), role);
    }

    private boolean validarUsuario(String user, String password) {
        return user.equals("estudiante1") && password.equals("1234");
    }

    public static class TokenResponse {

        public String accessToken;

        public long expiresAt;

        public String role;

        public TokenResponse() {
        }

        public TokenResponse(String accessToken, long expiresAt, String role) {

            this.accessToken = accessToken;

            this.expiresAt = expiresAt;

            this.role = role;

        }

    }

}
