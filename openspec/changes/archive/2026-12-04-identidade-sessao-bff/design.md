# Design

## Context

Veja `proposal.md` para a motivação e os limites de escopo desta entrega.

Estado atual observado no repositório:
- O schema do banco já possui `users` (`password_hash`, `role`, `job_title`, `status`, `first_access_completed_at`), `students`, `guardians`, `student_guardians`, `guardian_access_authorizations` e `014_seed_dev_data.sql` com hashes `{bcrypt}` e contas `ACTIVE` e `AWAITING_FIRST_ACCESS`.
- O backend (`Spring Boot 4.1.1`) ainda não possui `spring-boot-starter-security`, suporte a JWT nem tabela de sessões; já possui `GlobalExceptionHandler` e `ProblemDetailFactory` com `type`, `title`, `status`, `detail` e `fields`.
- O frontend (`Next.js 16`) já possui o layout base `(admin)`, `backendFetch` (`server-only`), `mapApiError` (que já extrai `type`, `title`, `status`, `detail`) e `SidebarUserCard` com dados provisórios.

## Goals / Non-Goals

**Goals:**
- Estabelecer sessão persistida no servidor (`user_sessions`) acoplada a JWT curto de acesso e refresh token com rotação.
- Garantir corte imediato de usuários inativos (`RG-05`), expiração por 2 horas sem uso (`RG-28`) e revogação seletiva de outras sessões (`T04 RN-06`).
- Disponibilizar login real, login de desenvolvimento restrito ao ambiente `dev`, `GET /auth/me` e logout através do BFF com cookies `httpOnly`.
- Preparar a casca autenticada para reagir aos estados `T26` de "Sessão encerrada" e "Acesso desativado", mantendo compatibilidade com o fluxo futuro de primeiro acesso e termos.

**Non-Goals:**
- Regras de autorização por tela/ação (`403`/`404` de `RG-13`), política de visibilidade de alunos e serviço compartilhado de gestão de credenciais.
- Bloqueio por tentativas (`RG-04`), telas de login/primeiro acesso e versionamento/aceite de termos (`RG-06`).

## Decisions

### 1. Modelo híbrido JWT curto + tabela `user_sessions` no servidor
Cada login (real ou `dev`) cria uma linha em `user_sessions` contendo `id`, `user_id`, `refresh_token_hash` (SHA-256), `last_activity_at`, `revoked_at`, `revocation_reason` e `created_at`. O `access_token` é um JWT assinado (HS256 via `NimbusJwtEncoder`/`NimbusJwtDecoder` do ecossistema Spring Security OAuth2 Resource Server) com validade curta (10 minutos) carregando `sub` (`userId`) e `sid` (`sessionId`). O filtro de autenticação no backend valida a assinatura do JWT, consulta a sessão e o usuário atual, verifica `INACTIVE` (`RG-05`), verifica `now() - last_activity_at <= 2h` (`RG-28`) e atualiza `last_activity_at`.

- **Racional**: JWT stateless puro não permite encerramento por inatividade de 2 horas, revogação das outras sessões (`T04 RN-06`) nem corte imediato de usuário inativado (`RG-05`). Usar `OAuth2 Resource Server` evita dependência JWT fora do BOM gerenciado pelo Spring Boot.
- **Alternativa rejeitada**: Sessão opaca em Redis ou Spring Session JDBC sem JWT. Rejeitada para não introduzir infraestrutura nova no Compose (`docs/backend/architecture-and-stack.md`) e para manter o contrato previsto de JWT + refresh token (`docs/frontend/architecture-and-stack.md`, seção 4).

### 2. Verificação dinâmica de acesso do `GUARDIAN` na sessão (`RG-05` + `RG-17`)
Além de verificar `users.status == 'ACTIVE'` (ou `'AWAITING_FIRST_ACCESS'` no fluxo restrito), quando `role == 'GUARDIAN'` o validador de sessão e o login verificam se existe ao menos um vínculo aberto em `student_guardians` (`unlinked_at IS NULL`) com `students.status = 'ACTIVE'` onde o aluno seja menor de 18 anos na data atual em `America/Sao_Paulo` (`RG-18`) ou possua autorização vigente em `guardian_access_authorizations` (`revoked_at IS NULL`).

