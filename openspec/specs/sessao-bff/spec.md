# sessao-bff Specification

## Purpose
Define o gerenciamento de sessão no Next.js BFF com cookies `httpOnly`, renovação transparente de tokens, exposição segura à casca e exibição dos estados de sessão e acesso no frontend.

## Requirements

### Requirement: Isolamento exclusivo de tokens em cookies httpOnly
O BFF SHALL armazenar os tokens de acesso e renovação exclusivamente em cookies `httpOnly` com `sameSite` adequado e `secure` habilitado em produção, garantindo que nenhum token chegue ao JavaScript do navegador.

#### Scenario: Gravação dos cookies no login via BFF
- **WHEN** o usuário conclui login ou login de desenvolvimento através do BFF
- **THEN** o BFF grava os cookies `httpOnly` de acesso e renovação na resposta sem expor os tokens no corpo retornado ao navegador

#### Scenario: Remoção dos cookies no logout
- **WHEN** o usuário aciona o logout pelo BFF
- **THEN** o BFF solicita o encerramento da sessão no backend e remove os cookies de autenticação locais mesmo que a chamada remota falhe

### Requirement: Fetch autenticado com renovação transparente no BFF
O BFF SHALL anexar a credencial de acesso nas chamadas autenticadas ao backend e renovar automaticamente o token uma vez quando o acesso expirar, preservando a sessão válida do usuário.

#### Scenario: Chamada autenticada com renovação automática bem-sucedida
- **WHEN** uma chamada autenticada do BFF recebe indicação de token de acesso expirado enquanto a sessão no servidor ainda está válida
- **THEN** o BFF aciona a renovação no backend, atualiza os cookies da resposta e repete a requisição original sem erro para o usuário

#### Scenario: Falha na renovação por sessão expirada ou acesso desativado
- **WHEN** a renovação falha porque a sessão foi encerrada ou o acesso foi desativado
- **THEN** o BFF remove os cookies locais e propaga o estado correspondente ("Sessão encerrada" ou "Acesso desativado") para a casca

### Requirement: Integração da identidade e estados de saída na casca
A casca da aplicação SHALL obter a identidade atual via BFF, exibir os dados reais do usuário autenticado, oferecer logout funcional e apresentar os estados de "Sessão encerrada" e "Acesso desativado" conforme `T26`.

#### Scenario: Casca exibe usuário autenticado e permite sair
- **WHEN** um usuário ativo autenticado acessa a casca autenticada da aplicação
- **THEN** a casca exibe nome e perfil reais do usuário no lugar dos dados provisórios e permite encerrar a sessão pelo botão "Sair"

#### Scenario: Casca apresenta estado "Acesso desativado"
- **WHEN** o BFF detecta que a sessão foi cortada por desativação de acesso (`RG-05`)
- **THEN** a casca apresenta a mensagem e a ação "Sair" definidas para "Acesso desativado" em `T26`

#### Scenario: Casca apresenta estado "Sessão encerrada" preservando retorno
- **WHEN** o BFF detecta que a sessão foi encerrada por inatividade (`RG-28`) ou revogação
- **THEN** a casca apresenta a mensagem e a ação "Entrar" definidas para "Sessão encerrada" em `T26`, preservando a rota original para retorno após novo login

### Requirement: Login de desenvolvimento na interface apenas em dev
O frontend SHALL disponibilizar uma rota de login de desenvolvimento exclusivamente quando executado em ambiente `dev`, permitindo autenticar qualquer conta do seed via BFF.

#### Scenario: Seleção de usuário do seed em ambiente dev
- **WHEN** o ambiente está configurado como `dev` e um desenvolvedor acessa a rota de login de desenvolvimento e escolhe um usuário do seed
- **THEN** o BFF autentica via endpoint de desenvolvimento, grava os cookies `httpOnly` e redireciona o usuário para a aplicação

#### Scenario: Bloqueio da rota de login de desenvolvimento fora de dev
- **WHEN** a aplicação executa fora do ambiente `dev` e alguém acessa a rota de login de desenvolvimento
- **THEN** o frontend responde com estado de página não encontrada sem expor seleção de usuários do seed
