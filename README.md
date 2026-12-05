# Winmei

API do portf�lio da Winmei. Cadastra projetos, funcion�rios e not�cias; um projeto pode ter v�rios funcion�rios. N�o h� interface web do portf�lio neste reposit�rio.

## Rodar com Docker

Copie `.env.example` para `.env` e preencha `DB_PASSWORD`, `JWT_SECRET` (uma chave aleat�ria de pelo menos 32 caracteres) e `ADMIN_PASSWORD` (pelo menos 12 caracteres). O `.env` n�o deve ser enviado ao reposit�rio.

```powershell
Copy-Item .env.example .env
docker compose up -d --build
docker compose ps
```

A API fica em `http://localhost:8080/winmei` e o Swagger em `http://localhost:8080/winmei/swagger-ui.html`. O PostgreSQL usa a porta 5433 no computador, para n�o disputar a 5432 de uma instala��o local. As portas podem ser alteradas no `.env`.

O primeiro administrador � criado na primeira inicializa��o com `ADMIN_EMAIL` e `ADMIN_PASSWORD`. Se j� houver usu�rios no banco, essas vari�veis n�o alteram senhas existentes. O banco fica num volume; `docker compose down` preserva os dados.

## Testar os endpoints

As consultas `GET` s�o p�blicas, mas mostram apenas projetos e funcion�rios ativos e not�cias publicadas. Nos projetos p�blicos, os v�nculos com funcion�rios inativos tamb�m ficam ocultos. Com token de administrador, as mesmas consultas mostram todos os registros e v�nculos. Para cadastrar, editar ou excluir, chame `POST /winmei/auth/login` com o e-mail e a senha do administrador. A resposta cont�m um token v�lido por uma hora. No Swagger, clique em **Authorize** e cole o token; nas chamadas HTTP, envie `Authorization: Bearer <token>`.

Exemplo de login:

```json
{"email":"admin@winmei.local","senha":"sua-senha-do-env"}
```

O endpoint `POST /winmei/usuarios` cria outro administrador e exige token de administrador. N�o existe cadastro p�blico de administradores. Os endpoints dos tr�s recursos est�o agrupados no Swagger. A especifica��o JSON fica em `/winmei/api-docs`.

## Desenvolvimento local

Com o banco dispon�vel, configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_EMAIL` e `ADMIN_PASSWORD` e rode `./mvnw spring-boot:run` (no Windows, `./mvnw.cmd spring-boot:run`). O padr�o de `DB_URL` aponta para `localhost:5432/winmei`; pelo Compose acima, use `jdbc:postgresql://localhost:5433/winmei`. N�o h� senha padr�o para o banco na execu��o local.

Para os testes, execute `./mvnw test` ou `./mvnw.cmd test`. Os testes usam Testcontainers, ent�o precisam do Docker ativo. O Flyway cria e atualiza as tabelas ao iniciar; o Hibernate valida o esquema.