- **Racional**: Quando um aluno vinculado completa 18 anos sem autorização, o responsável perde o acesso imediatamente na próxima ação sem depender de job noturno que atualize `users.status`.
- **Alternativa rejeitada**: Confiar apenas na coluna `users.status` até a entrega de um job agendado ou módulo de cadastro. Rejeitada porque deixaria janela de acesso indevido após o aniversário de 18 anos.

### 3. Diferenciação de estados `T26` via `ProblemDetail.type`
Em vez de introduzir um envelope novo de erro ou campo fora do padrão, o backend distingue os cenários `401`/`403` usando URIs semânticas no campo `type` do `ProblemDetail` (já preservado por `mapApiError` no frontend):
- `urn:psif:auth:account-disabled` (`401`): sessão cortada por usuário inativo ou responsável sem aluno ativo com acesso permitido (`RG-05`).
- `urn:psif:auth:session-ended` (`401`): sessão expirada por 2 horas sem uso (`RG-28`), revogada em logout ou encerrada por troca/redefinição de senha (`T04 RN-06`).
- `urn:psif:auth:first-access-required` (`403`): usuário `AWAITING_FIRST_ACCESS` acessando rota de negócio fora de `/auth/*`.
- No `POST /auth/login`, credencial inválida, e-mail inexistente ou conta inativa retornam `401` padrão com mensagem genérica (`T01 RN-06`), sem revelar o motivo.

- **Racional**: Mantém 100% de compatibilidade com `ProblemDetailFactory` e `api-error.ts` sem acoplar o BFF a comparações frágeis de texto em português.
- **Alternativa rejeitada**: Diferenciar por código numérico HTTP não padrão ou parsing da string `detail`. Rejeitada por fragilidade de contrato e violação às convenções HTTP REST.

### 4. Login de desenvolvimento (`@Profile("dev")`) usando o fluxo real de sessão
O backend registra `AuthDevController` (`GET /auth/dev-users` e `POST /auth/dev-login`) anotado com `@Profile("dev")`. O frontend expõe `/dev-login` e `/api/auth/dev-login` somente quando `APP_ENV === "dev"` (no servidor), retornando `404` em qualquer outro ambiente. Ao escolher um usuário do seed, o fluxo gera exatamente uma sessão em `user_sessions`, JWT, refresh token e cookies `httpOnly`.

- **Racional**: Elimina qualquer código de autenticação falso ou bypass de segurança e garante em tempo de inicialização que o endpoint não existe em produção.
- **Alternativa rejeitada**: Header falso em dev (ex.: `X-Dev-User-Id`). Rejeitada porque não exercitaria cookies `httpOnly`, refresh token nem corte de sessão, exigindo reescrever o BFF depois.

### 5. Renovação de cookies no Next.js App Router via proxy/middleware + Route Handlers
No Next.js App Router, Server Components leem `cookies()` mas não podem gravar `Set-Cookie` na resposta HTTP. Para garantir refresh transparente tanto em navegação de página quanto em chamadas client-side via BFF:
1. O `proxy.ts` (ou `middleware.ts` conforme convenção do Next.js 16) intercepta rotas autenticadas de página, detecta `access_token` ausente ou expirado na presença de `refresh_token`, executa o refresh contra o backend e injeta os cookies atualizados tanto na requisição encaminhada ao Server Component quanto na resposta ao navegador.
2. Route Handlers (`/api/**`) e `authenticatedFetch` também suportam refresh em chamadas diretas da API BFF, atualizando os cookies na `NextResponse` e limpando-os quando o backend devolve `session-ended` ou `account-disabled`.

- **Racional**: Evita falha silenciosa de refresh quando o `access_token` de 10 minutos expira entre navegações SSR, mantendo os tokens 100% em cookies `httpOnly`.
- **Alternativa rejeitada**: Fazer refresh apenas dentro de Client Components ou não renovar em navegação SSR. Rejeitada porque encerraria a sessão do usuário a cada 10 minutos apesar do limite de 2 horas de `RG-28`.

### 6. Bootstrap idempotente da primeira Psicopedagoga em `AWAITING_FIRST_ACCESS` (`RG-27`)
Um `ApplicationRunner` no startup do backend verifica se já existe ao menos um usuário com `role = 'PSYCHOPEDAGOGUE'`. Se existir, não executa nada (permitindo que `dev` suba com o seed sem exigir variáveis de bootstrap). Se não existir, exige `AUTH_INITIAL_ADMIN_NAME`, `AUTH_INITIAL_ADMIN_EMAIL`, `AUTH_INITIAL_ADMIN_PASSWORD` e `AUTH_INITIAL_ADMIN_JOB_TITLE`, valida a regra `RG-03` e cria a conta uma única vez com hash `{bcrypt}` na situação `AWAITING_FIRST_ACCESS` (`first_access_completed_at = null`).

