# Rend les sprites du jeu en PNG transparents.
# Usage : python rendu.py --palette jour --taille 192 [--epaisseur epaisse|fine] [--ombrage facettes|doux]
#                         [--proportions trapu|elance] [--quoi terrains,unites,villes] [--sortie DOSSIER]
# Chaque image fait taille × 1,25 taille px ; le losange de la case occupe toute la largeur (taille × taille/2) ;
# l'ancre (centre du dessus de la case) est à (0,5 ; 0,68) de l'image, soit 0,85 taille depuis le haut.
import argparse
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import lib  # noqa: E402
import modeles as M  # noqa: E402

UNITES = ['eclaireur', 'lancier', 'archer', 'cavalier', 'catapulte']
PROPRES = {'crocs': 'coureur', 'mur': 'pavois', 'veil': 'astronome', 'vents': 'planeur'}


def liste(quoi):
    s = []
    if 'terrains' in quoi:
        s += [(f'terrain_{t}', 'terrain', (lambda t: lambda p, T, o: M.terrain(p, t, T))(t)) for t in 'PFCME']
        s += [('nuage', 'terrain', lambda p, T, o: M.nuage(p, T))]
    if 'unites' in quoi:
        for k in lib.CLANS:
            for u in UNITES + [PROPRES[k]]:
                s.append((f'unite_{k}_{u}', 'objet', (lambda k, u: lambda p, T, o: M.unite(p, k, u, T, o.proportions))(k, u)))
            s.append((f'anneau_{k}', 'objet', (lambda k: lambda p, T, o: M.anneau(p, k, T))(k)))
    if 'villes' in quoi:
        s.append(('village', 'objet', lambda p, T, o: M.village(p, T)))
        for k in lib.CLANS:
            for n in range(1, 6):
                s.append((f'ville_{k}_{n}', 'objet', (lambda k, n: lambda p, T, o: M.ville(p, k, n, T))(k, n)))
            s.append((f'capitale_{k}', 'objet', (lambda k: lambda p, T, o: M.capitale(p, k, T))(k)))
        s += [('remparts_arriere', 'objet', lambda p, T, o: M.remparts(p, T, 'arriere')),
              ('remparts_avant', 'objet', lambda p, T, o: M.remparts(p, T, 'avant')),
              ('marche', 'objet', lambda p, T, o: M.marche(p, T)),
              ('champ', 'objet', lambda p, T, o: M.champ(p, T)),
              ('cueillette', 'objet', lambda p, T, o: M.cueillette(p, T)),
              ('carriere', 'objet', lambda p, T, o: M.carriere(p, T)),
              ('ruine', 'objet', lambda p, T, o: M.ruine(p, T)),
              ('merveille_veil', 'objet', lambda p, T, o: M.merveille(p, 'veil', T))]
        for k in lib.CLANS:
            s += [(f'merveille_tour_{k}', 'objet', (lambda k: lambda p, T, o: M.merveille(p, k, T))(k)),
                  (f'merveille_arene_{k}', 'objet', (lambda k: lambda p, T, o: M.arene(p, k, T))(k)),
                  (f'merveille_verger_{k}', 'objet', (lambda k: lambda p, T, o: M.verger(p, k, T))(k))]
    if 'monstres' in quoi:
        s += [('monstre_mist_prowler', 'monstre', lambda p, T, o: M.rodeur(p, T)),
              ('monstre_tide_howler', 'monstre', lambda p, T, o: M.hurle_maree(p, T)),
              ('monstre_glow_eater', 'monstre', lambda p, T, o: M.mange_lueur(p, T)),
              ('antre', 'objet', lambda p, T, o: M.antre(p, T))]
    return s


def contour_clair(chemin, taille, nuit):
    """Contour clair autour des monstres, pour les lire dans le noir (nuit.md § 7)."""
    from PIL import Image, ImageFilter
    im = Image.open(chemin).convert('RGBA')
    a = im.split()[3].point(lambda v: 255 if v > 245 else 0)
    r = max(1, round(taille / 64))
    bord = a.filter(ImageFilter.MaxFilter(2 * r + 1)).point(lambda v: (230 if nuit else 200) if v else 0)
    fond = Image.new('RGBA', im.size, (226, 232, 255, 0) if nuit else (255, 255, 255, 0))
    fond.putalpha(bord)
    fond.alpha_composite(im)
    fond.save(chemin)


def nettoyer(chemin):
    """Efface le voile presque invisible que le capteur d'ombre laisse sur toute la case."""
    try:
        from PIL import Image
    except ImportError:
        return
    im = Image.open(chemin)
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a < 10:
                px[x, y] = (0, 0, 0, 0)
    im.save(chemin)


