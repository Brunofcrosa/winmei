package br.csi.winmei.model.funcionario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {
    java.util.List<Funcionario> findByAtivoTrue();
    Optional<Funcionario> findByUuid(UUID uuid);
}
