# Planche de toutes les pièces d'un thème, jour puis nuit (pièces posées sur une plaine, nom dessous).
# Usage : python planche.py --theme jouet-bois [--sortie FICHIER.png]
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
    ap.add_argument('--sortie', default='')
    o = ap.parse_args()
    base = os.path.join(ICI, '..', o.theme)
    theme = json.load(open(os.path.join(base, 'theme.json'), encoding='utf-8'))
    col, case = 12, 150
    blocs = []
    for moment in ('jour', 'nuit'):
        d = os.path.join(base, 'sprites', moment, '192')
        noms = [n for n in json.load(open(os.path.join(d, 'sprites.json')))['sprites'] if not n.endswith('_flou')]
        lignes = (len(noms) + col - 1) // col
        fond = theme['couleurs'][moment]['fond_bas']
        im = Image.new('RGB', (col * case + 40, lignes * (case + 34) + 70), fond)
        dr = ImageDraw.Draw(im)
        r, g, b = (int(fond[i:i + 2], 16) for i in (1, 3, 5))
        texte = '#FFFFFF' if 0.3 * r + 0.59 * g + 0.11 * b < 140 else '#2A1E12'
        dr.text((20, 18), f"{theme['nom']} · {moment} · {len(noms)} pièces (192 × 240, WebP sans perte)", font=police(26), fill=texte)
        plaine = Image.open(os.path.join(d, 'terrain_P.webp')).convert('RGBA').resize((case, round(case * 1.25)))
        for i, n in enumerate(noms):
            x, y = 20 + (i % col) * case, 60 + (i // col) * (case + 34)
            sp = Image.open(os.path.join(d, n + '.webp')).convert('RGBA').resize((case, round(case * 1.25)))
            if not n.startswith(('terrain_', 'nuage', 'calque', 'voile_nuit', 'lueur_ville')):
                im.paste(plaine, (x, y - 30), plaine)
            im.paste(sp, (x, y - 30), sp)
            dr.text((x + case / 2, y + case - 6), n.replace('unite_', '').replace('merveille_', 'mv_'), font=police(13), fill=texte, anchor='mt')
        blocs.append(im)
    W = max(b.width for b in blocs)
    out = Image.new('RGB', (W, sum(b.height for b in blocs)), '#000000')
    y = 0
    for b in blocs:
        out.paste(b, (0, y))
        y += b.height
    sortie = o.sortie or os.path.join(base, 'planche.png')
    out.quantize(256, dither=Image.Dither.FLOYDSTEINBERG).save(sortie, optimize=True)
    print(sortie, out.size)


main()
