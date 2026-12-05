package br.csi.winmei;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import br.csi.winmei.model.usuario.Usuario;
import br.csi.winmei.model.usuario.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {"app.jwt.secret=uma-chave-de-teste-com-mais-de-trinta-e-dois-caracteres", "app.admin.email=admin@teste.local", "app.admin.password=senha-forte-de-teste"})
class WinmeiSecurityIntegrationTests {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("winmei").withUsername("postgres").withPassword("postgres");

    @DynamicPropertySource
    static void banco(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    @Test
    void leituraPublicaEscritaProtegidaETokenValido() throws Exception {
        mvc.perform(get("/projeto")).andExpect(status().isOk());
        mvc.perform(post("/projeto").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@teste.local\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());

        String resposta = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@teste.local\",\"senha\":\"senha-forte-de-teste\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(resposta, "$.token");
        mvc.perform(post("/usuarios").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@teste.local\",\"senha\":\"outra-senha-de-teste\"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/funcionario").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ana\",\"cargo\":\"Dev\",\"email\":\"ana-security@exemplo.com\"}"))
                .andExpect(status().isCreated());
        String inativo = mvc.perform(post("/funcionario").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Oculto\",\"cargo\":\"Dev\",\"email\":\"oculto@exemplo.com\",\"ativo\":false}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int funcionarioInativoId = JsonPath.read(inativo, "$.id");
        String noticia = mvc.perform(post("/noticia").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Rascunho\",\"resumo\":\"Ainda n�o publicado\",\"conteudo\":\"Texto\",\"autor\":\"Equipe\",\"dataPublicacao\":\"2026-12-03\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int noticiaId = JsonPath.read(noticia, "$.id");
        String noticiaUuid = JsonPath.read(noticia, "$.uuid");
        String projeto = mvc.perform(post("/projeto").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Oculto\",\"descricao\":\"Projeto em prepara��o\",\"ativo\":false}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int projetoId = JsonPath.read(projeto, "$.id");
        mvc.perform(get("/funcionario/{id}", funcionarioInativoId)).andExpect(status().isNotFound());
        mvc.perform(get("/noticia/{id}", noticiaId)).andExpect(status().isNotFound());
        mvc.perform(get("/noticia/uuid/{uuid}", noticiaUuid)).andExpect(status().isNotFound());
        mvc.perform(get("/projeto/{id}", projetoId)).andExpect(status().isNotFound());
        mvc.perform(get("/funcionario")).andExpect(jsonPath("$[?(@.nome == 'Oculto')]").isEmpty());
        mvc.perform(get("/noticia")).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/projeto")).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/funcionario/{id}", funcionarioInativoId).header("Authorization", "Bearer " + token)).andExpect(status().isOk());
        mvc.perform(get("/noticia/{id}", noticiaId).header("Authorization", "Bearer " + token)).andExpect(status().isOk());
        mvc.perform(get("/noticia/uuid/{uuid}", noticiaUuid).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mvc.perform(get("/projeto/{id}", projetoId).header("Authorization", "Bearer " + token)).andExpect(status().isOk());
        String projetoPublico = mvc.perform(post("/projeto").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Portal\",\"descricao\":\"Projeto p�blico\",\"funcionarioIds\":[" + funcionarioInativoId + "]}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int projetoPublicoId = JsonPath.read(projetoPublico, "$.id");
        mvc.perform(get("/projeto/{id}", projetoPublicoId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.funcionarioIds").isEmpty());
        mvc.perform(get("/projeto/{id}", projetoPublicoId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.funcionarioIds[0]").value(funcionarioInativoId));
        mvc.perform(post("/funcionario").header("Authorization", "Bearer inv�lido")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());

        mvc.perform(put("/noticia/uuid/{uuid}", noticiaUuid).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Publicada\",\"resumo\":\"Resumo\",\"conteudo\":\"Texto\",\"autor\":\"Equipe\",\"dataPublicacao\":\"2026-12-03\",\"publicada\":true}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/noticia/uuid/{uuid}", noticiaUuid).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Publicada\",\"resumo\":\"Resumo\",\"conteudo\":\"Texto\",\"autor\":\"Equipe\",\"dataPublicacao\":\"2026-12-03\",\"publicada\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.publicada").value(true));
        mvc.perform(get("/noticia/uuid/{uuid}", noticiaUuid)).andExpect(status().isOk());

        var leitor = new Usuario();
        leitor.setEmail("leitor@teste.local");
        leitor.setSenha(encoder.encode("senha-forte-de-teste"));
        leitor.setPerfil("LEITOR");
        usuarios.save(leitor);
        String loginLeitor = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"leitor@teste.local\",\"senha\":\"senha-forte-de-teste\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String tokenLeitor = JsonPath.read(loginLeitor, "$.token");
        mvc.perform(post("/funcionario").header("Authorization", "Bearer " + tokenLeitor)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/projeto'].get.security[0].bearerAuth").exists())
                .andExpect(jsonPath("$.paths['/projeto'].get.security[1]").exists())
                .andExpect(jsonPath("$.paths['/projeto'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/projeto'].post.responses['401']").exists())
                .andExpect(jsonPath("$.paths['/projeto'].post.responses['403']").exists())
                .andExpect(jsonPath("$.paths['/noticia/uuid/{uuid}'].put.responses['404']").exists());
        mvc.perform(get("/api-docs")).andExpect(jsonPath("$.paths['/funcionario/{id}/projetos'].get.responses['404']").exists());
    }
}
