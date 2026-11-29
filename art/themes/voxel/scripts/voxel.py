# Thème Voxel (DB-006, D-41) : tous les modèles du jeu faits de petits cubes.
# Repère du contrat des sprites (art/README.md, art/blender/lib.py) : une case fait 1 × 1,
# son dessus est à z = T ; la caméra voit la case depuis (+x, -y) : face -y à gauche (éclairée), face +x à droite.
# Chaque modèle remplit une grille de voxels ; la grille devient un seul maillage dont on ne garde
# que les faces visibles (pas de faces internes), une matière par couleur.
import math
import random

import bpy
import bmesh

T = 0.24            # épaisseur de la case : deux couches de 0,12
G = 1 / 16          # voxel des objets (unités, villes, décors)
GT = 1 / 8          # voxel du sol (8 × 8 par case)

# ---------- Palettes ----------
JOUR = {
    'P': '#8CC65A', 'P2': '#7AB84C', 'F': '#5E9E45', 'C': '#E0A85A', 'C2': '#C98E44', 'M': '#9A98B0', 'E': '#3A8AD8', 'E2': '#5AA6EA',
    'roche': '#5A5F7E', 'roche2': '#7D82A0', 'neige': '#F4F6FA', 'ecume': '#CFE8FF',
    'feuille': '#3F8A3A', 'feuille2': '#5AA84A', 'pin': '#2F7046', 'tronc': '#7A4A2A', 'fleur': '#F4E05A', 'fleur2': '#F07AA0',
    'mur': '#EFE6D2', 'mur2': '#D9CDB4', 'pierre': '#C8C2B4', 'pierre2': '#A8A294', 'bois': '#8A5A34', 'bois2': '#6A4428',
    'peau': '#F2C49A', 'metal': '#C8D0D8', 'or': '#FFCC33', 'tente': '#EADCBC', 'tente2': '#C9B48A', 'paille': '#E8C860',
    'cheval': '#B8784A', 'cheval2': '#8A5A34', 'sable': '#EAD7A0', 'nuage': '#FFFFFF', 'nuage2': '#E6EEF8', 'vierge': '#DDE6F2',
    'fenetre': '#3A4060', 'lumiere': None, 'baie': '#D83A4A', 'ble': '#F0C840', 'ble2': '#C8A030',
    'brume': '#8E7AD8', 'brume2': '#B8AEEA', 'maree': '#3E7A8A', 'algue': '#4FA060', 'lueur_c': '#3B4A6B', 'oeil': '#C8FF3A', 'gouffre': '#141020',
    'crocs': '#E23A2A', 'crocs2': '#9A2218', 'mur_c': '#F6C21A', 'mur_c2': '#B88A00', 'veil': '#3A4ED8', 'veil2': '#22308A',
    'vents': '#EEF2F0', 'vents2': '#3AC0A8',
}
NUIT = {
    'P': '#4E7A3E', 'P2': '#446C36', 'F': '#355E2E', 'C': '#9A7442', 'C2': '#836236', 'M': '#6A6A84', 'E': '#1E4A86', 'E2': '#2C5E9C',
    'roche': '#363A56', 'roche2': '#4A4F6E', 'neige': '#C8D0E4', 'ecume': '#8EB0DA',
    'feuille': '#265A2A', 'feuille2': '#336E34', 'pin': '#1C4A30', 'tronc': '#4E3220', 'fleur': '#B8A850', 'fleur2': '#A86080',
    'mur': '#B8B4B0', 'mur2': '#9E9890', 'pierre': '#8E8C90', 'pierre2': '#76747A', 'bois': '#5A3E28', 'bois2': '#46301E',
    'peau': '#C8A080', 'metal': '#9AA4B4', 'or': '#FFD84A', 'tente': '#A89E8C', 'tente2': '#8A7E68', 'paille': '#A89048',
    'cheval': '#86583A', 'cheval2': '#644028', 'sable': '#A89A74', 'nuage': '#5A628F', 'nuage2': '#4C5480', 'vierge': '#3A4266',
    'fenetre': '#FFC46A', 'lumiere': '#FFB04A', 'baie': '#A82A3A', 'ble': '#B89838', 'ble2': '#94782A',
    'brume': '#9A86F0', 'brume2': '#C4B8FF', 'maree': '#4E9AAA', 'algue': '#5AB070', 'lueur_c': '#4A5C86', 'oeil': '#D8FF4A', 'gouffre': '#07060E',
    'crocs': '#FF5040', 'crocs2': '#C02C20', 'mur_c': '#FFD83A', 'mur_c2': '#D0A010', 'veil': '#6A7CFF', 'veil2': '#3A48B8',
    'vents': '#E6F0EE', 'vents2': '#4AD8C0',
}
CLANS = ['crocs', 'mur', 'veil', 'vents']


