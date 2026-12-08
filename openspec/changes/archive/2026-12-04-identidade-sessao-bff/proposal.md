# Proposal

## Why

Todas as telas da fase 1 do PSIF dependem de identificar o usuário autenticado, manter a sessão ativa com controle no servidor e proteger o navegador mantendo os tokens no BFF. Sem essa base única, as demais trilhas da fase 1 não conseguem exercitar fluxos autenticados nem aplicar regras consistentes de sessão e corte de acesso.

## What Changes

- Adicionar configuração inicial da primeira conta `PSYCHOPEDAGOGUE` na implantação via variáveis de ambiente (`RG-27`), nascendo em `AWAITING_FIRST_ACCESS`, com declaração das novas variáveis no `.env.example` da raiz sem valores secretos.
- Implementar autenticação no backend com Spring Security, hash forte de senha (`{bcrypt}`), verificação de senha conforme `RG-03` e endpoint `POST /auth/login` com resposta uniforme de erro para credenciais inválidas ou usuário inativo (`T01 RN-06`).
- Implementar login de desenvolvimento (`POST /auth/dev-login` e listagem de apoio para o ambiente `dev`) ativo exclusivamente no perfil `dev`, reutilizando o mesmo mecanismo real de sessão e tokens.
- Implementar gestão de sessão no servidor (tabela `user_sessions`, JWT de acesso curto e refresh token rotacionado), cobrindo expiração após 2 horas sem uso (`RG-28`), `POST /auth/refresh`, `POST /auth/logout`, `GET /auth/me`, encerramento das outras sessões do usuário (`T04 RN-06`) e bloqueio de rotas de negócio para contas `AWAITING_FIRST_ACCESS`.
- Implementar corte imediato de usuário inativo na próxima ação (`RG-05`), incluindo o caso de responsável (`GUARDIAN`) sem aluno ativo vinculado com acesso permitido (`RG-17`), retornando `ProblemDetail` específico para distinguir "Acesso desativado" de "Sessão encerrada" (`T26`).
- Implementar a camada BFF de autenticação e sessão no Next.js com cookies `httpOnly`, Route Handlers em `/api/auth/*`, fetch autenticado com refresh automático, atualização da casca (`SidebarUserCard`, logout, estados `T26` de "Sessão encerrada" e "Acesso desativado") e rota `/dev-login` disponível apenas em `dev`.

### Fora de escopo (não objetivos)

- Autorização por perfil (`403`/`404` por tela e item segundo `RG-13`), filtro de menu por perfil, política de visibilidade de alunos (`RG-07` a `RG-09`, `RG-17` em listagens/detalhes) e serviço compartilhado de gestão de credenciais (`RG-02`, `RG-03` provisória e redefinição por terceiro).
- Telas de login real, primeiro acesso (troca da senha provisória e aceite de termos), bloqueio por 5 tentativas erradas (`RG-04`) e versionamento/aceite dos termos de uso (`RG-06`).
- Recuperação de senha por e-mail (fase 5) e restrição de campos por perfil em DTOs específicos (`RG-11`).

## Capabilities

### New Capabilities
- `autenticacao-usuario`: Autenticação com e-mail e senha, bootstrap da primeira conta Psicopedagoga (`RG-27`), login restrito de desenvolvimento, sessão limitada para `AWAITING_FIRST_ACCESS` e endpoint `GET /auth/me`.
- `gestao-sessao-servidor`: Persistência e ciclo de vida de sessões no servidor com expiração após 2 horas sem uso (`RG-28`), refresh token, logout, encerramento de outras sessões (`T04 RN-06`) e corte imediato de acesso inativo (`RG-05`) com respostas distintas de `T26`.
- `sessao-bff`: Armazenamento exclusivo de tokens em cookies `httpOnly` no Next.js BFF, Route Handlers de autenticação, proxy autenticado com refresh transparente e tratamento dos estados de sessão e acesso na casca.

### Modified Capabilities

## Impact

- **Backend**: adição de `spring-boot-starter-security` e suporte JWT em `backend/pom.xml`; nova migration Liquibase para `user_sessions`; novos módulos/pacotes `auth` e `users` (entidade/repositório mínimo para leitura e bootstrap); configuração de variáveis de ambiente em `application.properties`, `docker-compose.dev.yml`, `docker-compose.prod.yml` e `.env.example`.
- **Contratos e documentação**: atualização de `/v3/api-docs` e regeneração do client Orval em `frontend/src/generated/api`; registro das novas variáveis em `docs/foundation/contracts.md`.
- **Frontend / BFF**: novos Route Handlers em `frontend/src/app/api/auth/*`, atualização de `frontend/src/shared/lib/api/` (`authenticated-fetch`, `refresh-token`, tratamento de `ProblemDetail`), integração da sessão na casca `(admin)/layout.tsx` e `SidebarUserCard`, estados `T26` de sessão/acesso e rota `/dev-login` restrita ao ambiente `dev`.
