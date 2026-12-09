## MODIFIED Requirements

### Requirement: Confirmação em andamento e com erro
Enquanto a ação confirmada roda, a confirmação SHALL mostrar o andamento e bloquear os botões. Se a ação falhar, a confirmação MUST continuar aberta e mostrar o motivo. Quando a falha for de conexão ou do sistema, a confirmação SHALL oferecer "Tentar de novo".

#### Scenario: Ação em andamento
- **WHEN** o usuário confirma e o servidor ainda não respondeu
- **THEN** o botão mostra o texto de andamento, como "Reativando…", e os dois botões ficam bloqueados

#### Scenario: Bloqueada por regra de negócio
- **WHEN** o servidor recusa a ação por uma regra de negócio
- **THEN** a confirmação continua aberta e mostra a mensagem do servidor

#### Scenario: Sem conexão ou erro inesperado
- **WHEN** a ação confirmada falha sem resposta do servidor
- **THEN** a confirmação continua aberta e mostra "Sem conexão com a internet. O que você digitou não foi perdido." ou "Algo deu errado. Tente de novo em alguns minutos.", conforme a conexão, com "Tentar de novo"

#### Scenario: Tentar de novo
- **WHEN** o usuário escolhe "Tentar de novo" na confirmação que falhou
- **THEN** a ação confirmada é executada de novo

#### Scenario: Abrir de novo depois da falha
- **WHEN** o usuário fecha a confirmação que mostrou a falha e a abre de novo
- **THEN** a confirmação abre sem o aviso anterior

#### Scenario: Sucesso
- **WHEN** a ação termina com sucesso
- **THEN** a confirmação fecha
