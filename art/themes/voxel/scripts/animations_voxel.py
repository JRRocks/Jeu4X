# Animations des unités du thème Voxel (D-56) : chaque type a une attaque qui lui ressemble.
# Les unités sont reconstruites en pièces articulées (corps, bras, arme, pattes, bras de la catapulte),
# mêmes voxels que voxel.unite ; chaque image pose les pièces, puis Cycles la rend avec la caméra,
# le soleil et l'ombre du contrat (art/blender/lib.py).
#   python animations_voxel.py --apercu lancier,archer,catapulte,cavalier [--tuile 384] [--sortie DOSSIER]
# L'aperçu montre l'attaquant (Crocs-Rouges) et sa cible (Veilleurs d'Astres) sur une rangée de cases,
# à la distance de leur portée ; l'effet d'impact du jeu (art/effets/192/effet_impact.png) est posé dessus.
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
def lancier(p, clan, origine):
    u = {}
    u['racine'] = Piece('racine', (0, 0, T), None, origine).fin()
    c = Piece('corps', (0, 0, T), u['racine'])
    h = corps_sans_bras(c.gr, clan, p)
    V.coiffe(c.gr, 0, 0, h, clan, p)
    u['corps'] = c.fin()
    u['bras_g'] = bras('bras_g', -3, clan, p, c)
    u['bras_d'] = bras('bras_d', 2, clan, p, c)
    lance = Piece('lance', gp(1, 3, 4), c)
    lance.gr.colonne(1, 3, 0, 14, p['bois'])
    lance.gr.bloc(1, 3, 14, 1, 1, 3, p['metal'])
    u['arme'] = lance.fin()
    return u


def archer(p, clan, origine):
    u = {}
    u['racine'] = Piece('racine', (0, 0, T), None, origine).fin()
    c = Piece('corps', (0, 0, T), u['racine'])
    h = corps_sans_bras(c.gr, clan, p)
    V.coiffe(c.gr, 0, 0, h, clan, p)
    c.gr.bloc(-3, -1, 3, 1, 2, 4, p['bois2'])   # carquois
    u['corps'] = c.fin()
    u['bras_g'] = bras('bras_g', -3, clan, p, c)
    u['bras_d'] = bras('bras_d', 2, clan, p, c)
    # arc tenu par la poignée ; au repos il est de profil (ventre vers +y), en visée il se tourne vers la cible
    arc = Piece('arc', gp(1, 4, 6), c)
    for z, o in enumerate([0, 1, 1, 2, 2, 2, 2, 1, 1, 0]):
        arc.gr.pose(1, 3 + o, 2 + z, p['bois'])
    u['arme'] = arc.fin()
    u['corde'] = Piece('corde', gp(1, 4, 6), c)   # reconstruite à chaque image (corde tendue ou non)
    u['corde'].p_arc = arc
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


def fleche(p, nom='fleche'):
    f = Piece(nom, (0, 0.5 * G, T + 0.5 * G))
    f.e.rotation_mode = 'XYZ'   # en vol : d'abord le tangage, puis le cap
    f.gr.bloc(-4, 0, 0, 8, 1, 1, p['bois'])
    f.gr.bloc(4, 0, 0, 1, 1, 1, p['metal'])
    f.gr.bloc(-5, 0, 0, 2, 1, 1, '#F4F6FA')
    f.gr.pose(-5, 0, 1, '#F4F6FA')
    f.gr.pose(-5, 0, -1, '#F4F6FA')
    return f.fin()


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


def caillou(p):
    f = Piece('caillou', (0, 0, T))
    f.gr.bloc(-1, -1, -1, 2, 2, 2, p['pierre2'])
    f.gr.pose(0, -1, 0, p['pierre'])
    return f.fin()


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


MODELES = {'lancier': lancier, 'archer': archer, 'catapulte': catapulte, 'cavalier': cavalier}
PORTEE = {'lancier': 1, 'archer': 2, 'catapulte': 3, 'cavalier': 1}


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


