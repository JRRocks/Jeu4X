# Icônes des menus (D-43, inventaire de S1 : docs/environnement/d43/inventaire-icones.md, branche s1-environnement).
# Chaque icône est un pictogramme en relief : un dessin plat (traits épais, aplats) extrudé, tourné vers la caméra,
# puis habillé dans la matière du thème (biseau, veine du bois, lumière). Deux couleurs au plus pour celles qui se lisent à 24 dp.
# Repère du dessin : x vers la droite, y vers le haut, dans le carré [-0,5 ; 0,5].
import math

import bpy  # noqa: F401
import bmesh
from lib import boule, groupe, mix, objet, rattacher
import modeles as M

EP = 0.09          # épaisseur du relief
INCLINE = (math.radians(50), 0, math.radians(50))   # face presque vers la caméra, un peu de tranche visible

# couleurs communes (assez moyennes pour se lire sur un panneau clair comme sur un panneau sombre, avec le liseré)
C = {'bois': '#B8732E', 'rouge': '#D2392B', 'vert': '#3E9A4A', 'bleu': '#3D7FD6', 'or': '#E0A321', 'gris': '#8E96A8',
     'acier': '#A7B1C2', 'sombre': '#86705E', 'blanc': '#F4EFE6', 'violet': '#7A5CC8', 'brun': '#8A5A34', 'ciel': '#5CB8E6'}

_G = None


def dessin():
    global _G
    _G = groupe('icone')
    _G.rotation_euler = INCLINE
    return _G


def _prisme(nom, pts, col, z=0.0, ep=EP):
    bm = bmesh.new()
    bas = [bm.verts.new((x, y, z)) for x, y in pts]
    haut = [bm.verts.new((x, y, z + ep)) for x, y in pts]
    n = len(pts)
    try:
        bm.faces.new(bas[::-1])
        bm.faces.new(haut)
    except ValueError:
        pass
    for i in range(n):
        j = (i + 1) % n
        try:
            bm.faces.new((bas[i], bas[j], haut[j], haut[i]))
        except ValueError:
            pass
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    ob = objet(nom, bm, col)
    rattacher(_G, ob)
    return ob


def aplat(pts, col, z=0.0, ep=EP):
    """Surface pleine (polygone convexe ou en étoile autour de son centre)."""
    return _prisme('aplat', pts, col, z, ep)


def disque(cx, cy, r, col, z=0.0, ep=EP, n=24):
    return aplat([(cx + r * math.cos(2 * math.pi * i / n), cy + r * math.sin(2 * math.pi * i / n)) for i in range(n)], col, z, ep)


def trait(pts, w, col, z=0.0, ep=EP, ferme=False, bouts=True):
    """Trait épais : un quadrilatère par segment, des disques aux jointures."""
    seg = list(zip(pts, pts[1:] + ([pts[0]] if ferme else [])))
    for (x0, y0), (x1, y1) in seg:
        dx, dy = x1 - x0, y1 - y0
        L = math.hypot(dx, dy) or 1
        nx, ny = -dy / L * w / 2, dx / L * w / 2
        aplat([(x0 + nx, y0 + ny), (x1 + nx, y1 + ny), (x1 - nx, y1 - ny), (x0 - nx, y0 - ny)], col, z, ep)
    joints = pts if (bouts or ferme) else pts[1:-1]
    for (x, y) in joints:
        disque(x, y, w / 2, col, z, ep, 12)


def arc(cx, cy, r, a0, a1, n=16):
    return [(cx + r * math.cos(math.radians(a0 + (a1 - a0) * i / n)), cy + r * math.sin(math.radians(a0 + (a1 - a0) * i / n))) for i in range(n + 1)]


def anneau(cx, cy, r, w, col, z=0.0, a0=0, a1=360):
    trait(arc(cx, cy, r, a0, a1, 28), w, col, z, ferme=(a1 - a0 >= 360))


def fleche(x0, y0, x1, y1, w, col, z=0.0, tete=None):
    """Flèche droite : un trait et une pointe triangulaire."""
    tete = tete or w * 2.6
    dx, dy = x1 - x0, y1 - y0
    L = math.hypot(dx, dy)
    ux, uy = dx / L, dy / L
    bx, by = x1 - ux * tete * 0.9, y1 - uy * tete * 0.9
    trait([(x0, y0), (bx, by)], w, col, z)
    aplat([(x1, y1), (bx - uy * tete * 0.75, by + ux * tete * 0.75), (bx + uy * tete * 0.75, by - ux * tete * 0.75)], col, z)


