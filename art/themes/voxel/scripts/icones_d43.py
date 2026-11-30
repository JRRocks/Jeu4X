# Icônes des menus (D-43) : 62 nouvelles et 7 redessinées, d'après l'inventaire de S1
# (docs/environnement/d43/inventaire-icones.md, branche s1-environnement).
# Modèles communs aux trois thèmes de S6.2 : icones_voxel.py les passe en voxels, icones_lisses.py les habille
# d'Art déco ou de Faïence. Même repère et mêmes outils qu'art/blender/icones.py (lib.py).
# Les pictogrammes simples sont des pastilles : un disque coloré et un signe en relief, deux couleurs, lisibles à 24 dp.
import math

import bmesh
from mathutils import Vector

import lib
from lib import boite, boule, cylindre, mix, objet, toit
import modeles as M

# Plan du pictogramme : u vers la droite de l'écran, v vers le haut ; l'épaisseur sort vers le joueur.
DROITE = Vector((1, 1, 0)).normalized()
HAUT = Vector((0, 0, 1))
DEVANT = Vector((1, -1, 0)).normalized()

BLEU, VERT, ROUGE, JAUNE, GRIS, VIOLET, ORANGE = '#3D6FD6', '#3E9A4A', '#C8402E', '#F2B51D', '#5E6472', '#7A4FC8', '#E8782A'
BLANC, SOMBRE, OR = '#FFFFFF', '#2B2F3A', '#F3B01D'


def _pt(u, v, w=0.0, z0=0.5):
    return DROITE * u + HAUT * (v + z0) + DEVANT * w


def plaque(pts, col, w0=0.0, ep=0.1, nom='glyphe'):
    """Polygone (u, v) du plan du pictogramme, épaissi vers le joueur de w0 à w0 + ep."""
    bm = bmesh.new()
    a = [bm.verts.new(_pt(u, v, w0)) for u, v in pts]
    b = [bm.verts.new(_pt(u, v, w0 + ep)) for u, v in pts]
    n = len(pts)
    bm.faces.new(a)
    bm.faces.new(list(reversed(b)))
    for i in range(n):
        j = (i + 1) % n
        bm.faces.new([a[i], a[j], b[j], b[i]])
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    return objet(nom, bm, col)


def cercle(cx, cy, r, n=28, a0=0.0, a1=2 * math.pi):
    return [(cx + r * math.cos(a0 + (a1 - a0) * i / n), cy + r * math.sin(a0 + (a1 - a0) * i / n)) for i in range(n + (0 if a1 - a0 >= 2 * math.pi - 1e-6 else 1))]


def disque(cx, cy, r, col, w0=0.0, ep=0.1):
    return plaque(cercle(cx, cy, r), col, w0, ep)


def arc(cx, cy, r1, r2, a0, a1, col, w0=0.1, ep=0.08, n=18):
    """Arc épais (couronne partielle), en morceaux convexes."""
    for i in range(n):
        t0, t1 = a0 + (a1 - a0) * i / n, a0 + (a1 - a0) * (i + 1) / n
        plaque([(cx + r1 * math.cos(t0), cy + r1 * math.sin(t0)), (cx + r2 * math.cos(t0), cy + r2 * math.sin(t0)),
                (cx + r2 * math.cos(t1), cy + r2 * math.sin(t1)), (cx + r1 * math.cos(t1), cy + r1 * math.sin(t1))], col, w0, ep)


def barre(u1, v1, u2, v2, l, col, w0=0.1, ep=0.08):
    d = Vector((u2 - u1, v2 - v1))
    nrm = Vector((-d.y, d.x)).normalized() * l / 2
    plaque([(u1 + nrm.x, v1 + nrm.y), (u2 + nrm.x, v2 + nrm.y), (u2 - nrm.x, v2 - nrm.y), (u1 - nrm.x, v1 - nrm.y)], col, w0, ep)


def pointe(u, v, ang, taille, col, w0=0.1, ep=0.08):
    """Tête de flèche triangulaire, pointée selon ang."""
    c, s = math.cos(ang), math.sin(ang)
    pts = [(taille, 0), (-taille * 0.6, taille * 0.75), (-taille * 0.6, -taille * 0.75)]
    plaque([(u + x * c - y * s, v + x * s + y * c) for x, y in pts], col, w0, ep)


def pastille(col, r=0.46):
    """Fond des pictogrammes : disque coloré, liseré plus sombre."""
    disque(0, 0, r, mix(col, '#000000', 0.25), -0.02, 0.1)
    disque(0, 0, r * 0.9, col, 0.0, 0.1)


def etoile(cx, cy, r, col, w0=0.1, ep=0.08, n=5, creux=0.45):
    pts = []
    for i in range(2 * n):
        a = math.pi / 2 + i * math.pi / n
        rr = r if i % 2 == 0 else r * creux
        pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    # en triangles (le polygone étoilé n'est pas convexe)
    for i in range(2 * n):
        plaque([(cx, cy), pts[i], pts[(i + 1) % (2 * n)]], col, w0, ep)


