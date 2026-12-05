package br.csi.winmei.controller;

import br.csi.winmei.dto.NoticiaDados;
import br.csi.winmei.dto.Atualizacao;
import br.csi.winmei.dto.NoticiaResposta;
import br.csi.winmei.service.NoticiaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/noticia")
@Tag(name = "Notícias", description = "CRUD das notícias do site")
public class NoticiaController {
    private final NoticiaService service;

    public NoticiaController(NoticiaService service) {
        this.service = service;
    }

    @GetMapping({"", "/listar"})
    @Operation(summary = "Listar notícias", description = "Sem token, retorna apenas as publicadas. O administrador vê os rascunhos.")
    public List<NoticiaResposta> listar() {
        return service.listar().stream().map(NoticiaResposta::from).toList();
    }

    @GetMapping("/{id}")
    @ApiResponse(responseCode = "404", description = "Notícia não encontrada")
    public NoticiaResposta buscar(@PathVariable Long id) {
        return NoticiaResposta.from(service.buscar(id));
    }

    @GetMapping("/uuid/{uuid}")
    @ApiResponses({@ApiResponse(responseCode = "400", description = "UUID inválido"),
            @ApiResponse(responseCode = "404", description = "Notícia não encontrada")})
    public NoticiaResposta buscarUUID(@PathVariable String uuid) {
        return NoticiaResposta.from(service.buscarUUID(uuid));
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Notícia cadastrada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido")})
    public ResponseEntity<NoticiaResposta> salvar(@Valid @RequestBody NoticiaDados dados) {
        var salvo = service.salvar(dados);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(salvo.getId()).toUri()).body(NoticiaResposta.from(salvo));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Notícia não encontrada")})
    public ResponseEntity<NoticiaResposta> atualizar(@PathVariable Long id, @Validated(Atualizacao.class) @RequestBody NoticiaDados dados) {
        return ResponseEntity.ok().body(NoticiaResposta.from(service.atualizar(id, dados)));
    }

    @PutMapping("/uuid/{uuid}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "400", description = "Dados ou UUID inválidos"),
            @ApiResponse(responseCode = "404", description = "Notícia não encontrada")})
    public ResponseEntity<NoticiaResposta> atualizarUUID(@PathVariable UUID uuid, @Validated(Atualizacao.class) @RequestBody NoticiaDados dados) {
        return ResponseEntity.ok().body(NoticiaResposta.from(service.atualizarUUID(uuid, dados)));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Notícia excluída"),
            @ApiResponse(responseCode = "404", description = "Notícia não encontrada")})
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/uuid/{uuid}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Notícia excluída"),
            @ApiResponse(responseCode = "400", description = "UUID inválido"),
            @ApiResponse(responseCode = "404", description = "Notícia não encontrada")})
    public ResponseEntity<Void> excluirUUID(@PathVariable String uuid) {
        service.excluirUUID(uuid);
        return ResponseEntity.noContent().build();
    }
}
