# Apresentação da Fundação do PSIF

Abra `fundacao.html` no navegador. O arquivo funciona sozinho, sem servidor e sem internet: a fonte, os ícones e o favicon vão embutidos nele. Para mandar a apresentação, basta enviar o `fundacao.html`, ou a pasta `apresentacao/` inteira, se a pessoa for editar.

- **Navegar:** setas ← →, Page Up/Down, Home/End ou os botões do rodapé.
- **Tema escuro:** tecla `t`.
- **Fonte:** a Figtree fica em `assets/fonts/`, com a licença OFL, e o `build.sh` embute a fonte no HTML.

## Editar

Os slides ficam em `_abertura.html`, `_parte-0.html` a `_parte-5.html` e `_fechamento.html`. O estilo fica em `_shell.html`, e os tokens e ícones do PSIF ficam em `assets/`. Depois de editar, rode `./build.sh` para gerar de novo o `fundacao.html`.
