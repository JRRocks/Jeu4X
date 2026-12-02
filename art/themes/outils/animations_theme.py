# Animations d'attaque d'un thème (D-56, D-57), au format arrêté par S6.2 et S7 (docs/performances/animations.md) :
# une bande par attaque (type × clan), 12 images au plus de 192 × 240 côte à côte, même ancre que les sprites,
# WebP avec perte qualité 90 et alpha 100, jour seulement, l'unité tournée vers la droite et le bas de l'écran.
# L'application fait l'élan, le coup reçu, la mort, le déplacement et le vol des projectiles.
# Usage : python animations_theme.py --theme jouet-bois [--seul lancier] [--clans crocs] [--echantillons 32]
import argparse
import importlib.util
import json
import math
import os
import sys
import tempfile

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', '..', 'blender'))
sys.path.insert(0, ICI)
import bpy  # noqa: E402
from mathutils import Matrix, Vector  # noqa: E402
import lib  # noqa: E402
import modeles as M  # noqa: E402
import habillage as H  # noqa: E402
import finition as F  # noqa: E402
from PIL import Image  # noqa: E402

TAILLE, T, N, FPS = 192, 0.2, 12, 14          # 12 images à 14 images/s : 0,86 s (D-57 : vers 0,8 à 1 seconde)
COMMUNS = ['eclaireur', 'lancier', 'archer', 'cavalier', 'catapulte']
PROPRES = {'crocs': 'coureur', 'mur': 'pavois', 'veil': 'astronome', 'vents': 'planeur'}


def charger(theme):
    spec = importlib.util.spec_from_file_location('style', os.path.join(ICI, '..', theme, 'style.py'))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod.STYLE


def courbe(t, cles):
    """Valeur au temps t (image) d'après des clés [(image, valeur)], avec un lissage doux entre deux clés."""
    if t <= cles[0][0]:
        return cles[0][1]
    for (t0, v0), (t1, v1) in zip(cles, cles[1:]):
        if t <= t1:
            u = (t - t0) / (t1 - t0)
            u = u * u * (3 - 2 * u)
            return v0 + (v1 - v0) * u
    return cles[-1][1]


def objets(nom):
    return [o for o in bpy.context.scene.objects if o.name.split('.')[0] == nom]


def pivot(objs, point, rotz=0.0, axe='y'):
    """Un pivot (objet vide) au point du monde donné, tourné de rotz ; les objets y sont accrochés sans bouger.
    L'arme tourne ensuite autour de l'axe x ou y du pivot."""
    e = bpy.data.objects.new('pivot', None)
    bpy.context.scene.collection.objects.link(e)
    e.location = point
    e.rotation_euler = (0, 0, rotz)
    e['rotz'], e['axe'] = rotz, axe
    bpy.context.view_layer.update()
    for o in objs:
        mw = o.matrix_world.copy()
        o.parent = e
        o.matrix_parent_inverse = e.matrix_world.inverted()
        o.matrix_world = mw
    return e


def monde(groupe, local):
    return groupe.matrix_world @ Vector(local)


