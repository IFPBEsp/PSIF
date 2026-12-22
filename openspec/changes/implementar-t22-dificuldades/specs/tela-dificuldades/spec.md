# Spec Delta

## Purpose

Define a tela T22 Dificuldades, em que a psicopedagoga mantém o catálogo de dificuldades usado no cadastro dos alunos.

## ADDED Requirements

### Requirement: Lista de dificuldades
A tela SHALL mostrar as dificuldades com nome, tipo, quantidade de alunos vinculados e situação, com 20 por página, o total e, no padrão, só as ativas. No celular, cada dificuldade MUST aparecer como cartão com os mesmos dados.

#### Scenario: Abrir a tela
- **WHEN** a psicopedagoga abre "Dificuldades"
- **THEN** vê as dificuldades ativas por nome de A a Z

#### Scenario: Nenhuma dificuldade cadastrada
- **WHEN** não há nenhuma dificuldade e nenhum filtro ativo
- **THEN** vê "Nenhuma dificuldade cadastrada." e a ação de cadastrar

#### Scenario: Filtros sem resultado
- **WHEN** os filtros não encontram nada
- **THEN** vê "Nenhuma dificuldade encontrada com estes filtros." e a opção de limpar os filtros

### Requirement: Busca e filtros no endereço
A busca, o tipo, a situação e a página SHALL ficar no endereço da tela. Os filtros ativos MUST ficar visíveis e poder ser removidos um a um ou de uma vez (RG-21).

#### Scenario: Voltar da edição
- **WHEN** a psicopedagoga filtra a lista, abre uma dificuldade e volta
- **THEN** os filtros continuam ativos

#### Scenario: Cadastro a partir de uma lista filtrada
- **WHEN** a lista está em Inativas ou com uma busca que não combina com a dificuldade nova, e a psicopedagoga cadastra uma dificuldade
- **THEN** a tela volta para a lista padrão, sem filtros, e a dificuldade nova aparece

#### Scenario: Trilha da edição
- **WHEN** a psicopedagoga abre a edição de uma dificuldade
- **THEN** a trilha é "Dificuldades › Editar", sem um passo de detalhe

#### Scenario: Valor inválido no endereço
- **WHEN** o endereço traz um tipo ou uma situação que não existe
- **THEN** a tela usa o valor padrão

#### Scenario: Retorno para fora da lista
- **WHEN** o link do formulário traz um retorno que não é a lista de dificuldades
- **THEN** a volta leva para a lista de dificuldades

### Requirement: Formulário de dificuldade
O formulário SHALL ter Nome, Tipo e "O que é" como obrigatórios e "Características" e "Mais informações" como opcionais, com os mesmos limites e mensagens da API. "O que é" MUST mostrar a contagem de caracteres.

#### Scenario: Cadastro válido
- **WHEN** a psicopedagoga preenche os campos obrigatórios e salva
- **THEN** volta para a lista padrão e vê o aviso "Dificuldade cadastrada"

#### Scenario: Edição válida
- **WHEN** a psicopedagoga altera uma dificuldade e salva
- **THEN** volta para a lista com os mesmos filtros e vê o aviso "Dificuldade atualizada."

#### Scenario: Nome repetido
- **WHEN** o nome já é de outra dificuldade
- **THEN** o erro aparece no campo "Nome" e o que foi digitado continua no formulário

#### Scenario: Falha ao salvar
- **WHEN** o salvamento falha por falta de conexão ou erro inesperado
- **THEN** o aviso aparece na própria tela e o que foi digitado continua nos campos (RG-29)

#### Scenario: Sair com alterações
- **WHEN** a psicopedagoga alterou um campo e tenta sair sem salvar
- **THEN** o sistema pede confirmação

### Requirement: Validação ao sair do campo
O formulário SHALL validar cada campo quando a pessoa sai dele e MUST NOT mostrar erro em campo que ela ainda não visitou.

#### Scenario: Abrir o formulário
- **WHEN** a psicopedagoga abre o cadastro
- **THEN** nenhum campo mostra erro

#### Scenario: Sair de um campo obrigatório vazio
- **WHEN** a psicopedagoga passa pelo nome sem preencher
- **THEN** só o campo "Nome" mostra o erro

#### Scenario: Fechar a lista de tipos sem escolher
- **WHEN** a psicopedagoga abre a lista de tipos e fecha sem escolher
- **THEN** o campo "Tipo" mostra o erro, que some quando ela escolhe uma opção

#### Scenario: Texto opcional acima do limite
- **WHEN** a psicopedagoga sai de "Características" ou de "Mais informações" com 2001 caracteres
- **THEN** o campo informa o limite de 2000 caracteres

### Requirement: Criação e edição visíveis
Ao abrir uma dificuldade, a tela SHALL mostrar quem criou e quando e, se houve alteração, "Editado em" com data em dd/mm/aaaa e autor (RG-15, RG-18).

#### Scenario: Dificuldade nunca editada
- **WHEN** a dificuldade não teve alteração
- **THEN** aparece só "Criado em", com a data e o autor

#### Scenario: Dificuldade editada
- **WHEN** a dificuldade foi alterada
- **THEN** aparece também "Editado em", com a data e o autor da última alteração

### Requirement: Inativar e reativar com confirmação
A tela SHALL pedir confirmação antes de inativar e de reativar, e mostrar o resultado depois.

#### Scenario: Inativar
- **WHEN** a psicopedagoga confirma a inativação
- **THEN** vê "Dificuldade inativada." e a lista é atualizada

#### Scenario: Reativar
- **WHEN** a psicopedagoga confirma a reativação
- **THEN** vê "Dificuldade reativada." e a lista é atualizada

### Requirement: Cadastro dentro de outra tela
O cadastro SHALL poder ser aberto em diálogo por outra tela, com os mesmos campos e regras, e devolver a dificuldade criada sem sair da tela de origem (RN-05).

#### Scenario: Salvar no diálogo
- **WHEN** a dificuldade é salva no diálogo
- **THEN** o diálogo fecha e a tela de origem recebe a dificuldade criada

#### Scenario: Fechar com alterações
- **WHEN** a pessoa tenta fechar o diálogo com campos preenchidos
- **THEN** o sistema pede confirmação

### Requirement: Acesso só da psicopedagoga
A tela SHALL abrir só para a psicopedagoga. Os outros perfis MUST ver "Acesso negado" (RG-13).

#### Scenario: Outro perfil
- **WHEN** um professor, um aluno ou um responsável abre a tela ou o formulário
- **THEN** vê "Acesso negado"
