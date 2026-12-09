## ADDED Requirements

### Requirement: Lista dos alunos do responsável
O backend SHALL listar para o responsável autenticado os alunos ativos vinculados a ele com acesso permitido, em ordem de nome, com identificador, nome e turma atual, e MUST recusar os outros perfis.

#### Scenario: Responsável com dois alunos
- **WHEN** o responsável com dois alunos com acesso permitido pede a lista
- **THEN** recebe os dois, em ordem de nome, com a turma da matrícula aberta ou sem turma quando não houver

#### Scenario: Aluno fora da regra de acesso
- **WHEN** o responsável tem um aluno inativo, um vínculo desfeito ou um aluno maior de idade sem autorização vigente
- **THEN** esses alunos não aparecem na lista

#### Scenario: Outro perfil
- **WHEN** a Psicopedagoga, o Professor ou o Aluno pede a lista
- **THEN** o backend responde "Acesso negado"

#### Scenario: Sem sessão
- **WHEN** a lista é pedida sem sessão
- **THEN** o backend responde que a sessão é necessária
