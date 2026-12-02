# Planche des animations d'un thème : une ligne par bande, les 12 images posées sur une plaine ;
# et des GIF d'aperçu à la vitesse du jeu, hors du thème pour ne pas alourdir l'APK (docs/direction-artistique/animations/<thème>/).
# Usage : python planche_animations.py --theme jouet-bois
import argparse
import json
import os

from PIL import Image, ImageDraw, ImageFont

ICI = os.path.dirname(os.path.abspath(__file__))


def police(t):
    try:
        return ImageFont.truetype('/usr/share/fonts/opentype/inter/Inter-Regular.otf', t)
    except OSError:
        return ImageFont.load_default()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--theme', required=True)
    o = ap.parse_args()
    base = os.path.join(ICI, '..', o.theme)
    d = os.path.join(base, 'animations', '192')
    man = json.load(open(os.path.join(d, 'animations.json'), encoding='utf-8'))
    theme = json.load(open(os.path.join(base, 'theme.json'), encoding='utf-8'))
    fond = theme['couleurs']['jour']['fond_bas']
    plaine = Image.open(os.path.join(base, 'sprites', 'jour', '192', 'terrain_P.webp')).convert('RGBA')
    noms = sorted(man['bandes'], key=lambda n: (n.split('_')[1], n))
    w, h, gauche = 96, 120, 230
    im = Image.new('RGB', (gauche + 12 * w + 20, 70 + len(noms) * (h + 6)), fond)
    dr = ImageDraw.Draw(im)
    dr.text((20, 20), f"{theme['nom']} · animations d'attaque · 12 images, {man['images_par_seconde']} images/s · coup (rouge), tir (bleu)", font=police(24), fill='#FFFFFF')
    pl = plaine.resize((w, h))
    for r, n in enumerate(noms):
        b = Image.open(os.path.join(d, n + '.webp')).convert('RGBA')
        y = 64 + r * (h + 6)
        info = man['bandes'][n]
        dr.text((20, y + 50), n.replace('attaque_', '').replace('lunette_', 'lunette '), font=police(18), fill='#FFFFFF')
        for i in range(12):
            f = b.crop((i * 192, 0, (i + 1) * 192, 240)).resize((w, h), Image.LANCZOS)
            x = gauche + i * w
            im.paste(pl, (x, y), pl)
            im.paste(f, (x, y), f)
            if i == info.get('coup'):
                dr.rectangle((x + 2, y + 2, x + w - 3, y + h - 3), outline='#E0262E', width=3)
            if i == info.get('tir'):
                dr.rectangle((x + 2, y + 2, x + w - 3, y + h - 3), outline='#3D7FEA', width=3)
    im.quantize(256, dither=Image.Dither.FLOYDSTEINBERG).save(os.path.join(base, 'planche-animations.png'), optimize=True)
    # aperçus animés, à la taille du jeu
    ap_d = os.path.join(ICI, '..', '..', '..', 'docs', 'direction-artistique', 'animations', o.theme)
    os.makedirs(ap_d, exist_ok=True)
    for n in noms:
        if not n.startswith(('attaque_crocs_', 'attaque_mur_pavois', 'attaque_vents_planeur', 'lunette_')):
            continue
        b = Image.open(os.path.join(d, n + '.webp')).convert('RGBA')
        imgs = []
        for i in range(12):
            c = Image.new('RGBA', (192, 240), fond)
            c.alpha_composite(plaine)
            c.alpha_composite(b.crop((i * 192, 0, (i + 1) * 192, 240)))
            imgs.append(c.convert('RGB').quantize(128))
        imgs[0].save(os.path.join(ap_d, n + '.gif'), save_all=True, append_images=imgs[1:], duration=round(1000 / man['images_par_seconde']), loop=0)
    print('planche et aperçus écrits')


main()
