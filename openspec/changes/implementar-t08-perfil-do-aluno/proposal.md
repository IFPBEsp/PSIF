# Proposal

## Why

O perfil reúne o que cada perfil de usuário pode ver de um aluno e é onde as fases seguintes acrescentam abas. A ficha do aluno também é a primeira impressão do sistema e define a versão impressa das próximas (`RG-30`). Esta change entrega a `T08` na parte da fase 1 (issue #59, `docs/prds/prd-t08-perfil-do-aluno.md`).

## What Changes

- Criar no backend a consulta do perfil do aluno, com uma resposta própria para cada perfil. O que a pessoa não pode ver não vai na resposta (`RN-07`, `RN-08` e 7.1.1).
- Criar a tela do perfil em `/students/[id]` e em `/profile` ("Meu perfil" para o aluno e "Perfil do aluno" para o responsável), com cabeçalho em todas as abas e abas em rotas próprias.
- Entregar a aba "Dados pessoais e escolares" para os quatro perfis.
- Mudar o acesso à rota `/students/[id]`: aluno e responsável deixam de ver "Acesso negado", e a visibilidade do backend decide entre o perfil e "Não encontrado" (seção 6.4 do PRD).
- Criar a versão impressa padrão, sem nada específico de aluno, e a ficha do aluno sobre ela.
- Registrar cada impressão da ficha com quem imprimiu, quando e o quê (`RN-14`).
- Mostrar no menu os itens "Meu perfil" e "Perfil do aluno".

### Fora de escopo (não objetivos)

- Abas e ações das fases 2 a 4 (seção 6.5 do PRD).
- Conteúdo e rotas de Características e Orientações (#60).
- Mostrar a ação "Editar" antes da entrega da `T07` (#56), por causa da `RN-04`.
- Lista de alunos (`T06`). Até ela ser entregue, a psicopedagoga e o professor abrem o perfil pelo endereço.
- Tela para consultar as impressões registradas. O PRD não pede.

## Capabilities

### New Capabilities

- `perfil-aluno`: cabeçalho, abas, ações e dados do aluno conforme o perfil de quem abre.
- `impressao-documentos`: versão impressa padrão e registro das impressões de documentos preenchidos.

### Modified Capabilities

Nenhuma. A `visibilidade-alunos` é usada como está.

## Impact

- **Backend**: consulta, serviço e controller do perfil no módulo `students`, novo módulo `printing` e migration `019`.
- **Frontend**: feature `student-profile`, peças de impressão em `shared`, rotas em `students/[id]` e `profile`, menu, regra de acesso da rota e client gerado de novo.
- **Dependências**: o aviso "Ficha enviada para impressão." usa o componente de aviso da #71 e entra depois do merge dela. A #71 também muda `navigation.config.ts`, então pode haver conflito nesse arquivo.
- **Validação**: os testes `*IT` e a geração do client precisam do Docker aberto.
