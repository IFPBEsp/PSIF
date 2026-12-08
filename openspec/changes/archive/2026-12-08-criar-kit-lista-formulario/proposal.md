## Why

As telas de cadastro da fase 1 (Cursos, Alunos, Professores e as demais) repetem a mesma forma: lista paginada com busca e filtros, formulário com validação e confirmação de ação. Sem um kit em `shared`, cada tela reimplementaria essas peças de um jeito, quebrando as regras RG-18 a RG-33 e a consistência do design system. A issue #46 cria esse kit antes da primeira tela que o usa.

## What Changes

- Adiciona ao frontend as dependências do kit: `nuqs`, `react-hook-form`, `zod`, `@hookform/resolvers`, `@tanstack/react-table`, `@tanstack/react-query` (só o provider) e `cmdk`.
- Adiciona e adapta ao design system os componentes do shadcn `table`, `dialog`, `popover`, `form`, `select`, `badge`, `label` e `command`, e ajusta `button`, `input` e `drawer`.
- Cria em `shared` o kit de lista: selo de situação e linha inativa, estado vazio nas 3 variações (RG-22), esqueleto da tabela (RG-33), busca com debounce a partir de 2 caracteres (RG-20), filtros na URL com "Limpar filtros" (RG-21) e tabela com paginação e ordenação no servidor recebendo `PageResponse<T>` (RG-19).
- Cria em `shared` o kit de formulário: padrão React Hook Form com Zod que leva os erros de campo do `ProblemDetail` para o campo, aviso de alterações não salvas (RG-29), campos e formatadores de data, horário e telefone (RG-18), campo de senha provisória com exibição única e Combobox com busca.
- Cria o diálogo de confirmação de ação (RG-23), em diálogo no computador e folha no celular.
- Atualiza a RG-18 em `docs/prds/prd-indice.md` para aceitar telefone fixo no formato (00) 0000-0000, além do celular.
- Atualiza `docs/frontend/architecture-and-stack.md`: o tamanho da página não vai na URL, e a navegação por código em formulário com alterações pendentes usa `requestNavigation`.

Não-objetivos:

- A tela T20 Cursos e a ligação a dados reais. Ficam para quando o endpoint da #45 entrar.
- Mock de endpoint ou dados falsos de Cursos.
- Paginação com números de página. Foi testada no design e não aprovada; fica a paginação Anterior e Próxima.
- Nada específico de Cursos dentro de `shared`.

## Capabilities

### New Capabilities

- `lista-paginada`: busca, filtros na URL, tabela paginada e ordenada no servidor, estados vazio e carregando, situação e linha inativa.
- `formulario-padrao`: validação com Zod, erros do backend no campo, falha ao salvar sem perder o que foi digitado, aviso de alterações não salvas, campos com máscara, senha provisória e Combobox.
- `confirmacao-acao`: confirmação que diz a ação e a consequência, com variação destrutiva e erro de regra de negócio.

### Modified Capabilities

Nenhuma. Não há specs em `openspec/specs/`.

## Impact

- `frontend/package.json` e `frontend/pnpm-lock.yaml`: novas dependências.
- `frontend/src/app/layout.tsx`: envolve a aplicação no provider do TanStack Query e no adaptador do `nuqs`.
- `frontend/src/shared/components/ui`: componentes do shadcn novos e adaptados.
- `frontend/src/shared/components`, `hooks`, `lib`, `schemas`, `types` e `utils`: o kit.
- `frontend/src/shared/components/layout/sidebar-search.tsx`: mantém a aparência da busca da barra lateral depois da mudança no `Input`.
- `docs/prds/prd-indice.md` (RG-18) e `docs/frontend/architecture-and-stack.md` (seções 10 e 13).
- Nenhuma mudança no backend nem em contratos de API. O kit consome o formato `PageResponse<T>` e o `ProblemDetail` já definidos na #43.
