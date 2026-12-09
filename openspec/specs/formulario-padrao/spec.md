# formulario-padrao Specification

## Purpose
Formulário das telas de cadastro: validação antes de enviar, erros do servidor no campo, falha sem perder o que foi digitado, aviso de alterações não salvas, campos de data, horário e telefone, senha provisória e Combobox com busca (RG-18, RG-24 e RG-29).

## Requirements
### Requirement: Validação no formulário
O formulário SHALL validar os campos antes de enviar, mostrar a mensagem de erro junto ao campo e levar o foco ao primeiro campo com erro.

#### Scenario: Campo inválido
- **WHEN** o usuário tenta salvar com o telefone "(83) 9999"
- **THEN** o formulário não envia e mostra "Informe o telefone com DDD, no formato (00) 00000-0000 ou (00) 0000-0000." abaixo do campo

### Requirement: Foco no campo
O campo focado SHALL marcar o campo inteiro, incluindo ícone e botões de dentro, e MUST usar a cor de erro quando o campo está inválido. Vale para clique e teclado.

#### Scenario: Campo com ícone
- **WHEN** o usuário foca o campo de senha provisória
- **THEN** o anel de foco envolve o cadeado, o texto e o botão de mostrar senha

#### Scenario: Campo inválido focado
- **WHEN** o foco vai para um campo com erro
- **THEN** o anel de foco aparece na cor de erro

### Requirement: Erros de campo do servidor
Quando o servidor recusa o envio com erros de campo, o formulário SHALL mostrar cada erro no campo correspondente. Erros que não correspondem a nenhum campo MUST aparecer como aviso geral do formulário.

#### Scenario: Erro de um campo conhecido
- **WHEN** o servidor responde que já existe um registro com o nome informado
- **THEN** a mensagem aparece abaixo do campo Nome e o foco vai para ele

#### Scenario: Erro de um campo dentro de grupo ou lista
- **WHEN** o servidor responde com erro em um campo aninhado, como `contacts[0].phone` ou `address.city`
- **THEN** a mensagem aparece abaixo do campo correspondente, como o telefone do primeiro contato

#### Scenario: Erro sem campo correspondente
- **WHEN** o servidor responde com um erro de um campo que o formulário não tem
- **THEN** a mensagem aparece no aviso geral do formulário

### Requirement: Falha ao salvar
Se salvar falhar, o formulário SHALL manter o que foi digitado e mostrar um aviso que diz o que aconteceu e o que fazer, sem detalhe técnico. Quando a falha for de conexão ou do sistema, o aviso SHALL oferecer "Tentar de novo", que repete o envio com o que foi digitado (T26 RN-10).

#### Scenario: Sem conexão
- **WHEN** o envio falha porque o aparelho está sem internet
- **THEN** o aviso diz "Sem conexão com a internet. O que você digitou não foi perdido.", mostra "Tentar de novo" e os campos continuam preenchidos

#### Scenario: Erro inesperado do servidor
- **WHEN** o servidor responde com erro interno
- **THEN** o aviso diz "Algo deu errado. Tente de novo em alguns minutos.", mostra "Tentar de novo" e os campos continuam preenchidos

#### Scenario: Tentar de novo
- **WHEN** o usuário escolhe "Tentar de novo" no aviso
- **THEN** o formulário envia de novo os valores atuais, sem trocar de tela

#### Scenario: Envio em andamento
- **WHEN** o usuário aciona Salvar
- **THEN** o botão mostra "Salvando…" e fica bloqueado até a resposta, evitando envio duplo

#### Scenario: Depois de salvar
- **WHEN** o salvamento termina com sucesso e a tela ainda está aberta, navegando ou mostrando a senha provisória
- **THEN** Salvar continua bloqueado até o usuário alterar algum campo

#### Scenario: Sessão encerrada, sem acesso ou item inexistente
- **WHEN** o servidor responde que a sessão acabou, que o usuário não tem acesso ou que o item não existe
- **THEN** o aviso usa a mensagem do estado do sistema, como "Sua sessão foi encerrada. Entre de novo para continuar.", e não o texto técnico do servidor, sem "Tentar de novo"

### Requirement: Alterações não salvas
Sair de um formulário com alterações não salvas SHALL pedir confirmação, seja pelo menu, por um link, por Cancelar ou por Voltar do navegador. Fechar ou recarregar a aba MUST usar o aviso do próprio navegador.

#### Scenario: Sair pelo menu com alterações
- **WHEN** o usuário alterou um campo e clica em um item do menu
- **THEN** aparece "Sair sem salvar?" com "Continuar editando" e "Descartar alterações"

#### Scenario: Continuar editando
- **WHEN** o usuário escolhe "Continuar editando"
- **THEN** a confirmação fecha e o formulário continua com as alterações

