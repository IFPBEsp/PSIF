# Tasks

Cada tarefa começa pelo teste, que deve falhar antes do código. Regras para todas: sem comentário no código (só Javadoc no backend), texto visível em pt-BR, sem nada de aluno em `shared` e sem dado de saúde em nenhuma resposta. Os nomes abaixo são os que as tarefas seguintes usam.

Pacote do backend: `backend/src/main/java/br/edu/ifpb/psif`. Pacote da feature: `frontend/src/features/student-profile`.

## 1. Consulta do perfil no backend

- [x] 1.1 Criar `students/domain/StudentAge.java` com `static int inYears(LocalDate birthDate, LocalDate today)`. `StudentAgeTest`: nascido em 2010-03-10, em 2026-03-09 tem 15 e em 2026-03-10 tem 16; nascido em 2008-02-29, em 2026-02-28 tem 17 e em 2026-03-01 tem 18.
- [x] 1.2 Criar em `students/domain` os records lidos do banco: `StudentRecord` (id, name, academicEmail, birthDate, phone, address, city, personalEmail, status), `StudentClass` (courseCode, courseName, grade, schoolYear), `StudentDifficulty` (id, name, description), `StudentGuardian` (id, name, relationship, phone, email), `ClassPeriod` (schoolClass, startedAt, endedAt) e `GuardianPeriod` (guardian, linkedAt, unlinkedAt).
- [x] 1.3 Criar `students/infrastructure/StudentProfileRepository.java` com `Optional<UUID> findStudentIdByUser(UUID userId)`, `StudentRecord findRecord(UUID studentId)`, `Optional<StudentClass> findCurrentClass(UUID)`, `List<StudentDifficulty> findDifficulties(UUID)`, `List<StudentGuardian> findGuardians(UUID)`, `List<ClassPeriod> findClassHistory(UUID)` e `List<GuardianPeriod> findGuardianHistory(UUID)`. Turma atual é a de `ended_at` nulo; histórico só tem períodos encerrados, do mais recente para o mais antigo; responsáveis em ordem de cadastro (`registration_order`); dificuldades em ordem de `lower(immutable_unaccent(name))`, inclusive as inativas. `StudentProfileRepositoryIT` cobre cada regra, com "Ágrafia" antes de "Dislexia" e um responsável desvinculado e vinculado de novo, que aparece nas duas listas.
- [x] 1.4 Criar `students/application/StudentProfile.java` (record com os blocos lidos, idade, `photoFileId` e listas vazias nos blocos que o perfil não recebe) e `StudentProfileService` com `StudentProfile open(User user, UUID studentId)` e `StudentProfile openOwn(User user)`. A visibilidade vem de `StudentVisibilityService.open`; a foto, do primeiro item de `FileService.list(user, new FileOwner(StudentPhotoPolicy.TYPE, studentId))`; hoje é `LocalDate.now(clock.withZone(ZoneId.of("America/Sao_Paulo")))`. `openOwn` responde `ForbiddenException` para quem não é aluno. `StudentProfileServiceTest`: para o professor, `findGuardians`, `findClassHistory` e `findGuardianHistory` nunca são chamados; para aluno e responsável, os históricos nunca são chamados; aluno fora do escopo lança `ResourceNotFoundException` sem nenhuma leitura do perfil; às 23h30 de Brasília na véspera do aniversário, a idade ainda é a anterior.

## 2. Contrato do perfil

- [x] 2.1 Criar em `students/web` a interface selada `StudentProfileResponse`, com `view` como discriminador no OpenAPI, e os records `PsychopedagogueProfileResponse`, `TeacherProfileResponse`, `StudentOwnProfileResponse` e `GuardianProfileResponse`, com os campos da decisão 1 do design. Os dois formatos de responsável são `GuardianContactResponse` e `GuardianNameResponse`. O `StudentProfileResponseMapper.toResponse(StudentProfile profile, UserRole role)` escolhe o record.
- [x] 2.2 Criar `StudentProfileController` com `getStudentProfile` (`GET /students/{id}/profile`) e `getMyStudentProfile` (`GET /me/student-profile`), os dois com `@PreAuthorize("hasAuthority('STUDENTS_VIEW')")`, documentados como em `CourseController`.
- [x] 2.3 Criar `StudentProfileControllerIT`, que confere o **conjunto exato** de chaves do JSON de cada perfil. No do professor, `age`, `birthDate`, `phone`, `address`, `city`, `personalEmail`, `academicEmail`, `guardians`, `classHistory` e `guardianHistory` não existem em nenhum nível. No do responsável, os itens de `guardians` só têm `name` e `relationship`, e `academicEmail` não existe. Cobrir também: `404` com o mesmo corpo para aluno inexistente, inativo (professor e responsável), de outra turma, de outro responsável, maior de idade sem autorização e outro aluno; `200` com autorização e para aluno inativo com a psicopedagoga; `401` sem sessão; `403` em `/me/student-profile` para quem não é aluno.
- [x] 2.4 Criar `StudentProfileOpenApiContractIT`: as duas operações existem e os quatro schemas aparecem no `oneOf` com o discriminador `view`.

