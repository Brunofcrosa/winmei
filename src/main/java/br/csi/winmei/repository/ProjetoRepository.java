package br.csi.winmei.repository;

import br.csi.winmei.dto.ProjetoResumoResposta;
import br.csi.winmei.model.Projeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface ProjetoRepository extends JpaRepository<Projeto, Long> {
    @EntityGraph(attributePaths = "funcionarios")
    List<Projeto> findByAtivoTrue();
    @EntityGraph(attributePaths = "funcionarios")
    List<Projeto> findAll();

    @EntityGraph(attributePaths = "funcionarios")
    Optional<Projeto> findById(Long id);

    @EntityGraph(attributePaths = "funcionarios")
    Optional<Projeto> findByUuid(UUID uuid);

    @Query("""
            select new br.csi.winmei.dto.ProjetoResumoResposta(
                p.id, p.uuid, p.nome, p.descricao, p.destaque, p.ativo)
            from Projeto p join p.funcionarios f
            where f.id = :funcionarioId
            """)
    List<ProjetoResumoResposta> findByFuncionarioId(@Param("funcionarioId") Long funcionarioId);
}

