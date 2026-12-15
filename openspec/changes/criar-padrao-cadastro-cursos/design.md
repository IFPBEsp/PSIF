# Design

## Context

Veja `proposal.md` (Why) e as specs `padrao-cadastro-backend` e `gestao-cursos`.

Estado do backend na base (`dev`):

- `shared` só tem `config` e `error`. Há `BusinessRuleException` (422), `ConflictException` (409), `GlobalExceptionHandler` e `ProblemDetailFactory`. Só o erro de validação (400) devolve `fields`.
- As tabelas `users`, `courses` e `school_classes` e a função `immutable_unaccent` já existem (#43). `courses` tem os índices únicos `uk_courses_code` (`lower(code)`) e `uk_courses_name` (`lower(immutable_unaccent(name))`), e os `created_by` e `updated_by` apontam para `users`. O Hibernate roda com `ddl-auto=validate`.
- Não há Spring Security na `dev`. A #44, ainda aberta, traz a sessão (`SessionAuthentication`, lida com `@AuthenticationPrincipal`), o catálogo `Permission` (já com `COURSES_*`) e mexe em `ApiException` e `GlobalExceptionHandler`.
- A convenção de listagem da #43 é `page`, `size` (padrão 20), `sort`, `q` e um parâmetro por filtro, com `PageResponse` e situação `ATIVOS`, `INATIVOS` e `TODOS`. O frontend (#46) espera `content`, `page`, `size`, `totalElements` e `totalPages`, e lê `fields` dos erros. O client é gerado por `orval` a partir de `/v3/api-docs`, que só existe em dev.

### Premissas registradas

- A pasta da camada de entrada se chama `web`, como na #44, apesar de a arquitetura citar `api`.
- Os parâmetros se chamam `q`, `status`, `page`, `size` e `sort`, e os campos do curso, em inglês como no banco: `code`, `name`, `seriesCount`.
- Editar um curso inativo é permitido, e a edição não muda a situação.
- Inativar e reativar atualizam `updatedAt` e `updatedBy`. Repetir a operação é sucesso sem mudança.
- `PUT` sem nenhuma alteração também grava "Editado em", assim como inativar e reativar, porque são mudanças de estado do cadastro (RG-15). Decisão mantida: o PRD não pede detecção de edição idêntica, e comparar valores no serviço acrescentaria regra sem exigência. Alternativa rejeitada: ignorar o `PUT` idêntico.
- A sigla é guardada como foi digitada, sem espaços nas pontas.
- Na mensagem da RN-04, o primeiro `{série}` vira "3ª série" e o segundo, o número "3".
- Os textos de "nome repetido" e de "nome com mais de 150 caracteres" não estão na seção 9 do PRD. Entram como texto provisório, no padrão da sigla.

## Goals / Non-Goals

**Goals:**

- Peças em `shared` que os outros cadastros reaproveitam sem saber o que é curso.
- Contrato HTTP de cursos publicado no OpenAPI antes das regras e que não muda de formato depois.
- Regras da T20 no domínio, testadas contra o PostgreSQL real, com `unaccent` e os índices únicos.

**Non-Goals:**

- Entidade de turma, listagem de turmas e as regras da T19.
- Índice para a busca. O catálogo de cursos é pequeno.
- Cache, eventos ou jobs.

## Decisions

### Organização: módulo `courses` com camadas e peças pequenas em `shared`
`courses` tem `web`, `application`, `domain` e `infrastructure`. `shared` ganha `pagination`, `search`, `status` e `audit`, ao lado de `error`. Nenhum serviço ou repository genérico.
- Racional: a arquitetura manda "domínio antes de shared" e a issue proíbe o genérico. As peças de `shared` são o que os seis cadastros repetem sem variação.
- Alternativa rejeitada: um `CrudService<T>` com repository genérico. Esconde as regras de cada tela e contraria a seção 13 da arquitetura.

### Endpoint provisório: o controller final, só em `dev`, com dados fixos
O `CourseController` nasce com as 6 rotas, os DTOs e as respostas de erro documentadas definitivos, ativo só no perfil `dev` e respondendo dados fixos (TIN e TAD, com os ids do seed). Na etapa final ele perde o `@Profile` e passa a chamar os serviços, mantendo rotas, DTOs e status.
- Rotas: `GET /courses` (`listCourses`), `GET /courses/{id}` (`getCourse`), `POST /courses` (`createCourse`, 201 e `Location`), `PUT /courses/{id}` (`updateCourse`), `POST /courses/{id}/inactivate` (`inactivateCourse`) e `POST /courses/{id}/reactivate` (`reactivateCourse`). Tag "Cursos". Não existe DELETE.
- Resposta do curso: `id`, `code`, `name`, `seriesCount`, `status` (`ACTIVE` ou `INACTIVE`), `createdAt`, `createdBy` (`{id, name}`), `updatedAt` e `updatedBy`, os dois últimos nulos se nunca editado. Datas em UTC (ISO-8601).
- Racional: o `orval` lê o OpenAPI do backend em dev, então basta o contrato estar lá. O `@Profile("dev")` impede que dados falsos cheguem à produção, onde o OpenAPI nem existe.
- Alternativa rejeitada: um serviço falso por trás do controller. Precisaria existir em produção ou ser trocado por condição de bean, e o controller não mudaria nada.

### Página própria em vez do `Page` do Spring
`PageResponse<T>` em `shared/pagination`, com `page` a partir de 0, `size` de 1 a 100 (padrão 20) e `sort` validado contra uma lista de campos liberados por cadastro. Cursos libera só `code,asc`. O desempate por `id` mantém a ordem estável.
- Racional: o formato do `Page` serializado pelo Spring é diferente do que o frontend espera, e `Pageable` direto aceitaria qualquer propriedade da entidade e qualquer tamanho. Parâmetro inválido vira 400 no campo, no formato que o `applyApiError` já entende.
- Alternativa rejeitada: aceitar `Pageable` e corrigir depois no BFF. Espalha a conversão e deixa os nomes da entidade vazarem para o contrato.
- Observação: `StudentPage` da #44 é objeto interno do domínio de alunos. A T06 o converte para `PageResponse` na borda.

### Busca e filtros com `Specification`
Situação e busca viram `Specification` combináveis, com um predicado em `shared/search` que compara `lower(immutable_unaccent(coluna))` com o termo normalizado (sem espaços nas pontas, mínimo de 2 caracteres, `%`, `_` e `\` escapados). Cursos aplica sobre sigla e nome. Para a unicidade do nome, a verificação usa a mesma expressão do índice `uk_courses_name`.
- Racional: a arquitetura pede evitar um método de repository por combinação de filtros, e `Specification` funciona com `Pageable` e `JpaSpecificationExecutor`.
- Alternativa rejeitada: `@Query` com parâmetros opcionais (`:q is null or ...`). No PostgreSQL, parâmetro nulo tipado costuma dar erro ou plano ruim, e cada filtro novo mexe na consulta toda.

### Auditoria com o autor passado de forma explícita
`AuditedEntity` (em `shared/audit`) guarda `createdAt`, `createdBy`, `updatedAt` e `updatedBy` e expõe duas operações do domínio: registrar criação e registrar edição, ambas recebendo o id do autor e o instante. O controller lê o autor da sessão e o repassa pela camada de aplicação. Os autores são referenciados por `ActorReference`, uma entidade somente de leitura (`id` e `name`) mapeada em `users`, carregada junto da página por `@EntityGraph`, para trazer `{id, name}` sem consulta por curso.
- Racional: o autor fica visível no caso de uso e nos testes, e nada depende do `SecurityContext` para a camada de aplicação funcionar. `ActorReference` evita depender do módulo `users` da #44, que ainda não está na `dev`.
- Alternativas rejeitadas: Spring Data JPA Auditing com `AuditorAware` (acopla ao `SecurityContext`, esconde o autor e não traz o nome); trigger no banco (a sessão do banco não conhece o usuário da aplicação).

### Erros de regra com o campo
`ApiException` e as exceções de conflito e regra de negócio ganham um mapa opcional campo para mensagem, e o `GlobalExceptionHandler` o devolve em `fields`, igual à validação 400. Sem mapa, a resposta continua como hoje.
- Racional: o `applyApiError` do frontend já lê `fields` de qualquer `ApiError` e leva ao `setError`; erro sem campo cai no aviso geral.
- Alternativa rejeitada: uma exceção nova só para erro de campo. Duplicaria o status e o título já definidos nas outras duas.

### Unicidade: verificar antes e proteger com o índice
O serviço consulta a sigla (sem caixa) e o nome (sem caixa e sem acento), ignorando o próprio curso na edição, para devolver 409 no campo certo. Se duas requisições passarem juntas, o índice recusa a segunda, e o serviço converte a violação, pelo nome do índice (`uk_courses_code` ou `uk_courses_name`), no mesmo 409. O salvamento usa `saveAndFlush` dentro da transação.
- Racional: a verificação dá a mensagem certa no caso comum, e o índice, que já existe, fecha a corrida.
- Alternativa rejeitada: só capturar `DataIntegrityViolationException`. Funcionaria, mas a transação já estaria marcada para reversão e a lógica de qual campo conflitou ficaria dependente do texto do erro do banco.

### Regras que dependem de turma por uma porta pequena
O domínio de cursos define uma porta que devolve a maior série das turmas ativas de um curso (vazia se não há). A implementação, em `infrastructure`, faz uma consulta nativa em `school_classes`. RN-03 é "há turma ativa" e RN-04 é "a maior série ativa é maior que o novo número de séries". Inativar e reduzir o número de séries bloqueiam a linha do curso (`FOR UPDATE`) durante a verificação.
- Racional: uma consulta serve às duas regras, e a entidade de turma pertence à #50. Quando ela existir, a porta passa a chamar a aplicação do módulo de turmas, sem mudar o domínio de cursos.
- Alternativa rejeitada: criar `SchoolClass` agora. Traria código de uso exclusivo de outra issue e o risco de divergir do que a #50 definir.

### Validação de entrada
O `CourseRequest` tem Bean Validation com os textos aprovados da seção 9 do PRD, e sigla e nome entram sem espaços nas pontas. Só a validação de formato fica na entrada; unicidade e as regras de turma ficam no serviço e no domínio, depois dela.
- Racional: segue a seção 7 da arquitetura (formato antes do caso de uso, regra depois).
- Alternativa rejeitada: validar tudo no controller. Mistura regra de negócio com contrato HTTP.

### Testes
Testes unitários para o que não precisa de banco (parâmetros de página, normalização da busca, regras do domínio, mensagens de validação) e `*IT` com Testcontainers e PostgreSQL 17 para tudo que depende de `unaccent`, dos índices e das turmas. As rotas são testadas com MockMvc. O `DatabaseTestSupport` passa a ser público para o pacote de cursos reaproveitar `insertCourse`, `insertClass` e `insertPsychopedagogue`.
- Racional: unicidade sem acento e a busca só são confiáveis contra o banco real, e os ITs atuais já seguem esse padrão.
- Alternativa rejeitada: H2 ou mocks do repository. Não têm `unaccent` nem os índices por expressão.

## Risks / Trade-offs

- [A #44 também altera `ApiException`, `GlobalExceptionHandler` e o `pom.xml`] → A mudança de `fields` é pequena e localizada; ela entra depois de a #44 estar na `dev` ou com rebase combinado com o Dario, e nada é refeito sem a autorização dele.
- [Duas entidades mapeadas na tabela `users` (`ActorReference` e o `User` da #44)] → `ActorReference` é somente leitura, com só `id` e `name`, e fica documentada; quando houver uma consulta de nomes no módulo `users`, ela pode trocar a referência.
- [Criar uma turma enquanto o curso é inativado ou tem o número de séries reduzido] → A verificação bloqueia a linha do curso; a #50 deve tomar um bloqueio compartilhado na criação de turma.
- [Busca sem índice] → O catálogo de cursos é pequeno; reavaliar com `EXPLAIN` se o volume crescer ou quando uma tabela maior (alunos) adotar o padrão.
- [Entre as duas entregas, só `dev` tem as rotas de cursos] → Nada consome o endpoint em produção ainda, e o contrato já está no OpenAPI desde a primeira entrega.
- [Textos de mensagem ainda não aprovados no PRD] → Ficam em um lugar só e marcados como provisórios nas tarefas, até o PRD ser atualizado.

## Migration Plan

- Nenhuma migration: as tabelas e índices já existem.
- Entrega em dois PRs: o primeiro com o endpoint provisório (grupo 1 das tarefas), o segundo com o restante. Reverter qualquer um não afeta o banco.

## Open Questions

- Os textos de "nome repetido" e de "nome com mais de 150 caracteres" precisam entrar na seção 9 de `docs/prds/prd-t20-cursos.md` (e qual o limite do nome). Os provisórios mantêm o formato "Já existe um curso com este nome. Use outro nome e salve de novo." e "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.".
- Confirmar com quem mantém o PRD se inativar e reativar devem mudar o "Editado em" (assumido que sim).
- Confirmar se a pasta da camada de entrada segue `web` (como a #44) ou `api` (como a arquitetura).
