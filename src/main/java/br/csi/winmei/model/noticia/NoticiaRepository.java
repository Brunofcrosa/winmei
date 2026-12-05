package br.csi.winmei.model.noticia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface NoticiaRepository extends JpaRepository<Noticia, Long> {
    java.util.List<Noticia> findByPublicadaTrue();
    Optional<Noticia> findByUuid(UUID uuid);
}
