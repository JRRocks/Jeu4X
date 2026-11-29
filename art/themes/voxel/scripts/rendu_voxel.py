# Rend les sprites du thème Voxel selon le contrat d'art/README.md, puis les enregistre en WebP sans perte.
#   python rendu_voxel.py --palette jour --taille 192 [--seul nom] [--echantillons 32] [--sortie DOSSIER]
# Caméra, ancre et soleil viennent d'art/blender/lib.py (le contrat commun à tous les thèmes).
import argparse
import json
import os
import random
import sys
import tempfile
import zlib

ICI = os.path.dirname(os.path.abspath(__file__))
RACINE = os.path.abspath(os.path.join(ICI, '..', '..', '..', '..'))
sys.path.insert(0, os.path.join(RACINE, 'art', 'blender'))
sys.path.insert(0, ICI)
import lib  # noqa: E402  (caméra et lumière du contrat)
import voxel as V  # noqa: E402

UNITES = ['eclaireur', 'lancier', 'archer', 'cavalier', 'catapulte']
PROPRES = {'crocs': 'coureur', 'mur': 'pavois', 'veil': 'astronome', 'vents': 'planeur'}


def liste():
    s = [(f'terrain_{t}', 'terrain', (lambda t: lambda p, r: V.terrain(p, t, r))(t)) for t in 'PFCME']
    s.append(('nuage', 'terrain', lambda p, r: V.nuage(p, r)))
    for k in V.CLANS:
        for u in UNITES + [PROPRES[k]]:
            s.append((f'unite_{k}_{u}', 'objet', (lambda k, u: lambda p, r: V.unite(p, k, u, r))(k, u)))
        s.append((f'anneau_{k}', 'plat', (lambda k: lambda p, r: V.anneau(p, k))(k)))
    s.append(('village', 'objet', lambda p, r: V.village(p, r)))
    for k in V.CLANS:
        for n in range(1, 6):
            s.append((f'ville_{k}_{n}', 'objet', (lambda k, n: lambda p, r: V.ville(p, k, n, r))(k, n)))
        s.append((f'capitale_{k}', 'objet', (lambda k: lambda p, r: V.capitale(p, k))(k)))
    s += [('remparts_arriere', 'objet', lambda p, r: V.remparts(p, 'arriere')),
          ('remparts_avant', 'objet', lambda p, r: V.remparts(p, 'avant')),
          ('marche', 'objet', V.marche), ('champ', 'objet', V.champ), ('cueillette', 'objet', V.cueillette),
          ('carriere', 'objet', V.carriere), ('ruine', 'objet', V.ruine)]
    for k in V.CLANS:
        s += [(f'merveille_tour_{k}', 'objet', (lambda k: lambda p, r: V.tour(p, k, r))(k)),
              (f'merveille_arene_{k}', 'objet', (lambda k: lambda p, r: V.arene(p, k, r))(k)),
              (f'merveille_verger_{k}', 'objet', (lambda k: lambda p, r: V.verger(p, k, r))(k))]
    s += [('monstre_mist_prowler', 'monstre', V.rodeur), ('monstre_tide_howler', 'monstre', V.hurle_maree),
          ('monstre_glow_eater', 'monstre', V.mange_lueur), ('antre', 'objet', V.antre)]
    return s


def contour_clair(im, taille, nuit):
    """Contour clair autour des monstres, pour les lire dans le noir (nuit.md § 7)."""
    from PIL import Image, ImageFilter
    a = im.split()[3].point(lambda v: 255 if v > 245 else 0)
    r = max(1, round(taille / 64))
    bord = a.filter(ImageFilter.MaxFilter(2 * r + 1)).point(lambda v: (230 if nuit else 200) if v else 0)
    fond = Image.new('RGBA', im.size, (226, 232, 255, 0) if nuit else (255, 255, 255, 0))
    fond.putalpha(bord)
    fond.alpha_composite(im)
    return fond


