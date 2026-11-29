# Les modèles du jeu, faits de formes simples (low poly). Chaque fonction construit un sprite
# centré sur la case, dont le dessus est à z = T. Formes propres au jeu (D-03) : cases en dalle
# à strates, arbres en boules, montagnes en colonnes de roche, personnages en cloche.
import math
import random

import bpy  # noqa: F401
import bmesh
from mathutils import Vector

from lib import (PAL, boite, boule, cylindre, groupe, mix, objet, prisme, rattacher, toit)

FACE = math.radians(45)   # les personnages regardent le joueur (vers +x, -y)


def couleur_clan(p, k):
    return p['mur_clan'] if k == 'mur' else p[k]


# ---------- Dalle de la case ----------
def dalle(p, T, dessus, cote=None, eau=False):
    """Dalle de la case : un corps (terre et roche) et une couche de surface biseautée."""
    if T <= 0.08:   # dalle fine : un seul bloc de la couleur du terrain, un peu assombri sur les flancs
        corps = boite('corps', 0.995, 0.995, T, cote or mix(dessus, '#000000', 0.25), loc=(0, 0, T / 2))
    else:
        roche = boite('roche', 0.995, 0.995, T * 0.45, p['roche'], loc=(0, 0, T * 0.225))
        terre = boite('terre', 0.995, 0.995, T * 0.4, cote or p['terre'], loc=(0, 0, T * 0.45 + T * 0.2))
    # surface : plaque à bord biseauté, légèrement en retrait pour marquer les joints entre cases
    ep = 0.035 if not eau else 0.02
    bm = bmesh.new()
    bmesh.ops.create_cube(bm, size=1.0)
    bmesh.ops.scale(bm, vec=(0.985, 0.985, ep), verts=bm.verts)
    haut = [v for v in bm.verts if v.co.z > 0]
    bmesh.ops.scale(bm, vec=(0.955 / 0.985, 0.955 / 0.985, 1), verts=haut)
    surf = objet('surface', bm, dessus)
    surf.location = (0, 0, T - ep / 2 - (0.03 if eau else 0))
    return surf


def eau_facettes(p, T):
    """Surface de l'eau en petites facettes, sous le niveau des terres."""
    bm = bmesh.new()
    bmesh.ops.create_grid(bm, x_segments=5, y_segments=5, size=0.47)
    rnd = random.Random(4)
    for v in bm.verts:
        if abs(v.co.x) < 0.46 and abs(v.co.y) < 0.46:
            v.co.z += rnd.uniform(-0.012, 0.012)
    bmesh.ops.triangulate(bm, faces=bm.faces)
    ob = objet('vagues', bm, mix(p['E'], '#FFFFFF', 0.08))
    ob.location = (0, 0, T - 0.035)
    return ob


# ---------- Décors ----------
def touffe(p, x, y, T, couleur, s=1.0):
    cylindre('herbe', 0.025 * s, 0.0, 0.07 * s, couleur, loc=(x, y, T), cotes=4)


def arbre(p, x, y, T, s, couleur, graine):
    cylindre('tronc', 0.03 * s, 0.025 * s, 0.13 * s, p['bois'], loc=(x, y, T), cotes=5)
    boule('feuillage', 0.12 * s, couleur, loc=(x, y, T + 0.2 * s), echelle=(1, 1, 1.15), alea=0.12, graine=graine)


def terrain(p, t, T):
    rnd = random.Random({'P': 1, 'F': 2, 'C': 3, 'M': 4, 'E': 5}[t])
    if t == 'E':
        dalle(p, T, mix(p['E'], '#000000', 0.15), cote=mix(p['E'], '#000000', 0.35), eau=True)
        eau_facettes(p, T)
        for x, y in [(-0.18, 0.12), (0.2, -0.15)]:
            boite('ecume', 0.09, 0.025, 0.006, mix(p['E'], '#FFFFFF', 0.6), loc=(x, y, T - 0.02), rot=(0, 0, 0.6))
        return
    dalle(p, T, p[t])
    herbe = mix(p['P'], '#FFFFFF', 0.15)
    if t == 'P':
        for x, y in [(-0.22, -0.1), (0.15, 0.2), (0.25, -0.22), (-0.05, 0.05), (-0.2, 0.25)]:
            touffe(p, x, y, T, herbe, rnd.uniform(0.8, 1.2))
        boule('caillou', 0.03, p['pierre'], loc=(0.05, -0.28, T + 0.01), echelle=(1.3, 1, 0.6))
    if t == 'F':
        pos = [(-0.2, 0.18, 1.0), (0.18, 0.22, 0.95), (-0.02, -0.02, 1.1), (0.24, -0.16, 0.85), (-0.24, -0.2, 0.9)]
        for i, (x, y, s) in enumerate(pos):
            c = mix(p['F'], '#FFFFFF', 0.06) if i % 2 else mix(p['F'], '#000000', 0.06)
            arbre(p, x, y, T, s, c, i)
    if t == 'C':
        for (x, y, sx, sy, h) in [(-0.12, 0.12, 0.3, 0.26, 0.16), (0.16, -0.12, 0.24, 0.22, 0.12)]:
            boule('butte', 1.0, mix(p['C'], '#000000', 0.05), loc=(x, y, T - 0.01), echelle=(sx, sy, h), subdiv=1, alea=0.05, graine=int(x * 100))
        for x, y in [(-0.3, -0.25), (0.28, 0.24)]:
            touffe(p, x, y, T, herbe)
    if t == 'M':
        # colonnes de roche à pans, inclinées, coiffées de neige
        for (x, y, r, h, inc) in [(-0.08, 0.1, 0.17, 0.62, 0.05), (0.17, -0.06, 0.13, 0.42, -0.08), (-0.2, -0.18, 0.11, 0.3, 0.1)]:
            col = cylindre('roc', r, r * 0.8, h, p['M'], loc=(x, y, T - 0.02), rot=(inc, -inc * 0.6, rnd.uniform(0, 1)), cotes=6)
            neige = cylindre('neige', r * 0.82, r * 0.55, 0.05, p['neige'], loc=(0, 0, h - 0.005), cotes=6)
            neige.parent = col