def pointe_arc(pts, w, col, z=0.0):
    """Pointe de flèche au bout d'un tracé courbe."""
    (x0, y0), (x1, y1) = pts[-2], pts[-1]
    dx, dy = x1 - x0, y1 - y0
    L = math.hypot(dx, dy) or 1
    ux, uy = dx / L, dy / L
    t = w * 2.4
    aplat([(x1 + ux * t, y1 + uy * t), (x1 - uy * t, y1 + ux * t), (x1 + uy * t, y1 - ux * t)], col, z)


def etoile(cx, cy, r, ri, col, z=0.0, n=5, rot=90):
    return aplat([(cx + (r if i % 2 == 0 else ri) * math.cos(math.radians(rot + 180 * i / n)),
                   cy + (r if i % 2 == 0 else ri) * math.sin(math.radians(rot + 180 * i / n))) for i in range(2 * n)], col, z)


def rect(x0, y0, x1, y1, col, z=0.0, ep=EP):
    return aplat([(x0, y0), (x1, y0), (x1, y1), (x0, y1)], col, z, ep)


def pion(cx, cy, s, col, z=0.0):
    """Silhouette de pion : tête ronde et corps en cloche."""
    disque(cx, cy + 0.2 * s, 0.11 * s, col, z)
    aplat([(cx - 0.17 * s, cy - 0.22 * s), (cx + 0.17 * s, cy - 0.22 * s), (cx + 0.08 * s, cy + 0.08 * s), (cx - 0.08 * s, cy + 0.08 * s)], col, z)


def maison(cx, cy, s, mur, toit, z=0.0):
    rect(cx - 0.22 * s, cy - 0.25 * s, cx + 0.22 * s, cy + 0.05 * s, mur, z)
    aplat([(cx - 0.3 * s, cy + 0.03 * s), (cx + 0.3 * s, cy + 0.03 * s), (cx, cy + 0.3 * s)], toit, z + 0.01)


def lettre_z(cx, cy, s, w, col):
    trait([(cx - s, cy + s), (cx + s, cy + s), (cx - s, cy - s), (cx + s, cy - s)], w, col)


# ---------- Les icônes ----------
def tour():          # cadran : le tour qui passe
    dessin(); disque(0, 0, 0.4, C['blanc']); anneau(0, 0, 0.4, 0.09, C['bleu'], 0.02)
    trait([(0, 0), (0, 0.26)], 0.08, C['bleu'], 0.04); trait([(0, 0), (0.18, -0.08)], 0.08, C['bleu'], 0.04)


def vie():           # cœur
    dessin()
    pts = []
    for i in range(40):
        t = 2 * math.pi * i / 40
        x = 16 * math.sin(t) ** 3
        y = 13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t)
        pts.append((x / 36, y / 36 + 0.04))
    aplat(pts, C['rouge'])
    disque(-0.14, 0.14, 0.06, mix(C['rouge'], '#FFFFFF', 0.5), 0.02, 0.09)


def force():         # une épée droite (la caractéristique d'attaque)
    dessin()
    aplat([(-0.06, -0.12), (0.06, -0.12), (0.06, 0.36), (0, 0.46), (-0.06, 0.36)], C['acier'])
    rect(-0.2, -0.18, 0.2, -0.1, C['or'], 0.01); rect(-0.04, -0.4, 0.04, -0.18, C['brun']); disque(0, -0.42, 0.06, C['or'])


def portee():        # trajectoire en pointillés vers une cible
    dessin()
    for x, y in [(-0.4, -0.34), (-0.28, -0.12), (-0.12, 0.04), (0.06, 0.12)]:
        disque(x, y, 0.07, C['bleu'])
    anneau(0.3, 0.12, 0.15, 0.07, C['rouge']); disque(0.3, 0.12, 0.05, C['rouge'])


