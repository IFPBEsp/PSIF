# confirmacao-acao Specification

## Purpose
Confirmação das ações que não podem ser desfeitas ou que afetam outras pessoas. Diz a ação e a consequência, protege o usuário na ação destrutiva e abre em diálogo no computador e em folha no celular (RG-23).

## Requirements
### Requirement: Confirmação diz ação e consequência
Ações que não podem ser desfeitas ou que afetam outras pessoas SHALL pedir confirmação com um título que diz a ação e um texto que diz a consequência, nunca "Tem certeza?".

#### Scenario: Inativar um registro
- **WHEN** o usuário aciona Inativar em um registro
- **THEN** aparece a confirmação com o título da ação, a consequência, o botão de confirmar e o de cancelar

### Requirement: Confirmação destrutiva protege o usuário
Na confirmação destrutiva, manter SHALL ser a ação principal e receber o foco ao abrir, e a ação destrutiva MUST aparecer em cor de perigo.

#### Scenario: Abrir confirmação destrutiva
- **WHEN** a confirmação destrutiva abre
- **THEN** o foco está no botão de manter e Enter não executa a ação destrutiva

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

### Requirement: Confirmação no celular e no teclado
A confirmação SHALL abrir em diálogo no computador e em folha no celular, prender o foco enquanto aberta e devolver o foco ao elemento que a abriu ao fechar.

#### Scenario: Celular
- **WHEN** a confirmação abre em tela estreita
- **THEN** aparece como folha presa à parte de baixo, com o título centralizado e os botões na largura toda

#### Scenario: Foco na folha
- **WHEN** a confirmação destrutiva abre em folha no celular
- **THEN** o foco vai para o botão de manter, dentro da folha

#### Scenario: Fechar com Esc
- **WHEN** o usuário aperta Esc sem ação em andamento
- **THEN** a confirmação fecha e o foco volta para o botão que a abriu

