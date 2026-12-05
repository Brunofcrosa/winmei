package br.csi.winmei.service;

import br.csi.winmei.model.noticia.Noticia;
import br.csi.winmei.dto.NoticiaDados;
import br.csi.winmei.service.erro.DadosInvalidosException;
import br.csi.winmei.service.erro.RecursoNaoEncontradoException;
import br.csi.winmei.infra.Visibilidade;
import br.csi.winmei.model.noticia.NoticiaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class NoticiaService {

    private final NoticiaRepository repository;

    public NoticiaService(NoticiaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Noticia> listar() {
        return Visibilidade.administrador() ? repository.findAll() : repository.findByPublicadaTrue();
    }

    @Transactional(readOnly = true)
    public Noticia buscar(Long id) {
        return repository.findById(id).filter(n -> Visibilidade.administrador() || n.isPublicada())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notícia não encontrada"));
    }

    @Transactional(readOnly = true)
    public Noticia buscarUUID(String uuid) {
        return repository.findByUuid(converterUUID(uuid)).filter(n -> Visibilidade.administrador() || n.isPublicada())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notícia não encontrada"));
    }

    @Transactional
    public Noticia salvar(NoticiaDados dados) {
        Noticia noticia = new Noticia();
        copiarDados(noticia, dados);
        noticia.setPublicada(Boolean.TRUE.equals(dados.publicada()));
        return repository.save(noticia);
    }

    @Transactional
    public Noticia atualizar(Long id, NoticiaDados dados) {
        if (id == null) {
            throw new DadosInvalidosException("O ID da notícia deve ser informado");
        }
        Noticia noticia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notícia não encontrada"));
        copiarDados(noticia, dados);
        return noticia;
    }

    @Transactional
    public Noticia atualizarUUID(UUID uuid, NoticiaDados dados) {
        if (uuid == null) {
            throw new DadosInvalidosException("O UUID da notícia deve ser informado");
        }
        Noticia noticia = repository.findByUuid(uuid)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notícia não encontrada"));
        copiarDados(noticia, dados);
        return noticia;
    }

    private void copiarDados(Noticia noticia, NoticiaDados dados) {
        noticia.setTitulo(dados.titulo());
        noticia.setResumo(dados.resumo());
        noticia.setConteudo(dados.conteudo());
        noticia.setAutor(dados.autor());
        noticia.setImagemUrl(dados.imagemUrl());
        noticia.setDataPublicacao(dados.dataPublicacao());
        if (dados.publicada() != null) noticia.setPublicada(dados.publicada());
    }

    @Transactional
    public void excluir(Long id) {
        Noticia noticia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notícia não encontrada"));
        repository.delete(noticia);
    }

    @Transactional
    public void excluirUUID(String uuid) {
        Noticia noticia = repository.findByUuid(converterUUID(uuid))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notícia não encontrada"));
        repository.delete(noticia);
    }

    private UUID converterUUID(String uuid) {
        try {
            return UUID.fromString(uuid);
        } catch (IllegalArgumentException exception) {
            throw new DadosInvalidosException("UUID inválido");
        }
    }
}
