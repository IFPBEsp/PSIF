## ADDED Requirements

### Requirement: Dados do perfil conforme quem abre
O sistema SHALL entregar, na resposta do backend, só os dados que o perfil do usuário pode ver (`RN-07`, `RN-08` e 7.1.1). Dados de saúde MUST NOT fazer parte do perfil.

#### Scenario: Psicopedagoga
- **WHEN** a psicopedagoga abre o perfil de um aluno
- **THEN** recebe os dados pessoais e escolares, as dificuldades com descrição, os responsáveis e os históricos de turmas e de responsáveis desvinculados

#### Scenario: Professor
- **WHEN** o professor abre o perfil de um aluno ativo da sua turma
- **THEN** recebe nome, foto, turma, dificuldades com descrição e situação, e a resposta não tem idade, data de nascimento, contatos, endereço nem responsáveis

#### Scenario: Aluno
- **WHEN** o aluno abre "Meu perfil"
- **THEN** recebe os próprios dados, inclusive o e-mail acadêmico, e os responsáveis com nome, parentesco e telefone, sem históricos

#### Scenario: Responsável
- **WHEN** o responsável abre o perfil de um aluno vinculado
- **THEN** recebe os dados do aluno e os responsáveis só com nome e parentesco, sem telefone, e-mail nem históricos

### Requirement: Acesso ao perfil
O sistema SHALL seguir a visibilidade de alunos e MUST mostrar a mesma tela "Não encontrado" para aluno inexistente e aluno que o usuário não pode ver, em qualquer perfil (`RN-05`, `RN-06`, `RG-13`).

#### Scenario: Aluno inativo
- **WHEN** a psicopedagoga abre o perfil de um aluno inativo
- **THEN** o perfil abre com o aviso "Aluno inativo"

#### Scenario: Aluno inativo para outro perfil
- **WHEN** o professor ou o responsável abre o perfil de um aluno inativo
- **THEN** aparece "Não encontrado"

#### Scenario: Aluno tenta abrir outro aluno
- **WHEN** o aluno abre o endereço do perfil de outro aluno
- **THEN** aparece "Não encontrado", e não "Acesso negado"

#### Scenario: Maior de idade sem autorização
- **WHEN** o responsável abre o perfil de um aluno de 18 anos ou mais sem autorização vigente
- **THEN** aparece "Não encontrado"

### Requirement: Cabeçalho em todas as abas
A tela SHALL mostrar em todas as abas foto, nome, idade, curso, série, turma, dificuldades e situação, sem a idade para o professor (`RN-02`).

#### Scenario: Aluno sem foto e sem dificuldade
- **WHEN** o aluno não tem foto nem dificuldade
- **THEN** o cabeçalho mostra as iniciais do nome e "Em avaliação"

#### Scenario: Várias dificuldades
- **WHEN** o aluno tem mais de uma dificuldade
- **THEN** o cabeçalho mostra o nome de todas, separados por vírgula

#### Scenario: Idade na véspera do aniversário
- **WHEN** falta um dia para o aniversário no horário de Brasília
- **THEN** a idade ainda é a anterior

### Requirement: Abas e ações entregues
A tela SHALL abrir em "Dados pessoais e escolares" e mostrar só as abas e ações permitidas ao perfil e já entregues (`RN-03`, `RN-04`). Uma aba nova MUST entrar sem alterar as existentes.

#### Scenario: Fase 1
- **WHEN** o aluno abre "Meu perfil"
- **THEN** vê só a aba "Dados pessoais e escolares", sem ações no cabeçalho

#### Scenario: Cadastro de aluno não entregue
- **WHEN** a psicopedagoga abre o perfil antes da entrega da `T07`
- **THEN** vê "Imprimir ficha" e não vê "Editar"

### Requirement: Perfil pelo menu
O menu SHALL mostrar "Meu perfil" para o aluno e "Perfil do aluno" para o responsável, com o aluno escolhido (`RN-16`).

#### Scenario: Responsável troca de aluno
- **WHEN** o responsável com dois alunos escolhe o outro em "Trocar aluno" e abre "Perfil do aluno"
- **THEN** aparece o perfil do outro aluno

#### Scenario: Responsável sem aluno escolhido
- **WHEN** o responsável com dois alunos abre "Perfil do aluno" sem ter escolhido
- **THEN** vai para a escolha do aluno

### Requirement: Estados da aba
A aba SHALL mostrar "Nenhum responsável cadastrado." para quem vê a seção de responsáveis e o aluno não tem nenhum, e os títulos e a forma da tela enquanto carrega (`RG-33`).

#### Scenario: Aluno sem responsável
- **WHEN** a psicopedagoga abre o perfil de um aluno sem responsável
- **THEN** a seção mostra "Nenhum responsável cadastrado."