def pion(cx, cy, s, col, w0=0.1, ep=0.08):
    disque(cx, cy + 0.17 * s, 0.1 * s, col, w0, ep)
    plaque([(cx - 0.16 * s, cy - 0.2 * s), (cx + 0.16 * s, cy - 0.2 * s), (cx + 0.07 * s, cy + 0.08 * s), (cx - 0.07 * s, cy + 0.08 * s)], col, w0, ep)


def maison_g(cx, cy, s, col, w0=0.1, ep=0.08):
    plaque([(cx - 0.22 * s, cy - 0.22 * s), (cx + 0.22 * s, cy - 0.22 * s), (cx + 0.22 * s, cy + 0.06 * s), (cx - 0.22 * s, cy + 0.06 * s)], col, w0, ep)
    plaque([(cx - 0.3 * s, cy + 0.04 * s), (cx + 0.3 * s, cy + 0.04 * s), (cx, cy + 0.3 * s)], col, w0, ep)


# ---------- Tour, score, unités ----------
def tour(p):
    pastille(OR)
    arc(0, 0, 0.2, 0.3, math.radians(110), math.radians(400), BLANC)
    pointe(0.25 * math.cos(math.radians(110)) - 0.02, 0.25 * math.sin(math.radians(110)) + 0.02, math.radians(190), 0.11, BLANC)


def vie(p):
    pts = []
    for i in range(40):
        t = i / 40 * 2 * math.pi
        x = 16 * math.sin(t) ** 3
        y = 13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t)
        pts.append((x * 0.026, y * 0.026 + 0.03))
    plaque(pts, '#D8323A', 0.0, 0.16)
    disque(-0.13, 0.12, 0.05, '#FF8A8A', 0.16, 0.02)


def force(p):
    """Épée seule, pointe en haut : la valeur d'attaque."""
    plaque([(-0.05, -0.12), (0.05, -0.12), (0.05, 0.34), (0, 0.44), (-0.05, 0.34)], '#C9D2DC', 0.0, 0.1)
    barre(-0.2, -0.13, 0.2, -0.13, 0.07, '#8A5A2A', 0.0, 0.14)
    barre(0, -0.15, 0, -0.38, 0.07, '#8A5A2A', 0.0, 0.12)
    disque(0, -0.42, 0.05, '#8A5A2A', 0.0, 0.12)


def portee(p):
    """Cible et flèche plantée : la portée."""
    disque(0, 0, 0.44, ROUGE, 0.0, 0.08)
    disque(0, 0, 0.32, BLANC, 0.08, 0.02)
    disque(0, 0, 0.2, ROUGE, 0.1, 0.02)
    disque(0, 0, 0.08, BLANC, 0.12, 0.02)
    barre(0, 0, 0.36, 0.36, 0.04, SOMBRE, 0.14, 0.06)
    pointe(0.04, 0.04, math.radians(225), 0.08, SOMBRE, 0.14, 0.06)


def revenu(p):
    """Flèche verte qui monte sur une pastille de blé : ce que l'on gagne chaque tour."""
    pastille('#E0A82A')
    barre(0, -0.26, 0, 0.12, 0.12, VERT if True else BLANC)
    pointe(0, 0.2, math.pi / 2, 0.17, VERT)


def niveau(p):
    """Trois chevrons empilés : le niveau de la ville."""
    for k in range(3):
        y = -0.26 + k * 0.22
        barre(-0.3, y, 0, y + 0.18, 0.1, OR, 0.0, 0.12)
        barre(0, y + 0.18, 0.3, y, 0.1, OR, 0.0, 0.12)


def capitale(p):
    """Maison et couronne d'or."""
    socle = cylindre('socle', 0.4, 0.4, 0.06, '#7DBE4F', cotes=12)
    M.maison(p, 0.0, 0.0, 1.9, 0.06, '#B5452E')
    for i, (y, h) in enumerate([(-0.12, 0.16), (0, 0.22), (0.12, 0.16)]):
        cylindre('pic', 0.035, 0.0, h, OR, loc=(0.02, y, 0.55), cotes=4)
    cylindre('bandeau', 0.17, 0.17, 0.06, OR, loc=(0.02, 0, 0.52), cotes=10)


def village(p):
    M.village(p, 0.0)


def territoire(p):
    """Case et ses bornes : le territoire agrandi."""
    M.terrain(p, 'P', 0.12)
    for (x, y) in [(0.45, 0.45), (-0.45, 0.45), (0.45, -0.45), (-0.45, -0.45)]:
        cylindre('borne', 0.015, 0.015, 0.3, p['bois'], loc=(x, y, 0.12), cotes=5)
        boite('fanion', 0.01, 0.1, 0.07, '#B5452E', loc=(x, y + 0.05, 0.37))


def riposte(p):
    """Bouclier et flèche qui revient : la riposte."""
    plaque([(-0.32, 0.36), (0.32, 0.36), (0.32, 0.0), (0, -0.42), (-0.32, 0.0)], '#3F68B8', 0.0, 0.12)
    arc(0.02, 0.0, 0.1, 0.18, math.radians(-30), math.radians(200), BLANC, 0.12, 0.06)
    pointe(0.16, -0.07, math.radians(-120), 0.08, BLANC, 0.12, 0.06)


