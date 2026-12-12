# Design

## Context

Veja `proposal.md` para a motivação e o escopo. O estado atual que condiciona o desenho:

- O serviço `minio` já existe nos dois composes, só com `MINIO_ROOT_USER` e `MINIO_ROOT_PASSWORD`. O backend não tem SDK de storage nem variáveis de conexão, e `docs/foundation/contracts.md` deixa essas variáveis "para o épico de storage".
- `StudentVisibilityService.canView(user, studentId)` já aplica `RG-07`, `RG-08`, `RG-09` e `RG-17` por aluno. `RolePermissions` já tem `STUDENTS_UPDATE` (só a Psicopedagoga) e `CHARACTERISTICS_*`.
- `students` não tem coluna de foto e não existe tabela de características e orientações (`T11`). A foto do aluno é o único dono real nesta change.
- Erros saem em `ProblemDetail` por `ApiException`: `ResourceNotFoundException` (404), `ForbiddenException` (403), `BusinessRuleException` (422) e `ExternalIntegrationException`. O multipart do Spring usa os limites padrão (1 MB), sem tratamento próprio.
- No frontend, `backendFetch` lê o corpo como texto e tenta JSON: não serve para conteúdo binário. As rotas do BFF usam `authenticatedFetch`, que renova a sessão e repete a chamada uma vez. O `proxy.ts` não intercepta `/api`.
- O `UserAvatar` de `features/auth` só mostra iniciais. O `ConfirmDialog` compartilhado já existe.
- A máquina desta change não tem Docker. Os testes `*IT` sobem PostgreSQL por Testcontainers e não rodam aqui.

## Goals / Non-Goals

**Goals:**

- Uma única base de arquivos que as telas usam só registrando o seu tipo de dono.
- Permissão de arquivo sempre derivada do registro dono, com `404` indistinguível (`RG-12`, `RG-13`).
- `RG-16` validado no backend pelo conteúdo e repetido no frontend com as mesmas mensagens.
- Navegador sem acesso ao MinIO, e domínio sem acesso ao SDK.
- Testes unitários e do frontend executáveis sem Docker.

**Non-Goals:**

- Ligar os componentes às telas e registrar os donos da `T11` e das fases seguintes.
- Miniaturas, recorte, conversão de imagem e antivírus.
- Histórico de arquivos removidos.

## Decisions

### 1. Módulo `files` com porta de storage

O módulo `files` segue o padrão dos outros módulos (`domain`, `application`, `infrastructure`, `web`). A aplicação depende da interface `FileStorage` (`put`, `open`, `delete`), e `MinioFileStorage` em `infrastructure` é a única classe que importa o SDK. Os testes usam uma implementação em memória.

**Alternativa rejeitada:** chamar o SDK direto do serviço. Prende o domínio ao MinIO, contraria a seção 12 e impede testar sem o MinIO.

### 2. SDK oficial do MinIO

`io.minio:minio` é a dependência do storage. É menor que o AWS SDK v2 e cobre o que a base precisa (bucket, put, get, remove).

**Alternativa rejeitada:** AWS SDK v2 S3. Também funciona com MinIO, mas é mais pesado, e a troca de provedor já fica isolada pela porta.

### 3. Tabela `files` com dono polimórfico

```text
files
  id             uuid PK
  owner_type     varchar(40)   tipo do dono, por exemplo STUDENT_PHOTO
  owner_id       uuid          id do registro dono
  original_name  varchar(255)
  content_type   varchar(100)  tipo detectado pelo conteúdo
  size_bytes     bigint        > 0
  storage_key    varchar(100)  único, gerado pelo backend
  uploaded_by    uuid FK users
  uploaded_at    timestamptz
  idx_files_owner_type_owner_id
```

Não há FK para o dono, porque o dono pode estar em tabelas diferentes. A chave no storage é gerada pelo backend (`<owner_type>/<uuid>`) e nunca usa o nome enviado pelo usuário.

**Alternativa rejeitada:** uma tabela de arquivos por tipo de dono, ou uma coluna `photo_file_id` em `students`. Dá FK real, mas cada tela repetiria tabela, limites e download, que é o problema da issue.

### 4. Política por tipo de dono

Cada tipo de dono é um bean que implementa `FileOwnerPolicy`:

```text
FileOwnerPolicy
  type()                    STUDENT_PHOTO
  kind()                    PHOTO ou ATTACHMENT
  canView(user, ownerId)    quem lista e baixa
  canManage(user, ownerId)  quem envia e remove
```

