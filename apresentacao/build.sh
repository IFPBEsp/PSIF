#!/usr/bin/env bash
# Junta a casca, os tokens do PSIF, o sprite de ícones, a fonte, o favicon e os slides em fundacao.html.
# Tudo vem desta pasta (assets/ e _*.html). O fundacao.html gerado não depende de internet
# nem de outros arquivos: a fonte Figtree e o favicon vão embutidos em base64.
set -euo pipefail
cd "$(dirname "$0")"
python3 - <<'PY'
import base64, pathlib
assets = pathlib.Path('assets')
def b64(path):
    return base64.b64encode(path.read_bytes()).decode()
shell = pathlib.Path('_shell.html').read_text()
tokens = (assets / 'tokens.css').read_text()
sprite = (assets / 'icones.svg').read_text()
if sprite.startswith('<?xml'):
    sprite = sprite.split('?>', 1)[1]
sprite = sprite.replace('<svg ', '<svg style="display:none" aria-hidden="true" ', 1)
# Figtree é variável: um arquivo por subconjunto cobre os pesos 400 a 600.
ranges = {
    'figtree-latin-ext.woff2': 'U+0100-02BA, U+02BD-02C5, U+02C7-02CC, U+02CE-02D7, U+02DD-02FF, U+0304, U+0308, U+0329, U+1D00-1DBF, U+1E00-1E9F, U+1EF2-1EFF, U+2020, U+20A0-20AB, U+20AD-20C4, U+2113, U+2C60-2C7F, U+A720-A7FF',
    'figtree-latin.woff2': 'U+0000-00FF, U+0131, U+0152-0153, U+02BB-02BC, U+02C6, U+02DA, U+02DC, U+0304, U+0308, U+0329, U+2000-206F, U+20AC, U+2122, U+2191, U+2193, U+2212, U+2215, U+FEFF, U+FFFD',
}
fonts = '\n'.join(
    "@font-face { font-family: 'Figtree'; font-style: normal; font-weight: 300 900; font-display: swap; "
    f"src: url(data:font/woff2;base64,{b64(assets / 'fonts' / name)}) format('woff2'); unicode-range: {rng}; }}"
    for name, rng in ranges.items()
)
favicon = 'data:image/png;base64,' + b64(assets / 'simbolo-psif-quadrado.png')
order = ['_abertura.html'] + [f'_parte-{n}.html' for n in range(6)] + ['_fechamento.html']
slides = '\n'.join(pathlib.Path(f).read_text() for f in order)
out = (shell.replace('/*__FONTS__*/', fonts)
            .replace('__FAVICON__', favicon)
            .replace('/*__TOKENS__*/', tokens)
            .replace('<!--__SPRITE__-->', sprite)
            .replace('<!--__SLIDES__-->', slides))
pathlib.Path('fundacao.html').write_text(out)
print('fundacao.html gerado com', out.count('<section class="slide'), 'slides')
PY
