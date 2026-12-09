# autorizacao-permissoes Specification

## Purpose
Define o catálogo de permissões por perfil, a proteção de operações no backend e a adaptação da interface para exibir apenas o que cada perfil pode usar.

## Requirements

### Requirement: Catálogo de permissões por perfil
O sistema SHALL manter um catálogo estável de permissões derivado da matriz de permissões do produto, associando cada perfil às permissões das telas e ações que pode usar. Telas universais não exigem permissão, e contas aguardando primeiro acesso não recebem permissões.

#### Scenario: Permissões de um perfil ativo

- **WHEN** um usuário ativo de qualquer perfil consulta a própria identidade
- **THEN** o sistema devolve exatamente o conjunto de permissões que o catálogo associa ao perfil desse usuário, sem permissões de outros perfis

#### Scenario: Conta aguardando primeiro acesso

- **WHEN** um usuário com situação `AWAITING_FIRST_ACCESS` consulta a própria identidade
- **THEN** o sistema devolve a lista de permissões vazia, mantendo a situação da conta como indicador do primeiro acesso pendente

#### Scenario: Identificadores estáveis e sem duplicidade

- **WHEN** a identidade do mesmo usuário é consultada em requisições ou sessões diferentes
- **THEN** o sistema devolve os mesmos identificadores textuais de permissão, sem repetição e sem alterar o formato do contrato

### Requirement: Proteção de operações por permissão
O sistema SHALL exigir a permissão correspondente antes de executar uma operação de negócio, respondendo com erro padronizado de "Acesso negado" quando o perfil não a possuir, sem executar efeitos colaterais. A ausência de autenticação continua sendo tratada como não autenticado.

#### Scenario: Operação permitida ao perfil

- **WHEN** um usuário autenticado cujo perfil possui a permissão exigida solicita a operação
- **THEN** o sistema executa a operação e responde conforme o contrato do recurso

#### Scenario: Perfil sem a permissão da operação

- **WHEN** um usuário autenticado cujo perfil não possui a permissão exigida solicita a operação
- **THEN** o sistema responde `403` com o título "Acesso negado" e detalhe seguro, sem executar a operação nem alterar dados

#### Scenario: Requisição sem sessão válida

- **WHEN** uma requisição sem sessão válida tenta executar uma operação protegida por permissão
- **THEN** o sistema responde como não autenticado, sem confundir a falta de sessão com a falta de permissão

#### Scenario: Chamada direta contornando a interface

- **WHEN** um cliente chama diretamente uma operação protegida sem passar pela interface, usando um perfil sem a permissão exigida
- **THEN** o backend ainda recusa a operação com `403`, confirmando que a proteção não depende da interface

### Requirement: Adaptação da interface por permissão
A interface SHALL exibir apenas os itens de menu e ações do perfil do usuário para os quais ele possui permissão e cuja tela já foi entregue, e SHALL apresentar o estado "Acesso negado" do `T26` quando a tela não for usada pelo perfil, também na navegação sem recarregar a página, sem substituir a proteção do servidor.

#### Scenario: Menu filtrado pelo perfil

- **WHEN** um usuário autenticado carrega a casca da aplicação
- **THEN** a navegação mostra só os itens da seção 8 do índice do perfil dele, cuja permissão ele possui e cuja tela já foi entregue

#### Scenario: Tela não usada pelo perfil

- **WHEN** um usuário autenticado abre pelo endereço uma tela que o perfil dele não usa
- **THEN** a casca apresenta o estado "Acesso negado" com a mensagem "Você não tem acesso a esta tela." e a ação "Voltar ao Início", dentro do layout normal

#### Scenario: Navegação para tela não usada pelo perfil

- **WHEN** um usuário autenticado chega por um link, sem recarregar a página, a uma tela que o perfil dele não usa
- **THEN** a casca apresenta "Acesso negado" no lugar do conteúdo da tela

#### Scenario: Permissão removida entre requisições

- **WHEN** a interface ainda exibe uma ação porque a identidade foi carregada antes de uma mudança de permissão, e o backend passa a recusar a operação
- **THEN** a interface apresenta o estado de acesso negado ou a mensagem de erro correspondente, sem concluir a ação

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
