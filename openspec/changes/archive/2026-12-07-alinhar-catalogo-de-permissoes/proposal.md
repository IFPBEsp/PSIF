# Proposal

## Why

O backend e o frontend usam identificadores e concessões por perfil diferentes do contrato de permissões aprovado para a fase 1. Essa divergência faz `/auth/me` expor permissões que as próximas trilhas não reconhecem e pode liberar ou ocultar funcionalidades incorretamente.

## What Changes

- **BREAKING**: adotar os 33 identificadores de permissão e sua distribuição por perfil definidos no contrato aprovado da fase 1 para backend, frontend e documentação.
- Ajustar a proteção de redefinição de senha para usar `USERS_RESET_PASSWORD`.
- Atualizar a navegação, verificações de acesso e testes para os identificadores e concessões do contrato.
- Registrar na especificação de autorização o catálogo e as concessões de perfil definidos para esta entrega.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `autorizacao-permissoes`: explicitar os identificadores estáveis do catálogo aprovado para a fase 1 e as concessões definidas para cada perfil.

## Impact

- Backend: catálogo `Permission`, matriz `RolePermissions`, autoridades de sessão e endpoint de redefinição de credenciais.
- Frontend: configuração de navegação, verificações por permissão e testes.
- Contrato: valores de `permissions` em `GET /auth/me` mudam para os identificadores aprovados para a fase 1; o formato da resposta permanece uma lista de strings.
- Documentação: spec de autorização. A matriz geral do PRD cobre telas de fases futuras e não será reescrita nesta mudança.

Fora de escopo: alterar endpoints ou o formato estrutural de `/auth/me`, criar permissões além das 33 aprovadas para a fase 1 ou mudar regras de visibilidade dos dados dos alunos.