# ---------- Brouillard ----------
def nuage(p, T):
    """Case inconnue : dalle pâle recouverte de nuages ronds."""
    dalle(p, T, p['vierge'], cote=mix(p['vierge'], '#000000', 0.12))
    for (x, y, r, z) in [(-0.14, 0.16, 0.24, 0.2), (0.16, 0.12, 0.26, 0.24), (0.02, -0.12, 0.25, 0.18), (0.26, -0.22, 0.17, 0.12),
                         (-0.26, -0.2, 0.17, 0.11), (0.0, 0.05, 0.22, 0.36)]:
        boule('nuage', r, p['nuage'], loc=(x, y, T + z), echelle=(1, 1, 0.8), subdiv=2, alea=0.06, graine=int(r * 100))


# ---------- Personnages ----------
def socle(p, k, T):
    c = couleur_clan(p, k)
    if k == 'crocs':
        pts = [(math.cos(a) * (0.2 if i % 2 == 0 else 0.15), math.sin(a) * (0.2 if i % 2 == 0 else 0.15)) for i, a in enumerate([j * math.pi / 8 for j in range(16)])]
    elif k == 'mur':
        pts = [(-0.16, -0.16), (0.16, -0.16), (0.16, 0.16), (-0.16, 0.16)]
    elif k == 'veil':
        pts = [(math.cos(a) * (0.23 if i % 2 == 0 else 0.09), math.sin(a) * (0.23 if i % 2 == 0 else 0.09)) for i, a in enumerate([j * math.pi / 4 + math.pi / 4 for j in range(8)])]
    else:
        pts = [(0.26, -0.0)] + [(math.cos(a) * 0.15 - 0.03, math.sin(a) * 0.15) for a in [math.radians(40 + i * 280 / 10) for i in range(11)]]
        pts = [(x * math.cos(-FACE) - y * math.sin(-FACE), x * math.sin(-FACE) + y * math.cos(-FACE)) for x, y in pts]
    pts = [(x * 1.3, y * 1.3) for x, y in pts]
    return prisme('socle', pts, 0.035, c, loc=(0, 0, T))


def coiffe(p, k, g, z, rt):
    """Coiffe propre au clan, posée au sommet de la tête (z), rayon de tête rt."""
    c = mix(couleur_clan(p, k), '#000000', 0.35)
    if k == 'crocs':     # casque à cornes recourbées
        rattacher(g, cylindre('casque', rt * 1.05, rt * 0.7, rt * 0.6, c, loc=(0, 0, z - rt * 0.45), cotes=6))
        for s in (-1, 1):
            rattacher(g, cylindre('corne', rt * 0.32, 0.0, rt * 1.3, p['pierre'], loc=(s * rt * 0.85, 0, z - rt * 0.2), rot=(0, s * 0.7, 0), cotes=4))
    elif k == 'mur':     # heaume carré à crête plate
        rattacher(g, boite('heaume', rt * 2.2, rt * 2.2, rt * 1.0, c, loc=(0, 0, z - rt * 0.25)))
        rattacher(g, boite('visiere', rt * 2.3, rt * 0.4, rt * 0.25, mix(c, '#000000', 0.3), loc=(0, -rt * 1.05, z - rt * 0.55)))
    elif k == 'veil':    # capuche pointue et étoile dorée
        rattacher(g, cylindre('capuche', rt * 1.15, 0.0, rt * 2.6, c, loc=(0, 0, z - rt * 0.8), cotes=6))
        rattacher(g, boule('etoile', rt * 0.28, p['or'], loc=(0, 0, z + rt * 1.85), subdiv=0))
    else:                # chapeau large et écharpe au vent
        rattacher(g, cylindre('bord', rt * 1.9, rt * 1.9, rt * 0.18, c, loc=(0, 0, z - rt * 0.3), cotes=8))
        rattacher(g, cylindre('calotte', rt * 0.9, rt * 0.6, rt * 0.6, c, loc=(0, 0, z - rt * 0.15), cotes=6))
        rattacher(g, boite('echarpe', rt * 0.5, rt * 2.2, rt * 0.3, mix(couleur_clan(p, k), '#FFFFFF', 0.4), loc=(-rt * 0.9, rt * 1.2, z - rt * 2.1), rot=(0.3, 0, 0.5)))


