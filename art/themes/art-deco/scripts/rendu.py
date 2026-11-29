# Rend les sprites d'un thème lisse de S6.2 (Art déco, Faïence) selon le contrat d'art/README.md, en WebP sans perte.
#   python rendu.py --theme art-deco|faience --palette jour|nuit [--taille 192] [--seul nom,nom] [--echantillons 32]
# Caméra, ancre et soleil viennent d'art/blender/lib.py ; modèles communs dans formes.py ; matières et variantes
# dans art_deco.py ou ../../faience/scripts/faience.py.
import argparse
import importlib
import json
import os
import random
import sys
import tempfile
import zlib

ICI = os.path.dirname(os.path.abspath(__file__))
THEMES = os.path.abspath(os.path.join(ICI, '..', '..'))
RACINE = os.path.abspath(os.path.join(THEMES, '..', '..'))
sys.path.insert(0, os.path.join(RACINE, 'art', 'blender'))
sys.path.insert(0, ICI)
import lib  # noqa: E402
import formes as F  # noqa: E402

UNITES = ['eclaireur', 'lancier', 'archer', 'cavalier', 'catapulte']
PROPRES = {'crocs': 'coureur', 'mur': 'pavois', 'veil': 'astronome', 'vents': 'planeur'}


def liste():
    s = [(f'terrain_{t}', 'terrain', (lambda t: lambda r: F.terrain(t, r))(t)) for t in 'PFCME']
    s.append(('nuage', 'terrain', F.nuage))
    for k in F.CLANS:
        for u in UNITES + [PROPRES[k]]:
            s.append((f'unite_{k}_{u}', 'objet', (lambda k, u: lambda r: F.unite(k, u, r))(k, u)))
        s.append((f'anneau_{k}', 'plat', (lambda k: lambda r: F.anneau(k))(k)))
    s.append(('village', 'objet', F.village))
    for k in F.CLANS:
        for n in range(1, 6):
            s.append((f'ville_{k}_{n}', 'objet', (lambda k, n: lambda r: F.ville(k, n, r))(k, n)))
        s.append((f'capitale_{k}', 'objet', (lambda k: lambda r: F.capitale(k))(k)))
    s += [('remparts_arriere', 'objet', lambda r: F.remparts('arriere')), ('remparts_avant', 'objet', lambda r: F.remparts('avant')),
          ('marche', 'objet', lambda r: F.marche()), ('champ', 'objet', lambda r: F.champ()), ('cueillette', 'objet', lambda r: F.cueillette()),
          ('carriere', 'objet', lambda r: F.carriere()), ('ruine', 'objet', lambda r: F.ruine())]
    for k in F.CLANS:
        s += [(f'merveille_tour_{k}', 'objet', (lambda k: lambda r: F.tour(k))(k)),
              (f'merveille_arene_{k}', 'objet', (lambda k: lambda r: F.arene(k))(k)),
              (f'merveille_verger_{k}', 'objet', (lambda k: lambda r: F.verger(k))(k))]
    s += [('monstre_mist_prowler', 'monstre', lambda r: F.rodeur()), ('monstre_tide_howler', 'monstre', lambda r: F.hurle_maree()),
          ('monstre_glow_eater', 'monstre', lambda r: F.mange_lueur()), ('antre', 'objet', lambda r: F.antre())]
    return s


def contour_clair(im, taille, nuit):
    from PIL import Image, ImageFilter
    a = im.split()[3].point(lambda v: 255 if v > 245 else 0)
    r = max(1, round(taille / 64))
    bord = a.filter(ImageFilter.MaxFilter(2 * r + 1)).point(lambda v: (230 if nuit else 200) if v else 0)
    fond = Image.new('RGBA', im.size, (226, 232, 255, 0) if nuit else (255, 255, 255, 0))
    fond.putalpha(bord)
    fond.alpha_composite(im)
    return fond


def nettoyer(im):
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            if px[x, y][3] < 10:
                px[x, y] = (0, 0, 0, 0)
    return im


def losange(taille, col):
    from PIL import Image, ImageDraw
    H = round(taille * lib.RATIO)
    im = Image.new('RGBA', (taille, H), (0, 0, 0, 0))
    cx, cy, w, h = taille / 2, H * lib.ANCRE_Y, taille / 2, taille / 4
    ImageDraw.Draw(im).polygon([(cx, cy - h), (cx + w, cy), (cx, cy + h), (cx - w, cy)], fill=col)
    return im


