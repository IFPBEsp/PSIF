# Design

## Context

Veja `proposal.md` para a motivação e os limites de escopo. O estado atual que condiciona o desenho:

- `GET /auth/me` devolve `permissions` como `List.of()`, e `SessionAuthenticationFilter` já publica a autoridade `ROLE_<PERFIL>` na sessão de segurança.
- `SecurityConfiguration` exige apenas autenticação; não há method security nem catálogo de permissões.
- `UserRole` possui `PSYCHOPEDAGOGUE`, `TEACHER`, `STUDENT` e `GUARDIAN`; o `User` carrega `role`, `status` e `firstAccessCompletedAt`.
- O schema já possui `students`, `student_class_enrollments` (`ended_at`), `teacher_class_assignments` (`unlinked_at`), `student_guardians` (`unlinked_at`) e `guardian_access_authorizations` (`revoked_at`).
- `GuardianAccessRepository` já implementa a regra de acesso do responsável no nível "possui algum aluno", usada para cortar a sessão; não existe versão por aluno.
- O frontend já recebe `permissions` em `AuthenticatedUser`, mas não os usa; a navegação é provisória e não há estado "Acesso negado".
- Não existem endpoints de alunos `T06`/`T08`; a política precisa nascer pronta para ser consumida por eles.

## Goals / Non-Goals

**Goals:**

- Um único catálogo de permissões, derivado da matriz da seção 10 do índice, consumido pelo backend e pelo frontend.
- Enforcement no servidor com `403` padronizado e sem efeitos colaterais.
- Política de visibilidade reutilizável, aplicável tanto a listagens paginadas quanto à abertura de um aluno.
- Resposta `404` indistinguível para aluno inexistente e fora de visibilidade.
- Testes que provem o comportamento dos quatro perfis e as bordas de perda de vínculo e autorização.

**Non-Goals:**

- Implementar as telas `T06`, `T07` e `T08` ou seus endpoints de negócio.
- Restringir campos por perfil (`RG-11`) ou participantes de eventos (`RG-31`).
- Criar catálogo administrável em banco ou tela de gestão de permissões.
- Alterar o formato dos tokens ou incluir permissões no JWT.

## Decisions

### 1. Catálogo em código, não em tabela

O catálogo será um enum `Permission` com um mapa estático `UserRole -> Set<Permission>`. O motivo é que a matriz é contrato de produto e muda junto com a release, não em tempo de execução. Uma tabela exigiria migração, cache e uma tela de administração que o produto não pede.

**Alternativa rejeitada:** tabela `role_permissions` com seed. Acrescenta estado e permite divergência entre ambientes sem ganho funcional nesta fase.

**Consequência:** o catálogo é versionado no código e coberto por teste que compara o mapa com a matriz esperada, para evitar deriva silenciosa.

### 2. Identificadores no formato `RECURSO_ACAO`

As permissões usam `UPPER_SNAKE_CASE` no formato `RECURSO_ACAO`, por exemplo `STUDENTS_VIEW` e `TEAM_MANAGE`. O nome descreve a capacidade, não a tela, para que a mesma permissão sirva a mais de uma tela quando o produto permitir.

Catálogo inicial derivado da seção 10:

| Permissão | Psicopedagoga | Professor | Aluno | Responsável |
| --- | --- | --- | --- | --- |
| `STUDENTS_VIEW` | sim | sim | não | não |
| `STUDENTS_MANAGE` | sim | não | não | não |
| `STUDENTS_PROFILE_VIEW` | sim | sim | sim | sim |
| `STUDENTS_HEALTH_VIEW` | sim | não | não | não |
| `STUDENTS_FOLLOW_UPS_VIEW` | sim | não | sim | sim |
| `STUDENTS_CHARACTERISTICS_VIEW` | sim | sim | não | não |
| `STUDENTS_WEEKLY_PLAN_VIEW` | sim | não | sim | sim |
| `SCHEDULE_VIEW` | sim | sim | sim | sim |
| `EVENTS_MANAGE` | sim | sim | não | não |
| `EVENTS_PARTICIPATE` | sim | sim | sim | sim |
| `APPOINTMENT_REQUESTS_REVIEW` | sim | não | não | não |
| `APPOINTMENT_REQUESTS_CREATE` | não | não | sim | sim |
| `ADAPTED_ACTIVITIES_VIEW` | sim | sim | sim | sim |
| `ADAPTED_ACTIVITIES_MANAGE` | não | sim | não | não |
| `TEACHER_NOTES_VIEW` | sim | sim | não | não |
| `TEACHER_NOTES_CREATE` | não | sim | não | não |
| `INFORMATION_RECEIVE` | sim | não | não | não |
| `INFORMATION_SEND` | não | não | sim | sim |
| `CLASSES_VIEW` | sim | sim | não | não |
| `CLASSES_MANAGE` | sim | não | não | não |
| `COURSES_MANAGE` | sim | não | não | não |
| `TEACHERS_MANAGE` | sim | não | não | não |
| `DIFFICULTIES_MANAGE` | sim | não | não | não |
| `TEAM_MANAGE` | sim | não | não | não |
| `FORMS_MANAGE` | sim | não | não | não |
| `LIBRARY_SEARCH` | sim | não | não | não |
| `CREDENTIALS_RESET` | sim | não | não | não |

