## MODIFIED Requirements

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
