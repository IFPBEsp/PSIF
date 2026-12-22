# Spec Delta

## Purpose

Define o backend da tela T22 Dificuldades: listar, consultar, cadastrar, editar, inativar e reativar as dificuldades do catálogo usado no cadastro dos alunos.

## ADDED Requirements

### Requirement: Listagem de dificuldades
A listagem SHALL devolver os dados de cada dificuldade, a quantidade de alunos ativos vinculados, a situação e a auditoria, com padrão Ativos, 20 por página e ordem de nome de A a Z. O nome crescente MUST ser a única ordenação aceita.

#### Scenario: Listagem padrão
- **WHEN** a psicopedagoga lista as dificuldades sem parâmetros
- **THEN** aparecem só as ativas, por nome de A a Z, com 20 por página e o total

#### Scenario: Busca por nome
- **WHEN** a busca é "dislexia"
- **THEN** aparecem as dificuldades com esse texto no nome, ignorando maiúsculas e acentos

#### Scenario: Filtro por tipo e situação
- **WHEN** a listagem recebe um tipo e uma situação
- **THEN** aparecem só as dificuldades daquele tipo e daquela situação

#### Scenario: Parâmetro inválido
- **WHEN** o tipo, a situação ou a ordenação não é um dos valores aceitos
- **THEN** a resposta é 400 e indica o campo

### Requirement: Quantidade de alunos vinculados
A quantidade de alunos vinculados SHALL contar somente os alunos ativos (RN-09).

#### Scenario: Aluno inativo vinculado
- **WHEN** a dificuldade tem um aluno ativo e um aluno inativo
- **THEN** a quantidade é 1

### Requirement: Dificuldades para novos vínculos
O sistema SHALL oferecer a lista das dificuldades ativas, por nome de A a Z, para escolha em novos vínculos. Dificuldade inativa MUST ficar fora dessa lista (RN-03).

#### Scenario: Dificuldade inativa
- **WHEN** uma dificuldade é inativada
- **THEN** ela deixa de aparecer na lista para novos vínculos

#### Scenario: Dificuldade recém-cadastrada
- **WHEN** uma dificuldade é cadastrada
- **THEN** ela passa a aparecer na lista para novos vínculos (RN-04)

### Requirement: Consulta de uma dificuldade
O sistema SHALL devolver uma dificuldade pelo identificador, com os mesmos dados da listagem.

#### Scenario: Dificuldade existente
- **WHEN** a psicopedagoga consulta uma dificuldade que existe
- **THEN** a resposta traz os dados, a quantidade de alunos, a situação e a auditoria

#### Scenario: Dificuldade inexistente
- **WHEN** o identificador não corresponde a nenhuma dificuldade
- **THEN** a resposta é 404

### Requirement: Cadastro de dificuldade
O sistema SHALL cadastrar a dificuldade como Ativo com nome (obrigatório, até 150 caracteres), tipo (obrigatório: Deficiência, Transtorno, Dificuldade de aprendizagem ou Outro) e "O que é" (obrigatório, até 300 caracteres). O nome MUST ser único ao ignorar maiúsculas, minúsculas e acentos (RN-02, RN-09).

#### Scenario: Cadastro válido
- **WHEN** a psicopedagoga salva nome, tipo e "O que é" válidos
- **THEN** a resposta é 201, a dificuldade fica como Ativo e a auditoria registra quem criou

#### Scenario: Campo obrigatório vazio
- **WHEN** o nome, o tipo ou "O que é" está vazio, ou só com espaços
- **THEN** a resposta é 400 e indica o campo com "Preencha o campo {campo} para salvar a dificuldade."

#### Scenario: "O que é" acima do limite
- **WHEN** "O que é" tem 301 caracteres
- **THEN** a resposta é 400 e indica o campo com o limite

#### Scenario: Nome repetido
- **WHEN** já existe "Dislexia" e se salva outra com o nome "disléxia"
- **THEN** a resposta é 409 e indica o nome com "Já existe uma dificuldade com este nome. Use outro nome e salve de novo."

### Requirement: Textos opcionais
"Características" e "Mais informações" SHALL ser opcionais e aceitar até 2000 caracteres cada, no cadastro e na edição.

#### Scenario: Textos vazios
- **WHEN** os dois campos estão vazios, ou só com espaços
- **THEN** a dificuldade é salva sem esses textos

#### Scenario: Texto no limite
- **WHEN** um dos campos tem 2000 caracteres
- **THEN** a dificuldade é salva

#### Scenario: Texto acima do limite
- **WHEN** um dos campos tem 2001 caracteres
- **THEN** a resposta é 400 e indica o campo com "O campo {campo} pode ter até 2000 caracteres. Reduza o texto e salve de novo."

### Requirement: Edição de dificuldade
O sistema SHALL permitir editar os dados com as mesmas validações do cadastro, sem alterar a situação.

#### Scenario: Edição válida
- **WHEN** a psicopedagoga altera os dados de uma dificuldade
- **THEN** a resposta é 200 com os dados novos, e a auditoria registra quem editou e quando

#### Scenario: Manter o próprio nome
- **WHEN** a edição mantém o nome da própria dificuldade
- **THEN** não há conflito

#### Scenario: Nome de outra dificuldade
- **WHEN** o nome informado já é de outra dificuldade
- **THEN** a resposta é 409 e indica o nome

### Requirement: Inativação e reativação
O sistema SHALL inativar e reativar a dificuldade. Repetir a operação MUST NOT mudar nada. A inativação MUST manter os vínculos com os alunos que já têm a dificuldade (RN-03).

#### Scenario: Inativar
- **WHEN** a psicopedagoga inativa uma dificuldade ativa
- **THEN** ela passa a Inativo e continua nos alunos que já a têm

#### Scenario: Reativar
- **WHEN** a psicopedagoga reativa uma dificuldade inativa
- **THEN** ela volta a Ativo e aparece para novos vínculos

#### Scenario: Repetir a operação
- **WHEN** a psicopedagoga inativa uma dificuldade que já está inativa
- **THEN** a resposta é 200 e a auditoria não muda

### Requirement: Dificuldade nunca é excluída
O sistema MUST NOT oferecer operação que exclua dificuldade (RN-06).

#### Scenario: Tentativa de exclusão
- **WHEN** o cliente envia DELETE para uma dificuldade
- **THEN** a resposta é 405 e a dificuldade continua existindo

### Requirement: Permissões de dificuldades
Só a psicopedagoga SHALL usar as operações de dificuldades. Os outros perfis MUST receber acesso negado em todas elas (RG-13).

#### Scenario: Professor, aluno e responsável
- **WHEN** um professor, um aluno ou um responsável tenta listar, listar as ativas, consultar, cadastrar, editar, inativar ou reativar
- **THEN** a resposta é 403 e nenhuma dificuldade muda

#### Scenario: Sem sessão
- **WHEN** uma requisição sem sessão usa uma operação de dificuldades
- **THEN** a resposta é 401
