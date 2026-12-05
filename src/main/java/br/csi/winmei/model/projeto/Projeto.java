package br.csi.winmei.model.projeto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import br.csi.winmei.model.funcionario.Funcionario;

@Entity
@Table(name = "projetos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Projeto exibido no portfólio da empresa")
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Gerado no cadastro e obrigatório na atualização por ID", example = "1")
    private Long id;

    @Generated(event = EventType.INSERT)
    @Column(nullable = false, unique = true, insertable = false, updatable = false)
    @Schema(description = "Gerado no cadastro e obrigatório na atualização por UUID")
    private UUID uuid;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    @Schema(example = "Plataforma de vendas")
    private String nome;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    @Schema(example = "Aplicação web para gerenciamento de vendas e clientes.")
    private String descricao;

    @Size(max = 500)
    @Column(length = 500)
    @Schema(example = "Java, Spring Boot, PostgreSQL")
    private String tecnologias;

    @Size(max = 500)
    @Column(name = "url_repositorio", length = 500)
    @Schema(example = "https://github.com/winmei/plataforma-vendas")
    private String urlRepositorio;

    @Size(max = 500)
    @Column(name = "url_demonstracao", length = 500)
    @Schema(example = "https://vendas.winmei.com.br")
    private String urlDemonstracao;

    @Size(max = 500)
    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

    @Column(nullable = false)
    private boolean destaque;

    @Column(nullable = false)
    private boolean ativo = true;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "projetos_funcionarios",
            joinColumns = @JoinColumn(name = "projeto_id"),
            inverseJoinColumns = @JoinColumn(name = "funcionario_id"))
    private List<Funcionario> funcionarios = new ArrayList<>();
}