def detruit(p):
    """Éclat brisé : l'unité est détruite."""
    etoile(0, 0, 0.46, ORANGE, 0.0, 0.1, n=8, creux=0.55)
    etoile(0, 0, 0.26, JAUNE, 0.1, 0.04, n=8, creux=0.55)


def fermer(p):
    pastille(GRIS)
    barre(-0.2, -0.2, 0.2, 0.2, 0.12, BLANC)
    barre(-0.2, 0.2, 0.2, -0.2, 0.12, BLANC)


def retour(p):
    pastille(BLEU)
    barre(0.22, 0, -0.08, 0, 0.12, BLANC)
    pointe(-0.12, 0, math.pi, 0.17, BLANC)


def repos(p):
    """Deux barres de pause : l'unité a fini son tour."""
    pastille('#7A8494')
    barre(-0.13, -0.2, -0.13, 0.2, 0.1, BLANC)
    barre(0.13, -0.2, 0.13, 0.2, 0.1, BLANC)


def monstre(p):
    """Tête de monstre de la brume : cornes, yeux lumineux."""
    plaque(cercle(0, -0.02, 0.32, 24), VIOLET, 0.0, 0.14)
    for s in (-1, 1):
        plaque([(s * 0.14, 0.22), (s * 0.3, 0.2), (s * 0.34, 0.46)], VIOLET, 0.0, 0.14)
        disque(s * 0.12, 0.02, 0.06, '#D8FF4A', 0.14, 0.03)
    plaque([(-0.14, -0.16), (0.14, -0.16), (0.1, -0.22), (-0.1, -0.22)], '#2A1E3A', 0.14, 0.02)


def alerte(p):
    plaque([(0, 0.44), (0.44, -0.34), (-0.44, -0.34)], JAUNE, 0.0, 0.12)
    barre(0, 0.2, 0, -0.08, 0.09, SOMBRE, 0.12, 0.04)
    disque(0, -0.2, 0.05, SOMBRE, 0.12, 0.04)


def coche(p):
    pastille(VERT)
    barre(-0.22, 0.0, -0.06, -0.16, 0.11, BLANC)
    barre(-0.08, -0.16, 0.24, 0.18, 0.11, BLANC)


def verrou(p):
    arc(0, 0.08, 0.13, 0.21, 0, math.pi, '#8E96A6', 0.03, 0.06)
    barre(-0.17, 0.08, -0.17, -0.02, 0.08, '#8E96A6', 0.03, 0.06)
    barre(0.17, 0.08, 0.17, -0.02, 0.08, '#8E96A6', 0.03, 0.06)
    plaque([(-0.28, -0.42), (0.28, -0.42), (0.28, 0.04), (-0.28, 0.04)], OR, 0.0, 0.12)
    disque(0, -0.16, 0.05, SOMBRE, 0.12, 0.03)
    barre(0, -0.18, 0, -0.3, 0.04, SOMBRE, 0.12, 0.03)


def exclut(p):
    """Interdit : prendre l'un ferme l'autre."""
    arc(0, 0, 0.3, 0.42, 0, 2 * math.pi, ROUGE, 0.0, 0.12, n=28)
    barre(-0.24, -0.24, 0.24, 0.24, 0.11, ROUGE, 0.0, 0.12)


def merveille(p):
    """Gemme taillée sur un socle : l'œuvre unique."""
    cylindre('socle', 0.26, 0.3, 0.08, '#C9C3B8', cotes=8)
    bm = bmesh.new()
    top = [bm.verts.new((0.2 * math.cos(a), 0.2 * math.sin(a), 0.42)) for a in [i * math.pi / 4 for i in range(8)]]
    bas = bm.verts.new((0, 0, 0.1))
    haut = bm.verts.new((0, 0, 0.56))
    for i in range(8):
        bm.faces.new([top[i], top[(i + 1) % 8], bas])
        bm.faces.new([top[(i + 1) % 8], top[i], haut])
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    objet('gemme', bm, '#B04AD8')


def contact(p):
    """Deux pointes qui se touchent : le corps à corps."""
    pastille('#B5452E')
    pointe(-0.06, 0, 0, 0.18, BLANC)
    barre(-0.32, 0, -0.12, 0, 0.1, BLANC)
    pointe(0.06, 0, math.pi, 0.18, BLANC)
    barre(0.32, 0, 0.12, 0, 0.1, BLANC)


def voisins(p):
    """Une case et ses quatre voisines."""
    def los(cx, cy, r, col, w0):
        plaque([(cx, cy + r), (cx + r, cy), (cx, cy - r), (cx - r, cy)], col, w0, 0.1)
    los(0, 0, 0.17, OR, 0.04)
    for (x, y) in [(0.3, 0), (-0.3, 0), (0, 0.3), (0, -0.3)]:
        los(x, y, 0.12, '#4E9A3A', 0.0)