## 3. Registro das impressões

- [x] 3.1 Criar `019_create_document_prints_table.sql` com a tabela da decisão 8, FKs, índice, `CHECK (document_type ~ '^[A-Z][A-Z_]*$')`, comentários e rollback. `DocumentPrintsTableIT` cobre as FKs e o tipo inválido. Antes do merge, conferir se outra branch já usou o número `019`.
- [x] 3.2 Criar o módulo `printing`: `domain/PrintedDocumentType.java` (`STUDENT_RECORD`), a entidade `domain/DocumentPrint.java`, o repositório e `application/DocumentPrintService.java` com `Instant register(PrintedDocumentType type, UUID studentId, UUID userId)`, que usa o `Clock` do projeto.
- [x] 3.3 Incluir em `StudentProfileController` a operação `registerStudentRecordPrint` (`POST /students/{id}/record-prints`, `STUDENTS_PRINT_RECORD`), que confere a visibilidade, registra e responde `201` com `{ "printedAt": ... }`. O IT confere a linha gravada (quem, quando, tipo e aluno), `404` para aluno inexistente e `403` para os outros três perfis, sem linha nova na tabela.
- [x] 3.4 Rodar `./mvnw verify` e registrar aqui o resultado. **Resultado:** 165 testes unitários e 286 de integração, sem falhas.

## 4. Client, rotas e menu

- [x] 4.1 Subir o backend em dev e rodar `pnpm api:generate`. Conferir que os quatro formatos do perfil saem como união por `view`.
- [x] 4.2 Em `route-access.config.ts`, permitir `/students/[id]` aos quatro perfis. Atualizar `route-access.config.test.ts`: aluno e responsável acessam `/students/7` e continuam sem acesso a `/students`, `/students/new` e `/students/7/edit`.
- [x] 4.3 Em `navigation.config.ts`, marcar `my-profile` e `student-profile` como `available: true`. O teste confere "Meu perfil" para o aluno, "Perfil do aluno" para o responsável e nenhum dos dois para os outros perfis.

## 5. Feature `student-profile`: dados e regras

- [x] 5.1 Criar `types/student-profile.types.ts` sobre os tipos gerados e `constants/student-profile-messages.ts` com "Aluno inativo", "Nenhum responsável cadastrado.", "Ficha enviada para impressão.", "Em avaliação", "Sem turma" e os rótulos dos campos.
- [x] 5.2 Criar `lib/profile-tabs.ts` com o tipo `ProfileTab` (`id`, `label`, `segment: string | null`, `roles`, `bases`), a lista `profileTabs` com a aba "Dados pessoais e escolares" para os quatro perfis e `tabsFor(role, basePath, tabs = profileTabs): { label: string; href: string }[]`. Testes: a aba padrão leva ao endereço base; uma aba extra passada no teste aparece só para os seus perfis e não muda as outras.
- [x] 5.3 Criar `lib/profile-format.ts` com `difficultiesLabel(difficulties)`, `classLabel(schoolClass)` ("2º TIN 2026" ou "Sem turma"), `ageLabel(age)` ("1 ano", "16 anos") e `relationshipLabel(code)` ("Mãe", "Pai", "Avó ou Avô", "Tia ou Tio", "Outro"). Testar cada texto, a lista vazia ("Em avaliação") e várias dificuldades separadas por vírgula.
- [x] 5.4 Criar `lib/profile-fields.ts` com `personalFields(profile): { label: string; value: string }[]`. Campo sem valor mostra "Não informado". Testes: o professor recebe lista vazia; o responsável não recebe "E-mail acadêmico"; o telefone sai com `maskPhone` e a data com `formatDate`, sem mudar de dia.
- [x] 5.5 Criar `api/student-profile.queries.ts` (server-only, com `cache`) com `getStudentProfile(id)` e `getOwnStudentProfile()`. Id malformado e `404` devolvem `null`; outro erro sobe. Testar os três casos.

## 6. Tela