def revenu():        # gerbe dorée et flèche montante
    dessin(); disque(-0.06, -0.06, 0.3, C['or']); disque(-0.06, -0.06, 0.18, mix(C['or'], '#FFFFFF', 0.35), 0.02)
    fleche(0.26, -0.1, 0.26, 0.44, 0.1, C['vert'], 0.05)


def niveau():        # trois marches qui montent
    dessin()
    for i in range(3):
        rect(-0.4 + i * 0.28, -0.38, -0.16 + i * 0.28, -0.12 + i * 0.25, C['or'] if i == 2 else C['bois'])


def capitale():      # maison et couronne
    dessin(); maison(0, -0.12, 1.25, C['blanc'], C['rouge'])
    aplat([(-0.2, 0.26), (-0.2, 0.42), (-0.1, 0.32), (0, 0.46), (0.1, 0.32), (0.2, 0.42), (0.2, 0.26)], C['or'], 0.02)


def village():       # hutte ronde au toit de chaume
    dessin(); rect(-0.24, -0.36, 0.24, -0.04, C['blanc']); aplat([(-0.36, -0.06), (0.36, -0.06), (0, 0.4)], C['bois'], 0.01)
    rect(-0.06, -0.36, 0.06, -0.16, C['brun'], 0.02)


def territoire():    # une case et quatre flèches vers l'extérieur
    dessin(); aplat([(0, 0.2), (0.24, 0), (0, -0.2), (-0.24, 0)], C['vert'])
    for dx, dy in ((1, 1), (1, -1), (-1, 1), (-1, -1)):
        fleche(dx * 0.18, dy * 0.18, dx * 0.4, dy * 0.4, 0.06, C['bois'], 0.01, 0.12)


def riposte():       # flèche qui revient en demi-tour
    dessin(); pts = arc(0, 0, 0.26, -60, 200, 20)
    trait(pts, 0.11, C['rouge']); pointe_arc(pts, 0.11, C['rouge'])
    fleche(0.42, 0.34, 0.12, 0.08, 0.07, C['acier'], 0.02, 0.14)


def detruit():       # épée brisée en deux
    dessin()
    aplat([(-0.34, -0.3), (-0.26, -0.38), (0.0, -0.1), (-0.08, -0.02)], C['acier'])
    aplat([(0.04, 0.06), (0.12, -0.02), (0.38, 0.3), (0.34, 0.4), (0.26, 0.38)], C['acier'])
    trait([(-0.44, -0.18), (-0.18, -0.44)], 0.07, C['or'])
    for x, y in ((0.0, 0.16), (0.16, -0.12), (-0.06, 0.3)):
        etoile(x, y, 0.07, 0.03, C['rouge'], 0.02, 4)


def fermer():        # croix
    dessin(); trait([(-0.3, -0.3), (0.3, 0.3)], 0.16, C['sombre']); trait([(-0.3, 0.3), (0.3, -0.3)], 0.16, C['sombre'])


def retour():        # flèche vers la gauche
    dessin(); fleche(0.36, 0, -0.38, 0, 0.13, C['bleu'], tete=0.24)


def repos():         # « z z »
    dessin(); lettre_z(-0.12, -0.1, 0.16, 0.08, C['bleu']); lettre_z(0.24, 0.24, 0.1, 0.06, C['ciel'])


def monstre():       # tête ronde à cornes et yeux clairs
    dessin(); disque(0, -0.04, 0.34, C['violet'])
    for s in (-1, 1):
        aplat([(s * 0.16, 0.22), (s * 0.3, 0.2), (s * 0.36, 0.44)], C['violet'])
        disque(s * 0.12, 0.02, 0.07, C['blanc'], 0.03, 0.1)
    rect(-0.14, -0.2, 0.14, -0.14, C['blanc'], 0.03, 0.1)


def alerte():        # triangle et point d'exclamation
    dessin(); aplat([(0, 0.42), (0.44, -0.36), (-0.44, -0.36)], C['or'])
    trait([(0, 0.2), (0, -0.08)], 0.1, C['sombre'], 0.03); disque(0, -0.22, 0.06, C['sombre'], 0.03)


def coche():
    dessin(); trait([(-0.34, 0.0), (-0.1, -0.26), (0.36, 0.3)], 0.15, C['vert'])


