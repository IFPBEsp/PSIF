# Tasks

## 1. Endpoint provisório de cursos

- [x] 1.1 Criar `CourseRequest`, `CourseResponse` e o objeto de autor em `courses/web`, com descrição e exemplo no OpenAPI, e verificar em `/v3/api-docs` (dev) que os schemas têm os nomes e campos do design (evidencia: CourseControllerDevIT e CourseControllerProductionIT, 11 testes, BUILD SUCCESS em 2026-12-08)
- [x] 1.2 Criar `CourseController` com as 6 rotas, só no perfil `dev`, com dados fixos (TIN e TAD, ids do seed) e as respostas 400, 404, 409 e 422 documentadas com `ProblemDetail`; verificar com um IT no perfil dev que cada rota responde o status e o formato do design (evidencia: CourseControllerDevIT e CourseControllerProductionIT, 11 testes, BUILD SUCCESS em 2026-12-08)
- [x] 1.3 Verificar com um IT no perfil `production` que o controller provisório não existe no contexto (evidencia: CourseControllerDevIT e CourseControllerProductionIT, 11 testes, BUILD SUCCESS em 2026-12-08)
- [ ] 1.4 Gerar o client do frontend contra o backend em dev e conferir que saem funções para as 6 operações (sem incluir arquivos gerados no commit do backend)

## 2. Base em shared, sem banco

- [x] 2.1 Criar `RecordStatus` (`ACTIVE`, `INACTIVE`) e `StatusFilter` (`ATIVOS` como padrão, `INATIVOS`, `TODOS`) em `shared/status`; verificar com teste unitário, incluindo valor inválido gerando 400 no campo `status`
- [x] 2.2 Criar `PageResponse<T>` e os parâmetros de lista (`page`, `size` de 1 a 100, `sort` contra lista liberada) em `shared/pagination`; verificar com testes de 45 itens em páginas de 20 (3 páginas), `page` negativo, `size` 0 e 101 e `sort` inválido
- [x] 2.3 Criar a normalização do termo de busca em `shared/search` (espaços das pontas, mínimo de 2, escape de `%`, `_` e `\`); verificar com testes unitários dos casos da spec
- [x] 2.4 Adicionar `fields` opcional a `ApiException`, `ConflictException` e `BusinessRuleException` e devolvê-lo no `GlobalExceptionHandler`; verificar com testes no padrão de `GlobalExceptionHandlerTest`: 409 e 422 com campo, 422 sem campo (sem `fields`) e 400 de validação inalterado

## 3. Listagem de cursos

- [x] 3.1 Criar `ActorReference` e `AuditedEntity` em `shared/audit` e a entidade `Course` em `courses/domain`; verificar que o contexto sobe com `ddl-auto=validate` em um IT
- [x] 3.2 Criar os predicados de busca sem caixa e sem acento em `shared/search` e as `Specification` de cursos (situação e sigla ou nome), com o `CourseRepository` carregando os autores por `@EntityGraph`; verificar nos ITs do item 3.3
- [x] 3.3 Criar o serviço de listagem e o mapeamento para `CourseResponse` e `PageResponse`; verificar com IT: 25 cursos dão 20 e 5 com total 25; "tecnico" encontra "Técnico em Informática"; `INATIVOS`, `TODOS` e o padrão `ATIVOS`; ordenação por sigla; `%` como texto; sem consulta por curso (conferido pela contagem de statements)

## 4. Cadastro e edição

- [x] 4.1 Criar `Course.create` e a edição no domínio, registrando criação e edição pelo `AuditedEntity`; verificar com testes unitários de criação como Ativo e de edição preservando a criação
- [x] 4.2 Validar a entrada no `CourseRequest` com os textos da seção 9 e sigla e nome sem espaços nas pontas; verificar com teste de validação: campo vazio ou só espaços, sigla com 11 caracteres, séries 0 e 5, e o texto provisório do nome com mais de 150 caracteres
- [x] 4.3 Criar o serviço de cadastro e edição com a verificação de unicidade (sigla sem caixa, nome sem caixa e sem acento, ignorando o próprio curso) e a conversão da violação dos índices em 409 com o campo; verificar com IT: "tin" contra "TIN", "INFORMATICA" contra "Informática", editar mantendo a própria sigla, e duas threads salvando a mesma sigla (uma 409, nunca 500)
- [x] 4.4 Verificar com IT que o cadastro grava `createdAt` e `createdBy` com o usuário informado, e que a edição grava `updatedAt` e `updatedBy` sem alterar a criação

## 5. Inativar, reativar e regras que dependem de turma

- [x] 5.1 Criar a porta da maior série ativa do curso e a consulta nativa em `school_classes`; verificar com IT usando `insertClass`: ativas na 2ª e na 3ª série dão 3; só turmas inativas dão vazio
- [x] 5.2 Aplicar a RN-04 na edição, com bloqueio da linha do curso e erro 422 em `seriesCount`; verificar com IT: reduzir de 4 para 2 com turma ativa na 3ª série recusa; com turmas ativas só até a 2ª salva; turma inativa na 3ª não trava
- [x] 5.3 Criar inativar e reativar (RN-03), com repetição sem efeito e registro de `updatedAt` e `updatedBy`; verificar com IT: com turma ativa recusa em 422 sem `fields`; sem turma ativa inativa; reativar volta a Ativo
- [x] 5.4 Verificar com IT que o curso inativado some da listagem padrão e aparece em `INATIVOS` e `TODOS`, com o mesmo id e a mesma criação

## 6. Controller definitivo, permissões e sessão

- [x] 6.1 Trocar os dados fixos do controller provisório pelas chamadas aos serviços, sem `@Profile`, mantendo rotas, DTOs e status; verificar comparando as rotas e os schemas de `/v3/api-docs` antes e depois (sem diferença de formato)
- [x] 6.2 Cobrir as rotas com MockMvc e PostgreSQL real: 201 com `Location`, 400 com `fields`, 409 de sigla e de nome, 422 de RN-03 e RN-04, 404 de curso inexistente e 405 para DELETE com o curso preservado
- [x] 6.3 Aplicar as permissões `COURSES_VIEW`, `COURSES_CREATE`, `COURSES_UPDATE` e `COURSES_CHANGE_STATUS` e ler o autor de `SessionAuthentication` (só quando a #44 estiver na `dev`); verificar com IT: psicopedagoga permitida, professor, aluno e responsável com 403, sem sessão com 401, e `createdBy` igual ao usuário logado

## 7. Validação final

- [x] 7.1 Rodar a suíte completa do backend, unitários e `*IT`, sem falhas (evidencia: `./mvnw verify`, 238 testes, 0 falhas e 0 erros)
- [x] 7.2 Conferir que nada em `shared` é específico de curso, com `grep -rniwE "courses?|cursos?" backend/src/main/java/br/edu/ifpb/psif/shared` sem resultado
- [x] 7.3 Rodar `openspec validate criar-padrao-cadastro-cursos --strict` sem erro
- [ ] 7.4 Subir o backend em dev e exercitar com `curl`: buscar "tecnico", tentar inativar o TIN (turmas ativas, 422), cadastrar e inativar um curso novo e confirmar a auditoria
- [x] 7.5 Conferir cada critério de aceite da issue #45 com a evidência (teste ou execução) anotada no PR

## Workflow follow-up

- Publicar o PR 1 (grupo 1) antes das regras; push e abertura de PR só com autorização do Dario.
- Arquivar o change depois da revisão e do merge do segundo PR.
