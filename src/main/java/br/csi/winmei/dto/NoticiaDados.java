package br.csi.winmei.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record NoticiaDados(
        @NotBlank @Size(max = 180) String titulo,
        @NotBlank @Size(max = 300) String resumo,
        @NotBlank String conteudo,
        @NotBlank @Size(max = 120) String autor,
        @Size(max = 500) String imagemUrl,
        @NotNull LocalDate dataPublicacao,
        @NotNull(groups = Atualizacao.class) Boolean publicada
) {}