def verrou():
    dessin(); rect(-0.26, -0.38, 0.26, 0.04, C['or']); anneau(0, 0.06, 0.17, 0.09, C['acier'], 0, 0, 180)
    trait([(-0.17, 0.06), (-0.17, 0.04)], 0.09, C['acier']); trait([(0.17, 0.06), (0.17, 0.04)], 0.09, C['acier'])
    disque(0, -0.14, 0.06, C['sombre'], 0.03)


def exclut():        # cercle barré
    dessin(); anneau(0, 0, 0.32, 0.1, C['rouge']); trait([(-0.22, -0.22), (0.22, 0.22)], 0.1, C['rouge'])


def merveille():
    dessin(); etoile(0, 0.02, 0.44, 0.19, C['or']); etoile(0, 0.02, 0.2, 0.09, mix(C['or'], '#FFFFFF', 0.5), 0.03)


def contact():       # deux flèches qui se touchent, une étincelle
    dessin(); fleche(-0.44, 0, -0.1, 0, 0.09, C['acier'], tete=0.16); fleche(0.44, 0, 0.1, 0, 0.09, C['acier'], tete=0.16)
    etoile(0, 0, 0.13, 0.05, C['or'], 0.03, 4)


def voisins():       # une case et ses quatre voisines
    dessin(); aplat([(0, 0.13), (0.13, 0), (0, -0.13), (-0.13, 0)], C['or'])
    for dx, dy in ((0, 1), (1, 0), (0, -1), (-1, 0)):
        aplat([(dx * 0.3, dy * 0.3 + 0.1), (dx * 0.3 + 0.1, dy * 0.3), (dx * 0.3, dy * 0.3 - 0.1), (dx * 0.3 - 0.1, dy * 0.3)], C['vert'])


def carte():         # carte pliée en trois
    dessin()
    for i, col in enumerate((C['blanc'], mix(C['blanc'], C['bois'], 0.25), C['blanc'])):
        x = -0.42 + i * 0.28
        aplat([(x, -0.32 + (0.06 if i % 2 else 0)), (x + 0.28, -0.32 + (0 if i % 2 else 0.06)), (x + 0.28, 0.32 + (0 if i % 2 else 0.06)), (x, 0.32 + (0.06 if i % 2 else 0))], col)
    trait([(-0.3, -0.1), (-0.1, 0.1), (0.12, -0.04), (0.3, 0.16)], 0.05, C['rouge'], 0.03)


def fer():           # enclume (branche Fer)
    dessin(); aplat([(-0.42, 0.12), (0.4, 0.12), (0.4, 0.0), (0.16, -0.06), (-0.2, -0.06), (-0.42, 0.04)], '#B5452E')
    rect(-0.1, -0.3, 0.1, -0.06, '#B5452E'); rect(-0.24, -0.4, 0.24, -0.3, mix('#B5452E', '#000000', 0.3))


def terre():         # pousse à deux feuilles (branche Terre)
    dessin(); trait([(0, -0.4), (0, 0.06)], 0.08, '#4E9A3A')
    for s in (-1, 1):
        aplat([(0, 0.02), (s * 0.18, 0.04), (s * 0.34, 0.2), (s * 0.18, 0.24), (0, 0.12)], '#4E9A3A')
    rect(-0.24, -0.42, 0.24, -0.34, C['brun'])


def souffle():       # volutes de vent (branche Souffle)
    dessin()
    for y, r, x1 in ((0.18, 0.12, 0.2), (-0.04, 0.0, 0.34), (-0.26, 0.1, 0.12)):
        pts = [(-0.4, y), (x1, y)] + (arc(x1, y + r, r, -90, 150, 10)[1:] if r else [])
        trait(pts, 0.08, '#3D7FD6')


def _terrain(t):
    def f():
        M.terrain(dict(_PAL), t, 0.2)
    return f


def brume():
    M.nuage(dict(_PAL), 0.2)


def ruine():
    M.ruine(dict(_PAL), 0.0)


def victoire():      # coupe
    dessin()
    aplat([(-0.3, 0.38), (0.3, 0.38), (0.22, 0.04), (0.1, -0.06), (-0.1, -0.06), (-0.22, 0.04)], C['or'])
    rect(-0.05, -0.26, 0.05, -0.06, C['or']); rect(-0.22, -0.4, 0.22, -0.26, C['bois'])
    for s in (-1, 1):
        anneau(s * 0.3, 0.2, 0.12, 0.06, C['or'], 0, -90 if s > 0 else 90, 90 if s > 0 else 270)
    etoile(0, 0.2, 0.1, 0.04, mix(C['or'], '#FFFFFF', 0.6), 0.03)