class Pose:
    """Les pivots d'une unité : la racine (tout le corps, pied au centre de la case) et ses armes."""

    def __init__(self, typ, echelle):
        bpy.context.view_layer.update()
        self.typ = typ
        self.g = [o for o in bpy.context.scene.objects if o.name.startswith('unite') and o.type == 'EMPTY'][0]
        self.racine = pivot([self.g], Vector((0, 0, T)))
        self.racine.scale = (echelle,) * 3
        self.p = {}
        g = self.g
        if typ == 'lancier':
            self.p['arme'] = pivot(objets('hampe') + objets('pointe'), monde(g, (0.15, -0.02, T + 0.2)))
        elif typ == 'archer':
            self.p['arme'] = pivot(objets('arc') + objets('corde'), monde(g, (-0.12, -0.06, T + 0.2)))
            self.p['corde'] = objets('corde')
        elif typ == 'eclaireur':
            self.p['arme'] = pivot(objets('baton') + objets('fanion'), monde(g, (-0.15, -0.02, T + 0.18)))
        elif typ == 'coureur':
            lames = objets('lame')
            self.p['g'] = pivot([l for l in lames if l.location.x < 0], monde(g, (-0.2, -0.08, T + 0.2)))
            self.p['d'] = pivot([l for l in lames if l.location.x > 0], monde(g, (0.2, -0.08, T + 0.2)))
        elif typ == 'pavois':
            self.p['arme'] = pivot(objets('pavois') + objets('bande'), monde(g, (0, -0.15, T + 0.05)))
        elif typ == 'astronome':
            self.p['arme'] = pivot(objets('lunette'), monde(g, (0.06, -0.04, T + 0.22)))
            self.p['etoile'] = objets('etoile')
        elif typ == 'planeur':
            self.p['ailes'] = objets('aile')
        elif typ == 'cavalier':
            self.p['arme'] = pivot(objets('lance') + objets('pointe'), monde(g, (0.11, -0.05, T + 0.3)), M.FACE, 'y')
        elif typ == 'catapulte':
            self.p['arme'] = pivot(objets('bras') + objets('pierre'), monde(g, (0, 0.06, T + 0.14)), M.FACE, 'x')
            self.p['pierre'] = objets('pierre')

    def corps(self, pench=0.0, dz=0.0, dx=0.0, ecrase=1.0):
        """Pench : penché vers la cible (degrés, autour de l'axe y du monde) ; dz : saut ; ecrase : écrasement."""
        r = self.racine
        r.rotation_euler = (0, math.radians(pench), 0)
        r.location = (dx, 0, T + dz)
        s = r.scale.x if not hasattr(self, 'e0') else self.e0
        self.e0 = s
        r.scale = (s * (2 - ecrase) ** 0.5, s * (2 - ecrase) ** 0.5, s * ecrase)

    def arme(self, rot=0.0, dx=0.0, dz=0.0, cle='arme'):
        e = self.p[cle]
        a = math.radians(rot)
        e.rotation_euler = (a, 0, e['rotz']) if e['axe'] == 'x' else (0, a, e['rotz'])
        base = e.get('base')
        if base is None:
            e['base'] = list(e.location)
            base = e['base']
        e.location = (base[0] + dx, base[1], base[2] + dz)