def carte(p):
    """Carte dépliée en trois volets."""
    for i, col in enumerate(['#F3E2B5', '#E3CB92', '#F3E2B5']):
        x0 = -0.36 + i * 0.24
        dy = 0.04 if i % 2 else 0
        plaque([(x0, -0.3 + dy), (x0 + 0.24, -0.3 + (0.04 - dy)), (x0 + 0.24, 0.3 + (0.04 - dy)), (x0, 0.3 + dy)], col, 0.0, 0.06)
    barre(-0.22, -0.12, 0.2, 0.14, 0.04, '#B5452E', 0.06, 0.02)
    etoile(0.2, 0.14, 0.07, '#B5452E', 0.06, 0.03)


def fer(p):
    """Branche Fer : une enclume."""
    plaque([(-0.42, 0.18), (0.32, 0.18), (0.42, 0.08), (0.2, 0.0), (0.12, -0.18), (-0.12, -0.18), (-0.18, 0.0), (-0.42, 0.06)], '#B5452E', 0.0, 0.14)
    plaque([(-0.26, -0.18), (0.26, -0.18), (0.3, -0.34), (-0.3, -0.34)], mix('#B5452E', '#000000', 0.25), 0.0, 0.14)


def terre(p):
    """Branche Terre : une feuille."""
    pts = [(0.4 * math.sin(t) * (1 - abs(math.cos(t)) * 0.0) * 0.6, 0.42 * math.cos(t)) for t in [i / 30 * 2 * math.pi for i in range(30)]]
    plaque([(x * (1.0 if True else 1), y) for x, y in pts], '#4E9A3A', 0.0, 0.12)
    barre(0, -0.48, 0, 0.32, 0.04, mix('#4E9A3A', '#000000', 0.35), 0.12, 0.03)
    for k in (-0.15, 0.0, 0.15):
        barre(0, k, 0.14, k + 0.12, 0.03, mix('#4E9A3A', '#000000', 0.35), 0.12, 0.03)
        barre(0, k, -0.14, k + 0.12, 0.03, mix('#4E9A3A', '#000000', 0.35), 0.12, 0.03)


def souffle(p):
    """Branche Souffle : trois traits de vent enroulés."""
    for k, (y, l) in enumerate([(0.24, 0.6), (0.0, 0.8), (-0.24, 0.5)]):
        barre(-0.42, y, -0.42 + l * 0.7, y, 0.09, '#3D7FD6', 0.0, 0.12)
        arc(-0.42 + l * 0.7, y + 0.08, 0.04, 0.12, -math.pi / 2, math.pi * 0.9, '#3D7FD6', 0.0, 0.12, 8)


def terrain_icone(t):
    return lambda p: M.terrain(p, t, 0.14)


def brume(p):
    for (x, y, r) in [(-0.2, -0.04, 0.2), (0.05, 0.08, 0.26), (0.26, -0.06, 0.18), (0.0, -0.14, 0.2)]:
        boule('nuage', r, '#E8ECF4', loc=(x * 0.7, x * 0.7, 0.3 + y), subdiv=2)


def ruine(p):
    M.ruine(p, 0.0)


def victoire(p):
    """Coupe de victoire."""
    cylindre('pied', 0.18, 0.2, 0.05, OR, cotes=10)
    cylindre('tige', 0.04, 0.04, 0.18, OR, loc=(0, 0, 0.05), cotes=8)
    cylindre('coupe', 0.08, 0.26, 0.3, OR, loc=(0, 0, 0.22), cotes=14)
    for s in (-1, 1):
        cylindre('anse', 0.035, 0.035, 0.16, OR, loc=(0, s * 0.27, 0.32), cotes=6)


def defaite(p):
    """Épée brisée."""
    plaque([(-0.05, -0.1), (0.05, -0.1), (0.05, 0.08), (-0.05, 0.12)], '#9AA2AE', 0.0, 0.1)
    plaque([(0.02, 0.2), (0.12, 0.18), (0.24, 0.42), (0.16, 0.48), (0.1, 0.42)], '#9AA2AE', 0.0, 0.1)
    barre(-0.2, -0.12, 0.2, -0.12, 0.07, '#5A4030', 0.0, 0.13)
    barre(0, -0.14, 0, -0.38, 0.07, '#5A4030', 0.0, 0.12)


def nulle(p):
    pastille('#8E96A6')
    barre(-0.22, 0.12, 0.22, 0.12, 0.08, BLANC)
    barre(-0.22, -0.12, 0.22, -0.12, 0.08, BLANC)


def record(p):
    """Médaille et son ruban."""
    plaque([(-0.2, 0.46), (-0.04, 0.46), (0.06, 0.06), (-0.08, 0.06)], '#3D6FD6', -0.02, 0.06)
    plaque([(0.2, 0.46), (0.04, 0.46), (-0.06, 0.06), (0.08, 0.06)], '#C8402E', -0.02, 0.06)
    disque(0, -0.14, 0.26, OR, 0.0, 0.12)
    etoile(0, -0.14, 0.14, '#FFF1B8', 0.12, 0.03)


