package br.csi.winmei.service;

import br.csi.winmei.model.funcionario.Funcionario;
import br.csi.winmei.dto.FuncionarioDados;
import br.csi.winmei.service.erro.DadosInvalidosException;
import br.csi.winmei.service.erro.RecursoNaoEncontradoException;
import br.csi.winmei.infra.Visibilidade;
import br.csi.winmei.model.funcionario.FuncionarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FuncionarioService {

    private final FuncionarioRepository repository;

    public FuncionarioService(FuncionarioRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Funcionario> listar() {
        return Visibilidade.administrador() ? repository.findAll() : repository.findByAtivoTrue();
    }

    @Transactional(readOnly = true)
    public Funcionario buscar(Long id) {
        return repository.findById(id).filter(f -> Visibilidade.administrador() || f.isAtivo())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcion�rio n�o encontrado"));
    }

    @Transactional(readOnly = true)
    public Funcionario buscarUUID(String uuid) {
        return repository.findByUuid(converterUUID(uuid)).filter(f -> Visibilidade.administrador() || f.isAtivo())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcion�rio n�o encontrado"));
    }

    @Transactional
    public Funcionario salvar(FuncionarioDados dados) {
        Funcionario funcionario = new Funcionario();
        copiarDados(funcionario, dados);
        funcionario.setAtivo(dados.ativo() == null || dados.ativo());
        return repository.save(funcionario);
    }

    @Transactional
    public Funcionario atualizar(Long id, FuncionarioDados dados) {
        if (id == null) {
            throw new DadosInvalidosException("O ID do funcion�rio deve ser informado");
        }
        Funcionario funcionario = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcion�rio n�o encontrado"));
        copiarDados(funcionario, dados);
        return funcionario;
    }

    @Transactional
    public Funcionario atualizarUUID(UUID uuid, FuncionarioDados dados) {
        if (uuid == null) {
            throw new DadosInvalidosException("O UUID do funcion�rio deve ser informado");
        }
        Funcionario funcionario = repository.findByUuid(uuid)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcion�rio n�o encontrado"));
        copiarDados(funcionario, dados);
        return funcionario;
    }

    private void copiarDados(Funcionario funcionario, FuncionarioDados dados) {
        funcionario.setNome(dados.nome());
        funcionario.setCargo(dados.cargo());
        funcionario.setEmail(dados.email());
        funcionario.setBiografia(dados.biografia());
        funcionario.setFotoUrl(dados.fotoUrl());
        funcionario.setLinkedinUrl(dados.linkedinUrl());
        if (dados.ativo() != null) funcionario.setAtivo(dados.ativo());
    }

    @Transactional
    public void excluir(Long id) {
        Funcionario funcionario = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcion�rio n�o encontrado"));
        repository.delete(funcionario);
    }

    @Transactional
    public void excluirUUID(String uuid) {
        Funcionario funcionario = repository.findByUuid(converterUUID(uuid))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcion�rio n�o encontrado"));
        repository.delete(funcionario);
    }

    private UUID converterUUID(String uuid) {
        try {
            return UUID.fromString(uuid);
        } catch (IllegalArgumentException exception) {
            throw new DadosInvalidosException("UUID inv�lido");
        }
    }
}
