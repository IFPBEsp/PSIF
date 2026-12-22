# Tasks

## 1. Backend

- [x] 1.1 Criar a dificuldade no domínio, com tipo, situação, auditoria e os limites de cada texto (`DifficultyTest`)
- [x] 1.2 Criar as consultas: listagem com busca, tipo, situação e paginação, lista das ativas e consulta por id (`DifficultyControllerIT`)
- [x] 1.3 Contar os alunos ativos vinculados em uma consulta por página (`JdbcActiveStudentCountQueryIT`)
- [x] 1.4 Criar cadastro, edição, inativação e reativação, com nome único sem diferenciar maiúsculas e acentos (`DifficultyControllerIT`)
- [x] 1.5 Expor as 7 operações no OpenAPI, sem exclusão (`DifficultyOpenApiContractIT`)
- [x] 1.6 Limitar "Características" e "Mais informações" a 2000 caracteres (`DifficultyRequestValidationTest` com 2000 e 2001 caracteres, e `DifficultyTest`)
- [x] 1.7 Cobrir o 403 de professor, aluno e responsável nas 7 operações, sem mudança nos dados (`DifficultyControllerIT`; sem as permissões no controller, o teste falha nos 3 perfis)

## 2. Contrato no frontend

- [x] 2.1 Rodar `pnpm api:generate` com o backend em dev (7 operações em `src/generated/api/dificuldades`)
- [x] 2.2 Usar os endereços e os tipos gerados nas consultas e nas actions, sem endereço escrito à mão (`difficulty-list-params.test.ts` e os testes das 4 actions)

## 3. Tela

- [x] 3.1 Criar a lista com busca, filtros, paginação, cartão no celular e estados vazios
- [x] 3.2 Criar o formulário de cadastro e edição, com os limites e as mensagens da API (`difficulty-form.schema.test.ts`)
- [x] 3.3 Validar ao sair do campo, inclusive no "Tipo"
- [x] 3.4 Criar as confirmações de inativar e reativar e os avisos de sucesso
- [x] 3.5 Manter os filtros ao voltar do formulário (`difficulty-routes.test.ts`)
- [x] 3.6 Criar o cadastro em diálogo para outras telas (RN-05)
- [x] 3.7 Liberar "Dificuldades" no menu (`navigation.config.test.ts`)

## 4. Validação

- [x] 4.1 Rodar `./mvnw verify` (163 testes unitários e 276 de integração, sem falha)
- [x] 4.2 Rodar `pnpm lint`, `pnpm typecheck` e `pnpm test` (sem erro e sem aviso; 325 testes)
- [x] 4.3 Rodar `pnpm build` (conclui na segunda execução; a primeira para no aviso de vulnerabilidade do Next 16.4.2)
- [x] 4.4 Conferir no navegador, com backend e frontend em dev: erros ao sair do campo, limite de 2000 caracteres, cadastro, busca, filtro por tipo, edição, inativação, reativação e "Acesso negado" para o professor
- [ ] 4.5 Conferir o cadastro em diálogo dentro do formulário de aluno, quando a T07 for integrada
- [ ] 4.6 Levar o limite de 2000 caracteres e as duas mensagens para o PRD da T22
- [ ] 4.7 Se o CLI estiver disponível, rodar `openspec validate implementar-t22-dificuldades --strict`

## 5. Alinhamento com as telas que já estão na `dev`

- [x] 5.1 Trocar o aviso pela URL (`DifficultyNotice` e `?notice=`) pelo `notify` de `shared` no formulário, na confirmação de status e no cadastro em diálogo (evidência: navegador, avisos de cadastro, edição, inativação e reativação)
- [x] 5.2 Trocar `withDifficultyReturn` e `safeDifficultyListHref` por `withListReturn`, `useListHref` e `resolveListReturn`, inclusive no botão "Cadastrar dificuldade" (evidência: navegador, o botão leva o `returnTo` e a edição volta com os filtros)
- [x] 5.3 Voltar para a lista padrão depois do cadastro (evidência: navegador, cadastro a partir de Inativas com busca volta para `/difficulties` com a dificuldade nova)
- [x] 5.4 Usar o `invalidInputError` de `shared` e remover a cópia da feature (evidência: `pnpm test`)
- [x] 5.5 Marcar `hasDetailPage: false` no item "Dificuldades" do menu (evidência: navegador, trilha "Dificuldades › Editar")
- [x] 5.6 Rodar de novo as verificações (evidência: lint, typecheck, 477 testes, build, Prettier e lint do design system passando; navegador 8/8)