def personnage(p, k, T, prop, g, z0=0.0, echelle=1.35):
    """Corps en cloche, tête ronde, coiffe du clan. Rend (z du haut des épaules, rayon de tête)."""
    e = echelle
    if prop == 'elance':
        hb, rb, rh, rt = 0.36 * e, 0.11 * e, 0.06 * e, 0.075 * e
    else:
        hb, rb, rh, rt = 0.26 * e, 0.13 * e, 0.075 * e, 0.1 * e
    c = couleur_clan(p, k)
    z = T + z0
    rattacher(g, cylindre('robe', rb, rh, hb, c, loc=(0, 0, z), cotes=8))
    rattacher(g, cylindre('ceinture', rb * 0.82, rb * 0.8, 0.025 * e, mix(c, '#000000', 0.4), loc=(0, 0, z + hb * 0.42), cotes=8))
    tete_z = z + hb + rt * 0.9
    rattacher(g, boule('tete', rt, p['peau'], loc=(0, 0, tete_z), subdiv=1))
    coiffe(p, k, g, tete_z + rt, rt)
    return z + hb, rt


def unite(p, k, typ, T, prop):
    socle(p, k, T)
    g = groupe('unite', rotz=FACE)
    c = couleur_clan(p, k)
    if typ == 'cavalier':
        cheval(p, g, T)
        ep, rt = personnage(p, k, T, prop, g, z0=0.2, echelle=1.05)
        rattacher(g, cylindre('lance', 0.012, 0.012, 0.6, p['bois'], loc=(0.11, -0.05, T + 0.15), rot=(0.25, 0, 0), cotes=4))
        rattacher(g, cylindre('pointe', 0.03, 0.0, 0.07, p['metal'], loc=(0.11, 0.1, T + 0.73), rot=(0.25, 0, 0), cotes=4))
        return
    if typ == 'catapulte':
        catapulte(p, g, T, c)
        return
    ep, rt = personnage(p, k, T, prop, g)
    h = ep - T
    if typ == 'lancier':
        rattacher(g, cylindre('hampe', 0.013, 0.013, h + 0.28, p['bois'], loc=(0.15, -0.02, T), cotes=4))
        rattacher(g, cylindre('pointe', 0.035, 0.0, 0.08, p['metal'], loc=(0.15, -0.02, ep + 0.28), cotes=4))
    if typ == 'archer':
        pts = [(math.cos(a) * 0.2, math.sin(a) * 0.2) for a in [math.radians(-70 + d * 14) for d in range(11)]]
        pts += [(math.cos(a) * 0.17, math.sin(a) * 0.17) for a in [math.radians(70 - d * 14) for d in range(11)]]
        arc = prisme('arc', [(-x, y) for x, y in pts], 0.03, p['bois_clair'], loc=(-0.12, -0.06, T + h * 0.62))
        arc.rotation_euler = (math.radians(90), 0, 0)
        rattacher(g, arc)
        rattacher(g, cylindre('corde', 0.005, 0.005, 0.37, '#EEEEEE', loc=(-0.12 + 0.0, -0.075, T + h * 0.62 - 0.185), cotes=3))
    if typ == 'eclaireur':
        rattacher(g, cylindre('baton', 0.012, 0.012, h + 0.3, p['bois'], loc=(-0.15, -0.02, T), cotes=4))
        rattacher(g, boite('fanion', 0.2, 0.008, 0.13, c, loc=(-0.25, -0.02, ep + 0.22)))
        rattacher(g, boite('cape', 0.2, 0.03, h * 0.7, mix(c, '#FFFFFF', 0.3), loc=(0, 0.09, T + h * 0.55), rot=(0.12, 0, 0)))
    if typ == 'coureur':
        for s in (-1, 1):
            rattacher(g, boite('lame', 0.035, 0.02, 0.26, p['metal'], loc=(s * 0.2, -0.08, T + h * 0.6), rot=(0.3, s * 0.5, 0)))
        rattacher(g, boite('foulard', 0.18, 0.02, 0.04, mix(c, '#FFFFFF', 0.3), loc=(0, 0.11, ep - 0.03), rot=(0.4, 0, 0)))
    if typ == 'pavois':
        rattacher(g, boite('pavois', 0.26, 0.04, 0.34, mix(c, '#000000', 0.35), loc=(0, -0.15, T + 0.2)))
        rattacher(g, boite('bande', 0.04, 0.045, 0.3, p['mur'], loc=(0, -0.155, T + 0.2)))
    if typ == 'astronome':
        rattacher(g, cylindre('lunette', 0.03, 0.022, 0.3, p['laiton'], loc=(0.1, -0.08, T + h * 0.7), rot=(-0.9, 0.5, 0), cotes=6))
    if typ == 'planeur':
        for s in (-1, 1):
            rattacher(g, prisme('aile', [(0, 0), (s * 0.32, 0.06), (s * 0.3, 0.14)], 0.012, mix(c, '#FFFFFF', 0.35), loc=(0, 0.02, ep + rt * 2.6)))
        rattacher(g, cylindre('mat', 0.01, 0.01, rt * 2.5, p['bois'], loc=(0, 0.06, ep + rt * 0.3), cotes=4))


