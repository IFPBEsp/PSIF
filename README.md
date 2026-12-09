# Inclusion of Diversity

## Contexto

O Inclusion of Diversity é um sistema de apoio ao atendimento psicopedagógico do IFPB Campus Esperança.
O projeto reúne em um só lugar o acompanhamento dos alunos com necessidades específicas e a agenda de reuniões e atendimentos.
Alunos e responsáveis acompanham o atendimento e pedem reuniões, e os professores recebem as orientações para lidar com cada aluno.
O objetivo é tornar o atendimento psicopedagógico mais prático, organizado e próximo de quem é atendido.

## Stack

Backend em Spring Boot (Java 21) com PostgreSQL, frontend em Next.js (que também atua como BFF), MinIO para arquivos e Caddy como entrada pública em produção.

A documentação está em `docs/` (comece por `docs/AGENTS.md`) e os PRDs de cada tela em `docs/prds/prd-indice.md`.

## Estrutura

```text
backend/                 API Spring Boot, migrations e testes
frontend/                Aplicação Next.js e BFF
docs/                    Documentação de referência e PRDs
openspec/                Especificações e mudanças do OpenSpec
.agents/skills/          Skills de agente usadas no projeto
skills-lock.json         Skills de agente de terceiros e a origem de cada uma
docker-compose.dev.yml   Ambiente de desenvolvimento
docker-compose.prod.yml  Ambiente de produção
Caddyfile                Proxy reverso e HTTPS em produção
.env.example             Modelo das variáveis de ambiente
```

## Pré-requisitos

- Docker com Compose 2.25 ou mais recente, para rodar o ambiente.
- Para desenvolver e validar fora dos containers: Java 21, Node.js 24 com Corepack, `git` e `curl`.
- CLI do OpenSpec, usado pelas skills: `npm install -g @fission-ai/openspec@2`.

O frontend usa só pnpm (`npm install` e `yarn` falham de propósito). Habilite com `corepack enable pnpm`.

## Configuração

Crie o `.env` a partir do modelo:

```bash
cp .env.example .env
```

Preencha `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `MINIO_ROOT_USER` e `MINIO_ROOT_PASSWORD` (a senha do MinIO precisa ter pelo menos 8 caracteres). O significado de cada variável está na seção 4 de `docs/foundation/contracts.md`.

As variáveis `AUTH_*` também têm papel no ambiente:

| Variável | Uso |
| --- | --- |
| `AUTH_JWT_SECRET` | segredo HS256 do token de acesso, com no mínimo 32 bytes. Em dev o Compose usa `chave-de-desenvolvimento-com-32-bytes` quando ela está vazia; fora de dev é obrigatória. |
| `AUTH_INITIAL_ADMIN_NAME`, `AUTH_INITIAL_ADMIN_EMAIL`, `AUTH_INITIAL_ADMIN_PASSWORD`, `AUTH_INITIAL_ADMIN_JOB_TITLE` | criam a primeira conta Psicopedagoga quando ainda não existe nenhuma. O e-mail precisa terminar com `@ifpb.edu.br` e a senha segue a regra de senha do cadastro. |
| `AUTH_ACCESS_COOKIE_NAME`, `AUTH_REFRESH_COOKIE_NAME` | nomes dos cookies `httpOnly` de acesso e renovação usados pelo BFF. |

## Desenvolvimento

Suba o ambiente:

```bash
docker compose --env-file .env -f docker-compose.dev.yml up --build --watch
```

O watch recarrega o frontend e o backend ao editar o código; `Ctrl+C` para o ambiente. Detalhes em `docs/deployment/docker.md`.

A primeira subida do backend pode levar alguns minutos, porque o Maven baixa as dependências. Acompanhe o estado e os logs:

```bash
docker compose -f docker-compose.dev.yml ps
docker compose -f docker-compose.dev.yml logs -f backend
```

Endereços em dev:

- Aplicação: `http://localhost:3000`
- Login de desenvolvimento: `http://localhost:3000/dev-login`
- API: `http://localhost:8080`
- Health do backend: `http://localhost:8080/actuator/health`
- Especificação OpenAPI: `http://localhost:8080/v3/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui.html` (só no perfil dev)
- Console do MinIO: `http://localhost:9001`
- PostgreSQL: `localhost:5432`

Pare o ambiente:

```bash
docker compose -f docker-compose.dev.yml down
```

`down -v` apaga os volumes e, portanto, os dados do banco e do MinIO.

### Dados de teste

Em dev, o backend sobe com dados de exemplo: usuários de cada perfil, cursos, turmas, professores, alunos, responsáveis e dificuldades. Esses dados só são criados no perfil `dev` e nunca vão para produção.

Todos os usuários de teste usam a senha `Senha@123`. Alguns para começar:

| Perfil | E-mail |
| --- | --- |
| Psicopedagoga | `psicopedagoga@ifpb.edu.br` |
| Professor | `prof.matematica@ifpb.edu.br` |
| Aluno | `joao.silva@academico.ifpb.edu.br` |
| Responsável (com dois alunos) | `maria.silva@email.com` |

A lista completa está em `backend/src/main/resources/db/changelog/changes/014_seed_dev_data.sql`.

No perfil `dev` existe um login sem senha para essas contas, em `http://localhost:3000/dev-login`: escolha a conta e a sessão é criada pelo fluxo real de autenticação. Por baixo, o frontend chama `GET /auth/dev-users` e `POST /auth/dev-login`, endpoints que só são registrados no perfil `dev`. Fora dele, ambos respondem 404, e o login normal continua em `/login`.

Para voltar aos dados iniciais, apague os volumes e suba de novo:

```bash
docker compose -f docker-compose.dev.yml down -v
docker compose --env-file .env -f docker-compose.dev.yml up -d --build
```

### Backend fora do Docker

Suba só o banco e aponte o datasource para `localhost`:

```bash
docker compose --env-file .env -f docker-compose.dev.yml up -d --wait postgres
set -a; . ./.env; set +a
cd backend
SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/${POSTGRES_DB}" ./mvnw spring-boot:run
```

### Frontend fora do Docker

Suba apenas o backend e o banco:

```bash
docker compose --env-file .env -f docker-compose.dev.yml up -d --build backend
```

Em `frontend/`, copie `.env.example` para `.env.local` (ele já vem com `API_INTERNAL_URL=http://localhost:8080`) e inicie o frontend:

```bash
cd frontend
cp .env.example .env.local
pnpm install
pnpm dev
```

## Produção

O deploy usa o `docker-compose.prod.yml`, com o Caddy cuidando do HTTPS. O passo a passo está nas seções 8 e 9 de `docs/deployment/docker.md`.

## Client da API

Com o backend em dev rodando, gere o client em `frontend/`:

```bash
cd frontend
pnpm api:generate
```

O código gerado fica em `frontend/src/generated/api` e não se edita à mão.

## Testes e qualidade

No backend, em `backend/`:

```bash
./mvnw verify
```

Os testes de integração usam Testcontainers e precisam de Docker.

No frontend, em `frontend/`:

```bash
pnpm lint
pnpm typecheck
pnpm test
pnpm format:check
```

`pnpm format` aplica a formatação do Prettier.
