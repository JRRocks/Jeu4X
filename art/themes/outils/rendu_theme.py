# Rend toutes les pièces d'un thème (art/themes/<thème>/style.py), de jour et de nuit, en WebP sans perte.
# Usage : python rendu_theme.py --theme jouet-bois [--moment jour|nuit] [--seul NOM] [--echantillons 48]
# Contrat des sprites : celui de art/README.md (192 × 240 px, ancre au centre du dessus de la case,
# à (96 ; 163) px, même caméra et même ordre de dessin), avec la palette, la forme, la matière et la lumière du thème.
import argparse
import importlib.util
import json
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', '..', 'blender'))
sys.path.insert(0, ICI)
import bpy  # noqa: E402
from mathutils import Vector  # noqa: E402
import lib  # noqa: E402
import modeles as M  # noqa: E402
import habillage as H  # noqa: E402
import finition as F  # noqa: E402

TAILLE = 192
UNITES = ['eclaireur', 'lancier', 'archer', 'cavalier', 'catapulte']
PROPRES = {'crocs': 'coureur', 'mur': 'pavois', 'veil': 'astronome', 'vents': 'planeur'}


def liste():
    """Même liste et mêmes noms que art/sprites/*/sprites.json ; genre : terrain, objet, unite, monstre, anneau."""
    s = [(f'terrain_{t}', 'terrain', (lambda t: lambda p, T: M.terrain(p, t, T))(t)) for t in 'PFCME']
    s += [('nuage', 'terrain', lambda p, T: M.nuage(p, T))]
    for k in lib.CLANS:
        for u in UNITES + [PROPRES[k]]:
            s.append((f'unite_{k}_{u}', 'unite', (lambda k, u: lambda p, T: M.unite(p, k, u, T, 'trapu'))(k, u)))
        s.append((f'anneau_{k}', 'anneau', (lambda k: lambda p, T: M.anneau(p, k, T))(k)))
    s.append(('village', 'objet', lambda p, T: M.village(p, T)))
    for k in lib.CLANS:
        for n in range(1, 6):
            s.append((f'ville_{k}_{n}', 'objet', (lambda k, n: lambda p, T: M.ville(p, k, n, T))(k, n)))
        s.append((f'capitale_{k}', 'objet', (lambda k: lambda p, T: M.capitale(p, k, T))(k)))
    s += [('remparts_arriere', 'objet', lambda p, T: M.remparts(p, T, 'arriere')),
          ('remparts_avant', 'objet', lambda p, T: M.remparts(p, T, 'avant')),
          ('marche', 'objet', lambda p, T: M.marche(p, T)),
          ('champ', 'objet', lambda p, T: M.champ(p, T)),
          ('cueillette', 'objet', lambda p, T: M.cueillette(p, T)),
          ('carriere', 'objet', lambda p, T: M.carriere(p, T)),
          ('ruine', 'objet', lambda p, T: M.ruine(p, T)),
          ('merveille_veil', 'objet', lambda p, T: M.merveille(p, 'veil', T))]
    for k in lib.CLANS:
        s += [(f'merveille_tour_{k}', 'objet', (lambda k: lambda p, T: M.merveille(p, k, T))(k)),
              (f'merveille_arene_{k}', 'objet', (lambda k: lambda p, T: M.arene(p, k, T))(k)),
              (f'merveille_verger_{k}', 'objet', (lambda k: lambda p, T: M.verger(p, k, T))(k))]
    s += [('monstre_mist_prowler', 'monstre', lambda p, T: M.rodeur(p, T)),
          ('monstre_tide_howler', 'monstre', lambda p, T: M.hurle_maree(p, T)),
          ('monstre_glow_eater', 'monstre', lambda p, T: M.mange_lueur(p, T)),
          ('antre', 'objet', lambda p, T: M.antre(p, T))]
    return s


def charger(theme):
    chemin = os.path.join(ICI, '..', theme, 'style.py')
    spec = importlib.util.spec_from_file_location('style', chemin)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod.STYLE


def palette(st, moment):
    p = dict(lib.PAL['jour'])
    p.update(st.get('pal', {}))
    if moment == 'nuit':
        p.update(st.get('pal_nuit', {}))
    return p


def agrandir(facteur, T):
    """Pièces plus grosses sur leur case (formes resserrées), autour du centre du dessus de la case."""
    if facteur == 1:
        return
    for ob in bpy.context.scene.objects:
        if ob.parent is None and ob.type in ('MESH', 'EMPTY') and not ob.is_shadow_catcher:
            ob.location = Vector((ob.location.x * facteur, ob.location.y * facteur, T + (ob.location.z - T) * facteur))
            ob.scale = ob.scale * facteur


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--theme', required=True)
    ap.add_argument('--moment', default='jour,nuit')
    ap.add_argument('--seul', default='')
    ap.add_argument('--echantillons', type=int, default=48)
    o = ap.parse_args(argv)
    st = charger(o.theme)
    T = 0.2
    racine = os.path.join(ICI, '..', o.theme, 'sprites')
    for moment in o.moment.split(','):
        dossier = os.path.join(racine, moment, '192')
        os.makedirs(dossier, exist_ok=True)
        p = palette(st, moment)
        faits = []
        for nom, genre, fn in liste():
            if o.seul and o.seul not in nom:
                continue
            sc = lib.nouvelle_scene()
            cam = lib.regler(sc, TAILLE, 'facettes', o.echantillons)
            fn(p, T)
            if genre in ('unite', 'monstre'):
                agrandir(st.get('echelle_unites', 1.0), T)
            elif genre == 'objet':
                agrandir(st.get('echelle_lieux', 1.0), T)
            if genre != 'terrain':
                lib.capteur_ombre(T)
            H.formes(st)
            H.matieres(st, moment)
            H.lumiere(sc, cam, st, moment)
            lib.viser(cam, (0, 0, T))
            tmp = os.path.join(dossier, nom + '.png')
            lib.rendre(tmp)
            F.finir(tmp, st, moment, genre)
            faits.append(nom)
            print('ok', moment, nom, flush=True)
        if not o.seul:
            faits += F.calques(dossier, st, moment, TAILLE)
            faits += F.flous(dossier, st, moment, faits)
            H_ = round(TAILLE * lib.RATIO)
            with open(os.path.join(dossier, 'sprites.json'), 'w', encoding='utf-8') as f:
                json.dump({'theme': o.theme, 'moment': moment, 'format': 'webp sans perte', 'taille': [TAILLE, H_],
                           'ancre_px': [TAILLE / 2, round(H_ * lib.ANCRE_Y, 1)], 'losange': [TAILLE, TAILLE // 2], 'epaisseur_case': T,
                           'sprites': faits}, f, ensure_ascii=False, indent=1)


main()
