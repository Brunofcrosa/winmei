package br.csi.winmei.model.funcionario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.util.UUID;
import java.util.List;

@Entity
@Table(name = "funcionarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Funcion�rio apresentado no portf�lio da empresa")
public class Funcionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Gerado no cadastro e obrigat�rio na atualiza��o por ID", example = "1")
    private Long id;

    @Generated(event = EventType.INSERT)
    @Column(nullable = false, unique = true, insertable = false, updatable = false)
    @Schema(description = "Gerado no cadastro e obrigat�rio na atualiza��o por UUID")
    private UUID uuid;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    @Schema(example = "Ana Souza")
    private String nome;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    @Schema(example = "Desenvolvedora Back-end")
    private String cargo;

    @NotBlank
    @Email
    @Size(max = 150)
    @Column(nullable = false, unique = true, length = 150)
    @Schema(example = "ana@winmei.com.br")
    private String email;

    @Column(columnDefinition = "TEXT")
    private String biografia;

    @Size(max = 500)
    @Column(name = "foto_url", length = 500)
    private String fotoUrl;

    @Size(max = 500)
    @Column(name = "linkedin_url", length = 500)
    private String linkedinUrl;

    @Column(nullable = false)
    private boolean ativo = true;

    @ManyToMany(mappedBy = "funcionarios")
    private List<br.csi.winmei.model.projeto.Projeto> projetos;
}
