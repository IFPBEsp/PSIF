## Context

A fundação entregou um layout com sidebar, breadcrumbs e um menu de modelo, com itens que não existem no PSIF. A mudança de identidade e sessão trouxe identidade, sessão no BFF com cookies `httpOnly`, o catálogo de permissões e os estados "Sessão encerrada" e "Acesso desativado". O kit de lista e formulário trouxe as peças de lista, formulário e confirmação. Faltavam o menu da seção 8 do índice, o bloqueio de rota, o topo com o menu do usuário, a T26 completa e o aluno escolhido do responsável, que nenhum endpoint permitia listar.

O backend não usa o prefixo `/api`; o BFF faz a ponte. As permissões não separam Aluno de Responsável: os dois só têm `STUDENTS_VIEW`.

## Goals / Non-Goals

**Goals:**

- Uma casca única que aplica perfil, permissão, sessão e estados antes da tela, para que cada tela não repita essa lógica.
- Os textos da T26 num lugar só (RN-11).
- O aluno escolhido validado no servidor, sem confiar no navegador.
- Seguir o design system: barra de topo, gaveta no celular, folha no toque, alvo de 44px e foco visível.

**Non-Goals:**

- Telas de login, Minha conta, Notificações, Início e Perfil do aluno.
- Status HTTP 403 na resposta da tela negada.

## Decisions

### Menu por perfil, permissão e entrega
Cada item da navegação tem `roles`, `permission` opcional e `available`. `menuFor(user)` filtra pelos três. Item com `available: false` não aparece; o PR de cada tela o liga.
- Racional: a permissão sozinha não separa "Meu perfil" (Aluno) de "Perfil do aluno" (Responsável), e a tela não entregue não pode aparecer no menu. Com `available`, o menu cresce a cada entrega sem mudar a regra.
- Alternativa rejeitada: criar permissões novas no backend só para o menu. Mistura navegação com o contrato de autorização.

### Acesso por rota separado do menu
`route-access.config.ts` tem as regras por prefixo, com a regra mais longa vencendo e o segmento fixo ganhando de `[id]`. O layout decide a renderização inicial, e um `RouteAccessGate` cliente decide de novo a cada `usePathname()`. `requireRouteAccess()` fica para as páginas sensíveis chamarem no servidor.
- Racional: no App Router o layout não roda de novo em navegação client-side. Sem o gate, um link levaria a uma tela negada.
- Alternativa rejeitada: `forbidden()` do Next 16. Exige a flag experimental `authInterrupts`.
- Alternativa rejeitada: o layout trocar `children` pelo estado negado. O Next serializa o segmento da página à parte, e o conteúdo ainda ia no payload; além disso, a tela negada ficava presa ao navegar. Só a página chamando `requireRouteAccess()` deixa o conteúdo de fora, como foi medido no HTML e no payload.

### Rotas desconhecidas passam pela casca
Um `(admin)/[...slug]` chama `notFound()`. Assim, endereço desconhecido ou de tela ainda não entregue passa pelo layout: logado vê "Não encontrado" ou "Acesso negado" dentro da casca, sem login vai para o login.
- Racional: a RN-08 da T26 pede o estado dentro do layout normal para quem está logado.
- Alternativa rejeitada: deixar o `not-found` da raiz. Mostrava "Entrar" até para quem estava logado.

### Nunca entrou ou sessão encerrada
Um cookie `psif_session_hint` de 30 dias marca que o navegador teve sessão. Ele é gravado no login e em cada renovação, sobrevive à expiração e só é apagado no Sair. Sem tokens e sem o cookie, o layout redireciona ao login com `next`; com ele, mostra "Sessão encerrada".
- Racional: quando o cookie de renovação expira, o navegador o apaga, e sem uma marca não há como distinguir os dois casos. Quem não tem sessão deve ir direto ao login; a T26 pede "Sessão encerrada" para quem teve.
- Alternativa rejeitada: mostrar "Sessão encerrada" para todos. Quem abre o sistema pela primeira vez veria uma mensagem falsa.

