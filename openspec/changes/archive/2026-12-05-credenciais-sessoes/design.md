# Design

## Context

Veja `proposal.md` para a motivação e os limites de escopo. O estado atual que condiciona o desenho:

- `PasswordPolicy` valida `RG-03` (mínimo de 8 caracteres, com letras e números), mas não gera senha.
- `User` possui `passwordHash`, `status` (`AWAITING_FIRST_ACCESS`, `ACTIVE`, `INACTIVE`) e `firstAccessCompletedAt`, com criação em `AWAITING_FIRST_ACCESS`; não há método para redefinir a senha.
- `SessionService` já expõe `revokeAllSessions` e `revokeOtherSessions`, e `RevocationReason` já possui `PASSWORD_CHANGED`.
- A change `autorizacao-visibilidade-alunos` entrega o catálogo com `CREDENTIALS_RESET` e o enforcement por permissão.
- O filtro de sessão trata rotas sob `/auth/` como fluxo de identidade e não as bloqueia por primeiro acesso pendente.
- Não há endpoints de criação de aluno, professor ou equipe; o serviço de credenciais nasce para ser consumido por `T07`, `T21` e `T23`.

## Goals / Non-Goals

**Goals:**

- Uma regra única de domínio de e-mail por perfil, reutilizável no cadastro e na edição.
- Senha provisória digitada ou gerada, sempre válida, exibida uma vez e nunca armazenada em claro.
- Redefinição por terceiro atômica: hash, situação, primeiro acesso e sessões mudam juntos.
- Endpoint de redefinição protegido por permissão e endpoint de revogação das outras sessões.

**Non-Goals:**

- Telas e endpoints de cadastro de `T07`, `T21` e `T23`.
- Troca da própria senha (`T04`), recuperação por e-mail, bloqueio por tentativas e termos.
- Definição do formato visual da senha provisória nas telas futuras.

## Decisions

### 1. Política de e-mail no domínio de usuários

`EmailDomainPolicy` fica no módulo `users`, recebe o perfil e o e-mail, normaliza com `trim` e compara o sufixo sem diferenciar maiúsculas de minúsculas. Aluno exige `@academico.ifpb.edu.br`; Professor e Psicopedagoga exigem `@ifpb.edu.br`; Responsável aceita qualquer e-mail válido. A política não verifica unicidade, que continua sendo responsabilidade do cadastro e do banco.

**Alternativa rejeitada:** validar o domínio dentro de cada DTO de tela. Repetiria a regra em `T07`, `T21` e `T23` e permitiria divergência.

### 2. Orquestração da credencial no módulo de usuários, com porta para sessões

`CredentialService` fica em `users/application` e depende de `UserRepository`, `PasswordEncoder` e de uma porta `SessionRevoker` declarada no próprio módulo. O módulo `auth` implementa a porta usando `SessionService`. Assim, o ciclo de vida da conta continua em `users`, e a revogação de sessões continua em `auth`, sem dependência circular entre os pacotes.

**Alternativa rejeitada:** colocar o serviço em `auth` e chamar repositórios de usuário. Misturaria o ciclo de vida da conta com autenticação e deixaria a regra de credencial longe do cadastro que a consome.

### 3. Senha provisória gerada com `SecureRandom`

Quando a senha não for informada, o serviço gera 12 caracteres com `SecureRandom`, garantindo ao menos uma letra e um dígito e excluindo caracteres ambíguos (`O`, `0`, `l`, `1`). A senha digitada passa por `PasswordPolicy`. Em ambos os casos o hash é gravado com o `PasswordEncoder` já configurado e a senha em claro existe apenas na resposta.

**Alternativa rejeitada:** sempre gerar a senha. O PRD permite que a Psicopedagoga digite a senha provisória, e remover essa opção mudaria o fluxo de `T07`, `T21` e `T23`.

### 4. Redefinição como operação de domínio explícita

