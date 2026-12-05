package br.csi.winmei.dto;

import br.csi.winmei.model.funcionario.Funcionario;
import java.util.UUID;

public record FuncionarioResposta(Long id, UUID uuid, String nome, String cargo, String email,
                                 String biografia, String fotoUrl, String linkedinUrl, boolean ativo) {
    public static FuncionarioResposta from(Funcionario funcionario) {
        return new FuncionarioResposta(funcionario.getId(), funcionario.getUuid(), funcionario.getNome(),
                funcionario.getCargo(), funcionario.getEmail(), funcionario.getBiografia(),
                funcionario.getFotoUrl(), funcionario.getLinkedinUrl(), funcionario.isAtivo());
    }
}
