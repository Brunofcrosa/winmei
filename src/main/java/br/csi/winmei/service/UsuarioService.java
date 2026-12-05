package br.csi.winmei.service;

import br.csi.winmei.model.usuario.Usuario;
import br.csi.winmei.model.usuario.UsuarioRepository;
import br.csi.winmei.service.erro.ConflitoException;
import br.csi.winmei.service.erro.CredenciaisInvalidasException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder, AuthenticationManager authenticationManager) {
        this.repository = repository;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public Usuario cadastrar(String email, String senha) {
        String normalizado = email.trim().toLowerCase(java.util.Locale.ROOT);
        if (repository.existsByEmail(normalizado)) {
            throw new ConflitoException("E-mail já cadastrado");
        }
        var usuario = new Usuario();
        usuario.setEmail(normalizado);
        usuario.setSenha(encoder.encode(senha));
        usuario.setPerfil("ADMIN");
        return repository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario autenticar(String email, String senha) {
        String normalizado = email.trim().toLowerCase(java.util.Locale.ROOT);
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(normalizado, senha));
        } catch (BadCredentialsException exception) {
            throw new CredenciaisInvalidasException();
        }
        return repository.findByEmail(normalizado)
                .orElseThrow(CredenciaisInvalidasException::new);
    }
}
