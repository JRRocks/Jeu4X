# Rend les icônes de l'interface (art/blender/icones.py) avec la matière et la lumière d'un thème, en WebP sans perte.
# Usage : python icones_theme.py --theme jouet-bois [--taille 96]
import argparse
import importlib.util
import json
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', '..', 'blender'))
sys.path.insert(0, ICI)
import bpy  # noqa: E402,F401
import lib  # noqa: E402
from icones import ICONES  # noqa: E402
import habillage as H  # noqa: E402
import icones_menus as IM  # noqa: E402
import logos as LG  # noqa: E402
from noms_icones import NOMS  # noqa: E402
from PIL import Image, ImageFilter  # noqa: E402


def liseré(im, t):
    """Contour sombre léger : l'icône se détache sur un panneau clair comme sur un fond sombre."""
    a = im.split()[3].point(lambda v: 255 if v > 40 else 0)
    r = max(1, t // 48)
    bord = a.filter(ImageFilter.MaxFilter(2 * r + 1)).point(lambda v: 110 if v else 0)
    fond = Image.new('RGBA', im.size, (43, 33, 24, 0))
    fond.putalpha(bord)
    fond.alpha_composite(im)
    return fond


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--theme', required=True)
    ap.add_argument('--taille', type=int, default=96)
    ap.add_argument('--seul', default='')
    o = ap.parse_args(argv)
    spec = importlib.util.spec_from_file_location('style', os.path.join(ICI, '..', o.theme, 'style.py'))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    st = mod.STYLE
    p = dict(lib.PAL['jour'])
    p.update(st.get('pal', {}))
    d = os.path.join(ICI, '..', o.theme, 'icones', str(o.taille))
    os.makedirs(d, exist_ok=True)
    IM._PAL.clear()
    IM._PAL.update(p)
    toutes = dict(ICONES)
    toutes.update(IM.ICONES_MENUS)   # nouvelles icônes des menus (D-43) et les sept redessinées
    toutes.update(LG.ICONES_D48)     # logos de spécialité et icônes d'écart (D-48)
    noms = dict(NOMS)
    noms.update(IM.NOMS_MENUS)
    noms.update(LG.NOMS_D48)
    faits = []
    for nom, fn in toutes.items():
        if o.seul and nom not in o.seul.split(','):
            continue
        sc = lib.nouvelle_scene()
        cam = lib.regler(sc, o.taille, 'facettes', 32)
        sc.render.resolution_y = o.taille
        fn() if (nom in IM.ICONES_MENUS or nom in LG.ICONES_D48) else fn(p)
        H.formes({'forme': {k: v for k, v in st.get('forme', {}).items() if k in ('biseau', 'segments')}})
        H.matieres(st, 'jour')
        H.lumiere(sc, cam, dict(st, lumiere=dict(st.get('lumiere', {}), dir=(-0.35, -1.0, 1.55))), 'jour')
        lib.cadrer(cam, 0.88)
        png = os.path.join(d, nom + '.png')
        lib.rendre(png)
        liseré(Image.open(png).convert('RGBA'), o.taille).save(png[:-4] + '.webp', lossless=True, method=6)
        os.remove(png)
        faits.append(nom)
        print('ok', nom, flush=True)
    if o.seul:
        return
    with open(os.path.join(d, 'icones.json'), 'w', encoding='utf-8') as f:
        json.dump({'theme': o.theme, 'taille': o.taille, 'format': 'webp sans perte', 'icones': faits,
                   'noms': {n: noms[n] for n in faits}, 'note_noms': 'Nom lu par TalkBack et montré par appui long.',
                   'alias': LG.ALIAS, 'note_alias': 'Icônes d’écart de S2 (specialites.json) déjà dessinées : nom demandé → fichier à prendre.'}, f, ensure_ascii=False, indent=1)


main()
