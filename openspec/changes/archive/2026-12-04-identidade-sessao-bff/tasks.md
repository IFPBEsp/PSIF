# Tasks

## 1. Configuração, dependências e modelo de sessão

- [x] 1.1 Adicionar `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server` e `spring-security-test` ao `backend/pom.xml`, verificando que o projeto compila com `./mvnw test-compile`.
- [x] 1.2 Criar migration Liquibase `015_create_user_sessions_table.sql` com tabela `user_sessions`, índices, constraints e bloco `rollback`, validando a aplicação e o schema em teste de integração com PostgreSQL (`*IT`).
- [x] 1.3 Declarar as novas variáveis (`AUTH_JWT_SECRET`, `AUTH_INITIAL_ADMIN_NAME`, `AUTH_INITIAL_ADMIN_EMAIL`, `AUTH_INITIAL_ADMIN_PASSWORD`, `AUTH_INITIAL_ADMIN_JOB_TITLE`, `AUTH_ACCESS_COOKIE_NAME`, `AUTH_REFRESH_COOKIE_NAME`) sem segredos em `.env.example` e `frontend/.env.example`, repassá-las em `application.properties`, `application-dev.properties`, `docker-compose.dev.yml` e `docker-compose.prod.yml`, e documentá-las em `docs/foundation/contracts.md`, verificando startup em `dev` e validação de tamanho mínimo de segredo fora de `dev`.

## 2. Bootstrap inicial (`RG-27`) e política de senha (`RG-03`)

- [x] 2.1 Criar estrutura inicial dos módulos `users` e `auth` seguindo a arquitetura por domínio, com entidade/repositório mínimo de usuário, `PasswordEncoder` `{bcrypt}` e validador de senha conforme `RG-03` (mínimo de 8 caracteres com letras e números), verificados por testes unitários (`*Test`).
- [x] 2.2 Implementar `ApplicationRunner` idempotente para criar a primeira conta `PSYCHOPEDAGOGUE` na situação `AWAITING_FIRST_ACCESS` a partir das variáveis de implantação quando nenhuma conta desse perfil existir (`RG-27`), validando com testes de integração (`*IT`) a criação única, a rejeição de senha fora da regra `RG-03` e a convivência com o seed em `dev`.

## 3. Sessão no servidor, segurança HTTP e endpoints de autenticação

- [x] 3.1 Implementar emissão e validação de JWT curto (HS256 via `NimbusJwtEncoder`/`NimbusJwtDecoder`) e serviço de sessões persistidas em `user_sessions` com rotação de `refresh_token` em hash SHA-256, janela de inatividade de 2 horas (`RG-28`), logout, `revokeOtherSessions` preservando a sessão atual (`T04 RN-06`) e `revokeAllSessions`, verificados por testes unitários e de integração (`*IT`).
- [x] 3.2 Configurar `SecurityFilterChain` e filtro de validação de sessão no servidor aplicando corte imediato de usuário `INACTIVE` (`RG-05`) e de `GUARDIAN` sem aluno ativo menor de 18 anos ou com autorização vigente (`RG-17` no fuso `America/Sao_Paulo`), diferenciação via `ProblemDetail.type` (`account-disabled`, `session-ended`, `first-access-required`) e bloqueio de rotas de negócio para `AWAITING_FIRST_ACCESS`, validados com testes de integração (`*IT`).
- [x] 3.3 Implementar `POST /auth/login` (erro genérico uniforme para e-mail inexistente, senha errada, conta inativa ou responsável sem acesso), `POST /auth/refresh`, `POST /auth/logout` e `GET /auth/me` (retornando `id`, `name`, `email`, `role`, `jobTitle`, `status` e `permissions` como lista de identificadores textuais, vazia até o catálogo ser definido na entrega de autorização por perfil), verificados por testes de integração (`*IT`) e publicação no `/v3/api-docs`.
- [x] 3.4 Implementar `AuthDevController` (`GET /auth/dev-users` e `POST /auth/dev-login`) anotado com `@Profile("dev")` reutilizando o fluxo real de criação de sessão e tokens, verificando com testes de integração (`*IT`) que funciona no perfil `dev` e não existe fora dele.

## 4. Contrato OpenAPI e camada BFF no Next.js

- [x] 4.1 Subir o backend em `dev` e regenerar os contratos em `frontend/src/generated/api` com `pnpm api:generate`, confirmando compilação TypeScript sem edições manuais nos arquivos gerados.
- [x] 4.2 Implementar helpers server-only no `frontend/src/shared/lib/api/` para gerenciar cookies `httpOnly` (`sameSite`, `secure` em produção), anexar credenciais no `authenticatedFetch`, executar refresh transparente com deduplicação e limpar cookies em caso de falha ou corte de acesso, cobertos por testes em Vitest (`*.test.ts`).
- [x] 4.3 Implementar Route Handlers BFF em `frontend/src/app/api/auth/` (`login`, `refresh`, `logout`, `me`, e `dev-login`/`dev-users` bloqueados fora de `APP_ENV === "dev"`) e interceptação de sessão no proxy/middleware do Next.js para manter os cookies atualizados em navegações SSR, com testes em Vitest cobrindo fluxo feliz, refresh, logout e bloqueio de `dev-login`.

## 5. Integração da casca autenticada, estados `T26` e `dev-login`

- [x] 5.1 Integrar `GET /auth/me` e logout na casca (`frontend/src/app/(admin)/layout.tsx` e `SidebarUserCard`), substituindo os dados provisórios pelo usuário autenticado e tornando funcional a ação "Sair", com testes em Vitest.
- [x] 5.2 Implementar apresentação na casca dos estados `T26` "Sessão encerrada" (com ação "Entrar" preservando a rota original) e "Acesso desativado" (com ação "Sair"), além do tratamento de sessão com `AWAITING_FIRST_ACCESS`, validados por testes em Vitest.
- [x] 5.3 Implementar rota `/dev-login` restrita no servidor a `APP_ENV === "dev"` (retornando `notFound()` fora de `dev`) para autenticar qualquer usuário do seed pelo BFF e redirecionar para a aplicação, coberta por testes em Vitest.

## 6. Validação final integrada

- [x] 6.1 Executar `./mvnw verify` no `backend` e confirmar que todos os testes unitários e de integração com Testcontainers passam sem falhas ou skips.
- [x] 6.2 Executar `pnpm lint`, `pnpm typecheck`, `pnpm test` e `pnpm build` no `frontend`, confirmando build `standalone` sem erros de importação `server-only` em Client Components.
- [x] 6.3 Validar no ambiente Compose `dev` (e em verificação de perfil não `dev`) todos os critérios aplicáveis: login de desenvolvimento via `/dev-login`, exibição do usuário na casca, expiração/revogação (`Sessão encerrada`), corte de usuário inativo (`Acesso desativado`), ausência de tokens no JavaScript do navegador e indisponibilidade das rotas `dev` fora do ambiente `dev`.
