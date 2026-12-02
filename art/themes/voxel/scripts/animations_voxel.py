# Animations des unités du thème Voxel (D-56, D-57) : chaque type a son geste d'attaque.
# Les unités sont reconstruites en pièces articulées (corps, bras, arme, pattes, bras de la catapulte),
# mêmes voxels que voxel.unite ; chaque image pose les pièces, puis Cycles la rend avec la caméra,
# le soleil et l'ombre du contrat (art/blender/lib.py).
#   python animations_voxel.py [--taille 192] [--seul lancier,archer] [--sortie DOSSIER]
# Sortie (format arrêté avec S7) : une bande par type et par clan, 12 images au plus à 16 images/s,
# WebP qualité 90 ; animations.json donne l'élan image par image, l'image du coup, celle du tir et les projectiles.
# L'aperçu du 2026-12-01 (docs/direction-artistique-2/animations/) venait de la version 0b de ce script (commit 65d8a67).
import argparse
import math
import os
import random
import sys
import tempfile

ICI = os.path.dirname(os.path.abspath(__file__))
RACINE = os.path.abspath(os.path.join(ICI, '..', '..', '..', '..'))
sys.path.insert(0, os.path.join(RACINE, 'art', 'blender'))
sys.path.insert(0, ICI)
import bpy  # noqa: E402
from mathutils import Vector  # noqa: E402
import lib  # noqa: E402
import voxel as V  # noqa: E402

G, T = V.G, V.T
FPS = 16


# ---------- pièces articulées ----------
class Piece:
    """Un pivot (objet vide) et ses voxels, construits autour du pivot ; indices de voxel du repère de l'unité."""

    def __init__(self, nom, pivot, parent=None, origine=(0, 0, 0)):
        self.nom, self.p = nom, Vector(pivot)
        self.gr = V.Grille(G, G, T - self.p.z, -self.p.x, -self.p.y)
        self.e = bpy.data.objects.new(nom, None)
        bpy.context.scene.collection.objects.link(self.e)
        if parent:
            self.e.parent = parent.e
            self.base = self.p - parent.p
        else:
            self.base = self.p + Vector(origine)
        self.e.location = self.base
        self.e.rotation_mode = 'ZYX'   # d'abord tourner sur place (z), puis incliner
        self.rot0 = Vector((0, 0, 0))

    def fin(self):
        ob = V.construire(self.gr, self.nom + '_v')
        if ob:
            ob.parent = self.e
        return self

    def cacher(self, oui):
        """Cache ou montre les voxels de la pièce (l'objet vide ne se rend pas, ses enfants si)."""
        for ob in [self.e] + list(self.e.children_recursive):
            ob.hide_render = oui

    def pose(self, rx=0.0, ry=0.0, rz=0.0, dx=0.0, dy=0.0, dz=0.0):
        """Rotations en degrés (autour du pivot), décalages en unités du monde."""
        self.e.rotation_euler = (math.radians(rx) + self.rot0.x, math.radians(ry) + self.rot0.y, math.radians(rz) + self.rot0.z)
        self.e.location = self.base + Vector((dx, dy, dz))


def gp(i, j, k):
    """Centre du voxel (i, j, k) dans le repère de l'unité."""
    return ((i + 0.5) * G, (j + 0.5) * G, T + (k + 0.5) * G)


def corps_sans_bras(gr, clan, p):
    """voxel.bonhomme, sans les bras (ils sont des pièces à part). Rend le z du dessus de la tête."""
    return V.bonhomme(gr, 0, 0, 0, clan, p, None, bras=False)


def bras(nom, cote, clan, p, parent, k0=0):
    """Bras de 3 voxels, pivot à l'épaule ; cote = -3 (côté gauche, -y) ou 2 (côté droit, +y)."""
    b = Piece(nom, (0.0, (cote + 0.5) * G, T + (k0 + 5) * G), parent)
    b.gr.bloc(-1, cote, k0 + 2, 2, 1, 3, V.cc(p, clan))
    return b.fin()


# ---------- modèles en pièces ----------
def personnage(p, clan, origine, extra=None):
    """Racine (aux pieds), corps et tête, deux bras ; `extra(corps)` ajoute ce qui ne bouge pas avec les bras."""
    u = {}
    u['racine'] = Piece('racine', (0, 0, T), None, origine).fin()
    c = Piece('corps', (0, 0, T), u['racine'])
    h = corps_sans_bras(c.gr, clan, p)
    V.coiffe(c.gr, 0, 0, h, clan, p)
    if extra:
        extra(c)
    u['corps'] = c.fin()
    u['bras_g'] = bras('bras_g', -3, clan, p, c)
    u['bras_d'] = bras('bras_d', 2, clan, p, c)
    return u