# ---------- attaques : chaque fonction pose les pièces pour l'image f ; rend l'image où le coup porte ----------
def anim_lancier(u, f, ctx):
    """Le Lancier abaisse sa lance, se fend d'un pas et pique droit devant, puis se redresse."""
    arme = seg(f, 0, 3) * (1 - seg(f, 8, 12))
    fente = seg(f, 3, 5) * (1 - seg(f, 7, 11))
    recul = bosse(f, 0, 4) * 0.6
    u['racine'].pose(dx=0.15 * fente - 0.04 * recul)
    u['corps'].pose(ry=14 * fente - 6 * recul)
    u['bras_d'].pose(ry=-80 * arme)
    u['bras_g'].pose(ry=-25 * fente)
    u['arme'].pose(ry=90 * arme, dx=-0.2 * arme + 0.18 * fente, dz=0.02 * arme)
    return 5, 12


def anim_archer(u, f, ctx):
    """L'Archer tourne son arc vers la cible, tend la corde, lâche : la flèche vole jusqu'à la cible."""
    p, d = ctx['p'], ctx['d']
    vise = seg(f, 0, 3) * (1 - seg(f, 12, 15))
    tire = seg(f, 2, 6) if f < 7 else 0.0
    u['corps'].pose(ry=-6 * tire, rz=0)
    u['bras_d'].pose(ry=-80 * vise)
    u['bras_g'].pose(ry=-70 * tire)
    for k in ('arme', 'corde'):
        u[k].pose(rz=-90 * vise, ry=-12 * vise + (6 * bosse(f, 7, 9)))
    corde(u, p, 3 * tire)
    u['corde'].pose(rz=-90 * vise, ry=-12 * vise)
    # la flèche : encochée pendant la tension, puis en vol (images 7 à 12)
    fl = ctx['fleche']
    bpy.context.view_layer.update()
    depart = u['arme'].e.matrix_world @ Vector((0, -(1 + 3 * tire) * G, 0))
    arrivee = Vector((d - 0.06, 0.0, T + 7 * G))
    if f < 7:
        fl.cacher(f < 2)
        fl.e.location = depart
        fl.e.rotation_euler = (0, math.radians(-12 * vise), 0)
    else:
        t = (f - 7) / 5
        fl.cacher(t > 1)
        t = min(t, 1)
        a, b = ctx.setdefault('depart', depart.copy()), arrivee
        haut = 0.12 * d
        pos = a.lerp(b, t) + Vector((0, 0, haut * 4 * t * (1 - t)))
        vz = (b.z - a.z) + haut * 4 * (1 - 2 * t)
        vx = (b - a).length
        fl.e.location = pos
        fl.e.rotation_euler = (0, -math.atan2(vz, vx), math.atan2(b.y - a.y, b.x - a.x))
    return 12, 16


def anim_catapulte(u, f, ctx):
    """La Catapulte arme son bras, le lâche d'un coup : la pierre part en cloche et retombe sur la cible."""
    d = ctx['d']
    arme = seg(f, 0, 4)
    lache = seg(f, 5, 7)
    retour = seg(f, 10, 18)
    ang = -22 * arme + 112 * lache - 90 * retour
    u['bras'].pose(ry=ang)
    secousse = bosse(f, 6, 10)
    u['racine'].pose(dz=0.03 * secousse, dx=-0.03 * secousse)
    u['corps'].pose(ry=-5 * secousse)
    u['pierre'].cacher(f >= 7)
    pi = ctx['caillou']
    if f < 7:
        pi.cacher(True)
        bpy.context.view_layer.update()
        ctx['depart'] = u['pierre'].e.matrix_world.translation.copy()
    else:
        t = (f - 7) / 9
        pi.cacher(t > 1)
        t = min(t, 1)
        a, b = ctx['depart'], Vector((d, 0.0, T + 5 * G))
        pos = a.lerp(b, t) + Vector((0, 0, 0.55 * d * 4 * t * (1 - t) * 0.6))
        pi.e.location = pos
        pi.e.rotation_euler = (0, math.radians(40 * f), math.radians(25 * f))
    return 16, 20


