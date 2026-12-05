package br.csi.winmei.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FuncionarioDados(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Size(max = 100) String cargo,
        @NotBlank @Email @Size(max = 150) String email,
        String biografia,
        @Size(max = 500) String fotoUrl,
        @Size(max = 500) String linkedinUrl,
        @NotNull(groups = Atualizacao.class) Boolean ativo
) {}