def cc(p, k, sombre=False):
    """Couleur du clan (claire ou sombre)."""
    base = {'crocs': 'crocs', 'mur': 'mur_c', 'veil': 'veil', 'vents': 'vents'}[k]
    return p[base + '2'] if sombre else p[base]


def mix(a, b, t):
    A = [int(a.lstrip('#')[i:i + 2], 16) for i in (0, 2, 4)]
    B = [int(b.lstrip('#')[i:i + 2], 16) for i in (0, 2, 4)]
    return '#' + ''.join('%02X' % round(x + (y - x) * t) for x, y in zip(A, B))


def lin(c):
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def rgba(h):
    h = h.lstrip('#')
    return tuple(lin(int(h[i:i + 2], 16) / 255) for i in (0, 2, 4)) + (1.0,)


# ---------- Grille de voxels ----------
class Grille:
    def __init__(self, g=G, gz=None, z0=T, x0=0.0, y0=0.0):
        self.g, self.gz, self.z0, self.x0, self.y0 = g, gz or g, z0, x0, y0
        self.v = {}

    def pose(self, i, j, k, col):
        if col:
            self.v[(i, j, k)] = col

    def bloc(self, i, j, k, ni, nj, nk, col, jit=0.0, rnd=None):
        for a in range(i, i + ni):
            for b in range(j, j + nj):
                for c in range(k, k + nk):
                    self.pose(a, b, c, varie(col, jit, rnd) if jit else col)

    def creux(self, i, j, k, ni, nj, nk):
        for a in range(i, i + ni):
            for b in range(j, j + nj):
                for c in range(k, k + nk):
                    self.v.pop((a, b, c), None)

    def colonne(self, i, j, k, n, col):
        self.bloc(i, j, k, 1, 1, n, col)


def varie(col, jit, rnd):
    t = rnd.random() * jit
    return mix(col, '#FFFFFF' if rnd.random() > 0.5 else '#000000', t)


_MATS = {}
EMET = {}   # couleur -> force d'émission (fenêtres de nuit, yeux)


def matiere(col):
    if col in _MATS and _MATS[col].name in bpy.data.materials:
        return _MATS[col]
    m = bpy.data.materials.new('v' + col)
    m.use_nodes = True
    b = m.node_tree.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = rgba(col)
    b.inputs['Roughness'].default_value = 0.8
    b.inputs['Specular IOR Level'].default_value = 0.2
    if col in EMET:
        b.inputs['Emission Color'].default_value = rgba(col)
        b.inputs['Emission Strength'].default_value = EMET[col]
    _MATS[col] = m
    return m


DIRS = [((1, 0, 0), [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)]), ((-1, 0, 0), [(0, 1, 0), (0, 0, 0), (0, 0, 1), (0, 1, 1)]),
        ((0, 1, 0), [(1, 1, 0), (0, 1, 0), (0, 1, 1), (1, 1, 1)]), ((0, -1, 0), [(0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1)]),
        ((0, 0, 1), [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)]), ((0, 0, -1), [(0, 1, 0), (1, 1, 0), (1, 0, 0), (0, 0, 0)])]


def construire(gr, nom='vox'):
    """La grille devient un maillage : seules les faces au contact du vide sont gardées."""
    if not gr.v:
        return None
    bm = bmesh.new()
    vt = {}
    cols = sorted(set(gr.v.values()))
    idx = {c: n for n, c in enumerate(cols)}

    def V(p):
        if p not in vt:
            vt[p] = bm.verts.new((gr.x0 + p[0] * gr.g, gr.y0 + p[1] * gr.g, gr.z0 + p[2] * gr.gz))
        return vt[p]
    for (i, j, k), col in gr.v.items():
        for (d, coins) in DIRS:
            if (i + d[0], j + d[1], k + d[2]) in gr.v:
                continue
            f = bm.faces.new([V((i + a, j + b, k + c)) for (a, b, c) in coins])
            f.material_index = idx[col]
    me = bpy.data.meshes.new(nom)
    bm.to_mesh(me)
    bm.free()
    ob = bpy.data.objects.new(nom, me)
    bpy.context.scene.collection.objects.link(ob)
    for c in cols:
        ob.data.materials.append(matiere(c))
    bv = ob.modifiers.new('arete', 'BEVEL')
    bv.width = gr.g * 0.06
    bv.segments = 1
    bv.limit_method = 'ANGLE'
    return ob


