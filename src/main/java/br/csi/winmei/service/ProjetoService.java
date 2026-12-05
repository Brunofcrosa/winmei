package br.csi.winmei.service;

import br.csi.winmei.model.projeto.Projeto;
import br.csi.winmei.dto.ProjetoDados;
import br.csi.winmei.dto.ProjetoAtualizacaoDados;
import br.csi.winmei.service.erro.DadosInvalidosException;
import br.csi.winmei.service.erro.RecursoNaoEncontradoException;
import br.csi.winmei.infra.Visibilidade;
import br.csi.winmei.model.projeto.ProjetoRepository;
import br.csi.winmei.model.funcionario.FuncionarioRepository;
import br.csi.winmei.model.funcionario.Funcionario;
import br.csi.winmei.dto.ProjetoResumoResposta;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.LinkedHashSet;
import java.util.ArrayList;
import java.util.Set;

@Service
public class ProjetoService {

    private final ProjetoRepository repository;
    private final FuncionarioRepository funcionarioRepository;

    public ProjetoService(ProjetoRepository repository, FuncionarioRepository funcionarioRepository) {
        this.repository = repository;
        this.funcionarioRepository = funcionarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Projeto> listar() {
        return Visibilidade.administrador() ? repository.findAll() : repository.findByAtivoTrue();
    }

    @Transactional(readOnly = true)
    public List<ProjetoResumoResposta> listarPorFuncionario(Long funcionarioId) {
        var funcionario = funcionarioRepository.findById(funcionarioId);
        if (funcionario.isEmpty() || (!Visibilidade.administrador() && !funcionario.get().isAtivo())) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }
        var projetos = repository.findByFuncionarioId(funcionarioId);
        return Visibilidade.administrador() ? projetos : projetos.stream().filter(ProjetoResumoResposta::ativo).toList();
    }

    @Transactional(readOnly = true)
    public Projeto buscar(Long id) {
        return repository.findById(id).filter(p -> Visibilidade.administrador() || p.isAtivo())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado"));
    }

    @Transactional(readOnly = true)
    public Projeto buscarUUID(String uuid) {
        return repository.findByUuid(converterUUID(uuid)).filter(p -> Visibilidade.administrador() || p.isAtivo())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado"));
    }

    @Transactional
    public Projeto salvar(ProjetoDados dados) {
        Projeto projeto = converter(dados);
        vincularFuncionarios(projeto, dados.funcionarioIds());
        return repository.save(projeto);
    }

    @Transactional
    public Projeto atualizar(Long id, ProjetoAtualizacaoDados dados) {
        if (id == null) {
            throw new DadosInvalidosException("O ID do projeto deve ser informado");
        }
        Projeto projeto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado"));
        copiarDados(projeto, dados);
        return projeto;
    }

    @Transactional
    public Projeto atualizarUUID(UUID uuid, ProjetoAtualizacaoDados dados) {
        if (uuid == null) {
            throw new DadosInvalidosException("O UUID do projeto deve ser informado");
        }
        Projeto projeto = repository.findByUuid(uuid)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado"));
        copiarDados(projeto, dados);
        return projeto;
    }

    private void copiarDados(Projeto projeto, ProjetoAtualizacaoDados dados) {
        projeto.setNome(dados.nome());
        projeto.setDescricao(dados.descricao());
        projeto.setTecnologias(dados.tecnologias());
        projeto.setUrlRepositorio(dados.urlRepositorio());
        projeto.setUrlDemonstracao(dados.urlDemonstracao());
        projeto.setImagemUrl(dados.imagemUrl());
        projeto.setDestaque(dados.destaque());
        projeto.setAtivo(dados.ativo());
        vincularFuncionarios(projeto, dados.funcionarioIds());
    }

    private Projeto converter(ProjetoDados dados) {
        Projeto projeto = new Projeto();
        projeto.setNome(dados.nome());
        projeto.setDescricao(dados.descricao());
        projeto.setTecnologias(dados.tecnologias());
        projeto.setUrlRepositorio(dados.urlRepositorio());
        projeto.setUrlDemonstracao(dados.urlDemonstracao());
        projeto.setImagemUrl(dados.imagemUrl());
        projeto.setDestaque(Boolean.TRUE.equals(dados.destaque()));
        projeto.setAtivo(dados.ativo() == null || dados.ativo());
        return projeto;
    }

    private void vincularFuncionarios(Projeto projeto, List<Long> dados) {
        Set<Long> ids = dados == null ? new LinkedHashSet<>() : new LinkedHashSet<>(dados);
        if (ids.isEmpty()) {
            projeto.setFuncionarios(new ArrayList<>());
            return;
        }
        List<Funcionario> encontrados = funcionarioRepository.findAllById(ids);
        if (encontrados.size() != ids.size()) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }
        projeto.setFuncionarios(encontrados);
    }

    @Transactional
    public void excluir(Long id) {
        Projeto projeto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado"));
        repository.delete(projeto);
    }

    @Transactional
    public void excluirUUID(String uuid) {
        Projeto projeto = repository.findByUuid(converterUUID(uuid))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado"));
        repository.delete(projeto);
    }

    private UUID converterUUID(String uuid) {
        try {
            return UUID.fromString(uuid);
        } catch (IllegalArgumentException exception) {
            throw new DadosInvalidosException("UUID inválido");
        }
    }
}