def cheval(p, g, T):
    """Cheval de profil : corps selon x (vers la droite de l'écran), tête à droite."""
    c = p['cheval']
    rattacher(g, boite('corps', 0.36, 0.14, 0.13, c, loc=(0, 0.02, T + 0.21)))
    for x in (-0.13, 0.12):
        for y in (-0.03, 0.07):
            rattacher(g, cylindre('patte', 0.022, 0.018, 0.16, mix(c, '#000000', 0.25), loc=(x, y, T), cotes=4))
    rattacher(g, boite('cou', 0.09, 0.08, 0.17, c, loc=(0.17, 0.02, T + 0.32), rot=(0, 0.55, 0)))
    rattacher(g, boite('tete', 0.15, 0.08, 0.07, c, loc=(0.26, 0.02, T + 0.39), rot=(0, -0.35, 0)))
    rattacher(g, boite('criniere', 0.14, 0.03, 0.04, mix(c, '#000000', 0.45), loc=(0.14, 0.02, T + 0.37), rot=(0, 0.55, 0)))
    rattacher(g, boite('queue', 0.04, 0.03, 0.15, mix(c, '#000000', 0.45), loc=(-0.2, 0.02, T + 0.19), rot=(0, -0.5, 0)))


def catapulte(p, g, T, c):
    b = p['bois']
    g.scale = (1.45, 1.45, 1.45)
    g.location.z = -T * 0.45
    for x in (-0.09, 0.09):
        rattacher(g, boite('longeron', 0.04, 0.36, 0.04, b, loc=(x, 0, T + 0.07)))
        for y in (-0.13, 0.13):
            rattacher(g, cylindre('roue', 0.055, 0.055, 0.03, p['bois_clair'], loc=(x * 1.45, y, T + 0.055), rot=(0, math.radians(90), 0), cotes=8))
    rattacher(g, boite('traverse', 0.22, 0.04, 0.04, b, loc=(0, 0.02, T + 0.1)))
    for x in (-0.07, 0.07):
        rattacher(g, boite('montant', 0.035, 0.035, 0.22, b, loc=(x, 0.02, T + 0.2), rot=(0.25, 0, 0)))
    rattacher(g, boite('bras', 0.035, 0.035, 0.38, p['bois_clair'], loc=(0, -0.05, T + 0.3), rot=(-0.9, 0, 0)))
    rattacher(g, boule('pierre', 0.045, p['pierre'], loc=(0, -0.2, T + 0.44), subdiv=0))
    rattacher(g, cylindre('mat', 0.008, 0.008, 0.38, b, loc=(0.1, 0.15, T + 0.08), cotes=4))
    rattacher(g, boite('fanion', 0.005, 0.1, 0.06, c, loc=(0.1, 0.2, T + 0.42)))


# ---------- Villes et constructions ----------
PLACES = [(0.02, 0.18, 1.0), (-0.22, -0.02, 0.92), (0.22, 0.0, 0.92), (0.0, -0.22, 0.88), (-0.24, 0.26, 0.8), (0.26, 0.26, 0.78)]


def maison(p, x, y, f, T, toit_c, rotz=0.0):
    g = groupe('maison', loc=(x, y, 0), rotz=rotz)
    l, h = 0.2 * f, 0.14 * f
    rattacher(g, boite('murs', l, l * 1.15, h, p['mur'], loc=(0, 0, T + h / 2)))
    rattacher(g, toit('toit', l * 1.18, l * 1.35, l * 0.62, toit_c, loc=(0, 0, T + h)))
    rattacher(g, boite('porte', 0.004, l * 0.3, h * 0.55, p['bois'], loc=(l / 2 + 0.002, 0, T + h * 0.28)))
    return g


def drapeau(p, x, y, T, c, haut=0.42):
    cylindre('mat', 0.01, 0.01, haut, p['bois'], loc=(x, y, T), cotes=4)
    boite('drapeau', 0.006, 0.13, 0.08, c, loc=(x, y + 0.07, T + haut - 0.05))


def ville(p, k, niveau, T):
    c = couleur_clan(p, k)
    n = min(6, niveau + 1)
    for i in range(n):
        x, y, f = PLACES[i]
        maison(p, x, y, f, T, c, rotz=(0 if i % 2 else math.radians(90)))
    if niveau >= 5:
        cylindre('tour', 0.08, 0.075, 0.5, p['mur'], loc=(0.28, -0.26, T), cotes=6)
        cylindre('toit_tour', 0.11, 0.0, 0.16, c, loc=(0.28, -0.26, T + 0.5), cotes=6)
    drapeau(p, -0.32, -0.3, T, c)


def village(p, T):
    for (x, y, s) in [(-0.12, 0.12, 1.0), (0.17, -0.12, 0.85)]:
        cylindre('hutte', 0.15 * s, 0.15 * s, 0.13 * s, p['mur'], loc=(x, y, T), cotes=7)
        cylindre('chaume', 0.2 * s, 0.0, 0.22 * s, p['chaume'], loc=(x, y, T + 0.13 * s), cotes=7)
    boite('palissade', 0.02, 0.3, 0.06, p['bois'], loc=(-0.32, -0.05, T + 0.03))


