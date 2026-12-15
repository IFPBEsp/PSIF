# Proposal

## Why

A foto do aluno é enviada na `T07` e aparece na `T02`, `T04`, `T06`, `T08` e `T19`. A `T11` tem anexos que só podem ser vistos por quem vê a seção, e as fases 3 e 4 trazem muitos outros anexos. Sem uma base comum, cada tela trataria upload, limites e permissão de download do seu jeito, e um anexo poderia ficar visível para quem não deveria (`RG-12`). Esta change cria essa base antes das telas que dependem dela (issue #48).

## What Changes

- Criar no backend uma abstração de storage com implementação para o MinIO, sem que módulos de negócio dependam do SDK (seção 12 do backend).
- Criar a tabela de arquivos com o registro dono (tipo e id), nome original, tipo de conteúdo, tamanho, quem enviou e quando.
- Criar um contrato para cada tipo de registro dono dizer quem vê e quem gerencia os seus arquivos, e registrar o primeiro tipo: a foto do aluno, que segue a visibilidade de alunos.
- Expor endpoints de envio, listagem, download e remoção. O download verifica a visibilidade do registro dono e responde `404` "Não encontrado" para quem não vê o registro, mesmo com o endereço direto (`RG-12`, `RG-13`).
- Validar no backend os limites de `RG-16`, com as mensagens dos PRDs: foto JPG ou PNG com até 5 MB, uma por aluno; anexo PDF, JPG ou PNG com até 10 MB e até 5 por registro. O tipo é conferido pelo conteúdo do arquivo, não só pela extensão.
- Trocar a foto substitui a anterior. Remover um anexo ou trocar a foto apaga o arquivo do banco e do MinIO.
- Criar no BFF as rotas de envio, listagem, download e remoção. O navegador nunca recebe o endereço do MinIO.
- Criar no frontend os componentes de envio de foto com preview, de lista de anexos (adicionar, abrir, remover com confirmação) e de avatar com foto ou iniciais, com as mesmas validações de `RG-16`.
- Declarar as variáveis de conexão do backend com o MinIO no `.env.example`, sem valores, e nos composes.

### Fora de escopo (não objetivos)

- Usar a foto e os anexos em cada tela. Cada tela (`T04`, `T06`, `T07`, `T08`, `T11` e outras) liga os componentes ao seu registro e registra o seu tipo de dono.
- Os tipos de dono da `T11` e das fases seguintes: os registros ainda não existem no banco.
- Miniaturas, recorte da foto e conversão de imagens.
- Busca dentro do conteúdo dos arquivos (fase 5).
- Histórico ou lixeira de arquivos removidos.
- Antivírus e verificação de conteúdo malicioso além do tipo do arquivo.

## Capabilities

### New Capabilities

- `armazenamento-arquivos`: guarda, lista, serve e remove arquivos de um registro dono, com permissão herdada do registro, limites de `RG-16` e acesso ao storage só pelo backend.
- `componentes-arquivos`: envio de foto com preview, lista de anexos e avatar com iniciais no frontend, com validação de `RG-16` antes do envio e acesso pelo BFF.

### Modified Capabilities

Nenhuma. A `visibilidade-alunos` é usada como está.

## Impact

- **Backend**: novo módulo `files` (domínio, aplicação, infraestrutura MinIO e web), política da foto no módulo `students`, migration da tabela de arquivos, dependência do SDK do MinIO, limites de multipart e novas propriedades de storage.
- **Frontend**: rotas do BFF em `app/api/files`, cliente para respostas binárias, feature `files` com os componentes e um avatar compartilhado que substitui o `UserAvatar` atual.
- **Infra e contratos**: variáveis `STORAGE_*` no `.env.example` e nos dois composes, atualização de `docs/foundation/contracts.md`, regeneração do client Orval.
- **Validação**: sem Docker na máquina de desenvolvimento desta change, os testes de integração (`*IT`) são escritos, mas executados por quem tiver Docker antes do merge. Os testes unitários e os do frontend rodam localmente.
