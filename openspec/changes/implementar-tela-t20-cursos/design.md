## Context

Veja `proposal.md` (Why) e as specs `tela-cursos` e `aviso-temporario`.

Estado na base (`main`, com a #45 e a #46 já integradas):

- Backend: `/courses` com `listCourses` (`q`, `status` = `ATIVOS`|`INATIVOS`|`TODOS`, `page`, `size`, `sort` só `code,asc`), `getCourse`, `createCourse` (201), `updateCourse`, `inactivateCourse` e `reactivateCourse`. `CourseResponse` tem `id`, `code`, `name`, `seriesCount`, `status` (`ACTIVE`|`INACTIVE`), `createdAt`, `createdBy` (`{id, name}` ou nulo), `updatedAt` e `updatedBy`. Erros: 400 com `fields`, 409 em `code` ou `name`, 422 em `seriesCount` (RN-04) e 422 sem campo (RN-03). Permissões: `COURSES_VIEW`, `COURSES_CREATE`, `COURSES_UPDATE` e `COURSES_CHANGE_STATUS`.
- `src/generated/api` ainda não tem cursos: o Orval precisa rodar contra o backend em dev.
- Kit da #46 em `shared`: `useListParams`, `loadListSearchParams`, `DataTable` (com `renderCard`), `SearchInput`, `FilterPills`, `ActiveFilters`, `ListEmptyState`, `TableSkeleton`, `StatusBadge`, `ConfirmDialog`, `useApiFormSubmit`, `FormAlert`/`ActionErrorAlert`, `FormSubmitButton`, `useUnsavedChangesGuard` e `runAction`.
- Leitura autenticada no servidor: `authenticatedFetch` com o `accessToken` dos cookies (exemplo em `features/guardian-students/api`).
- `(admin)/layout.tsx` envolve as páginas em `RouteAccessGate` (client), mas a página server continua sendo renderizada. `route-access.config.ts` já tem `/courses`, `/courses/new` e `/courses/[id]/edit`. O item "Cursos" do menu existe com `available: false`.
- Não há Sonner no projeto, embora a arquitetura o liste e o design system (§10.2) o use para sucesso.

## Goals / Non-Goals

**Goals:**

- Tela completa da T20 só com peças do kit, que as próximas telas de cadastro copiem arquivo por arquivo.
- Cumprir os critérios da seção 11 do PRD de ponta a ponta, com filtros no link e volta para a lista com os filtros.

**Non-Goals:**

- Mudar o backend ou o comportamento do kit.
- Página de detalhe de curso, outras ordenações e exclusão.
- Busca de dados no client com TanStack Query.

## Decisions

### Leitura no servidor, mutações em Server Actions
A página `/courses` é Server Component: lê os parâmetros com `loadListSearchParams` mais o parser de situação, chama `listCourses` pelo backend e passa a `PageResponse` para um componente client da lista. Cadastro, edição, inativação e reativação são Server Actions com `runAction`, que devolvem `ActionResult`.
- Racional: segue as seções 6, 7 e 13 da arquitetura e o desenho do kit (`DataTable` recebe a página por props, `nuqs` com `shallow: false` refaz a leitura no servidor).
- Alternativa rejeitada: `useQuery` no client. Duplica estado que a URL já tem e foge do padrão que as outras telas vão copiar.

### Client gerado só como fonte de URL e tipos
A feature usa as funções `get…Url` e os tipos gerados pelo Orval, e faz a chamada por `authenticatedFetch`, com o token da sessão, como em `guardian-students`. Os nomes da API (`q`, `status`) são traduzidos na feature a partir dos nomes do kit (`search`, filtro `status`).
- Racional: o mutator do Orval não leva o token; `authenticatedFetch` já faz o refresh e o mapeamento de erro. Os tipos continuam vindo do contrato.
- Alternativa rejeitada: escrever tipos e URLs à mão. Sai do contrato e quebra calado quando o backend mudar.

### Filtro Situação com parser próprio da feature
`courseFilterParsers = { status: parseAsStringLiteral(["ATIVOS", "INATIVOS", "TODOS"]).withDefault("ATIVOS") }`, usado por `useListParams` no client e por `createLoader` no servidor. Valor inválido no link cai no padrão.
- Racional: o valor no link é o mesmo da API, o padrão não vira filtro ativo (`isDefaultValue` do kit) e a página lê o link sem repetir regras.
- Alternativa rejeitada: valores em português no link (`ativos`). Precisa de tradução nos dois sentidos sem ganho para o usuário.

### Sem ordenação na tela
A coluna Sigla não tem `sortKey` e a tela não passa `onSortChange`. O pedido ao backend vai sem `sort`, e o backend usa `code,asc`.
- Racional: RN-09 e o PRD dizem "Outras ordenações: não há"; um cabeçalho que só ordena num sentido confunde.
- Alternativa rejeitada: cabeçalho ordenável só crescente. Mostra uma ação que não muda nada.

### Limite de tamanho como erro, sem `maxLength`
Sigla e Nome não têm `maxLength` no campo. O limite é conferido pelo Zod e aparece como erro no campo.
- Racional: com `maxLength`, o navegador cortava o texto colado ("INFORMATICA" virava "INFORMATIC") e o curso era salvo com a sigla errada, sem aviso. A seção 11 pede o erro do limite. As telas que copiam a T20 devem seguir assim.
- Alternativa rejeitada: manter o `maxLength` e mostrar um contador. Continua cortando o texto colado.

### Sigla como link e número à direita
A sigla é o link para a edição (célula-chave do §11.8), na tabela e no cartão, e o número de séries fica alinhado à direita, com algarismos tabulares.
- Racional: segue o §11.8 do design system e deixa Cursos igual à Equipe (#54).

### Formulário em rota própria, com volta pelos filtros
Cadastro em `/courses/new` e edição em `/courses/[id]/edit`, com um único `CourseForm` nos dois modos. A lista monta os links do formulário com `returnTo` igual ao endereço atual dela (`buildReturnTo`). O formulário usa `safeReturnTo` e só aceita retorno que comece por `/courses` sem ser o próprio formulário; senão volta para `/courses`. Voltar, Cancelar e depois de salvar usam esse endereço, com `requestNavigation` e `allowNavigation(href)` do guarda. O helper genérico (`resolveListReturn(returnTo, listPath)`) vai para `shared/lib/list`.
- Racional: a issue pede que voltar mantenha os filtros, a arquitetura (seção 14) prefere rota para formulário e as permissões de `route-access.config.ts` já usam essas rotas. O helper serve a todas as telas de cadastro.
- Alternativas rejeitadas: formulário em diálogo sobre a lista (perde link próprio e o guarda de navegação); guardar os filtros em `sessionStorage` (some ao abrir em outra aba e não aparece no link).

### Depois de salvar volta para a lista
Cadastro e edição voltam para a lista com o aviso de sucesso. A edição volta com os filtros de antes; o cadastro volta para a lista padrão (Ativos, sem busca).
- Racional do cadastro: se a lista estava em Inativos ou com uma busca que não combina, o curso novo (Ativo) não apareceria, e o PRD diz "volta para a lista com o curso novo". Decisão tomada na revisão do PR.
- Racional: o PRD (6.1, passo 5) manda voltar para a lista com o curso novo, e não existe detalhe de curso. O design system (§15.5) sugere ir ao detalhe ou ficar na tela, mas o PRD é a fonte da verdade.
- Alternativa rejeitada: ficar no formulário depois de editar. A psicopedagoga teria que voltar à mão para ver a lista atualizada.

### Número de séries como campo numérico
Campo de texto com `inputMode="numeric"`, convertido e validado pelo Zod com as mensagens da seção 9.
- Racional: o PRD tem mensagens para 0 e 5, que só fazem sentido com digitação livre, e o campo continua curto no celular.
- Alternativa rejeitada: `Select` de 1 a 4. Impede o erro, mas deixa as mensagens do PRD sem uso e diverge do critério de aceite.

### Mensagens do PRD num arquivo da feature
`features/courses/constants/course-messages.ts` guarda os textos da seção 9 (sucesso, campo, confirmação, listas vazias). Os erros de unicidade e de RN-03/RN-04 vêm do backend, que já usa os mesmos textos.
- Racional: um lugar só para conferir os textos contra o PRD.
- Alternativa rejeitada: textos soltos nos componentes.

### Inativar e reativar pelo `ConfirmDialog`
Uma confirmação só na lista, aberta por linha, em tom `danger` para inativar e `default` para reativar. `onConfirm` chama a Server Action e devolve o `ActionResult`; o kit mantém a confirmação aberta e mostra o motivo quando falha. No sucesso, a tela mostra o aviso e chama `router.refresh()` para reler a página.
- Racional: o kit já resolve foco, folha no celular, recusa do backend e falha de rede. A issue pede confirmação nas duas ações.
- Alternativa rejeitada: reativar sem confirmação. É reversível (RG-23 não exige), mas a issue pede as duas.

### Checagem de permissão no servidor antes de buscar
Cada `page.tsx` chama `requireRouteAccess()` e, sem acesso, devolve `null` (o `RouteAccessGate` do layout mostra "Acesso negado"). As ações da lista aparecem conforme `can(user, "COURSES_CREATE" | "COURSES_UPDATE" | "COURSES_CHANGE_STATUS")`. As Server Actions não repetem a checagem: o backend recusa com 403 e o kit mostra a mensagem de T26.
- Racional: sem a checagem, a página de um professor pediria a lista, receberia 403 e cairia no erro inesperado. A autorização real continua no backend (seção 5 da arquitetura).
- Alternativa rejeitada: `forbidden()` do Next. Mudaria a tela de acesso negado que o layout já mostra.

### Aviso de sucesso com Sonner em `shared`
Adiciona `sonner`, o componente `Toaster` do shadcn em `shared/components/ui/sonner.tsx`, ajustado às cores da §26.3 e ao `--z-toast`, montado uma vez em `AppProviders`. As telas chamam `toast.success(texto)`.
- Racional: o design system pede Sonner para sucesso e o kit não tinha nada. O `Toaster` fica no layout raiz e sobrevive à troca de rota depois de salvar.
- Alternativa rejeitada: mensagem na lista por parâmetro no link (`?aviso=cadastrado`). Fica presa no link copiado e repete ao voltar no histórico.

### Peças genéricas que entraram em `shared` na implementação
Além do `Toaster`, do `notify` (sucesso some sozinho, erro fica até ser fechado, §10.2) e de `resolveListReturn`, entraram `withListReturn` (monta o link do formulário com `returnTo`), `useListHref` (endereço atual da lista no client) e `invalidInputError` (converte o erro do Zod numa `ApiError` 400 com `fields`, para a Server Action recusar entrada inválida no mesmo formato do backend).
- Racional: as quatro servem a qualquer tela de cadastro e não citam curso; deixá-las na feature faria as próximas telas copiarem código.
- Alternativa rejeitada: lançar o `ZodError` direto na action. O `runAction` o trocaria por "Erro inesperado" e o campo perderia a mensagem.

### Breadcrumb sem página de detalhe
`NavigationItem` ganhou `hasDetailPage` (opcional; ausente vale como verdadeiro). Com `false`, `buildBreadcrumbs` pula o segmento do id, e a trilha da edição fica "Cursos › Editar". Cursos usa `hasDetailPage: false`.
- Racional: o breadcrumb de `shared` supunha detalhe em `/<seção>/[id]` e levava a um "Não encontrado" na T20. O campo resolve qualquer cadastro sem detalhe e não muda as seções que têm.
- Alternativa rejeitada: criar `/courses/[id]` redirecionando para a edição. Resolve só cursos, e o rótulo "Detalhes" continuaria enganando.

### Validação ao sair do campo
O formulário usa `mode: "onBlur"` e marca os campos com `aria-required`, como pede a §15.4 do design system.

## Risks / Trade-offs

- [O Orval perde o nulo de `createdBy` e `updatedBy`: o springdoc marca o `$ref` como `@nullable` só em comentário, e o tipo gerado sai não nulo] → O tipo `Course` da feature devolve o nulo a esses dois campos, e a tela trata o caso (seed sem autor, curso nunca editado). Quando o contrato gerar o nulo, o ajuste pode sair.

- [O Orval precisa do backend em dev rodando] → A primeira tarefa gera o client; se o backend não subir, a tela para ali, sem escrever tipos à mão.
- [O link "Cursos" do breadcrumb e do menu abre a lista sem filtros] → É navegação nova, não "voltar"; a RG-21 fica coberta pelos botões do formulário e pelo Voltar do navegador. Fica nas questões em aberto.
- [Duas leituras da sessão por página: layout e `requireRouteAccess`] → `getCurrentSession` usa `cache` do React, então a sessão é lida uma vez por requisição.
- [Teste de teclado e celular é manual] → A tarefa de validação descreve o roteiro (teclado, 360px e 320px) e as evidências para o PR, como na #46.
- [`router.refresh()` depois de inativar pode deixar a página vazia] → O `DataTable` já oferece "Ir para a última página" nesse caso.

## Open Questions

- Texto da confirmação de reativar não está na seção 9 do PRD. Provisório: título "Reativar o curso {sigla}?" e consequência "Ele volta a aparecer para novas turmas.", com o botão "Reativar". Levar para o PRD.
- "Criado em" não tem texto aprovado; provisório: "Criado em dd/mm/aaaa por {nome}". Com `createdBy` nulo (seed), mostra só a data.
- O breadcrumb "Cursos" deveria levar os filtros da lista? Hoje não leva.
