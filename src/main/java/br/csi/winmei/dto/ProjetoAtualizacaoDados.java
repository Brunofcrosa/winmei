package br.csi.winmei.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ProjetoAtualizacaoDados(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank String descricao,
        @Size(max = 500) String tecnologias,
        @Size(max = 500) String urlRepositorio,
        @Size(max = 500) String urlDemonstracao,
        @Size(max = 500) String imagemUrl,
        @NotNull Boolean destaque,
        @NotNull Boolean ativo,
        @JsonProperty(required = true) @NotNull List<@NotNull @Positive Long> funcionarioIds
) {}
