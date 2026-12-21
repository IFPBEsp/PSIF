## Context

Veja `proposal.md` (Why) e as specs `gestao-equipe` e `tela-equipe`.

Estado na base (`71-implementar-tela-da-t20-cursos`, que contém a `dev` com a #44, a #45 e a #46):

- **Tabela `users`.** Já tem `name` (150), `email` (254, índice único `uk_users_email` sobre `lower(email)`), `password_hash`, `role`, `job_title` (100, obrigatório só para Psicopedagoga por `ck_users_job_title`), `status` (`AWAITING_FIRST_ACCESS`, `ACTIVE`, `INACTIVE`), `first_access_completed_at` e as colunas de auditoria `created_at` (padrão `now()`), `created_by`, `updated_at` e `updated_by`. `ck_users_first_access_completed` exige `first_access_completed_at` em Ativo, proíbe em Aguardando e deixa livre em Inativo. Não precisa de migração.
- **Entidade `User`.** Não mapeia as colunas de auditoria. Tem `createAwaitingFirstAccess`, usado pelo `InitialAccountBootstrap` (sem autor) e por vários testes, e `resetPassword`.
- **Credenciais (#44).** `CredentialService.resetPassword` já recusa a própria conta e conta Inativa, gera a senha quando nenhuma é enviada, grava o hash, volta a conta para Aguardando e encerra as sessões pelo `SessionRevoker`. Rota: `POST /users/{id}/password-reset` (`USERS_RESET_PASSWORD`), resposta com `no-store`.
- **Acesso.** `AccountAccessRepository.hasAccess` nega conta Inativa no login e na renovação da sessão (RG-05).
- **Validação.** `PasswordPolicy` (RG-03) e `EmailDomainPolicy` (@ifpb.edu.br para equipe) já existem, mas com textos diferentes dos da seção 9 da T23.
- **Permissões.** `STAFF_VIEW`, `STAFF_CREATE`, `STAFF_UPDATE` e `STAFF_CHANGE_STATUS` existem, e a Psicopedagoga tem todas. `route-access.config.ts` já tem `/staff`, `/staff/new` e `/staff/[id]/edit`. O item "Equipe" do menu existe com `available: false`.
- **Padrão de cadastro.** Do backend: `CourseQueryService` e `CourseCommandService`, `PageRequestParams`, `SearchTerm`, `UnaccentSearch`, `StatusFilter`, `UniqueViolationTranslator`, `AuditActorResponse`, erros com `fields`. Do frontend: a feature `courses` e as peças de `shared` da #71 (`Toaster`, `withListReturn`/`useListHref`/`resolveListReturn`, `invalidInputError`, `hasDetailPage`).

## Goals / Non-Goals

**Goals:**

- Fechar a fase 1 da T23: a psicopedagoga monta e mantém a equipe sem depender da equipe de operação.
- Garantir RN-06 e RN-07 no backend, à prova de requisições simultâneas, e não só escondendo botões.
- Copiar o desenho da T20 nos dois lados, para que a T21 Professores e as telas de contas copiem a T23.

**Non-Goals:**

- Eventos futuros na inativação (RN-10 e RN-12), troca da própria senha, "Esqueci a senha" e exclusão.
- Mudar a rota ou o contrato da redefinição de senha da #44.

## Decisions

### Módulo `staff` sobre a tabela `users`
O backend ganha o pacote `staff` (`application`, `web`), que lê e escreve `User` com `role = PSYCHOPEDAGOGUE`. As regras de domínio (editar, inativar, reativar) ficam na própria `User`.
- Racional: a pessoa da equipe é a conta de acesso. O PRD não tem dado próprio da equipe além do cargo, que já está em `users`. As rotas `/staff` acompanham as permissões `STAFF_*` e as rotas do frontend.
- Alternativa rejeitada: tabela `staff_members` ligada a `users`, como `teachers`. Duplicaria nome e situação sem nenhum campo novo, e exigiria migração e sincronização.

### Auditoria mapeada na própria `User`
`User` passa a mapear `created_at` (só leitura, preenchido pelo `now()` do banco), `created_by`, `updated_at` e `updated_by`, com as referências de autor para a resposta, como o `AuditedEntity`. Uma fábrica nova, `createStaffMember(..., actorId)`, grava `created_by`. A `createAwaitingFirstAccess` continua igual para o bootstrap e os testes. Edição, inativação e reativação registram `updated_at` e `updated_by` pelo `Clock`. Depois de salvar, o serviço recarrega a conta, como em cursos.
- Racional: `AuditedEntity.recordCreation` exige autor, e a primeira conta (RG-27) nasce sem autor. Mapear os campos na `User` não muda o contrato do `shared/audit` e não força mudar os chamadores atuais.
- Alternativa rejeitada: estender `AuditedEntity` e afrouxar o autor obrigatório. Enfraqueceria a regra para todas as entidades auditadas.

### RN-06 e RN-07 no serviço, com trava das contas ativas
A inativação roda numa transação que:
1. Recusa quando o alvo é quem pede (RN-07).
2. Trava, com `SELECT … FOR UPDATE` ordenado por id, todas as contas Psicopedagoga Ativas.
3. Conta as Ativas que não são o alvo e recusa quando não sobra nenhuma (RN-06).
4. Inativa o alvo e chama `SessionRevoker.revokeAllForDisabledAccount`.
- Racional: a trava sempre na mesma ordem serializa duas inativações cruzadas (A inativa B enquanto B inativa A) sem deadlock: a segunda espera, recalcula e recebe 422. Segue o `findByIdForUpdate` de cursos e não precisa de lock fora do banco.
- Alternativas rejeitadas: só a checagem sem trava (as duas passariam ao mesmo tempo); `pg_advisory_xact_lock` com chave fixa (funciona, mas cria uma convenção nova só para isso); trigger no banco (espalha a regra em dois lugares).

### Redefinição de senha usa a mesma trava da inativação
O `CredentialService.resetPassword` (da #44) passa a travar, na mesma ordem da inativação, primeiro as contas Psicopedagoga Ativas (`UserRepository.lockActivePsychopedagogues`) e depois o alvo (`findByIdForUpdate`). Ele recusa com 422 quando quem pede não está mais Ativo. A consulta da trava saiu do `StaffRepository` e foi para o `UserRepository`, para os dois módulos usarem a mesma.
- Racional: sem a trava, a redefinição lia a conta, calculava o hash e gravava todas as colunas. Uma inativação ou uma edição feitas nesse intervalo eram desfeitas. E com só A e B Ativas, "A inativa B" junto com "B redefine a senha de A" (ou duas redefinições cruzadas) deixava a equipe sem ninguém Ativo (RN-06). Como quem pede precisa continuar Ativo e não é o alvo, sempre sobra uma pessoa Ativa. Os quatro casos têm teste com duas threads, e os testes falham com o código antigo.
- Alternativa rejeitada: só trocar o `findById` por uma busca com trava. Resolve a inativação desfeita, mas não a RN-06.
- Muda a #44, mas só nas regras de concorrência. A rota, o contrato e as mensagens existentes continuam iguais.

### Ordenação por nome sem acento e sem caixa
A lista da equipe ordena por `lower(immutable_unaccent(name))`, com o id como desempate, numa `Specification`. A validação do parâmetro `sort` continua igual (só `name,asc`).
- Racional: a colação do banco compara bytes, então "Érica" ia para depois de "Zélia", e "ana" para depois de "Bruno" (RN-11). A função `immutable_unaccent` já é usada na busca e no índice único.
- Alternativa rejeitada: trocar a colação da coluna para ICU. Exigiria migração e mudaria a busca e os índices existentes.
- Cursos tem a mesma ordenação pela sigla e pode ser ajustado em outra issue.

### Sessões encerradas com o motivo "acesso desativado"
A porta `SessionRevoker` ganha `revokeAllForDisabledAccount`, que encerra as sessões com `ACCOUNT_DISABLED`. A redefinição da #44 continua usando `revokeAll`, com `PASSWORD_CHANGED`.
- Racional: o `SessionService` usa o motivo da revogação para responder. Com `ACCOUNT_DISABLED`, a próxima ação da pessoa inativada recebe `urn:psif:auth:account-disabled` ("Seu acesso ao sistema foi desativado."), que é o que a RG-05 descreve. Com `PASSWORD_CHANGED`, ela veria só "Sua sessão foi encerrada".
- Alternativa rejeitada: reaproveitar `revokeAll`. A pessoa receberia um aviso errado sobre o motivo de ter perdido o acesso.

### "Pessoa ativa" para RN-06 é a situação Ativo
A contagem da RN-06 considera só `ACTIVE`. Quem aguarda o primeiro acesso não conta como a pessoa que sustenta a equipe.
- Racional: a conta em Aguardando pode nunca ter entrado, e a senha provisória dela pode ter se perdido. Contá-la deixaria a equipe sem ninguém que de fato entra.
- Alternativa rejeitada: contar Ativo e Aguardando. Fica registrada em "Open Questions" para o time confirmar.

Consequência: como ninguém inativa a si mesmo e quem pede está Ativo, uma inativação sozinha nunca esbarra na RN-06. A regra só aparece com requisições simultâneas, que é o caso que a issue pede para cobrir. O critério do PRD "só existe uma pessoa ativa e tenta inativá-la" cai na RN-07, porque essa pessoa é quem está logada.

### Filtro Ativos inclui "Aguardando primeiro acesso"
`ATIVOS` devolve `ACTIVE` e `AWAITING_FIRST_ACCESS`, `INATIVOS` devolve `INACTIVE` e `TODOS` devolve tudo. A resposta traz a situação real nas três opções.
- Racional: o filtro do PRD tem só Ativos, Inativos e Todos. A pessoa recém-cadastrada precisa aparecer na lista padrão logo depois do cadastro, senão some da tela onde acabou de ser criada.
- Alternativa rejeitada: um quarto valor "Aguardando" no filtro. Não está no PRD.

### Reativar volta à situação anterior ao primeiro acesso
Reativar põe `ACTIVE` se `first_access_completed_at` existe e `AWAITING_FIRST_ACCESS` se não existe. A inativação não apaga essa data.
- Racional: respeita `ck_users_first_access_completed` e a seção 6 do índice. Quem nunca entrou continua precisando trocar a senha provisória.
- Alternativa rejeitada: sempre voltar para Aguardando. Obrigaria quem já usava o sistema a receber uma senha nova sem motivo.

### Senha provisória: digitada no cadastro, gerada na redefinição
No cadastro, a senha provisória é obrigatória e digitada (5.1 do PRD). A resposta do cadastro (201) devolve `{ member, provisionalPassword }` com `Cache-Control: no-store`. Na redefinição, a tela usa a rota da #44 sem corpo, e o backend gera a senha.
- Racional: o PRD pede o campo no cadastro e, na redefinição, só uma confirmação. A geração da #44 já segue a RG-03. Devolver a senha no cadastro deixa as duas ações com a mesma tela de "senha exibida uma vez".
- Alternativa rejeitada: campo de senha também na redefinição. Não está no PRD e acrescenta um formulário a uma confirmação.

### Textos da seção 9 no módulo `staff`
O `CreateStaffMemberRequest` e o `UpdateStaffMemberRequest` validam os campos obrigatórios e os tamanhos com as mensagens da T23 ("Preencha o campo {campo} para salvar a pessoa."). O `StaffCommandService` confere o e-mail e a senha chamando `EmailDomainPolicy` e `PasswordPolicy` só como regra, e troca a mensagem pelo texto da T23 no campo. O 409 de e-mail usa `UniqueViolationTranslator` com `uk_users_email`, depois de uma checagem prévia sem caixa.
- Racional: a seção 9 está aprovada, e os textos das políticas da #44 são de outras telas.
- Alternativa rejeitada: mudar os textos das políticas compartilhadas. Mudaria a T01 e a redefinição da #44.

### Cargos sugeridos por rota própria
`GET /staff/job-titles` devolve os cargos distintos da equipe, em ordem alfabética. A página do formulário lê essa lista no servidor, e o campo Cargo usa o `Combobox` do kit com `allowCustomValue` (sugestões em "Já usados" e "Usar “…”" para um cargo novo).
- Racional: o PRD aprovou "texto livre com sugestão dos cargos já usados", e o kit já tem esse componente, com teclado, leitor de tela e gaveta no celular.
- Alternativa rejeitada: combobox com `Command` do shadcn. Seria um componente novo no kit para uma sugestão simples, e ele força escolher da lista se não for bem configurado.

### Frontend copia a T20
A feature `staff` repete a estrutura de `courses`:
- `api/` com as queries server-only e as Server Actions;
- `components/` com lista, colunas, cartão, ações da linha, confirmação de situação e formulário;
- `constants/staff-messages.ts`, `lib/` (filtros, parâmetros, id, auditoria, rotas), `schemas/` e `types/`.

As páginas checam `requireRouteAccess` antes de buscar dados. O formulário usa `returnTo`, e o guarda de alterações e o aviso de sucesso funcionam como em cursos.
- Racional: a issue pede para seguir a T20, e a revisão fica mais fácil quando os arquivos têm o mesmo papel e o mesmo nome.
- Alternativa rejeitada: extrair agora uma "tela de cadastro genérica". Com dois casos, ainda não está claro o que é comum. Fica para quando houver o terceiro (T21).

### Mesmas regras da T20 depois da revisão do PR da #71
O formulário não usa `maxLength`: o limite de nome, cargo e e-mail aparece como erro do Zod no campo, sem o navegador cortar o texto colado. Os avisos usam o `notify` de `shared`, e não o `toast` do Sonner direto. Depois do cadastro, a tela volta para a lista padrão, para a pessoa nova aparecer; a edição volta com os filtros.
- Racional: a T23 copia a T20, e a revisão da #71 mudou essas três regras na referência. As duas telas ficam iguais.

### Cargo e senha validam ao mudar, não só ao sair do campo
O formulário valida ao sair do campo (`mode: "onBlur"`). No Cargo, escolher na lista valida na hora (`setValue` com `shouldValidate`). Na senha, digitar ou "Gerar senha" só revalida quando o campo já mostra erro.
- Racional: escolher um cargo ou gerar a senha não tira o foco do campo, então o erro de campo vazio continuava na tela com o campo já preenchido. Revalidar a senha a cada tecla acusaria "senha curta" enquanto a pessoa ainda digita.

### Senha provisória com as peças do kit
O campo de senha usa o `TemporaryPasswordField` do kit ("Mostrar senha" e "Gerar senha"), validado pelo `temporaryPasswordSchema`. A senha aparece uma vez no `TemporaryPasswordReveal` do kit, que só fecha por "Já repassei a senha". As mensagens de sucesso da seção 9 aparecem no aviso temporário. A senha só vive no estado do React de quem abriu o diálogo e é apagada ao fechar: não vai para o endereço, cookies, `localStorage` nem cache do roteador. No cadastro, fechar leva de volta à lista padrão (`allowNavigation(STAFF_PATH)`), como na T20 depois da revisão; na redefinição, fechar só atualiza a lista.
- Racional: a #46 já entregou essas peças para todas as telas de contas (equipe, professores, alunos). Usá-las evita um segundo diálogo e uma segunda regra de senha no frontend.
- Alternativa rejeitada: um diálogo próprio com o texto da seção 9 dentro dele. Duplicaria o `TemporaryPasswordReveal`.
- Diferença conhecida: o `temporaryPasswordSchema` do kit aceita letras acentuadas e não limita a 72 bytes, e a `PasswordPolicy` do backend aceita só letras sem acento e até 72 bytes. Uma senha como "ação1234" passa no frontend e volta do backend como erro no campo Senha provisória. Não é falha de segurança, porque o backend decide, mas vale alinhar as duas regras numa issue do kit.

### Ações escondidas na própria linha, e o backend como garantia
A página passa o id de quem está logado para a lista. "Redefinir senha" e "Inativar" não aparecem na própria linha. "Redefinir senha" também não aparece em pessoa Inativa. Quando o backend recusa mesmo assim (outra aba, corrida), o `ConfirmDialog` continua aberto com o motivo, como em cursos.
- Racional: a issue pede as duas coisas, a ação escondida e a recusa no backend. A tela evita oferecer o que vai falhar, e o backend garante a regra.

## Risks / Trade-offs

- **Mudar a `User` afeta o login.** → Mitigação: só acrescenta mapeamento e métodos novos, sem mudar o que existe. A suíte de auth e de credenciais roda inteira na validação, e um IT confere o `ddl-auto=validate`.
- **`created_at` preenchido pelo banco.** O valor só aparece depois de recarregar a conta. → Mitigação: o serviço recarrega depois do `saveAndFlush`, como em cursos, e um IT confere `createdAt` e `createdBy` na resposta do cadastro.
- **Senha provisória na resposta de uma Server Action.** → Mitigação: a action devolve a senha só no resultado, não chama `revalidatePath` com a senha nem a guarda em cache, e a página da lista é dinâmica. Um teste da action confere que a senha só sai no resultado.
- **A redefinição pela #44 não grava "Editado em".** Depois de redefinir, a pessoa não mostra quem redefiniu. → Mitigação: fica em "Open Questions". A T23 lista "Editado em" para alterações do cadastro, e a redefinição é um evento de credencial.
- **Orval perde o `null` dos autores, como em cursos.** → Mitigação: o tipo da feature sobrescreve `createdBy` e `updatedBy` como em `Course`.

## Migration Plan

- Sem migração de banco. O deploy do backend vem antes do frontend, porque as rotas `/staff` precisam existir para o client gerado.
- Rollback: reverter os commits. O item do menu volta a `available: false`. Os dados gravados (contas novas e auditoria) continuam válidos na tabela.

## Open Questions

- **RN-06:** conta só Ativo, ou também quem aguarda o primeiro acesso? A decisão provisória é só Ativo.
- **Texto de reativação:** o PRD não tem confirmação nem mensagem de erro para reativar. Provisório: "Reativar {pessoa}? Ela volta a ter acesso ao sistema."
- **"Criado em" da primeira conta:** ela não tem autor (RG-27). Provisório: "Criado em dd/mm/aaaa", sem "por".
- **Redefinição e "Editado em":** a redefinição de senha deve gravar "Editado em" e o autor?
