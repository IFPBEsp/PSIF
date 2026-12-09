## 1. Backend: alunos do responsável

- [x] 1.1 Criar `GuardianStudent` e a consulta dos alunos do responsável em `StudentVisibilityRepository`, reaproveitando o predicado da view `guardian_student_access` e a turma da matrícula aberta
- [x] 1.2 Criar `StudentVisibilityService.listGuardianStudents`, que recusa quem não é responsável com `ForbiddenException`
- [x] 1.3 Criar `GuardianStudentsController` (`GET /me/students`) e `GuardianStudentResponse`, com OpenAPI `listMyStudents` e a tag "Alunos do responsavel"
- [x] 1.4 Testar responsável com dois alunos, aluno inativo, vínculo desfeito, maior sem autorização, outros perfis (403) e sem sessão (401) (`GuardianStudentsControllerIT`, 5 testes)
- [x] 1.5 Gerar o client com `pnpm api:generate` (`generated/api/alunos-do-responsavel`, `schemas/guardianStudentResponse.ts`)

## 2. Menu e acesso por rota

- [x] 2.1 Reescrever `navigation.config.ts` com os itens da fase 1 da seção 8, com `roles`, `permission` e `available`, e `menuFor(user)` (`navigation.config.test.ts`, com o menu de cada perfil do seed em `test/fixtures/seed-users.ts`)
- [x] 2.2 Criar `route-access.config.ts` com `canAccessRoute` por prefixo e sub-rota (`route-access.config.test.ts`)
- [x] 2.3 Criar `RouteAccessGate` com `usePathname()` e `decideRouteAccess`, e `requireRouteAccess()` para as páginas (`route-access.test.ts`)
- [x] 2.4 Criar `(admin)/[...slug]` para endereços desconhecidos passarem pela casca
- [x] 2.5 Fazer o rótulo de `/profile` nos breadcrumbs seguir o perfil (`breadcrumbs.test.ts`)

## 3. Topo e gaveta

- [x] 3.1 Criar `dropdown-menu.tsx` nos tokens do design system
- [x] 3.2 Reestruturar `AppHeader` como barra de topo de 64px com a cor da sidebar, fixa, fora do `<main>`, com os lugares do aluno escolhido e do sino, e o ☰ à direita no celular
- [x] 3.3 Criar `UserMenu` com Minha conta (escondida até a T04 existir, `availableUserMenuItems`), Aparência e Sair, em dropdown com mouse e em folha no toque (`use-fine-pointer.ts`)
- [x] 3.4 Alinhar o topo da sidebar com o cabeçalho e afastar a busca do topo
- [x] 3.5 Levar o foco ao item ativo ao abrir a gaveta e devolvê-lo ao ☰ ao fechar (`ui/sidebar.tsx` com `useReturnFocus`)
- [x] 3.6 Trocar o `<main>` do `SidebarInset` pelo `<main id="conteudo">` do layout, com o skip link
- [x] 3.7 Remover a página provisória `/profile` e o "Sair" duplicado do cartão da sidebar
- [x] 3.8 Começar com a sidebar recolhida entre `md` e `lg` e respeitar a escolha salva (`sidebar-state.test.ts`)
- [x] 3.9 Fechar a gaveta com um Esc só, sem o Tooltip do item ativo no celular, e dar alvo de 44px ao skip link
- [x] 3.10 Levar o Sair ao login sem a tela anterior, que só volta depois de "Sessão encerrada"

## 4. Sessão e retorno

