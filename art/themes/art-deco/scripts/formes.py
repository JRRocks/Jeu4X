# Modèles communs aux thèmes « lisses » de S6.2 (Art déco, Faïence) : mêmes pièces que le jeu,
# formes simples, et des crochets pour que chaque thème donne sa matière et ses variantes de forme.
# Repère du contrat (art/README.md) : case de 1 × 1, dessus à z = T, caméra vue depuis (+x, -y) :
# la face -y paraît à gauche (éclairée), la face +x à droite ; « devant » = (+x, -y).
import math
import random

import bpy
import bmesh
from mathutils import Matrix, Vector


class Style:
    """Un thème : palette (jour ou nuit), matière, épaisseur de case et variantes de forme."""
    T = 0.22
    nom = 'style'

    def __init__(self, p, nuit):
        self.p, self.nuit = p, nuit
        self._mats = {}
        self.emet = {}

    # --- à redéfinir par le thème ---
    def matiere(self, col, genre):
        raise NotImplementedError

    def case(self, t, rnd):            # dalle du terrain
        raise NotImplementedError

    def arbre(self, x, y, s, rnd):
        raise NotImplementedError

    def montagne(self, rnd):
        raise NotImplementedError

    def colline(self, rnd):
        raise NotImplementedError

    def nuage(self, rnd):
        raise NotImplementedError

    def eau(self, rnd):
        pass

    def plaine(self, rnd):
        pass

    def decor_ville(self, k, n):
        pass

    # --- outils ---
    def m(self, col, genre='base'):
        k = (col, genre)
        if k not in self._mats or self._mats[k].name not in bpy.data.materials:
            self._mats[k] = self.matiere(col, genre)
        return self._mats[k]


S = None   # style courant, posé par le script de rendu


# ---------- primitives ----------
def objet(bm, col, genre='base', nom='o', lisse=False):
    me = bpy.data.meshes.new(nom)
    bm.to_mesh(me)
    bm.free()
    for p in me.polygons:
        p.use_smooth = lisse
    ob = bpy.data.objects.new(nom, me)
    bpy.context.scene.collection.objects.link(ob)
    ob.data.materials.append(S.m(col, genre))
    return ob


def biseau(ob, l=0.006, seg=2):
    b = ob.modifiers.new('b', 'BEVEL')
    b.width = l
    b.segments = seg
    b.limit_method = 'ANGLE'
    for p in ob.data.polygons:
        p.use_smooth = True
    return ob


def boite(x, y, z, sx, sy, sz, col, genre='base', rotz=0.0):
    bm = bmesh.new()
    bmesh.ops.create_cube(bm, size=1.0)
    bmesh.ops.scale(bm, vec=(sx, sy, sz), verts=bm.verts)
    if rotz:
        bmesh.ops.rotate(bm, verts=bm.verts, cent=(0, 0, 0), matrix=Matrix.Rotation(rotz, 3, 'Z'))
    bmesh.ops.translate(bm, vec=(x, y, z + sz / 2), verts=bm.verts)
    return objet(bm, col, genre, 'boite')


def cyl(x, y, z, h, r0, r1, col, seg=12, genre='base', rot=0.0, lisse=True):
    bm = bmesh.new()
    bmesh.ops.create_cone(bm, cap_ends=True, cap_tris=False, segments=seg, radius1=r0, radius2=max(r1, 1e-4), depth=h)
    if rot:
        bmesh.ops.rotate(bm, verts=bm.verts, cent=(0, 0, 0), matrix=Matrix.Rotation(rot, 3, 'Z'))
    bmesh.ops.translate(bm, vec=(x, y, z + h / 2), verts=bm.verts)
    return objet(bm, col, genre, 'cyl', lisse)


