# Winmei

API REST para o portfólio da Winmei. Ela reúne projetos, funcionários e notícias, com a possibilidade de vincular vários funcionários a um projeto. O projeto não tem frontend; os endpoints podem ser testados pelo Swagger ou pelo Postman.

## Vídeo

[Link para o vídeo](https://www.youtube.com/watch?v=RZWwgvRy-Tc)

## Rodando com Docker

Copie o arquivo de exemplo e preencha as variáveis no `.env`:

```powershell
Copy-Item .env.example .env
```

É preciso definir `DB_PASSWORD`, `ADMIN_PASSWORD` (mínimo de 12 caracteres) e `JWT_SECRET` (mínimo de 32 caracteres). Se quiser, altere também `ADMIN_EMAIL`. O arquivo `.env` é local e não entra no Git.

```powershell
docker compose up -d --build
docker compose ps
```

Com os containers rodando, o Swagger fica em [localhost:8080/winmei/swagger-ui.html](http://localhost:8080/winmei/swagger-ui.html) e a especificação OpenAPI em [localhost:8080/winmei/api-docs](http://localhost:8080/winmei/api-docs). A API usa a porta 8080 e o banco pode ser acessado neste computador pela porta 5433. As portas podem ser alteradas no `.env`.

O primeiro administrador é criado na inicialização. Depois disso, mudar `ADMIN_EMAIL` ou `ADMIN_PASSWORD` no `.env` não altera a conta já gravada. O banco usa um volume do Docker: `docker compose down` para os containers sem apagar os dados.

## Acesso à API

As consultas são públicas. Sem login, aparecem apenas projetos e funcionários ativos e notícias publicadas. Um token de administrador também permite consultar os registros que estão inativos ou ainda não foram publicados.

Para cadastrar, editar ou excluir, faça login em `POST /winmei/auth/login` com o e-mail e a senha do administrador:

```json
{"email":"admin@winmei.local","senha":"a-senha-definida-no-env"}
```

A resposta contém um token válido por uma hora. No Swagger, use **Authorize**; no Postman ou em outra ferramenta, envie o cabeçalho `Authorization: Bearer <token>`. O cadastro de outro administrador, em `POST /winmei/usuarios`, também exige esse token.

## Coleção do Postman

Importe [Winmei.postman_collection.json](postman/Winmei.postman_collection.json). Na aba de variáveis da coleção, preencha `adminPassword` com o valor de `ADMIN_PASSWORD` do seu `.env`. Se mudou a porta da API, ajuste `baseUrl`.

A pasta **Fluxo completo** faz login, cria um funcionário, um projeto e uma notícia, consulta os registros e os exclui no final. As outras pastas permitem testar as consultas e as rotas por ID ou UUID separadamente.

## Desenvolvimento local

Para rodar a API fora do Compose, configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_EMAIL` e `ADMIN_PASSWORD`. Se o PostgreSQL estiver no Compose, use `DB_URL=jdbc:postgresql://localhost:5433/winmei`. Execute `./mvnw spring-boot:run` ou, no Windows, `./mvnw.cmd spring-boot:run`.

Os testes usam Testcontainers e precisam do Docker ativo. Execute `./mvnw test` ou `./mvnw.cmd test`. As tabelas são criadas pelo Flyway, e o Hibernate valida o esquema ao iniciar.