def defi(p):
    """Page de calendrier et étoile : le défi du jour."""
    plaque([(-0.32, -0.38), (0.32, -0.38), (0.32, 0.3), (-0.32, 0.3)], '#F6F2E8', 0.0, 0.08)
    plaque([(-0.32, 0.18), (0.32, 0.18), (0.32, 0.36), (-0.32, 0.36)], ROUGE, 0.08, 0.02)
    etoile(0, -0.1, 0.2, OR, 0.08, 0.04)


def abandon(p):
    """Drapeau blanc sur un mât sombre."""
    barre(-0.26, -0.46, -0.26, 0.44, 0.05, SOMBRE, 0.0, 0.08)
    plaque([(-0.24, 0.42), (0.34, 0.36), (0.3, 0.12), (0.34, -0.04), (-0.24, 0.0)], '#F6F6F2', 0.0, 0.06)


def revoir(p):
    pastille(VIOLET)
    arc(0, 0, 0.22, 0.3, math.radians(120), math.radians(400), BLANC)
    plaque([(-0.06, -0.1), (-0.06, 0.1), (0.1, 0)], BLANC, 0.1, 0.08)


def nouvelle_partie(p):
    pastille(VERT)
    barre(-0.24, 0, 0.24, 0, 0.12, BLANC)
    barre(0, -0.24, 0, 0.24, 0.12, BLANC)


def jouer(p):
    pastille(VERT)
    plaque([(-0.12, -0.22), (-0.12, 0.22), (0.24, 0)], BLANC, 0.1, 0.08)


def accueil(p):
    pastille(BLEU)
    maison_g(0, -0.02, 1.0, BLANC)


def carnet(p):
    """Carnet relié et son signet."""
    plaque([(-0.3, -0.4), (0.3, -0.4), (0.3, 0.4), (-0.3, 0.4)], '#8A5A34', 0.0, 0.1)
    plaque([(-0.22, -0.34), (0.26, -0.34), (0.26, 0.34), (-0.22, 0.34)], '#F3E2B5', 0.1, 0.02)
    plaque([(0.06, 0.4), (0.16, 0.4), (0.16, 0.06), (0.11, 0.12), (0.06, 0.06)], ROUGE, 0.12, 0.02)
    for k in (-0.2, -0.08, 0.04):
        barre(-0.16, k, 0.02, k, 0.03, '#8A7A60', 0.12, 0.01)


def boite_fleche(sens):
    def f(p):
        plaque([(-0.36, -0.42), (0.36, -0.42), (0.36, -0.02), (0.22, -0.02), (0.22, -0.28), (-0.22, -0.28), (-0.22, -0.02), (-0.36, -0.02)], '#8A5A34', 0.0, 0.12)
        if sens > 0:
            barre(0, -0.2, 0, 0.2, 0.12, BLEU, 0.0, 0.12)
            pointe(0, 0.28, math.pi / 2, 0.17, BLEU, 0.0, 0.12)
        else:
            barre(0, 0.44, 0, 0.04, 0.12, BLEU, 0.0, 0.12)
            pointe(0, -0.06, -math.pi / 2, 0.17, BLEU, 0.0, 0.12)
    return f


def copier(p):
    plaque([(-0.3, -0.18), (0.14, -0.18), (0.14, 0.42), (-0.3, 0.42)], '#B8C0CE', 0.0, 0.06)
    plaque([(-0.14, -0.42), (0.3, -0.42), (0.3, 0.18), (-0.14, 0.18)], '#F6F2E8', 0.08, 0.06)


def suivant(double, miroir=False):
    def f(p):
        s = -1 if miroir else 1
        pastille(BLEU)
        if double:
            for dx in (-0.12, 0.1):
                plaque([(s * (dx - 0.1), -0.2), (s * (dx - 0.1), 0.2), (s * (dx + 0.14), 0)], BLANC, 0.1, 0.08)
        else:
            plaque([(s * -0.14, -0.22), (s * -0.14, 0.22), (s * 0.14, 0)], BLANC, 0.1, 0.08)
            barre(s * 0.2, -0.22, s * 0.2, 0.22, 0.07, BLANC)
    return f


def spectateur(p):
    """Un œil ouvert."""
    pts = [(0.44 * math.cos(t), 0.24 * math.sin(t) * abs(math.sin(t)) ** 0.2) for t in [i / 32 * 2 * math.pi for i in range(32)]]
    plaque(pts, BLANC, 0.0, 0.1)
    disque(0, 0, 0.17, '#3D6FD6', 0.1, 0.03)
    disque(0, 0, 0.08, SOMBRE, 0.13, 0.02)


def reglages(p):
    """Trois curseurs : les réglages."""
    pastille(GRIS)
    for k, x in enumerate([-0.12, 0.1, -0.02]):
        y = 0.18 - k * 0.18
        barre(-0.26, y, 0.26, y, 0.05, BLANC)
        disque(x, y, 0.065, OR, 0.1, 0.1)


