# Tasks

## 1. Configuração e infraestrutura

- [x] 1.1 Adicionar `io.minio:minio` e o módulo MinIO do Testcontainers ao `pom.xml`, confirmando que `./mvnw -q compile` resolve as dependências.
- [x] 1.2 Criar `StorageProperties` (`psif.storage.*`) lidas de `STORAGE_ENDPOINT`, `STORAGE_ACCESS_KEY`, `STORAGE_SECRET_KEY` e `STORAGE_BUCKET`, e os limites de multipart (11 MB) em `application.properties`.
- [x] 1.3 Declarar as variáveis `STORAGE_*` sem valor no `.env.example` e nos dois composes, com as credenciais padrão vindo de `MINIO_ROOT_USER` e `MINIO_ROOT_PASSWORD`, e o backend dependendo do `minio` saudável.

## 2. Domínio e regras

- [x] 2.1 Criar a migration `018_create_files_table.sql` com a tabela `files`, constraints e índice por dono, e o `FilesTableIT` das restrições.
- [x] 2.2 Criar a entidade `StoredFile`, o repositório e o `FileKind` com formatos, tamanho, quantidade e mensagens de `RG-16`.
- [x] 2.3 Criar a detecção de formato pelos bytes iniciais (PDF, JPEG, PNG), com teste unitário para cada assinatura, arquivo vazio e extensão trocada.
- [x] 2.4 Criar `FileOwnerPolicy` e o registro de políticas por tipo, com teste unitário de tipo desconhecido e de tipo duplicado.

## 3. Aplicação e storage

- [x] 3.1 Criar a porta `FileStorage` e a implementação em memória usada nos testes.
- [x] 3.2 Criar `FileService` com listar, enviar, abrir e remover, aplicando a ordem 404/403, os limites, a troca da foto, o lock por dono e a limpeza do objeto em falha, com testes unitários de cada caso.
- [x] 3.3 Criar `MinioFileStorage` com criação do bucket na inicialização e erros convertidos em `ExternalIntegrationException`, com `MinioFileStorageIT` no Testcontainers.

## 4. Web

- [x] 4.1 Criar `FileController` com os quatro endpoints, `FileResponse`, cabeçalhos de download e documentação OpenAPI.
- [x] 4.2 Tratar `MaxUploadSizeExceededException` como `413` em `ProblemDetail` com mensagem em português, com teste unitário no `GlobalExceptionHandlerTest`.
- [x] 4.3 Criar o `FileControllerIT` com o fluxo completo: envio, listagem, download, remoção, `404` de quem não vê, `403` de quem só vê, `401` sem sessão, sexto anexo recusado, envios simultâneos e ausência do endereço do storage nas respostas.

## 5. Foto do aluno

- [x] 5.1 Criar a política `STUDENT_PHOTO` no módulo `students` (ver pela visibilidade de alunos, gerenciar com `STUDENTS_UPDATE`), com teste unitário dos quatro perfis.
- [x] 5.2 Cobrir no `FileControllerIT` o responsável que vê a foto, o aluno que tenta trocar a própria foto e o professor que perdeu a turma.

## 6. BFF

- [x] 6.1 Regenerar o client Orval a partir do novo contrato.
- [x] 6.2 Criar `backendStream` para respostas binárias com renovação de sessão, com testes em Vitest.
- [x] 6.3 Criar as rotas `app/api/files` (listar, enviar, baixar, remover), repassando só os cabeçalhos permitidos, com testes de `404`, renovação de sessão no envio e ausência de redirecionamento.

## 7. Componentes

- [x] 7.1 Criar `file-rules.ts` com as regras e mensagens de `RG-16` e a validação de arquivo, com testes dos textos e dos limites.
- [x] 7.2 Criar a API do cliente (chaves e hooks do TanStack Query) para listar, enviar e remover.
- [x] 7.3 Criar `Avatar` em `shared/components` com foto, iniciais e fallback em erro, e trocar o `UserAvatar` para usá-lo.
- [x] 7.4 Criar `PhotoUpload` com regra visível, validação, preview e envio.
- [x] 7.5 Criar `AttachmentList` com lista, estado vazio, adicionar, abrir e remover com `ConfirmDialog`, e o limite de 5 na interface.

## 8. Documentação

- [x] 8.1 Atualizar `docs/foundation/contracts.md` com as variáveis `STORAGE_*`, e registrar no `docs/backend/architecture-and-stack.md` (seção 12) a porta, as políticas por dono e a regra de que a tela registra o seu tipo de dono.

## 9. Validação final

- [x] 9.1 Executar `./mvnw test` no backend e confirmar que os testes unitários passam.
- [x] 9.2 Executar `pnpm lint`, `pnpm typecheck`, `pnpm test` e `pnpm build` no frontend e confirmar que passam.
- [ ] 9.3 Registrar no PR que os `*IT` não foram executados nesta máquina por falta de Docker, e pedir a execução de `./mvnw verify` antes do merge.
- [x] 9.4 Conferir os critérios de aceite da issue #48 contra os testes e marcar quais foram verificados e como.