def calque(chemin, taille, nuit):
    """Voile « vue autrefois », en 2D : le losange du dessus de la case, semi-transparent."""
    from PIL import Image, ImageDraw
    H = round(taille * lib.RATIO)
    im = Image.new('RGBA', (taille, H), (0, 0, 0, 0))
    cx, cy, w, h = taille / 2, H * lib.ANCRE_Y, taille / 2, taille / 4
    col = (12, 16, 24, 140) if nuit else (255, 255, 255, 148)
    ImageDraw.Draw(im).polygon([(cx, cy - h), (cx + w, cy), (cx, cy + h), (cx - w, cy)], fill=col)
    im.save(chemin)


def voile_nuit(chemin, taille, nuit):
    """Voile bleu de la nuit du jeu (nuit.md § 7), posé sur chaque case ; distinct du mode sombre de l'interface."""
    from PIL import Image, ImageDraw
    H = round(taille * lib.RATIO)
    im = Image.new('RGBA', (taille, H), (0, 0, 0, 0))
    cx, cy, w, h = taille / 2, H * lib.ANCRE_Y, taille / 2, taille / 4
    col = (6, 10, 34, 120) if nuit else (18, 30, 78, 128)
    ImageDraw.Draw(im).polygon([(cx, cy - h), (cx + w, cy), (cx, cy + h), (cx - w, cy)], fill=col)
    im.save(chemin)


def lueur_ville(chemin, taille):
    """Halo chaud des feux d'une ville la nuit, sous la ville (ordre 3,5)."""
    from PIL import Image, ImageDraw, ImageFilter
    H = round(taille * lib.RATIO)
    im = Image.new('RGBA', (taille, H), (255, 196, 110, 0))
    a = Image.new('L', (taille, H), 0)
    cx, cy = taille / 2, H * lib.ANCRE_Y
    ImageDraw.Draw(a).ellipse((cx - taille * 0.42, cy - taille * 0.21, cx + taille * 0.42, cy + taille * 0.21), fill=150)
    a = a.filter(ImageFilter.GaussianBlur(taille / 14))
    im.putalpha(a)
    im.save(chemin)


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--palette', default='jour')
    ap.add_argument('--taille', type=int, default=192)
    ap.add_argument('--epaisseur', default='epaisse')
    ap.add_argument('--ombrage', default='facettes')
    ap.add_argument('--proportions', default='trapu')
    ap.add_argument('--quoi', default='terrains,unites,villes,monstres')
    ap.add_argument('--seul', default='')
    ap.add_argument('--echantillons', type=int, default=48)
    ap.add_argument('--sortie', default='')
    o = ap.parse_args(argv)
    T = 0.2 if o.epaisseur == 'epaisse' else 0.06
    p = lib.PAL[o.palette]
    racine = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'sprites')
    dossier = o.sortie or os.path.join(racine, f'{o.epaisseur}-{o.ombrage}-{o.proportions}', o.palette, str(o.taille))
    os.makedirs(dossier, exist_ok=True)
    faits = []
    for nom, genre, fn in liste(o.quoi.split(',')):
        if o.seul and o.seul not in nom:
            continue
        sc = lib.nouvelle_scene()
        cam = lib.regler(sc, o.taille, o.ombrage, o.echantillons)
        fn(p, T, o)
        if genre in ('objet', 'monstre'):
            lib.capteur_ombre(T)
        lib.viser(cam, (0, 0, T))
        lib.rendre(os.path.join(dossier, nom + '.png'))
        if genre in ('objet', 'monstre'):
            nettoyer(os.path.join(dossier, nom + '.png'))
        if genre == 'monstre':
            contour_clair(os.path.join(dossier, nom + '.png'), o.taille, o.palette == 'nuit')
        faits.append(nom)
        print('ok', nom, flush=True)
    if not o.seul:
        calque(os.path.join(dossier, 'calque.png'), o.taille, o.palette == 'nuit')
        faits.append('calque')
        voile_nuit(os.path.join(dossier, 'voile_nuit.png'), o.taille, o.palette == 'nuit')
        lueur_ville(os.path.join(dossier, 'lueur_ville.png'), o.taille)
        faits += ['voile_nuit', 'lueur_ville']
    with open(os.path.join(dossier, 'sprites.json'), 'w', encoding='utf-8') as f:
        json.dump({'taille': [o.taille, round(o.taille * lib.RATIO)], 'ancre_px': [o.taille / 2, round(o.taille * lib.RATIO) * lib.ANCRE_Y], 'losange': [o.taille, o.taille // 2],
                   'epaisseur_case': T, 'variante': [o.epaisseur, o.ombrage, o.proportions], 'palette': o.palette,
                   'sprites': faits}, f, ensure_ascii=False, indent=1)


main()