def capitale(p, k, T):
    """Surcouche : grand étendard à couronne, au fond de la case."""
    c = couleur_clan(p, k)
    cylindre('mat', 0.014, 0.014, 0.62, p['bois'], loc=(0.3, 0.3, T), cotes=5)
    boite('etendard', 0.008, 0.18, 0.13, c, loc=(0.3, 0.4, T + 0.5))
    for i in range(5):
        a = i * 2 * math.pi / 5
        cylindre('pointe', 0.022, 0.0, 0.08, p['or'], loc=(0.3 + math.cos(a) * 0.055, 0.3 + math.sin(a) * 0.055, T + 0.66), cotes=4)
    cylindre('cercle', 0.065, 0.065, 0.04, p['or'], loc=(0.3, 0.3, T + 0.62), cotes=8)


def remparts(p, T, partie):
    """Surcouche de murailles : 'arriere' (fond, à dessiner avant la ville) ou 'avant'."""
    s = p['pierre']
    segs = {'arriere': [((-0.44, 0.0), (0.03, 0.82)), ((0.0, 0.44), (0.82, 0.03))],
            'avant': [((0.44, 0.0), (0.03, 0.82)), ((0.0, -0.44), (0.82, 0.03))]}[partie]
    for (x, y), (sx, sy) in segs:
        boite('mur', sx + 0.02, sy + 0.02, 0.09, s, loc=(x, y, T + 0.045))
        for i in range(5):
            t = -0.36 + i * 0.18
            boite('creneau', 0.05, 0.05, 0.04, s, loc=(x + (t if sx > sy else 0), y + (t if sy > sx else 0), T + 0.11))
    tours = {'arriere': [(-0.44, 0.44)], 'avant': [(0.44, -0.44), (0.44, 0.44), (-0.44, -0.44)]}[partie]
    for x, y in tours:
        cylindre('tour', 0.06, 0.055, 0.16, s, loc=(x, y, T), cotes=6)


def marche(p, T):
    for x, y in [(0.12, -0.34), (0.38, -0.34), (0.12, -0.14), (0.38, -0.14)]:
        cylindre('piquet', 0.012, 0.012, 0.22, p['bois'], loc=(x, y, T), cotes=4)
    boite('auvent', 0.34, 0.28, 0.025, '#E04A3A', loc=(0.25, -0.24, T + 0.23), rot=(0.25, 0, 0))
    boite('etal', 0.28, 0.14, 0.08, p['bois_clair'], loc=(0.25, -0.26, T + 0.04))
    for i, col in enumerate(['#F3B01D', '#7BB342', '#E04A3A']):
        boule('fruit', 0.032, col, loc=(0.16 + i * 0.09, -0.27, T + 0.1), subdiv=0)


def champ(p, T):
    for i in range(4):
        y = -0.3 + i * 0.2
        boite('sillon', 0.72, 0.09, 0.03, '#E8C65A', loc=(0, y, T + 0.015))
        for j in range(5):
            cylindre('epi', 0.022, 0.0, 0.09, '#D9A93A', loc=(-0.28 + j * 0.14, y, T + 0.03), cotes=4)


def cueillette(p, T):
    for (x, y) in [(0.18, -0.3), (0.32, -0.18)]:
        boule('buisson', 0.08, mix(p['F'], '#FFFFFF', 0.15), loc=(x, y, T + 0.05), echelle=(1, 1, 0.8), alea=0.1, graine=7)
        for d in (-0.03, 0.03):
            boule('baie', 0.022, '#C8102E', loc=(x + d, y - 0.06, T + 0.08), subdiv=0)
    cylindre('panier', 0.07, 0.085, 0.08, p['bois_clair'], loc=(0.34, -0.36, T), cotes=7)
    for i, col in enumerate(['#C8102E', '#7A2E8E', '#C8102E']):
        boule('baie', 0.026, col, loc=(0.31 + i * 0.03, -0.36 + (i - 1) * 0.02, T + 0.09), subdiv=0)


def carriere(p, T):
    for (x, y, sx, sy, sz) in [(0.26, -0.26, 0.16, 0.14, 0.11), (0.12, -0.36, 0.12, 0.12, 0.08), (0.36, -0.08, 0.11, 0.11, 0.07), (0.3, -0.3, 0.08, 0.08, 0.06)]:
        boite('bloc', sx, sy, sz, p['pierre'], loc=(x, y, T + sz / 2 + (0.11 if (x, y) == (0.3, -0.3) else 0)))


def ruine(p, T):
    s = mix(p['pierre'], '#000000', 0.05)
    cylindre('fut', 0.06, 0.06, 0.3, s, loc=(-0.12, 0.08, T), cotes=7)
    cylindre('fut', 0.06, 0.06, 0.16, s, loc=(0.14, 0.14, T), cotes=7)
    boite('linteau', 0.3, 0.08, 0.07, s, loc=(0.05, -0.15, T + 0.035), rot=(0, 0, 0.4))
    boule('mousse', 0.04, mix(p['P'], '#000000', 0.2), loc=(-0.12, 0.08, T + 0.3), echelle=(1, 1, 0.5), subdiv=1)


