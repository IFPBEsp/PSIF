## Why

A T20 Cursos é a tela de referência das telas de cadastro da fase 1: as outras copiam o jeito como ela junta o backend da #45 e o kit de lista e formulário da #46. O kit foi entregue sem tela, porque dependia do endpoint de cursos. Sem esta change, a tela fica sem dono e o kit fica sem prova numa tela real. Issue #71.

## What Changes

- Gera o client do Orval com as 6 operações de cursos (`listCourses`, `getCourse`, `createCourse`, `updateCourse`, `inactivateCourse` e `reactivateCourse`).
- Cria a feature `courses` no frontend: leitura no servidor, Server Actions, schema Zod, colunas, filtros e textos da seção 9 do PRD.
- Cria as rotas `/courses`, `/courses/new` e `/courses/[id]/edit` no grupo `(admin)`, com carregamento (RG-33), 404 do curso e checagem de permissão no servidor antes de buscar dados.
- Lista com busca por sigla ou nome, filtro Situação (Ativos, Inativos e Todos, padrão Ativos), ordenação fixa pela sigla e 20 itens por página com o total (RG-19 a RG-21, RN-09), em cartões no celular.
- Cadastro e edição com os erros de campo do backend no campo (RN-02, RN-04), "Criado em" e "Editado em" com autor (RG-15, RG-18) e aviso de alterações não salvas (RG-29).
- Inativação e reativação com `ConfirmDialog`, mostrando o motivo quando o backend recusa (RN-03, RG-23).
- Volta do formulário para a lista com os mesmos filtros, por um endereço de retorno validado.
- Liga o item "Cursos" do menu (`available: true`) e marca que a seção não tem página de detalhe, para o breadcrumb não apontar para um endereço que não existe.
- Completa o kit em `shared`, sem nada de curso: aviso temporário de sucesso com Sonner, que o design system pede (§10.2) e o kit ainda não tinha, e o helper do endereço de retorno da lista.

Não-objetivos:

- Backend de cursos (#45), inclusive textos e regras.
- Mudar o comportamento dos componentes de lista, formulário e confirmação da #46. Se faltar algo, o ajuste vai para `shared` sem nada de curso.
- Lista, formulário ou confirmação próprios da tela.
- Página de detalhe do curso. O PRD não tem; depois de salvar a tela volta para a lista.
- Outras ordenações além da sigla de A a Z (RN-09).
- RN-05 e RN-07 do lado das turmas e da lista de alunos (T19 e T06).

## Capabilities

### New Capabilities

- `tela-cursos`: tela T20 no frontend: lista, filtros no link, cadastro, edição, inativação, reativação, estados da tela e permissões.
- `aviso-temporario`: aviso de sucesso que some sozinho, no padrão do design system, para qualquer tela confirmar uma ação concluída.

### Modified Capabilities

Nenhuma. `lista-paginada`, `formulario-padrao` e `confirmacao-acao` são usadas como estão.

## Impact

- `frontend/src/generated/api`: client e schemas de cursos gerados pelo Orval (backend em dev).
- `frontend/src/features/courses`: feature nova.
- `frontend/src/app/(admin)/courses`: rotas novas.
- `frontend/src/config/navigation.config.ts`: "Cursos" disponível no menu, e `hasDetailPage` no item de navegação.
- `frontend/src/shared/lib/breadcrumbs.ts`: pula o id quando a seção não tem página de detalhe.
- `frontend/src/shared`: `Toaster` do Sonner em `components/ui`, montado em `AppProviders`, e helper de retorno em `lib/list`.
- `frontend/package.json` e `pnpm-lock.yaml`: dependência `sonner`.
- Nenhuma mudança no backend nem nos contratos de API.