def anim_cavalier(u, f, ctx):
    """Le Cavalier se cabre, couche sa lance et charge au galop jusqu'à la cible, puis revient au trot."""
    cabre = bosse(f, 0, 4)
    aller = seg(f, 3, 8)
    retour = seg(f, 10, 17)
    x = 0.28 * aller * (1 - retour)
    course = (f >= 3) and (f <= 17)
    ph = f * math.pi / 2.2
    u['racine'].pose(dx=x, dz=(abs(math.sin(ph)) * 1.5 * G if course else 0.0))
    u['cheval'].pose(ry=-16 * cabre + (5 * math.sin(ph) if course else 0) + 6 * bosse(f, 7, 10))
    lance = seg(f, 2, 6) * (1 - seg(f, 11, 15))
    u['arme'].pose(ry=78 * lance, dz=-0.04 * lance)
    u['bras_d'].pose(ry=-60 * lance)
    u['corps'].pose(ry=10 * lance - 8 * cabre)
    amp = 38 if course else 0
    for n in range(4):
        devant = n >= 2
        s = math.sin(ph + (0 if devant else math.pi) + (0.6 if n % 2 else 0))
        extra = (-40 * cabre) if devant else 0
        u[f'jambe{n}'].pose(ry=amp * s + extra)
    return 8, 18


ANIMS = {'lancier': anim_lancier, 'archer': anim_archer, 'catapulte': anim_catapulte, 'cavalier': anim_cavalier}


def cible_recoit(u, f, coup):
    """Coup reçu : la cible est repoussée, vacille et revient."""
    t = f - coup
    if t < 0:
        u['racine'].pose(); u['corps'].pose()
        return
    k = math.exp(-t / 2.5)
    u['racine'].pose(dx=0.07 * k)
    u['corps'].pose(ry=16 * k * math.cos(t * 1.4))


# ---------- scène de l'aperçu ----------
def scene_apercu(typ, tuile, echant, p):
    d = PORTEE[typ]
    sc = lib.nouvelle_scene()
    V._MATS.clear()
    V.EMET.clear()
    V.EMET.update({p['oeil']: 2.5, '#FFE58A': 3.0})
    W = round(tuile + d * tuile / 2)
    marge = round(0.3 * tuile) if typ == 'catapulte' else 0   # place pour la cloche de la pierre
    H = round(1.25 * tuile + d * tuile / 4) + marge
    cam = lib.regler(sc, W, 'facettes', echant)
    sc.render.resolution_x, sc.render.resolution_y = W, H
    cam.data.ortho_scale = math.sqrt(2) * W / tuile
    lib.viser(cam, (d / 2, 0, T))
    cam.location += Vector(cam['haut']) * (marge / 2 * math.sqrt(2) / tuile)
    rnd = random.Random(5)
    for x in range(d + 1):
        avant = set(bpy.data.objects)
        V.terrain(p, 'P', rnd)
        for ob in set(bpy.data.objects) - avant:
            ob.location.x += x
    att = MODELES[typ](p, 'crocs', (0, 0, 0))
    cib = lancier(p, 'veil', (d, 0, 0))
    ctx = {'p': p, 'd': d}
    if typ == 'archer':
        ctx['fleche'] = fleche(p)
    if typ == 'catapulte':
        ctx['caillou'] = caillou(p)
    return sc, att, cib, ctx, (W, H)


def ciel(W, H, p):
    from PIL import Image
    haut, bas = (0x8F, 0xD0, 0xFF), (0xD8, 0xF0, 0xFF)
    im = Image.new('RGBA', (W, H))
    px = im.load()
    for y in range(H):
        t = y / max(1, H - 1)
        c = tuple(round(haut[i] + (bas[i] - haut[i]) * t) for i in range(3)) + (255,)
        for x in range(W):
            px[x, y] = c
    return im


