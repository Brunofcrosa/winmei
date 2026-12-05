package br.csi.winmei.dto;

import java.util.UUID;

public record ProjetoResumoResposta(Long id, UUID uuid, String nome, String descricao,
                                   boolean destaque, boolean ativo) {
}
