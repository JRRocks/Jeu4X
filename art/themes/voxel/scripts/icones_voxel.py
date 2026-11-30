# Icônes de l'interface pour le thème Voxel : les modèles des icônes d'art/blender/icones.py, passés en voxels.
# Chaque icône est construite, puis « voxélisée » : une grille de cubes remplit ses formes (intérieur et parois
# fines), chaque cube prend la couleur de la face la plus proche. Mêmes noms qu'art/icones/, WebP sans perte.
#   python icones_voxel.py [--taille 96] [--cubes 22] [--seul nom] [--sortie DOSSIER]
import argparse
import json
import math
import os
import sys
import tempfile

ICI = os.path.dirname(os.path.abspath(__file__))
RACINE = os.path.abspath(os.path.join(ICI, '..', '..', '..', '..'))
sys.path.insert(0, os.path.join(RACINE, 'art', 'blender'))
sys.path.insert(0, ICI)
import bpy  # noqa: E402
from mathutils import Vector  # noqa: E402
from mathutils.bvhtree import BVHTree  # noqa: E402
import lib  # noqa: E402
import icones_d43  # noqa: E402  (icônes du jeu, plus celles des menus D-43)
ICONES = {n: v[0] for n, v in icones_d43.toutes().items()}
import voxel as V  # noqa: E402


def hexa(rgba_lin):
    def s(c):
        c = max(0.0, min(1.0, c))
        return c * 12.92 if c <= 0.0031308 else 1.055 * c ** (1 / 2.4) - 0.055
    return '#' + ''.join('%02X' % round(s(c) * 255) for c in rgba_lin[:3])


def couleur_matiere(m):
    if m is None or not m.use_nodes:
        return '#888888'
    b = m.node_tree.nodes.get('Principled BSDF')
    return hexa(b.inputs['Base Color'].default_value) if b else '#888888'


from mathutils import Matrix  # noqa: E402
ROT_INV = Matrix.Rotation(math.radians(-45), 4, 'Z')


def voxeliser(n_cubes):
    """Remplace les maillages de la scène par une seule grille de voxels."""
    dg = bpy.context.evaluated_depsgraph_get()
    tris, cols, verts = [], [], []
    obs = [o for o in bpy.context.scene.objects if o.type == 'MESH' and not o.is_shadow_catcher]
    for ob in obs:
        ev = ob.evaluated_get(dg)
        me = ev.to_mesh()
        mw = ROT_INV @ ob.matrix_world   # grille alignée sur le plan des pictogrammes (face au joueur)
        base = len(verts)
        verts += [mw @ v.co for v in me.vertices]
        mats = [couleur_matiere(s.material) for s in ob.material_slots] or ['#888888']
        for p in me.polygons:
            vs = list(p.vertices)
            for k in range(1, len(vs) - 1):
                tris.append((base + vs[0], base + vs[k], base + vs[k + 1]))
                cols.append(mats[min(p.material_index, len(mats) - 1)])
        ev.to_mesh_clear()
    for ob in obs:
        bpy.data.objects.remove(ob, do_unlink=True)
    if not tris:
        return
    arbre = BVHTree.FromPolygons(verts, tris, all_triangles=True)
    lo = Vector((min(v.x for v in verts), min(v.y for v in verts), min(v.z for v in verts)))
    hi = Vector((max(v.x for v in verts), max(v.y for v in verts), max(v.z for v in verts)))
    g = max(hi - lo) / n_cubes
    gr = V.Grille(g, g, lo.z, lo.x, lo.y)
    ni, nj, nk = [int(math.ceil((hi[a] - lo[a]) / g)) + 1 for a in range(3)]
    haut = Vector((0, 0, 1))
    import random
    rnd = random.Random(7)
    for i in range(ni):
        for j in range(nj):
            for k in range(nk):
                c = lo + Vector(((i + 0.5) * g, (j + 0.5) * g, (k + 0.5) * g))
                loc, nrm, idx, dist = arbre.find_nearest(c)
                if idx is None:
                    continue
                dedans = dist < g * 0.6   # coque des formes : l'intérieur, caché, reste vide
                if dedans:
                    gr.pose(i, j, k, V.varie(cols[idx], 0.06, rnd))
    ob = V.construire(gr, 'icone')
    if ob:
        ob.rotation_euler = (0, 0, math.radians(45))


def liseré(im, t):
    """Contour sombre léger, comme les icônes du jeu, pour se détacher sur un panneau clair ou sombre."""
    from PIL import Image, ImageFilter
    a = im.split()[3].point(lambda v: 255 if v > 40 else 0)
    r = max(1, t // 48)
    contour = a.filter(ImageFilter.MaxFilter(2 * r + 1)).point(lambda v: 120 if v else 0)
    fond = Image.new('RGBA', im.size, (17, 21, 42, 0))
    fond.putalpha(contour)
    fond.alpha_composite(im)
    return fond


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--taille', type=int, default=96)
    ap.add_argument('--cubes', type=int, default=20)
    ap.add_argument('--seul', default='')
    ap.add_argument('--sortie', default='')
    o = ap.parse_args(argv)
    from PIL import Image
    d = o.sortie or os.path.join(ICI, '..', 'icones', str(o.taille))
    os.makedirs(d, exist_ok=True)
    tmp = tempfile.mkdtemp()
    p = lib.PAL['jour']
    faits = []
    for nom, fn in ICONES.items():
        if o.seul and not any(s and s in nom for s in o.seul.split(',')):
            continue
        sc = lib.nouvelle_scene()
        V._MATS.clear()
        V.EMET.clear()
        cam = lib.regler(sc, o.taille, 'facettes', 32)
        sc.render.resolution_y = o.taille
        fn(p)
        voxeliser(o.cubes)
        lib.cadrer(cam, 0.88)
        png = os.path.join(tmp, nom + '.png')
        lib.rendre(png)
        im = liseré(Image.open(png).convert('RGBA'), o.taille)
        im.save(os.path.join(d, nom + '.webp'), 'WEBP', lossless=True, quality=100, method=6, exif=b'')
        faits.append(nom)
        print('ok', nom, flush=True)
    if not o.seul:
        with open(os.path.join(d, 'icones.json'), 'w', encoding='utf-8') as f:
            tout = icones_d43.toutes()
            json.dump({'theme': 'voxel', 'format': 'webp sans perte', 'taille': o.taille, 'icones': faits,
                       'noms': {n: tout[n][1] for n in faits}, 'se_lit_a_24dp': [n for n in faits if tout[n][2]],
                       'logos_de_specialite': __import__('icones_d48').LOGOS, 'ecarts': __import__('icones_d48').ECARTS}, f, ensure_ascii=False, indent=1)


main()
