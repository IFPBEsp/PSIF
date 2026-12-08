# Tasks

## 1. Catálogo de permissões e identidade

- [x] 1.1 Criar o enum de permissões e o mapa estático de permissões por perfil a partir da matriz da seção 10 do índice, com teste unitário que compara cada perfil ao conjunto esperado e falha se o catálogo divergir.
- [x] 1.2 Alterar `GET /auth/me` para devolver as permissões do perfil e lista vazia para `AWAITING_FIRST_ACCESS`, com testes de integração dos quatro perfis cobrindo também a ausência de duplicidade.
- [x] 1.3 Atualizar o teste de contrato da identidade para exigir os identificadores reais de permissão, verificando que o campo continua sendo uma lista textual e que a resposta não muda de formato.

## 2. Enforcement no backend

- [x] 2.1 Habilitar method security e montar as autoridades de permissão no filtro de sessão a partir do perfil atual, com teste de integração que confirma `ROLE_<PERFIL>` e as permissões esperadas na sessão autenticada.
- [x] 2.2 Padronizar a resposta `403` de permissão ausente com `ProblemDetail` de título "Acesso negado", detalhe do `T26` e `type` próprio, com teste de integração que confirma a ausência de efeito colateral na operação recusada.
- [x] 2.3 Criar endpoint de prova no escopo de teste protegido por permissão e cobrir com testes de integração: perfil com permissão recebe sucesso, perfil sem permissão recebe `403`, requisição sem sessão recebe `401`.
- [x] 2.4 Documentar no código e no teste a correspondência entre o catálogo e a matriz de permissões, garantindo que a inclusão de uma nova permissão exija atualização explícita do mapa e do teste.

## 3. Política de visibilidade de alunos

- [x] 3.1 Implementar o escopo de visibilidade (`ALL`, `TEACHER`, `STUDENT`, `GUARDIAN`, `NONE`) e a verificação por aluno, com consultas que usem `student_class_enrollments`, `teacher_class_assignments`, `student_guardians` e `guardian_access_authorizations`, cobertos por testes de integração.
- [x] 3.2 Cobrir os quatro perfis nos testes: Psicopedagoga vê ativos e inativos; Professor vê apenas ativos das turmas com vínculo ativo; Aluno vê apenas a si; Responsável vê apenas vinculados menores de 18 anos ou com autorização vigente.
- [x] 3.3 Cobrir as bordas exigidas pelo critério de aceite: professor que perdeu a turma deixa de ver o aluno e responsável sem autorização para aluno de 18 anos ou mais não vê o aluno.
- [x] 3.4 Aplicar o escopo na consulta de listagem antes da contagem e da paginação, com teste de integração que confirma total correto e ausência de item fora do escopo em qualquer página.
- [x] 3.5 Implementar a abertura de aluno com a mesma política e responder `404` idêntico para identificador inexistente e aluno fora do escopo, com teste que compara tipo, título e detalhe das duas respostas.

## 4. Interface

- [x] 4.1 Implementar a função pura de verificação de permissão e o filtro de itens de navegação, com testes em Vitest para cada perfil, item universal e item sem permissão.
- [x] 4.2 Criar o componente do estado "Acesso negado" do `T26` com a mensagem "Você não tem acesso a esta tela." e a ação "Voltar ao Início", integrá-lo à casca e expor uma rota de acesso negado para uso pelas telas, verificando o build do Next.js.
- [x] 4.3 Implementar o tratamento compartilhado de `404` para levar a tela ao estado "Não encontrado" do `T26`, com teste em Vitest que confirma que a resposta de item fora de visibilidade é tratada como não encontrada.
- [x] 4.4 Garantir que a interface use as permissões recebidas da identidade e não mantenha lista de permissões duplicada no cliente, verificando que uma identidade sem permissão não exibe itens protegidos.

## 5. Contrato e documentação

- [x] 5.1 Regenerar o client Orval a partir do `/v3/api-docs` e confirmar que `pnpm typecheck` compila sem edição manual dos arquivos gerados.
- [x] 5.2 Registrar o catálogo de permissões e a política de visibilidade na documentação de contratos e de arquitetura, verificando que os identificadores documentados são os mesmos do enum e do teste da matriz.

## 6. Validação final

- [x] 6.1 Executar `./mvnw verify` no backend e confirmar que todos os testes unitários e de integração passam, incluindo os quatro perfis e as bordas de visibilidade.
- [x] 6.2 Executar `pnpm lint`, `pnpm typecheck`, `pnpm test` e `pnpm build` no frontend e confirmar que todos passam.