# ---------- Les gestes (D-56, animations.md § 2), 12 images ----------
def geste(pose, typ, t):
    c = lambda cles: courbe(t, cles)  # noqa: E731
    if typ == 'lancier':      # abaisse la lance, la ramène, se fend et pique (coup image 5)
        pose.corps(c([(0, 0), (3, -8), (5, 20), (7, 14), (11, 0)]), 0, c([(0, 0), (3, -0.04), (5, 0.08), (11, 0)]))
        pose.arme(c([(0, 0), (2, 75), (5, 82), (8, 75), (11, 0)]), c([(0, 0), (3, -0.1), (5, 0.18), (8, 0.05), (11, 0)]), c([(0, 0), (2, 0.05), (8, 0.05), (11, 0)]))
    elif typ == 'archer':     # tend la corde, lâche (tir image 6) ; l'arc tressaute
        pose.corps(c([(0, 0), (4, -5), (6, 3), (8, -1), (11, 0)]))
        pose.arme(c([(0, 0), (6, 0), (7, 8), (8, -5), (9, 3), (11, 0)]), c([(0, 0), (2, 0.03), (11, 0)]))
        for o in pose.p['corde']:
            o.scale = (1, 1 + c([(0, 0), (4, 1.6), (6, 1.6), (6.5, 0), (11, 0)]) * 2, 1)
    elif typ == 'eclaireur':  # sautille, frappe vive du bout de la hampe (coup image 4)
        pose.corps(c([(0, 0), (2, -4), (4, 12), (6, 2), (11, 0)]), c([(0, 0), (2, 0.08), (4, 0.0), (6, 0.05), (8, 0), (11, 0)]))
        pose.arme(c([(0, 0), (2, -20), (4, 70), (6, 40), (11, 0)]))
    elif typ == 'coureur':    # bondit, frappe des deux lames en croix, repart d'un saut (coup image 5)
        pose.corps(c([(0, 0), (3, 8), (5, 16), (7, -8), (9, -4), (11, 0)]), c([(0, 0), (2, 0.04), (4, 0.16), (5, 0.04), (7, 0.12), (9, 0.0), (11, 0)]),
                   c([(0, 0), (5, 0.05), (8, -0.04), (11, 0)]))
        pose.arme(c([(0, 0), (3, -50), (5, 70), (7, 20), (11, 0)]), cle='g')
        pose.arme(c([(0, 0), (3, -60), (5, 60), (7, 15), (11, 0)]), cle='d')
    elif typ == 'pavois':     # lève le pavois, avance d'un pas, frappe du bouclier (coup image 5), le replante
        pose.corps(c([(0, 0), (3, -4), (5, 12), (7, 6), (11, 0)]), 0, c([(0, 0), (5, 0.05), (11, 0)]))
        pose.arme(c([(0, 0), (3, -8), (5, 10), (8, 0)]), c([(0, 0), (5, 0.12), (8, 0.02), (11, 0)]), c([(0, 0), (2, 0.08), (5, 0.06), (8, 0.0)]))
    elif typ == 'astronome':  # lève sa longue-vue, l'étoile brille (pas d'attaque)
        pose.corps(c([(0, 0), (4, -6), (9, -6), (11, 0)]))
        pose.arme(c([(0, 0), (4, -35), (9, -35), (11, 0)]), 0, c([(0, 0), (4, 0.06), (9, 0.06), (11, 0)]))
        k = c([(0, 1), (4, 1), (6, 2.2), (8, 1.6), (10, 2.0), (11, 1)])
        for o in pose.p['etoile']:
            o.scale = (k, k, k)
    elif typ == 'planeur':    # s'élève, pique sur la cible (coup image 7), remonte
        pose.corps(c([(0, 0), (3, -6), (7, 24), (9, 8), (11, 0)]), c([(0, 0), (3, 0.2), (5, 0.24), (7, 0.04), (9, 0.14), (11, 0)]))
        for o in pose.p['ailes']:
            o.rotation_euler = (0, math.radians(c([(0, 0), (2, 18), (3, -6), (4, 14), (7, -10), (9, 10), (11, 0)])) * (1 if o.data.vertices[1].co.x > 0 else -1), 0)
    elif typ == 'cavalier':   # se cabre, couche la lance, charge au galop, frappe (coup image 7), revient au trot
        pose.corps(c([(0, 0), (2, -16), (4, 6), (5, -4), (6, 8), (7, 10), (9, -3), (11, 0)]), c([(0, 0), (2, 0.06), (4, 0.0), (5, 0.05), (6, 0), (7, 0.02), (9, 0.03), (11, 0)]),
                   c([(0, 0), (2, -0.03), (7, 0.07), (11, 0)]))
        pose.arme(c([(0, 0), (3, 65), (7, 72), (9, 60), (11, 0)]), c([(0, 0), (7, 0.1), (11, 0)]))
    elif typ == 'catapulte':  # arme le bras vers l'arrière, le lâche d'un coup (tir image 7) ; le chevalet saute
        pose.corps(0, c([(0, 0), (7, 0), (8, 0.06), (9, 0), (10, 0.02), (11, 0)]), 0, c([(0, 1), (5, 0.94), (7, 0.94), (8, 1.04), (9, 1), (11, 1)]))
        pose.arme(c([(0, 0), (5, -40), (7, -40), (7.6, 70), (9, 55), (11, 0)]))
        for o in pose.p['pierre']:
            o.hide_render = t > 7.4


# coup = image où le coup porte (effet d'impact, coup reçu) ; tir = image où part le projectile
TEMPS = {'lancier': {'coup': 5}, 'archer': {'tir': 6, 'projectile': 'projectile_fleche'}, 'eclaireur': {'coup': 4},
         'coureur': {'coup': 5}, 'pavois': {'coup': 5}, 'astronome': {'coup': None, 'action': 'lunette'},
         'planeur': {'coup': 7}, 'cavalier': {'coup': 7}, 'catapulte': {'tir': 7, 'projectile': 'projectile_pierre'}}