def lancier(p, clan, origine):
    u = personnage(p, clan, origine)
    lance = Piece('lance', gp(1, 3, 4), u['corps'])
    lance.gr.colonne(1, 3, 0, 14, p['bois'])
    lance.gr.bloc(1, 3, 14, 1, 1, 3, p['metal'])
    u['arme'] = lance.fin()
    return u


def eclaireur(p, clan, origine):
    u = personnage(p, clan, origine)
    hampe = Piece('hampe', gp(1, 3, 4), u['corps'])
    hampe.gr.colonne(1, 3, 0, 13, p['bois'])
    hampe.gr.bloc(1, 4, 9, 1, 3, 4, V.cc(p, clan))
    u['arme'] = hampe.fin()
    return u


def archer(p, clan, origine):
    u = personnage(p, clan, origine, lambda c: c.gr.bloc(-3, -1, 3, 1, 2, 4, p['bois2']))   # carquois
    # arc tenu par la poignée ; au repos il est de profil (ventre vers +y), en visée il se tourne vers la cible
    arc = Piece('arc', gp(1, 4, 6), u['corps'])
    for z, o in enumerate([0, 1, 1, 2, 2, 2, 2, 1, 1, 0]):
        arc.gr.pose(1, 3 + o, 2 + z, p['bois'])
    u['arme'] = arc.fin()
    u['corde'] = Piece('corde', gp(1, 4, 6), u['corps'])   # reconstruite à chaque image (corde tendue ou non)
    return u


def corde(u, p, tirage):
    """Corde de l'arc, tirée de `tirage` voxels vers l'arrière (au milieu), dans le plan de l'arc."""
    k = u['corde']
    for ob in list(k.e.children):
        bpy.data.objects.remove(ob, do_unlink=True)
    k.gr = V.Grille(G, G, T - k.p.z, -k.p.x, -k.p.y)
    for z in range(10):
        r = 1 - abs(z - 4.5) / 4.5
        k.gr.pose(1, 3 - round(tirage * r), 2 + z, p['metal'])
    k.fin()


def coureur(p, clan, origine):
    d = V.cc(p, clan, True)

    def foulard(c):
        c.gr.bloc(-3, -1, 5, 1, 1, 1, d); c.gr.bloc(-4, -1, 4, 1, 1, 1, d); c.gr.bloc(-5, -1, 4, 1, 1, 1, V.cc(p, clan))
    u = personnage(p, clan, origine, foulard)
    for nom, j, b in (('lame_d', 3, u['bras_d']), ('lame_g', -4, u['bras_g'])):
        lame = Piece(nom, gp(1, j, 3), b)
        lame.gr.bloc(1, j, 3, 1, 1, 4, p['metal'])
        u[nom] = lame.fin()
    return u


def pavois(p, clan, origine):
    u = personnage(p, clan, origine)
    bouclier = Piece('bouclier', gp(2, 0, 1), u['corps'])   # pivot au bas du bouclier
    bouclier.gr.bloc(2, -3, 1, 1, 6, 8, V.cc(p, clan, True))
    bouclier.gr.bloc(3, -1, 4, 1, 2, 2, p['metal'])
    u['arme'] = bouclier.fin()
    return u


ETOILE = '#FFD240'   # l'étoile du bâton de l'Astronome, qui s'allume pour la lunette


def astronome(p, clan, origine):
    u = personnage(p, clan, origine)
    baton = Piece('baton', gp(1, 3, 4), u['corps'])
    baton.gr.colonne(1, 3, 0, 13, p['bois'])
    for (a, b, z) in [(0, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)]:
        baton.gr.pose(1 + a, 3 + b, 14 + z, ETOILE)
    u['arme'] = baton.fin()
    vue = Piece('lunette', gp(0, -4, 1), u['corps'])   # longue-vue tenue dans la main gauche (pivot à la main)
    vue.gr.bloc(0, -4, 1, 1, 1, 4, p['metal'])
    vue.gr.bloc(0, -4, 0, 1, 1, 1, p['or'])
    vue.gr.bloc(0, -4, 5, 1, 1, 1, p['or'])
    u['lunette'] = vue.fin()
    return u


