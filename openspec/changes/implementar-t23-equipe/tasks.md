# Tasks

## 1. Domínio da conta (`User`)

- [x] 1.1 Mapear na `User` a auditoria (`created_at` só leitura, `created_by`, `updated_at`, `updated_by` e as referências de autor) e criar `createStaffMember(name, email, passwordHash, jobTitle, actorId)`; verificar com IT que o contexto sobe com `ddl-auto=validate` e que o `InitialAccountBootstrap` continua criando a primeira conta sem autor (evidência: `./mvnw verify` em 2026-12-20, BUILD SUCCESS, com `PersistenceIT` e os 4 ITs de `InitialAccountBootstrap*` passando; `StaffQueryServiceIT` confere a primeira conta com `createdBy` nulo)
- [x] 1.2 Criar na `User` a edição (nome, e-mail, cargo), a inativação e a reativação (Ativo se já concluiu o primeiro acesso, senão Aguardando), com repetição sem efeito e registro de `updated_at`/`updated_by`; verificar com testes unitários de cada transição, incluindo reativar quem nunca entrou (evidência: `UserTest`, 7 testes passando)

## 2. Leitura da equipe

- [x] 2.1 Criar as `Specification` de equipe (perfil Psicopedagoga, situação com Ativos = Ativo + Aguardando, nome ou e-mail sem caixa e sem acento) e o repositório com os autores carregados; verificar nos ITs do item 2.2 (evidência: `StaffQueryServiceIT`)
- [x] 2.2 Criar `StaffQueryService` (listar com ordenação só `name,asc`, consultar, cargos distintos); verificar com IT: 25 pessoas dão 20 e 5 com total 25; primeira conta presente; professor, aluno e responsável nunca aparecem; "assistente@" acha pelo e-mail; "monica" acha "Mônica"; `INATIVOS` e `TODOS`; `sort=email,asc` dá 400; id de professor dá 404; cargos sem repetição e em ordem (evidência: `StaffQueryServiceIT`, 8 testes passando)

## 3. Cadastro e edição

- [x] 3.1 Criar `CreateStaffMemberRequest` (cadastro, com senha) e `UpdateStaffMemberRequest` (edição, sem senha), os dois convertidos para um único `SaveStaffMemberCommand`, com os textos da seção 9, usando `EmailDomainPolicy` e `PasswordPolicy` como regra; verificar com teste de validação: campos vazios ou só espaços, e-mail @gmail.com e @academico.ifpb.edu.br, senha "abc12" e "abcdefgh" (evidência: `StaffCommandServiceIT` e `StaffControllerIT#shouldReturn400WithFieldsForInvalidPayloadAndListParams`)
- [x] 3.2 Criar o cadastro em `StaffCommandService`, com o hash da senha, a checagem de e-mail sem caixa e o `uk_users_email` traduzido em 409 no campo `email`; verificar com IT: 201 em Aguardando com `createdBy` e a senha na resposta; e-mail de um professor com outra caixa dá 409; duas threads com o mesmo e-mail dão uma 201 e uma 409, nunca 500; o hash gravado não é a senha em claro (evidência: `StaffCommandServiceIT`, teste de concorrência repetido 5 vezes sem falha)
- [x] 3.3 Criar a edição, mantendo a situação, a senha e o perfil; verificar com IT: mudar o cargo grava `updatedBy` sem mudar a criação; manter o próprio e-mail salva; e-mail de outra conta dá 409; id de outro perfil dá 404 (evidência: `StaffCommandServiceIT`)
- [x] 3.4 Verificar com IT que a pessoa cadastrada com o cargo "Assistente estudantil" entra e recebe as mesmas permissões da Psicopedagoga (RN-03) (evidência: `StaffControllerIT#shouldGiveAssistantTheSamePermissionsAsPsychopedagogue`)

## 4. Inativar e reativar

