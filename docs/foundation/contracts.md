# Contratos da fundação

Acordos entre backend, frontend e deployment para integrar as três frentes no Compose sem conflito de nomes, portas, URLs e variáveis.

---

## 1. Serviços e portas

Cada serviço é encontrado na rede Docker pelo nome abaixo (o contrato não fixa `container_name`) e escuta na mesma porta dentro do container e, em dev, no host.

| Serviço | Papel | Porta | Publicada em dev |
| --- | --- | --- | --- |
| `caddy` | Entrada pública: reverse proxy, HTTPS e roteamento para `frontend` e `backend` | `80` e `443` | não, só roda em produção |
| `frontend` | Aplicação Next.js dos usuários, que também atua como BFF | `3000` | sim |
| `backend` | API Spring Boot com as regras de negócio | `8080` | sim |
| `postgres` | Banco relacional | `5432` | sim |
| `minio` | Armazenamento de arquivos | `9000` (API) e `9001` (console) | sim |

Em produção, só o `caddy` publica portas; os demais ficam na rede interna.

## 2. URLs

Entre containers, use o nome do serviço, nunca `localhost` (que, dentro de um container, é o próprio container):

- `frontend` → `backend`: `http://backend:8080`
- `backend` → `postgres`: `postgres:5432`
- `backend` → `minio`: `http://minio:9000`
- `caddy` → `frontend`: `http://frontend:3000`
- `caddy` → `backend`: `http://backend:8080`

URLs públicas:

- Dev: `http://localhost:3000` (aplicação) e `http://localhost:8080` (API).
- Produção: `APP_DOMAIN` → `frontend` e `API_DOMAIN` → `backend`, via `caddy` com HTTPS. Domínios reais ainda não definidos.

## 3. BFF

Em fluxos autenticados, o navegador não chama o `backend`: chama o `frontend` em caminhos relativos sob `/api` (mesma origem), e o Next.js repassa ao `backend` por `API_INTERNAL_URL`. O domínio público da API atende integrações e outros sistemas.

`/api` no `frontend` é reservado aos Route Handlers. O `backend` não usa prefixo `/api`: o BFF traduz `/api/products` para `${API_INTERNAL_URL}/products`.

## 4. Variáveis de ambiente

Nomes em UPPER_SNAKE_CASE com prefixo do grupo. `NEXT_PUBLIC_` só para o que o navegador pode ver, pois o Next.js as embute no bundle do cliente; das abaixo, só `NEXT_PUBLIC_APP_URL` é visível.

| Variável | Uso |
| --- | --- |
| `APP_ENV` | Ambiente (`dev` ou `production`); perfil do Spring no `backend` |
| `NEXT_PUBLIC_APP_URL` | URL pública da aplicação |
| `API_INTERNAL_URL` | URL do `backend` usada pelo BFF e pelo Orval ao gerar o client |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | Nome, usuário e senha do banco; lidas pelo `backend` diretamente no datasource |
| `AUTH_JWT_SECRET` | Segredo HS256 do token de acesso; obrigatório fora de `dev`, com no mínimo 32 bytes |
| `AUTH_INITIAL_ADMIN_NAME`, `AUTH_INITIAL_ADMIN_EMAIL`, `AUTH_INITIAL_ADMIN_PASSWORD`, `AUTH_INITIAL_ADMIN_JOB_TITLE` | Dados da primeira conta Psicopedagoga criada na implantação (`RG-27`); usados uma única vez |
| `AUTH_ACCESS_COOKIE_NAME`, `AUTH_REFRESH_COOKIE_NAME` | Nomes dos cookies `httpOnly` de acesso e renovação, lidos pelo BFF |
| `AUTH_SESSION_HINT_COOKIE_NAME`, `AUTH_SELECTED_STUDENT_COOKIE_NAME` | Nomes dos cookies `httpOnly` de sessão anterior e de aluno escolhido, lidos pelo BFF (seção 4.1) |
| `MINIO_ROOT_USER`, `MINIO_ROOT_PASSWORD` | Usuário e senha do administrador do MinIO |
| `STORAGE_ENDPOINT`, `STORAGE_BUCKET` | Endereço interno do MinIO e bucket privado dos arquivos, lidos pelo `backend`; padrão `http://minio:9000` e `psif-files` |
| `STORAGE_ACCESS_KEY`, `STORAGE_SECRET_KEY` | Credenciais do `backend` no MinIO; nos composes, o padrão é `MINIO_ROOT_USER` e `MINIO_ROOT_PASSWORD` |
| `APP_DOMAIN`, `API_DOMAIN` | Domínios públicos da aplicação e da API em produção |

