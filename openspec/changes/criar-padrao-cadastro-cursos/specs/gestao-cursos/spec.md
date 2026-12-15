# Spec Delta

## Purpose

Define o backend completo da tela T20 Cursos: listar, consultar, cadastrar, editar, inativar e reativar cursos, com as regras que dependem das turmas, para que as turmas sejam criadas sempre com cursos válidos.

## ADDED Requirements

### Requirement: Listagem de cursos
A listagem SHALL devolver, de cada curso, id, sigla, nome, número de séries, situação e os dados de auditoria, com padrão Ativos, ordenada pela sigla de A a Z e com busca por sigla ou nome. A sigla crescente MUST ser a única ordenação aceita (RN-09).

#### Scenario: Listagem padrão
- **WHEN** a psicopedagoga lista os cursos sem parâmetros
- **THEN** aparecem só os cursos ativos, pela sigla de A a Z, com 20 por página e o total

#### Scenario: Busca por sigla ou nome
- **WHEN** a busca é "inf"
- **THEN** aparecem os cursos com "inf" na sigla ou no nome, ignorando maiúsculas e acentos

#### Scenario: Busca sem acento
- **WHEN** a busca é "tecnico"
- **THEN** o curso "Técnico em Informática" aparece

#### Scenario: Inativos sem nenhum curso inativo
- **WHEN** `status` é `INATIVOS` e não há curso inativo
- **THEN** a resposta traz `content` vazio e `totalElements` 0

#### Scenario: Outra ordenação
- **WHEN** `sort` pede ordenar pelo nome ou pela sigla decrescente
- **THEN** a resposta é 400 e indica o campo `sort`

### Requirement: Consulta de um curso
O sistema SHALL devolver um curso pelo identificador, com os mesmos dados da listagem.

#### Scenario: Curso existente
- **WHEN** a psicopedagoga consulta um curso que existe
- **THEN** a resposta traz sigla, nome, número de séries, situação e auditoria

#### Scenario: Curso inexistente
- **WHEN** o identificador não corresponde a nenhum curso
- **THEN** a resposta é 404

### Requirement: Cadastro de curso
O sistema SHALL cadastrar o curso como Ativo com sigla (obrigatória, até 10 caracteres, única sem diferenciar maiúsculas e minúsculas), nome (obrigatório, único sem diferenciar maiúsculas, minúsculas e acentos) e número de séries de 1 a 4 (RN-02, RN-10).

#### Scenario: Cadastro válido
- **WHEN** a psicopedagoga salva sigla, nome e número de séries válidos
- **THEN** o curso é criado como Ativo, a resposta é 201 com o curso e a auditoria de criação

#### Scenario: Campo obrigatório vazio
- **WHEN** a sigla ou o nome está vazio, ou só com espaços
- **THEN** a resposta é 400 e `fields` indica o campo com "Preencha o campo {campo} para salvar o curso."

#### Scenario: Sigla com mais de 10 caracteres
- **WHEN** a sigla tem 11 caracteres
- **THEN** a resposta é 400, `fields` indica `code` com "A sigla pode ter até 10 caracteres. Reduza a sigla e salve de novo."

#### Scenario: Número de séries fora do limite
- **WHEN** o número de séries é 0 ou 5
- **THEN** a resposta é 400, `fields` indica `seriesCount` com "O número de séries deve ser de 1 a 4. Corrija e salve de novo."

#### Scenario: Sigla repetida
- **WHEN** já existe o curso "TIN" e se salva outro com a sigla "tin"
- **THEN** a resposta é 409, `fields` indica `code` com "Já existe um curso com esta sigla. Use outra sigla e salve de novo."

#### Scenario: Nome repetido
- **WHEN** já existe o curso "Informática" e se salva outro com o nome "INFORMATICA"
- **THEN** a resposta é 409 e `fields` indica `name` com a mensagem de nome repetido

