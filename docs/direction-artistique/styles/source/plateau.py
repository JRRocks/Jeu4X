# Rend la scène témoin (ou la planche des pièces) dans un style donné.
# Usage : python plateau.py --style argile --moment jour|nuit|planche --sortie FICHIER.png [--echelle 0.5]
# Reprend les modèles de art/blender (sans rien y changer) ; chaque style change la palette,
# la matière, la forme (biseau, cubes, lissage), la lumière, le trait et la retouche finale (retouche.py).
import argparse
import math
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', '..', '..', '..', 'art', 'blender'))
sys.path.insert(0, ICI)
import bpy  # noqa: E402
import bmesh  # noqa: E402
from mathutils import Matrix, Vector  # noqa: E402
import lib  # noqa: E402
import modeles as M  # noqa: E402
from scene import TERRAIN, JOUR, NUIT  # noqa: E402
from styles import STYLES  # noqa: E402

T = 0.2
LARGEUR_VUE = 7.87          # largeur de l'écran en unités du monde (5,6 cases, comme sur la capture)


def placer(fn, c, r, dz=0.0):
    avant = set(bpy.context.scene.objects)
    fn()
    nouveaux = [ob for ob in bpy.context.scene.objects if ob not in avant]
    for ob in nouveaux:
        if ob.parent is None:
            ob.location.x += c
            ob.location.y -= r
            ob.location.z += dz
    return nouveaux


def palette(st, moment):
    p = dict(lib.PAL['jour'])
    p.update(st.get('pal', {}))
    if moment == 'nuit':
        p.update(st.get('pal_nuit', {}))
    return p


def lieu(p, quoi):
    if quoi[0] == 'capitale':
        return lambda: (M.ville(p, quoi[1], quoi[2], T), M.capitale(p, quoi[1], T))
    if quoi[0] == 'ville':
        return lambda: M.ville(p, quoi[1], quoi[2], T)
    if quoi[0] == 'village':
        return lambda: M.village(p, T)
    if quoi[0] == 'ruine':
        return lambda: M.ruine(p, T)
    if quoi[0] == 'antre':
        return lambda: M.antre(p, T)


MONSTRES = {'mist_prowler': M.rodeur, 'tide_howler': M.hurle_maree, 'glow_eater': M.mange_lueur}


def table(p, st, moment):
    """La table sous la carte : un grand plan de la couleur du style."""
    bm = bmesh.new()
    bmesh.ops.create_grid(bm, x_segments=1, y_segments=1, size=40)
    ob = lib.objet('table', bm, st['table_nuit' if moment == 'nuit' else 'table'])
    ob.location = (0, 0, -0.001)
    ob['table'] = True


def voile(c, r, couleur, alpha):
    """Voile des cases vues autrefois : une plaque sombre translucide posée sur la case."""
    bm = bmesh.new()
    bmesh.ops.create_grid(bm, x_segments=1, y_segments=1, size=0.5)
    ob = lib.objet('voile', bm, couleur)
    m = bpy.data.materials.new('voile')
    m.use_nodes = True
    b = m.node_tree.nodes.get('Principled BSDF')
    b.inputs['Base Color'].default_value = lib.rgb(couleur)
    b.inputs['Alpha'].default_value = alpha
    ob.data.materials[0] = m
    ob.location = (c, -r, T + 0.5)
    ob['voile'] = True