#### Scenario: Voltar do navegador
- **WHEN** o usuário alterou um campo e aciona Voltar do navegador
- **THEN** a página não muda e aparece a mesma confirmação

#### Scenario: Sem alterações
- **WHEN** o usuário não alterou nada e sai do formulário
- **THEN** a navegação acontece sem confirmação

#### Scenario: Sair depois de salvar
- **WHEN** a tela sai do formulário depois de salvar
- **THEN** não pede confirmação

#### Scenario: Voltar depois de sair
- **WHEN** o usuário saiu do formulário, por "Descartar alterações" ou depois de salvar, e aciona Voltar na tela seguinte
- **THEN** volta ao formulário com um Voltar só, e o Voltar seguinte sai dele

#### Scenario: Voltar depois de desfazer as alterações
- **WHEN** o usuário alterou um campo, desfez a alteração e aciona Voltar do navegador
- **THEN** sai do formulário com um Voltar só, sem confirmação

### Requirement: Data, horário e telefone
Os campos de data, horário e telefone SHALL aplicar a máscara enquanto o usuário digita e aceitar só valores válidos: data dd/mm/aaaa, horário de 24 horas, celular (00) 00000-0000 e fixo (00) 0000-0000. Datas e horários exibidos MUST seguir o horário de Brasília.

#### Scenario: Digitar uma data
- **WHEN** o usuário digita "12032026" no campo de data
- **THEN** o campo mostra "12/03/2026"

#### Scenario: Data incompleta
- **WHEN** o usuário informa "1/1/2026"
- **THEN** o formulário mostra "Informe a data no formato dd/mm/aaaa."

#### Scenario: Data inexistente
- **WHEN** o usuário informa "31/04/2026"
- **THEN** o formulário mostra "Esta data não existe. Confira o dia e o mês."

#### Scenario: Telefone colado com código do país
- **WHEN** o usuário cola "+55 (83) 99999-8888" no campo de telefone
- **THEN** o campo mostra "(83) 99999-8888"

#### Scenario: Dígito a mais em telefone com DDD 55
- **WHEN** o campo já mostra "(55) 99999-1111" e o usuário digita mais um dígito
- **THEN** o campo continua "(55) 99999-1111"

#### Scenario: Telefone fixo
- **WHEN** o usuário digita 10 dígitos no campo de telefone
- **THEN** o campo mostra o formato (00) 0000-0000 e o valor é aceito

#### Scenario: Data vinda do servidor
- **WHEN** o servidor devolve um instante em UTC
- **THEN** a tela mostra a data e o horário no horário de Brasília

### Requirement: Senha provisória
O campo de senha provisória SHALL permitir digitar ou gerar uma senha de no mínimo 8 caracteres com letras e números. Depois de salvar, a senha MUST aparecer uma única vez, para ser repassada, e só fechar por ação explícita.

#### Scenario: Gerar senha
- **WHEN** o usuário aciona "Gerar senha"
- **THEN** o campo recebe uma senha válida e ela fica visível

#### Scenario: Senha fraca
- **WHEN** o usuário digita "abcdefgh"
- **THEN** o formulário indica que a senha precisa ter letras e números

#### Scenario: Exibição única
- **WHEN** o cadastro com senha provisória é salvo
- **THEN** aparece a senha com "Copiar senha" e "Já repassei a senha", e clicar fora ou apertar Esc não fecha

### Requirement: Combobox com busca
O Combobox SHALL filtrar as opções enquanto o usuário digita, ignorando maiúsculas e acentos, e SHALL aceitar um valor novo só quando a tela permitir. No celular, MUST abrir em folha.

#### Scenario: Filtrar opções
- **WHEN** o usuário digita "mat"
- **THEN** aparecem só as opções que contêm "mat", como "Matemática"

#### Scenario: Valor novo permitido
- **WHEN** a tela aceita valor novo e o usuário digita "Robótica", que não existe
- **THEN** aparece a opção "Usar “Robótica”"

#### Scenario: Só teclado
- **WHEN** o usuário abre o Combobox pelo teclado
- **THEN** consegue filtrar, mover entre as opções com as setas, escolher com Enter e fechar com Esc

#### Scenario: Opções com o mesmo nome
- **WHEN** duas opções têm o mesmo nome
- **THEN** as setas destacam uma de cada vez e Enter escolhe a destacada

#### Scenario: Abrir a folha no celular
- **WHEN** o usuário abre o Combobox no celular
- **THEN** a folha abre com o foco na busca

#### Scenario: Fechar a folha no celular
- **WHEN** o usuário fecha a folha do Combobox no celular
- **THEN** o foco volta para o campo

#### Scenario: Combobox obrigatório vazio
- **WHEN** o usuário tenta salvar com um Combobox obrigatório sem valor
- **THEN** o foco vai para o Combobox e a mensagem de erro aparece abaixo dele

