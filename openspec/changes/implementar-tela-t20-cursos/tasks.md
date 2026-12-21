## 1. Contrato e dependências

- [x] 1.1 Subir o backend em dev e rodar `pnpm api:generate`; conferir que `src/generated/api/cursos` tem as 6 operações e que `schemas` tem `CourseResponse`, `CourseRequest`, `PageResponseCourseResponse` (ou o nome gerado) e `ListCoursesParams` (6 operações e os schemas gerados do backend em dev; o Orval perde o nulo de `createdBy` e `updatedBy`, que o tipo `Course` da feature devolve)
- [x] 1.2 Adicionar `sonner` com `pnpm add sonner` e conferir que só `package.json` e `pnpm-lock.yaml` mudaram (só `package.json` e `pnpm-lock.yaml`)

## 2. Complementos do kit em `shared` (sem nada de curso)

- [x] 2.1 Criar `shared/components/ui/sonner.tsx` com o `Toaster` ajustado à §10.2 e §26.3 do design system (cartão `--surface-overlay`, ícone `psif-sucesso` em `--success-700`, `--z-toast`) e montar em `AppProviders`; verificar com `lint_output.py` sem erro (`pnpm typecheck` ok; `lint_output.py` 0 erro)
- [x] 2.2 Criar `shared/lib/list/list-return.ts` com `resolveListReturn(returnTo, listPath)` sobre `safeReturnTo`: aceita só `listPath` e `listPath?…`, recusa outros caminhos, o próprio formulário e endereços externos; cobrir com `list-return.test.ts` (`list-return.test.ts`, 7 testes)
- [x] 2.3 Conferir `grep -rniwE "cursos?|courses?" frontend/src/shared` sem resultado (sem resultado)

## 3. Feature `courses`: dados e regras

- [x] 3.1 Criar `features/courses/types/course.types.ts` a partir dos tipos gerados (curso, situação e valores do formulário)
- [x] 3.2 Criar `features/courses/constants/course-messages.ts` com os textos da seção 9 do PRD e os provisórios do design (reativar e "Criado em")
- [x] 3.3 Criar `features/courses/lib/course-filters.ts` com `courseFilterParsers` (situação com padrão `ATIVOS`), as opções do filtro e o loader do servidor; cobrir com teste: padrão, valor inválido e cada opção (`course-filters.test.ts`)
- [x] 3.4 Criar `features/courses/schemas/course-form.schema.ts` com Zod: sigla obrigatória até 10, nome obrigatório, séries de 1 a 4, espaços das pontas retirados; cobrir com teste: vazio, só espaços, 11 caracteres, 0, 5, texto não numérico e valores válidos (`course-form.schema.test.ts`)
- [x] 3.5 Criar `features/courses/api/courses.queries.ts` (server-only) com `listCourses(params)` e `getCourse(id)` por `authenticatedFetch` e URLs geradas, traduzindo `search`→`q`; cobrir com teste a montagem dos parâmetros (sem `sort`, sem `q` vazio, `status` padrão) (`course-list-params.test.ts`, `course-id.test.ts`)
- [x] 3.6 Criar as Server Actions `create-course.action.ts`, `update-course.action.ts`, `inactivate-course.action.ts` e `reactivate-course.action.ts` com `runAction`, validando a entrada com o schema e o id; cobrir com teste o caminho de sucesso e o `ApiError` devolvido (testes das 4 actions e `course-command.test.ts`; `invalidInputError` em `shared/lib/forms` com teste)

## 4. Lista

- [x] 4.1 Criar `features/courses/components/courses-columns.tsx` com Sigla, Nome, Número de séries, Situação (`StatusBadge`) e Ações (`hideHeader`), e o cartão do celular
- [x] 4.2 Criar `features/courses/components/course-row-actions.tsx` com "Editar" (link com `returnTo`) e "Inativar"/"Reativar", conforme as permissões
- [x] 4.3 Criar `features/courses/components/course-status-confirm.tsx` com o `ConfirmDialog` de inativar (danger) e reativar (default), chamando as actions, mostrando o aviso de sucesso e `router.refresh()`
- [x] 4.4 Criar `features/courses/components/courses-list.tsx` (client) com `useListParams`, `SearchInput`, `FilterPills`, `ActiveFilters`, `DataTable` e `ListEmptyState` nas duas variações
- [x] 4.5 Criar `app/(admin)/courses/page.tsx` com `requireRouteAccess`, leitura do link, `PageHeader` "Cursos" e "Cadastrar curso" (com `returnTo`), e `loading.tsx` com `PageHeader` e `TableSkeleton` com `cards`

## 5. Formulário

- [x] 5.1 Criar `features/courses/components/course-audit-info.tsx` com "Criado em" e "Editado em" em dd/mm/aaaa e autor (`formatDate`)
- [x] 5.2 Criar `features/courses/components/course-form.tsx` com React Hook Form, `zodResolver`, `useApiFormSubmit`, `ActionErrorAlert`, `FormSubmitButton`, `useUnsavedChangesGuard`, Voltar e Cancelar por `requestNavigation` e saída depois de salvar por `allowNavigation(href)` com o aviso de sucesso
- [x] 5.3 Criar `app/(admin)/courses/new/page.tsx` e `app/(admin)/courses/[id]/edit/page.tsx` com `requireRouteAccess`, `resolveListReturn` e `notFound()` quando o curso não existe; criar os `loading.tsx` com a forma do formulário

