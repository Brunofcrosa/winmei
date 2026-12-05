package br.csi.winmei.controller;

import br.csi.winmei.dto.FuncionarioDados;
import br.csi.winmei.dto.Atualizacao;
import br.csi.winmei.dto.FuncionarioResposta;
import br.csi.winmei.dto.ProjetoResumoResposta;
import br.csi.winmei.service.FuncionarioService;
import br.csi.winmei.service.ProjetoService;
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
@RequestMapping("/funcionario")
@Tag(name = "Funcionários", description = "CRUD dos funcionários da empresa")
public class FuncionarioController {
    private final FuncionarioService service;
    private final ProjetoService projetoService;

    public FuncionarioController(FuncionarioService service, ProjetoService projetoService) {
        this.service = service;
        this.projetoService = projetoService;
    }

    @GetMapping({"", "/listar"})
    @Operation(summary = "Listar funcionários", description = "Sem token, retorna apenas os ativos. O administrador vê todos.")
    public List<FuncionarioResposta> listar() {
        return service.listar().stream().map(FuncionarioResposta::from).toList();
    }

    @GetMapping("/{id}")
    @ApiResponse(responseCode = "404", description = "Funcionário não encontrado")
    public FuncionarioResposta buscar(@PathVariable Long id) {
        return FuncionarioResposta.from(service.buscar(id));
    }

    @GetMapping("/{id}/projetos")
    @Operation(summary = "Listar projetos de um funcionário", description = "Sem token, retorna apenas projetos ativos de um funcionário ativo.")
    @ApiResponse(responseCode = "404", description = "Funcionário não encontrado")
    public List<ProjetoResumoResposta> listarProjetos(@PathVariable Long id) {
        return projetoService.listarPorFuncionario(id);
    }

    @GetMapping("/uuid/{uuid}")
    @ApiResponses({@ApiResponse(responseCode = "400", description = "UUID inválido"),
            @ApiResponse(responseCode = "404", description = "Funcionário não encontrado")})
    public FuncionarioResposta buscarUUID(@PathVariable String uuid) {
        return FuncionarioResposta.from(service.buscarUUID(uuid));
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Funcionário cadastrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "409", description = "E-mail já cadastrado")})
    public ResponseEntity<FuncionarioResposta> salvar(@Valid @RequestBody FuncionarioDados dados) {
        var salvo = service.salvar(dados);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(salvo.getId()).toUri()).body(FuncionarioResposta.from(salvo));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Funcionário não encontrado")})
    public ResponseEntity<FuncionarioResposta> atualizar(@PathVariable Long id, @Validated(Atualizacao.class) @RequestBody FuncionarioDados dados) {
        return ResponseEntity.ok().body(FuncionarioResposta.from(service.atualizar(id, dados)));
    }

    @PutMapping("/uuid/{uuid}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "400", description = "Dados ou UUID inválidos"),
            @ApiResponse(responseCode = "404", description = "Funcionário não encontrado")})
    public ResponseEntity<FuncionarioResposta> atualizarUUID(@PathVariable UUID uuid, @Validated(Atualizacao.class) @RequestBody FuncionarioDados dados) {
        return ResponseEntity.ok().body(FuncionarioResposta.from(service.atualizarUUID(uuid, dados)));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Funcionário excluído"),
            @ApiResponse(responseCode = "404", description = "Funcionário não encontrado"),
            @ApiResponse(responseCode = "409", description = "Funcionário vinculado a projeto")})
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/uuid/{uuid}")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Funcionário excluído"),
            @ApiResponse(responseCode = "400", description = "UUID inválido"),
            @ApiResponse(responseCode = "404", description = "Funcionário não encontrado"),
            @ApiResponse(responseCode = "409", description = "Funcionário vinculado a projeto")})
    public ResponseEntity<Void> excluirUUID(@PathVariable String uuid) {
        service.excluirUUID(uuid);
        return ResponseEntity.noContent().build();
    }
}