### Retorno com query e `next` seguro
O proxy grava pathname mais search num header separado, sem o parâmetro `_rsc`, e o pathname puro continua sendo usado no acesso por rota. `safeReturnTo` aceita só caminho interno: rejeita `//`, `\`, caracteres de controle e origem diferente após `new URL`, e devolve o caminho normalizado.
- Racional: a RG-28 pede voltar à tela em que estava, com os filtros da RG-21. O WHATWG URL ignora `\t` e `\n`, o que abriria redirect para fora.
- Alternativa rejeitada: comparar só o prefixo `/`. Deixa passar `/\t/evil.com`.

### Aluno escolhido em cookie validado no servidor
O cookie `psif_selected_student` guarda `userId.studentId`, `httpOnly`, com 2 vezes a validade do cookie de renovação e renovado com a sessão. Na leitura, só vale se `userId` for o da sessão e o aluno estiver em `/me/students`. Com um aluno só, ele é o escolhido. No login, o cookie é mantido quando há `next` (volta de "Sessão encerrada", RN-20) e apagado sem ele (RN-14). No Sair, é apagado.
- Racional: a escolha precisa sobreviver à expiração por inatividade e sumir no próximo login normal. Com a mesma validade do cookie de renovação, ela expiraria junto com a sessão.
- Alternativa rejeitada: guardar no `localStorage`. O servidor não leria a escolha para renderizar o cabeçalho e o Perfil do aluno.

### Escolha por Server Action
`selectStudentAction` valida a entrada com Zod, confere sessão e perfil e só grava o cookie para aluno da lista do backend. `getGuardianStudentsContext` usa `cache()`, e o cabeçalho e a tela não repetem `/me/students` no mesmo request.
- Racional: é uma mutação da própria tela, o caso do §7 da arquitetura.
- Alternativa rejeitada: rota nova no BFF chamada pelo cliente. Adiciona um endpoint sem ganho.

### Falha da lista não derruba a casca
O cabeçalho do aluno escolhido captura a falha de `/me/students` e não renderiza nada. A página Início propaga o mesmo erro para o `error.tsx`.
- Racional: o cabeçalho roda no layout, acima do `error.tsx` do grupo. Sem a captura, um 500 levaria ao `global-error`, sem menu.

### Endpoint `GET /me/students` reaproveita a visibilidade
O serviço barra quem não é responsável (403) e lê a view `guardian_student_access`, que já aplica aluno ativo, vínculo e autorização de maioridade.
- Racional: uma regra só para "o responsável pode ver este aluno".
- Alternativa rejeitada: `@PreAuthorize` por permissão. Aluno e Responsável têm a mesma `STUDENTS_VIEW`.

### Textos da T26 num módulo
`system-states.ts` tem título, mensagem e ação dos 7 estados. "Sem conexão" e "Erro inesperado" saem de um `ErrorState` que decide por `navigator.onLine` e pelo tipo de falha. O aviso de ação ganhou "Tentar de novo", que repete o envio com os valores atuais.
- Racional: a RN-11 pede o mesmo texto em todas as telas.

### Topo e menu do usuário
O topo é uma barra de 64px com a cor da sidebar, fixa ao rolar, fora do `<main>` (landmark `banner`), alinhada ao topo da sidebar. O menu do usuário abre em dropdown com mouse e em folha no toque. O tema saiu da página provisória `/profile` para o grupo "Aparência" do menu.
- Racional: o §15 da arquitetura põe o tema no layout, e o DS pede a folha no toque (§5.12) e o ☰ à direita (§7.2). A página `/profile` era do modelo, não a T08.

## Risks / Trade-offs

- Um cookie a mais e uma validade dobrada para a escolha → mitigado pela validação de `userId` e da lista a cada leitura, e pela limpeza no Sair e no login sem `next`.
- "Minha conta" e os itens de menu escondidos até as telas existirem → mitigado por `available` numa configuração central; cada PR liga o seu.
- A tela negada responde HTTP 200 → mitigado pelo backend, que protege os dados. `requireRouteAccess()` fica pronto para cada página.
- O `next` do login pode ser abusado → mitigado por `safeReturnTo` com testes de `//`, `\` e caracteres de controle.
- O header de estado de sessão poderia vir do cliente → o proxy o apaga no início de cada requisição.

## Open Questions

- Quando o Next tornar `forbidden()` estável, a tela negada pode passar a responder 403.
