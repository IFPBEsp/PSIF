# gestao-credenciais Specification

## Purpose

Define as regras compartilhadas de credencial usadas no cadastro e na redefinição de senha: domínio de e-mail por perfil, senha provisória e redefinição por terceiro com retorno ao primeiro acesso.

## Requirements

### Requirement: Validação de domínio de e-mail por perfil

O sistema SHALL validar o domínio do e-mail conforme o perfil (`RG-02`): aluno usa `@academico.ifpb.edu.br`, professor e membro da equipe usam `@ifpb.edu.br`, e responsável usa qualquer domínio válido. A comparação SHALL ignorar maiúsculas, minúsculas e espaços nas extremidades.

#### Scenario: E-mail de aluno no domínio acadêmico

- **WHEN** um e-mail terminado em `@academico.ifpb.edu.br` é validado para o perfil Aluno
- **THEN** o sistema aceita o e-mail

#### Scenario: E-mail de aluno fora do domínio acadêmico

- **WHEN** um e-mail com outro domínio é validado para o perfil Aluno
- **THEN** o sistema recusa o e-mail indicando que ele deve terminar com `@academico.ifpb.edu.br`

#### Scenario: E-mail de professor ou equipe no domínio institucional

- **WHEN** um e-mail terminado em `@ifpb.edu.br` é validado para o perfil Professor ou Psicopedagoga
- **THEN** o sistema aceita o e-mail

#### Scenario: E-mail de professor ou equipe fora do domínio institucional

- **WHEN** um e-mail com outro domínio é validado para o perfil Professor ou Psicopedagoga
- **THEN** o sistema recusa o e-mail indicando que ele deve terminar com `@ifpb.edu.br`

#### Scenario: E-mail de responsável em qualquer domínio válido

- **WHEN** um e-mail válido de qualquer domínio é validado para o perfil Responsável
- **THEN** o sistema aceita o e-mail

#### Scenario: Domínio com maiúsculas e espaços

- **WHEN** um e-mail com o domínio correto escrito em maiúsculas ou com espaços nas extremidades é validado
- **THEN** o sistema normaliza o valor e aceita o e-mail

### Requirement: Senha provisória digitada ou gerada

O sistema SHALL aceitar uma senha provisória digitada pela Psicopedagoga ou gerar uma automaticamente quando ela não for informada. Nos dois casos a senha SHALL atender a `RG-03` e ser armazenada apenas como hash forte.

#### Scenario: Senha provisória digitada válida

- **WHEN** a Psicopedagoga informa uma senha provisória com pelo menos 8 caracteres, contendo letras e números
- **THEN** o sistema aceita a senha e a utiliza no cadastro ou na redefinição

#### Scenario: Senha provisória digitada inválida

- **WHEN** a senha provisória informada tem menos de 8 caracteres ou não combina letras e números
- **THEN** o sistema recusa a senha com a mensagem da regra `RG-03`, sem criar ou alterar a credencial

#### Scenario: Senha provisória gerada

- **WHEN** a Psicopedagoga não informa a senha provisória
- **THEN** o sistema gera uma senha aleatória que atende a `RG-03` e a utiliza no cadastro ou na redefinição

#### Scenario: Senha não é armazenada em claro

- **WHEN** uma senha provisória é aceita
- **THEN** o sistema grava apenas o hash forte e não mantém a senha em claro em banco, resposta posterior ou registro de log

### Requirement: Redefinição de senha por terceiro

O sistema SHALL permitir que uma Psicopedagoga autorizada redefina a senha de outro usuário, substituindo o hash, retornando a conta para `AWAITING_FIRST_ACCESS`, limpando a conclusão do primeiro acesso e revogando todas as sessões do alvo.

#### Scenario: Redefinição bem-sucedida

- **WHEN** uma Psicopedagoga autorizada redefine a senha de outro usuário
- **THEN** o sistema grava o novo hash, volta a conta do alvo para `AWAITING_FIRST_ACCESS`, limpa a data de conclusão do primeiro acesso e revoga todas as sessões do alvo

#### Scenario: Sessão antiga do alvo após a redefinição

- **WHEN** o alvo tinha uma sessão aberta e realiza uma nova ação depois da redefinição
- **THEN** o sistema encerra a sessão e responde como "Sessão encerrada"

#### Scenario: Redefinição de conta inativa

- **WHEN** a Psicopedagoga tenta redefinir a senha de uma conta inativa
- **THEN** o sistema recusa a operação e orienta a reativar a conta antes de redefinir a senha, preservando a situação inativa

#### Scenario: Alvo inexistente

- **WHEN** a Psicopedagoga tenta redefinir a senha de um usuário que não existe
- **THEN** o sistema responde `404` sem criar ou alterar credencial

### Requirement: Autorização da redefinição de senha

O sistema SHALL restringir a redefinição de senha por terceiro à Psicopedagoga com permissão para redefinir credenciais e SHALL aplicar `RG-32` quando o alvo também for Psicopedagoga, sem permitir que a própria pessoa redefina a própria senha por esse fluxo.

#### Scenario: Psicopedagoga redefine a senha de outro usuário

- **WHEN** uma Psicopedagoga com a permissão de redefinir credenciais redefine a senha de um Aluno, Professor, Responsável ou de outra Psicopedagoga
- **THEN** o sistema executa a redefinição conforme as regras de credencial

#### Scenario: Auto-redefinição pelo fluxo de terceiro

- **WHEN** uma Psicopedagoga tenta redefinir a própria senha pelo fluxo de terceiro
- **THEN** o sistema recusa a operação, pois a troca da própria senha exige a senha atual no `T04`

#### Scenario: Perfil sem permissão de redefinir credenciais

- **WHEN** um usuário sem a permissão de redefinir credenciais tenta redefinir a senha de outra pessoa
- **THEN** o sistema responde `403` "Acesso negado", sem alterar a credencial nem as sessões do alvo

#### Scenario: Única conta Psicopedagoga ativa

- **WHEN** existe apenas uma conta ativa com o perfil Psicopedagoga e é preciso redefinir a senha dela
- **THEN** o fluxo de terceiro não é usado pela própria pessoa e a redefinição segue a operação de implantação da primeira conta (`RG-27` e `RG-32`)

### Requirement: Exposição única e segura da senha provisória

O sistema SHALL devolver a senha provisória apenas na resposta da operação que a definiu, sem permitir nova leitura posterior e sem armazená-la em cache ou em qualquer resposta de consulta.

#### Scenario: Senha devolvida na resposta da operação

- **WHEN** a senha provisória é definida no cadastro ou na redefinição
- **THEN** a resposta da operação inclui a senha provisória uma única vez, com orientação de que ela não será exibida novamente

#### Scenario: Resposta não é armazenada em cache

- **WHEN** o sistema devolve a senha provisória
- **THEN** a resposta indica que o conteúdo não deve ser armazenado em cache

#### Scenario: Consultas posteriores não expõem a senha

- **WHEN** a identidade, a lista de usuários ou qualquer outra consulta é executada depois da operação
- **THEN** nenhuma resposta contém a senha provisória