def aide(p):
    pastille(BLEU)
    arc(0, 0.1, 0.09, 0.18, math.radians(-60), math.radians(190), BLANC)
    barre(0.08, 0.0, 0.0, -0.1, 0.09, BLANC)
    barre(0, -0.08, 0, -0.14, 0.09, BLANC)
    disque(0, -0.25, 0.055, BLANC, 0.1, 0.08)


def astuce(p):
    """Ampoule allumée."""
    disque(0, 0.1, 0.27, '#FFD84A', 0.0, 0.12)
    plaque([(-0.13, -0.2), (0.13, -0.2), (0.11, -0.36), (-0.11, -0.36)], '#8E96A6', 0.0, 0.12)
    for a in (0.6, 1.57, 2.54):
        barre(0.36 * math.cos(a), 0.1 + 0.36 * math.sin(a), 0.46 * math.cos(a), 0.1 + 0.46 * math.sin(a), 0.05, '#FFD84A', 0.0, 0.08)


def joueurs(p):
    pion(-0.14, 0.02, 1.1, '#3D6FD6', 0.0, 0.1)
    pion(0.16, -0.04, 1.2, '#C8402E', 0.06, 0.1)


def telephone(p):
    plaque([(-0.22, -0.44), (0.22, -0.44), (0.22, 0.44), (-0.22, 0.44)], SOMBRE, 0.0, 0.1)
    plaque([(-0.17, -0.3), (0.17, -0.3), (0.17, 0.36), (-0.17, 0.36)], '#7FC4F0', 0.1, 0.02)
    disque(0, -0.37, 0.035, '#8E96A6', 0.1, 0.02)


def difficulte(p):
    """Éclat orange (répété une à trois fois pour le niveau de l'ordinateur)."""
    etoile(0, 0, 0.44, ORANGE, 0.0, 0.14, n=4, creux=0.4)


def bruitages(p):
    plaque([(-0.36, -0.12), (-0.2, -0.12), (0.02, -0.32), (0.02, 0.32), (-0.2, 0.12), (-0.36, 0.12)], SOMBRE, 0.0, 0.12)
    for r in (0.16, 0.28):
        arc(0.04, 0, r, r + 0.06, -math.pi / 3, math.pi / 3, BLEU, 0.0, 0.1, 8)


def musique(p):
    disque(-0.16, -0.26, 0.12, VIOLET, 0.0, 0.12)
    barre(-0.06, -0.26, -0.06, 0.34, 0.06, VIOLET, 0.0, 0.12)
    plaque([(-0.06, 0.38), (0.26, 0.26), (0.26, 0.12), (-0.06, 0.24)], VIOLET, 0.0, 0.12)


def animations(p):
    """Balle en mouvement et ses traînées."""
    disque(0.16, 0.0, 0.2, ORANGE, 0.0, 0.12)
    for k, y in enumerate([0.12, 0.0, -0.12]):
        barre(-0.42, y, -0.08, y, 0.05, mix(ORANGE, '#FFFFFF', 0.4), 0.0, 0.06)


def vitesse(p):
    """Éclair : la vitesse."""
    plaque([(0.08, 0.46), (-0.26, -0.04), (-0.02, -0.04), (-0.1, -0.46), (0.28, 0.08), (0.04, 0.08)], JAUNE, 0.0, 0.14)


def theme(p):
    """Palette de peintre."""
    pts = cercle(0, 0, 0.42, 28)
    plaque(pts, '#E8D2A8', 0.0, 0.1)
    for (x, y, c) in [(-0.2, 0.18, ROUGE), (0.04, 0.26, BLEU), (0.24, 0.12, VERT), (-0.24, -0.08, JAUNE)]:
        disque(x, y, 0.08, c, 0.1, 0.03)
    disque(0.14, -0.18, 0.09, '#B8A27A', 0.1, 0.0)


def fleche(p):
    """Flèche d'or : elle doit se voir à 14 dp sur un panneau sombre comme sur un panneau clair (liseré sombre)."""
    barre(-0.4, 0, 0.12, 0, 0.2, OR, 0.0, 0.12)
    pointe(0.2, 0, 0, 0.28, OR, 0.0, 0.12)


# ---------- Les 7 redessinées ----------
def annuler(p):
    """Flèche courbe épaisse qui revient vers la gauche, sur pastille orange."""
    pastille(ORANGE)
    arc(0.02, -0.04, 0.12, 0.22, math.radians(-90), math.radians(110), BLANC)
    pointe(-0.07, 0.15, math.radians(170), 0.13, BLANC)
    barre(0.02, -0.21, -0.18, -0.21, 0.1, BLANC)


def menu(p):
    pastille(GRIS)
    for y in (0.18, 0.0, -0.18):
        barre(-0.22, y, 0.22, y, 0.07, BLANC)


def renvoyer(p):
    """Un pion qui s'en va : renvoyer l'unité."""
    pastille('#8E5A3A')
    pion(-0.1, -0.02, 1.1, BLANC)
    barre(0.06, -0.02, 0.24, -0.02, 0.07, BLANC)
    pointe(0.28, -0.02, 0, 0.1, BLANC)