- `.env.example` da raiz: todas as variáveis, sem valores secretos; toda variável nova entra nele. O `backend` usa este.
- `.env.example` do `frontend`: só as variáveis que o `frontend` lê.
- `.env`: valores reais, fora do Git.
- `AUTH_JWT_SECRET` e `AUTH_INITIAL_ADMIN_*` entram no `.env.example` sem valor; as variáveis `AUTH_*_COOKIE_NAME` entram com o valor padrão.
- `STORAGE_*` entram no `.env.example` sem valor. Só o `backend` fala com o MinIO; o navegador baixa e envia arquivos pelo BFF (`/api/files`).

### 4.1 Cookies da sessão

Todos são `httpOnly`, `SameSite=Lax`, `path=/` e `Secure` em produção. Só o BFF os lê e escreve.

| Cookie (nome padrão) | Validade | Conteúdo e regras |
| --- | --- | --- |
| `psif_access_token` | a do token de acesso | Token de acesso do `backend` |
| `psif_refresh_token` | a do token de renovação | Token de renovação do `backend` |
| `psif_session_hint` | 30 dias | Marca que o navegador já teve sessão, para mostrar "Sessão encerrada" em vez de mandar direto ao login. Gravado no login e em cada renovação; apagado no Sair |
| `psif_selected_student` | 2x a validade padrão do token de renovação (4 horas) | Aluno escolhido pelo responsável, no formato `userId.studentId`. Só vale se `userId` for o usuário da sessão e o aluno estiver na lista dele. Renovado junto com a sessão. No login, é mantido quando a requisição traz um `next` seguro (o responsável volta à tela em que estava) e apagado sem ele. Apagado no Sair |

## 5. Healthchecks

Um serviço só está disponível quando saudável, não apenas iniciado. Ordem numa instalação nova:

```text
postgres saudável → backend conecta → migrations executadas → backend saudável → aplicação disponível
```

| Serviço | Verificação | Saudável quando |
| --- | --- | --- |
| `backend` | `GET /actuator/health` na `8080` (Spring Boot Actuator, só esse endpoint exposto) | Migrations concluídas e aceita requisições |
| `frontend` | `GET /api/health` na `3000` | Responde HTTP, sem consultar o `backend` |
| `postgres` | Conexão na `5432` | Aceita conexões |
| `minio` | `GET /minio/health/live` na `9000` | Responde |
| `caddy` | Sem healthcheck na fundação | |

## 6. OpenAPI

O `backend` publica a especificação em `/v3/api-docs` (padrão do springdoc-openapi). Em dev, o `frontend` a lê do `backend` em execução para gerar o client da API.

O client gerado fica em `frontend/src/generated/api`, versionado no Git. Para regerar, suba o `backend` em dev e rode:

```bash
cd frontend
pnpm api:generate
```

O Orval lê a especificação em `${API_INTERNAL_URL}/v3/api-docs` e usa `http://localhost:8080` quando a variável não está no ambiente. Ele não lê o `.env`: para outra URL, exporte a variável no próprio comando. A mudança de contrato no `backend` e o client regerado vão no mesmo commit.

As funções geradas chamam o `backend` pelo `orvalMutator` (`frontend/src/shared/lib/api/orval-mutator.ts`), que passa pelo `backendFetch` e é server-only: importar uma delas num Client Component quebra o `next build`. No cliente, use apenas os tipos de `@/generated/api/schemas`.
