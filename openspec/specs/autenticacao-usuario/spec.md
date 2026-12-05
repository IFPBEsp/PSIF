# autenticacao-usuario Specification

## Purpose
Define o comportamento de autenticação de usuários, sessão inicial da primeira conta Psicopedagoga (`RG-27`), consulta de identidade atual e login restrito de desenvolvimento no backend.

## Requirements

### Requirement: Autenticação por e-mail e senha
O sistema SHALL autenticar usuários cadastrados mediante e-mail e senha verificados contra hash criptográfico forte armazenado no servidor, emitindo sessão apenas quando as credenciais forem válidas e a conta possuir acesso permitido.

#### Scenario: Login válido com conta ativa
- **WHEN** um usuário com situação ativa e acesso permitido informa e-mail e senha corretos
- **THEN** o sistema autentica o usuário, cria uma sessão ativa no servidor e retorna os tokens da sessão

#### Scenario: Falha uniforme para e-mail inexistente, senha incorreta ou conta sem acesso
- **WHEN** uma tentativa de login informa e-mail inexistente, senha incorreta, conta inativa ou conta de responsável sem aluno ativo com acesso permitido
- **THEN** o sistema rejeita a autenticação com a mesma resposta de erro genérica, sem revelar se o e-mail existe ou o motivo específico da recusa

### Requirement: Sessão restrita para primeiro acesso pendente
O sistema SHALL permitir que usuários em situação de primeiro acesso pendente (`AWAITING_FIRST_ACCESS`) se autentiquem para identificação do estado da conta, bloqueando operações de negócio até a conclusão do primeiro acesso.

#### Scenario: Login com conta aguardando primeiro acesso
- **WHEN** um usuário com situação `AWAITING_FIRST_ACCESS` informa e-mail e senha corretos
- **THEN** o sistema cria a sessão marcada com essa situação e a consulta de identidade atual informa que o primeiro acesso está pendente

#### Scenario: Bloqueio de rota de negócio durante primeiro acesso pendente
- **WHEN** um usuário autenticado com situação `AWAITING_FIRST_ACCESS` tenta acessar um recurso de negócio fora dos fluxos de identidade e saída
- **THEN** o sistema recusa a operação indicando que a conta ainda não concluiu o primeiro acesso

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

### Requirement: Login de desenvolvimento restrito ao ambiente dev
O sistema SHALL disponibilizar autenticação simplificada para contas do seed exclusivamente quando executado no ambiente `dev`, reutilizando o mesmo ciclo de sessão do login real.

#### Scenario: Autenticação de conta do seed em dev
- **WHEN** o sistema está em execução no ambiente `dev` e recebe solicitação de login de desenvolvimento para uma conta válida do seed
- **THEN** o sistema emite uma sessão real no servidor e retorna os tokens correspondentes ao usuário selecionado

#### Scenario: Inexistência fora do ambiente dev
- **WHEN** o sistema está em execução fora do ambiente `dev` (como em produção ou em testes sem perfil `dev`)
- **THEN** as rotas de login de desenvolvimento não são registradas e não podem ser invocadas

### Requirement: Criação única da primeira conta Psicopedagoga na implantação
O sistema SHALL criar uma única vez a conta inicial com perfil Psicopedagoga na inicialização a partir de variáveis de ambiente quando ainda não existir nenhuma conta com esse perfil no banco de dados.

#### Scenario: Criação bem-sucedida em instalação limpa
- **WHEN** o sistema inicia sem nenhuma conta com perfil Psicopedagoga cadastrada e as variáveis de ambiente de implantação estão preenchidas com senha válida segundo `RG-03`
- **THEN** o sistema cria a conta inicial com perfil Psicopedagoga na situação `AWAITING_FIRST_ACCESS` utilizando hash forte para a senha

#### Scenario: Execução repetida após conta já existir
- **WHEN** o sistema reinicia já existindo ao menos uma conta com perfil Psicopedagoga no banco de dados
- **THEN** o sistema não cria nova conta e não altera a conta existente

#### Scenario: Variáveis ausentes em ambiente já populado
- **WHEN** o sistema inicia no ambiente `dev` onde o seed já cadastrou contas com perfil Psicopedagoga e as variáveis de bootstrap não estão definidas
- **THEN** o sistema inicia normalmente sem erro nem criação duplicada