def nettoyer(im):
    """Efface le voile presque invisible que le capteur d'ombre laisse sur la case."""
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
    im = Image.new('RGBA', (taille, H), (255, 190, 100, 0))
    a = Image.new('L', (taille, H), 0)
    cx, cy = taille / 2, H * lib.ANCRE_Y
    ImageDraw.Draw(a).rectangle((cx - taille * 0.34, cy - taille * 0.17, cx + taille * 0.34, cy + taille * 0.17), fill=150)
    a = a.filter(ImageFilter.GaussianBlur(taille / 14))
    im.putalpha(a)
    return im


def enregistrer(im, chemin):
    im.save(chemin, 'WEBP', lossless=True, quality=100, method=6, exif=b'')


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--palette', default='jour')
    ap.add_argument('--taille', type=int, default=192)
    ap.add_argument('--seul', default='')
    ap.add_argument('--echantillons', type=int, default=32)
    ap.add_argument('--sortie', default='')
    o = ap.parse_args(argv)
    from PIL import Image
    nuit = o.palette == 'nuit'
    p = V.NUIT if nuit else V.JOUR
    dossier = o.sortie or os.path.join(ICI, '..', 'sprites', o.palette, str(o.taille))
    os.makedirs(dossier, exist_ok=True)
    tmp = tempfile.mkdtemp()
    faits = []
    for nom, genre, fn in liste():
        if o.seul and not any(s and s in nom for s in o.seul.split(',')):
            continue
        sc = lib.nouvelle_scene()
        V._MATS.clear()
        V.EMET.clear()
        if nuit:   # fenêtres allumées, yeux qui brillent
            V.EMET.update({p['fenetre']: 3.0, p['oeil']: 5.0, '#FFE58A': 5.0})
        else:
            V.EMET.update({p['oeil']: 2.5, '#FFE58A': 3.0})
        cam = lib.regler(sc, o.taille, 'facettes', o.echantillons)
        if nuit:   # lune bleutée et ciel sombre : même direction de lumière que le jour
            sun = sc.objects['soleil']
            sun.data.energy = 2.4
            sun.data.color = (0.72, 0.8, 1.0)
            bg = sc.world.node_tree.nodes['Background']
            bg.inputs['Color'].default_value = (0.42, 0.5, 0.85, 1)
            bg.inputs['Strength'].default_value = 0.75
        fn(p, random.Random(zlib.crc32(nom.encode())))
        if genre in ('objet', 'monstre', 'plat'):
            lib.capteur_ombre(V.T)
        lib.viser(cam, (0, 0, V.T))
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
        # alias attendu par le jeu
        Image.open(os.path.join(dossier, 'merveille_tour_veil.webp')).save(os.path.join(dossier, 'merveille_veil.webp'), 'WEBP', lossless=True, method=6)
        faits.insert(faits.index('merveille_tour_crocs'), 'merveille_veil')
        enregistrer(losange(o.taille, (12, 16, 24, 140) if nuit else (255, 255, 255, 148)), os.path.join(dossier, 'calque.webp'))
        enregistrer(losange(o.taille, (6, 10, 34, 120) if nuit else (18, 30, 78, 128)), os.path.join(dossier, 'voile_nuit.webp'))
        enregistrer(lueur_ville(o.taille), os.path.join(dossier, 'lueur_ville.webp'))
        faits += ['calque', 'voile_nuit', 'lueur_ville']
        with open(os.path.join(dossier, 'sprites.json'), 'w', encoding='utf-8') as f:
            json.dump({'theme': 'voxel', 'format': 'webp sans perte', 'taille': [o.taille, round(o.taille * lib.RATIO)],
                       'ancre_px': [o.taille / 2, round(o.taille * lib.RATIO) * lib.ANCRE_Y], 'losange': [o.taille, o.taille // 2],
                       'epaisseur_case': V.T, 'palette': o.palette, 'sprites': faits}, f, ensure_ascii=False, indent=1)


main()
