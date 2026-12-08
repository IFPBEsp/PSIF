## 1. Dependências e providers

- [x] 1.1 Adicionar `nuqs`, `react-hook-form`, `zod`, `@hookform/resolvers`, `@tanstack/react-table`, `@tanstack/react-query` e `cmdk` ao `frontend/package.json` (commit `3591378`)
- [x] 1.2 Criar `AppProviders` com `QueryClientProvider` e `NuqsAdapter` e envolver a aplicação em `layout.tsx` (commit `3591378`)

## 2. Componentes base do shadcn

- [x] 2.1 Adicionar `table`, `dialog`, `popover`, `form`, `select`, `badge`, `label` e `command` em `shared/components/ui` (commit `3c9f93a`)
- [x] 2.2 Adaptar `button`, `input`, `drawer` e os componentes novos aos tokens do design system: alvo de toque e de mouse, foco do token, cores e raios por papel. Ajustar `sidebar-search.tsx` para manter a busca da barra lateral (commit `3c9f93a`; `lint_output.py` sem erro)

## 3. Kit de lista

- [x] 3.1 Criar `StatusBadge` nas formas selo e texto, e o estilo de linha inativa (`status-badge.tsx`)
- [x] 3.2 Criar `ListEmptyState` nas 3 variações da RG-22 (`list/list-empty-state.tsx`)
- [x] 3.3 Criar `TableSkeleton` com títulos reais e aviso de carregamento (`list/table-skeleton.tsx`)
- [x] 3.4 Criar `SearchInput` com debounce de 300 ms, mínimo de 2 caracteres, Esc e "Limpar busca" (`list/search-input.tsx`, `utils/search-term.ts`; `search-term.test.ts`)
- [x] 3.5 Criar `useListParams`, `listSearchParams` e `loadListSearchParams` com página, busca, ordenação e filtros na URL (`hooks/use-list-params.ts`, `lib/list/list-search-params.ts`; `sort.test.ts`)
- [x] 3.6 Criar `FilterPills` com pílulas de 32px e área de toque de 44px, e `ActiveFilters` com remoção individual e "Limpar filtros" (`list/filter-pills.tsx`, `list/active-filters.tsx`)
- [x] 3.7 Criar `DataTable` e `DataTablePagination` com `PageResponse<T>` por props, ordenação no cabeçalho com `aria-sort`, estado ocupado e cartões no celular (`list/data-table.tsx`, `list/data-table-pagination.tsx`, `types/page-response.ts`, `lib/list/page-range.ts`; `page-range.test.ts`)

## 4. Confirmação

- [x] 4.1 Criar `ResponsiveDialog` com folha no celular e diálogo no computador (`responsive-dialog.tsx`)
- [x] 4.2 Criar `ConfirmDialog` com variação destrutiva, andamento e erro de regra de negócio (`confirm-dialog.tsx`)

## 5. Kit de formulário

- [x] 5.1 Criar `runAction` e `ActionResult` para Server Actions (`lib/api/action-result.ts`; `action-result.test.ts`)
- [x] 5.2 Criar `applyApiError`, `describeSubmitError` e `useApiFormSubmit`, com `FormAlert` e `FormSubmitButton` (`apply-api-error.test.ts`, `submit-error-message.test.ts`)
- [x] 5.3 Criar `useUnsavedChangesGuard` com clique em link, `beforeunload` e Voltar do navegador (`hooks/use-unsaved-changes-guard.tsx`; `guarded-navigation.test.ts`)
- [x] 5.4 Criar `DateInput`, `TimeInput`, `PhoneInput`, formatadores e schemas de data, horário e telefone (`form/masked-inputs.tsx`, `utils/date.ts`, `utils/phone.ts`, `utils/digits.ts`, `schemas/field-schemas.ts`; `date.test.ts`, `phone.test.ts`)
- [x] 5.5 Criar `TemporaryPasswordField`, `TemporaryPasswordReveal` e o gerador de senha (`form/temporary-password-*.tsx`; `temporary-password.test.ts`)
- [x] 5.6 Criar `Combobox` com busca sem acento, valor novo opcional e folha no celular (`form/combobox.tsx`, `utils/text.ts`; `text.test.ts`)