def merveille(p, k, T):
    """La Tour des Brumes (exemple) : spirale de blocs et anneau de nuages."""
    c = couleur_clan(p, k)
    cylindre('base', 0.3, 0.27, 0.08, p['pierre'], loc=(0, 0, T), cotes=8)
    for i in range(7):
        boite('etage', 0.2 - i * 0.012, 0.2 - i * 0.012, 0.08, p['mur'], loc=(0, 0, T + 0.12 + i * 0.08), rot=(0, 0, i * 0.3))
    cylindre('fleche', 0.1, 0.0, 0.18, c, loc=(0, 0, T + 0.68), cotes=6)
    for i in range(6):
        a = i * math.pi / 3
        boule('brume', 0.06, p['nuage'], loc=(math.cos(a) * 0.2, math.sin(a) * 0.2, T + 0.42), echelle=(1, 1, 0.6), subdiv=1)


def anneau_forme(nom, r_ext, r_int, h, couleur, z, cotes=24):
    """Anneau plat (couronne) extrudé sur une hauteur h."""
    bm = bmesh.new()
    ext = [bm.verts.new((math.cos(a) * r_ext, math.sin(a) * r_ext, 0)) for a in [i * 2 * math.pi / cotes for i in range(cotes)]]
    inte = [bm.verts.new((math.cos(a) * r_int, math.sin(a) * r_int, 0)) for a in [i * 2 * math.pi / cotes for i in range(cotes)]]
    for i in range(cotes):
        j = (i + 1) % cotes
        bm.faces.new([ext[i], ext[j], inte[j], inte[i]])
    r = bmesh.ops.extrude_face_region(bm, geom=list(bm.faces))
    vs = [e for e in r['geom'] if isinstance(e, bmesh.types.BMVert)]
    bmesh.ops.translate(bm, vec=(0, 0, h), verts=vs)
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    ob = objet(nom, bm, couleur)
    ob.location = (0, 0, z)
    return ob


def anneau(p, k, T):
    """Anneau de repérage sous une unité : couleur du clan, liseré clair dehors et dedans."""
    c = couleur_clan(p, k)
    clair = '#FFFFFF' if p is PAL['jour'] else '#E8ECF2'
    anneau_forme('liseré', 0.43, 0.395, 0.02, clair, T)
    anneau_forme('anneau', 0.395, 0.33, 0.026, c, T)
    anneau_forme('liseré', 0.33, 0.315, 0.02, clair, T)


def arene(p, k, T):
    """L'Arène des Crêtes : gradins de pierre en fer à cheval, sable au centre, mâts aux couleurs du clan."""
    c = couleur_clan(p, k)
    cylindre('sable', 0.2, 0.2, 0.02, '#E8C98A', loc=(0, 0, T), cotes=12)
    n = 14
    for etage in range(3):
        r = 0.24 + etage * 0.065
        for i in range(n):
            a = math.radians(-60) + i * math.radians(300) / (n - 1)   # ouvert vers l'avant (le joueur)
            a += FACE + math.radians(180)
            boite('gradin', 0.105 + etage * 0.02, 0.065, 0.05 + etage * 0.05, mix(p['pierre'], '#000000', 0.07 * etage),
                  loc=(math.cos(a) * r, math.sin(a) * r, T + (0.025 + etage * 0.025)), rot=(0, 0, a + math.pi / 2))
    for a in [FACE + math.radians(d) for d in (120, 180, 240)]:
        x, y = math.cos(a) * 0.4, math.sin(a) * 0.4
        cylindre('mat', 0.012, 0.012, 0.42, p['bois'], loc=(x, y, T), cotes=4)
        boite('oriflamme', 0.006, 0.09, 0.16, c, loc=(x, y + 0.05, T + 0.32), rot=(0, 0, a))
    for d in (-1, 1):   # deux crêtes de roche qui encadrent l'entrée
        a = FACE + d * math.radians(62)
        cylindre('crete', 0.06, 0.0, 0.3, p['M'], loc=(math.cos(a) * 0.36, math.sin(a) * 0.36, T), cotes=5)


def verger(p, k, T):
    """Le Grand Verger : un arbre-mère aux fruits d'or, de petits arbres fruitiers, une clôture."""
    c = couleur_clan(p, k)
    cylindre('tronc', 0.06, 0.045, 0.3, p['bois'], loc=(0, 0.04, T), cotes=6)
    for (x, y, z, r) in [(0, 0.04, 0.42, 0.2), (-0.12, 0.08, 0.34, 0.13), (0.12, 0.0, 0.35, 0.13), (0.02, -0.06, 0.52, 0.12)]:
        boule('couronne', r, mix(p['F'], '#FFFFFF', 0.12), loc=(x, y, T + z), echelle=(1, 1, 0.9), alea=0.1, graine=int(r * 100))
    rnd = __import__('random').Random(9)
    for i in range(9):
        a = i * 2 * math.pi / 9
        boule('fruit', 0.025, p['or'], loc=(math.cos(a) * 0.17, 0.04 + math.sin(a) * 0.17, T + 0.36 + rnd.uniform(-0.05, 0.1)), subdiv=0)
    for (x, y) in [(-0.3, 0.26), (0.3, 0.22), (-0.3, -0.2)]:
        cylindre('tronc', 0.02, 0.018, 0.1, p['bois'], loc=(x, y, T), cotes=5)
        boule('feuillage', 0.08, mix(p['F'], '#000000', 0.05), loc=(x, y, T + 0.15), alea=0.1, graine=int(x * 50))
        boule('fruit', 0.02, '#E04A3A', loc=(x + 0.04, y - 0.05, T + 0.15), subdiv=0)
    for i in range(16):   # clôture basse, ouverte vers l'avant
        a = FACE + math.radians(180) + math.radians(-150 + i * 20)
        cylindre('piquet', 0.012, 0.012, 0.07, p['bois_clair'], loc=(math.cos(a) * 0.44, math.sin(a) * 0.44, T), cotes=4)
    boite('fanion', 0.006, 0.1, 0.06, c, loc=(0.32, -0.32, T + 0.2))
    cylindre('mat', 0.01, 0.01, 0.26, p['bois'], loc=(0.32, -0.37, T), cotes=4)


