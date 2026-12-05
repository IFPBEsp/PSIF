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
A interface SHALL exibir apenas os itens de menu e ações para os quais o usuário possui permissão e SHALL apresentar o estado "Acesso negado" do `T26` quando a tela não for usada pelo perfil, sem substituir a proteção do servidor.

#### Scenario: Menu filtrado pelo perfil

- **WHEN** um usuário autenticado carrega a casca da aplicação
- **THEN** a navegação mostra os itens universais e apenas os itens cuja permissão o perfil possui

#### Scenario: Tela não usada pelo perfil

- **WHEN** um usuário autenticado abre pelo endereço uma tela que o perfil dele não usa
- **THEN** a casca apresenta o estado "Acesso negado" com a mensagem "Você não tem acesso a esta tela." e a ação "Voltar ao Início", dentro do layout normal

#### Scenario: Permissão removida entre requisições

- **WHEN** a interface ainda exibe uma ação porque a identidade foi carregada antes de uma mudança de permissão, e o backend passa a recusar a operação
- **THEN** a interface apresenta o estado de acesso negado ou a mensagem de erro correspondente, sem concluir a ação
