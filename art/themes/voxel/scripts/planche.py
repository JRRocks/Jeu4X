# Planche de contrôle d'un thème : toutes les pièces (jour et nuit) et un petit plateau monté avec les sprites.
#   python planche.py <dossier du thème> <sortie.png> [taille]
import json
import os
import sys

from PIL import Image, ImageDraw, ImageFont

theme, sortie = sys.argv[1], sys.argv[2]
taille = sys.argv[3] if len(sys.argv) > 3 else '192'
try:
    POL = ImageFont.truetype('DejaVuSans.ttf', 15)
    GROS = ImageFont.truetype('DejaVuSans-Bold.ttf', 26)
except OSError:
    POL = GROS = ImageFont.load_default()


def charge(pal):
    d = os.path.join(theme, 'sprites', pal, taille)
    js = json.load(open(os.path.join(d, 'sprites.json'), encoding='utf-8'))
    return d, js, {n: Image.open(os.path.join(d, n + '.webp')).convert('RGBA') for n in js['sprites']}


def plateau(sp, js, fond):
    """Petit plateau 4 × 4 monté comme dans le jeu : cases de l'arrière vers l'avant, puis lieux et unités."""
    W, H = js['taille']; ax, ay = js['ancre_px']; hw, hh = W / 2, W / 4
    carte = ['MFPE', 'CPPE', 'PPFE', 'NPPC']
    lieux = {(1, 1): ['ville_crocs_3', 'capitale_crocs'], (2, 2): ['anneau_mur', 'unite_mur_pavois'], (0, 2): ['anneau_crocs', 'unite_crocs_lancier'],
             (3, 3): ['antre'], (2, 0): ['monstre_mist_prowler'], (1, 3): ['champ']}
    im = Image.new('RGBA', (int(8 * hw + 40), int(8 * hh + 260)), fond)
    for s in range(6, -1, -1):
        for i in range(4):
            j = s - i
            if not 0 <= j < 4:
                continue
            x = 20 + 4 * hw + (j - i) * hw; y = 200 + 6 * hh - (i + j) * hh
            t = carte[i][j]
            for n in (['nuage'] if t == 'N' else ['terrain_' + t]) + lieux.get((i, j), []):
                im.alpha_composite(sp[n], (int(x - ax), int(y - ay)))
    return im


lignes = []
for pal, fond in (('jour', (206, 226, 240, 255)), ('nuit', (28, 32, 58, 255))):
    d, js, sp = charge(pal)
    noms = js['sprites']
    W, H = js['taille']
    col = 12
    rangs = (len(noms) + col - 1) // col
    planche = Image.new('RGBA', (col * (W + 8) + 16, rangs * (H + 24) + 60), fond)
    dr = ImageDraw.Draw(planche)
    ink = (20, 24, 40) if pal == 'jour' else (230, 234, 250)
    dr.text((16, 14), f'{os.path.basename(theme.rstrip("/"))} · {pal} · {len(noms)} sprites · {W} × {H}', fill=ink, font=GROS)
    for q, n in enumerate(noms):
        x = 16 + (q % col) * (W + 8); y = 60 + (q // col) * (H + 24)
        planche.alpha_composite(sp[n], (x, y))
        dr.text((x + 2, y + H + 2), n[:24], fill=ink, font=POL)
    pl = plateau(sp, js, fond)
    tout = Image.new('RGBA', (planche.width + pl.width, max(planche.height, pl.height)), fond)
    tout.alpha_composite(planche, (0, 0)); tout.alpha_composite(pl, (planche.width, 0))
    lignes.append(tout)
res = Image.new('RGB', (max(l.width for l in lignes), sum(l.height for l in lignes)), 'white')
y = 0
for l in lignes:
    res.paste(l.convert('RGB'), (0, y)); y += l.height
res.save(sortie, optimize=True)