def defaite():       # étendard penché, drapeau déchiré qui pend
    dessin(); trait([(-0.4, -0.42), (0.1, 0.4)], 0.08, C['brun'])
    aplat([(0.08, 0.36), (0.36, 0.14), (0.3, -0.06), (0.36, -0.2), (0.2, -0.26), (-0.06, 0.12)], C['gris'], 0.01)
    trait([(0.16, -0.02), (0.26, 0.06)], 0.04, C['rouge'], 0.05)


def nulle():         # deux barres égales dans un cercle
    dessin(); anneau(0, 0, 0.36, 0.08, C['gris'])
    rect(-0.2, 0.06, 0.2, 0.14, C['sombre']); rect(-0.2, -0.14, 0.2, -0.06, C['sombre'])


def record():        # médaille à rubans
    dessin()
    aplat([(-0.2, 0.44), (-0.06, 0.44), (0.06, 0.0), (-0.08, 0.0)], C['rouge']); aplat([(0.2, 0.44), (0.06, 0.44), (-0.06, 0.0), (0.08, 0.0)], C['bleu'])
    disque(0, -0.16, 0.24, C['or'], 0.02); etoile(0, -0.16, 0.13, 0.06, mix(C['or'], '#FFFFFF', 0.5), 0.05)


def defi():          # cible
    dessin(); disque(0, 0, 0.4, C['rouge']); disque(0, 0, 0.28, C['blanc'], 0.02); disque(0, 0, 0.15, C['rouge'], 0.04)
    disque(0, 0, 0.05, C['blanc'], 0.06)


def abandon():       # drapeau blanc
    dessin(); trait([(-0.28, -0.44), (-0.28, 0.42)], 0.07, C['brun'])
    aplat([(-0.26, 0.4), (0.34, 0.34), (0.26, 0.18), (0.36, 0.02), (-0.26, 0.04)], C['blanc'], 0.01)


def revoir():        # flèche ronde et triangle de lecture
    dessin(); pts = arc(0, 0, 0.34, 130, 400, 22)
    trait(pts, 0.08, C['bleu']); pointe_arc(pts, 0.08, C['bleu'])
    aplat([(-0.08, 0.14), (0.16, 0), (-0.08, -0.14)], C['vert'], 0.02)


def nouvelle_partie():   # une case et un plus
    dessin(); aplat([(0, 0.34), (0.42, 0), (0, -0.34), (-0.42, 0)], C['vert'])
    rect(-0.05, -0.18, 0.05, 0.18, C['blanc'], 0.03); rect(-0.18, -0.05, 0.18, 0.05, C['blanc'], 0.03)


def jouer():
    dessin(); aplat([(-0.24, 0.36), (0.38, 0), (-0.24, -0.36)], C['vert'])


def accueil():       # maison
    dessin(); maison(0, -0.06, 1.35, C['blanc'], C['bleu']); rect(-0.06, -0.4, 0.06, -0.2, C['bleu'], 0.02)


def carnet():        # carnet fermé et son signet
    dessin(); rect(-0.3, -0.4, 0.3, 0.4, C['bois']); rect(-0.3, -0.4, -0.2, 0.4, mix(C['bois'], '#000000', 0.3), 0.01)
    aplat([(0.08, 0.4), (0.18, 0.4), (0.18, 0.04), (0.13, 0.1), (0.08, 0.04)], C['rouge'], 0.02)


def _plateau_fichier(col):
    trait([(-0.38, -0.02), (-0.38, -0.38), (0.38, -0.38), (0.38, -0.02)], 0.09, col)


def exporter():
    dessin(); _plateau_fichier(C['sombre']); fleche(0, -0.2, 0, 0.44, 0.1, C['vert'])


def importer():
    dessin(); _plateau_fichier(C['sombre']); fleche(0, 0.44, 0, -0.22, 0.1, C['bleu'])


def copier():
    dessin(); rect(-0.34, -0.38, 0.14, 0.18, C['gris']); rect(-0.14, -0.18, 0.36, 0.38, C['blanc'], 0.05)


