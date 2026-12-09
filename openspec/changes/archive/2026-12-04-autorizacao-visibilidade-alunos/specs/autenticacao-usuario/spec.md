# Spec Delta

## MODIFIED Requirements

### Requirement: Consulta de identidade do usuário autenticado

O sistema SHALL expor a identidade do usuário da sessão atual contendo identificador, nome, e-mail, perfil, cargo quando aplicável, situação da conta e as permissões concedidas ao perfil no catálogo de autorização.

#### Scenario: Consulta bem-sucedida com sessão válida

- **WHEN** um cliente autenticado com sessão ativa solicita sua identidade atual
- **THEN** o sistema retorna os dados do usuário autenticado compatíveis com o perfil e a situação da conta, incluindo as permissões do perfil

#### Scenario: Conta aguardando primeiro acesso

- **WHEN** um cliente autenticado com situação `AWAITING_FIRST_ACCESS` solicita sua identidade atual
- **THEN** o sistema retorna os dados da conta com a lista de permissões vazia, mantendo a situação que indica o primeiro acesso pendente

#### Scenario: Permissões no formato estável do contrato

- **WHEN** um cliente autenticado consulta a identidade atual
- **THEN** o sistema retorna o campo de permissões como lista de identificadores textuais, sem duplicidade, com os mesmos valores entre consultas enquanto o perfil e o catálogo não mudarem

#### Scenario: Consulta sem sessão válida

- **WHEN** um cliente sem credenciais ou com sessão inválida solicita sua identidade atual
- **THEN** o sistema rejeita a requisição com resposta de não autenticado adequada ao motivo do encerramento ou desativação