- [x] 4.1 Gravar pathname mais query num header próprio no proxy e usá-lo no `loginHref` (`return-to.test.ts`, `proxy.test.ts`)
- [x] 4.2 Criar `safeReturnTo`, que rejeita `//`, `\`, caracteres de controle e origem externa, e usá-lo no login de dev e no cookie de escolha (`return-to.test.ts`)
- [x] 4.3 Criar o cookie `psif_session_hint` e o estado `unauthenticated` com redirect ao login, sem loop na rota de login (`session-cookies.test.ts`, `current-user.test.ts`, `session-state-content.test.ts`)
- [x] 4.4 Descartar no proxy o header de estado de sessão vindo do cliente (`proxy.test.ts`)
- [x] 4.5 Apagar os cookies no proxy e encerrar a sessão ao mostrar "Acesso desativado" (`proxy.test.ts`, `end-session-on-mount.tsx`)
- [x] 4.6 Unificar `isUnauthorizedError` e `writeCookies` (`api-error.test.ts`)

## 5. Estados da T26

- [x] 5.1 Criar `system-states.ts` com título, mensagem e ações dos 7 estados (`system-states.test.ts`)
- [x] 5.2 Corrigir "Não encontrado" e criar a versão sem login com "Entrar" (`not-found-state.tsx`, `app/not-found.tsx`, `public-state-shell.tsx`)
- [x] 5.3 Criar "Item indisponível" e a rota `/unavailable`
- [x] 5.4 Mostrar a marca do sistema em "Sessão encerrada" (`session-state-screen.tsx`)
- [x] 5.5 Criar `ErrorState` com "Sem conexão" e "Erro inesperado" em `(admin)/error.tsx` e `global-error.tsx`, com fonte e tema na raiz (`submit-error-message.test.ts`, `theme.test.ts`)
- [x] 5.6 Criar `ActionErrorAlert` com "Tentar de novo" no formulário e na confirmação, derivado do tipo de falha (`submit-error-message.test.ts`)
- [x] 5.7 Pôr o foco no título do estado ao aparecer (`state-title.tsx`)
- [x] 5.8 Levar a ação que recebe sessão encerrada ou acesso desativado à tela do estado, por `useSessionStateRefresh` no formulário, na confirmação e na escolha do aluno (`session-state.ts`, `action-result.test.ts`, `select-student.action.test.ts`)
- [x] 5.9 Mostrar "Entrar" no erro sem login, com o ambiente lido no cliente (`app.config.test.ts`, `session-state-content.test.ts`)
- [x] 5.10 Extrair a decisão de falha e de "Tentar de novo" para funções puras (`submit-failure.test.ts`)
- [x] 5.11 Limitar o cartão dos estados a 720px com `StatePageContainer`, também no "Acesso negado" do gate

## 6. Aluno escolhido

- [x] 6.1 Criar o cookie `psif_selected_student` com escrita, leitura, renovação no proxy e regras de login com e sem `next` (`selected-student-cookie.test.ts`)
- [x] 6.2 Criar `resolveSelectedStudent`, que valida `userId` e a lista e escolhe sozinho com um aluno (`resolve-selected-student.test.ts`)
- [x] 6.3 Criar `getGuardianStudentsContext` com `cache()` e `getSelectedStudent()` para as telas (`guardian-students.test.ts`)
- [x] 6.4 Criar `selectStudentAction` com Zod, sessão, perfil e lista (`select-student.action.test.ts`)
- [x] 6.5 Manter o cookie no login com `next` e apagá-lo sem ele e no Sair (`login/route.test.ts`, `dev-login/route.test.ts`, `logout/route.test.ts`)
- [x] 6.6 Criar `SelectedStudentHeader`, que não derruba a casca se a lista falhar, e o `StudentPicker` provisório no Início, com `aria-pressed` e `aria-disabled`
- [x] 6.7 Mostrar o aluno em duas linhas abaixo de `md`, com o alvo de 44px no "Trocar aluno"
- [x] 6.8 Esconder "Escolher aluno" e "Trocar aluno" no Início, onde a escolha já aparece (`student-choice-path.test.ts`)
- [x] 6.9 Oferecer "Tentar de novo" na escolha do aluno quando a falha for de conexão ou do sistema
- [x] 6.10 Criar `requireRouteAccess()` e `AccessDeniedPage` para as páginas com regra de acesso não enviarem o conteúdo negado (medido no HTML e no payload)

## 7. Documentação

- [x] 7.1 Documentar os cookies em `docs/foundation/contracts.md` (seção 4.1) e as variáveis `AUTH_SESSION_HINT_COOKIE_NAME` e `AUTH_SELECTED_STUDENT_COOKIE_NAME` nos `.env.example` e nos `docker-compose`

## 8. Validação

- [x] 8.1 Rodar `pnpm typecheck`, `pnpm lint`, `pnpm test` e `pnpm exec prettier --check src` no frontend, sem erros
- [x] 8.2 Rodar `./mvnw -B verify` no backend, sem falhas
- [x] 8.3 Conferir no navegador com o login de dev: menu por perfil, "Acesso negado" do Professor em `/courses/new` depois de entrar pelo `next`, "Não encontrado" dentro da casca, escolha e troca do aluno da Maria Silva, escolha automática da Rosa Costa, escolha mantida no login com `next` e apagada no Sair
- [x] 8.4 Conferir a gaveta e o menu do usuário pelo teclado e no toque, e a responsividade em 375, 768, 1280 e 1440px, nos temas claro e escuro, sem rolagem horizontal, com o topo de 64px alinhado à sidebar, alvos de 44px no toque e contraste de 4.5:1
- [x] 8.5 Conferir os critérios de aceite da casca e da T26 numa matriz com evidência por critério; os que dependem de outras telas (T01, T03, T04, T08 e T13) ficam com as peças prontas
- [x] 8.6 Rodar `pnpm build` sem erros e conferir que nenhum comentário novo entrou no código
