## MODIFIED Requirements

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
