# Planche des icônes d'un thème : sur le panneau clair (jour) puis sur le panneau sombre (nuit),
# chaque icône en 96 px et à la taille de 24 dp sur un téléphone courant (63 px), avec son nom TalkBack.
# Usage : python planche_icones.py --theme jouet-bois [--seul nom1,nom2] [--sortie FICHIER.png]
import argparse
import json
import os

from PIL import Image, ImageDraw, ImageFont

ICI = os.path.dirname(os.path.abspath(__file__))
POLICE = '/usr/share/fonts/opentype/inter/Inter-Regular.otf'


def police(t):
    try:
        return ImageFont.truetype(POLICE, t)
    except OSError:
        return ImageFont.load_default()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--theme', required=True)
    ap.add_argument('--seul', default='')
    ap.add_argument('--sortie', default='')
    o = ap.parse_args()
    base = os.path.join(ICI, '..', o.theme)
    theme = json.load(open(os.path.join(base, 'theme.json'), encoding='utf-8'))
    d = os.path.join(base, 'icones', '96')
    info = json.load(open(os.path.join(d, 'icones.json'), encoding='utf-8'))
    noms = [n for n in info['icones'] if not o.seul or n in o.seul.split(',')]
    col, cw, ch = 8, 210, 190
    lignes = (len(noms) + col - 1) // col
    blocs = []
    for moment in ('jour', 'nuit'):
        c = theme['couleurs'][moment]
        im = Image.new('RGB', (col * cw + 40, lignes * ch + 70), c['panneau'])
        dr = ImageDraw.Draw(im)
        dr.text((20, 18), f"{theme['nom']} · icônes sur le panneau de {moment} · 96 px et 24 dp (63 px)", font=police(24), fill=c['texte'])
        for i, n in enumerate(noms):
            x, y = 20 + (i % col) * cw, 60 + (i // col) * ch
            ic = Image.open(os.path.join(d, n + '.webp')).convert('RGBA')
            im.paste(ic, (x, y), ic)
            petit = ic.resize((63, 63), Image.LANCZOS)
            im.paste(petit, (x + 110, y + 20), petit)
            dr.text((x, y + 104), info.get('noms', {}).get(n, n), font=police(16), fill=c['texte'])
            dr.text((x, y + 126), n, font=police(13), fill=c['texte_secondaire'])
        blocs.append(im)
    out = Image.new('RGB', (blocs[0].width, sum(b.height for b in blocs)))
    y = 0
    for b in blocs:
        out.paste(b, (0, y))
        y += b.height
    sortie = o.sortie or os.path.join(base, 'planche-icones.png')
    out.quantize(256, dither=Image.Dither.FLOYDSTEINBERG).save(sortie, optimize=True)
    print(sortie, out.size)


main()