def prendre(p):
    """Porte de ville et flèche qui entre : prendre la ville."""
    plaque([(-0.4, -0.4), (0.4, -0.4), (0.4, 0.3), (0.26, 0.3), (0.26, 0.4), (0.12, 0.4), (0.12, 0.3), (-0.12, 0.3), (-0.12, 0.4), (-0.26, 0.4), (-0.26, 0.3), (-0.4, 0.3)], '#C9C3B8', 0.0, 0.1)
    plaque(cercle(0, -0.08, 0.16, 16, 0, math.pi) + [(-0.16, -0.4), (0.16, -0.4)], SOMBRE, 0.1, 0.02)
    barre(-0.0, 0.1, 0.0, -0.16, 0.08, ROUGE, 0.12, 0.06)
    pointe(0, -0.22, -math.pi / 2, 0.1, ROUGE, 0.12, 0.06)


def defense(p):
    """Muraille crénelée : la défense de la case (le bouclier reste à « fortifier »)."""
    pts = [(-0.42, -0.36), (0.42, -0.36), (0.42, 0.24)]
    for i in range(4):
        x = 0.42 - i * 0.24
        pts += [(x, 0.36), (x - 0.12, 0.36), (x - 0.12, 0.24), (x - 0.24, 0.24)] if i < 3 else [(x, 0.36), (-0.42, 0.36)]
    plaque([(-0.42, -0.36), (0.42, -0.36), (0.42, 0.24), (-0.42, 0.24)], '#8E96A6', 0.0, 0.14)
    for x in (-0.36, -0.06, 0.24):
        plaque([(x, 0.24), (x + 0.14, 0.24), (x + 0.14, 0.38), (x, 0.38)], '#8E96A6', 0.0, 0.14)
    plaque([(-0.08, -0.36), (0.08, -0.36), (0.08, -0.12), (-0.08, -0.12)], SOMBRE, 0.14, 0.02)


def rechercher(p):
    """Loupe : chercher une avancée."""
    arc(-0.06, 0.08, 0.2, 0.3, 0, 2 * math.pi, '#5E6472', 0.0, 0.12, 24)
    disque(-0.06, 0.08, 0.2, '#BFE3F2', 0.02, 0.06)
    barre(0.15, -0.13, 0.36, -0.36, 0.12, '#8A5A2A', 0.0, 0.12)


def produire(p):
    """Un pion et un plus : produire une unité."""
    pastille('#3E7A9A')
    pion(-0.08, -0.04, 1.1, BLANC)
    barre(0.14, 0.2, 0.3, 0.2, 0.06, OR, 0.12, 0.06)
    barre(0.22, 0.12, 0.22, 0.28, 0.06, OR, 0.12, 0.06)


