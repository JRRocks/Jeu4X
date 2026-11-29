# Planche des icônes d'un thème, sur fond clair et sur fond sombre : python planche_icones.py <dossier du thème> <sortie.png> [taille]
import json
import os
import sys

from PIL import Image, ImageDraw, ImageFont

theme, sortie = sys.argv[1], sys.argv[2]
t = sys.argv[3] if len(sys.argv) > 3 else '96'
d = os.path.join(theme, 'icones', t)
noms = json.load(open(os.path.join(d, 'icones.json'), encoding='utf-8'))['icones']
try:
    POL = ImageFont.truetype('DejaVuSans.ttf', 12)
except OSError:
    POL = ImageFont.load_default()
T = int(t)
col = 11
cw, ch = T + 34, T + 20
rangs = (len(noms) + col - 1) // col
im = Image.new('RGB', (col * cw * 2 + 20, rangs * ch + 20), 'white')
for f, (fond, ink) in enumerate((((236, 238, 244), (20, 24, 40)), ((30, 34, 60), (230, 234, 250)))):
    x0 = f * (col * cw + 20)
    ImageDraw.Draw(im).rectangle((x0, 0, x0 + col * cw, im.height), fill=fond)
    for q, n in enumerate(noms):
        x, y = x0 + (q % col) * cw + 17, 10 + (q // col) * ch
        ic = Image.open(os.path.join(d, n + '.webp')).convert('RGBA')
        im.paste(ic, (x, y), ic)
        ImageDraw.Draw(im).text((x - 14, y + T + 2), n.replace('icone_', '').replace('avancee_', 'av_')[:20], fill=ink, font=POL)
im.save(sortie, optimize=True)
