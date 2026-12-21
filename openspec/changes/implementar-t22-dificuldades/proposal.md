# Proposal

## Why

O cadastro dos alunos precisa usar sempre os mesmos nomes e descrições de dificuldades. Hoje a tabela existe no banco, mas a psicopedagoga não tem como manter o catálogo. A #49 entrega a T22 Dificuldades inteira, backend e tela, seguindo o padrão de cadastro da #45 e o kit de lista e formulário da #46.

## What Changes

- Cria a API de dificuldades: listar, listar as ativas para escolha, consultar, cadastrar, editar, inativar e reativar.
- Cria a tela de lista com busca, filtros de tipo e situação, paginação e as ações por linha.
- Cria o formulário de cadastro e edição, em rota própria, e a versão em diálogo para ser aberta dentro do cadastro de aluno (RN-05).
- Libera o item "Dificuldades" no menu.
- Limita "Características" e "Mais informações" a 2000 caracteres, na API e no formulário.
- Gera o client da API com o Orval e usa os endereços e os tipos gerados na tela.
- Não há migration: a tabela e o índice de unicidade já existem (#43).

Não-objetivos:

- Vincular dificuldade a aluno e abrir o diálogo a partir do formulário de aluno: é da T07.
- Mostrar a dificuldade no perfil do aluno para o professor (RN-07): é da T08.
- Filtro e coluna "Dificuldade" na lista de alunos (RN-08): é da T06.
- Excluir dificuldade (RN-06).
- Outras ordenações além do nome de A a Z.

## Capabilities

### New Capabilities

- `gestao-dificuldades`: backend da T22: regras, consultas, permissões e contagem de alunos ativos vinculados.
- `tela-dificuldades`: tela da T22: lista, filtros, formulário, confirmações, mensagens e estados.

### Modified Capabilities

Nenhuma.

## Impact

- `backend/src/main/java/br/edu/ifpb/psif/difficulties` e os testes do módulo: novos.
- `frontend/src/features/difficulties` e `frontend/src/app/(admin)/difficulties`: novos.
- `frontend/src/config/navigation.config.ts`: item "Dificuldades" disponível.
- `frontend/src/generated/api`: client gerado de novo. Traz também os cursos, que já estavam na API e ainda não tinham sido gerados nesta base.
- Depende da #43 (tabelas), da #44 (sessão e permissões), da #45 (padrão de cadastro) e da #46 (kit).