`User.resetPassword(hash)` substitui o hash, define `AWAITING_FIRST_ACCESS` e limpa `firstAccessCompletedAt`. O serviço recusa alvo `INACTIVE`, porque a situação é uma só e a redefinição não pode reativar a conta sem a ação de reativação do `T23`. A operação é transacional e revoga todas as sessões do alvo com `PASSWORD_CHANGED`.

**Alternativa rejeitada:** permitir redefinir conta inativa mantendo `INACTIVE`. Criaria uma conta com senha nova que continua sem acesso e confundiria a leitura da situação.

### 5. Auto-redefinição recusada e `RG-32` preservado

O endpoint recusa quando o alvo é o próprio usuário da sessão. A troca da própria senha exige a senha atual e pertence ao `T04`. Quando o alvo é outra Psicopedagoga, a operação é permitida porque o autor também é Psicopedagoga, conforme `RG-32`. Se existir apenas uma Psicopedagoga ativa, não há outra pessoa com o perfil para executar o fluxo; a redefinição continua sendo feita pela operação de implantação da primeira conta (`RG-27`).

**Alternativa rejeitada:** permitir auto-redefinição pelo endpoint para cobrir a conta única. Contornaria a confirmação da senha atual e duplicaria o fluxo do `T04`.

### 6. Endpoint de redefinição com resposta de uso único

`POST /users/{id}/password-reset` recebe corpo opcional com a senha provisória e responde `200` com a senha provisória. A resposta usa `Cache-Control: no-store`. A permissão exigida é `CREDENTIALS_RESET`. Erros: `403` para perfil sem permissão, `404` para alvo inexistente, `422` para senha fora de `RG-03`, conta inativa ou auto-redefinição.

**Alternativa rejeitada:** `POST /users/{id}/credentials` com semântica genérica. O nome não deixa claro que a operação redefine a senha e volta a conta ao primeiro acesso.

### 7. Revogação das outras sessões exposta em `/auth/sessions/revoke-others`

`POST /auth/sessions/revoke-others` usa a sessão autenticada como sessão preservada e responde `204`, inclusive quando não há outras sessões. A rota fica sob `/auth/`, coerente com o ciclo de sessão, e continua disponível durante o primeiro acesso pendente, pois é uma ação de sessão e não uma operação de negócio.

**Alternativa rejeitada:** `DELETE /auth/sessions` com parâmetro de exceção. Seria menos explícito e misturaria a revogação em massa com a sessão corrente.

## Risks / Trade-offs

- **Senha provisória vazar em log, telemetria ou cache** → nenhum registro da senha em claro; resposta com `Cache-Control: no-store`; teste que confirma que a senha só aparece no corpo da operação.
- **Redefinição e uso concorrente da sessão do alvo** → operação transacional que grava o hash e revoga as sessões; teste de integração confirma que a próxima requisição do alvo recebe "Sessão encerrada".
- **Conta inativa ser reativada sem intenção** → recusa explícita de redefinição para `INACTIVE`, com teste de integração.
- **Dependência circular entre `users` e `auth`** → porta `SessionRevoker` no módulo de usuários e implementação no módulo de autenticação; teste de contexto Spring garante que os beans sobem.
- **Senha gerada previsível** → `SecureRandom`, tamanho mínimo de 12 e teste que gera várias senhas e valida variedade e regra `RG-03`.
- **Endpoint de redefinição virar atalho para trocar a própria senha** → recusa de auto-redefinição e teste de integração com o próprio usuário da sessão.

## Migration Plan

Não há alteração de schema. O backend deve ser implantado depois da change `autorizacao-visibilidade-alunos`, porque o endpoint depende da permissão `CREDENTIALS_RESET`. O client Orval é regenerado depois da publicação do `/v3/api-docs`. O rollback é a reversão do código; nenhum dado precisa ser migrado.

## Open Questions

Nenhuma pendente para iniciar a implementação.
