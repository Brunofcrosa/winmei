package br.csi.winmei.infra.security;

import br.csi.winmei.model.usuario.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenServiceJWT {
    private final Algorithm algorithm;

    public TokenServiceJWT(@Value("${app.jwt.secret}") String secret) {
        if (secret.length() < 32) {
            throw new IllegalStateException("JWT_SECRET deve ter pelo menos 32 caracteres");
        }
        this.algorithm = Algorithm.HMAC256(secret);
    }

    public String gerar(Usuario usuario) {
        return JWT.create().withIssuer("winmei").withSubject(usuario.getEmail())
                .withIssuedAt(Instant.now()).withExpiresAt(Instant.now().plusSeconds(3600))
                .sign(algorithm);
    }

    public String verificar(String token) throws JWTVerificationException {
        return JWT.require(algorithm).withIssuer("winmei").build().verify(token).getSubject();
    }
}
