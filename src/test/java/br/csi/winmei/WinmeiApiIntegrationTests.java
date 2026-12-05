package br.csi.winmei;

import com.jayway.jsonpath.JsonPath;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import javax.sql.DataSource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = {"app.jwt.secret=uma-chave-de-teste-com-mais-de-trinta-e-dois-caracteres", "app.admin.email=admin@teste.local", "app.admin.password=senha-forte-de-teste"})
class WinmeiApiIntegrationTests {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("winmei")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void configurarBanco(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired DataSource dataSource;

    @Test
    void migracaoMantemVinculoExistente() {
        String schema = "mig_" + UUID.randomUUID().toString().replace("-", "");
        Flyway.configure().dataSource(dataSource).schemas(schema)
                .locations("classpath:db/migration").target("2").load().migrate();

        jdbc.execute("insert into " + schema + ".funcionarios (nome, cargo, email) " +
                "values ('Ana', 'Dev', 'ana@exemplo.com')");
        jdbc.execute("insert into " + schema + ".projetos (nome, descricao, funcionario_id) " +
                "values ('Portal', 'Projeto existente', 1)");

        Flyway.configure().dataSource(dataSource).schemas(schema)
                .locations("classpath:db/migration").load().migrate();

        assertEquals(1, jdbc.queryForObject("select count(*) from " + schema +
                ".projetos_funcionarios where projeto_id = 1 and funcionario_id = 1", Integer.class));
    }

    @Test
    void flywayEFluxoDeFuncionarioProjeto() throws Exception {
        assertEquals(4, jdbc.queryForObject("select count(*) from flyway_schema_history where success", Integer.class));

        String email = "dev-" + UUID.randomUUID() + "@winmei.com";
        var funcionario = mvc.perform(post("/funcionario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ana\",\"cargo\":\"Dev\",\"email\":\"" + email + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.uuid").isNotEmpty())
                .andReturn();
        int funcionarioId = JsonPath.read(funcionario.getResponse().getContentAsString(), "$.id");
        var segundo = mvc.perform(post("/funcionario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Bruno\",\"cargo\":\"Designer\",\"email\":\"segundo-" + UUID.randomUUID() + "@winmei.com\"}"))
                .andExpect(status().isCreated()).andReturn();
        int segundoId = JsonPath.read(segundo.getResponse().getContentAsString(), "$.id");

        var projeto = mvc.perform(post("/projeto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Portal\",\"descricao\":\"Portal de clientes\",\"funcionarioIds\":[" + funcionarioId + "," + segundoId + "]}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.funcionarioIds.length()").value(2))
                .andReturn();
        int projetoId = JsonPath.read(projeto.getResponse().getContentAsString(), "$.id");

        mvc.perform(get("/projeto/{id}", projetoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.funcionarioIds.length()").value(2));

        mvc.perform(get("/funcionario/{id}/projetos", funcionarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(projetoId));
        mvc.perform(get("/funcionario/{id}/projetos", segundoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(projetoId));

        mvc.perform(put("/projeto/{id}", projetoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Portal novo\",\"descricao\":\"Atualizado\",\"destaque\":true,\"ativo\":true,\"funcionarioIds\":[" + funcionarioId + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Portal novo"))
                .andExpect(jsonPath("$.funcionarioIds.length()").value(1));
        mvc.perform(get("/funcionario/{id}/projetos", segundoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mvc.perform(put("/projeto/{id}", projetoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Portal novo\",\"descricao\":\"Atualizado\",\"destaque\":true,\"ativo\":true,\"funcionarioIds\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.funcionarioIds").isEmpty());
        mvc.perform(get("/funcionario/{id}/projetos", funcionarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mvc.perform(delete("/projeto/{id}", projetoId)).andExpect(status().isNoContent());
        mvc.perform(get("/projeto/{id}", projetoId)).andExpect(status().isNotFound());
        mvc.perform(delete("/funcionario/{id}", funcionarioId)).andExpect(status().isNoContent());
        mvc.perform(delete("/funcionario/{id}", segundoId)).andExpect(status().isNoContent());
    }

    @Test
    void validacaoErrosEContratoDeAtualizacao() throws Exception {
        mvc.perform(post("/funcionario").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"cargo\":\"\",\"email\":\"invalido\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists());

        mvc.perform(get("/projeto/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Par�metro inv�lido: id"));

        mvc.perform(get("/funcionario/999999/projetos"))
                .andExpect(status().isNotFound());

        mvc.perform(put("/projeto/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Portal\",\"descricao\":\"Sem flags\",\"funcionarioIds\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.ativo").exists())
                .andExpect(jsonPath("$.campos.destaque").exists());

        mvc.perform(put("/projeto/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Portal\",\"descricao\":\"Sem v�nculo informado\",\"ativo\":true,\"destaque\":false}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/projeto").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Portal\",\"descricao\":\"Teste\",\"funcionarioIds\":[999999]}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void noticiaExigeEstadoExplicitoNaAtualizacao() throws Exception {
        var criada = mvc.perform(post("/noticia").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Nova\",\"resumo\":\"Resumo\",\"conteudo\":\"Texto\",\"autor\":\"Equipe\",\"dataPublicacao\":\"2026-09-26\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.publicada").value(false))
                .andReturn();
        int id = JsonPath.read(criada.getResponse().getContentAsString(), "$.id");

        mvc.perform(put("/noticia/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Nova\",\"resumo\":\"Resumo\",\"conteudo\":\"Texto\",\"autor\":\"Equipe\",\"dataPublicacao\":\"2026-09-26\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.publicada").exists());

        mvc.perform(put("/noticia/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Nova\",\"resumo\":\"Resumo\",\"conteudo\":\"Texto\",\"autor\":\"Equipe\",\"dataPublicacao\":\"2026-09-26\",\"publicada\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicada").value(true));
        mvc.perform(delete("/noticia/{id}", id)).andExpect(status().isNoContent());
    }

    @Test
    void emailDuplicadoEFuncionarioVinculadoRetornamConflito() throws Exception {
        String email = "conflito-" + UUID.randomUUID() + "@winmei.com";
        String dados = "{\"nome\":\"Ana\",\"cargo\":\"Dev\",\"email\":\"" + email + "\"}";
        var criado = mvc.perform(post("/funcionario").contentType(MediaType.APPLICATION_JSON).content(dados))
                .andExpect(status().isCreated()).andReturn();
        int funcionarioId = JsonPath.read(criado.getResponse().getContentAsString(), "$.id");

        mvc.perform(post("/funcionario").contentType(MediaType.APPLICATION_JSON).content(dados))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        var projeto = mvc.perform(post("/projeto").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Portal\",\"descricao\":\"Teste\",\"funcionarioIds\":[" + funcionarioId + "]}"))
                .andExpect(status().isCreated()).andReturn();
        int projetoId = JsonPath.read(projeto.getResponse().getContentAsString(), "$.id");

        mvc.perform(delete("/funcionario/{id}", funcionarioId))
                .andExpect(status().isConflict());
        mvc.perform(delete("/projeto/{id}", projetoId)).andExpect(status().isNoContent());
        mvc.perform(delete("/funcionario/{id}", funcionarioId)).andExpect(status().isNoContent());
    }
}
