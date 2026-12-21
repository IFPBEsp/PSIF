# Spec Delta

## Purpose

Aviso temporário que confirma uma ação concluída, em qualquer tela, no padrão do design system (§10.2). Completa o kit da #46, que não tinha forma de mostrar sucesso depois de salvar ou de confirmar.

## ADDED Requirements

### Requirement: Aviso de sucesso
O sistema SHALL mostrar o aviso de sucesso num cartão com o ícone de sucesso, por cima do conteúdo, que some sozinho depois do tempo do design system. O aviso MUST ser anunciado ao leitor de tela e MUST continuar visível quando a ação troca de tela.

#### Scenario: Ação concluída
- **WHEN** uma tela conclui uma ação e pede o aviso "Curso cadastrado."
- **THEN** o aviso aparece com o ícone de sucesso e é anunciado ao leitor de tela

#### Scenario: Troca de tela depois da ação
- **WHEN** a tela pede o aviso e em seguida navega para a lista
- **THEN** o aviso continua visível na lista

#### Scenario: Some sozinho
- **WHEN** passa o tempo do aviso do design system
- **THEN** o aviso some sem ação do usuário

#### Scenario: Celular
- **WHEN** o aviso aparece numa tela de celular
- **THEN** ele não cobre a barra de ação nem causa rolagem horizontal

### Requirement: Aviso de erro fica até ser fechado
O aviso de erro SHALL ficar na tela até a pessoa fechar, com o botão de fechar e o ícone de erro (§10.2). As telas MUST pedir os avisos pelo `notify` de `shared`, que aplica a duração certa de cada tipo.

#### Scenario: Erro não some sozinho
- **WHEN** uma tela mostra um aviso de erro
- **THEN** o aviso continua visível depois do tempo do aviso de sucesso, até a pessoa fechar

### Requirement: Sem nada de domínio
O aviso SHALL receber o texto pronto da tela. O código em `shared` MUST NOT citar nenhum cadastro específico.

#### Scenario: Texto vindo da tela
- **WHEN** duas telas diferentes pedem avisos
- **THEN** cada aviso mostra o texto que a própria tela mandou
