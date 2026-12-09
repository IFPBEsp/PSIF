# Proposal

## Why

As telas da fase 1 precisam de um contrato único de autorização e visibilidade. Hoje a identidade devolve `permissions` vazio, a API apenas exige autenticação e não existe política compartilhada para decidir quais alunos cada perfil vê. Sem essa base, cada tela reimplementaria a matriz de permissões e as regras `RG-07`, `RG-08`, `RG-09` e `RG-17`, com risco de divergência e de vazamento de dados.

## What Changes

- Definir o catálogo de permissões a partir da matriz da seção 10 do índice, associando cada perfil às permissões das telas e ações que pode usar.
- Retornar as permissões reais do perfil em `GET /auth/me`, mantendo lista vazia para contas `AWAITING_FIRST_ACCESS` e o formato atual do contrato.
- Aplicar autorização no backend por permissão: operação sem a permissão exigida responde `403` "Acesso negado" em `ProblemDetail`, sem executar efeitos colaterais.
- Adaptar a interface: verificação de permissão, itens de menu filtrados e estado "Acesso negado" do `T26`, com a mensagem e a ação "Voltar ao Início".
- Implementar a política de visibilidade de alunos para os quatro perfis (`RG-07`, `RG-08`, `RG-09` e `RG-17`), tanto para listagens quanto para abertura de um aluno.
- Responder `404` "Não encontrado" de forma indistinguível para aluno inexistente e aluno fora da visibilidade (`RG-13`), sem revelar a existência do registro.
- Cobrir a política com testes dos quatro perfis, incluindo professor que perdeu a turma e responsável sem autorização de maioridade.

### Fora de escopo (não objetivos)

- Telas `T06`, `T07` e `T08` e seus endpoints de negócio: esta entrega cria o contrato e a política que elas consumirão.
- Gestão de credenciais, redefinição de senha e encerramento de outras sessões, tratados na change `credenciais-sessoes`.
- Restrição de campos por perfil em cada DTO (`RG-11`) e visibilidade de participantes em eventos e pedidos (`RG-31`).
- Telas de login, primeiro acesso, bloqueio por tentativas e aceite de termos (issue #52).

## Capabilities

### New Capabilities

- `autorizacao-permissoes`: catálogo de permissões por perfil, permissões na identidade, proteção de operações com `403` e adaptação da interface (menu, verificação e estado "Acesso negado").
- `visibilidade-alunos`: escopo de listagem e verificação de acesso por aluno para Psicopedagoga, Professor, Aluno e Responsável, com resposta indistinguível de item inexistente (`404`).

### Modified Capabilities

- `autenticacao-usuario`: a consulta de identidade passa a devolver as permissões reais do perfil, em vez de lista vazia, mantendo o formato do contrato.

## Impact

- **Backend**: catálogo de permissões e autoridades no módulo `auth`; configuração de method security; política de visibilidade no módulo de alunos; `GET /auth/me`; respostas `403` e `404` padronizadas; testes de integração dos quatro perfis.
- **Frontend**: verificação de permissão, filtro de navegação, estado "Acesso negado" do `T26` e tratamento de `404` para itens fora de visibilidade.
- **Contratos e documentação**: atualização do `/v3/api-docs`, regeneração do client Orval e registro do catálogo de permissões na documentação de contratos.
