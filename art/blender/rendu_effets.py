# Rend les effets animés en bandes d'images (une bande PNG par effet), dans le même cadre que les sprites du plateau.
# Usage : python rendu_effets.py [--taille 192] [--images 8]
import argparse
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import lib  # noqa: E402
from effets import EFFETS, T  # noqa: E402


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--taille', type=int, default=192)
    ap.add_argument('--images', type=int, default=8)
    o = ap.parse_args(argv)
    from PIL import Image
    d = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'effets', str(o.taille))
    os.makedirs(d, exist_ok=True)
    tmp = os.path.join(d, '_brut.png')
    p = lib.PAL['jour']
    infos = {}
    for nom, fn in EFFETS.items():
        h = round(o.taille * lib.RATIO)
        bande = Image.new('RGBA', (o.taille * o.images, h), (0, 0, 0, 0))
        for i in range(o.images):
            sc = lib.nouvelle_scene()
            cam = lib.regler(sc, o.taille, 'facettes', 24)
            fn(p, i / (o.images - 1))
            lib.viser(cam, (0, 0, T))
            lib.rendre(tmp)
            bande.alpha_composite(Image.open(tmp).convert('RGBA'), (i * o.taille, 0))
        bande.save(os.path.join(d, f'effet_{nom}.png'), optimize=True)
        infos[nom] = {'fichier': f'effet_{nom}.png', 'images': o.images, 'images_par_seconde': 16}
        print('ok', nom, flush=True)
    os.remove(tmp)
    with open(os.path.join(d, 'effets.json'), 'w', encoding='utf-8') as f:
        json.dump({'taille': [o.taille, round(o.taille * lib.RATIO)], 'ancre_px': [o.taille / 2, round(o.taille * lib.RATIO) * lib.ANCRE_Y],
                   'effets': infos}, f, ensure_ascii=False, indent=1)


main()
