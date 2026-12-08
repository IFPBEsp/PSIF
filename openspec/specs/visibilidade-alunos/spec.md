# visibilidade-alunos Specification

## Purpose
Define quais alunos cada perfil pode listar e abrir, incluindo o acesso do responsável a aluno maior de idade, e garante que item inexistente e item sem acesso tenham a mesma resposta.

## Requirements

### Requirement: Escopo de listagem de alunos por perfil
O sistema SHALL limitar a listagem de alunos ao escopo do perfil: a Psicopedagoga vê todos os alunos, ativos e inativos (`RG-07`); o Professor vê apenas alunos ativos das turmas em que possui vínculo ativo (`RG-08`); o Aluno vê apenas o próprio cadastro e o Responsável vê apenas os alunos vinculados com acesso permitido (`RG-09` e `RG-17`).

#### Scenario: Psicopedagoga lista ativos e inativos

- **WHEN** uma Psicopedagoga lista alunos
- **THEN** o resultado inclui alunos ativos e inativos, sem restrição por turma ou vínculo

#### Scenario: Professor lista apenas alunos ativos das suas turmas

- **WHEN** um Professor lista alunos
- **THEN** o resultado inclui apenas alunos ativos matriculados em turmas nas quais ele possui vínculo ativo, sem incluir alunos de outras turmas

#### Scenario: Professor que perdeu a turma

- **WHEN** o vínculo de um Professor com uma turma é encerrado e ele volta a listar alunos
- **THEN** os alunos dessa turma deixam de aparecer no resultado, mesmo que o professor já os tenha visto antes

#### Scenario: Aluno lista apenas a si mesmo

- **WHEN** um Aluno lista alunos
- **THEN** o resultado contém apenas o próprio cadastro

#### Scenario: Responsável lista apenas alunos com acesso

- **WHEN** um Responsável lista alunos
- **THEN** o resultado contém apenas alunos ativos vinculados a ele que sejam menores de 18 anos ou possuam autorização de acesso vigente

#### Scenario: Responsável sem autorização para aluno maior de idade

- **WHEN** um Responsável vinculado a um aluno de 18 anos ou mais sem autorização vigente lista alunos
- **THEN** esse aluno não aparece no resultado

#### Scenario: Lista vazia no escopo do perfil

- **WHEN** um perfil não possui nenhum aluno dentro do seu escopo
- **THEN** o sistema responde com lista vazia e total zero, sem erro de acesso

### Requirement: Verificação de acesso a um aluno
O sistema SHALL verificar, antes de abrir ou alterar dados de um aluno, se ele está no escopo do perfil, aplicando as mesmas regras da listagem.

#### Scenario: Acesso permitido ao aluno do escopo

- **WHEN** um usuário autenticado solicita um aluno que está dentro do escopo do seu perfil
- **THEN** o sistema permite a operação conforme o contrato do recurso

#### Scenario: Aluno fora do escopo do professor

- **WHEN** um Professor solicita um aluno de turma em que não possui vínculo ativo
- **THEN** o sistema trata o aluno como não encontrado, sem devolver os dados

#### Scenario: Aluno tentando abrir outro aluno

- **WHEN** um Aluno solicita o cadastro de outro aluno
- **THEN** o sistema trata o cadastro como não encontrado, sem devolver os dados

#### Scenario: Responsável perde a autorização de maioridade

- **WHEN** a autorização de acesso de um Responsável para um aluno de 18 anos ou mais é revogada e ele solicita esse aluno
- **THEN** o sistema trata o aluno como não encontrado, sem devolver os dados

### Requirement: Resposta indistinguível para aluno inexistente e sem acesso
O sistema SHALL responder a aluno inexistente e a aluno fora da visibilidade com a mesma resposta `404`, com o mesmo tipo, título e detalhe, sem revelar que o registro existe (`RG-13`).

#### Scenario: Mesma resposta para inexistente e fora de visibilidade

- **WHEN** um usuário solicita um identificador de aluno inexistente e, em outra requisição, um aluno existente fora do seu escopo
- **THEN** o sistema responde às duas requisições com `404`, mesmo tipo, mesmo título e mesmo detalhe, diferenciando apenas o endereço solicitado

#### Scenario: Item fora de visibilidade não aparece em listagens

- **WHEN** um aluno está fora do escopo do perfil
- **THEN** ele não aparece na listagem nem no total de resultados, mesmo que exista no banco de dados