ELAN = {'lancier': 0.25, 'archer': 0.0, 'eclaireur': 0.15, 'coureur': 0.5, 'pavois': 0.25, 'astronome': 0.0, 'planeur': 0.5, 'cavalier': 0.5, 'catapulte': 0.0}


def rendre_bande(st, p, k, typ, dossier, echantillons):
    sc = lib.nouvelle_scene()
    cam = lib.regler(sc, TAILLE, 'facettes', echantillons)
    M.unite(p, k, typ, T, 'trapu')
    lib.capteur_ombre(T)
    H.formes(st)
    H.matieres(st, 'jour')
    H.lumiere(sc, cam, st, 'jour')
    lib.viser(cam, (0, 0, T))
    pose = Pose(typ, st.get('echelle_unites', 1.0))
    images = []
    with tempfile.TemporaryDirectory() as tmp:
        for i in range(N):
            geste(pose, typ, i)
            f = os.path.join(tmp, f'{i:02d}.png')
            lib.rendre(f)
            F.finir(f, st, 'jour', 'unite')
            images.append(Image.open(f[:-4] + '.webp').convert('RGBA'))
    bande = Image.new('RGBA', (TAILLE * N, images[0].height), (0, 0, 0, 0))
    for i, im in enumerate(images):
        bande.paste(im, (i * TAILLE, 0))
    nom = ('lunette' if typ == 'astronome' else 'attaque') + f'_{k}_{typ}'
    bande.save(os.path.join(dossier, nom + '.webp'), quality=st.get('qualite_animations', 90), alpha_quality=100, method=6)
    return nom


def projectiles(st, p, dossier, echantillons):
    """Flèche en 8 caps (une bande de 8 images, cap 0 = vers la droite de l'écran, puis dans le sens des aiguilles) et pierre."""
    noms = []
    sc = lib.nouvelle_scene()
    cam = lib.regler(sc, 64, 'facettes', echantillons)
    sc.render.resolution_y = 64
    g = lib.groupe('fleche')
    lib.rattacher(g, lib.cylindre('fut', 0.012, 0.012, 0.5, p['bois'], loc=(0, 0, -0.25), cotes=5))
    lib.rattacher(g, lib.cylindre('tete', 0.035, 0.0, 0.1, p['metal'], loc=(0, 0, 0.25), cotes=4))
    for a in (0, 120, 240):
        lib.rattacher(g, lib.boite('penne', 0.004, 0.05, 0.1, '#EFE6D8', loc=(0.025 * math.cos(math.radians(a)), 0.025 * math.sin(math.radians(a)), -0.22), rot=(0, 0, math.radians(a))))
    H.formes({'forme': {}})
    H.matieres(st, 'jour')
    H.lumiere(sc, cam, st, 'jour')
    cam.data.ortho_scale = 0.75
    cam.location = Vector(cam['vue']) * 20
    droite = Matrix.Rotation(lib.CAM_ROT[2], 4, 'Z') @ Matrix.Rotation(lib.CAM_ROT[0], 4, 'X') @ Vector((1, 0, 0, 0))
    haut = Vector(cam['haut'])
    imgs = []
    with tempfile.TemporaryDirectory() as tmp:
        for i in range(8):
            a = math.radians(-45 * i)          # cap à l'écran : 0 vers la droite, puis en tournant vers le bas
            d = (Vector(droite[:3]) * math.cos(a) + haut * math.sin(a)).normalized()
            g.rotation_mode = 'QUATERNION'
            g.rotation_quaternion = d.to_track_quat('Z', 'Y')
            f = os.path.join(tmp, f'f{i}.png')
            lib.rendre(f)
            imgs.append(Image.open(f).convert('RGBA'))
    b = Image.new('RGBA', (64 * 8, 64), (0, 0, 0, 0))
    for i, im in enumerate(imgs):
        b.paste(im, (64 * i, 0))
    b.save(os.path.join(dossier, 'projectile_fleche.webp'), quality=90, alpha_quality=100, method=6)
    noms.append('projectile_fleche')
    sc = lib.nouvelle_scene()
    cam = lib.regler(sc, 64, 'facettes', echantillons)
    sc.render.resolution_y = 64
    lib.boule('pierre', 0.12, p['pierre'], subdiv=1, alea=0.03, graine=3)
    H.formes(st)
    H.matieres(st, 'jour')
    H.lumiere(sc, cam, st, 'jour')
    cam.data.ortho_scale = 0.4
    cam.location = Vector(cam['vue']) * 20
    f = os.path.join(dossier, 'projectile_pierre.png')
    lib.rendre(f)
    Image.open(f).convert('RGBA').save(f[:-4] + '.webp', quality=90, alpha_quality=100, method=6)
    os.remove(f)
    noms.append('projectile_pierre')
    return noms


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--theme', required=True)
    ap.add_argument('--seul', default='')
    ap.add_argument('--clans', default='crocs,mur,veil,vents')
    ap.add_argument('--echantillons', type=int, default=32)
    ap.add_argument('--projectiles', action='store_true')
    o = ap.parse_args(argv)
    st = charger(o.theme)
    p = dict(lib.PAL['jour'])
    p.update(st.get('pal', {}))
    dossier = os.path.join(ICI, '..', o.theme, 'animations', '192')
    os.makedirs(dossier, exist_ok=True)
    if o.projectiles:
        print('ok', projectiles(st, p, dossier, o.echantillons), flush=True)
        return
    for k in o.clans.split(','):
        for typ in COMMUNS + [PROPRES[k]]:
            if o.seul and typ not in o.seul.split(','):
                continue
            print('ok', rendre_bande(st, p, k, typ, dossier, o.echantillons), flush=True)