Telas universais (`T01` a `T05` e `T26`) não exigem permissão. `CREDENTIALS_RESET` já nasce no catálogo para a change `credenciais-sessoes` não precisar alterá-lo.

**Alternativa rejeitada:** uma permissão por tela (`SCREEN_T06`). Amarraria o contrato à numeração do PRD e impediria reutilização em ações compartilhadas.

### 3. Permissões derivadas do perfil a cada requisição

O filtro de sessão monta as autoridades a partir do `User` carregado na requisição, incluindo `ROLE_<PERFIL>` e uma autoridade por permissão do catálogo. As permissões não entram no JWT: assim, uma mudança de perfil ou de catálogo vale na requisição seguinte, sem esperar o token expirar.

**Alternativa rejeitada:** gravar permissões no token de acesso. Exigiria revogar tokens a cada ajuste de permissão e criaria divergência entre token e banco.

### 4. Enforcement com method security e resposta padronizada

`SecurityConfiguration` passa a habilitar method security. Operações protegidas usam uma anotação de pré-autorização por autoridade. O `AccessDeniedHandler` e o tratamento de `AccessDeniedException` devolvem `403` com `ProblemDetail` de título "Acesso negado" e detalhe do `T26`, usando um `type` próprio (`urn:psif:auth:access-denied`) para o frontend distinguir de `401`.

**Alternativa rejeitada:** checar permissão manualmente no início de cada serviço. Repetiria a regra e esqueceria operações novas.

### 5. Política de visibilidade com escopo explícito e consulta no banco

A política expõe um `StudentScope` (`ALL`, `TEACHER`, `STUDENT`, `GUARDIAN`, `NONE`) e uma verificação `canView(user, studentId)`. Listagens recebem o escopo e o aplicam na consulta SQL, antes da paginação, para que o total e o tamanho da página continuem corretos. A verificação por aluno reutiliza a mesma consulta.

Regras:

- Psicopedagoga: `ALL`.
- Professor: `students.status = 'ACTIVE'` e vínculo ativo em `teacher_class_assignments` com matrícula aberta em `student_class_enrollments`.
- Aluno: `students.user_id = usuário da sessão`.
- Responsável: vínculo ativo em `student_guardians`, aluno `ACTIVE` e (menor de 18 anos na data de Brasília ou autorização vigente em `guardian_access_authorizations`).
- Perfil desconhecido ou sem vínculo: `NONE`.

**Alternativa rejeitada:** carregar todos os alunos e filtrar em memória. Quebra paginação, total e desempenho, além de expor registros fora do escopo em consultas futuras.

### 6. `404` único para inexistente e fora de visibilidade

A abertura de aluno consulta a política e, quando o identificador não existe ou está fora do escopo, lança a mesma `ResourceNotFoundException`, com o mesmo detalhe. O controller não diferencia os casos. A listagem não inclui o item e o total não o conta.

**Alternativa rejeitada:** `403` para item fora do escopo. Contraria `RG-13` e revela que o registro existe.

### 7. Interface com verificação, menu e estado "Acesso negado"

O frontend ganha uma função pura `can(user, permission)` e itens de navegação com permissão opcional. Itens universais ou ainda sem contrato de permissão permanecem visíveis; itens associados a uma permissão são filtrados. A tela `T26` de "Acesso negado" vira um componente reutilizável, com o texto aprovado e a ação "Voltar ao Início", renderizado dentro da casca. O `404` do backend é convertido no estado "Não encontrado" pela tela que consumir o recurso.

**Alternativa rejeitada:** redirecionar para uma rota `/forbidden`. Perde o endereço original e não segue o `T26`, que prevê o estado dentro do layout normal.

## Risks / Trade-offs

- **Catálogo divergir da matriz do PRD** → teste que percorre a matriz esperada e compara o mapa de cada perfil; comentário no enum apontando a seção 10.
- **Interface ser confundida com a proteção** → todo endpoint protegido tem teste de integração com perfil sem permissão; a interface apenas adapta.
- **Paginação incorreta ao filtrar visibilidade** → o escopo entra na consulta SQL antes de contar e paginar; teste de integração com mais de uma página e aluno fora do escopo.
- **Vazamento por diferença entre `404` e `403`** → teste que compara tipo, título e detalhe das duas respostas.
- **Professor com vínculo encerrado continuar vendo aluno por cache** → a política consulta o vínculo a cada requisição, sem cache de escopo; teste cobre o encerramento.
- **Menu provisório divergir do menu da seção 8** → nesta entrega só recebem permissão os itens que já correspondem a telas da matriz; a troca do menu completo continua nas telas da fase 1.

## Migration Plan

Não há alteração de schema. A ordem de implantação é backend e depois frontend, porque o frontend passa a depender das permissões reais na identidade. O rollback é a reversão do código; nenhum dado precisa ser migrado.

## Open Questions

Nenhuma pendente para iniciar a implementação.
