# estados-sistema Specification

## Purpose
Define os estados do sistema da T26 (sessão encerrada, acesso negado, acesso desativado, não encontrado, sem conexão e erro inesperado) com textos únicos, com e sem login.

## Requirements
### Requirement: Textos únicos dos estados
Os 7 estados da T26 SHALL usar o título, a mensagem e as ações do PRD, definidos num lugar só e sem detalhe técnico (RN-01 e RN-11).

#### Scenario: Mensagens dos estados
- **WHEN** qualquer estado aparece
- **THEN** a mensagem é a do PRD: "Não encontramos o que você procurou.", "Você não tem acesso a esta tela.", "Este item não está mais disponível.", "Sua sessão foi encerrada. Entre de novo para continuar.", "Seu acesso foi desativado. Procure a psicopedagoga.", "Sem conexão com a internet. O que você digitou não foi perdido." ou "Algo deu errado. Tente de novo em alguns minutos."
### Requirement: Estado com e sem login
Com o usuário logado, o estado SHALL aparecer dentro do layout normal. Sem login, SHALL aparecer com a marca do sistema e o link "Entrar" (RN-08).

#### Scenario: Não encontrado com login
- **WHEN** um usuário logado abre um item que não existe
- **THEN** vê "Não encontrado" dentro do layout, com "Voltar ao Início"

#### Scenario: Não encontrado sem login
- **WHEN** um visitante sem login cai em "Não encontrado"
- **THEN** vê a marca do sistema e "Entrar" no lugar de "Voltar ao Início"

#### Scenario: Foco no título
- **WHEN** um estado aparece
- **THEN** o foco vai para o título do estado
### Requirement: Item indisponível
O sistema SHALL ter um estado "Item indisponível" com a ação "Voltar às notificações", para as notificações que apontam para item removido ou que o usuário não pode mais ver.

#### Scenario: Abrir o estado
- **WHEN** o usuário é levado a `/unavailable`
- **THEN** vê "Este item não está mais disponível." e a ação "Voltar às notificações"
### Requirement: Acesso desativado encerra a sessão
Ao mostrar "Acesso desativado", o sistema SHALL encerrar a sessão, e "Sair" MUST levar ao login (decisão 7.1.1).

#### Scenario: Usuário inativado com o sistema aberto
- **WHEN** a renovação ou a identidade responde que o acesso foi desativado
- **THEN** os cookies da sessão são apagados, a sessão é encerrada no backend e o estado mostra "Sair"
### Requirement: Sem conexão e erro inesperado ao abrir uma tela
Quando uma tela não carrega, o sistema SHALL mostrar "Sem conexão" se o aparelho estiver sem internet ou a falha for de rede, e "Erro inesperado" nos outros casos.

#### Scenario: Sem conexão
- **WHEN** a tela falha ao carregar com o aparelho sem internet
- **THEN** aparece "Sem conexão" com "Tentar de novo"

#### Scenario: Erro inesperado
- **WHEN** a tela falha por um erro que não depende do usuário
- **THEN** aparece "Erro inesperado" com "Tentar de novo" e "Voltar ao Início"

#### Scenario: Tentar de novo
- **WHEN** o usuário escolhe "Tentar de novo"
- **THEN** a tela é carregada de novo

#### Scenario: Erro na raiz
- **WHEN** a falha acontece fora do layout logado
- **THEN** o estado aparece com a fonte e o tema do sistema