def construire(st, moment):
    p = palette(st, moment)
    sc = bpy.context.scene
    data = NUIT if moment == 'nuit' else JOUR
    table(p, st, moment)
    cx, cy = data['centre']
    for r in range(-10, 7):
        for c in range(-10, 7):
            # cases dans le champ de l'écran (marge d'une case)
            sx, sy = (c - r) - (cx - cy), (c + r) - (cx + cy)
            if abs(sx) > 6.8 or sy < -24 or sy > 24:
                continue
            t = TERRAIN.get(r, {}).get(c)
            vue = (c, r) in data['vues'] and t
            souvenir = (c, r) in data['souvenirs'] and t
            if not (vue or souvenir):
                for ob in placer(lambda: M.nuage(p, T), c, r):
                    ob['nuage'] = True
                continue
            placer((lambda t: lambda: M.terrain(p, t, T))(t), c, r)
            if (c, r) in data['lieux']:
                placer(lieu(p, data['lieux'][(c, r)]), c, r)
            if souvenir:
                voile(c, r, st.get('voile', '#0C1018'), 0.45)
                continue
            if (c, r) in data['unites']:
                k, u = data['unites'][(c, r)]
                placer((lambda k, u: lambda: (M.anneau(p, k, T), M.unite(p, k, u, T, 'trapu')))(k, u), c, r)
            if (c, r) in data['monstres']:
                placer((lambda f: lambda: f(p, T))(MONSTRES[data['monstres'][(c, r)]]), c, r)
    # lumières de nuit : feux des villes
    if moment == 'nuit':
        for (c, r), q in data['lieux'].items():
            if q[0] in ('capitale', 'ville') and (c, r) not in data['souvenirs']:
                feu(c, r, st.get('feu', '#FFB45A'), st.get('feu_force', 6.0))
    return p


def feu(c, r, couleur, force):
    li = bpy.data.lights.new('feu', 'POINT')
    li.color = lib.rgb(couleur)[:3]
    li.energy = force
    li.shadow_soft_size = 0.3
    ob = bpy.data.objects.new('feu', li)
    bpy.context.scene.collection.objects.link(ob)
    ob.location = (c, -r, T + 0.45)


def construire_planche(st):
    """Les pièces de près : 5 terrains ; une ville par clan, niveaux 1 et 3 ; une unité par clan ; un monstre et son antre."""
    p = palette(st, 'jour')
    table(p, st, 'jour')
    for i, t in enumerate('PFCME'):
        placer((lambda t: lambda: M.terrain(p, t, T))(t), i * 1.25, 0)
    for i, k in enumerate(lib.CLANS):
        for j, n in enumerate((1, 3)):
            placer((lambda k, n: lambda: (M.terrain(p, 'P', T), M.ville(p, k, n, T)))(k, n), (i * 2 + j) * 1.25 - 1.9, 1.6)
    unites = {'crocs': 'lancier', 'mur': 'pavois', 'veil': 'astronome', 'vents': 'cavalier'}
    for i, k in enumerate(lib.CLANS):
        placer((lambda k: lambda: (M.terrain(p, 'P', T), M.anneau(p, k, T), M.unite(p, k, unites[k], T, 'trapu')))(k), i * 1.25 - 1.9 + 3.2, 3.2)
    placer(lambda: (M.terrain(p, 'F', T), M.antre(p, T)), -1.9 + 0.2, 3.2)
    placer(lambda: (M.terrain(p, 'P', T), M.hurle_maree(p, T)), -1.9 + 1.45, 3.2)
    return p


# ---------- Styles : forme, matière, lumière, trait ----------
def formes(st):
    f = st.get('forme', {})
    for ob in list(bpy.context.scene.objects):
        if ob.type != 'MESH' or ob.get('table') or ob.get('voile'):
            continue
        if 'cubes' in f:
            d = max(ob.dimensions) or 1
            cote = f['cubes'] * (2.0 if ob.get('nuage') else 1.0)
            mo = ob.modifiers.new('cubes', 'REMESH')
            mo.mode = 'BLOCKS'
            prof = max(1, math.ceil(math.log2(d / cote)))
            mo.octree_depth = prof
            mo.scale = min(0.99, d / (cote * 2 ** prof))
            mo.use_remove_disconnected = False
        if 'biseau' in f and not ob.name.startswith('nuage'):
            mo = ob.modifiers.new('biseau', 'BEVEL')
            mo.width = f['biseau']
            mo.segments = f.get('segments', 2)
            mo.limit_method = 'ANGLE'
        if 'lisse' in f and not ob.name.startswith(('nuage', 'brume', 'touffe', 'feuille')) and len(ob.data.polygons) < 400:
            mo = ob.modifiers.new('lisse', 'SUBSURF')
            mo.levels = mo.render_levels = f['lisse']
        if 'cabosse' in f:
            tx = bpy.data.textures.get('cabosse') or bpy.data.textures.new('cabosse', 'CLOUDS')
            tx.noise_scale = 0.08
            mo = ob.modifiers.new('cabosse', 'DISPLACE')
            mo.texture = tx
            mo.strength = f['cabosse']
            mo.mid_level = 0.5
        if f.get('lisse_ombrage'):
            for poly in ob.data.polygons:
                poly.use_smooth = True