def boule(x, y, z, rx, ry, rz, col, genre='base', seg=20):
    bm = bmesh.new()
    bmesh.ops.create_uvsphere(bm, u_segments=seg, v_segments=max(seg // 2, 6), radius=1.0)
    bmesh.ops.scale(bm, vec=(rx, ry, rz), verts=bm.verts)
    bmesh.ops.translate(bm, vec=(x, y, z), verts=bm.verts)
    return objet(bm, col, genre, 'boule', True)


def tige(a, b, r, col, genre='base', seg=8):
    a, b = Vector(a), Vector(b)
    d = b - a
    bm = bmesh.new()
    bmesh.ops.create_cone(bm, cap_ends=True, segments=seg, radius1=r, radius2=r, depth=d.length)
    q = Vector((0, 0, 1)).rotation_difference(d.normalized())
    bmesh.ops.rotate(bm, verts=bm.verts, cent=(0, 0, 0), matrix=q.to_matrix())
    bmesh.ops.translate(bm, vec=(a + b) / 2, verts=bm.verts)
    return objet(bm, col, genre, 'tige', True)


def toit(x, y, z, sx, sy, h, col, axe='x', genre='base'):
    """Toit à deux pans ; faîte selon x (axe='x') ou selon y."""
    bm = bmesh.new()
    a, b = sx / 2, sy / 2
    if axe == 'x':
        P = [(-a, -b, 0), (a, -b, 0), (a, b, 0), (-a, b, 0), (-a, 0, h), (a, 0, h)]
        F = [(0, 1, 5, 4), (2, 3, 4, 5), (0, 4, 3), (1, 2, 5), (0, 3, 2, 1)]
    else:
        P = [(-a, -b, 0), (a, -b, 0), (a, b, 0), (-a, b, 0), (0, -b, h), (0, b, h)]
        F = [(0, 4, 5, 3), (1, 2, 5, 4), (0, 1, 4), (3, 5, 2), (0, 3, 2, 1)]
    v = [bm.verts.new((x + p[0], y + p[1], z + p[2])) for p in P]
    for f in F:
        bm.faces.new([v[i] for i in f])
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    return objet(bm, col, genre, 'toit')


def anneau_plat(r_ext, r_int, h, col, z, genre='base', seg=40):
    bm = bmesh.new()
    ext = [bm.verts.new((math.cos(a) * r_ext, math.sin(a) * r_ext, z)) for a in [i * 2 * math.pi / seg for i in range(seg)]]
    inn = [bm.verts.new((math.cos(a) * r_int, math.sin(a) * r_int, z)) for a in [i * 2 * math.pi / seg for i in range(seg)]]
    for i in range(seg):
        j = (i + 1) % seg
        bm.faces.new([ext[i], ext[j], inn[j], inn[i]])
    r = bmesh.ops.extrude_face_region(bm, geom=bm.faces[:])
    bmesh.ops.translate(bm, vec=(0, 0, h), verts=[e for e in r['geom'] if isinstance(e, bmesh.types.BMVert)])
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    return objet(bm, col, genre, 'anneau')


def lumiere_point(x, y, z, force, col=(1.0, 0.72, 0.4)):
    L = bpy.data.lights.new('l', 'POINT')
    L.energy = force
    L.color = col
    L.shadow_soft_size = 0.05
    o = bpy.data.objects.new('l', L)
    o.location = (x, y, z)
    bpy.context.scene.collection.objects.link(o)


# ---------- couleurs ----------
def mix(a, b, t):
    A = [int(a.lstrip('#')[i:i + 2], 16) for i in (0, 2, 4)]
    B = [int(b.lstrip('#')[i:i + 2], 16) for i in (0, 2, 4)]
    return '#' + ''.join('%02X' % round(x + (y - x) * t) for x, y in zip(A, B))


def cc(k, sombre=False):
    """Couleur du clan ; la clé « murc » évite la confusion avec la couleur des murs."""
    k = {'mur': 'murc'}.get(k, k)
    return S.p[k + ('2' if sombre else '')]


CLANS = ['crocs', 'mur', 'veil', 'vents']


# ---------- terrains ----------
def terrain(t, rnd):
    S.case(t, rnd)
    T = S.T
    if t == 'F':
        for (x, y, s) in [(-0.22, -0.2, 1.0), (0.2, -0.22, 0.9), (0.0, 0.05, 1.15), (-0.24, 0.22, 0.95), (0.22, 0.2, 1.05)]:
            S.arbre(x, y, s, rnd)
    elif t == 'C':
        S.colline(rnd)
    elif t == 'M':
        S.montagne(rnd)
    elif t == 'E':
        S.eau(rnd)
    elif t == 'P':
        S.plaine(rnd)


def nuage(rnd):
    S.case('N', rnd)
    S.nuage(rnd)


# ---------- unités ----------
def coiffe(x, y, z, k):
    """La coiffe dit le clan par la forme : cornes, créneaux, pointe étoilée, plume."""
    p, c, d, o = S.p, cc(k), cc(k, True), S.p['or']
    if k == 'crocs':
        cyl(x, y, z - 0.01, 0.05, 0.085, 0.07, d)
        for s in (-1, 1):
            tige((x, y + s * 0.07, z + 0.03), (x - 0.01, y + s * 0.12, z + 0.1), 0.016, p['corne'])
            tige((x - 0.01, y + s * 0.12, z + 0.1), (x - 0.04, y + s * 0.11, z + 0.15), 0.012, p['corne'])
    elif k == 'mur':
        boite(x, y, z - 0.02, 0.17, 0.17, 0.07, d)
        for (a, b) in [(-0.06, -0.06), (0.06, -0.06), (-0.06, 0.06), (0.06, 0.06)]:
            boite(x + a, y + b, z + 0.05, 0.045, 0.045, 0.04, d)
    elif k == 'veil':
        cyl(x, y, z - 0.01, 0.02, 0.13, 0.13, d, 20)
        cyl(x, y, z + 0.01, 0.22, 0.08, 0.0, d, 16)
        boule(x, y, z + 0.25, 0.03, 0.03, 0.03, o, 'or')
    else:
        cyl(x, y, z - 0.01, 0.04, 0.09, 0.08, d, 16)
        tige((x - 0.03, y, z + 0.02), (x - 0.1, y, z + 0.2), 0.022, p['plume'])
        tige((x - 0.1, y, z + 0.2), (x - 0.16, y, z + 0.24), 0.016, p['plume'])


def corps(x, y, z, k, h=0.26):
    """Corps en cloche aux couleurs du clan, ceinture d'or, tête. Rend le z du sommet de la tête."""
    c, d = cc(k), cc(k, True)
    cyl(x, y, z, h * 0.85, 0.15, 0.1, c, 20)
    cyl(x, y, z + h * 0.45, 0.025, 0.128, 0.124, S.p['or'], 20, 'or')
    cyl(x, y, z + h * 0.85, 0.03, 0.1, 0.1, d, 20)
    boule(x, y, z + h + 0.06, 0.08, 0.08, 0.08, S.p['peau'])
    return z + h + 0.12


def cheval(x, y, z):
    p = S.p
    for (a, b) in [(0.11, -0.05), (0.11, 0.05), (-0.11, -0.05), (-0.11, 0.05)]:
        cyl(x + a, y + b, z, 0.14, 0.025, 0.02, p['cheval2'], 8)
    boule(x, y, z + 0.18, 0.18, 0.08, 0.075, p['cheval'])
    tige((x + 0.14, y, z + 0.2), (x + 0.22, y, z + 0.32), 0.04, p['cheval'])
    boule(x + 0.25, y, z + 0.33, 0.06, 0.04, 0.035, p['cheval'])
    tige((x - 0.17, y, z + 0.2), (x - 0.25, y, z + 0.1), 0.02, p['cheval2'])


def unite(k, typ, rnd):
    T, p, c, d = S.T, S.p, cc(k), cc(k, True)
    if typ == 'cavalier':
        cheval(0, 0, T)
        ht = corps(-0.02, 0, T + 0.2, k, 0.2)
        coiffe(-0.02, 0, ht, k)
        tige((0.05, 0.15, T + 0.1), (0.05, 0.15, T + 0.75), 0.012, p['bois'])
        cyl(0.05, 0.15, T + 0.75, 0.09, 0.03, 0.0, p['metal'], 6, 'or' if S.nom == 'faience' else 'metal')
        return
    if typ == 'catapulte':
        for s in (-0.12, 0.12):
            boite(0, s, T + 0.04, 0.4, 0.04, 0.05, p['bois2'])
            for a in (-0.14, 0.14):
                cyl(a, s + (0.03 if s > 0 else -0.03), T, 0.08, 0.05, 0.05, p['bois2'], 12, rot=0)
        boite(-0.02, 0, T + 0.09, 0.06, 0.22, 0.16, p['bois'])
        tige((-0.02, 0, T + 0.2), (-0.2, 0, T + 0.45), 0.02, p['bois'])
        boule(-0.22, 0, T + 0.48, 0.05, 0.05, 0.05, p['pierre2'])
        tige((0.16, 0.0, T + 0.04), (0.16, 0.0, T + 0.5), 0.01, p['bois'])
        boite(0.16, 0.06, T + 0.34, 0.01, 0.12, 0.14, c)
        return
    ht = corps(0, 0, T, k)
    coiffe(0, 0, ht, k)
    wy = 0.17
    if typ == 'eclaireur':
        tige((0.02, wy, T), (0.02, wy, T + 0.62), 0.011, p['bois'])
        boite(0.02, wy + 0.07, T + 0.46, 0.01, 0.14, 0.13, c)
    elif typ == 'lancier':
        tige((0.02, wy, T), (0.02, wy, T + 0.62), 0.012, p['bois'])
        cyl(0.02, wy, T + 0.62, 0.1, 0.03, 0.0, p['metal'], 6, 'metal')
    elif typ == 'archer':
        for (a, b) in [((0.02, wy, T + 0.06), (0.02, wy + 0.05, T + 0.26)), ((0.02, wy + 0.05, T + 0.26), (0.02, wy, T + 0.46))]:
            tige(a, b, 0.014, p['bois'])
        tige((0.02, wy, T + 0.06), (0.02, wy, T + 0.46), 0.004, p['corde'])
        cyl(-0.12, -0.05, T + 0.12, 0.2, 0.035, 0.035, p['bois2'], 8)
    elif typ == 'coureur':
        for s in (-1, 1):
            tige((0.06, s * 0.15, T + 0.14), (0.14, s * 0.18, T + 0.3), 0.012, p['metal'], 'metal')
        tige((-0.08, -0.02, T + 0.25), (-0.24, -0.06, T + 0.22), 0.025, d)
    elif typ == 'pavois':
        boite(0.17, 0, T + 0.02, 0.03, 0.3, 0.36, d)
        boite(0.19, 0, T + 0.15, 0.02, 0.1, 0.1, p['or'], 'or')
    elif typ == 'astronome':
        tige((0.02, wy, T), (0.02, wy, T + 0.6), 0.012, p['bois'])
        etoile(0.02, wy, T + 0.65, 0.06)
        tige((0.08, -0.12, T + 0.2), (0.2, -0.16, T + 0.3), 0.018, p['metal'], 'metal')
    elif typ == 'planeur':
        tige((0, 0, ht), (0, 0, ht + 0.12), 0.01, p['bois'])
        bm = bmesh.new()
        v = [bm.verts.new(q) for q in [(0.06, 0, ht + 0.13), (-0.12, -0.36, ht + 0.06), (-0.16, 0, ht + 0.15), (-0.12, 0.36, ht + 0.06)]]
        bm.faces.new(v)
        ob = objet(bm, c, 'base', 'aile')
        ob.modifiers.new('s', 'SOLIDIFY').thickness = 0.012


def etoile(x, y, z, r):
    bm = bmesh.new()
    pts = []
    for i in range(10):
        a = i * math.pi / 5 + math.pi / 2
        rr = r if i % 2 == 0 else r * 0.45
        pts.append(bm.verts.new((x, y + math.cos(a) * rr, z + math.sin(a) * rr)))
    bm.faces.new(pts)
    ob = objet(bm, S.p['or'], 'or', 'etoile')
    ob.modifiers.new('s', 'SOLIDIFY').thickness = 0.02


def anneau(k):
    T = S.T
    anneau_plat(0.31, 0.27, 0.008, S.p['clair'], T + 0.001)
    anneau_plat(0.27, 0.21, 0.012, cc(k), T + 0.001)
    anneau_plat(0.21, 0.19, 0.008, S.p['clair'], T + 0.001)


# ---------- bâtiments ----------
def maison(x, y, s, toit_c, axe='x', rot=0.0):
    T, p = S.T, S.p
    w, d, h = 0.22 * s, 0.18 * s, 0.15 * s
    sx, sy = (w, d) if axe == 'x' else (d, w)
    boite(x, y, T, sx, sy, h, p['mur'])
    toit(x, y, T + h, sx * 1.16, sy * 1.16, 0.12 * s, toit_c, axe)
    # fenêtres (allumées la nuit)
    if axe == 'x':
        boite(x + sx / 2 + 0.002, y, T + h * 0.35, 0.006, 0.04 * s, 0.05 * s, p['fenetre'], 'fenetre')
    else:
        boite(x, y - sy / 2 - 0.002, T + h * 0.35, 0.04 * s, 0.006, 0.05 * s, p['fenetre'], 'fenetre')
    if S.nuit:
        lumiere_point(x + 0.1, y - 0.1, T + 0.15, 0.6)


def monument(k, n):
    """Monument du clan dès la taille 3 : totem à cornes, tour crénelée, observatoire, moulin."""
    T, p, c, d = S.T, S.p, cc(k), cc(k, True)
    x, y = -0.24, 0.24
    h = 0.32 + 0.05 * n
    if k == 'crocs':
        cyl(x, y, T, h, 0.05, 0.045, p['bois'], 8)
        boite(x, y, T + h, 0.12, 0.12, 0.08, c)
        for s in (-1, 1):
            tige((x, y + s * 0.06, T + h + 0.06), (x - 0.02, y + s * 0.13, T + h + 0.16), 0.015, p['corne'])
    elif k == 'mur':
        boite(x, y, T, 0.16, 0.16, h, p['pierre'])
        for (a, b) in [(-0.06, -0.06), (0.06, -0.06), (-0.06, 0.06), (0.06, 0.06)]:
            boite(x + a, y + b, T + h, 0.045, 0.045, 0.05, p['pierre'])
        boite(x + 0.081, y, T + h * 0.6, 0.004, 0.05, 0.08, c)
    elif k == 'veil':
        cyl(x, y, T, h - 0.08, 0.1, 0.1, p['mur'], 20)
        boule(x, y, T + h - 0.08, 0.1, 0.1, 0.1, c)
        tige((x, y, T + h - 0.02), (x + 0.12, y - 0.04, T + h + 0.06), 0.015, p['metal'], 'metal')
        boule(x, y, T + h + 0.04, 0.02, 0.02, 0.02, p['or'], 'or')
    else:
        cyl(x, y, T, h, 0.08, 0.06, p['mur'], 12)
        cyl(x, y, T + h, 0.06, 0.07, 0.0, d, 12)
        for a in range(4):
            ang = a * math.pi / 2 + 0.4
            tige((x + 0.07, y - 0.07, T + h - 0.03), (x + 0.07, y - 0.07 + math.cos(ang) * 0.16, T + h - 0.03 + math.sin(ang) * 0.16), 0.012, p['vents'])


def ville(k, n, rnd):
    T, p, c, d = S.T, S.p, cc(k), cc(k, True)
    if k == 'vents':
        c, d = p['vents2'], mix(p['vents2'], '#000000', 0.25)
    sites = [(0.12, -0.12, 1.0, 'y'), (-0.12, 0.12, 0.9, 'x'), (0.18, 0.2, 0.85, 'y'), (-0.2, -0.16, 0.85, 'x'), (0.0, 0.0, 1.2, 'y')]
    for q in range(min(n + 1, 5)):
        x, y, s, axe = sites[q]
        maison(x, y, s, c if q % 2 == 0 else d, axe)
    if n >= 3:
        monument(k, n)
    S.decor_ville(k, n)


def village(rnd):
    T, p = S.T, S.p
    for (x, y, s) in [(0.12, -0.1, 1.0), (-0.1, 0.12, 0.85)]:
        cyl(x, y, T, 0.3 * s, 0.15 * s, 0.0, p['tente'], 10, lisse=False)
        cyl(x, y, T + 0.28 * s, 0.06 * s, 0.03 * s, 0.0, p['tente2'], 10)
    cyl(0.25, 0.22, T, 0.03, 0.06, 0.06, p['pierre2'], 10)
    boule(0.25, 0.22, T + 0.05, 0.03, 0.03, 0.04, '#FF8A3A', 'feu')
    if S.nuit:
        lumiere_point(0.25, 0.22, T + 0.12, 1.2)


def capitale(k):
    T, p, c = S.T, S.p, cc(k)
    x, y = -0.34, 0.3
    tige((x, y, T), (x, y, T + 0.82), 0.013, p['bois'])
    boite(x, y + 0.11, T + 0.55, 0.012, 0.22, 0.22, c)
    boite(x, y + 0.11, T + 0.55, 0.014, 0.22, 0.03, p['or'], 'or')
    for a in (-0.04, 0.0, 0.04):
        cyl(x, y + a, T + 0.82, 0.05 if a == 0 else 0.035, 0.012, 0.0, p['or'], 6, 'or')
    cyl(x, y, T + 0.8, 0.025, 0.05, 0.05, p['or'], 12, 'or')


def remparts(partie):
    T, p = S.T, S.p
    if partie == 'arriere':
        boite(-0.47, 0, T, 0.06, 1.0, 0.18, p['pierre']); boite(0, 0.47, T, 1.0, 0.06, 0.18, p['pierre'])
        for q in range(-4, 5, 2):
            boite(-0.47, q * 0.1, T + 0.18, 0.06, 0.06, 0.05, p['pierre']); boite(q * 0.1, 0.47, T + 0.18, 0.06, 0.06, 0.05, p['pierre'])
        cyl(-0.44, 0.44, T, 0.3, 0.08, 0.08, p['pierre2'], 12)
    else:
        boite(0.47, -0.25, T, 0.06, 0.5, 0.14, p['pierre']); boite(0.47, 0.35, T, 0.06, 0.3, 0.14, p['pierre'])
        boite(0, -0.47, T, 1.0, 0.06, 0.14, p['pierre'])
        for q in range(-4, 5, 2):
            boite(q * 0.1, -0.47, T + 0.14, 0.06, 0.06, 0.04, p['pierre'])
        cyl(0.44, -0.44, T, 0.22, 0.07, 0.07, p['pierre2'], 12)


def marche():
    T, p = S.T, S.p
    for (x, y, c) in [(0.15, -0.15, p['crocs']), (-0.15, 0.15, p['veil'])]:
        for (a, b) in [(-0.1, -0.1), (0.1, -0.1), (-0.1, 0.1), (0.1, 0.1)]:
            cyl(x + a, y + b, T, 0.22, 0.012, 0.012, p['bois'], 6)
        boite(x, y, T + 0.06, 0.22, 0.22, 0.03, p['bois2'])
        toit(x, y, T + 0.22, 0.28, 0.28, 0.07, c, 'x')
        boule(x, y - 0.05, T + 0.1, 0.03, 0.03, 0.03, p['or'], 'or'); boule(x + 0.04, y + 0.03, T + 0.1, 0.03, 0.03, 0.03, p['baie'])


def champ():
    T, p = S.T, S.p
    for q in range(-3, 4):
        boite(q * 0.13, 0, T, 0.08, 0.86, 0.05, p['ble'] if q % 2 else p['ble2'])


def cueillette():
    T, p = S.T, S.p
    for (x, y) in [(-0.2, -0.2), (0.15, 0.18), (-0.18, 0.2)]:
        boule(x, y, T + 0.07, 0.09, 0.09, 0.08, p['feuille2'])
        for a in range(3):
            boule(x + 0.07 * math.cos(a * 2), y + 0.07 * math.sin(a * 2), T + 0.1, 0.018, 0.018, 0.018, p['baie'])
    cyl(0.22, -0.2, T, 0.07, 0.07, 0.08, p['bois'], 12)


def carriere():
    T, p = S.T, S.p
    for (x, y, s, h) in [(-0.15, -0.1, 0.22, 0.16), (0.15, -0.2, 0.16, 0.1), (0.05, 0.18, 0.18, 0.12), (0.25, 0.15, 0.1, 0.06)]:
        boite(x, y, T, s, s, h, p['pierre'], rotz=0.3)
    tige((-0.28, 0.25, T), (-0.28, 0.25, T + 0.25), 0.012, p['bois'])
    boite(-0.28, 0.25, T + 0.25, 0.14, 0.02, 0.025, p['metal'], 'metal')


def ruine():
    T, p = S.T, S.p
    for (x, y, h) in [(-0.25, -0.2, 0.4), (-0.25, 0.12, 0.25), (0.15, -0.25, 0.18), (0.22, 0.2, 0.1)]:
        cyl(x, y, T, h, 0.05, 0.05, p['pierre'], 12)
    boite(-0.25, -0.04, T + 0.4, 0.08, 0.4, 0.05, p['pierre2'])
    boite(0.0, -0.05, T, 0.2, 0.08, 0.05, p['pierre2'], rotz=0.5)


def tour(k):
    T, p, c = S.T, S.p, cc(k)
    for q in range(6):
        r = 0.2 - q * 0.025
        cyl(0, 0, T + q * 0.11, 0.11, r, r - 0.012, p['pierre'] if q % 2 else p['pierre2'], 16)
        boule(math.cos(q * 1.1) * (r + 0.02), math.sin(q * 1.1) * (r + 0.02), T + q * 0.11 + 0.06, 0.035, 0.035, 0.035, c)
    cyl(0, 0, T + 0.66, 0.12, 0.06, 0.0, p['or'], 12, 'or')
    for q in range(10):
        a = q / 10 * 2 * math.pi
        boule(math.cos(a) * 0.33, math.sin(a) * 0.33, T + 0.42, 0.06, 0.06, 0.04, p['nuage'])


def arene(k):
    T, p, c = S.T, S.p, cc(k)
    cyl(0, 0, T, 0.01, 0.2, 0.2, p['sable'], 24)
    for q in range(3):
        r0 = 0.24 + q * 0.07
        bm = bmesh.new()
        n = 24
        a0, a1 = 0.6, 2 * math.pi - 0.2
        ext = [bm.verts.new((math.cos(a0 + (a1 - a0) * i / n) * (r0 + 0.07), math.sin(a0 + (a1 - a0) * i / n) * (r0 + 0.07), T)) for i in range(n + 1)]
        inn = [bm.verts.new((math.cos(a0 + (a1 - a0) * i / n) * r0, math.sin(a0 + (a1 - a0) * i / n) * r0, T)) for i in range(n + 1)]
        for i in range(n):
            bm.faces.new([ext[i], ext[i + 1], inn[i + 1], inn[i]])
        r = bmesh.ops.extrude_face_region(bm, geom=bm.faces[:])
        bmesh.ops.translate(bm, vec=(0, 0, 0.06 + q * 0.06), verts=[e for e in r['geom'] if isinstance(e, bmesh.types.BMVert)])
        bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
        objet(bm, p['pierre'] if q % 2 else p['pierre2'], 'base', 'gradin')
    for a in (1.2, 3.0, 4.6):
        x, y = math.cos(a) * 0.42, math.sin(a) * 0.42
        tige((x, y, T), (x, y, T + 0.45), 0.01, p['bois'])
        boite(x, y + 0.05, T + 0.33, 0.01, 0.1, 0.1, c)


def verger(k):
    T, p, c = S.T, S.p, cc(k)
    cyl(0, 0, T, 0.22, 0.05, 0.04, p['tronc'], 10)
    boule(0, 0, T + 0.32, 0.2, 0.2, 0.15, p['feuille2'])
    rnd = random.Random(5)
    for _ in range(8):
        a, r = rnd.uniform(0, 6.28), rnd.uniform(0.08, 0.18)
        boule(math.cos(a) * r, math.sin(a) * r, T + 0.3 + rnd.uniform(-0.05, 0.08), 0.025, 0.025, 0.025, p['or'], 'or')
    for (x, y) in [(-0.32, 0.3), (0.3, -0.32), (0.3, 0.3)]:
        S.arbre(x, y, 0.65, rnd)
    for q in range(-4, 5):
        cyl(0.45, q * 0.1, T, 0.08, 0.01, 0.01, p['bois'], 6); cyl(q * 0.1, -0.45, T, 0.08, 0.01, 0.01, p['bois'], 6)
    boite(0.45, 0, T + 0.05, 0.01, 0.9, 0.015, p['bois']); boite(0, -0.45, T + 0.05, 0.9, 0.01, 0.015, p['bois'])
    tige((-0.4, -0.4, T), (-0.4, -0.4, T + 0.4), 0.01, p['bois']); boite(-0.4, -0.35, T + 0.28, 0.01, 0.1, 0.1, c)


# ---------- monstres ----------
def yeux(x, y, z, ecart, r=0.02):
    for s in (-1, 1):
        boule(x, y + s * ecart, z, r, r, r, S.p['oeil'], 'oeil')


def rodeur():
    T, p = S.T, S.p
    c, s = p['brume'], mix(p['brume'], '#000000', 0.35)
    for (a, b) in [(-0.15, -0.07), (-0.15, 0.07), (0.13, -0.07), (0.13, 0.07)]:
        tige((a, b, T), (a * 0.9, b * 0.9, T + 0.17), 0.022, s)
    boule(0, 0, T + 0.2, 0.26, 0.1, 0.085, c)
    for q in range(5):
        cyl(-0.14 + q * 0.07, 0, T + 0.26, 0.08, 0.028, 0.0, s, 4)
    boule(0.28, 0, T + 0.23, 0.1, 0.075, 0.065, c)
    tige((0.33, 0, T + 0.21), (0.42, 0, T + 0.19), 0.035, s)
    for b in (-0.04, 0.04):
        cyl(0.25, b, T + 0.27, 0.08, 0.022, 0.0, s, 4)
    yeux(0.35, 0, T + 0.25, 0.032)
    for (x, z, r) in [(-0.32, 0.24, 0.06), (-0.4, 0.3, 0.045), (-0.46, 0.35, 0.03)]:
        boule(x, 0, T + z, r, r, r, p['brume2'])


def hurle_maree():
    T, p = S.T, S.p
    c, s = p['maree'], mix(p['maree'], '#000000', 0.4)
    for b in (-0.1, 0.1):
        cyl(-0.04, b, T, 0.16, 0.07, 0.06, s, 10)
    boule(-0.04, 0, T + 0.34, 0.24, 0.27, 0.25, c)
    boule(-0.12, 0, T + 0.48, 0.2, 0.24, 0.16, p['roche2'])
    for (b, z) in [(-0.12, 0.6), (0.06, 0.64), (0.16, 0.56)]:
        cyl(-0.16, b, T + z, 0.12, 0.025, 0.0, p['algue'], 5)
    for sgn in (-1, 1):
        tige((0.02, sgn * 0.24, T + 0.5), (0.14, sgn * 0.3, T + 0.1), 0.055, c)
        boule(0.14, sgn * 0.3, T + 0.08, 0.07, 0.07, 0.07, s)
    boule(0.16, 0, T + 0.44, 0.13, 0.14, 0.1, c)
    boite(0.28, 0, T + 0.38, 0.03, 0.14, 0.05, '#1A1E2C', 'gouffre')
    yeux(0.26, 0, T + 0.5, 0.06, 0.024)


def mange_lueur():
    T, p = S.T, S.p
    z = T + 0.42
    boule(0, 0, z, 0.19, 0.19, 0.19, p['lueur_c'])
    boule(0.15, 0, z - 0.05, 0.08, 0.08, 0.08, '#FFE58A', 'lueur')
    for sgn in (-1, 1):
        cyl(-0.02, sgn * 0.19, z, 0.12, 0.06, 0.0, mix(p['lueur_c'], '#000000', 0.3), 3)
    tige((0.02, 0, z + 0.17), (0.1, 0, z + 0.32), 0.012, mix(p['lueur_c'], '#000000', 0.3))
    boule(0.1, 0, z + 0.33, 0.035, 0.035, 0.035, '#FFE58A', 'lueur')
    yeux(0.15, 0, z + 0.08, 0.07, 0.026)
    for (x, zz, r) in [(-0.2, -0.1, 0.07), (-0.28, -0.18, 0.05), (-0.34, -0.25, 0.035)]:
        boule(x, 0, z + zz, r, r, r, p['brume2'])


def antre():
    T, p = S.T, S.p
    r = p['roche2']
    boule(-0.06, 0, T + 0.05, 0.3, 0.36, 0.26, r)
    for (x, y, rr, h) in [(-0.05, 0.32, 0.15, 0.2), (-0.05, -0.32, 0.14, 0.17), (-0.3, 0.1, 0.13, 0.2), (0.24, 0.32, 0.08, 0.08)]:
        boule(x, y, T + h * 0.45, rr, rr, h, r)
    boule(0.21, 0, T + 0.08, 0.06, 0.15, 0.13, p['gouffre'], 'gouffre')
    yeux(0.25, 0, T + 0.1, 0.05, 0.018)
    for (x, y, z, rr) in [(0.32, 0.02, 0.14, 0.07), (0.36, -0.05, 0.25, 0.055), (0.32, 0.05, 0.34, 0.04)]:
        boule(x, y, T + z, rr, rr, rr, p['brume2'])
