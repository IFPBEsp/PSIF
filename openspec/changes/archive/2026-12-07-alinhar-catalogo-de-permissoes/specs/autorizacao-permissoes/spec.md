# Spec Delta

## ADDED Requirements

### Requirement: Identificadores do catálogo de permissões da fase 1
O sistema SHALL expor o catálogo de permissões aprovado para a fase 1, sem identificadores substitutos ou permissões de outras fases.

#### Scenario: Identidade expõe os identificadores do catálogo
- **WHEN** um usuário ativo consulta sua identidade
- **THEN** os identificadores disponíveis no catálogo são exatamente `STUDENTS_LIST`, `STUDENTS_VIEW`, `STUDENTS_CREATE`, `STUDENTS_UPDATE`, `STUDENTS_CHANGE_STATUS`, `STUDENTS_MANAGE_GUARDIANS`, `STUDENTS_MANAGE_AUTHORIZATION`, `STUDENTS_PRINT_RECORD`, `TEACHERS_VIEW`, `TEACHERS_CREATE`, `TEACHERS_UPDATE`, `TEACHERS_CHANGE_STATUS`, `COURSES_VIEW`, `COURSES_CREATE`, `COURSES_UPDATE`, `COURSES_CHANGE_STATUS`, `DIFFICULTIES_VIEW`, `DIFFICULTIES_CREATE`, `DIFFICULTIES_UPDATE`, `DIFFICULTIES_CHANGE_STATUS`, `STAFF_VIEW`, `STAFF_CREATE`, `STAFF_UPDATE`, `STAFF_CHANGE_STATUS`, `CLASSES_VIEW`, `CLASSES_CREATE`, `CLASSES_UPDATE`, `CLASSES_CHANGE_STATUS`, `CLASS_ASSIGNMENTS_MANAGE`, `USERS_RESET_PASSWORD`, `CHARACTERISTICS_VIEW`, `CHARACTERISTICS_UPDATE` e `CHARACTERISTICS_VIEW_HISTORY`

### Requirement: Concessões de permissões por perfil do contrato
O sistema SHALL conceder a cada perfil exatamente as permissões definidas para ele no contrato aprovado da fase 1.

#### Scenario: Identidade devolve o conjunto do perfil
- **WHEN** usuários ativos de cada perfil consultam sua identidade
- **THEN** a Psicopedagoga recebe todas as 33 permissões; o Professor recebe `STUDENTS_LIST`, `STUDENTS_VIEW`, `CLASSES_VIEW` e `CHARACTERISTICS_VIEW`; Aluno e Responsável recebem somente `STUDENTS_VIEW`; nenhum perfil recebe identificadores fora de seu conjunto
