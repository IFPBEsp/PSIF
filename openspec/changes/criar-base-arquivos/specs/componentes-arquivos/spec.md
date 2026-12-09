## ADDED Requirements

### Requirement: Validação antes do envio
A interface SHALL validar tipo, tamanho e quantidade de `RG-16` antes de enviar o arquivo, mostrando a regra de envio antes da escolha e a mesma mensagem do PRD quando recusa. A validação da interface MUST NOT substituir a do backend.

#### Scenario: Regra visível antes do envio

- **WHEN** o usuário vê a área de envio de foto ou de anexo
- **THEN** a interface mostra os tipos aceitos e o tamanho máximo antes de qualquer erro

#### Scenario: Foto recusada na interface

- **WHEN** o usuário escolhe como foto um PDF ou uma imagem com mais de 5 MB
- **THEN** a interface não envia o arquivo e mostra "A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo."

#### Scenario: Anexo recusado na interface

- **WHEN** o usuário escolhe um anexo fora de PDF, JPG ou PNG, ou com mais de 10 MB
- **THEN** a interface não envia o arquivo e mostra "O anexo não foi aceito. Envie um PDF, JPG ou PNG com até 10 MB."

#### Scenario: Sexto anexo na interface

- **WHEN** a lista já tem 5 anexos
- **THEN** a interface não permite adicionar outro e mostra a mensagem de limite de anexos

#### Scenario: Recusa do backend

- **WHEN** a interface aceita o arquivo e o backend o recusa
- **THEN** a interface mostra a mensagem devolvida pelo backend

### Requirement: Envio de foto com preview
A interface SHALL oferecer um componente de envio de foto que mostra o preview da imagem escolhida e da foto atual, permite trocar a foto e envia pelo BFF.

#### Scenario: Preview da foto escolhida

- **WHEN** o usuário escolhe uma imagem válida
- **THEN** a interface mostra o preview da imagem antes de concluir o envio

#### Scenario: Troca da foto atual

- **WHEN** o registro já tem foto e o usuário envia outra
- **THEN** a interface passa a mostrar a nova foto

### Requirement: Lista de anexos
A interface SHALL oferecer um componente de lista de anexos com nome, tamanho e data de cada arquivo, ação de abrir, e, para quem gerencia o registro, as ações de adicionar e remover. Remover MUST pedir confirmação com o nome do arquivo e a consequência.

#### Scenario: Abrir anexo

- **WHEN** o usuário escolhe abrir um anexo
- **THEN** o arquivo abre pelo BFF, sem endereço do storage

#### Scenario: Remover anexo com confirmação

- **WHEN** quem gerencia o registro escolhe remover um anexo
- **THEN** a interface pede confirmação com o nome do arquivo e só remove depois de confirmar

#### Scenario: Usuário que só vê

- **WHEN** quem só vê o registro abre a lista de anexos
- **THEN** a interface mostra os anexos e a ação de abrir, sem adicionar nem remover

#### Scenario: Registro sem anexos

- **WHEN** o registro não tem anexos
- **THEN** a interface mostra o estado vazio da lista, com a ação de adicionar para quem gerencia

### Requirement: Avatar com foto ou iniciais
A interface SHALL oferecer um avatar que mostra a foto da pessoa quando existe, e um círculo com as iniciais do nome quando não existe ou quando a foto não carrega. O avatar MUST NOT aparecer como círculo vazio.

#### Scenario: Aluno sem foto

- **WHEN** o aluno não tem foto
- **THEN** o avatar mostra as iniciais do nome em um círculo

#### Scenario: Aluno com foto

- **WHEN** o aluno tem foto
- **THEN** o avatar mostra a foto pelo BFF, com o nome do aluno como texto alternativo

#### Scenario: Foto que não carrega

- **WHEN** o endereço da foto responde com erro
- **THEN** o avatar volta a mostrar as iniciais

### Requirement: Arquivos pelo BFF
O frontend SHALL enviar, listar, baixar e remover arquivos somente pelas rotas do BFF, que repassam a sessão ao backend. O navegador MUST NOT receber o endereço do backend interno nem do storage.

#### Scenario: Download pelo BFF

- **WHEN** o navegador pede o conteúdo de um arquivo ao BFF
- **THEN** o BFF repassa o conteúdo do backend com o tipo e o nome do arquivo, sem redirecionar

#### Scenario: Arquivo fora da visibilidade no BFF

- **WHEN** o backend responde "Não encontrado" para um arquivo
- **THEN** o BFF responde "Não encontrado" ao navegador

#### Scenario: Sessão renovada durante o envio

- **WHEN** o token de acesso expira durante um envio e a sessão ainda pode ser renovada
- **THEN** o BFF renova a sessão, reenvia o arquivo uma vez e atualiza os cookies