### Requirement: Edição de curso
O sistema SHALL permitir editar sigla, nome e número de séries com as mesmas validações do cadastro, sem alterar a situação. O número de séries MUST NOT ficar menor que a maior série de uma turma ativa do curso (RN-04).

#### Scenario: Edição válida
- **WHEN** a psicopedagoga altera o nome de um curso
- **THEN** a resposta é 200 com o curso atualizado e a auditoria de edição

#### Scenario: Sigla de outro curso
- **WHEN** a sigla informada já é de outro curso
- **THEN** a resposta é 409 e `fields` indica `code`

#### Scenario: Manter a própria sigla
- **WHEN** a edição mantém a sigla e o nome do próprio curso
- **THEN** não há conflito

#### Scenario: Reduzir abaixo da maior série ativa
- **WHEN** o curso tem turma ativa na 3ª série e o número de séries cai para 2
- **THEN** a resposta é 422, `fields` indica `seriesCount` com "Este curso tem turma ativa na 3ª série. Informe pelo menos 3 séries ou inative a turma antes."

#### Scenario: Reduzir até a maior série ativa
- **WHEN** o curso tem turmas ativas só até a 2ª série e o número de séries cai para 2
- **THEN** a edição é salva

#### Scenario: Turma inativa não trava a redução
- **WHEN** a única turma na 3ª série do curso está inativa e o número de séries cai para 2
- **THEN** a edição é salva

#### Scenario: Curso inexistente
- **WHEN** o identificador não corresponde a nenhum curso
- **THEN** a resposta é 404

### Requirement: Inativação de curso
O sistema SHALL inativar o curso só se ele não tiver turmas ativas (RN-03). Curso inativo MUST ficar fora da listagem padrão e, com isso, fora das opções de novas turmas (RN-05).

#### Scenario: Curso sem turmas ativas
- **WHEN** a psicopedagoga inativa um curso que não tem turma ativa
- **THEN** a resposta é 200 e o curso passa a Inativo

#### Scenario: Curso só com turmas inativas
- **WHEN** todas as turmas do curso estão inativas
- **THEN** o curso pode ser inativado

#### Scenario: Curso com turmas ativas
- **WHEN** o curso tem turma ativa
- **THEN** a resposta é 422, sem `fields`, com "Este curso tem turmas ativas. Inative as turmas antes de inativar o curso." em `detail`, e o curso continua Ativo

#### Scenario: Curso inativo fora das novas turmas
- **WHEN** a listagem padrão de cursos é consultada depois da inativação
- **THEN** o curso inativado não aparece

### Requirement: Reativação de curso
O sistema SHALL reativar um curso Inativo, que volta a Ativo e a aparecer para novas turmas.

#### Scenario: Reativar
- **WHEN** a psicopedagoga reativa um curso inativo
- **THEN** a resposta é 200, o curso passa a Ativo e aparece na listagem padrão

### Requirement: Curso nunca é excluído
O sistema MUST NOT oferecer operação que exclua curso (RN-06).

#### Scenario: Tentativa de exclusão
- **WHEN** o cliente envia DELETE para um curso
- **THEN** a resposta é 405 e o curso continua existindo, com o histórico

### Requirement: Permissões de cursos
Só a psicopedagoga SHALL listar, consultar, cadastrar, editar, inativar e reativar cursos. Os outros perfis MUST receber acesso negado (RG-13).

#### Scenario: Psicopedagoga
- **WHEN** a psicopedagoga autenticada usa qualquer operação de cursos
- **THEN** a operação é permitida

#### Scenario: Professor, aluno e responsável
- **WHEN** um professor, um aluno ou um responsável usa qualquer operação de cursos
- **THEN** a resposta é 403

#### Scenario: Sem sessão
- **WHEN** uma requisição sem sessão usa qualquer operação de cursos
- **THEN** a resposta é 401

#### Scenario: Autor da criação e da edição
- **WHEN** a psicopedagoga cadastra ou edita um curso
- **THEN** a auditoria registra o id e o nome dela
