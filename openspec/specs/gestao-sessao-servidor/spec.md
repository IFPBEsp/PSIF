# gestao-sessao-servidor Specification

## Purpose
Define o ciclo de vida das sessões no servidor, expiração por inatividade, renovação controlada de tokens, revogação seletiva de sessões e corte imediato de acesso inativo.

## Requirements

### Requirement: Persistência e expiração da sessão por inatividade
O sistema SHALL persistir cada sessão autenticada no servidor e encerrá-la automaticamente após 2 horas contínuas sem uso (`RG-28`), atualizando o instante da última atividade a cada requisição autenticada válida.

#### Scenario: Sessão permanece ativa com uso dentro da janela de 2 horas
- **WHEN** um usuário autenticado realiza uma requisição antes de completar 2 horas desde a última atividade registrada na sessão
- **THEN** o sistema aceita a requisição e atualiza o registro de última atividade da sessão

#### Scenario: Sessão expira após 2 horas sem uso
- **WHEN** um usuário realiza uma requisição ou tentativa de renovação após 2 horas ou mais sem atividade na sessão
- **THEN** o sistema invalida a sessão por inatividade e responde com erro de autenticação específico para o estado "Sessão encerrada"

### Requirement: Renovação de acesso com refresh token
O sistema SHALL permitir a emissão de novo token de acesso mediante refresh token válido vinculado a uma sessão ativa, aplicando rotação do refresh token a cada renovação.

#### Scenario: Renovação bem-sucedida dentro do prazo de inatividade
- **WHEN** um refresh token vigente é enviado para uma sessão ativa com menos de 2 horas de inatividade e usuário com acesso válido
- **THEN** o sistema gera um novo par de tokens, invalida o refresh token anterior por rotação e estende a última atividade da sessão

#### Scenario: Rejeição de refresh token já rotacionado, revogado ou de sessão expirada
- **WHEN** um refresh token antigo, desconhecido, de sessão revogada ou expirada por inatividade é enviado
- **THEN** o sistema recusa a renovação e responde com erro de sessão encerrada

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

### Requirement: Corte imediato de usuário inativo com diferenciação de estado
O sistema SHALL validar em toda requisição autenticada e renovação se o usuário continua com acesso ativo (`RG-05`), encerrando a sessão e retornando resposta própria para o estado "Acesso desativado" (`T26`) quando houver perda de acesso.

#### Scenario: Usuário inativado diretamente com sessão aberta
- **WHEN** um usuário passa para a situação inativa e realiza uma nova requisição ou tentativa de renovação usando uma sessão previamente aberta
- **THEN** o sistema revoga a sessão e responde com erro próprio indicando "Acesso desativado", distinto do erro de "Sessão encerrada"

#### Scenario: Responsável perde acesso por maioridade sem autorização ou inativação dos alunos
- **WHEN** um usuário com perfil Responsável possui sessão aberta e deixa de ter ao menos um aluno ativo vinculado menor de 18 anos ou com autorização de acesso vigente (`RG-17`)
- **THEN** na próxima requisição ou renovação o sistema revoga a sessão e responde com erro próprio indicando "Acesso desativado"
