package br.csi.winmei.dto;

import br.csi.winmei.model.projeto.Projeto;
import java.util.UUID;
import java.util.List;

public record ProjetoResposta(Long id, UUID uuid, String nome, String descricao, String tecnologias,
                              String urlRepositorio, String urlDemonstracao, String imagemUrl,
                              boolean destaque, boolean ativo, List<Long> funcionarioIds) {
    public static ProjetoResposta from(Projeto projeto) {
        return from(projeto, true);
    }

    public static ProjetoResposta from(Projeto projeto, boolean incluirFuncionariosInativos) {
        return new ProjetoResposta(projeto.getId(), projeto.getUuid(), projeto.getNome(),
                projeto.getDescricao(), projeto.getTecnologias(), projeto.getUrlRepositorio(),
                projeto.getUrlDemonstracao(), projeto.getImagemUrl(), projeto.isDestaque(),
                projeto.isAtivo(), projeto.getFuncionarios().stream()
                        .filter(funcionario -> incluirFuncionariosInativos || funcionario.isAtivo())
                        .map(funcionario -> funcionario.getId()).sorted().toList());
    }
}
