package br.csi.winmei.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ProjetoDados(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank String descricao,
        @Size(max = 500) String tecnologias,
        @Size(max = 500) String urlRepositorio,
        @Size(max = 500) String urlDemonstracao,
        @Size(max = 500) String imagemUrl,
        Boolean destaque,
        Boolean ativo,
        List<@NotNull @Positive Long> funcionarioIds
) {}
