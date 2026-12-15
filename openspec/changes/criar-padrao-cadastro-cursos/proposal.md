# Proposal

## Why

Cursos, turmas, professores, dificuldades, equipe e alunos são cadastros com o mesmo comportamento no backend: listar com paginação, buscar ignorando acento, filtrar por situação, cadastrar, editar, inativar e reativar sem excluir, e mostrar quem criou e quem editou. Sem um padrão provado num caso real, cada trilha resolve isso de um jeito. A #45 entrega o padrão em `shared` e o aplica em Cursos (backend da T20), para que as outras telas copiem o módulo de cursos. O endpoint provisório sai antes das regras, para a tela da T20 (#71) gerar o client sem esperar.

## What Changes

- Publica um endpoint provisório de cursos, só no perfil `dev`, com a estrutura final (rotas, requests, responses e erros no OpenAPI) e respostas fixas.
- Cria em `shared` o que os cadastros repetem: página de 20 itens com total (RG-19), busca sem caixa e sem acento a partir de 2 caracteres (RG-20), situação Ativo e Inativo sem exclusão (RG-14), auditoria de criação e edição com o usuário da sessão (RG-15), unicidade sem caixa e sem acento e erro de regra com o campo afetado.
- Cria o módulo `courses` com todas as regras da T20, inclusive RN-03 e RN-04, que consultam as turmas ativas na tabela `school_classes`.
- Adiciona testes de integração do módulo de cursos.
- Não há migration: as tabelas e os índices de unicidade já existem (#43).

Não-objetivos:

- Tela de cursos (#71).
- Repository ou serviço genérico para todos os cadastros. O padrão é só o que se repete de fato; o resto fica em cada módulo.
- Entidade, endpoints e regras de turmas (#50). Cursos só lê `school_classes`.
- Login, sessão e catálogo de permissões (#44). Cursos usa o que a #44 entrega.
- Mudança em `docs/backend/architecture-and-stack.md`.

## Capabilities

### New Capabilities

- `padrao-cadastro-backend`: comportamento comum dos cadastros da API: listagem paginada, ordenação, busca, filtro de situação, inativação sem exclusão, auditoria, unicidade e erros com campo.
- `gestao-cursos`: backend da T20 Cursos: listar, consultar, cadastrar, editar, inativar e reativar cursos, com as regras que dependem de turma e as permissões por perfil.

### Modified Capabilities

Nenhuma. As specs existentes em `openspec/specs/` são do frontend e não mudam.

## Impact

- `backend/src/main/java/br/edu/ifpb/psif/shared`: novos pacotes de página, busca, situação e auditoria, e `fields` opcional nos erros.
- `backend/src/main/java/br/edu/ifpb/psif/courses`: módulo novo.
- `backend/src/test`: testes do módulo e do que foi para `shared`; o apoio de teste de banco passa a ser visível ao pacote de cursos.
- OpenAPI em `/v3/api-docs` (só em dev): rotas e schemas de cursos, que o `orval` do frontend transforma em client.
- Depende de #43 (tabelas e seed, já na base). Usa a #44 (sessão e permissões) na última etapa; ver `design.md`.
