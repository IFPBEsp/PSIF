# Tasks

## 1. Política de domínio de e-mail (`RG-02`)

- [x] 1.1 Implementar a política de domínio por perfil no módulo de usuários, normalizando o e-mail e comparando o sufixo sem diferenciar maiúsculas de minúsculas, com testes unitários para Aluno, Professor, Psicopedagoga e Responsável.
- [x] 1.2 Cobrir os casos de recusa com a mensagem que indica o domínio esperado e os casos de aceitação para responsável em qualquer domínio válido, incluindo domínio correto em maiúsculas e com espaços nas extremidades.
- [x] 1.3 Documentar no código que a política é reutilizada por `T07`, `T21` e `T23` e que a unicidade do e-mail permanece no cadastro e no banco, verificando que a política não faz consulta de unicidade.

## 2. Senha provisória (`RG-03`)

- [x] 2.1 Implementar a validação da senha digitada com a política existente e a geração com `SecureRandom`, tamanho mínimo de 12, ao menos uma letra e um dígito e exclusão de caracteres ambíguos, com testes unitários de formato e variedade.
- [x] 2.2 Garantir que a senha em claro exista apenas na resposta da operação e que o armazenamento use o hash forte já configurado, com teste que confirma que o valor gravado é diferente da senha informada.
- [x] 2.3 Cobrir a recusa de senha digitada fora de `RG-03` sem alterar a credencial, verificando a mensagem e a ausência de persistência.

## 3. Redefinição de senha por terceiro

- [x] 3.1 Adicionar ao modelo de usuário a operação de redefinir a senha, voltando a situação para `AWAITING_FIRST_ACCESS` e limpando a conclusão do primeiro acesso, com teste unitário do estado resultante.
- [x] 3.2 Implementar o serviço de credenciais com a porta de revogação de sessões, recusando conta inativa e auto-redefinição, com testes unitários de cada regra e das mensagens de erro.
- [x] 3.3 Revogar todas as sessões do alvo com o motivo de troca de senha dentro da mesma transação da redefinição, com teste de integração que confirma que a sessão antiga do alvo recebe "Sessão encerrada" na próxima ação.
- [x] 3.4 Cobrir `RG-32`: uma Psicopedagoga redefine a senha de outra Psicopedagoga, e a auto-redefinição é recusada, com testes de integração dos dois cenários.

## 4. Endpoint de redefinição

- [x] 4.1 Expor `POST /users/{id}/password-reset` com corpo opcional de senha provisória, resposta `200` com a senha provisória, `Cache-Control: no-store` e documentação OpenAPI, verificando o contrato gerado.
- [x] 4.2 Proteger o endpoint com a permissão `CREDENTIALS_RESET`, cobrindo com testes de integração o sucesso para Psicopedagoga, `403` para perfil sem permissão, `404` para alvo inexistente e `422` para senha inválida, conta inativa e auto-redefinição.
- [x] 4.3 Confirmar com teste de integração que a senha provisória não aparece em consultas posteriores nem em respostas de identidade ou listagem.

## 5. Revogação das outras sessões

- [x] 5.1 Expor `POST /auth/sessions/revoke-others` usando a sessão autenticada como sessão preservada e responder `204`, com documentação OpenAPI.
- [x] 5.2 Cobrir com testes de integração o encerramento das demais sessões, a validade da sessão corrente, a resposta idempotente sem outras sessões e o `401` sem sessão válida.

## 6. Contrato

- [x] 6.1 Regenerar o client Orval a partir do `/v3/api-docs` e confirmar que `pnpm typecheck` compila sem edição manual dos arquivos gerados.

## 7. Validação final

- [x] 7.1 Executar `./mvnw verify` no backend e confirmar que todos os testes unitários e de integração passam, incluindo domínio de e-mail, senha gerada, redefinição, revogação e `RG-32`.
- [x] 7.2 Executar `pnpm lint`, `pnpm typecheck`, `pnpm test` e `pnpm build` no frontend e confirmar que o client regenerado não quebrou a compilação.
- [x] 7.3 Conferir manualmente no ambiente `dev` os critérios aplicáveis: redefinição devolve a senha uma vez, o alvo volta para "Aguardando primeiro acesso", as sessões antigas são encerradas e o encerramento das outras sessões preserva a atual.
