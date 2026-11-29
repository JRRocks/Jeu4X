# Rend les icônes 3D de l'interface en PNG carrés transparents.
# Usage : python rendu_icones.py [--tailles 64,128] [--seul NOM] [--sortie DOSSIER]
import argparse
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import lib  # noqa: E402
from icones import ICONES  # noqa: E402


def liseré(chemin, t):
    """Contour sombre léger autour de l'icône, pour qu'elle se détache sur un panneau blanc comme sur un fond sombre."""
    try:
        from PIL import Image, ImageFilter
    except ImportError:
        return
    im = Image.open(chemin).convert('RGBA')
    a = im.split()[3].point(lambda v: 255 if v > 40 else 0)
    r = max(1, t // 48)
    contour = a.filter(ImageFilter.MaxFilter(2 * r + 1)).point(lambda v: 110 if v else 0)
    fond = Image.new('RGBA', im.size, (43, 33, 24, 0))
    fond.putalpha(contour)
    fond.alpha_composite(im)
    fond.save(chemin)


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--tailles', default='64,128')
    ap.add_argument('--seul', default='')
    ap.add_argument('--sortie', default='')
    o = ap.parse_args(argv)
    racine = o.sortie or os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'icones')
    p = lib.PAL['jour']   # les icônes servent de jour comme de nuit : couleurs franches, liseré clair
    for t in [int(x) for x in o.tailles.split(',')]:
        d = os.path.join(racine, str(t))
        os.makedirs(d, exist_ok=True)
        faits = []
        for nom, fn in ICONES.items():
            if o.seul and o.seul not in nom:
                continue
            sc = lib.nouvelle_scene()
            cam = lib.regler(sc, t, 'facettes', 32)
            sc.render.resolution_y = t
            fn(p)
            lib.cadrer(cam, 0.88)
            lib.rendre(os.path.join(d, nom + '.png'))
            liseré(os.path.join(d, nom + '.png'), t)
            faits.append(nom)
            print('ok', t, nom, flush=True)
        if not o.seul:
            with open(os.path.join(d, 'icones.json'), 'w', encoding='utf-8') as f:
                json.dump({'taille': t, 'icones': faits}, f, ensure_ascii=False, indent=1)


main()