# ---------- Monstres de la nuit (S2, nuit.md § 4.4) ----------
BRUME = {'corps': '#4B4F6B', 'sombre': '#2E3047', 'clair': '#8C93B8', 'oeil': '#FFF3B0', 'lueur': '#9FF2E0', 'maree': '#3E5F73', 'algue': '#5E8C6A'}


def luire(ob, hexa, force=4.0):
    """Remplace le matériau par une matière qui émet de la lumière (yeux, lueur)."""
    m = bpy.data.materials.new(f'lueur{hexa}')
    m.use_nodes = True
    b = m.node_tree.nodes.get('Principled BSDF')
    from lib import rgb
    b.inputs['Base Color'].default_value = rgb(hexa)
    b.inputs['Emission Color'].default_value = rgb(hexa)
    b.inputs['Emission Strength'].default_value = force
    ob.data.materials[0] = m
    return ob


def yeux(g, x, y, z, r, ecart, c=None):
    for s in (-1, 1):
        rattacher(g, luire(boule('oeil', r, c or BRUME['oeil'], loc=(x, y + s * ecart, z), subdiv=1), c or BRUME['oeil']))


def brume_au_sol(T, r=0.34, graine=3, n=5, c='#B8BEDA'):
    rnd = random.Random(graine)
    for i in range(n):
        a = i * 2 * math.pi / n + rnd.uniform(-0.3, 0.3)
        boule('brume', 0.09 + rnd.uniform(0, 0.05), c, loc=(math.cos(a) * r, math.sin(a) * r, T + 0.03), echelle=(1.4, 1, 0.45), subdiv=1, alea=0.03, graine=i)


def rodeur(p, T):
    """Rôdeur de brume : bas et allongé, quatre pattes fines, échine en dents de scie, queue de brume."""
    g = groupe('rodeur', rotz=math.radians(-20))
    g.scale = (1.35, 1.35, 1.35)
    g.location.z = -T * 0.35
    c, s = BRUME['corps'], BRUME['sombre']
    rattacher(g, boule('corps', 0.12, c, loc=(0, 0, T + 0.17), echelle=(2.3, 0.85, 0.7), subdiv=1))
    for x in (-0.15, 0.13):
        for y in (-0.07, 0.07):
            rattacher(g, cylindre('patte', 0.025, 0.012, 0.15, s, loc=(x, y, T), rot=(0, 0.25 if x > 0 else -0.25, 0), cotes=4))
    for i in range(5):
        rattacher(g, cylindre('pique', 0.03, 0.0, 0.08, s, loc=(-0.14 + i * 0.07, 0, T + 0.23), rot=(0, -0.4, 0), cotes=4))
    rattacher(g, boule('tete', 0.085, c, loc=(0.29, 0, T + 0.2), echelle=(1.5, 0.9, 0.8), subdiv=1))
    rattacher(g, cylindre('museau', 0.05, 0.015, 0.12, s, loc=(0.36, 0, T + 0.18), rot=(0, 1.75, 0), cotes=5))
    for y in (-0.05, 0.05):
        rattacher(g, cylindre('oreille', 0.025, 0.0, 0.09, s, loc=(0.25, y, T + 0.25), rot=(0, -0.5, 0), cotes=4))
    yeux(g, 0.34, 0, T + 0.23, 0.018, 0.035)
    for i, (x, z, r) in enumerate([(-0.32, 0.22, 0.06), (-0.4, 0.28, 0.05), (-0.46, 0.33, 0.035)]):
        rattacher(g, boule('queue', r, BRUME['clair'], loc=(x, 0, T + z), subdiv=1, alea=0.02, graine=i))