- [x] 4.1 Criar a consulta que trava as contas Psicopedagoga Ativas, ordenadas por id (`FOR UPDATE`); verificar no IT do item 4.3 (evidência: `StaffRepository.lockActiveStaffMembers` e o IT 4.3)
- [x] 4.2 Criar a inativação (RN-07, depois RN-06 com a trava, depois a inativação e o encerramento das sessões com o motivo "acesso desativado") e a reativação; verificar com IT: inativar a si mesma dá 422 com o texto da RN-07; inativar outra pessoa com outra Ativa funciona e encerra as sessões dela; repetir não grava nova auditoria; reativar volta para Ativo ou Aguardando conforme o primeiro acesso (evidência: `StaffCommandServiceIT`)
- [x] 4.3 Verificar com IT de duas threads que, com só A e B Ativas, "A inativa B" e "B inativa A" ao mesmo tempo resultam em uma inativação e um 422 da RN-06, sobrando uma pessoa Ativa (evidência: `StaffCommandServiceIT#shouldKeepOneActivePersonWhenTwoPeopleInactivateEachOtherAtTheSameTime`, repetido 5 vezes sem falha)
- [x] 4.4 Verificar com IT que a pessoa inativada não renova a sessão nem entra de novo (RG-05), e que volta a entrar depois de reativada (evidência: `StaffControllerIT#shouldEndSessionOfInactivatedPersonAndBlockLoginUntilReactivated`, com `urn:psif:auth:account-disabled` na próxima ação)

## 5. Controller, contrato e permissões

- [x] 5.1 Criar `StaffController` (`/staff`: `listStaff`, `getStaffMember`, `listStaffJobTitles`, `createStaffMember`, `updateStaffMember`, `inactivateStaffMember`, `reactivateStaffMember`) com `StaffMemberResponse`, `CreatedStaffMemberResponse` (`no-store`), as permissões `STAFF_*` e as respostas 400, 403, 404, 409 e 422 documentadas; verificar em `/v3/api-docs` os nomes e os schemas (evidência: `StaffOpenApiContractIT`)
- [x] 5.2 Cobrir as rotas com servidor real e PostgreSQL: 201 com `Location` e `Cache-Control: no-store`, 400 com `fields`, 409 de e-mail, 422 da RN-07 sem `fields`, 404, 401, e 403 para professor, aluno e responsável em todas as rotas; e a recusa da redefinição da própria senha (evidência: `StaffControllerIT`, 12 testes passando)

## 6. Client e base do frontend

- [x] 6.1 Gerar o client do Orval contra o backend em dev e conferir as 7 operações de equipe e a de redefinição de senha da #44 (evidência: `src/generated/api/equipe/equipe.ts` com as 7 funções `get…Url`; nenhum outro arquivo gerado mudou além dos índices)
- [x] 6.2 Criar `features/staff/types`, `constants/staff-messages.ts` (seção 9 e textos provisórios), `lib/` (filtros, parâmetros da lista, id, auditoria, rotas) e `schemas/` (cadastro com senha pela RG-03, edição sem senha); verificar com testes unitários no padrão de `courses` (evidência: testes de `lib` e `schemas` passando no `pnpm test`)
- [x] 6.3 Usar as peças de senha do kit (`TemporaryPasswordField`, `temporaryPasswordSchema` e `TemporaryPasswordReveal`), sem criar componente novo em `shared`; verificar no navegador que a senha aparece uma vez, que Esc não fecha e que, depois de fechar, a senha não aparece mais nem ao voltar pelo navegador (o projeto não tem testes de componente; evidência: roteiro no navegador, 36/36)

## 7. Leitura e ações do frontend

- [x] 7.1 Criar as queries server-only (`listStaff`, `findStaffMember`, `listStaffJobTitles`) e as Server Actions (`create`, `update`, `inactivate`, `reactivate`, `resetStaffPassword`, todas em `staff.actions.ts`) com `runAction` e validação; verificar com testes das actions: entrada inválida vira 400 com campos, id inválido vira 404, e a senha provisória só sai no resultado da action (evidência: `staff.actions.test.ts` passando)

## 8. Tela