# ---------- Sol ----------
def sol(p, t, rnd):
    """Case : deux couches de voxels (ardoise, puis surface), 8 × 8, nuances d'un cube à l'autre."""
    gr = Grille(GT, T / 2, 0.0, -0.5, -0.5)
    for a in range(8):
        for b in range(8):
            gr.pose(a, b, 0, varie(p['roche'], 0.12, rnd))
            if t == 'E':
                continue
            top = {'P': p['P'], 'F': p['F'], 'C': p['C'], 'M': p['M'], 'N': p['vierge']}[t]
            gr.pose(a, b, 1, varie(top, 0.12, rnd))
    construire(gr, 'sol')
    if t == 'E':   # eau : un bloc plus bas, nuancé, avec de l'écume
        ge = Grille(GT, T / 2 - 0.03, T / 2, -0.5, -0.5)
        for a in range(8):
            for b in range(8):
                ge.pose(a, b, 0, varie(p['E'] if (a + b) % 3 else p['E2'], 0.08, rnd))
        ob = construire(ge, 'eau')
        for m in ob.data.materials:
            m.node_tree.nodes['Principled BSDF'].inputs['Roughness'].default_value = 0.25
        gf = Grille(G, G / 3, T - 0.03)
        for (a, b) in [(-5, -3), (-4, -3), (2, 3), (3, 3), (4, 3), (1, -6), (2, -6)]:
            gf.pose(a, b, 0, p['ecume'])
        construire(gf, 'ecume')


def arbre_rond(gr, i, j, p, rnd, h=3):
    gr.colonne(i, j, 0, h, p['tronc'])
    for k, n in ((h, 5), (h + 1, 5), (h + 2, 3)):
        o = n // 2
        for a in range(-o, o + 1):
            for b in range(-o, o + 1):
                if n == 5 and abs(a) == 2 and abs(b) == 2:
                    continue
                gr.pose(i + a, j + b, k, varie(p['feuille'] if (a + b + k) % 2 else p['feuille2'], 0.15, rnd))


def sapin(gr, i, j, p, rnd):
    gr.colonne(i, j, 0, 2, p['tronc'])
    for k, o in ((2, 2), (3, 1), (4, 2), (5, 1), (6, 1), (7, 0)):
        for a in range(-o, o + 1):
            for b in range(-o, o + 1):
                if o == 2 and abs(a) == 2 and abs(b) == 2:
                    continue
                gr.pose(i + a, j + b, k, varie(p['pin'], 0.15, rnd))