def apercu(typ, tuile, echant, sortie):
    from PIL import Image
    p = V.JOUR
    sc, att, cib, ctx, (W, H) = scene_apercu(typ, tuile, echant, p)
    coup, n = ANIMS[typ](att, 0, ctx)
    tmp = tempfile.mkdtemp()
    images = []
    for f in range(n):
        ANIMS[typ](att, f, ctx)
        cible_recoit(cib, f, coup)
        png = os.path.join(tmp, f'{f:02d}.png')
        lib.rendre(png)
        images.append(Image.open(png).convert('RGBA'))
        print('image', typ, f, flush=True)
    # effet d'impact du jeu sur la case de la cible (même ancre que les sprites)
    fx = Image.open(os.path.join(RACINE, 'art', 'effets', '192', 'effet_impact.png')).convert('RGBA')
    ech = tuile / 192
    d = ctx['d']
    ox, oy = round(d * tuile / 2), round(d * tuile / 4) + (round(0.3 * tuile) if typ == 'catapulte' else 0)
    for k in range(8):
        f = coup + k
        if f >= n:
            break
        cadre = fx.crop((k * 192, 0, (k + 1) * 192, 240)).resize((tuile, round(tuile * 1.25)), Image.LANCZOS)
        images[f].alpha_composite(cadre, (ox, oy))
    os.makedirs(sortie, exist_ok=True)
    base = ciel(W, H, p)
    cadres = []
    for im in images:
        b = base.copy()
        b.alpha_composite(im)
        cadres.append(b.convert('RGB'))
    durees = [round(1000 / FPS)] * len(cadres)
    durees[-1] = 600
    chemin = os.path.join(sortie, f'attaque_{typ}_{tuile}.gif')
    cadres[0].save(chemin, save_all=True, append_images=cadres[1:], duration=durees, loop=0, optimize=True, disposal=1)
    # bande d'images transparentes, pour mesurer le poids (WebP sans perte ; 16 383 px de large au plus)
    if W * len(images) > 16383:
        print('ok', chemin, flush=True)
        return
    bande = Image.new('RGBA', (W * len(images), H))
    for i, im in enumerate(images):
        bande.paste(im, (i * W, 0))
    bande.save(os.path.join(sortie, f'bande_{typ}_{tuile}.webp'), 'WEBP', lossless=True, quality=100, method=6, exif=b'')
    print('ok', chemin, flush=True)


def bande(typ, clan, taille, echant, sortie):
    """Bande du jeu : l'unité seule sur sa case (192 × 240, ancre du contrat), une image par pose, ombre comprise.
    L'élan vers la cible et les projectiles sont laissés à l'application (format.md)."""
    from PIL import Image
    p = V.JOUR
    sc = lib.nouvelle_scene()
    V._MATS.clear()
    V.EMET.clear()
    cam = lib.regler(sc, taille, 'facettes', echant)
    lib.viser(cam, (0, 0, T))
    lib.capteur_ombre(T)
    u = MODELES[typ](p, clan, (0, 0, 0))
    ctx = {'p': p, 'd': PORTEE[typ]}
    if typ == 'archer':
        ctx['fleche'] = fleche(p)
    if typ == 'catapulte':
        ctx['caillou'] = caillou(p)
    coup, n = ANIMS[typ](u, 0, ctx)
    tmp = tempfile.mkdtemp()
    H = round(taille * lib.RATIO)
    im_b = Image.new('RGBA', (taille * n, H))
    for f in range(n):
        ANIMS[typ](u, f, ctx)
        u['racine'].pose()   # pas d'élan dans la bande
        for k in ('fleche', 'caillou'):
            if k in ctx:
                ctx[k].cacher(True)
        png = os.path.join(tmp, f'{f:02d}.png')
        lib.rendre(png)
        im = Image.open(png).convert('RGBA')
        px = im.load()
        for y in range(im.height):
            for x in range(im.width):
                if px[x, y][3] < 10:
                    px[x, y] = (0, 0, 0, 0)
        im_b.paste(im, (f * taille, 0))
    os.makedirs(sortie, exist_ok=True)
    c = os.path.join(sortie, f'bande_{clan}_{typ}_{taille}.webp')
    im_b.save(c, 'WEBP', lossless=True, quality=100, method=6, exif=b'')
    im_b.save(c.replace('.webp', '_q90.webp'), 'WEBP', quality=90, alpha_quality=100, method=6, exif=b'')
    print('bande', typ, n, os.path.getsize(c), os.path.getsize(c.replace('.webp', '_q90.webp')), flush=True)


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--apercu', default='lancier,archer,catapulte,cavalier')
    ap.add_argument('--tuile', type=int, default=192)
    ap.add_argument('--echantillons', type=int, default=24)
    ap.add_argument('--sortie', default='')
    ap.add_argument('--bande', default='', help='types à rendre en bande du jeu, au lieu de l\'aperçu')
    o = ap.parse_args(argv)
    if o.bande:
        for typ in o.bande.split(','):
            bande(typ, 'crocs', o.tuile, o.echantillons, o.sortie or os.path.join(ICI, '..', 'animations', str(o.tuile)))
        return
    sortie = o.sortie or os.path.join(RACINE, 'docs', 'direction-artistique-2', 'animations')
    for typ in o.apercu.split(','):
        apercu(typ, o.tuile, o.echantillons, sortie)


main()