def lueur_ville(taille):
    from PIL import Image, ImageDraw, ImageFilter
    H = round(taille * lib.RATIO)
    im = Image.new('RGBA', (taille, H), (255, 196, 110, 0))
    a = Image.new('L', (taille, H), 0)
    cx, cy = taille / 2, H * lib.ANCRE_Y
    ImageDraw.Draw(a).ellipse((cx - taille * 0.42, cy - taille * 0.21, cx + taille * 0.42, cy + taille * 0.21), fill=150)
    im.putalpha(a.filter(ImageFilter.GaussianBlur(taille / 14)))
    return im


def enregistrer(im, chemin):
    im.save(chemin, 'WEBP', lossless=True, quality=100, method=6, exif=b'')


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--theme', default='art-deco')
    ap.add_argument('--palette', default='jour')
    ap.add_argument('--taille', type=int, default=192)
    ap.add_argument('--seul', default='')
    ap.add_argument('--echantillons', type=int, default=32)
    ap.add_argument('--sortie', default='')
    o = ap.parse_args(argv)
    from PIL import Image
    nuit = o.palette == 'nuit'
    if o.theme == 'art-deco':
        mod = importlib.import_module('art_deco'); cls = mod.ArtDeco
    else:
        sys.path.insert(0, os.path.join(THEMES, 'faience', 'scripts'))
        mod = importlib.import_module('faience'); cls = mod.Faience
    pal = mod.NUIT if nuit else mod.JOUR
    dossier = o.sortie or os.path.join(THEMES, o.theme, 'sprites', o.palette, str(o.taille))
    os.makedirs(dossier, exist_ok=True)
    tmp = tempfile.mkdtemp()
    faits = []
    for nom, genre, fn in liste():
        if o.seul and not any(s and s in nom for s in o.seul.split(',')):
            continue
        sc = lib.nouvelle_scene()
        F.S = cls(pal, nuit)
        cam = lib.regler(sc, o.taille, 'facettes', o.echantillons)
        cls.lumiere(sc, nuit) if hasattr(cls, 'lumiere') else None
        if nuit and not hasattr(cls, 'lumiere'):
            sun = sc.objects['soleil']
            sun.data.energy = 2.2
            sun.data.color = (0.72, 0.8, 1.0)
            bg = sc.world.node_tree.nodes['Background']
            bg.inputs['Color'].default_value = (0.42, 0.5, 0.85, 1)
            bg.inputs['Strength'].default_value = 0.7
        fn(random.Random(zlib.crc32(nom.encode())))
        if genre in ('objet', 'monstre', 'plat'):
            lib.capteur_ombre(F.S.T)
        lib.viser(cam, (0, 0, F.S.T))
        png = os.path.join(tmp, nom + '.png')
        lib.rendre(png)
        im = Image.open(png).convert('RGBA')
        if genre in ('objet', 'monstre', 'plat'):
            im = nettoyer(im)
        if genre == 'monstre':
            im = contour_clair(im, o.taille, nuit)
        enregistrer(im, os.path.join(dossier, nom + '.webp'))
        faits.append(nom)
        print('ok', nom, flush=True)
    if not o.seul:
        Image.open(os.path.join(dossier, 'merveille_tour_veil.webp')).save(os.path.join(dossier, 'merveille_veil.webp'), 'WEBP', lossless=True, method=6)
        faits.insert(faits.index('merveille_tour_crocs'), 'merveille_veil')
        enregistrer(losange(o.taille, (12, 16, 24, 140) if nuit else (255, 255, 255, 148)), os.path.join(dossier, 'calque.webp'))
        enregistrer(losange(o.taille, (6, 10, 34, 120) if nuit else (18, 30, 78, 128)), os.path.join(dossier, 'voile_nuit.webp'))
        enregistrer(lueur_ville(o.taille), os.path.join(dossier, 'lueur_ville.webp'))
        faits += ['calque', 'voile_nuit', 'lueur_ville']
        with open(os.path.join(dossier, 'sprites.json'), 'w', encoding='utf-8') as f:
            json.dump({'theme': o.theme, 'format': 'webp sans perte', 'taille': [o.taille, round(o.taille * lib.RATIO)],
                       'ancre_px': [o.taille / 2, round(o.taille * lib.RATIO) * lib.ANCRE_Y], 'losange': [o.taille, o.taille // 2],
                       'epaisseur_case': F.S.T, 'palette': o.palette, 'sprites': faits}, f, ensure_ascii=False, indent=1)


main()
