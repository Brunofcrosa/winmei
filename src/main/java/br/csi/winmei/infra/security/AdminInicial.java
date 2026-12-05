package br.csi.winmei.infra.security;

import br.csi.winmei.model.usuario.UsuarioRepository;
import br.csi.winmei.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminInicial implements ApplicationRunner {
    private final UsuarioRepository usuarios;
    private final UsuarioService service;
    private final String email;
    private final String senha;

    public AdminInicial(UsuarioRepository usuarios, UsuarioService service,
                        @Value("${app.admin.email}") String email,
                        @Value("${app.admin.password}") String senha) {
        this.usuarios = usuarios;
        this.service = service;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarios.count() == 0) {
            if (email.isBlank() || senha.length() < 12) {
                throw new IllegalStateException("Defina ADMIN_EMAIL e ADMIN_PASSWORD (m�nimo de 12 caracteres) para criar o primeiro usu�rio");
            }
            service.cadastrar(email, senha);
        }
    }
}
