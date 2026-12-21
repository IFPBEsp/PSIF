# Spec Delta

## Purpose

Torna a redefinição de senha por terceiro (#44) segura contra as mudanças da equipe que chegam ao mesmo tempo, agora que a T23 cria a inativação e a edição das contas. A rota, o contrato e as mensagens existentes não mudam.

## ADDED Requirements

### Requirement: Redefinição de senha sem desfazer outras mudanças
A redefinição de senha de outra pessoa (rota da #44) SHALL travar as contas Ativas e o alvo na mesma ordem da inativação, e SHALL recusar com 422 quando quem pede não está mais Ativo. Ela MUST NOT desfazer uma inativação ou uma edição feitas ao mesmo tempo, e a equipe MUST manter pelo menos uma pessoa Ativa (RN-06).

#### Scenario: Inativar e redefinir a mesma pessoa ao mesmo tempo
- **WHEN** A inativa C enquanto B redefine a senha de C
- **THEN** C termina Inativa

#### Scenario: Editar e redefinir a mesma pessoa ao mesmo tempo
- **WHEN** A edita o nome de C enquanto redefine a senha de C em outra requisição
- **THEN** C fica com o nome novo e em "Aguardando primeiro acesso"

#### Scenario: Redefinições cruzadas
- **WHEN** só A e B estão Ativas e, ao mesmo tempo, A redefine a senha de B e B redefine a de A
- **THEN** só uma redefinição acontece, a outra recebe 422, e sobra uma pessoa Ativa

#### Scenario: Inativar enquanto a outra pessoa redefine
- **WHEN** só A e B estão Ativas e, ao mesmo tempo, A inativa B e B redefine a senha de A
- **THEN** só uma das duas acontece, e sobra uma pessoa Ativa
