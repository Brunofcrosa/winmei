package br.csi.winmei.dto;

import br.csi.winmei.model.noticia.Noticia;
import java.time.LocalDate;
import java.util.UUID;

public record NoticiaResposta(Long id, UUID uuid, String titulo, String resumo, String conteudo,
                             String autor, String imagemUrl, LocalDate dataPublicacao, boolean publicada) {
    public static NoticiaResposta from(Noticia noticia) {
        return new NoticiaResposta(noticia.getId(), noticia.getUuid(), noticia.getTitulo(),
                noticia.getResumo(), noticia.getConteudo(), noticia.getAutor(), noticia.getImagemUrl(),
                noticia.getDataPublicacao(), noticia.isPublicada());
    }
}
