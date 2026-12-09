# Spec Delta

## MODIFIED Requirements

### Requirement: Encerramento de sessão e revogação de outras sessões

O sistema SHALL permitir encerrar a sessão atual no logout e encerrar, por operação autenticada do próprio usuário, todas as demais sessões ativas, preservando a sessão corrente (`T04 RN-06`).

#### Scenario: Logout encerra a sessão corrente

- **WHEN** um usuário autenticado solicita o encerramento da sessão atual
- **THEN** o sistema revoga a sessão correspondente no servidor e futuras requisições ou renovações com essa sessão são rejeitadas como "Sessão encerrada"

#### Scenario: Encerramento das outras sessões preservando a atual

- **WHEN** um usuário autenticado solicita o encerramento das outras sessões pela operação autenticada
- **THEN** o sistema revoga todas as demais sessões ativas do usuário como encerradas, mantém apenas a sessão corrente válida e responde sem conteúdo

#### Scenario: Usuário sem outras sessões ativas

- **WHEN** um usuário autenticado solicita o encerramento das outras sessões e não possui nenhuma outra sessão ativa
- **THEN** o sistema responde sem conteúdo, sem erro, mantendo a sessão corrente válida

#### Scenario: Operação sem sessão válida

- **WHEN** uma requisição sem sessão válida solicita o encerramento das outras sessões
- **THEN** o sistema responde como não autenticado e não revoga nenhuma sessão