def hurle_maree(p, T):
    """Hurle-marée : massif et voûté, dos de rocher couvert d'algues, longs bras, gueule ouverte."""
    g = groupe('hurle', rotz=math.radians(-25))
    c, s = BRUME['maree'], mix(BRUME['maree'], '#000000', 0.4)
    for y in (-0.1, 0.1):
        rattacher(g, cylindre('jambe', 0.07, 0.06, 0.16, s, loc=(-0.04, y, T), cotes=6))
    rattacher(g, boule('corps', 0.24, c, loc=(-0.04, 0, T + 0.34), echelle=(1.0, 1.15, 1.05), subdiv=1, alea=0.02, graine=4))
    rattacher(g, boule('dos', 0.2, mix(c, '#000000', 0.2), loc=(-0.12, 0, T + 0.48), echelle=(1, 1.2, 0.8), subdiv=1, alea=0.04, graine=5))
    for i, (y, z) in enumerate([(-0.12, 0.58), (0.06, 0.62), (0.16, 0.52), (-0.02, 0.66)]):
        rattacher(g, cylindre('algue', 0.03, 0.0, 0.14, BRUME['algue'], loc=(-0.16, y, T + z), rot=(0.3 * (i - 1.5), -0.5, 0), cotes=4))
    for sgn in (-1, 1):
        rattacher(g, cylindre('bras', 0.065, 0.05, 0.34, c, loc=(0.06, sgn * 0.26, T + 0.42), rot=(sgn * -0.25, 2.8, 0), cotes=6))
        rattacher(g, boule('poing', 0.075, s, loc=(0.14, sgn * 0.3, T + 0.1), subdiv=1))
    rattacher(g, boule('tete', 0.12, c, loc=(0.16, 0, T + 0.44), echelle=(1.1, 1.2, 0.85), subdiv=1))
    rattacher(g, boite('gueule', 0.05, 0.14, 0.05, '#1A1E2C', loc=(0.27, 0, T + 0.4)))
    for y in (-0.05, 0.0, 0.05):
        rattacher(g, cylindre('croc', 0.012, 0.0, 0.03, '#F2EEDF', loc=(0.29, y, T + 0.425), rot=(math.pi, 0, 0), cotes=3))
    yeux(g, 0.25, 0, T + 0.5, 0.024, 0.06)


def mange_lueur(p, T):
    """Mange-lueur : boule flottante, cœur lumineux, petites nageoires, traîne de brume."""
    g = groupe('mange', rotz=math.radians(-45))
    z = T + 0.42
    rattacher(g, boule('corps', 0.19, '#3B4A6B', loc=(0, 0, z), subdiv=2, alea=0.015, graine=7))
    rattacher(g, luire(boule('coeur', 0.09, BRUME['lueur'], loc=(0.13, 0, z - 0.05), subdiv=1), BRUME['lueur'], 6.0))
    rattacher(g, boule('voile', 0.13, '#6E8FA8', loc=(0.08, 0, z - 0.05), echelle=(1, 1.2, 0.9), subdiv=1))
    rattacher(g, luire(boule('coeur', 0.08, BRUME['lueur'], loc=(0.16, 0, z - 0.06), subdiv=1), BRUME['lueur'], 6.0))
    for sgn in (-1, 1):
        rattacher(g, cylindre('nageoire', 0.06, 0.0, 0.14, '#2C3550', loc=(-0.02, sgn * 0.17, z + 0.02), rot=(sgn * -1.2, 0, 0), cotes=3))
    rattacher(g, cylindre('antenne', 0.012, 0.008, 0.16, '#2C3550', loc=(0.02, 0, z + 0.17), rot=(0, 0.5, 0), cotes=4))
    rattacher(g, luire(boule('appat', 0.035, '#FFE58A', loc=(0.1, 0, z + 0.31), subdiv=1), '#FFE58A', 6.0))
    yeux(g, 0.15, 0, z + 0.08, 0.026, 0.07)
    for i, (x, zz, r) in enumerate([(-0.2, -0.1, 0.07), (-0.28, -0.18, 0.05), (-0.34, -0.25, 0.035)]):
        rattacher(g, boule('traine', r, '#8FA7C2', loc=(x, 0, z + zz), subdiv=1, alea=0.02, graine=i))


def antre(p, T):
    """Antre : grotte basse entre des rochers, bouche noire tournée vers le joueur, brume qui en sort."""
    roc = p['roche']
    g = groupe('antre', rotz=math.radians(-45))
    rattacher(g, boule('voute', 0.3, mix(roc, '#000000', 0.1), loc=(-0.06, 0, T + 0.05), echelle=(1.0, 1.25, 0.8), subdiv=1, alea=0.04, graine=9))
    for (x, y, r, h, gr) in [(-0.05, 0.3, 0.17, 0.22, 1), (-0.05, -0.3, 0.15, 0.18, 2), (-0.28, 0.1, 0.14, 0.2, 3), (0.22, 0.32, 0.09, 0.08, 4), (0.24, -0.3, 0.08, 0.07, 5)]:
        rattacher(g, boule('rocher', r, roc, loc=(x, y, T + h * 0.45), echelle=(1, 1, h / r), subdiv=1, alea=0.04, graine=gr))
    rattacher(g, boule('bouche', 0.15, '#07080F', loc=(0.2, 0, T + 0.08), echelle=(0.35, 1.0, 0.85), subdiv=1))
    rattacher(g, boule('seuil', 0.16, '#1A1D2E', loc=(0.28, 0, T + 0.004), echelle=(0.8, 1.2, 0.05), subdiv=1))
    for i, (x, y, z, r) in enumerate([(0.3, 0.02, 0.12, 0.08), (0.36, -0.06, 0.24, 0.07), (0.3, 0.06, 0.34, 0.055), (0.34, -0.02, 0.43, 0.04)]):
        rattacher(g, boule('brume', r, '#D4D9F0', loc=(x, y, T + z), subdiv=1, alea=0.02, graine=i))
    for (x, y) in [(0.38, 0.2), (0.36, -0.22)]:
        rattacher(g, cylindre('os', 0.014, 0.014, 0.1, '#EDE6D2', loc=(x, y, T + 0.012), rot=(0, 1.57, 0.6), cotes=4))