## 6. Documentação

- [x] 6.1 Atualizar a RG-18 em `docs/prds/prd-indice.md` com o telefone fixo (00) 0000-0000
- [x] 6.2 Atualizar `docs/frontend/architecture-and-stack.md`: página sem tamanho na URL (seção 13) e `requestNavigation` em formulário com alterações pendentes (seção 10)

## 7. Correções da revisão

- [x] 7.1 Guarda de alterações não salvas: sair com `router.replace` quando há a entrada extra no histórico, e `allowNavigation(href)` para sair depois de salvar (`use-unsaved-changes-guard.tsx`; roteiro no Chrome: menu, Continuar editando e Voltar)
- [x] 7.2 DataTable: "Ir para a última página" quando a página ficou vazia, e parser que só aceita página maior ou igual a zero (`data-table.tsx`, `list-search-params.ts`; roteiro no Chrome com `?page=9` e `?page=-3`)
- [x] 7.3 DataTable: "Ordenar por" acima dos cartões no celular (`data-table.tsx`; roteiro no Chrome em 360px)
- [x] 7.4 TableSkeleton: forma de cartões com `cards` (`table-skeleton.tsx`)
- [x] 7.5 Salvar bloqueado depois do sucesso até alterar um campo (`use-api-form-submit.ts`, `form-submit-button.tsx`; roteiro no Chrome)
- [x] 7.6 ConfirmDialog continua aberta quando `onConfirm` devolve `false` (`confirm-dialog.tsx`; roteiro no Chrome com erro de regra de negócio)
- [x] 7.7 Foco volta ao elemento que abriu diálogo ou folha (`use-return-focus.ts`, `responsive-dialog.tsx`, `combobox.tsx`; roteiro no Chrome no computador e no celular)
- [x] 7.8 Mensagens da T26 para 401, 403 e 404 no aviso do formulário (`submit-error-message.ts`; `submit-error-message.test.ts`)
- [x] 7.9 Anel de foco dos campos pela §20.5 do design system, com cor de erro (`input.tsx`, `select.tsx`, `search-input.tsx`, `temporary-password-field.tsx`, `combobox.tsx`; `lint_output.py` sem erro e print no Chrome)
- [x] 7.10 Telefone colado com +55 e sem corte por `maxLength` (`phone.ts`, `masked-inputs.tsx`; `phone.test.ts`)
- [x] 7.11 Combobox identifica opções pelo valor, filtra pelo nome e recebe o título das sugestões por prop (`combobox.tsx`; roteiro no Chrome com dois "Português")
- [x] 7.12 Título centralizado em folha e diálogo pela §4.3 do design system (`dialog.tsx`, `responsive-dialog.tsx`, `combobox.tsx`)
- [x] 7.13 Atualizar a seção 10 de `docs/frontend/architecture-and-stack.md` com `allowNavigation(href)`

## 8. Validação

- [x] 8.1 Rodar `eslint`, `tsc --noEmit` e `prettier --check` no frontend sem erro
- [x] 8.2 Rodar `vitest run`: 15 arquivos e 63 testes passando
- [x] 8.3 Rodar `lint_output.py` do design system nos componentes do kit: 0 erro e 0 aviso
- [x] 8.4 Conferir no design do Claude a lista no computador e no celular, estados vazio e carregando, confirmações e campos (aprovado, com as pílulas reduzidas)
- [x] 8.5 Rodar `pnpm build`: conclui na segunda execução; a primeira para no aviso de vulnerabilidade do Next 16.4.2
- [x] 8.6 Verificar só com teclado, em Chrome headless pelo protocolo de depuração, com página temporária já apagada: busca, filtros no link, ordenação, ConfirmDialog, aviso de alterações não salvas, senha provisória e Combobox
- [x] 8.7 Verificar em 360px e 320px: sem rolagem horizontal, cartões, ordenação, folha da confirmação e do Combobox
- [x] 8.8 Conferir que nada em `shared` cita Cursos (`grep -rniwE "cursos?" frontend/src/shared` sem resultado)
- [x] 8.9 Rodar de novo `eslint`, `tsc`, `prettier`, `vitest` (63 testes) e `lint_output.py` depois da última correção, sem erro