## 6. Menu e documentação

- [x] 6.1 Marcar "Cursos" como `available: true` em `navigation.config.ts` e ajustar `navigation.config.test.ts` se ele fixar a lista (`navigation.config.test.ts` atualizado)
- [x] 6.2 Conferir se a seção 10, 13 ou 14 de `docs/frontend/architecture-and-stack.md` precisa citar o retorno da lista (`resolveListReturn`) e o aviso de sucesso; atualizar só se faltar a regra (parágrafo novo na seção 13; Sonner já estava nas seções 1 e 11)

- [x] 6.3 Adicionar `hasDetailPage` em `NavigationItem`, pular o id no `buildBreadcrumbs` quando for `false` e marcar Cursos (`breadcrumbs.test.ts` com 3 casos novos; no Chrome, "Cursos › Editar" e "Cursos › Novo")

## 7. Validação

- [x] 7.1 Rodar `pnpm lint`, `pnpm typecheck` e `pnpm format:check` sem erro (`format:check` só acusa `backend-stream.test.ts`, que já estava assim antes desta change)
- [x] 7.2 Rodar `pnpm test` com todos os testes passando, inclusive os novos (67 arquivos e 356 testes)
- [x] 7.3 Rodar `lint_output.py` do design system nos componentes da feature e em `sonner.tsx`: 0 erro (0 erro e 0 aviso)
- [x] 7.4 Conferir de ponta a ponta, com backend e frontend em dev, cada critério da seção 11 da T20 (incluindo RN-03 e RN-04 com turma ativa do seed ou criada no banco de dev) (roteiro em Chrome headless pelo protocolo de depuração: 67 checagens, mais 2 de "Não encontrado" e 4 de carregando; RN-03 e RN-04 com as turmas do seed em TIN e TAD; 21 cursos de teste inseridos para a paginação e apagados no fim. Fora do roteiro: RN-05, que depende da T19, e o estado "Erro inesperado" da lista, que pediria derrubar o backend)
- [x] 7.5 Copiar o link da lista com busca, situação e página e abrir em outra aba: mesma lista (`?search=e2e&status=TODOS&page=1` aberto do zero: mesma busca, "Todos" e "Mostrando 21–22 de 22")
- [x] 7.6 Abrir Editar com filtros, voltar por "Voltar", por "Cancelar", depois de salvar e pelo Voltar do navegador: mesmos filtros (os 4 caminhos voltam para `/courses?search=e2e&status=TODOS&page=1`; retorno externo cai em `/courses`)
- [x] 7.7 Percorrer só com teclado e em 360px e 320px: lista, filtros, paginação, formulário, aviso de alterações não salvas e as duas confirmações, sem rolagem horizontal (34 checagens: busca, filtro por setas e Espaço, paginação, editar, aviso de alterações, inativar, reativar e cadastrar só com teclado, com foco visível e devolvido; em 360px e 320px cartões, folha com foco em Cancelar e sem rolagem horizontal)
- [x] 7.8 Entrar como professor, aluno e responsável e abrir as 3 rotas: "Acesso negado", sem chamada a `/courses` no log do backend (21 checagens; o backend não registra requisições, então a prova é a tela: com a chamada, o 403 do backend levaria a "Erro inesperado", e a tela mostra só "Acesso negado"; menu sem "Cursos" nos 3 perfis)
- [x] 7.9 Conferir que a feature não tem lista, formulário nem confirmação próprios (só peças de `shared`) (só `DataTable`, `ConfirmDialog`, `Form` e peças de `shared`)
- [x] 7.10 Rodar `pnpm build` (conclui na segunda execução, como na #46; a primeira para no aviso de vulnerabilidade do Next 16.4.2)
- [ ] 7.11 Se o CLI estiver disponível, rodar `openspec validate implementar-tela-t20-cursos --strict`

## 8. Ajustes da revisão do PR

- [x] 8.1 Tirar o `maxLength` da Sigla e do Nome, para o limite aparecer como erro em vez de o texto ser cortado (evidência: navegador, "INFORMATICA" fica inteira e mostra o erro do limite; nome com 151 caracteres mostra o erro)
- [x] 8.2 Depois do cadastro, voltar para a lista padrão; a edição continua voltando com os filtros (evidência: navegador, cadastro a partir de Inativos com busca volta para `/courses` com o curso novo; edição volta com `search`)
- [x] 8.3 Criar `notify` em `shared/lib` (sucesso some sozinho, erro fica até ser fechado) e usar nas telas de cursos (evidência: `notify.test.ts`)
- [x] 8.4 Sigla como link para a edição na tabela e no cartão, e número de séries à direita (evidência: navegador, 9/9 junto com 8.1 e 8.2)
- [x] 8.5 Rodar de novo as verificações do frontend (evidência: lint, typecheck, 361 testes, build e lint do design system passando)

