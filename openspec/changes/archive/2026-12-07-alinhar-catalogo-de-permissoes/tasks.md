# Tasks

## 1. Catálogo e autorização no backend

- [x] 1.1 Substituir os identificadores de `Permission` pelos 33 definidos na spec delta e atualizar `RolePermissions` com os conjuntos exatos de cada perfil; verificar a matriz completa em `RolePermissionsTest`.
- [x] 1.2 Atualizar testes de identidade e fixtures de segurança para os novos conjuntos, incluindo a garantia de que `/auth/me` não devolve permissões fora do contrato; verificar `AuthControllerIT`, `SessionSecurityIT` e testes de domínio.
- [x] 1.3 Trocar a autoridade da redefinição de senha e sua descrição OpenAPI para `USERS_RESET_PASSWORD`; verificar sucesso da Psicopedagoga e resposta `403` para perfil sem permissão nos testes de integração de credenciais.

## 2. Consumidores do frontend

- [x] 2.1 Atualizar permissões da navegação e fixtures/assertivas dos testes para os identificadores e concessões do contrato da fase 1; verificar os testes da feature de autenticação e da navegação.
- [x] 2.2 Conferir que não restam referências de runtime a identificadores removidos e que o filtro de menu e as proteções de tela usam os nomes retornados por `/auth/me`; verificar por busca no frontend e pelos testes de acesso.

## 3. Validação integrada

- [x] 3.1 Executar `./mvnw verify` no backend e `pnpm lint`, `pnpm typecheck` e `pnpm test` no frontend; confirmar também que o contrato de `/auth/me` mantém `permissions` como lista de strings e contém somente os identificadores da spec.