def manifeste(theme):
    """animations.json : ce que l'application doit savoir pour jouer chaque bande."""
    dossier = os.path.join(ICI, '..', theme, 'animations', '192')
    bandes = {}
    for f in sorted(os.listdir(dossier)):
        if not f.startswith(('attaque_', 'lunette_')):
            continue
        nom = f[:-5]
        typ = nom.split('_')[-1]
        t = TEMPS[typ]
        bandes[nom] = {'fichier': f, 'images': N, 'coup': t.get('coup'), 'tir': t.get('tir'), 'projectile': t.get('projectile'),
                       'action': t.get('action', 'attaque'), 'elan_cases': ELAN[typ]}
    q = charger(theme).get('qualite_animations', 90)
    js = {'theme': theme, 'format': f'WebP avec perte, qualité {q}, alpha 100', 'taille': [TAILLE, round(TAILLE * lib.RATIO)], 'ancre_px': [96, 163.2],
          'images_par_seconde': FPS, 'sens': 'tournée vers la droite et le bas de l’écran ; retourner l’image pour une cible à gauche',
          'jour_seulement': 'la nuit, poser la teinte du voile de nuit', 'bandes': bandes,
          'projectiles': {'projectile_fleche': {'fichier': 'projectile_fleche.webp', 'taille': [64, 64], 'caps': 8,
                                                 'note': 'bande de 8 images : cap 0 vers la droite de l’écran, puis tous les 45° dans le sens des aiguilles d’une montre'},
                          'projectile_pierre': {'fichier': 'projectile_pierre.webp', 'taille': [64, 64]}},
          'note': 'coup : image où le coup porte (effet d’impact et coup reçu) ; tir : image où part le projectile, que l’application fait voler jusqu’à la cible ; elan_cases : décalage vers la cible fait par l’application.'}
    with open(os.path.join(dossier, 'animations.json'), 'w', encoding='utf-8') as fh:
        json.dump(js, fh, ensure_ascii=False, indent=1)


if __name__ == '__main__':
    if '--manifeste' in sys.argv:
        manifeste(sys.argv[sys.argv.index('--manifeste') + 1])
    else:
        main()