def matieres(st, moment):
    m = st.get('matiere', {})
    for mat in bpy.data.materials:
        if not mat.use_nodes or mat.name.startswith('lueur') or mat.name == 'voile':
            continue
        nt = mat.node_tree
        b = nt.nodes.get('Principled BSDF')
        if b is None:
            continue
        if 'rugosite' in m:
            b.inputs['Roughness'].default_value = m['rugosite']
        if 'brillant' in m:
            b.inputs['Specular IOR Level'].default_value = m['brillant']
        if 'lueur' in m:   # verre éclairé de l'intérieur (vitrail)
            b.inputs['Emission Color'].default_value = b.inputs['Base Color'].default_value
            b.inputs['Emission Strength'].default_value = m['lueur'] if moment == 'jour' else m.get('lueur_nuit', m['lueur'])
        if 'sss' in m:
            b.inputs['Subsurface Weight'].default_value = m['sss']
            b.inputs['Subsurface Radius'].default_value = (0.05, 0.03, 0.02)
            b.inputs['Subsurface Scale'].default_value = 0.05
        if 'grain' in m or 'veine' in m:
            bump = nt.nodes.new('ShaderNodeBump')
            bump.inputs['Strength'].default_value = m.get('relief', 0.25)
            co = nt.nodes.new('ShaderNodeTexCoord')
            if 'veine' in m:   # bois : veines le long de x
                tx = nt.nodes.new('ShaderNodeTexWave')
                tx.inputs['Scale'].default_value = m['veine']
                tx.inputs['Distortion'].default_value = 6
                tx.inputs['Detail'].default_value = 3
                mix = nt.nodes.new('ShaderNodeMix')
                mix.data_type = 'RGBA'
                mix.blend_type = 'MULTIPLY'
                mix.inputs['Factor'].default_value = m.get('veine_force', 0.18)
                mix.inputs['A'].default_value = b.inputs['Base Color'].default_value
                nt.links.new(tx.outputs['Color'], mix.inputs['B'])
                nt.links.new(mix.outputs['Result'], b.inputs['Base Color'])
            else:
                tx = nt.nodes.new('ShaderNodeTexNoise')
                tx.inputs['Scale'].default_value = m['grain']
                tx.inputs['Detail'].default_value = 8
            nt.links.new(co.outputs['Object'], tx.inputs['Vector'])
            nt.links.new(tx.outputs['Fac'], bump.inputs['Height'])
            nt.links.new(bump.outputs['Normal'], b.inputs['Normal'])


def lumiere(sc, cam, st, moment):
    L = st.get('lumiere_nuit' if moment == 'nuit' else 'lumiere', {})
    base = st.get('lumiere', {})
    sun = bpy.data.objects['soleil']
    d = L.get('dir', base.get('dir', (-0.35, -1.0, 1.55)))
    sun.rotation_euler = Vector(d).normalized().to_track_quat('Z', 'Y').to_euler()
    sun.data.energy = L.get('force', 3.6 if moment == 'jour' else 0.9)
    sun.data.color = lib.rgb(L.get('couleur', '#FFFFFF' if moment == 'jour' else '#9FB4FF'))[:3]
    sun.data.angle = math.radians(L.get('flou', 2))
    bg = sc.world.node_tree.nodes['Background']
    bg.inputs['Color'].default_value = lib.rgb(L.get('ciel', '#D1E0FF' if moment == 'jour' else '#26304F'))
    bg.inputs['Strength'].default_value = L.get('ciel_force', 0.95 if moment == 'jour' else 0.35)