def coup_suivant():
    dessin(); aplat([(-0.26, 0.32), (0.2, 0), (-0.26, -0.32)], C['bleu']); rect(0.22, -0.3, 0.32, 0.3, C['bleu'])


def tour_suivant():
    dessin(); aplat([(-0.42, 0.28), (-0.06, 0), (-0.42, -0.28)], C['bleu']); aplat([(-0.06, 0.28), (0.3, 0), (-0.06, -0.28)], C['bleu'])
    rect(0.32, -0.28, 0.42, 0.28, C['bleu'])


def spectateur():    # œil
    dessin(); pts = arc(0, -0.3, 0.5, 35, 145, 12) + arc(0, 0.3, 0.5, 215, 325, 12)
    aplat(pts, C['blanc']); disque(0, 0, 0.15, C['bleu'], 0.02); disque(0, 0, 0.06, C['sombre'], 0.04)
    trait(pts, 0.05, C['sombre'], 0.02, ferme=True)


def reglages():      # trois curseurs
    dessin()
    for y, x in ((0.26, -0.12), (0, 0.16), (-0.26, -0.2)):
        trait([(-0.38, y), (0.38, y)], 0.06, C['sombre']); disque(x, y, 0.09, C['or'], 0.02)


def aide():          # point d'interrogation dans un rond
    dessin(); disque(0, 0, 0.4, C['bleu'])
    pts = arc(0, 0.1, 0.13, 160, -60, 10) + [(0.0, -0.1)]
    trait(pts, 0.08, C['blanc'], 0.03); disque(0, -0.24, 0.055, C['blanc'], 0.03)


def astuce():        # ampoule
    dessin(); disque(0, 0.1, 0.28, C['or']); rect(-0.12, -0.32, 0.12, -0.14, C['gris']); rect(-0.08, -0.4, 0.08, -0.32, C['sombre'])
    disque(-0.08, 0.2, 0.07, mix(C['or'], '#FFFFFF', 0.6), 0.03)


def joueurs():
    dessin(); pion(-0.16, -0.02, 1.4, C['bleu']); pion(0.18, -0.06, 1.2, C['rouge'], 0.03)


def telephone():
    dessin(); rect(-0.2, -0.42, 0.2, 0.42, C['sombre']); rect(-0.15, -0.28, 0.15, 0.34, C['ciel'], 0.02); disque(0, -0.35, 0.03, C['gris'], 0.02)


def difficulte():    # flamme
    dessin(); aplat([(0, 0.44), (0.24, 0.1), (0.26, -0.18), (0.12, -0.36), (-0.12, -0.36), (-0.26, -0.16), (-0.18, 0.08), (-0.06, 0.0)], C['rouge'])
    aplat([(0.02, 0.14), (0.12, -0.08), (0.08, -0.26), (-0.08, -0.26), (-0.12, -0.1)], C['or'], 0.02)


def bruitages():     # haut-parleur et ondes
    dessin(); aplat([(-0.42, -0.12), (-0.26, -0.12), (-0.06, -0.3), (-0.06, 0.3), (-0.26, 0.12), (-0.42, 0.12)], C['sombre'])
    for r in (0.16, 0.3):
        trait(arc(-0.02, 0, r, -45, 45, 8), 0.06, C['bleu'])


def musique():       # croche
    dessin(); disque(-0.12, -0.26, 0.14, C['sombre']); trait([(0.0, -0.24), (0.0, 0.4)], 0.07, C['sombre'])
    aplat([(0.0, 0.4), (0.26, 0.24), (0.26, 0.1), (0.0, 0.24)], C['sombre'])


def animations():    # étincelles
    dessin(); etoile(-0.1, 0.0, 0.34, 0.09, C['or'], 0, 4); etoile(0.26, 0.26, 0.16, 0.05, C['bleu'], 0.02, 4)


def vitesse():       # compteur et aiguille
    dessin(); anneau(0, -0.12, 0.36, 0.09, C['sombre'], 0, 0, 180)
    trait([(-0.36, -0.12), (0.36, -0.12)], 0.06, C['sombre']); trait([(0, -0.12), (0.22, 0.14)], 0.07, C['rouge'], 0.02); disque(0, -0.12, 0.06, C['rouge'], 0.03)


