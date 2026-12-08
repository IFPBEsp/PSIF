# Design

## Context

Ver `proposal.md` para a motivação e `specs/autorizacao-permissoes/spec.md` para o catálogo normativo. Hoje o backend deriva autoridades do enum e do mapa estático por perfil; `/auth/me` devolve esses nomes como strings. O frontend compara as mesmas strings na navegação e nas verificações de acesso. A redefinição de senha exige atualmente `CREDENTIALS_RESET`.

## Goals / Non-Goals

**Goals:**

- Fazer backend e frontend consumirem exatamente os 33 identificadores e as concessões por perfil do contrato aprovado para a fase 1.
- Manter as permissões calculadas a partir do perfil em cada requisição, sem persistir permissões ou incluí-las no JWT.
- Atualizar a autorização da redefinição de senha para `USERS_RESET_PASSWORD`.

**Non-Goals:**

- Alterar o formato de `/auth/me`, as regras de visibilidade de alunos ou o mecanismo de sessão.
- Incorporar permissões de telas de fases futuras ao catálogo da fase 1.
- Reescrever a matriz completa do PRD, que cobre outras fases do produto.

## Decisions

### Manter catálogo e matriz estáticos no backend

Substituir os valores do enum e os conjuntos por perfil pelos identificadores e concessões da spec delta. O filtro de sessão já deriva as autoridades do perfil corrente em cada requisição, e `/auth/me` já serializa os identificadores do mesmo mapa.

**Alternativa rejeitada:** manter aliases antigos ou unir as permissões atuais às do contrato aprovado. Isso faria `/auth/me` continuar expondo valores fora do contrato e manteria permissões de fases futuras na fase 1.

### Tratar os nomes devolvidos como contrato compartilhado

Atualizar as referências de permissão do frontend para os novos identificadores e alinhar o endpoint de redefinição a `USERS_RESET_PASSWORD`. O corpo de `/auth/me` continua sendo `string[]`; muda o conteúdo, não sua estrutura.

**Alternativa rejeitada:** traduzir nomes apenas na interface. Isso deixaria backend, autorização de endpoints e futuras trilhas com contratos distintos.

### Implantar backend e frontend juntos

A mudança é incompatível com clientes que ainda verificam nomes antigos. Publicar os dois lados na mesma versão evita que a interface esconda itens válidos ou procure permissões que a API deixou de emitir. Não há dados de permissão persistidos nem migração de banco.

**Alternativa rejeitada:** manter temporariamente as duas listas na resposta. Isso viola a exigência de conjunto exato e perpetua a divergência.

## Risks / Trade-offs

- **Perfis perdem permissões existentes fora do catálogo de fase 1** → validar as concessões exatas da spec e atualizar todas as referências de navegação e autorização na mesma entrega.
- **Cliente frontend antigo não reconhece os novos nomes** → publicar frontend e backend juntos; rollback também deve reverter ambos.
- **Telas de fases futuras ainda não têm permissões neste catálogo** → adicioná-las em mudanças próprias quando seus contratos forem definidos, sem antecipar identificadores nesta entrega.

## Migration Plan

1. Atualizar o catálogo, a matriz, a autorização de redefinição e os consumidores do frontend em um único release.
2. Validar o conjunto de `/auth/me` por perfil e o bloqueio `403` para perfil sem permissão.
3. Em rollback, reverter frontend e backend em conjunto; não é necessária migração de dados.

## Open Questions

Nenhuma.
