package br.csi.winmei.controller;

import br.csi.winmei.dto.ProjetoDados;
import br.csi.winmei.dto.ProjetoAtualizacaoDados;
import br.csi.winmei.dto.ProjetoResposta;
import br.csi.winmei.infra.security.Visibilidade;
import br.csi.winmei.service.ProjetoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/projeto")
@Tag(name = "Projetos", description = "CRUD dos projetos exibidos no portfólio")
public class ProjetoController {
    private final ProjetoService service;

    public ProjetoController(ProjetoService service) {
        this.service = service;
    }

    @GetMapping({"", "/listar"})
    @Operation(summary = "Listar projetos", description = "Sem token, retorna apenas os ativos. O administrador vê todos.")
    public List<ProjetoResposta> listar() {
        return service.listar().stream().map(projeto -> ProjetoResposta.from(projeto, Visibilidade.administrador())).toList();
    }

    @GetMapping("/{id}")
    @ApiResponse(responseCode = "404", description = "Projeto não encontrado")
    public ProjetoResposta buscar(@PathVariable Long id) {
        return ProjetoResposta.from(service.buscar(id), Visibilidade.administrador());
    }

    @GetMapping("/uuid/{uuid}")
    @ApiResponses({@ApiResponse(responseCode = "400", description = "UUID inválido"),
            @ApiResponse(responseCode = "404", description = "Projeto não encontrado")})
    public ProjetoResposta buscarUUID(@PathVariable String uuid) {
        return ProjetoResposta.from(service.buscarUUID(uuid), Visibilidade.administrador());
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Projeto cadastrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "404", description = "Funcionário informado não encontrado")})
    public ResponseEntity<ProjetoResposta> salvar(@Valid @RequestBody ProjetoDados dados) {
        var salvo = service.salvar(dados);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(salvo.getId()).toUri()).body(ProjetoResposta.from(salvo));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Projeto ou funcionário não encontrado")})
    public ResponseEntity<ProjetoResposta> atualizar(@PathVariable Long id, @Valid @RequestBody ProjetoAtualizacaoDados dados) {
        return ResponseEntity.ok().body(ProjetoResposta.from(service.atualizar(id, dados)));
    }

    @PutMapping("/uuid/{uuid}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "400", description = "Dados ou UUID inválidos"),
            @ApiResponse(responseCode = "404", description = "Projeto ou funcionário não encontrado")})
    public ResponseEntity<ProjetoResposta> atualizarUUID(@PathVariable UUID uuid, @Valid @RequestBody ProjetoAtualizacaoDados dados) {
        return ResponseEntity.ok().body(ProjetoResposta.from(service.atualizarUUID(uuid, dados)));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Projeto excluído"),
            @ApiResponse(responseCode = "404", description = "Projeto não encontrado")})
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/uuid/{uuid}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Projeto excluído"),
            @ApiResponse(responseCode = "400", description = "UUID inválido"),
            @ApiResponse(responseCode = "404", description = "Projeto não encontrado")})
    public ResponseEntity<Void> excluirUUID(@PathVariable String uuid) {
        service.excluirUUID(uuid);
        return ResponseEntity.noContent().build();
    }
}