- **Racional**: Cumpre `RG-27` de forma idempotente sem conflitar com `014_seed_dev_data.sql` e alinha-se a `RG-03` e `T01`, garantindo que a primeira conta também passe pela definição de senha pessoal e aceite dos termos no primeiro acesso.
- **Alternativa rejeitada**: Criar a conta já como `ACTIVE` ou usar migration SQL com placeholders. A criação direta como `ACTIVE` pularia o primeiro acesso e o aceite dos termos de uso; migrations SQL dependeriam de segredos variáveis por ambiente e hash dinâmico em SQL.

### 7. `permissions` do `/auth/me` apenas com a forma definida nesta entrega
O contrato de `GET /auth/me` já devolve `permissions` como lista de identificadores textuais (`string[]`), mas o catálogo de permissões pertence à entrega de autorização por perfil (`RG-13` e matriz de permissões da seção 10 do índice). Nesta entrega o campo é retornado como lista vazia e nenhuma tela filtra menu ou ação por ele.

- **Racional**: mantém o formato do contrato estável para o client Orval e para a casca, evitando regenerar o contrato quando o catálogo for definido. Lista vazia significa "catálogo ainda não definido", não "sem acesso": o bloqueio continua sendo feito no backend por situação da conta e validade da sessão.
- **Alternativa rejeitada**: devolver permissões aproximadas por perfil agora. Seriam um conjunto inventado fora da matriz de permissões, substituído depois, com risco de a casca passar a depender de um recorte que muda.

## Risks / Trade-offs

- **Concorrência de refresh em abas/requisições paralelas** → A rotação do `refresh_token` pode invalidar o token enquanto uma segunda requisição paralela tenta usá-lo. **Mitigação**: garantir serialização/lock otimista no backend e deduplicação por sessão no BFF ao renovar cookies, atualizando os cookies atomicamente e evitando encerrar a sessão quando um token mais novo já tiver sido emitido na mesma janela curta.
- **Escrita excessiva em `user_sessions.last_activity_at` sob rajadas de requests** → Cada tela dispara múltiplas requisições simultâneas. **Mitigação**: atualizar `last_activity_at` somente quando o intervalo desde a última gravação ultrapassar um limiar curto (ex.: 60 segundos), preservando precisão muito abaixo das 2 horas com mínimo impacto de escrita no Postgres.
- **`AUTH_JWT_SECRET` ausente ou curto em ambientes novos** → Falha de inicialização ou assinatura fraca. **Mitigação**: validar na inicialização que o segredo tem tamanho mínimo adequado para HS256 (mínimo 32 bytes) em produção, mantendo fallback explícito apenas no `application-dev.properties` e documentando a variável vazia no `.env.example`.
- **Casca acessada antes da tela final de login (`T01`)** → Usuário sem sessão ou com "Sessão encerrada" fora de `dev` ainda não terá a tela completa de login e primeiro acesso. **Mitigação**: em `dev`, a ação "Entrar" aponta para `/dev-login`; fora de `dev`, aponta para `/login` conforme contrato da `T26`, mantendo os estados `T26` ("Sessão encerrada" e "Acesso desativado") funcionais e testados na casca.

## Migration Plan

1. Adicionar dependências `spring-boot-starter-security` e `spring-boot-starter-oauth2-resource-server` (e suporte de testes de segurança) no `backend/pom.xml`.
2. Criar migration Liquibase `015_create_user_sessions_table.sql` com `rollback` explícito.
3. Atualizar `.env.example` (raiz e `frontend`), `docker-compose.dev.yml`, `docker-compose.prod.yml` e `docs/foundation/contracts.md` com as novas variáveis de autenticação (`AUTH_JWT_SECRET`, `AUTH_INITIAL_ADMIN_*`, `AUTH_ACCESS_COOKIE_NAME`, `AUTH_REFRESH_COOKIE_NAME`).
4. Subir o backend em `dev` e regenerar o client Orval em `frontend/src/generated/api` com `pnpm api:generate`.