def theme():         # palette de peintre
    dessin(); disque(0, 0, 0.4, C['bois']); disque(0.16, -0.16, 0.09, mix(C['bois'], '#000000', 0.35), 0.01)
    for (x, y), col in zip(((-0.18, 0.12), (0.02, 0.24), (0.2, 0.1)), (C['rouge'], C['or'], C['bleu'])):
        disque(x, y, 0.08, col, 0.03)


def fleche_simple():
    dessin(); fleche(-0.38, 0, 0.4, 0, 0.12, C['sombre'], tete=0.22)


# ---------- À redessiner ----------
def annuler():       # flèche de retour, grosse et pleine
    dessin(); pts = arc(0.02, -0.06, 0.3, 20, 200, 14)
    trait(pts, 0.14, C['bleu']); pointe_arc(pts, 0.14, C['bleu'])


def menu():          # trois barres
    dessin()
    for y in (0.24, 0, -0.24):
        trait([(-0.32, y), (0.32, y)], 0.12, C['sombre'])


def renvoyer():      # une unité qui s'en va
    dessin(); pion(-0.16, 0.0, 1.5, C['gris']); fleche(0.02, -0.1, 0.44, -0.1, 0.08, C['rouge'], 0.03, 0.16)


def prendre():       # tour crénelée et flèche qui entre
    dessin()
    aplat([(-0.1, -0.4), (0.38, -0.4), (0.38, 0.22), (0.3, 0.22), (0.3, 0.34), (0.2, 0.34), (0.2, 0.22), (0.1, 0.22), (0.1, 0.34), (0.0, 0.34), (0.0, 0.22), (-0.1, 0.22)], C['gris'])
    rect(0.08, -0.4, 0.2, -0.16, C['sombre'], 0.02)
    fleche(-0.46, -0.04, -0.04, -0.04, 0.09, C['rouge'], 0.04, 0.16)


def defense():       # écu nu (la caractéristique), distinct de « Fortifier »
    dessin(); aplat([(-0.32, 0.36), (0.32, 0.36), (0.3, 0.0), (0.16, -0.26), (0, -0.4), (-0.16, -0.26), (-0.3, 0.0)], '#5E7FA8')
    disque(0, 0.04, 0.1, C['acier'], 0.02)


def rechercher():    # fiole de savant
    dessin(); rect(-0.07, 0.1, 0.07, 0.4, C['blanc']); aplat([(-0.07, 0.1), (0.07, 0.1), (0.32, -0.36), (-0.32, -0.36)], C['blanc'])
    aplat([(-0.2, -0.14), (0.2, -0.14), (0.3, -0.34), (-0.3, -0.34)], C['vert'], 0.02); disque(0.06, -0.24, 0.04, C['blanc'], 0.04)


def produire():      # une unité et un plus
    dessin(); pion(-0.1, 0.0, 1.5, C['bleu']); disque(0.24, 0.22, 0.16, C['vert'], 0.03)
    rect(0.21, 0.12, 0.27, 0.32, C['blanc'], 0.06); rect(0.14, 0.19, 0.34, 0.25, C['blanc'], 0.06)


