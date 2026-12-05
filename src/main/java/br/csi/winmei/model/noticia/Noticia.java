package br.csi.winmei.model.noticia;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "noticias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Notícia publicada no site da empresa")
public class Noticia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Gerado no cadastro e obrigatório na atualização por ID", example = "1")
    private Long id;

    @Generated(event = EventType.INSERT)
    @Column(nullable = false, unique = true, insertable = false, updatable = false)
    @Schema(description = "Gerado no cadastro e obrigatório na atualização por UUID")
    private UUID uuid;

    @NotBlank
    @Size(max = 180)
    @Column(nullable = false, length = 180)
    @Schema(example = "Winmei lança novo projeto")
    private String titulo;

    @NotBlank
    @Size(max = 300)
    @Column(nullable = false, length = 300)
    private String resumo;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String conteudo;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    @Schema(example = "Equipe Winmei")
    private String autor;

    @Size(max = 500)
    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

    @NotNull
    @Column(name = "data_publicacao", nullable = false)
    @Schema(example = "2026-08-31")
    private LocalDate dataPublicacao;

    @Column(nullable = false)
    private boolean publicada;
}
