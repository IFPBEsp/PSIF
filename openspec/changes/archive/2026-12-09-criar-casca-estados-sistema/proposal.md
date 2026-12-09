## Why

Todas as telas do PSIF aparecem dentro do mesmo layout, com o menu do perfil, o lugar do sino e o menu do usuário, e usam os mesmos estados de erro. Sem uma casca que filtre o menu pelo perfil, bloqueie rotas e mostre os estados da T26, cada tela trataria sessão expirada, acesso negado e item não encontrado do seu jeito, quebrando a RG-13, a RG-28 e a RN-11 da T26. Esta mudança completa o layout base da fundação com o que depende do usuário autenticado e implementa a T26, antes das telas que a usam: T01, T02, T03, T04, T06 e T08.

## What Changes

- Reescreve a configuração de navegação com os itens da seção 8 do índice que são da fase 1, filtrados por perfil e por permissão. Cada item tem `available`, e item de tela ainda não entregue não aparece.
- Cria o mapa de acesso por rota, separado do menu, com regra por prefixo e sub-rota (`/x`, `/x/new`, `/x/[id]`, `/x/[id]/edit`). Perfil sem permissão vê "Acesso negado" dentro do layout, também em navegação client-side.
- Reestrutura o cabeçalho como barra de topo com o lugar do sino (preenchido com a T03), o aluno escolhido do responsável e o menu do usuário com Minha conta, Aparência e Sair. Ajuda não aparece (fase 5). No toque, o menu do usuário abre em folha.
- Redireciona quem nunca entrou para o login guardando a tela de destino com a query. Quem teve a sessão encerrada vê "Sessão encerrada" e volta para a tela em que estava depois de entrar (RG-28).
- Implementa os 7 estados da T26 com os textos do PRD num lugar só, com o layout logado e o layout sem login. "Acesso desativado" encerra a sessão. "Sem conexão" e "Erro inesperado" aparecem em tela inteira ao abrir uma tela e como aviso com "Tentar de novo" ao falhar uma ação.
- Cria o aluno escolhido do responsável (T02 RN-14 e RN-20): cookie próprio validado no servidor, escolha por Server Action, cabeçalho em todas as telas com "Trocar aluno" e uma escolha provisória no Início, que a T02 troca pelos cartões.
- Adiciona ao backend `GET /me/students`, que lista os alunos ativos do responsável com acesso permitido.
- Documenta os cookies novos em `docs/foundation/contracts.md` e as variáveis de nome deles em `.env.example` e nos `docker-compose`.

Não-objetivos:

- Conteúdo do sino e tela de notificações (T03). A rota `/unavailable` fica pronta para a T03 usar.
- Tela de login real (T01). A rota `login` do BFF já aceita `next`.
- Tela Minha conta (T04). O item fica escondido até ela existir.
- Blocos e cartões do Início (T02) e tela Perfil do aluno (T08).
- Atualização da versão do Next.js.

## Capabilities

### New Capabilities

- `casca-autenticada`: menu por perfil, acesso por rota, cabeçalho com menu do usuário, gaveta no celular e navegação pelo teclado.
- `estados-sistema`: os 7 estados da T26, com layout logado e sem login, e o aviso com "Tentar de novo" na própria tela.
- `aluno-escolhido`: escolha, guarda, validação e exibição do aluno escolhido do responsável.

### Modified Capabilities

- `sessao-bff`: separa "nunca entrou" de "sessão encerrada", guarda a query no retorno, valida o `next` contra redirect aberto e faz "Acesso desativado" encerrar a sessão.
- `autorizacao-permissoes`: o menu passa a filtrar por perfil e por entrega, e o bloqueio de rota vale também na navegação client-side.
- `visibilidade-alunos`: adiciona a lista dos alunos do responsável autenticado.
- `formulario-padrao`: a falha ao salvar por conexão ou erro do sistema oferece "Tentar de novo" com o que foi digitado.
- `confirmacao-acao`: a confirmação que falhou por conexão ou erro do sistema oferece "Tentar de novo".

## Impact

- `backend/src/main/java/br/edu/ifpb/psif/students`: `GuardianStudent`, `GuardianStudentsController`, `GuardianStudentResponse`, `StudentVisibilityService` e `StudentVisibilityRepository`. Teste `GuardianStudentsControllerIT`.
- `frontend/src/config`: `navigation.config.ts` e `route-access.config.ts`.
- `frontend/src/app/(admin)`: `layout.tsx`, `page.tsx`, `error.tsx`, `not-found.tsx`, `unavailable/`, `[...slug]/`; remove a página provisória `profile/`.
- `frontend/src/app`: `global-error.tsx`, `not-found.tsx`, `fonts.ts`, `dev-login/page.tsx` e as rotas `api/auth/{login,dev-login,logout}`.
- `frontend/src/proxy.ts`: limpeza do header de estado, query no retorno, cookies na desativação e renovação da escolha do aluno.
- `frontend/src/features/auth`: sessão, gate de rota, menu do usuário, avatar e estados de sessão.
- `frontend/src/features/guardian-students`: feature nova.
- `frontend/src/shared`: estados, cabeçalho, sidebar, `dropdown-menu`, `return-to`, `system-states`, `session-cookies`, `api-error`, `theme` e o aviso de ação.
- `frontend/src/generated/api`: client do Orval para `/me/students`.
- `docs/foundation/contracts.md`, `.env.example`, `frontend/.env.example`, `docker-compose.dev.yml` e `docker-compose.prod.yml`.