## 9. Correções da segunda revisão

- [x] 9.1 Extrair as classes de campo para `field-styles.ts` e usar em `input.tsx`, `select.tsx`, `combobox.tsx` e `temporary-password-field.tsx`
- [x] 9.2 Combobox recebe `ref` e `onBlur` e passa ao botão; tirar o `useId` sem uso (`combobox.tsx`; roteiro no Chrome: Salvar com o Combobox vazio foca o Combobox)
- [x] 9.3 Folha do celular abre com `autoFocus` em `ResponsiveDialog` e no Combobox (`responsive-dialog.tsx`, `combobox.tsx`; roteiro no Chrome em 360px: confirmação foca Cancelar e Combobox foca a busca)
- [x] 9.4 ConfirmDialog mostra "Sem conexão" ou "Erro inesperado" quando `onConfirm` lança erro, e limpa o aviso ao confirmar de novo ou reabrir (`confirm-dialog.tsx`; roteiro no Chrome)
- [x] 9.5 Guarda marca a entrada extra no `history.state` e a remove quando as alterações somem ou o formulário sai da tela sem navegar (`use-unsaved-changes-guard.tsx`; roteiro no Chrome: desfazer, Voltar, Continuar editando, Descartar e Avançar)
- [x] 9.6 `applyApiError` encontra campos aninhados pelos valores do formulário e ignora chave herdada no `fieldMap` (`apply-api-error.ts`, `use-api-form-submit.ts`; `apply-api-error.test.ts`)
- [x] 9.7 Telefone tira o código do país só quando o texto não está mascarado (`phone.ts`; `phone.test.ts` e roteiro no Chrome com DDD 55)
- [x] 9.8 "Limpar busca" e Esc só avisam a lista quando havia busca (`search-input.tsx`; roteiro no Chrome com `?page=1`)
- [x] 9.9 Mensagem de telefone com os dois formatos numa constante, e mensagem própria para data que não existe (`field-schemas.ts`, `date.ts`; `field-schemas.test.ts`, `date.test.ts` e roteiro no Chrome)
- [x] 9.11 Busca do Combobox com anel interno no contêiner pela §20.5, no lugar do contorno global cortado pela borda da lista (`command.tsx`; print no Chrome no computador e no celular)
- [x] 9.10 Atualizar specs e design: cenários novos, decisões da segunda revisão, risco da entrada extra e 401 nas questões em aberto

## 10. Validação da segunda revisão

- [x] 10.1 Rodar `eslint`, `tsc --noEmit` e `prettier --check` no frontend sem erro
- [x] 10.2 Rodar `vitest run`: 16 arquivos e 73 testes passando
- [x] 10.3 Rodar `lint_output.py` do design system nos componentes do kit e em `field-styles.ts`: 0 erro e 0 aviso
- [x] 10.4 Verificar em Chrome headless pelo protocolo de depuração, com página temporária já apagada: 22 checagens passando, no computador e em 360px
- [x] 10.5 Rodar `openspec validate criar-kit-lista-formulario --strict` sem erro
- [x] 10.6 Rodar `pnpm build`: conclui na segunda execução, como em 8.5
- [x] 10.7 Gerar os prints de evidência do PR com página temporária já apagada: lista, estados, confirmação, formulário, senha provisória e Combobox, no computador e em 360px