def trait(sc, st, echelle=1.0, moment='jour'):
    t = st.get('trait')
    if not t:
        return
    sc.render.use_freestyle = True
    sc.render.line_thickness_mode = 'ABSOLUTE'
    sc.render.line_thickness = t.get('epaisseur', 1.5) * echelle
    vl = sc.view_layers[0]
    vl.use_freestyle = True
    fs = vl.freestyle_settings
    fs.crease_angle = math.radians(t.get('pli', 134))
    ls = fs.linesets[0] if fs.linesets else fs.linesets.new('trait')
    ls.select_by_visibility = True
    ls.select_silhouette = True
    ls.select_border = True
    ls.select_crease = t.get('plis', True)
    nuages = [ob for ob in sc.objects if ob.get('voile') or (ob.get('nuage') and not t.get('nuages'))]
    if nuages:   # pas de trait sur les nuages du brouillard : il les rendait sales
        col = bpy.data.collections.new('nuages')
        sc.collection.children.link(col)
        for ob in nuages:
            col.objects.link(ob)
        ls.select_by_collection = True
        ls.collection = col
        ls.collection_negation = 'EXCLUSIVE'
    style = ls.linestyle or bpy.data.linestyles.new('trait')
    ls.linestyle = style
    style.color = lib.rgb(t.get('couleur_nuit', t.get('couleur', '#1A1410')) if moment == 'nuit' else t.get('couleur', '#1A1410'))[:3]
    style.thickness = t.get('epaisseur', 1.5)
    if t.get('pinceau'):   # épaisseur qui varie selon la direction, comme un pinceau
        mo = style.thickness_modifiers.new('pinceau', 'CALLIGRAPHY')
        mo.thickness_min = t['epaisseur'] * 0.3
        mo.thickness_max = t['epaisseur'] * 1.8
        mo.orientation = math.radians(60)
    if t.get('tremble'):
        style.geometry_modifiers.new('tremble', 'PERLIN_NOISE_1D').amplitude = t['tremble']


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--style', required=True)
    ap.add_argument('--moment', default='jour')
    ap.add_argument('--sortie', required=True)
    ap.add_argument('--echelle', type=float, default=1.0)
    ap.add_argument('--echantillons', type=int, default=24)
    o = ap.parse_args(argv)
    st = STYLES[o.style]
    sc = lib.nouvelle_scene()
    cam = lib.regler(sc, 100, 'facettes', o.echantillons)
    sc.render.film_transparent = False
    sc.render.image_settings.color_mode = 'RGB'
    planche = o.moment == 'planche'
    if planche:
        W, H = 1600, 1000
        construire_planche(st)
        centre, larg = Vector((2.6, -1.7, T)), 9.2
    else:
        W, H = 1080, 2400
        data = NUIT if o.moment == 'nuit' else JOUR
        construire(st, o.moment)
        centre, larg = Vector((data['centre'][0], -data['centre'][1], T)), LARGEUR_VUE
    px = st.get('pixels')     # style pixel : rendu en basse définition, agrandi ensuite
    f = o.echelle / px if px else o.echelle
    sc.render.resolution_x, sc.render.resolution_y = round(W * f), round(H * f)
    cam.data.ortho_scale = larg
    cam.location = centre + Vector(cam['vue']) * 40
    cam.data.clip_end = 200
    formes(st)
    matieres(st, 'jour' if planche else o.moment)
    lumiere(sc, cam, st, 'jour' if planche else o.moment)
    trait(sc, st, o.echelle, 'jour' if planche else o.moment)
    if px:
        sc.cycles.filter_width = 0.01
    lib.rendre(o.sortie)
    import retouche
    retouche.appliquer(o.sortie, st, 'jour' if planche else o.moment)


main()