_PAL = {}
ICONES_MENUS = {
    'icone_tour': tour, 'icone_vie': vie, 'icone_force': force, 'icone_portee': portee, 'icone_revenu': revenu, 'icone_niveau': niveau,
    'icone_capitale': capitale, 'icone_village': village, 'icone_territoire': territoire, 'icone_riposte': riposte, 'icone_detruit': detruit,
    'icone_fermer': fermer, 'icone_retour': retour, 'icone_repos': repos, 'icone_monstre': monstre, 'icone_alerte': alerte, 'icone_coche': coche,
    'icone_verrou': verrou, 'icone_exclut': exclut, 'icone_merveille': merveille, 'icone_contact': contact, 'icone_voisins': voisins,
    'icone_carte': carte, 'icone_fer': fer, 'icone_terre': terre, 'icone_souffle': souffle,
    'icone_plaine': _terrain('P'), 'icone_foret': _terrain('F'), 'icone_colline': _terrain('C'), 'icone_montagne': _terrain('M'), 'icone_eau': _terrain('E'),
    'icone_brume': brume, 'icone_ruine': ruine, 'icone_victoire': victoire, 'icone_defaite': defaite, 'icone_nulle': nulle, 'icone_record': record,
    'icone_defi': defi, 'icone_abandon': abandon, 'icone_revoir': revoir, 'icone_nouvelle_partie': nouvelle_partie, 'icone_jouer': jouer,
    'icone_accueil': accueil, 'icone_carnet': carnet, 'icone_exporter': exporter, 'icone_importer': importer, 'icone_copier': copier,
    'icone_coup_suivant': coup_suivant, 'icone_tour_suivant': tour_suivant, 'icone_spectateur': spectateur, 'icone_reglages': reglages,
    'icone_aide': aide, 'icone_astuce': astuce, 'icone_joueurs': joueurs, 'icone_telephone': telephone, 'icone_difficulte': difficulte,
    'icone_bruitages': bruitages, 'icone_musique': musique, 'icone_animations': animations, 'icone_vitesse': vitesse, 'icone_theme': theme,
    'icone_fleche': fleche_simple,
    'icone_annuler': annuler, 'icone_menu': menu, 'icone_renvoyer': renvoyer, 'icone_prendre': prendre, 'icone_defense': defense,
    'icone_rechercher': rechercher, 'icone_produire': produire,
}
NOMS_MENUS = {
    'icone_tour': 'Tour', 'icone_vie': 'Points de vie', 'icone_force': 'Attaque', 'icone_portee': 'Portée', 'icone_revenu': 'Revenu',
    'icone_niveau': 'Niveau de la ville', 'icone_capitale': 'Capitale', 'icone_village': 'Village', 'icone_territoire': 'Territoire agrandi',
    'icone_riposte': 'Riposte', 'icone_detruit': 'Détruit', 'icone_fermer': 'Fermer', 'icone_retour': 'Retour', 'icone_repos': 'A fini son tour',
    'icone_monstre': 'Monstre de nuit', 'icone_alerte': 'Alerte', 'icone_coche': 'Acquis', 'icone_verrou': 'Fermé', 'icone_exclut': 'Ferme l’autre choix',
    'icone_merveille': 'Merveille', 'icone_contact': 'Au contact', 'icone_voisins': 'Cases voisines', 'icone_carte': 'Toute la carte',
    'icone_fer': 'Fer', 'icone_terre': 'Terre', 'icone_souffle': 'Souffle', 'icone_plaine': 'Plaine', 'icone_foret': 'Forêt', 'icone_colline': 'Colline',
    'icone_montagne': 'Montagne', 'icone_eau': 'Eau', 'icone_brume': 'Brume', 'icone_ruine': 'Ruine', 'icone_victoire': 'Victoire',
    'icone_defaite': 'Défaite', 'icone_nulle': 'Partie nulle', 'icone_record': 'Record', 'icone_defi': 'Défi du jour', 'icone_abandon': 'Abandonner',
    'icone_revoir': 'Revoir la partie', 'icone_nouvelle_partie': 'Nouvelle partie', 'icone_jouer': 'Jouer', 'icone_accueil': 'Accueil',
    'icone_carnet': 'Carnet', 'icone_exporter': 'Exporter', 'icone_importer': 'Importer', 'icone_copier': 'Copier', 'icone_coup_suivant': 'Coup suivant',
    'icone_tour_suivant': 'Tour suivant', 'icone_spectateur': 'Spectateur', 'icone_reglages': 'Réglages', 'icone_aide': 'Comment jouer',
    'icone_astuce': 'Astuces', 'icone_joueurs': 'Joueurs', 'icone_telephone': 'Joueurs sur ce téléphone', 'icone_difficulte': 'Difficulté',
    'icone_bruitages': 'Bruitages', 'icone_musique': 'Musique', 'icone_animations': 'Animations', 'icone_vitesse': 'Vitesse', 'icone_theme': 'Thème',
    'icone_fleche': 'Devient', 'icone_annuler': 'Annuler', 'icone_menu': 'Menu', 'icone_renvoyer': 'Renvoyer l’unité', 'icone_prendre': 'Prendre la ville',
    'icone_defense': 'Défense', 'icone_rechercher': 'Rechercher', 'icone_produire': 'Produire une unité',
}
