# Winmei

API REST do portfólio da Winmei, feita para cadastrar projetos, funcionários e notícias. Um projeto pode ter vários funcionários. Este repositório contém apenas a API; o Swagger serve para conhecer e testar os endpoints.

## Rodar com Docker

Com o Docker ativo, copie o arquivo de exemplo e preencha as senhas no `.env`:

```powershell
Copy-Item .env.example .env
```

Defina `DB_PASSWORD`, `ADMIN_PASSWORD` (pelo menos 12 caracteres) e `JWT_SECRET` (pelo menos 32 caracteres). O e-mail inicial pode ser alterado em `ADMIN_EMAIL`. O `.env` é local e não deve ser enviado ao GitHub.

```powershell
docker compose up -d --build
docker compose ps
```

Abra o [Swagger](http://localhost:8080/winmei/swagger-ui.html). A especificação OpenAPI fica em `http://localhost:8080/winmei/api-docs`. A API usa a porta 8080; o PostgreSQL fica disponível somente neste computador, na porta 5433. Se alguma porta estiver ocupada, altere `API_PORT` ou `DB_PORT` no `.env`.

Na primeira inicialização, a API cria um administrador com `ADMIN_EMAIL` e `ADMIN_PASSWORD`. A senha não é trocada automaticamente se o banco já tiver usuários. Os dados ficam em um volume do Docker: `docker compose down` para os containers, mas preserva o banco.

## Acesso aos endpoints

As consultas `GET` são públicas e mostram somente projetos e funcionários ativos e notícias publicadas. Nos projetos públicos, funcionários inativos não aparecem nos vínculos. O administrador consegue consultar todos os registros.

Para cadastrar, editar ou excluir, faça `POST /winmei/auth/login` com as credenciais do `.env`:

```json
{"email":"admin@winmei.local","senha":"sua-senha-do-env"}
```

A resposta traz um token válido por uma hora. No Swagger, use **Authorize** e cole o token. Fora dele, envie `Authorization: Bearer <token>`. A criação de outro administrador (`POST /winmei/usuarios`) também exige esse token.

## Coleção do Postman

Importe [`postman/Winmei.postman_collection.json`](postman/Winmei.postman_collection.json) no Postman. Nas variáveis da coleção, preencha `adminPassword` com a senha de `ADMIN_PASSWORD` do seu `.env`. Ajuste `baseUrl` se você mudou `API_PORT`.

Execute a pasta **Fluxo completo** na ordem: ela faz login, cria os três recursos, consulta e apaga os dados de demonstração. As pastas **Consultas públicas** e **Operações avulsas** servem para testar endpoints individualmente. A coleção não inclui senhas reais.

## Rodar sem o Compose

Com PostgreSQL disponível, configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_EMAIL` e `ADMIN_PASSWORD`. Se usar apenas o banco criado pelo Compose, defina `DB_URL=jdbc:postgresql://localhost:5433/winmei`. Depois execute `./mvnw spring-boot:run` (no Windows, `./mvnw.cmd spring-boot:run`).

Para executar os testes, use `./mvnw test` ou `./mvnw.cmd test`. Eles usam Testcontainers e precisam do Docker ativo. O Flyway aplica as migrações ao iniciar a API; o Hibernate valida o esquema.
