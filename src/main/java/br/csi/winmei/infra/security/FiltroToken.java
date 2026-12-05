package br.csi.winmei.infra.security;

import br.csi.winmei.model.usuario.UsuarioRepository;
import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class FiltroToken extends OncePerRequestFilter {
    private final TokenServiceJWT tokens;
    private final UsuarioRepository usuarios;

    public FiltroToken(TokenServiceJWT tokens, UsuarioRepository usuarios) {
        this.tokens = tokens;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                String email = tokens.verificar(header.substring(7));
                usuarios.findByEmail(email).ifPresent(usuario -> {
                    var authority = new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil());
                    var auth = new UsernamePasswordAuthenticationToken(usuario.getEmail(), null, java.util.List.of(authority));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                });
            } catch (JWTVerificationException exception) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