def terrain(p, t, rnd):
    sol(p, t, rnd)
    gr = Grille()
    if t == 'P':
        for _ in range(9):
            a, b = rnd.randint(-7, 6), rnd.randint(-7, 6)
            gr.pose(a, b, 0, varie(p['P2'], 0.1, rnd))
        for (a, b, c) in [(-4, 3, 'fleur'), (3, -2, 'fleur2'), (5, 4, 'fleur')]:
            gr.pose(a, b, 0, p[c])
    elif t == 'F':
        arbre_rond(gr, -4, -3, p, rnd)
        sapin(gr, 3, 3, p, rnd)
        arbre_rond(gr, 3, -4, p, rnd, 2)
        sapin(gr, -4, 4, p, rnd)
    elif t == 'C':
        for (ci, cj, n) in [(2, -2, 5), (-3, 3, 4)]:
            for k in range(n // 2 + 1):
                o = n - 2 * k
                gr.bloc(ci - o // 2, cj - o // 2, k, o, o, 1, p['C'] if k else p['C2'], 0.1, rnd)
    elif t == 'M':
        for (ci, cj, n, hh) in [(-2, 1, 7, 3), (3, -3, 5, 3), (3, 4, 3, 2)]:
            k = 0
            while n > 0:
                for _ in range(hh):
                    col = p['neige'] if n <= 3 else p['roche2']
                    gr.bloc(ci - n // 2, cj - n // 2, k, n, n, 1, col, 0.1, rnd)
                    k += 1
                n -= 2
    construire(gr)


def nuage(p, rnd):
    """Case inconnue : dalle pâle et gros nuage cubique."""
    sol(p, 'N', rnd)
    gr = Grille()
    for (a, b, n, k) in [(-4, -4, 8, 1), (-3, -2, 6, 3), (-1, -4, 4, 3), (-2, -1, 4, 5)]:
        for x in range(a, a + n):
            for y in range(b, b + n):
                for z in range(k, k + 2):
                    gr.pose(x, y, z, p['nuage'] if z > k else p['nuage2'])
    construire(gr, 'nuage')


# ---------- Unités ----------
def coiffe(gr, i, j, k, clan, p):
    """La coiffe distingue les clans par la forme : cornes, créneaux, pointe étoilée, plume."""
    c, d = cc(p, clan), cc(p, clan, True)
    if clan == 'crocs':     # casque bas et deux cornes recourbées
        gr.bloc(i - 2, j - 2, k, 4, 4, 1, d)
        for s in (-3, 2):
            gr.pose(i - 1, j + s, k, p['mur']); gr.pose(i - 1, j + s, k + 1, p['mur']); gr.pose(i, j + s, k + 2, p['mur'])
    elif clan == 'mur':     # heaume carré à créneaux
        gr.bloc(i - 2, j - 2, k, 4, 4, 2, d)
        for (a, b) in [(-2, -2), (1, -2), (-2, 1), (1, 1)]:
            gr.pose(i + a, j + b, k + 2, d)
    elif clan == 'veil':    # chapeau pointu et son étoile
        gr.bloc(i - 3, j - 3, k, 6, 6, 1, d)
        gr.bloc(i - 2, j - 2, k + 1, 4, 4, 1, d)
        gr.bloc(i - 1, j - 1, k + 2, 2, 2, 2, d)
        gr.pose(i, j, k + 4, p['or'])
    elif clan == 'vents':   # bandeau et grande plume
        gr.bloc(i - 2, j - 2, k, 4, 4, 1, d)
        for z in range(5):
            gr.pose(i - 2 - (z // 3), j, k + 1 + z, p['vents'] if z < 4 else d)


def bonhomme(gr, i, j, k, clan, p, rnd, bras=True):
    """Personnage trapu : jambes, corps aux couleurs du clan, ceinture, tête. Rend le z du dessus de la tête."""
    c, d = cc(p, clan), cc(p, clan, True)
    gr.bloc(i - 2, j - 2, k, 2, 1, 2, p['bois2'])
    gr.bloc(i - 2, j + 1, k, 2, 1, 2, p['bois2'])
    gr.bloc(i - 2, j - 2, k + 2, 4, 4, 3, c)
    gr.bloc(i - 2, j - 2, k + 3, 4, 4, 1, d)
    if bras:
        gr.bloc(i - 1, j - 3, k + 2, 2, 1, 3, c)
        gr.bloc(i - 1, j + 2, k + 2, 2, 1, 3, c)
    gr.bloc(i - 1, j - 1, k + 5, 3, 3, 3, p['peau'])
    gr.pose(i + 1, j - 1, k + 6, p['fenetre'] if p['lumiere'] is None else '#1A1A24')
    gr.pose(i + 1, j + 1, k + 6, p['fenetre'] if p['lumiere'] is None else '#1A1A24')
    return k + 8


def cheval(gr, i, j, p):
    m, s = p['cheval'], p['cheval2']
    for (a, b) in [(-3, -1), (-3, 1), (3, -1), (3, 1)]:
        gr.bloc(i + a, j + b, 0, 1, 1, 3, s)
    gr.bloc(i - 4, j - 1, 3, 9, 3, 3, m)
    gr.bloc(i + 4, j - 1, 5, 2, 3, 4, m)
    gr.bloc(i + 6, j - 1, 7, 2, 3, 2, m)
    gr.bloc(i + 4, j, 9, 1, 1, 1, s)
    gr.bloc(i - 5, j, 4, 1, 1, 3, s)


def unite(p, clan, typ, rnd):
    gr = Grille()
    c, d = cc(p, clan), cc(p, clan, True)
    if typ == 'cavalier':
        cheval(gr, 0, 0, p)
        h = bonhomme(gr, 0, 0, 6, clan, p, rnd)
        coiffe(gr, 0, 0, h, clan, p)
        gr.colonne(2, 3, 4, 12, p['bois']); gr.bloc(2, 3, 16, 1, 1, 2, p['metal'])
    elif typ == 'catapulte':
        gr.bloc(-4, -3, 0, 8, 1, 2, p['bois2']); gr.bloc(-4, 2, 0, 8, 1, 2, p['bois2'])
        for (a, b) in [(-4, -4), (3, -4), (-4, 3), (3, 3)]:
            gr.bloc(a, b, 0, 1, 1, 1, p['bois'])
        gr.bloc(-1, -3, 2, 1, 6, 4, p['bois']); gr.bloc(-1, -2, 6, 1, 4, 1, p['bois2'])
        for z in range(7):
            gr.pose(-2 - z // 2, 0, 3 + z, p['bois'])
        gr.bloc(-6, -1, 9, 2, 2, 2, p['pierre2'])
        gr.bloc(2, -2, 2, 1, 4, 3, c)   # bannière du clan
        gr.colonne(3, 0, 2, 8, p['bois']); gr.bloc(3, 1, 7, 1, 3, 3, c)
    else:
        h = bonhomme(gr, 0, 0, 0, clan, p, rnd)
        coiffe(gr, 0, 0, h, clan, p)
        if typ == 'eclaireur':      # fanion du clan sur une hampe
            gr.colonne(1, 3, 0, 13, p['bois']); gr.bloc(1, 4, 9, 1, 3, 4, c)
        elif typ == 'lancier':
            gr.colonne(1, 3, 0, 14, p['bois']); gr.bloc(1, 3, 14, 1, 1, 3, p['metal'])
        elif typ == 'archer':
            for z, o in enumerate([0, 1, 1, 2, 2, 2, 2, 1, 1, 0]):
                gr.pose(1, 3 + o, 2 + z, p['bois'])
            gr.colonne(1, 3, 2, 10, p['metal'])
            gr.bloc(-3, -1, 3, 1, 2, 4, p['bois2'])
        elif typ == 'coureur':      # deux lames courtes, foulard au vent
            gr.bloc(1, 3, 3, 1, 1, 4, p['metal']); gr.bloc(1, -4, 3, 1, 1, 4, p['metal'])
            gr.bloc(-3, -1, 5, 1, 1, 1, d); gr.bloc(-4, -1, 4, 1, 1, 1, d); gr.bloc(-5, -1, 4, 1, 1, 1, c)
        elif typ == 'pavois':       # grand bouclier devant
            gr.bloc(2, -3, 1, 1, 6, 8, d); gr.bloc(3, -1, 4, 1, 2, 2, p['metal'])
        elif typ == 'astronome':    # bâton surmonté d'une étoile et longue-vue
            gr.colonne(1, 3, 0, 13, p['bois'])
            for (a, b, z) in [(0, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)]:
                gr.pose(1 + a, 3 + b, 14 + z, p['or'])
            gr.bloc(1, -4, 5, 3, 1, 1, p['metal'])
        elif typ == 'planeur':      # grandes ailes de toile au-dessus
            gr.colonne(0, 0, 8, 5, p['bois'])
            for b in range(-7, 7):
                o = abs(b + 0.5) // 3
                gr.bloc(-2 + int(o), b, 13 - int(o), 3, 1, 1, c if abs(b + 0.5) < 5 else d)
    construire(gr, 'unite')


def anneau(p, clan):
    """Anneau de repérage, en voxels plats : couleur du clan, liseré clair dedans et dehors."""
    gr = Grille(G, G / 3, T + 0.002)
    for a in range(-8, 8):
        for b in range(-8, 8):
            r = math.hypot(a + 0.5, b + 0.5)
            if 5.2 <= r < 6.3:
                gr.pose(a, b, 0, cc(p, clan))
            elif 4.4 <= r < 5.2 or 6.3 <= r < 7.0:
                gr.pose(a, b, 0, p['mur'])
    construire(gr, 'anneau')


# ---------- Bâtiments ----------
def maison(gr, i, j, p, toit_c, n=4, h=3, axe='x', rnd=None):
    """Maison : murs clairs, fenêtres (allumées la nuit), toit en gradins."""
    gr.bloc(i, j, 0, n, n, h, p['mur'])
    for (a, b) in [(n, 1), (n, n - 2)] if axe == 'x' else [(1, -1), (n - 2, -1)]:
        if axe == 'x':
            gr.pose(i + n - 1, j + b, 1, p['fenetre'])
        else:
            gr.pose(i + a, j, 1, p['fenetre'])
    for s in range(n // 2 + 1):
        w = n + 2 - 2 * s          # largeur du pan, débord compris
        if w <= 0:
            break
        if axe == 'x':             # faîte le long de x
            gr.bloc(i - 1, j - 1 + s, h + s, n + 2, w, 1, toit_c if s < n // 2 else mix(toit_c, '#000000', 0.25))
        else:
            gr.bloc(i - 1 + s, j - 1, h + s, w, n + 2, 1, toit_c if s < n // 2 else mix(toit_c, '#000000', 0.25))


def repere_clan(gr, clan, p, taille):
    """Monument propre au clan (à partir de la taille 3) : la forme dit le clan autant que la couleur."""
    c, d = cc(p, clan), cc(p, clan, True)
    hh = 6 + taille
    if clan == 'crocs':     # totem à cornes
        gr.bloc(-6, 3, 0, 2, 2, hh, p['bois'])
        gr.bloc(-7, 2, hh, 4, 4, 2, c)
        for s in (1, 6):
            gr.pose(-6, s, hh + 1, p['mur']); gr.pose(-6, s, hh + 2, p['mur']); gr.pose(-6, s + (1 if s == 1 else -1), hh + 3, p['mur'])
    elif clan == 'mur':     # tour carrée à créneaux
        gr.bloc(-7, 2, 0, 4, 4, hh, p['pierre'])
        for (a, b) in [(-7, 2), (-4, 2), (-7, 5), (-4, 5)]:
            gr.pose(a, b, hh, p['pierre2'])
        gr.bloc(-6, 3, hh, 2, 2, 1, d)
    elif clan == 'veil':    # observatoire à coupole
        gr.bloc(-7, 2, 0, 5, 5, hh - 2, p['mur'])
        gr.bloc(-7, 2, hh - 2, 5, 5, 1, c); gr.bloc(-6, 3, hh - 1, 3, 3, 1, c); gr.pose(-5, 4, hh, p['or'])
        gr.bloc(-4, 5, hh - 2, 3, 1, 1, p['metal'])
    elif clan == 'vents':   # moulin à vent
        gr.bloc(-7, 3, 0, 3, 3, hh, p['mur'])
        gr.bloc(-7, 3, hh, 3, 3, 1, d)
        for z in range(-3, 4):
            gr.pose(-4, 4, hh - 1 + z, p['vents'])
        for b in range(-3, 4):
            gr.pose(-4, 4 + b, hh - 1, p['vents'])


def ville(p, clan, niveau, rnd):
    gr = Grille()
    c, d = cc(p, clan), cc(p, clan, True)
    if clan == 'vents':   # toits turquoise : le blanc du clan se confondrait avec les murs
        c, d = p['vents2'], mix(p['vents2'], '#000000', 0.3)
    # quelques dalles devant les maisons
    for (a, b) in [(3, -1), (4, -1), (4, 0), (0, 0), (1, 0)]:
        gr.pose(a, b, 0, p['pierre2'])
    sites = [(-1, -5, 4, 'x'), (2, 1, 4, 'y'), (-5, -1, 3, 'y'), (3, -6, 3, 'x'), (-2, 2, 3, 'x')]
    for q in range(min(niveau + 1, 5)):
        i, j, n, axe = sites[q]
        maison(gr, i, j, p, c if q % 2 == 0 else d, n, 4 + (1 if q == 0 and niveau >= 4 else 0), axe, rnd)
    if niveau >= 3:
        repere_clan(gr, clan, p, niveau)
    construire(gr, 'ville')


def village(p, rnd):
    gr = Grille()
    for (i, j, n) in [(-4, -5, 5), (1, 0, 4)]:
        for k in range(n):
            o = n - k
            gr.bloc(i + (n - o) // 2, j + (n - o) // 2, k, o, o, 1, p['tente'] if k % 2 == 0 else p['tente2'])
    gr.bloc(3, -5, 0, 2, 2, 1, p['pierre2']); gr.pose(3, -5, 1, p['or']); gr.pose(4, -4, 1, '#FF7A2A')
    gr.colonne(-5, 3, 0, 7, p['bois']); gr.bloc(-5, 4, 4, 1, 2, 3, p['tente2'])
    construire(gr, 'village')


def capitale(p, clan):
    """Surcouche : grand étendard du clan à couronne, au fond de la case."""
    gr = Grille()
    c, d = cc(p, clan), cc(p, clan, True)
    gr.colonne(-6, 5, 0, 17, p['bois'])
    gr.bloc(-6, 6, 10, 1, 4, 6, c)
    gr.bloc(-6, 6, 10, 1, 4, 1, d)
    for (a, b) in [(0, 0), (0, 1), (0, -1)]:
        gr.pose(-6 + a, 5 + b, 17, p['or'])
    gr.pose(-6, 4, 18, p['or']); gr.pose(-6, 6, 18, p['or']); gr.pose(-6, 5, 18, p['or'])
    construire(gr, 'capitale')


def remparts(p, partie):
    gr = Grille()
    pi, p2 = p['pierre'], p['pierre2']
    if partie == 'arriere':   # bords du fond : x = -0,5 et y = +0,5
        gr.bloc(-8, -8, 0, 1, 16, 4, pi); gr.bloc(-8, 7, 0, 16, 1, 4, pi)
        for q in range(0, 16, 2):
            gr.pose(-8, -8 + q, 4, p2); gr.pose(-8 + q, 7, 4, p2)
        gr.bloc(-8, 6, 0, 2, 2, 6, p2)
    else:                     # bords de l'avant : x = +0,5 et y = -0,5
        gr.bloc(7, -8, 0, 1, 16, 3, pi); gr.bloc(-8, -8, 0, 16, 1, 3, pi)
        for q in range(0, 16, 2):
            gr.pose(7, -8 + q, 3, p2); gr.pose(-8 + q, -8, 3, p2)
        gr.creux(7, -2, 0, 1, 3, 2)
        gr.bloc(7, -8, 0, 1, 1, 5, p2)
    construire(gr, 'remparts')


def marche(p, rnd):
    gr = Grille()
    for (i, j, col) in [(1, -6, p['crocs']), (-5, 2, p['veil'])]:
        for (a, b) in [(0, 0), (3, 0), (0, 3), (3, 3)]:
            gr.colonne(i + a, j + b, 0, 4, p['bois'])
        gr.bloc(i, j, 1, 4, 4, 1, p['bois2'])
        for a in range(-1, 5):
            gr.bloc(i + a, j - 1, 4, 1, 6, 1, col if a % 2 else p['mur'])
        gr.pose(i + 1, j + 1, 2, p['or']); gr.pose(i + 2, j + 2, 2, p['baie'])
    construire(gr, 'marche')


def champ(p, rnd):
    gr = Grille()
    for a in range(-7, 7):
        if a % 3 == 2:
            continue
        for b in range(-7, 7):
            gr.pose(a, b, 0, varie(p['ble'], 0.1, rnd))
            if rnd.random() < 0.55:
                gr.pose(a, b, 1, varie(p['ble2'], 0.1, rnd))
    construire(gr, 'champ')


def cueillette(p, rnd):
    gr = Grille()
    for (i, j) in [(-4, -4), (2, 2), (-3, 3)]:
        gr.bloc(i - 1, j - 1, 0, 3, 3, 2, p['feuille2'], 0.15, rnd)
        gr.pose(i, j, 2, p['feuille'])
        for _ in range(3):
            gr.pose(i + rnd.randint(-1, 1), j - 2 if rnd.random() < .5 else j + 1, rnd.randint(0, 1), p['baie'])
    gr.bloc(3, -5, 0, 3, 3, 2, p['bois']); gr.bloc(4, -4, 2, 1, 1, 1, p['baie'])
    construire(gr, 'cueillette')


def carriere(p, rnd):
    gr = Grille()
    for (i, j, n, h) in [(-4, -3, 4, 3), (1, -5, 3, 2), (0, 2, 3, 2), (3, 1, 2, 1)]:
        gr.bloc(i, j, 0, n, n, h, p['pierre'], 0.12, rnd)
    gr.colonne(-5, 3, 0, 5, p['bois']); gr.bloc(-6, 3, 5, 3, 1, 1, p['metal'])
    construire(gr, 'carriere')


def ruine(p, rnd):
    gr = Grille()
    for (i, j, h) in [(-5, -4, 7), (-5, 2, 4), (2, -5, 3), (3, 3, 2)]:
        gr.bloc(i, j, 0, 2, 2, h, p['pierre'], 0.12, rnd)
    gr.bloc(-1, -2, 0, 4, 2, 1, p['pierre2'])
    gr.bloc(-5, -4, 7, 2, 7, 1, p['pierre2'])
    gr.creux(-5, -1, 7, 2, 2, 1)
    gr.pose(0, 2, 0, p['feuille2']); gr.pose(1, 3, 0, p['feuille2'])
    construire(gr, 'ruine')


def tour(p, clan, rnd):
    """La Tour des Brumes : spirale de blocs, anneau de nuages, flamme du clan au sommet."""
    gr = Grille()
    for k in range(18):
        r = 4 - k // 6
        gr.bloc(-r, -r, k, 2 * r, 2 * r, 1, p['pierre'] if k % 3 else p['pierre2'])
        a = k * 0.7
        gr.pose(int(round(math.cos(a) * (r + 1))) - 1, int(round(math.sin(a) * (r + 1))) - 1, k, cc(p, clan))
    gr.bloc(-1, -1, 18, 2, 2, 2, p['or'])
    for q in range(12):
        a = q / 12 * 2 * math.pi
        gr.pose(int(round(math.cos(a) * 6)), int(round(math.sin(a) * 6)), 11, p['nuage'])
    construire(gr, 'tour')


def arene(p, clan, rnd):
    """L'Arène des Crêtes : gradins en fer à cheval, sable au centre, mâts aux couleurs du clan."""
    gr = Grille()
    for a in range(-8, 8):
        for b in range(-8, 8):
            r = math.hypot(a + 0.5, b + 0.5)
            ang = math.atan2(b + 0.5, a + 0.5)
            if r < 3.5:
                gr.pose(a, b, 0, p['sable'])
            elif r < 7.5 and not (-0.6 < ang < 0.2 and r > 3.5):
                gr.bloc(a, b, 0, 1, 1, 1 + int((r - 3.5) * 0.9), p['pierre'] if int(r) % 2 else p['pierre2'])
    for (a, b) in [(-6, 4), (4, 6), (-5, -6)]:
        gr.colonne(a, b, 5, 6, p['bois']); gr.bloc(a, b + 1, 8, 1, 2, 3, cc(p, clan))
    construire(gr, 'arene')


def verger(p, clan, rnd):
    """Le Grand Verger : arbre-mère aux fruits d'or, petits arbres, clôture."""
    gr = Grille()
    gr.bloc(-1, -1, 0, 2, 2, 5, p['tronc'])
    for k, o in ((5, 4), (6, 4), (7, 3), (8, 2)):
        for a in range(-o, o):
            for b in range(-o, o):
                if abs(a + 0.5) + abs(b + 0.5) <= o + 1.5:
                    gr.pose(a, b, k, varie(p['feuille2'], 0.12, rnd))
    for _ in range(9):
        a, b = rnd.randint(-4, 3), rnd.randint(-4, 3)
        if (a, b, 6) in gr.v:
            gr.pose(a, b, 6 if rnd.random() < .5 else 7, p['or'])
    for (i, j) in [(-6, 5), (5, -6), (5, 5)]:
        gr.colonne(i, j, 0, 2, p['tronc']); gr.bloc(i - 1, j - 1, 2, 3, 3, 2, p['feuille'])
        gr.pose(i, j + 1, 3, p['baie'])
    for q in range(-8, 8, 2):
        gr.colonne(7, q, 0, 2, p['bois']); gr.colonne(q, -8, 0, 2, p['bois'])
    gr.bloc(7, -8, 1, 1, 16, 1, p['bois2']); gr.bloc(-8, -8, 1, 16, 1, 1, p['bois2'])
    gr.colonne(-7, -7, 0, 6, p['bois']); gr.bloc(-7, -6, 3, 1, 2, 3, cc(p, clan))
    construire(gr, 'verger')


# ---------- Monstres et antre ----------
def oeil(gr, i, j, k, p):
    gr.pose(i, j, k, p['oeil'])


def rodeur(p, rnd):
    """Rôdeur de brume : bas et long, échine en dents de scie, queue de brume. Tourné vers le joueur."""
    gr = Grille()
    c, s = p['brume'], mix(p['brume'], '#000000', 0.35)
    for (a, b) in [(-4, -2), (-4, 1), (3, -2), (3, 1)]:
        gr.colonne(a, b, 0, 3, s)
    gr.bloc(-5, -2, 3, 10, 4, 3, c, 0.08, rnd)
    for q in range(5):
        gr.pose(-4 + 2 * q, 0, 6, s); gr.pose(-4 + 2 * q, -1, 6, s)
    gr.bloc(5, -2, 4, 3, 4, 3, c)       # tête vers +x
    gr.bloc(8, -1, 4, 2, 2, 2, s)
    gr.pose(6, -2, 7, s); gr.pose(6, 1, 7, s)
    oeil(gr, 8, -2, 6, p); oeil(gr, 8, 1, 6, p)
    for q, (a, z) in enumerate([(-6, 5), (-7, 6), (-8, 7)]):
        gr.bloc(a, -1, z, 1, 2, 1, p['brume2'])
    construire(gr, 'rodeur')


def hurle_maree(p, rnd):
    """Hurle-marée : massif, voûté, dos de rocher couvert d'algues, longs bras."""
    gr = Grille()
    c, s = p['maree'], mix(p['maree'], '#000000', 0.4)
    gr.bloc(-2, -3, 0, 3, 2, 3, s); gr.bloc(-2, 1, 0, 3, 2, 3, s)
    gr.bloc(-4, -4, 3, 7, 8, 6, c, 0.08, rnd)
    gr.bloc(-5, -3, 8, 5, 6, 3, p['roche2'], 0.1, rnd)
    for (a, b) in [(-4, -2), (-3, 1), (-2, -1), (-4, 2)]:
        gr.colonne(a, b, 11, 2, p['algue'])
    for sgn in (-1, 1):
        y = -6 if sgn < 0 else 4
        gr.bloc(1, y, 1, 2, 2, 8, c); gr.bloc(1, y, 0, 3, 2, 2, s)
    gr.bloc(3, -3, 6, 3, 6, 4, c)
    gr.bloc(6, -2, 6, 1, 4, 1, '#1A1E2C')
    for b in (-2, 0, 1):
        gr.pose(6, b, 7, '#F2EEDF')
    oeil(gr, 6, -2, 8, p); oeil(gr, 6, 1, 8, p)
    construire(gr, 'hurle')


def mange_lueur(p, rnd):
    """Mange-lueur : boule flottante, cœur lumineux, nageoires, traîne de brume, appât."""
    gr = Grille()
    for a in range(-4, 4):
        for b in range(-4, 4):
            for k in range(-4, 4):
                if (a + 0.5) ** 2 + (b + 0.5) ** 2 + (k + 0.5) ** 2 <= 16:
                    gr.pose(a, b, k + 9, varie(p['lueur_c'], 0.08, rnd))
    for (a, b, k) in [(3, -1, 7), (3, 0, 7), (3, -1, 8), (3, 0, 8)]:
        gr.pose(a, b, k, '#FFE58A')
    oeil(gr, 3, -3, 10, p); oeil(gr, 3, 2, 10, p)
    for sgn in (-1, 1):
        gr.bloc(-1, -6 if sgn < 0 else 4, 9, 2, 2, 1, mix(p['lueur_c'], '#000000', 0.3))
    gr.colonne(0, 0, 13, 3, mix(p['lueur_c'], '#000000', 0.3)); gr.bloc(1, 0, 16, 1, 1, 1, '#FFE58A')
    for q, (a, k) in enumerate([(-5, 7), (-6, 6), (-7, 5)]):
        gr.bloc(a, -1, k, 1, 2, 1, p['brume2'])
    construire(gr, 'mange')


def antre(p, rnd):
    """Antre : rochers en gradins, bouche noire tournée vers le joueur (+x), brume qui en sort."""
    gr = Grille()
    r = p['roche2']
    for k in range(7):
        o = 7 - k
        gr.bloc(-o, -o, k, 2 * o - 1, 2 * o, 1, r, 0.12, rnd)
    gr.creux(2, -2, 0, 6, 4, 4)
    gr.bloc(1, -2, 0, 1, 4, 4, p['gouffre'])
    gr.pose(2, -1, 2, p['oeil']); gr.pose(2, 1, 2, p['oeil'])
    for (a, b, k) in [(4, 0, 4), (5, -1, 5), (5, 1, 6), (6, 0, 7)]:
        gr.pose(a, b, k, p['brume2'])
    for (a, b) in [(-7, 5), (5, 6), (6, -6)]:
        gr.bloc(a, b, 0, 2, 2, 2, r)
    construire(gr, 'antre')