- [x] 6.1 Criar `components/profile-header.tsx` (foto pelo `Avatar`, dados, situação por `StatusBadge` e o aviso "Aluno inativo"), `components/profile-tabs-nav.tsx` (links com `aria-current="page"`, alvo mínimo e rolagem horizontal) e `components/profile-skeleton.tsx`. No perfil aberto pela equipe, o `h1` é o nome do aluno; em `/profile`, é "Meu perfil" ou "Perfil do aluno", e o nome vem logo abaixo.
- [x] 6.2 Criar `components/personal-data-tab.tsx` com as seções Dados pessoais, Dados escolares, Dificuldades e Responsáveis e, para a psicopedagoga, Turmas anteriores e Responsáveis desvinculados. Seção que o perfil não recebe não aparece.
- [x] 6.3 Criar `students/[id]/(profile)/layout.tsx` e `page.tsx`. O layout e a página chamam `requireRouteAccess`, usam a mesma leitura e chamam `notFound()` quando ela devolve `null`. O cabeçalho fica em `Suspense` com o `profile-skeleton`.
- [x] 6.4 Criar `profile/layout.tsx` e `profile/page.tsx`. O aluno usa `getOwnStudentProfile()`; o responsável usa `getSelectedStudent()` e, sem aluno escolhido, vai para `STUDENT_CHOICE_PATH`.

## 7. Impressão da ficha

- [x] 7.1 Criar `shared/components/print/print-document.tsx` (`title`, `printedAt`, `confidential`, `children`), que usa portal no `body` com `data-print-root`, e as regras `@media print` em `globals.css`: esconder os irmãos de `data-print-root`, forçar as cores do tema claro e não quebrar uma seção no meio quando ela couber na página. O nome do campus, "IFPB Campus Esperança", fica em `config/institution.config.ts`.
- [x] 7.2 Criar `shared/lib/print/wait-for-images.ts` com `waitForImages(images, timeoutMs = 3000): Promise<boolean>`, que termina quando todas carregam, falham ou o tempo acaba e devolve `false` no último caso, em que a ficha sai com as iniciais. Testar os três casos com objetos simulados.
- [x] 7.3 Criar `api/register-record-print.action.ts` com `registerRecordPrintAction(studentId: unknown): Promise<ActionResult<{ printedAt: string }>>`. Testar sucesso, id malformado sem chamada ao backend e erro devolvido como `ApiError`.
- [x] 7.4 Criar `components/student-record-sheet.tsx` (cabeçalho e conteúdo da aba, sem os históricos, com a foto em carregamento imediato) e `components/print-record-button.tsx`, na ordem da decisão 7 do design. O botão fica desabilitado do clique até a janela de impressão abrir, e a falha aparece em `ActionErrorAlert`.
- [x] 7.5 Mostrar o botão no cabeçalho só com `STUDENTS_PRINT_RECORD`.
- [ ] 7.6 Depois do merge da #71, trazer a `dev` para a branch e mostrar "Ficha enviada para impressão." com o `Toaster` dela, em `onOpened`.

## 8. Documentação

- [x] 8.1 Registrar em `docs/frontend/architecture-and-stack.md` como acrescentar uma aba ao perfil e como imprimir um documento novo, e em `docs/backend/architecture-and-stack.md` o papel do módulo `printing`.

## 9. Validação final

- [x] 9.1 Rodar `pnpm lint`, `pnpm typecheck`, `pnpm test` e `pnpm build`, e registrar aqui o resultado. **Resultado:** lint e tipos sem erro, 348 testes sem falhas e build concluído.
- [x] 9.2 Com backend e frontend em dev, abrir o perfil com cada usuário do seed: psicopedagoga, professor da turma e de outra turma, aluno e responsável com um e com dois alunos. Conferir João (duas dificuldades), Beatriz (sem dificuldade), Pedro Henrique (inativo), Fernanda (maior de idade com autorização) e Rodrigo (maior de idade sem autorização). **Resultado:** conferido no navegador, menos o Rodrigo, coberto pelo `StudentProfileControllerIT`.
- [x] 9.3 Conferir na aba de rede do navegador que a página do professor não traz idade, nascimento, contatos nem endereço. **Resultado:** conferido no HTML e nos dados que a página recebe.
- [x] 9.4 Imprimir a ficha em PDF nos temas claro e escuro, com e sem foto. Conferir o conteúdo, a marcação e a linha gravada em `document_prints`. **Resultado:** conferido no Chrome de computador. Falta conferir em celular (Safari do iOS e Chrome do Android).
- [x] 9.5 Percorrer a tela só com o teclado e em 360px e 320px, sem rolagem horizontal da página. **Resultado:** conferido, inclusive a impressão pelo teclado em 320px.
- [x] 9.6 Conferir os critérios da seção 11 da `T08` que valem para a fase 1 e os da issue #59, um por um, e anotar como cada um foi verificado. Os critérios das fases 2 a 4 e o de "Editar" ficam marcados como pendentes das suas issues. **Resultado:** cabeçalho, seções, abas, "Aluno inativo", "Não encontrado", troca de aluno, menu, impressão, teclado, carregamento e falha do servidor conferidos no navegador e nos testes de 2.3, 4.2, 4.3, 5.2 e 7.x. Maior de idade sem autorização e professor de outra turma também estão no `StudentProfileControllerIT`. A troca de aba com o cabeçalho fixo só pode ser vista quando houver uma segunda aba. Pendentes: as abas e ações das fases 2 a 4 e "Editar" (T07).