def planeur(p, clan, origine):
    u = personnage(p, clan, origine)
    c, d = V.cc(p, clan), V.cc(p, clan, True)
    aile = Piece('ailes', gp(0, 0, 8), u['corps'])
    aile.gr.colonne(0, 0, 8, 5, p['bois'])
    for b in range(-7, 7):
        o = abs(b + 0.5) // 3
        aile.gr.bloc(-2 + int(o), b, 13 - int(o), 3, 1, 1, c if abs(b + 0.5) < 5 else d)
    u['ailes'] = aile.fin()
    return u


def catapulte(p, clan, origine):
    u = {}
    u['racine'] = Piece('racine', (0, 0, T), None, origine).fin()
    c = Piece('corps', (0, 0, T), u['racine'])
    g = c.gr
    g.bloc(-4, -3, 0, 8, 1, 2, p['bois2']); g.bloc(-4, 2, 0, 8, 1, 2, p['bois2'])
    for (a, b) in [(-4, -4), (3, -4), (-4, 3), (3, 3)]:
        g.bloc(a, b, 0, 1, 1, 1, p['bois'])
    g.bloc(-1, -3, 2, 1, 6, 4, p['bois']); g.bloc(-1, -2, 6, 1, 4, 1, p['bois2'])
    g.bloc(2, -2, 2, 1, 4, 3, V.cc(p, clan))   # bannière du clan
    g.colonne(3, 0, 2, 8, p['bois']); g.bloc(3, 1, 7, 1, 3, 3, V.cc(p, clan))
    u['corps'] = c.fin()
    bras_c = Piece('bras', gp(-1, 0, 2), c)   # axe en haut du chevalet
    for z in range(7):
        bras_c.gr.pose(-2 - z // 2, 0, 3 + z, p['bois'])
    bras_c.gr.bloc(-6, -1, 10, 3, 3, 1, p['bois2'])   # cuillère
    u['bras'] = bras_c.fin()
    pierre = Piece('pierre_au_bras', gp(-5, 0, 11), bras_c)
    pierre.gr.bloc(-6, -1, 11, 2, 2, 2, p['pierre2'])
    u['pierre'] = pierre.fin()
    return u


def cavalier(p, clan, origine):
    u = {}
    u['racine'] = Piece('racine', (0, 0, T), None, origine).fin()
    ch = Piece('cheval', gp(0, 0, 3), u['racine'])
    m, s = p['cheval'], p['cheval2']
    ch.gr.bloc(-4, -1, 3, 9, 3, 3, m)
    ch.gr.bloc(4, -1, 5, 2, 3, 4, m)
    ch.gr.bloc(6, -1, 7, 2, 3, 2, m)
    ch.gr.bloc(4, 0, 9, 1, 1, 1, s)
    ch.gr.bloc(-5, 0, 4, 1, 1, 3, s)
    u['cheval'] = ch.fin()
    for n, (a, b) in enumerate([(-3, -1), (-3, 1), (3, -1), (3, 1)]):
        jambe = Piece(f'jambe{n}', gp(a, b, 2), ch)
        jambe.gr.bloc(a, b, 0, 1, 1, 3, s)
        u[f'jambe{n}'] = jambe.fin()
    cav = Piece('corps', gp(0, 0, 6), ch)
    h = V.bonhomme(cav.gr, 0, 0, 6, clan, p, None, bras=False)
    V.coiffe(cav.gr, 0, 0, h, clan, p)
    u['corps'] = cav.fin()
    u['bras_g'] = bras('bras_g', -3, clan, p, cav, 6)
    u['bras_d'] = bras('bras_d', 2, clan, p, cav, 6)
    lance = Piece('lance', gp(2, 3, 9), cav)
    lance.gr.colonne(2, 3, 4, 12, p['bois'])
    lance.gr.bloc(2, 3, 16, 1, 1, 2, p['metal'])
    u['arme'] = lance.fin()
    return u


def fleche(p):
    f = Piece('fleche', (0, 0.5 * G, T + 0.5 * G))
    f.e.rotation_mode = 'XYZ'   # en vol : d'abord le tangage, puis le cap
    f.gr.bloc(-4, 0, 0, 8, 1, 1, p['bois'])
    f.gr.bloc(4, 0, 0, 1, 1, 1, p['metal'])
    f.gr.bloc(-5, 0, 0, 2, 1, 1, '#F4F6FA')
    f.gr.pose(-5, 0, 1, '#F4F6FA')
    f.gr.pose(-5, 0, -1, '#F4F6FA')
    return f.fin()


def caillou(p):
    f = Piece('caillou', (0, 0, T))
    f.gr.bloc(-1, -1, -1, 2, 2, 2, p['pierre2'])
    f.gr.pose(0, -1, 0, p['pierre'])
    return f.fin()


# ---------- courbes ----------
def lisse(t):
    t = max(0.0, min(1.0, t))
    return t * t * (3 - 2 * t)


def seg(f, a, b):
    """Avancement 0 → 1 entre les images a et b."""
    return lisse((f - a) / (b - a)) if b > a else float(f >= a)


def bosse(f, a, b):
    """0 → 1 → 0 entre a et b."""
    t = (f - a) / (b - a)
    return math.sin(math.pi * t) if 0 <= t <= 1 else 0.0


# ---------- gestes : 12 images au plus, à 16 images par seconde (0,75 s) ----------
# Chaque fonction pose les pièces pour l'image f. L'élan (racine) est relevé image par image dans
# animations.json, puis retiré de la bande : l'application le rejoue vers la vraie cible.
def g_lancier(u, f, ctx):
    """Abaisse la lance en la ramenant, se fend d'un pas et pique, puis se redresse."""
    arme = seg(f, 0, 2) * (1 - seg(f, 7, 11))
    fente = seg(f, 2, 4) * (1 - seg(f, 6, 10))
    recul = bosse(f, 0, 3) * 0.6
    u['racine'].pose(dx=0.15 * fente - 0.04 * recul)
    u['corps'].pose(ry=14 * fente - 6 * recul)
    u['bras_d'].pose(ry=-80 * arme)
    u['bras_g'].pose(ry=-25 * fente)
    u['arme'].pose(ry=90 * arme, dx=-0.2 * arme + 0.18 * fente, dz=0.02 * arme)


def g_eclaireur(u, f, ctx):
    """Coup vif du bout de la hampe, en sautillant."""
    coup = seg(f, 1, 3) * (1 - seg(f, 5, 9))
    saut = bosse(f, 0, 4)
    u['racine'].pose(dx=0.10 * coup, dz=0.05 * saut)
    u['corps'].pose(ry=10 * coup)
    u['bras_d'].pose(ry=-55 * coup)
    u['arme'].pose(ry=65 * coup, dx=0.05 * coup)


def g_archer(u, f, ctx):
    """Tourne l'arc vers la cible, tend la corde, lâche (image 6) ; l'arc tressaute, puis revient de profil."""
    p = ctx['p']
    vise = seg(f, 0, 2) * (1 - seg(f, 8, 11))
    tire = seg(f, 2, 5) if f < 6 else 0.0
    u['corps'].pose(ry=-6 * tire)
    u['bras_d'].pose(ry=-80 * vise)
    u['bras_g'].pose(ry=-70 * tire)
    for k in ('arme', 'corde'):
        u[k].pose(rz=-90 * vise, ry=-12 * vise + 8 * bosse(f, 6, 8))
    corde(u, p, 3 * tire)
    u['corde'].pose(rz=-90 * vise, ry=-12 * vise + 8 * bosse(f, 6, 8))
    fl = ctx.get('fleche')
    if fl and f < 6:   # la flèche encochée recule avec la corde ; en vol, c'est l'application qui la dessine
        bpy.context.view_layer.update()
        fl.cacher(f < 1)
        fl.e.location = u['arme'].e.matrix_world @ Vector((0, -(1 + 3 * tire) * G, 0))
        fl.e.rotation_euler = (0, math.radians(-12 * vise), 0)
        ctx['depart'] = fl.e.location.copy()


def g_catapulte(u, f, ctx):
    """Arme le bras, le lâche d'un coup (la pierre part à l'image 5) ; le chevalet saute et se pose."""
    arme = seg(f, 0, 3)
    lache = seg(f, 3, 5)
    retour = seg(f, 6, 11)
    u['bras'].pose(ry=-22 * arme + 112 * lache - 90 * retour)
    secousse = bosse(f, 4, 8)
    u['racine'].pose(dz=0.03 * secousse, dx=-0.03 * secousse)
    u['corps'].pose(ry=-5 * secousse)
    u['pierre'].cacher(f >= 5)
    if f < 5:
        bpy.context.view_layer.update()
        ctx['depart'] = u['pierre'].e.matrix_world.translation.copy()


def g_cavalier(u, f, ctx):
    """Se cabre, couche la lance, charge au galop jusqu'à la cible (coup à l'image 5), revient au trot."""
    cabre = bosse(f, 0, 3)
    aller = seg(f, 1, 5)
    retour = seg(f, 6, 11)
    course = 1 <= f <= 11
    ph = f * math.pi / 1.6
    u['racine'].pose(dx=0.28 * aller * (1 - retour), dz=(abs(math.sin(ph)) * 1.5 * G if course else 0.0))
    u['cheval'].pose(ry=-16 * cabre + (5 * math.sin(ph) if course else 0) + 6 * bosse(f, 4, 7))
    lance = seg(f, 1, 4) * (1 - seg(f, 7, 10))
    u['arme'].pose(ry=78 * lance, dz=-0.04 * lance)
    u['bras_d'].pose(ry=-60 * lance)
    u['corps'].pose(ry=10 * lance - 8 * cabre)
    amp = 38 * (1 - seg(f, 9, 11)) if course else 0
    for n in range(4):
        devant = n >= 2
        s = math.sin(ph + (0 if devant else math.pi) + (0.6 if n % 2 else 0))
        u[f'jambe{n}'].pose(ry=amp * s + ((-40 * cabre) if devant else 0))


def g_coureur(u, f, ctx):
    """Bondit, frappe des deux lames en croix (image 4), et repart d'un saut en arrière : frappe et repli."""
    aller = seg(f, 0, 4)
    retour = seg(f, 5, 10)
    x = 0.32 * aller * (1 - retour) - 0.06 * bosse(f, 6, 11)
    u['racine'].pose(dx=x, dz=0.10 * bosse(f, 0, 4) + 0.08 * bosse(f, 5, 10))
    leve = seg(f, 0, 3) * (1 - seg(f, 4, 5))
    taille = seg(f, 3, 5) * (1 - seg(f, 7, 10))
    u['corps'].pose(ry=12 * aller * (1 - retour) - 8 * bosse(f, 5, 9))
    u['bras_d'].pose(ry=-120 * leve - 40 * taille, rx=25 * taille)
    u['bras_g'].pose(ry=-120 * leve - 40 * taille, rx=-25 * taille)


def g_pavois(u, f, ctx):
    """Lève le grand bouclier, avance d'un pas et frappe du bouclier (image 5), puis le replante."""
    leve = seg(f, 0, 3) * (1 - seg(f, 4, 5))
    frappe = seg(f, 3, 5) * (1 - seg(f, 7, 11))
    u['racine'].pose(dx=0.16 * frappe, dz=0.02 * bosse(f, 2, 5))
    u['corps'].pose(ry=-6 * leve + 12 * frappe)
    u['arme'].pose(ry=-14 * leve + 22 * frappe, dz=0.06 * leve + 0.03 * frappe, dx=0.03 * frappe)
    u['bras_d'].pose(ry=-50 * max(leve, frappe))
    u['bras_g'].pose(ry=-50 * max(leve, frappe))


def g_astronome(u, f, ctx):
    """Lunette : il porte la longue-vue à l'œil, l'étoile de son bâton s'allume, puis il la baisse."""
    vise = seg(f, 0, 3) * (1 - seg(f, 8, 11))
    u['bras_g'].pose(ry=-100 * vise)
    u['lunette'].pose(ry=90 * vise, dx=0.08 * vise, dz=0.38 * vise)
    u['corps'].pose(ry=-5 * vise)
    u['arme'].pose(ry=-6 * bosse(f, 2, 10))
    m = V._MATS.get(ETOILE)
    if m:
        m.node_tree.nodes['Principled BSDF'].inputs['Emission Strength'].default_value = 0.2 + 12.0 * bosse(f, 2, 11)


def g_planeur(u, f, ctx):
    """S'élève sur ses ailes, pique sur la cible (image 6) et remonte en arrière."""
    monte = bosse(f, 0, 4)
    pique = seg(f, 3, 6) * (1 - seg(f, 7, 11))
    u['racine'].pose(dx=0.30 * pique, dz=0.14 * monte + 0.04 * bosse(f, 7, 11))
    u['corps'].pose(ry=-8 * monte + 22 * pique)
    u['ailes'].pose(ry=-6 * monte + 6 * pique, dz=0.02 * monte)
    u['bras_d'].pose(ry=-150 * max(monte, pique * 0.7))
    u['bras_g'].pose(ry=-150 * max(monte, pique * 0.7))


# type → (modèle, geste, nombre d'images, image du coup, image du tir, projectile, portée)
GESTES = {
    'eclaireur': (eclaireur, g_eclaireur, 10, 3, None, None, 1),
    'lancier': (lancier, g_lancier, 12, 4, None, None, 1),
    'archer': (archer, g_archer, 12, None, 6, 'fleche', 2),
    'cavalier': (cavalier, g_cavalier, 12, 5, None, None, 1),
    'catapulte': (catapulte, g_catapulte, 12, None, 5, 'pierre', 3),
    'coureur': (coureur, g_coureur, 12, 4, None, None, 1),
    'pavois': (pavois, g_pavois, 12, 5, None, None, 1),
    'astronome': (astronome, g_astronome, 12, None, None, None, 0),
    'planeur': (planeur, g_planeur, 12, 6, None, None, 1),
}
PROJECTILE = {'fleche': {'images_de_vol': 5, 'cloche': 0.12, 'hauteur_depart': 0.45, 'hauteur_arrivee': 0.40},
              'pierre': {'images_de_vol': 6, 'cloche': 0.33, 'hauteur_depart': 0.90, 'hauteur_arrivee': 0.30}}
UNITES = ['eclaireur', 'lancier', 'archer', 'cavalier', 'catapulte']
PROPRES = {'crocs': 'coureur', 'mur': 'pavois', 'veil': 'astronome', 'vents': 'planeur'}


def cible_recoit(u, f, coup):
    """Coup reçu (aperçu seulement : dans le jeu, l'application le fait avec le sprite fixe)."""
    t = f - coup
    if t < 0:
        u['racine'].pose(); u['corps'].pose()
        return
    k = math.exp(-t / 2.0)
    u['racine'].pose(dx=0.07 * k)
    u['corps'].pose(ry=16 * k * math.cos(t * 1.6))


# ---------- rendu ----------
def preparer(taille, echant, p):
    sc = lib.nouvelle_scene()
    V._MATS.clear()
    V.EMET.clear()
    V.EMET.update({p['oeil']: 2.5, '#FFE58A': 3.0, ETOILE: 0.2})
    cam = lib.regler(sc, taille, 'facettes', echant)
    return sc, cam


def nettoyer(im):
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            if px[x, y][3] < 10:
                px[x, y] = (0, 0, 0, 0)
    return im


def enregistrer(im, chemin):
    """Format arrêté avec S7 (D-56) : WebP avec perte, qualité 90, transparence sans perte."""
    im.save(chemin, 'WEBP', quality=90, alpha_quality=100, method=6, exif=b'')


def bande(typ, clan, taille, echant, dossier):
    """Bande du jeu : l'unité seule sur sa case (taille × 1,25 taille, ancre du contrat), ombre comprise, élan retiré."""
    from PIL import Image
    p = V.JOUR
    sc, cam = preparer(taille, echant, p)
    lib.viser(cam, (0, 0, T))
    lib.capteur_ombre(T)
    modele, geste, n, coup, tir, proj, portee = GESTES[typ]
    u = modele(p, clan, (0, 0, 0))
    ctx = {'p': p}
    if proj == 'fleche':
        ctx['fleche'] = fleche(p)
    H = round(taille * lib.RATIO)
    im_b = Image.new('RGBA', (taille * n, H))
    elan = []
    tmp = tempfile.mkdtemp()
    for f in range(n):
        geste(u, f, ctx)
        r = u['racine'].e.location - u['racine'].base
        elan.append([round(r.x, 3), round(r.z, 3)])
        u['racine'].e.location = u['racine'].base
        png = os.path.join(tmp, f'{f:02d}.png')
        lib.rendre(png)
        im_b.paste(nettoyer(Image.open(png).convert('RGBA')), (f * taille, 0))
    nom = ('lunette' if typ == 'astronome' else 'attaque') + f'_{clan}_{typ}'
    enregistrer(im_b, os.path.join(dossier, nom + '.webp'))
    print('bande', nom, n, os.path.getsize(os.path.join(dossier, nom + '.webp')), flush=True)
    return nom, elan


def projectiles(taille, echant, dossier):
    """Flèche (pointe vers la droite de l'écran, l'application la tourne) et pierre, cadrées serré autour de leur centre."""
    from PIL import Image
    p = V.JOUR
    faits = {}
    for nom in ('fleche', 'pierre'):
        sc, cam = preparer(taille, echant, p)
        lib.viser(cam, (0, 0, T))
        ob = fleche(p) if nom == 'fleche' else caillou(p)
        if nom == 'fleche':
            ob.e.rotation_euler = (0, 0, math.radians(45))   # (+x, +y) se voit vers la droite de l'écran
        png = os.path.join(tempfile.mkdtemp(), nom + '.png')
        lib.rendre(png)
        im = nettoyer(Image.open(png).convert('RGBA'))
        c = round(taille * 0.25)   # cadre carré de ¼ de case, centré sur le point d'ancrage
        ax, ay = taille / 2, round(taille * lib.RATIO) * lib.ANCRE_Y
        im = im.crop((round(ax - c / 2), round(ay - c / 2), round(ax + c / 2), round(ay + c / 2)))
        enregistrer(im, os.path.join(dossier, f'projectile_{nom}.webp'))
        faits[nom] = {'fichier': f'projectile_{nom}.webp', 'taille': [c, c], 'centre_px': [c / 2, c / 2]}
    return faits


def tout(taille, echant, dossier, seul=''):
    import json
    os.makedirs(dossier, exist_ok=True)
    js = {'theme': 'voxel', 'source': 'scripts/animations_voxel.py (D-56, format arrêté avec S7)', 'format': 'webp avec perte, qualité 90, alpha sans perte',
          'taille_image': [taille, round(taille * lib.RATIO)], 'ancre_px': [taille / 2, round(taille * lib.RATIO) * lib.ANCRE_Y],
          'images_par_seconde': FPS, 'regarde': 'droite et bas de l\'écran (+x) ; retourner l\'image pour une cible à gauche',
          'nuit': 'pas de bande de nuit : poser la teinte du voile de nuit',
          'elan': 'elan_cases[i] = [avance vers la cible, hauteur], en cases ; à l\'écran, l\'avance suit la direction de la cible '
                  '(un pas d\'une case vers la droite et le bas = taille / 2 px en x et taille / 4 px en y), la hauteur monte de h × taille × 0,612 px',
          'coup': 'image_du_coup : lancer effet_impact et le coup reçu de la cible ; image_du_tir : le projectile part '
                  '(sprite projectile_*, pointe de la flèche vers la droite de l\'écran, à tourner selon sa course), '
                  'il vole images_de_vol images en cloche (sommet = cloche × distance, en cases)',
          'animations': {}}
    chemin = os.path.join(dossier, 'animations.json')
    if seul and os.path.exists(chemin):
        js['animations'] = json.load(open(chemin, encoding='utf-8')).get('animations', {})
    for k in V.CLANS:
        for typ in UNITES + [PROPRES[k]]:
            if seul and typ not in seul.split(','):
                continue
            nom, elan = bande(typ, k, taille, echant, dossier)
            _, _, n, coup, tir, proj, portee = GESTES[typ]
            a = {'fichier': nom + '.webp', 'images': n, 'portee': portee,
                 'elan_cases': elan}
            if coup is not None:
                a['image_du_coup'] = coup
            if tir is not None:
                a['image_du_tir'] = tir
                a['projectile'] = proj
                a['image_du_coup'] = tir + PROJECTILE[proj]['images_de_vol']
            js['animations'][nom] = a
    if not seul:
        js['projectiles'] = projectiles(taille, echant, dossier)
        for k, v in PROJECTILE.items():
            js['projectiles'][k].update(v)
    elif os.path.exists(chemin):
        js['projectiles'] = json.load(open(chemin, encoding='utf-8')).get('projectiles', {})
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(js, f, ensure_ascii=False, indent=1)


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--taille', type=int, default=192)
    ap.add_argument('--echantillons', type=int, default=32)
    ap.add_argument('--seul', default='', help='types à refaire (les autres restent)')
    ap.add_argument('--sortie', default='')
    o = ap.parse_args(argv)
    tout(o.taille, o.echantillons, o.sortie or os.path.join(ICI, '..', 'animations', str(o.taille)), o.seul)


if __name__ == '__main__':
    main()
