package br.csi.winmei.controller;

import br.csi.winmei.infra.security.TokenServiceJWT;
import br.csi.winmei.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Acesso")
public class AutenticacaoController {
    private final UsuarioService usuarios;
    private final TokenServiceJWT tokens;

    public AutenticacaoController(UsuarioService usuarios, TokenServiceJWT tokens) {
        this.usuarios = usuarios;
        this.tokens = tokens;
    }

    public record Login(@NotBlank @Email String email, @NotBlank String senha) {}
    public record NovoUsuario(@NotBlank @Email String email, @NotBlank @Size(min = 12) String senha) {}
    public record Token(String token, String tipo) {}
    public record UsuarioResposta(Long id, String email, String perfil) {}

    @PostMapping("/auth/login")
    @Operation(summary = "Entrar com e-mail e senha")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Token gerado"),
            @ApiResponse(responseCode = "400", description = "Dados inv�lidos"),
            @ApiResponse(responseCode = "401", description = "E-mail ou senha incorretos")})
    public Token login(@Valid @RequestBody Login dados) {
        return new Token(tokens.gerar(usuarios.autenticar(dados.email(), dados.senha())), "Bearer");
    }

    @PostMapping("/usuarios")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cadastrar outro administrador")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Administrador cadastrado"),
            @ApiResponse(responseCode = "400", description = "Dados inv�lidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inv�lido"),
            @ApiResponse(responseCode = "403", description = "Sem permiss�o"),
            @ApiResponse(responseCode = "409", description = "E-mail j� cadastrado")})
    public ResponseEntity<UsuarioResposta> cadastrar(@Valid @RequestBody NovoUsuario dados) {
        var usuario = usuarios.cadastrar(dados.email(), dados.senha());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UsuarioResposta(usuario.getId(), usuario.getEmail(), usuario.getPerfil()));
    }
}