Um registro de políticas resolve o tipo informado. Tipo desconhecido vira `404`. O módulo dono implementa a política, então a dependência vai de `students` para `files.application`, nunca ao contrário. A política `STUDENT_PHOTO` usa `canView` da visibilidade de alunos, e `canManage` exige ver o aluno e ter `STUDENTS_UPDATE`.

Ordem das checagens: sem `canView` responde `404`. Com `canView` e sem `canManage`, a operação de escrita responde `403`.

**Alternativa rejeitada:** guardar uma ACL por arquivo. Duplica a regra do registro e deixa o arquivo visível depois que a visibilidade do registro muda, como no caso do professor que perde a turma.

### 5. `RG-16` em um só lugar no backend

`FileKind` carrega a regra de cada tipo:

| Tipo | Formatos | Tamanho | Quantidade por dono | Ao passar da quantidade |
| --- | --- | --- | --- | --- |
| `PHOTO` | JPG, PNG | 5 MB | 1 | substitui a atual |
| `ATTACHMENT` | PDF, JPG, PNG | 10 MB | 5 | recusa |

O formato é detectado pelos bytes iniciais (assinatura de PDF, JPEG e PNG), sem biblioteca nova. O tipo declarado pelo navegador e a extensão não decidem nada. As mensagens são as dos PRDs: a da foto vem de `T07`, a do anexo fora das regras vem de `T11`. A mensagem de limite de quantidade vem da política do dono, porque o PRD da `T11` fala em "seção". Sem mensagem própria, vale "Cada registro aceita até 5 anexos. Remova um anexo para enviar outro."

O multipart do Spring fica em 11 MB por arquivo e por requisição, para o serviço receber arquivos um pouco acima do limite e devolver a mensagem do PRD. Acima disso, `MaxUploadSizeExceededException` vira `413` em `ProblemDetail` com mensagem genérica de tamanho.

**Alternativa rejeitada:** confiar no `Content-Type` do multipart. Ele é controlado pelo cliente e deixa passar qualquer conteúdo com nome `.png`.

### 6. Endpoints genéricos por dono

```text
GET    /files?ownerType=&ownerId=      lista os arquivos do dono, mais recentes primeiro
POST   /files?ownerType=&ownerId=      multipart, campo file; 201 com os dados do arquivo
GET    /files/{id}/content             conteúdo, Content-Disposition inline com o nome original
DELETE /files/{id}                     204
```

A resposta de dados traz `id`, `name`, `contentType`, `sizeBytes`, `uploadedAt` e `uploadedByName`. O conteúdo vai com `Cache-Control: private, no-store` e `X-Content-Type-Options: nosniff`.

**Alternativa rejeitada:** rotas aninhadas por tela (`/students/{id}/photo`). Ficam mais legíveis por tela, mas cada tela repetiria envio, download e remoção. As telas podem criar atalhos depois, se o contrato pedir.

### 7. Ordem de gravação e consistência

- **Envio:** valida, trava o dono, confere a quantidade, grava no storage e insere a linha na mesma transação. Se a inserção falhar, apaga o objeto, com o melhor esforço possível. Na troca de foto, a linha antiga sai na mesma transação e o objeto antigo é apagado depois do commit.
- **Remoção:** apaga a linha e, depois do commit, apaga o objeto. Falha do storage nessa etapa é registrada no log com a chave e não volta para o usuário.
- **Concorrência:** `pg_advisory_xact_lock` na chave do dono serializa os envios do mesmo registro, para dois envios não passarem juntos do limite de 5.

O upload no storage acontece dentro da transação, o que contraria a orientação de não segurar transação durante operação externa. Fica assim porque o arquivo tem no máximo 10 MB e o lock precisa cobrir a contagem e a inserção.

**Alternativa rejeitada:** gravar a linha primeiro, com estado "pendente", e o objeto depois. Exige job de limpeza e um estado a mais, sem ganho nesse volume.

### 8. Variáveis de ambiente

```text
STORAGE_ENDPOINT    http://minio:9000
STORAGE_ACCESS_KEY
STORAGE_SECRET_KEY
STORAGE_BUCKET      psif-files
```

Nos composes, `STORAGE_ACCESS_KEY` e `STORAGE_SECRET_KEY` assumem por padrão `MINIO_ROOT_USER` e `MINIO_ROOT_PASSWORD`. No `.env.example` ficam sem valor. O backend cria o bucket na inicialização se ele não existir, e o bucket não recebe política pública.

