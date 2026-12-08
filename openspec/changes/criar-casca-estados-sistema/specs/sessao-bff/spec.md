## MODIFIED Requirements

### Requirement: Integração da identidade e estados de saída na casca
A casca da aplicação SHALL obter a identidade atual via BFF, exibir os dados reais do usuário autenticado, oferecer logout funcional e apresentar os estados de "Sessão encerrada" e "Acesso desativado" conforme `T26`. Quem nunca entrou ou saiu pelo "Sair" SHALL ir direto ao login, guardando a tela de destino.

#### Scenario: Casca exibe usuário autenticado e permite sair
- **WHEN** um usuário ativo autenticado acessa a casca autenticada da aplicação
- **THEN** a casca exibe nome e perfil reais do usuário no lugar dos dados provisórios e permite encerrar a sessão pelo "Sair" do menu do usuário

#### Scenario: Casca apresenta estado "Acesso desativado"
- **WHEN** o BFF detecta que a sessão foi cortada por desativação de acesso (`RG-05`)
- **THEN** a casca apaga os cookies da sessão, encerra a sessão no backend e apresenta a mensagem e a ação "Sair" definidas para "Acesso desativado" em `T26`

#### Scenario: Casca apresenta estado "Sessão encerrada" preservando retorno
- **WHEN** o BFF detecta que a sessão foi encerrada por inatividade (`RG-28`) ou revogação
- **THEN** a casca apresenta a mensagem e a ação "Entrar" definidas para "Sessão encerrada" em `T26`, preservando a rota original com a query para retorno após novo login

#### Scenario: Sair leva ao login sem a tela anterior
- **WHEN** o usuário escolhe Sair em qualquer tela
- **THEN** o login abre sem `next`, para a próxima pessoa não cair na tela de quem saiu

#### Scenario: Visitante sem sessão
- **WHEN** um navegador que nunca teve sessão, ou cuja sessão terminou pelo "Sair", abre uma tela da casca
- **THEN** o BFF redireciona ao login com a tela de destino e a query em `next`

#### Scenario: Rota de login ainda não entregue
- **WHEN** o visitante sem sessão já está no endereço do login e essa tela ainda não existe
- **THEN** a casca mostra "Não encontrado" com "Entrar", sem redirecionar de novo

#### Scenario: Estado de sessão vindo do cliente
- **WHEN** uma requisição chega com o header interno de estado de sessão
- **THEN** o BFF descarta esse header e só usa o estado que ele mesmo detectou

## ADDED Requirements

### Requirement: Retorno seguro depois do login
O BFF SHALL aceitar em `next` só caminhos internos e MUST devolver o caminho normalizado.

#### Scenario: Caminho interno com query
- **WHEN** o login recebe `next=/students?page=2`
- **THEN** depois de entrar o usuário vai para `/students?page=2`

#### Scenario: Endereço externo disfarçado
- **WHEN** o login recebe em `next` um valor como `//evil.com`, `/\evil.com` ou um caminho com tab, quebra de linha ou outro caractere de controle
- **THEN** o valor é descartado e o usuário vai para o Início