- [x] 8.1 Criar colunas, cartão (com o nome como link para a edição, célula-chave do §11.8), selo de situação com os três estados, ações da linha (sem "Redefinir senha" e "Inativar" na própria linha e sem "Redefinir senha" em Inativo) e a lista com busca, filtro, filtros ativos e estados vazios; verificar no navegador (evidência: roteiro no navegador, 36/36; link do nome conferido no computador, no celular e com foco por teclado, 6/6)
- [x] 8.2 Criar a confirmação de inativar, reativar e redefinir senha (`ConfirmDialog`, motivo do backend na recusa, `TemporaryPasswordReveal` depois de redefinir); verificar no navegador (evidência: roteiro no navegador, 36/36)
- [x] 8.3 Criar o formulário (nome, cargo com o `Combobox` do kit e texto livre, e-mail, senha só no cadastro com o `TemporaryPasswordField`, auditoria, guarda de alterações, `returnTo`, senha exibida uma vez depois de cadastrar e volta para a lista ao fechar); verificar no navegador (evidência: roteiro no navegador, 36/36)
- [x] 8.4 Criar as rotas `/staff`, `/staff/new` e `/staff/[id]/edit` com `loading.tsx`, `requireRouteAccess` antes dos dados e `notFound`; ligar "Equipe" no menu com `hasDetailPage: false` e atualizar o teste do menu; verificar no navegador (evidência: `navigation.config.test.ts` e roteiro no navegador, com trilha "Equipe › Editar" e "Acesso negado" para professor)

## 9. Validação

- [x] 9.1 Rodar `./mvnw verify` no backend, incluindo as suítes de auth e de credenciais (evidência: 2026-12-20, 159 testes unitários e 297 de integração, BUILD SUCCESS)
- [x] 9.2 Rodar `pnpm lint`, `pnpm typecheck`, `pnpm format:check` e `pnpm test` no frontend (evidência: lint e typecheck sem erro; 72 arquivos e 401 testes passando; `format:check` só acusa `backend-stream.test.ts`, que já estava assim antes; `pnpm build` passa)
- [x] 9.3 Rodar o `lint_output.py` do design system nos arquivos novos do frontend (evidência: 0 erros e 0 avisos)
- [x] 9.4 Conferir no navegador, contra o ambiente de dev, os critérios da seção 11 da T23 que não dependem de eventos, com teclado e na largura de celular (evidência: roteiro no navegador, 36/36, duas execuções seguidas; dados de teste apagados do banco de dev depois)
- [x] 9.5 Conferir os três critérios da issue: RN-06 com requisições simultâneas (IT 4.3), ação de redefinir ausente na própria linha (navegador) e recusada pelo backend (IT 5.2)
- [ ] 9.6 Rodar `openspec validate implementar-t23-equipe --strict`, se o CLI estiver instalado

## 10. Ajustes da revisão do PR

- [x] 10.1 Travar, na redefinição de senha, as contas Ativas e o alvo na mesma ordem da inativação, e recusar quando quem pede não está mais Ativo; verificar com 4 testes de duas threads (inativar × redefinir, editar × redefinir, redefinições cruzadas, inativar × redefinir cruzados), repetidos 5 vezes cada (evidência: `StaffCommandServiceIT`, 15 testes passando 3 vezes seguidas; os 4 novos falham com o `CredentialService` antigo; `CredentialServiceTest` com o caso de quem pede não estar mais Ativo)
- [x] 10.2 Ordenar a lista por nome sem acento e sem caixa; verificar com teste de "Zélia", "Érica", "ana" e "Bruno" (evidência: `StaffQueryServiceIT#shouldOrderByNameIgnoringAccentAndCase`, que falha com a ordenação antiga: `Bruno, Zélia, ana, Érica`)
- [x] 10.3 Revalidar o Cargo ao escolher na lista e a senha ao gerar ou digitar quando já há erro; verificar no navegador (evidência: 6/6; com o formulário antigo, "escolher um cargo" e "Gerar senha" mantinham o erro)
- [x] 10.4 Rodar de novo as verificações (evidência: `./mvnw verify` com 160 testes unitários e 302 de integração, BUILD SUCCESS; frontend com lint, typecheck, 401 testes e build passando)
- [x] 10.5 Seguir as regras da T20 revisada (#71): tirar o `maxLength` do nome e do e-mail, usar o `notify` de `shared` e voltar para a lista padrão depois do cadastro; verificar no navegador (evidência: navegador 6/6, com nome e e-mail longos sem corte, cadastro a partir de lista filtrada voltando para `/staff` com a pessoa nova, e edição voltando com os filtros; frontend com lint, typecheck, 403 testes, build e lint do design system passando)