**Alternativa rejeitada:** criar um usuário de serviço no MinIO com um contêiner de inicialização. É mais seguro, mas acrescenta um serviço e um passo de operação. Fica registrado como evolução.

### 9. BFF

As rotas ficam em `app/api/files`:

```text
GET    /api/files?ownerType=&ownerId=
POST   /api/files?ownerType=&ownerId=
GET    /api/files/[id]/content
DELETE /api/files/[id]
```

Um novo `backendStream` em `shared/lib/api` faz a chamada autenticada e devolve a `Response` crua do backend, sem ler o corpo. O download repassa o corpo e só os cabeçalhos `Content-Type`, `Content-Length`, `Content-Disposition`, `Cache-Control` e `X-Content-Type-Options`. No envio, o BFF lê o `FormData` em memória (até 11 MB), para poder reenviar uma vez se a sessão for renovada. Erros do backend passam por `problemResponse`, e `404` continua `404`.

**Alternativa rejeitada:** URL pré-assinada do MinIO. Expõe o endereço do storage ao navegador, o que o critério de aceite proíbe.

### 10. Componentes

Ficam em `features/files`:

- `PhotoUpload`: mostra a foto atual ou as iniciais, abre o seletor, valida, mostra o preview por `URL.createObjectURL` e envia. Recebe dono, nome da pessoa e `canManage`.
- `AttachmentList`: lista (nome, tamanho e data, §11.2), botão "Adicionar anexo" (§8.5) com a regra de envio visível, abrir em nova aba por `/api/files/{id}/content` e remover com `ConfirmDialog`. A mensagem de confirmação é passada pela tela, com padrão genérico.
- `Avatar`: vai para `shared/components`, com tamanhos do design system (§12.1), imagem com `alt` do nome e volta às iniciais em `onError`. O `UserAvatar` atual passa a usar esse componente.

As regras de `RG-16` do frontend ficam em `features/files/constants/file-rules.ts`, com as mesmas mensagens do backend. Os dados vêm por TanStack Query, com chaves por dono, e as mutações invalidam a lista.

**Alternativa rejeitada:** buscar as regras em um endpoint do backend (o §8.5 diz que os valores vêm do backend). Acrescenta uma requisição e um estado de carregamento em todo envio, para valores que só mudam com o PRD. Se a divergência virar problema, o endpoint entra depois sem mudar os componentes.

### 11. Testes sem Docker

- Unitários (rodam aqui): `FileKind` e detecção de formato, `FileService` com storage em memória e repositório simulado (limites, troca da foto, ordem das checagens 404/403, limpeza em falha), política `STUDENT_PHOTO`, tratamento de `413`.
- Integração (escritos, rodam com Docker): migration da tabela, fluxo HTTP completo com PostgreSQL, `404` de quem não vê, concorrência do limite e `MinioFileStorage` com o contêiner do MinIO no Testcontainers.
- Frontend: Vitest nas regras, nas rotas do BFF (com `fetch` simulado) e no fallback do avatar.

## Risks / Trade-offs

- **ITs não executados nesta máquina** → o PR lista o que rodou e o que não rodou, e um integrante com Docker executa `./mvnw verify` antes do merge.
- **Objeto órfão no storage** (falha ao apagar) → log com a chave, e a chave nunca é reaproveitada. A limpeza periódica fica para quando houver volume.
- **Regras de `RG-16` duplicadas no frontend** → as mensagens ficam em um arquivo só de cada lado, e um teste de cada lado confere os textos do PRD.
- **Credencial root do MinIO no backend** → é aceitável na fase 1, porque o MinIO não é exposto fora da rede. O usuário de serviço fica registrado como evolução.
- **Upload dentro da transação** → o limite de 10 MB e a rede interna mantêm a transação curta. O lock é por dono, então não bloqueia outros registros.
- **Política de dono não registrada pela tela** → tipo desconhecido responde `404`, falhando fechado.

## Open Questions

- **Mensagem de limite para donos das fases 3 e 4**: o PRD só define a da `T11`. Cada tela deve informar a sua ao registrar a política.
- **Quem pode ver a foto na `T19`**: a política atual segue a visibilidade de alunos. Se a `T19` mostrar fotos fora desse escopo, a política precisa mudar.
