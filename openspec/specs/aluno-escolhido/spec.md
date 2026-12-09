# aluno-escolhido Specification

## Purpose
Define como o responsável escolhe o aluno que está acompanhando, como a escolha aparece no topo das telas e por quanto tempo ela vale (T02 RN-14 e RN-20).

## Requirements
### Requirement: Escolha do aluno pelo responsável
O responsável com mais de um aluno SHALL escolher o aluno no Início, e a escolha MUST ser validada no servidor contra a lista de alunos dele.

#### Scenario: Escolher um aluno
- **WHEN** o responsável com dois alunos escolhe um deles no Início
- **THEN** o aluno fica marcado como escolhido e aparece no topo

#### Scenario: Aluno fora da lista
- **WHEN** a escolha chega com um aluno que não está na lista do responsável
- **THEN** a escolha é recusada e nada é gravado

#### Scenario: Responsável com um aluno só
- **WHEN** o responsável tem um aluno só
- **THEN** esse aluno é o escolhido, sem lista e sem "Trocar aluno"

#### Scenario: Outro perfil
- **WHEN** um usuário que não é responsável tenta escolher um aluno
- **THEN** a escolha é recusada
### Requirement: Aluno escolhido no topo
O aluno escolhido SHALL aparecer no topo de todas as telas do responsável, com "Trocar aluno" quando houver mais de um, levando ao Início (RN-14).

#### Scenario: Navegar com o aluno escolhido
- **WHEN** o responsável escolhe um aluno e navega pelas telas
- **THEN** o topo continua mostrando o mesmo aluno, com o nome e a turma

#### Scenario: Sem escolha
- **WHEN** o responsável com dois alunos ainda não escolheu
- **THEN** o topo mostra "Escolher aluno", que leva ao Início

#### Scenario: Falha ao listar os alunos
- **WHEN** a lista de alunos do responsável falha
- **THEN** o topo não mostra o aluno e o resto da casca continua funcionando
### Requirement: Validade da escolha
A escolha SHALL durar até o próximo login e MUST continuar quando a sessão expira por inatividade e o responsável entra de novo (RN-20).

#### Scenario: Sessão encerrada por inatividade
- **WHEN** a sessão do responsável expira e ele entra de novo pelo "Entrar" de "Sessão encerrada"
- **THEN** ele volta para a tela em que estava, com o mesmo aluno escolhido

#### Scenario: Próximo login
- **WHEN** o responsável entra sem vir de "Sessão encerrada"
- **THEN** a escolha anterior é descartada e ele escolhe de novo

#### Scenario: Sair
- **WHEN** o responsável escolhe Sair
- **THEN** a escolha é apagada

#### Scenario: Outro usuário no mesmo navegador
- **WHEN** outro usuário entra no navegador em que havia uma escolha
- **THEN** a escolha anterior é ignorada
### Requirement: Aluno escolhido para as telas
As telas que usam o aluno escolhido SHALL obtê-lo no servidor já validado, ou nada, quando não houver escolha ou o perfil não for responsável.

#### Scenario: Tela do aluno escolhido
- **WHEN** uma tela do responsável, como Perfil do aluno, pede o aluno escolhido
- **THEN** recebe o aluno validado, sem nova chamada ao backend no mesmo request
