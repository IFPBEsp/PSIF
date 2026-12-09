## ADDED Requirements

### Requirement: Arquivo pertence a um registro dono
O sistema SHALL guardar cada arquivo vinculado a um registro dono, identificado pelo tipo do dono e pelo id do registro, com nome original, tipo de conteúdo, tamanho, quem enviou e quando. O sistema MUST aceitar apenas tipos de dono registrados, e cada tipo de dono SHALL declarar se guarda uma foto ou anexos.

#### Scenario: Envio registra os dados do arquivo

- **WHEN** um usuário que gerencia o registro envia um arquivo válido para ele
- **THEN** o sistema guarda o conteúdo no storage e registra o dono, o nome original, o tipo, o tamanho, o autor e a data do envio

#### Scenario: Tipo de dono desconhecido

- **WHEN** um envio, uma listagem ou um download informa um tipo de dono que o sistema não registra
- **THEN** o sistema responde como registro não encontrado, sem gravar nada

### Requirement: Permissão herdada do registro dono
O sistema SHALL decidir quem lista e baixa um arquivo pela visibilidade do registro dono, e quem envia e remove pela permissão de gerenciar esse registro (`RG-12`). Quem não vê o registro MUST receber a mesma resposta "Não encontrado" de um arquivo inexistente (`RG-13`). Quem vê o registro mas não pode gerenciá-lo MUST receber "Acesso negado" ao tentar enviar ou remover.

#### Scenario: Usuário que vê o registro baixa o arquivo

- **WHEN** um usuário que vê o registro dono pede o conteúdo de um arquivo dele
- **THEN** o sistema entrega o conteúdo com o tipo e o nome originais

#### Scenario: Usuário que não vê o registro usa o endereço direto

- **WHEN** um usuário que não vê o registro dono pede o conteúdo de um arquivo pelo endereço direto
- **THEN** o sistema responde "Não encontrado", igual à resposta de um arquivo que não existe

#### Scenario: Professor que perdeu a turma

- **WHEN** um professor deixa de ter vínculo com a turma do aluno e pede a foto desse aluno
- **THEN** o sistema responde "Não encontrado"

#### Scenario: Listagem de registro que o usuário não vê

- **WHEN** um usuário lista os arquivos de um registro que não vê
- **THEN** o sistema responde "Não encontrado", sem revelar quantos arquivos existem

#### Scenario: Usuário que só vê tenta remover

- **WHEN** um usuário que vê o registro, mas não pode gerenciá-lo, tenta enviar ou remover um arquivo
- **THEN** o sistema responde "Acesso negado" e não altera nada

#### Scenario: Requisição sem sessão

- **WHEN** uma requisição sem sessão válida tenta listar, enviar, baixar ou remover um arquivo
- **THEN** o sistema responde "Não autenticado" e não altera nada

### Requirement: Limites de tipo e tamanho
O sistema SHALL aplicar os limites de `RG-16` no backend, independentemente do frontend: foto JPG ou PNG com até 5 MB; anexo PDF, JPG ou PNG com até 10 MB. O tipo MUST ser conferido pelo conteúdo do arquivo, e não só pela extensão ou pelo tipo declarado. Arquivo recusado MUST NOT ser gravado no storage nem no banco.

#### Scenario: Foto fora do formato ou do tamanho

- **WHEN** a foto enviada é um PDF ou tem mais de 5 MB
- **THEN** o sistema recusa com a mensagem "A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo."

#### Scenario: Anexo fora do formato ou do tamanho

- **WHEN** o anexo enviado não é PDF, JPG ou PNG, ou tem mais de 10 MB
- **THEN** o sistema recusa com a mensagem "O anexo não foi aceito. Envie um PDF, JPG ou PNG com até 10 MB."

#### Scenario: Extensão permitida com conteúdo diferente

- **WHEN** um arquivo chamado `foto.png` tem conteúdo de outro formato
- **THEN** o sistema recusa como arquivo fora do formato

#### Scenario: Arquivo vazio

- **WHEN** o arquivo enviado não tem conteúdo
- **THEN** o sistema recusa como arquivo fora do formato

#### Scenario: Envio acima do limite do servidor

- **WHEN** o corpo do envio passa do limite aceito pelo servidor
- **THEN** o sistema recusa com erro de tamanho em `ProblemDetail`, sem detalhe técnico

### Requirement: Quantidade de arquivos por registro
O sistema SHALL aceitar até 5 anexos por registro e uma foto por registro. O limite MUST valer também para envios simultâneos ao mesmo registro.

#### Scenario: Sexto anexo do mesmo registro

- **WHEN** um registro já tem 5 anexos e o usuário envia outro
- **THEN** o sistema recusa com a mensagem de limite de anexos e mantém os 5 existentes

#### Scenario: Envios simultâneos no limite

- **WHEN** um registro tem 4 anexos e dois envios chegam ao mesmo tempo
- **THEN** o sistema aceita um e recusa o outro pelo limite

#### Scenario: Troca da foto

- **WHEN** o aluno já tem foto e uma nova foto válida é enviada
- **THEN** a nova foto passa a ser a do aluno e a anterior é apagada do banco e do storage

### Requirement: Remoção apaga o arquivo
O sistema SHALL apagar de vez o arquivo removido, do banco e do storage. Depois da remoção, o arquivo MUST NOT aparecer na listagem nem ser baixado por ninguém.

#### Scenario: Remoção de anexo

- **WHEN** um usuário que gerencia o registro remove um anexo
- **THEN** o anexo some da listagem e o download dele responde "Não encontrado"

#### Scenario: Falha do storage ao apagar

- **WHEN** o registro do arquivo é apagado e o storage falha ao apagar o conteúdo
- **THEN** a remoção continua valendo para o usuário e a falha fica registrada no log para limpeza

### Requirement: Storage só pelo backend
O sistema SHALL servir o conteúdo dos arquivos pelo backend, e o navegador MUST NOT receber endereço, chave ou credencial do storage. Módulos de negócio MUST NOT depender do SDK do storage.

#### Scenario: Resposta de download

- **WHEN** um usuário baixa um arquivo
- **THEN** a resposta traz o conteúdo do arquivo, sem redirecionamento e sem endereço do storage

#### Scenario: Resposta de listagem e envio

- **WHEN** o sistema devolve os dados de um arquivo listado ou enviado
- **THEN** os dados trazem id, nome, tipo, tamanho, autor e data, sem endereço nem chave do storage

#### Scenario: Storage indisponível

- **WHEN** o storage não responde durante um envio ou download
- **THEN** o sistema responde com erro de integração em `ProblemDetail`, sem detalhe interno, e não deixa registro de arquivo sem conteúdo

### Requirement: Foto do aluno
O sistema SHALL registrar a foto do aluno como o primeiro tipo de dono: quem vê o aluno pela política de visibilidade de alunos vê a foto, e só quem pode alterar o cadastro do aluno envia ou troca a foto.

#### Scenario: Responsável vê a foto do aluno vinculado

- **WHEN** um responsável com acesso ao aluno pede a foto dele
- **THEN** o sistema entrega a foto

#### Scenario: Aluno tenta trocar a própria foto

- **WHEN** um aluno tenta enviar uma foto para o próprio cadastro
- **THEN** o sistema responde "Acesso negado"