# nom → (modèle, nom pour TalkBack, se lit à 24 dp)
D43 = {
    'icone_tour': (tour, 'Tour', True), 'icone_vie': (vie, 'Points de vie', True), 'icone_force': (force, 'Attaque', True),
    'icone_portee': (portee, 'Portée', True), 'icone_revenu': (revenu, 'Revenu par tour', True), 'icone_niveau': (niveau, 'Niveau', True),
    'icone_capitale': (capitale, 'Capitale', True), 'icone_village': (village, 'Village', True), 'icone_territoire': (territoire, 'Territoire agrandi', False),
    'icone_riposte': (riposte, 'Riposte', True), 'icone_detruit': (detruit, 'Détruit', True), 'icone_fermer': (fermer, 'Fermer', True),
    'icone_retour': (retour, 'Retour', True), 'icone_repos': (repos, 'A fini son tour', True), 'icone_monstre': (monstre, 'Monstre de nuit', True),
    'icone_alerte': (alerte, 'Alerte', True), 'icone_coche': (coche, 'Acquis', True), 'icone_verrou': (verrou, 'Verrouillé', True),
    'icone_exclut': (exclut, 'Exclut l’autre choix', True), 'icone_merveille': (merveille, 'Merveille', True), 'icone_contact': (contact, 'Corps à corps', True),
    'icone_voisins': (voisins, 'Cases voisines', True), 'icone_carte': (carte, 'Toute la carte', True),
    'icone_fer': (fer, 'Branche Fer', True), 'icone_terre': (terre, 'Branche Terre', True), 'icone_souffle': (souffle, 'Branche Souffle', True),
    'icone_plaine': (terrain_icone('P'), 'Plaine', True), 'icone_foret': (terrain_icone('F'), 'Forêt', True), 'icone_colline': (terrain_icone('C'), 'Colline', True),
    'icone_montagne': (terrain_icone('M'), 'Montagne', True), 'icone_eau': (terrain_icone('E'), 'Eau', True),
    'icone_brume': (brume, 'Brume', True), 'icone_ruine': (ruine, 'Ruine', True),
    'icone_victoire': (victoire, 'Victoire', True), 'icone_defaite': (defaite, 'Défaite', True), 'icone_nulle': (nulle, 'Partie nulle', True),
    'icone_record': (record, 'Record', True), 'icone_defi': (defi, 'Défi du jour', True), 'icone_abandon': (abandon, 'Abandonner', True),
    'icone_revoir': (revoir, 'Revoir la partie', False), 'icone_nouvelle_partie': (nouvelle_partie, 'Nouvelle partie', False),
    'icone_jouer': (jouer, 'Jouer', True), 'icone_accueil': (accueil, 'Accueil', True), 'icone_carnet': (carnet, 'Carnet des parties', True),
    'icone_exporter': (boite_fleche(1), 'Exporter', True), 'icone_importer': (boite_fleche(-1), 'Importer', True), 'icone_copier': (copier, 'Copier', True),
    'icone_coup_suivant': (suivant(False), 'Coup suivant', True), 'icone_coup_precedent': (suivant(False, True), 'Coup précédent', True),
    'icone_tour_suivant': (suivant(True), 'Tour suivant', True), 'icone_tour_precedent': (suivant(True, True), 'Tour précédent', True),
    'icone_spectateur': (spectateur, 'Spectateur', True), 'icone_reglages': (reglages, 'Réglages', True), 'icone_aide': (aide, 'Comment jouer', True),
    'icone_astuce': (astuce, 'Astuces', False), 'icone_joueurs': (joueurs, 'Joueurs', True), 'icone_telephone': (telephone, 'Joueurs sur ce téléphone', True),
    'icone_difficulte': (difficulte, 'Niveau de l’ordinateur', True), 'icone_bruitages': (bruitages, 'Bruitages', True), 'icone_musique': (musique, 'Musique', True),
    'icone_animations': (animations, 'Animations', True), 'icone_vitesse': (vitesse, 'Vitesse', True), 'icone_theme': (theme, 'Thème', True),
    'icone_fleche': (fleche, 'Devient', True),
    # redessinées
    'icone_annuler': (annuler, 'Annuler le coup', True), 'icone_menu': (menu, 'Menu', True), 'icone_renvoyer': (renvoyer, 'Renvoyer l’unité', True),
    'icone_prendre': (prendre, 'Prendre la ville', True), 'icone_defense': (defense, 'Défense', True), 'icone_rechercher': (rechercher, 'Rechercher', True),
    'icone_produire': (produire, 'Produire une unité', True),
}

# noms pour TalkBack des icônes déjà livrées
NOMS_ANCIENS = {
    'icone_vivres': 'Vivres', 'icone_points': 'Points', 'icone_unites': 'Unités', 'icone_fin_tour': 'Fin du tour', 'icone_fortifier': 'Fortifier',
    'icone_soigner': 'Soigner', 'icone_attaquer': 'Attaquer', 'icone_deplacer': 'Déplacer', 'icone_rallier': 'Rallier', 'icone_agrandir': 'Agrandir',
    'icone_exploiter': 'Exploiter', 'icone_batir': 'Bâtir', 'icone_lunette': 'Vision', 'icone_evolution': 'Évolution', 'icone_ville': 'Ville',
    'icone_savoir': 'Savoir', 'icone_recommencer': 'Recommencer', 'icone_soir': 'Le soir tombe', 'icone_aube': 'L’aube se lève', 'icone_combler': 'Combler l’antre',
    'avancee_arcs': 'Arcs', 'avancee_dressage': 'Dressage', 'avancee_walls_tech': 'Remparts', 'avancee_forge': 'Forge', 'avancee_arena': 'Arène des Crêtes',
    'avancee_fields': 'Champs', 'avancee_quarries': 'Carrières', 'avancee_markets': 'Marchés', 'avancee_granaries': 'Greniers',
    'avancee_great_orchard': 'Grand Verger', 'avancee_trails': 'Sentiers', 'avancee_mechanics': 'Mécanique', 'avancee_cartographers': 'Cartographes',
    'avancee_schools': 'Écoles', 'avancee_mist_tower': 'Tour des Brumes', 'avancee_raid': 'Razzia', 'avancee_standing_stones': 'Pierres levées',
    'avancee_sky_reading': 'Lecture du ciel', 'avancee_wind_trails': 'Chemins du vent', 'batiment_walls': 'Remparts', 'batiment_market': 'Marché',
    'exploitation_field': 'Champ', 'exploitation_gathering': 'Cueillette', 'exploitation_quarry': 'Carrière',
    'clan_crocs': 'Crocs-Rouges', 'clan_mur': 'Murailliers', 'clan_veil': 'Veilleurs d’Astres', 'clan_vents': 'Vents-Errants',
}


def toutes():
    """Les icônes d'art/icones (en gardant leurs modèles), les 7 redessinées à la place, puis les nouvelles."""
    from icones import ICONES
    d = {n: (f, NOMS_ANCIENS.get(n, n), True) for n, f in ICONES.items()}
    d.update(D43)
    from icones_d48 import D48   # logos de spécialité et icônes des écarts (D-48)
    d.update(D48)
    return d
