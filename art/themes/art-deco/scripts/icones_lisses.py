# Icônes de l'interface pour les thèmes lisses (Art déco, Faïence) : les modèles d'art/blender/icones.py,
# habillés de la matière du thème (dégradé et or pour Art déco, émail verni et arêtes adoucies pour Faïence).
# Mêmes noms qu'art/icones/, WebP sans perte.
#   python icones_lisses.py --theme art-deco|faience [--taille 96] [--seul nom]
import argparse
import importlib
import json
import os
import sys
import tempfile

ICI = os.path.dirname(os.path.abspath(__file__))
THEMES = os.path.abspath(os.path.join(ICI, '..', '..'))
RACINE = os.path.abspath(os.path.join(THEMES, '..', '..'))
sys.path.insert(0, os.path.join(RACINE, 'art', 'blender'))
sys.path.insert(0, ICI)
sys.path.insert(0, os.path.join(THEMES, 'voxel', 'scripts'))
import bpy  # noqa: E402
import lib  # noqa: E402
import icones_d43  # noqa: E402  (icônes du jeu, plus celles des menus D-43)
ICONES = {n: v[0] for n, v in icones_d43.toutes().items()}
import formes as F  # noqa: E402

ORS = {'#F3B01D', '#C99A3A', '#E8C65A', '#D9A93A', '#FFE14A', '#F7CF5A'}   # tons dorés des icônes du jeu


def hexa(c):
    def s(v):
        v = max(0.0, min(1.0, v))
        return v * 12.92 if v <= 0.0031308 else 1.055 * v ** (1 / 2.4) - 0.055
    return '#' + ''.join('%02X' % round(s(v) * 255) for v in c[:3])


def habiller(theme):
    for ob in [o for o in bpy.context.scene.objects if o.type == 'MESH' and not o.is_shadow_catcher]:
        for slot in ob.material_slots:
            m = slot.material
            if m is None or not m.use_nodes:
                continue
            b = m.node_tree.nodes.get('Principled BSDF')
            if b is None:
                continue
            if b.inputs['Emission Strength'].default_value > 0:
                continue   # matières lumineuses (yeux, lueurs) : gardées
            col = hexa(b.inputs['Base Color'].default_value)
            genre = 'or' if col.upper() in ORS else 'base'
            slot.material = F.S.m(col, genre)
        if theme == 'faience':
            F.biseau(ob, 0.008, 2)


def liseré(im, t, couleur):
    from PIL import Image, ImageFilter
    a = im.split()[3].point(lambda v: 255 if v > 40 else 0)
    r = max(1, t // 48)
    contour = a.filter(ImageFilter.MaxFilter(2 * r + 1)).point(lambda v: 130 if v else 0)
    fond = Image.new('RGBA', im.size, couleur + (0,))
    fond.putalpha(contour)
    fond.alpha_composite(im)
    return fond


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--theme', default='art-deco')
    ap.add_argument('--taille', type=int, default=96)
    ap.add_argument('--seul', default='')
    o = ap.parse_args(argv)
    from PIL import Image
    if o.theme == 'art-deco':
        mod = importlib.import_module('art_deco'); cls = mod.ArtDeco
        bord = (20, 33, 61)        # bleu nuit du thème
    else:
        sys.path.insert(0, os.path.join(THEMES, 'faience', 'scripts'))
        mod = importlib.import_module('faience'); cls = mod.Faience
        bord = (31, 58, 138)       # cobalt du thème
    d = os.path.join(THEMES, o.theme, 'icones', str(o.taille))
    os.makedirs(d, exist_ok=True)
    tmp = tempfile.mkdtemp()
    p = lib.PAL['jour']
    faits = []
    for nom, fn in ICONES.items():
        if o.seul and not any(s and s in nom for s in o.seul.split(',')):
            continue
        sc = lib.nouvelle_scene()
        F.S = cls(mod.JOUR, False)
        cam = lib.regler(sc, o.taille, 'facettes', 32)
        if hasattr(cls, 'lumiere'):
            cls.lumiere(sc, False)
        sc.render.resolution_y = o.taille
        fn(p)
        habiller(o.theme)
        lib.cadrer(cam, 0.88)
        png = os.path.join(tmp, nom + '.png')
        lib.rendre(png)
        im = liseré(Image.open(png).convert('RGBA'), o.taille, bord)
        im.save(os.path.join(d, nom + '.webp'), 'WEBP', lossless=True, quality=100, method=6, exif=b'')
        faits.append(nom)
        print('ok', nom, flush=True)
    if not o.seul:
        with open(os.path.join(d, 'icones.json'), 'w', encoding='utf-8') as f:
            tout = icones_d43.toutes()
            json.dump({'theme': o.theme, 'format': 'webp sans perte', 'taille': o.taille, 'icones': faits,
                       'noms': {n: tout[n][1] for n in faits}, 'se_lit_a_24dp': [n for n in faits if tout[n][2]],
                       'logos_de_specialite': __import__('icones_d48').LOGOS, 'ecarts': __import__('icones_d48').ECARTS}, f, ensure_ascii=False, indent=1)


main()
