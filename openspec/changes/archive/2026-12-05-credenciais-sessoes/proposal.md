# Proposal

## Why

As telas `T07`, `T21` e `T23` precisam criar contas e redefinir senhas com as mesmas regras, mas hoje só existe a política de senha. Não há validação de domínio por perfil (`RG-02`), geração e exibição única de senha provisória (`RG-03`), redefinição por terceiro com retorno para "Aguardando primeiro acesso" nem revogação das sessões do alvo. O encerramento das outras sessões (`T04 RN-06`) também existe apenas como operação interna, sem endpoint.

## What Changes

- Implementar a validação de domínio do e-mail por perfil (`RG-02`): aluno em `@academico.ifpb.edu.br`, professor e equipe em `@ifpb.edu.br`, responsável em qualquer domínio válido.
- Implementar o serviço compartilhado de senha provisória (`RG-03`), aceitando senha digitada ou gerada, sempre válida, exibida uma única vez e armazenada apenas como hash forte.
- Implementar a redefinição de senha por terceiro: a Psicopedagoga redefine a senha de outro usuário, a conta volta para `AWAITING_FIRST_ACCESS`, o primeiro acesso é zerado e todas as sessões do alvo são revogadas.
- Aplicar `RG-32` na redefinição de outra conta Psicopedagoga e recusar a auto-redefinição por esse fluxo, que pertence ao `T04`.
- Expor `POST /users/{id}/password-reset`, protegido pela permissão `CREDENTIALS_RESET`, devolvendo a senha provisória uma única vez e sem cache.
- Expor `POST /auth/sessions/revoke-others` para encerrar todas as demais sessões do próprio usuário, preservando a sessão corrente, com resposta `204`.

### Fora de escopo (não objetivos)

- Telas `T07`, `T21` e `T23` e seus endpoints de criação ou edição de contas.
- Troca da própria senha (`T04`), que exige a senha atual e tem fluxo próprio.
- Telas de login, primeiro acesso, bloqueio por tentativas (`RG-04`) e aceite de termos (`RG-06`).
- Recuperação de senha por e-mail (fase 5) e restrição de campos por perfil (`RG-11`).

## Capabilities

### New Capabilities

- `gestao-credenciais`: validação de domínio de e-mail por perfil, senha provisória digitada ou gerada, redefinição de senha por terceiro e revogação das sessões do alvo.

### Modified Capabilities

- `gestao-sessao-servidor`: o encerramento das outras sessões deixa de ser apenas uma operação de domínio e passa a ser oferecido por endpoint autenticado do próprio usuário.

## Impact

- **Backend**: política de domínio no módulo de usuários; serviço de credenciais e geração de senha; método de domínio para redefinir a senha; endpoint de redefinição com autorização; endpoint de revogação das outras sessões; testes unitários e de integração.
- **Contratos**: atualização do `/v3/api-docs` e regeneração do client Orval.
- **Dependência**: consome a permissão `CREDENTIALS_RESET` e o catálogo entregues pela change `autorizacao-visibilidade-alunos`.
