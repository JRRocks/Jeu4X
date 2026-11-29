# Styles 3D de S6.2 (DB-001 pâte à modeler, DB-006 voxel, DB-008 faïence, DB-010 feutrine).
# Rendus Cycles sur processeur, fond transparent, même projection que le plateau (losange 2:1).
#   python blender3d.py DB-001 plateau_jour|plateau_nuit|pieces <dossier de sortie>
# La scène témoin vient de scene.json ; l'interface est posée ensuite par page.html (rendu.js).
import bpy, bmesh, json, math, os, random, sys
from mathutils import Vector, Matrix

ICI = os.path.dirname(os.path.abspath(__file__))
SCENE = json.load(open(os.path.join(ICI, 'scene.json'), encoding='utf-8'))

def hexc(h, a=1.0):
    h = h.lstrip('#'); c = [int(h[k:k + 2], 16) / 255 for k in (0, 2, 4)]
    # sRGB -> linéaire (Blender travaille en linéaire)
    c = [v / 12.92 if v <= 0.04045 else ((v + 0.055) / 1.055) ** 2.4 for v in c]
    return (c[0], c[1], c[2], a)

def mixh(a, b, t):
    A = [int(a.lstrip('#')[k:k + 2], 16) for k in (0, 2, 4)]; B = [int(b.lstrip('#')[k:k + 2], 16) for k in (0, 2, 4)]
    return '#' + ''.join('%02x' % round(x + (y - x) * t) for x, y in zip(A, B))

# ---------------------------------------------------------------- styles
STY = {
  'DB-001': dict(nom='Pâte à modeler', forme='argile', T=0.26, gap=0.035,
    col=dict(P='#9fd16a', F='#5fae5a', C='#f2b35c', M='#b7aed0', E='#3fa8e8', terre='#c9824e', terre2='#e8a866', tronc='#9a6440',
             feuille='#4fae4a', feuille2='#7cc95a', roche='#a89cc4', neige='#fbfaf6', tente='#f5e2bf', pierre='#ece0c8', mur='#fbf1dc',
             bois='#8a5a36', or_='#ffc83a', monture='#d6915a', peau='#ffd2b0', corne='#fff4dc', metal='#cfd6e0', plume='#ffffff',
             monstre='#6a6ad8', oeil='#d8ff4a', gouffre='#1a1424', nuage='#ffffff', ecume='#d8f2ff'),
    clan=dict(crocs=('#ee4433', '#b02a20'), mur=('#ffc61a', '#d08e00'), veil=('#4a5ce8', '#2a36a8'), vents=('#f6f3ec', '#a6b2b8', '#4ad0b8'))),
  'DB-006': dict(nom='Voxel', forme='voxel', T=0.25, gap=0.0,
    col=dict(P='#8cc65a', F='#4f9a4a', C='#e0a85a', M='#9a98b0', E='#3a8ad8', terre='#5a5f7e', terre2='#7d82a0', tronc='#7a4a2a',
             feuille='#3f8a3a', feuille2='#5aa84a', roche='#8a889e', neige='#f4f6fa', tente='#eadcbc', pierre='#d8d0c0', mur='#efe6d2',
             bois='#6a4428', or_='#ffcc33', monture='#b8784a', peau='#f2c49a', corne='#f4ecd8', metal='#c8d0d8', plume='#ffffff',
             monstre='#5a4ab8', oeil='#c8ff3a', gouffre='#141020', nuage='#ffffff', ecume='#cfe8ff'),
    clan=dict(crocs=('#e23a2a', '#9a2218'), mur=('#f6c21a', '#b88a00'), veil=('#3a4ed8', '#22308a'), vents=('#eef2f0', '#98a8a8', '#3ac0a8'))),
  'DB-008': dict(nom='Faïence', forme='faience', T=0.18, gap=0.05,
    col=dict(P='#86bf6e', F='#2f7f6a', C='#e2a95e', M='#aab6d4', E='#1f4fb0', terre='#f4f1e8', terre2='#2a4fa8', tronc='#6a4a3a',
             feuille='#2f7f6a', feuille2='#4fa58a', roche='#b8c2d8', neige='#ffffff', tente='#f8f4ea', pierre='#f4f0e6', mur='#fbf8f0',
             bois='#3a3550', or_='#e6b84a', monture='#f4efe4', peau='#f6e6d6', corne='#ffffff', metal='#e6b84a', plume='#ffffff',
             monstre='#2a3a9a', oeil='#e8ff6a', gouffre='#0e1430', nuage='#fbfbf8', ecume='#ffffff'),
    clan=dict(crocs=('#c8342a', '#8a1a14'), mur=('#f0b42a', '#b07a10'), veil=('#1f3aa0', '#14246a'), vents=('#fbf8f0', '#9ab0c0', '#3a9a8a'))),
  'DB-010': dict(nom='Feutrine', forme='feutre', T=0.16, gap=0.05,
    col=dict(P='#b2c47e', F='#6f8f5a', C='#dcae7a', M='#aaa2b8', E='#6f9cc8', terre='#a07a5e', terre2='#d6b08a', tronc='#8a6a50',
             feuille='#4f845a', feuille2='#77a866', roche='#9a94ac', neige='#f6f2ea', tente='#f0e2c8', pierre='#e6dccc', mur='#f4ecdc',
             bois='#7a5a44', or_='#f0c050', monture='#c89a70', peau='#f4ccb0', corne='#f6efe0', metal='#c8ccd4', plume='#ffffff',
             monstre='#6a68b0', oeil='#e6ff7a', gouffre='#241c30', nuage='#f8f6f2', ecume='#e8f4ff'),
    clan=dict(crocs=('#d8483a', '#a03026'), mur=('#f0be3a', '#c08e1a'), veil=('#4a5cc0', '#2e3a86'), vents=('#f4f0e6', '#a8b0b0', '#5cbcaa'))),
}

# ---------------------------------------------------------------- matériaux
MATS = {}
def mat(nom_col, hexa, kind='base'):
    S = CUR
    key = (hexa, kind)
    if key in MATS: return MATS[key]
    m = bpy.data.materials.new('m%d' % len(MATS)); m.use_nodes = True
    nt = m.node_tree; b = nt.nodes['Principled BSDF']
    b.inputs['Base Color'].default_value = hexc(hexa)
    f = S['forme']
    def bump(scale, strength, detail=3, kind_tex='noise'):
        tex = nt.nodes.new('ShaderNodeTexNoise' if kind_tex == 'noise' else 'ShaderNodeTexVoronoi')
        tex.inputs['Scale'].default_value = scale
        if kind_tex == 'noise': tex.inputs['Detail'].default_value = detail
        bp = nt.nodes.new('ShaderNodeBump'); bp.inputs['Strength'].default_value = strength
        nt.links.new(tex.outputs[0 if kind_tex == 'noise' else 'Distance'], bp.inputs['Height'])
        nt.links.new(bp.outputs['Normal'], b.inputs['Normal'])
    if kind == 'emit':
        b.inputs['Emission Color'].default_value = hexc(hexa); b.inputs['Emission Strength'].default_value = 6.0
    elif f == 'argile':
        b.inputs['Roughness'].default_value = 0.42
        b.inputs['Specular IOR Level'].default_value = 0.35
        b.inputs['Subsurface Weight'].default_value = 0.08
        bump(14, 0.32, 4)
    elif f == 'voxel':
        b.inputs['Roughness'].default_value = 0.85
    elif f == 'faience':
        b.inputs['Roughness'].default_value = 0.12
        b.inputs['Coat Weight'].default_value = 0.8
        b.inputs['Coat Roughness'].default_value = 0.04
        if kind == 'or':
            b.inputs['Metallic'].default_value = 1.0; b.inputs['Roughness'].default_value = 0.25
    elif f == 'feutre':
        b.inputs['Roughness'].default_value = 1.0
        b.inputs['Specular IOR Level'].default_value = 0.1
        b.inputs['Sheen Weight'].default_value = 1.0
        b.inputs['Sheen Roughness'].default_value = 0.45
        b.inputs['Sheen Tint'].default_value = (1, 1, 1, 1)
        bump(420, 0.35, 6)
    if kind == 'eau' and f in ('argile', 'faience'):
        b.inputs['Roughness'].default_value = 0.08 if f == 'argile' else 0.05
        if f == 'argile': b.inputs['Coat Weight'].default_value = 0.6
    MATS[key] = m
    return m

# ---------------------------------------------------------------- création d'objets
# coordonnées du jeu (i, j, z) -> Blender (x=j, y=i, z)
def W(i, j, z=0.0): return Vector((j, i, z))

def objet(bm, m, nom='o', lisse=False, mods=True):
    me = bpy.data.meshes.new(nom); bm.to_mesh(me); bm.free()
    if lisse:
        for p in me.polygons: p.use_smooth = True
    ob = bpy.data.objects.new(nom, me); bpy.context.collection.objects.link(ob)
    ob.data.materials.append(m)
    f = CUR['forme']
    if mods and f == 'argile' and lisse != 'non':
        bv = ob.modifiers.new('b', 'BEVEL'); bv.width = 0.03; bv.segments = 3; bv.limit_method = 'ANGLE'
        for p in me.polygons: p.use_smooth = True
    if mods and f == 'feutre' and lisse != 'non':
        bv = ob.modifiers.new('b', 'BEVEL'); bv.width = 0.025; bv.segments = 4; bv.limit_method = 'ANGLE'
        for p in me.polygons: p.use_smooth = True
    if mods and f == 'faience' and lisse != 'non':
        bv = ob.modifiers.new('b', 'BEVEL'); bv.width = 0.012; bv.segments = 3; bv.limit_method = 'ANGLE'
        for p in me.polygons: p.use_smooth = True
    return ob

def box(i, j, z, si, sj, sz, col, kind='base', lisse=False):
    bm = bmesh.new(); bmesh.ops.create_cube(bm, size=1.0)
    bmesh.ops.scale(bm, vec=(sj, si, sz), verts=bm.verts)
    bmesh.ops.translate(bm, vec=W(i, j, z + sz / 2), verts=bm.verts)
    return objet(bm, mat(None, col, kind), 'box', lisse)

def cyl(i, j, z0, z1, r0, r1, col, seg=16, kind='base', lisse=True, rot=0.0):
    bm = bmesh.new()
    bmesh.ops.create_cone(bm, cap_ends=True, cap_tris=False, segments=seg, radius1=r0, radius2=max(r1, 0.0001), depth=z1 - z0)
    if rot: bmesh.ops.rotate(bm, verts=bm.verts, cent=(0, 0, 0), matrix=Matrix.Rotation(rot, 3, 'Z'))
    bmesh.ops.translate(bm, vec=W(i, j, (z0 + z1) / 2), verts=bm.verts)
    return objet(bm, mat(None, col, kind), 'cyl', lisse)

def ball(i, j, z, ri, rj, rz, col, kind='base', seg=24):
    bm = bmesh.new(); bmesh.ops.create_uvsphere(bm, u_segments=seg, v_segments=seg // 2, radius=1.0)
    bmesh.ops.scale(bm, vec=(rj, ri, rz), verts=bm.verts); bmesh.ops.translate(bm, vec=W(i, j, z), verts=bm.verts)
    ob = objet(bm, mat(None, col, kind), 'ball', True, mods=False)
    if CUR['forme'] == 'feutre' or CUR['forme'] == 'argile':
        pass
    return ob

def gable(i, j, z, si, sj, h, col, axe='j'):
    # toit à deux pans ; faîte le long de j (axe='j') ou de i
    bm = bmesh.new()
    a, b = si / 2, sj / 2
    if axe == 'j':
        P = [W(i - a, j - b, z), W(i + a, j - b, z), W(i + a, j + b, z), W(i - a, j + b, z), W(i, j - b, z + h), W(i, j + b, z + h)]
        V = [bm.verts.new(p) for p in P]
        for f in ([V[0], V[1], V[4]], [V[2], V[3], V[5]], [V[1], V[2], V[5], V[4]], [V[3], V[0], V[4], V[5]], [V[0], V[3], V[2], V[1]]): bm.faces.new(f)
    else:
        P = [W(i - a, j - b, z), W(i + a, j - b, z), W(i + a, j + b, z), W(i - a, j + b, z), W(i - a, j, z + h), W(i + a, j, z + h)]
        V = [bm.verts.new(p) for p in P]
        for f in ([V[0], V[3], V[4]], [V[1], V[2], V[5]], [V[0], V[1], V[5], V[4]], [V[2], V[3], V[4], V[5]], [V[0], V[3], V[2], V[1]]): bm.faces.new(f)
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    return objet(bm, mat(None, col), 'toit', False)

def tige(i0, j0, z0, i1, j1, z1, r, col):
    a, b = W(i0, j0, z0), W(i1, j1, z1); d = b - a
    bm = bmesh.new(); bmesh.ops.create_cone(bm, cap_ends=True, segments=8, radius1=r, radius2=r, depth=d.length)
    q = Vector((0, 0, 1)).rotation_difference(d.normalized())
    bmesh.ops.rotate(bm, verts=bm.verts, cent=(0, 0, 0), matrix=q.to_matrix())
    bmesh.ops.translate(bm, vec=(a + b) / 2, verts=bm.verts)
    return objet(bm, mat(None, col), 'tige', True, mods=False)

# ---------------------------------------------------------------- voxels
VOX = {}
def vox(i, j, z, s, col):
    # un cube de côté s, rangé par couleur ; fusionné en un seul maillage par couleur à la fin
    VOX.setdefault(col, []).append((i, j, z, s))
def vox_finir():
    for col, L in VOX.items():
        bm = bmesh.new()
        for (i, j, z, s) in L:
            r = bmesh.ops.create_cube(bm, size=s)
            bmesh.ops.translate(bm, vec=W(i, j, z + s / 2), verts=r['verts'])
        ob = objet(bm, mat(None, col), 'vox', False, mods=False)
        if col not in ('#ffffff', '#8a92c0'):
            bv = ob.modifiers.new('b', 'BEVEL'); bv.width = 0.006; bv.segments = 1
    VOX.clear()
def vbox(i, j, z, ni, nj, nz, s, col, jit=0.0, R=None):
    for a in range(ni):
        for b in range(nj):
            for c in range(nz):
                cc = col if not jit else mixh(col, '#ffffff' if R.random() > 0.5 else '#000000', R.random() * jit)
                vox(i + (a - (ni - 1) / 2) * s, j + (b - (nj - 1) / 2) * s, z + c * s, s, cc)

# ---------------------------------------------------------------- modèles
def C(n): return CUR['col'][n]

def slab(i, j, t, top, R, fog=False):
    S = CUR; T = S['T']; g = S['gap']; f = S['forme']
    if f == 'voxel':
        n = 6; s = 1.0 / n
        for a in range(n):
            for b in range(n):
                ii, jj = i + (a - 2.5) * s, j + (b - 2.5) * s
                vox(ii, jj, -3 * s, s, mixh(C('terre'), '#000000', R.random() * 0.12))
                vox(ii, jj, -2 * s, s, mixh(C('terre2'), '#000000', R.random() * 0.1))
                if t == 'E': vox(ii, jj, -s - 0.05, s, mixh(top, '#ffffff', R.random() * 0.12))
                else: vox(ii, jj, -s, s, mixh(top, '#ffffff' if R.random() > 0.5 else '#000000', R.random() * 0.1))
        return
    sz = 1 - g
    if f == 'faience':
        box(i, j, -T, sz, sz, T * 0.4, C('terre'), lisse=True)
        box(i, j, -T * 0.6, sz * 0.995, sz * 0.995, T * 0.35, C('terre2'), lisse=True)
        box(i, j, -T * 0.25, sz, sz, T * 0.25 - (0.04 if t == 'E' else 0), top, 'eau' if t == 'E' else 'base', lisse=True)
        return
    box(i, j, -T, sz, sz, T * 0.55, C('terre'), lisse=True)
    if t == 'E' or f == 'feutre':
        box(i, j, -T * 0.45, sz, sz, T * 0.45 - (0.05 if t == 'E' else 0), top, 'eau' if t == 'E' else 'base', lisse=True)
    else:
        box(i, j, -T * 0.45, sz, sz, T * 0.45 - 0.09, C('terre2'), lisse=True)
        box(i, j, -0.09, sz * 0.99, sz * 0.99, 0.09, top, lisse=True)
    if f == 'feutre':  # points de couture autour du dessus
        n = 9; z = -0.004 if t != 'E' else -0.054
        for q in range(n):
            u = -0.42 + q * 0.84 / (n - 1)
            for (a, b, si, sj) in ((u, -0.42, 0.05, 0.012), (u, 0.42, 0.05, 0.012), (-0.42, u, 0.012, 0.05), (0.42, u, 0.012, 0.05)):
                box(i + a, j + b, z, si, sj, 0.012, '#fbf6ea', lisse='non')

def tree(i, j, s, R):
    f = CUR['forme']
    if f == 'voxel':
        vs = 1 / 12
        vbox(i, j, 0, 1, 1, 2, vs, C('tronc'))
        for c, n in ((2, 3), (3, 3), (4, 2), (5, 1)):
            vbox(i, j, c * vs, n, n, 1, vs, C('feuille') if c % 2 else C('feuille2'), 0.15, R)
        return
    cyl(i, j, 0, 0.12 * s, 0.035 * s, 0.03 * s, C('tronc'), 8)
    if f == 'feutre':
        for q, (z, r) in enumerate(((0.1, 0.14), (0.18, 0.11), (0.26, 0.075), (0.33, 0.04))):
            cyl(i, j, z * s, z * s + 0.06 * s, r * s, r * s * 0.85, C('feuille') if q % 2 == 0 else C('feuille2'), 20)
    elif f == 'argile':
        ball(i, j, 0.2 * s, 0.12 * s, 0.12 * s, 0.13 * s, C('feuille'))
        ball(i + 0.03, j - 0.03, 0.3 * s, 0.08 * s, 0.08 * s, 0.08 * s, C('feuille2'))
    else:
        cyl(i, j, 0.08 * s, 0.36 * s, 0.13 * s, 0.0, C('feuille'), 12)
        cyl(i, j, 0.22 * s, 0.46 * s, 0.1 * s, 0.0, C('feuille2'), 12)

def forest(i, j, R, peu=False):
    pts = [(-0.22, -0.2), (0.2, -0.22), (0, 0.02), (-0.24, 0.2), (0.22, 0.18), (0.02, 0.3), (0.3, -0.02)]
    if peu: pts = [(0.3, 0.28), (-0.3, 0.32)]
    for a, b in pts: tree(i + a + (R.random() - 0.5) * 0.06, j + b + (R.random() - 0.5) * 0.06, 0.9 + R.random() * 0.35, R)

def hill(i, j, R):
    f = CUR['forme']
    for a, b, r, h in ((0.12, -0.12, 0.3, 0.16), (-0.16, 0.12, 0.24, 0.12)):
        if f == 'voxel':
            vs = 1 / 12
            for c in range(3): vbox(i + a, j + b, c * vs, 5 - 2 * c, 5 - 2 * c, 1, vs, mixh(C('C'), '#000000', 0.05 * c + 0.06), 0.1, R)
        elif f == 'faience' or f == 'feutre' or f == 'argile':
            ball(i + a, j + b, 0, r, r, h * 1.1, mixh(C('C'), '#000000', 0.08))

def mountain(i, j, R):
    f = CUR['forme']
    for a, b, r, h in ((0.15, 0.12, 0.2, 0.42), (-0.12, -0.08, 0.24, 0.62), (0.18, -0.2, 0.15, 0.3)):
        if f == 'voxel':
            vs = 1 / 12; n = int(r / vs * 2) | 1; c = 0
            while n > 0:
                col = C('neige') if c * vs > h * 0.65 else mixh(C('roche'), '#000000', R.random() * 0.1)
                vbox(i + a, j + b, c * vs, n, n, 2, vs, col); n -= 2; c += 2
        elif f == 'feutre':
            ball(i + a, j + b, 0, r, r, h * 0.9, C('roche')); ball(i + a, j + b, h * 0.62, r * 0.42, r * 0.42, h * 0.3, C('neige'))
        else:
            seg = 6 if f == 'faience' else (7 if f == 'argile' else 16)
            cyl(i + a, j + b, 0, h, r, 0.0, C('roche'), seg, lisse=(f != 'faience'), rot=R.random())
            cyl(i + a, j + b, h * 0.62, h + 0.004, r * 0.38 + 0.005, 0.0, C('neige'), seg, lisse=(f != 'faience'), rot=0)

def waves(i, j, R):
    f = CUR['forme']
    if f == 'voxel': return
    for a, b in ((-0.15, -0.1), (0.12, 0.16), (0.2, -0.18)):
        box(i + a, j + b, -0.05, 0.03, 0.14, 0.012, C('ecume'), lisse=True)

def house(i, j, s, wall, roof, axe):
    f = CUR['forme']
    w, d, h = 0.24 * s, 0.2 * s, 0.15 * s
    si, sj = (w, d) if axe == 'i' else (d, w)
    if f == 'voxel':
        vs = 1 / 24
        ni, nj = round(si / vs), round(sj / vs)
        vbox(i, j, 0, ni, nj, 3, vs, wall)
        for c in range(4):
            if axe == 'i': vbox(i, j, (3 + c) * vs, ni, max(nj - 2 * c, 1), 1, vs, roof)
            else: vbox(i, j, (3 + c) * vs, max(ni - 2 * c, 1), nj, 1, vs, roof)
        return
    box(i, j, 0, si, sj, h, wall)
    gable(i, j, h, si * 1.15, sj * 1.15, 0.13 * s, roof, 'i' if axe == 'i' else 'j')

def village(i, j, R):
    f = CUR['forme']
    for a, b, s in ((0.1, -0.08, 1), (-0.1, 0.1, 0.8)):
        if f == 'voxel':
            vs = 1 / 24
            for c in range(7): vbox(i + a, j + b, c * vs, max(7 - c, 1), max(7 - c, 1), 1, vs, C('tente'))
        else: cyl(i + a, j + b, 0, 0.3 * s, 0.14 * s, 0.0, C('tente'), 10 if f != 'faience' else 8)

def ruine(i, j, R):
    f = CUR['forme']
    for a, b, h in ((0.12, -0.1, 0.32), (-0.08, 0.12, 0.18), (0.15, 0.16, 0.1)):
        if f == 'voxel': vbox(i + a, j + b, 0, 2, 2, int(h * 24), 1 / 24, C('pierre'))
        else: cyl(i + a, j + b, 0, h, 0.05, 0.05, C('pierre'), 12)
    box(i - 0.15, j - 0.12, 0, 0.22, 0.07, 0.05, C('pierre'))

def city(i, j, clan, taille, cap, R):
    cc = CUR['clan'][clan]; roof = cc[2] if len(cc) > 2 else cc[0]
    spots = [(0.12, -0.12, 'j'), (-0.12, 0.12, 'i'), (0.16, 0.18, 'j'), (-0.2, -0.16, 'i'), (0.0, 0.0, 'j')]
    n = min(5, 1 + taille)
    for q in range(n):
        a, b, axe = spots[q]; house(i + a, j + b, 1.25 if q == 4 else 1, C('mur'), roof, axe)
    if taille >= 3:
        if CUR['forme'] == 'voxel':
            vbox(i + 0.25, j - 0.25, 0, 3, 3, 9, 1 / 24, C('mur')); vbox(i + 0.25, j - 0.25, 9 / 24, 3, 3, 2, 1 / 24, roof)
        else:
            cyl(i + 0.25, j - 0.25, 0, 0.38, 0.07, 0.07, C('mur'), 12); cyl(i + 0.25, j - 0.25, 0.38, 0.52, 0.1, 0.0, roof, 12)
    tige(i - 0.3, j - 0.05, 0, i - 0.3, j - 0.05, 0.5, 0.012, C('bois'))
    box(i - 0.3, j + 0.03, 0.39, 0.012, 0.16, 0.1, cc[0], lisse=False)
    if cap: ball(i - 0.3, j - 0.05, 0.53, 0.04, 0.04, 0.04, C('or_'), 'or')
    if MOMENT == 'nuit':
        L = bpy.data.lights.new('l', 'POINT'); L.energy = 30 + 10 * taille; L.color = (1.0, 0.7, 0.35); L.shadow_soft_size = 0.2
        o = bpy.data.objects.new('l', L); o.location = W(i, j, 0.45); bpy.context.collection.objects.link(o)

def unit(i, j, clan, typ, R):
    f = CUR['forme']; c, d = CUR['clan'][clan][0], CUR['clan'][clan][1]; k = 1.35
    u = lambda v: v * k
    # anneau du clan
    if f == 'voxel':
        for q in range(16):
            t = q / 16 * 2 * math.pi; vox(i + math.cos(t) * u(0.21), j + math.sin(t) * u(0.21), 0, 1 / 24, c)
    else:
        bm = bmesh.new(); bmesh.ops.create_circle(bm, cap_ends=False, segments=32, radius=u(0.24))
        ring = objet(bm, mat(None, c), 'anneau', False, mods=False); ring.location = W(i, j, 0.006)
        sol = ring.modifiers.new('s', 'SOLIDIFY'); sol.thickness = 0.012
        sk = ring.modifiers.new('w', 'WIREFRAME'); sk.thickness = 0.035
    z0 = 0; bi = i
    if f == 'voxel':
        vs = 1 / 17
        if typ == 'cavalier':
            m = C('monture'); vbox(i, j, 0, 1, 1, 2, vs, m); vbox(i + 4 * vs, j, 0, 1, 1, 2, vs, m); vbox(i + 2 * vs, j, 2 * vs, 7, 3, 2, vs, m); vbox(i - 3 * vs, j, 3 * vs, 2, 2, 3, vs, m)
            z0 = 4 * vs
        vbox(i, j, z0, 4, 4, 1, vs, d); vbox(i, j, z0 + vs, 4, 4, 3, vs, c); vbox(i, j, z0 + 4 * vs, 4, 4, 1, vs, d)
        vbox(i, j, z0 + 5 * vs, 3, 3, 3, vs, C('peau'))
        hz = z0 + 8 * vs
        if clan == 'crocs': vbox(i, j, hz, 4, 4, 1, vs, d); vox(i, j - 2.5 * vs, hz, vs, C('corne')); vox(i, j + 2.5 * vs, hz, vs, C('corne')); vox(i, j - 2.5 * vs, hz + vs, vs, C('corne')); vox(i, j + 2.5 * vs, hz + vs, vs, C('corne'))
        if clan == 'mur': vbox(i, j, hz, 5, 5, 2, vs, d); vox(i, j, hz + 2 * vs, vs, C('metal'))
        if clan == 'veil':
            for q in range(4): vbox(i, j, hz + q * vs, max(5 - 2 * q, 1), max(5 - 2 * q, 1), 1, vs, d)
            vox(i, j, hz + 4 * vs, vs, C('or_'))
        if clan == 'vents': vbox(i, j, hz, 4, 4, 1, vs, d); vbox(i + vs, j, hz + vs, 1, 1, 4, vs, C('plume'))
        if typ in ('lancier', 'cavalier'):
            for q in range(14): vox(i, j + 4 * vs, z0 + q * vs, vs * 0.7, C('bois'))
            vox(i, j + 4 * vs, z0 + 14 * vs, vs, C('metal'))
        if typ == 'archer':
            for q in range(9): vox(i, j + 4 * vs + (1 if 2 < q < 6 else 0) * vs, z0 + (q + 1) * vs, vs * 0.8, C('bois'))
        if typ == 'pavois': vbox(i - 3 * vs, j, vs, 1, 6, 7, vs, d)
        return
    if typ == 'cavalier':
        m = C('monture')
        for a, b in ((0.11, -0.05), (0.11, 0.05), (-0.1, -0.05), (-0.1, 0.05)): box(i + u(a), j + u(b), 0, u(0.05), u(0.05), u(0.1), m)
        box(i, j, u(0.1), u(0.34), u(0.15), u(0.12), m, lisse=True)
        box(i - u(0.2), j, u(0.16), u(0.1), u(0.1), u(0.14), m, lisse=True)
        box(i - u(0.26), j, u(0.22), u(0.06), u(0.08), u(0.06), m, lisse=True)
        z0 = u(0.22); bi = i + u(0.03)
        cyl(bi, j, z0, z0 + u(0.18), u(0.1), u(0.08), c, 16)
        hz = z0 + u(0.18)
    else:
        cyl(i, j, 0, u(0.06), u(0.15), u(0.15), d, 20)
        cyl(i, j, u(0.06), u(0.26), u(0.15), u(0.1), c, 20)
        cyl(i, j, u(0.26), u(0.29), u(0.11), u(0.11), d, 20)
        hz = u(0.29)
    ball(bi, j, hz + u(0.075), u(0.085), u(0.085), u(0.085), C('peau'))
    z = hz + u(0.1)
    if clan == 'crocs':
        cyl(bi, j, z - u(0.01), z + u(0.05), u(0.09), u(0.07), d, 16)
        cyl(bi + u(0.01), j - u(0.08), z + u(0.03), z + u(0.14), u(0.025), 0.0, C('corne'), 8)
        cyl(bi + u(0.01), j + u(0.08), z + u(0.03), z + u(0.14), u(0.025), 0.0, C('corne'), 8)
    if clan == 'mur': box(bi, j, z - u(0.02), u(0.19), u(0.19), u(0.07), d, lisse=True); box(bi, j, z + u(0.05), u(0.07), u(0.07), u(0.05), C('metal'))
    if clan == 'veil':
        cyl(bi, j, z - u(0.01), z + u(0.015), u(0.13), u(0.13), d, 20); cyl(bi, j, z + u(0.015), z + u(0.235), u(0.08), 0.0, d, 16)
        ball(bi, j, z + u(0.25), u(0.03), u(0.03), u(0.03), C('or_'), 'or')
    if clan == 'vents': cyl(bi, j, z - u(0.01), z + u(0.04), u(0.095), u(0.085), d, 16); box(bi + u(0.04), j, z, u(0.02), u(0.03), u(0.2), C('plume'))
    wj = j + u(0.17)
    if typ in ('lancier', 'cavalier'):
        tige(bi - u(0.02), wj, z0, bi - u(0.02), wj, z0 + u(0.58), u(0.013), C('bois'))
        cyl(bi - u(0.02), wj, z0 + u(0.58), z0 + u(0.68), u(0.035), 0.0, C('metal'), 4, kind='or' if CUR['forme'] == 'faience' else 'base')
    if typ == 'archer':
        tige(bi - u(0.03), wj, u(0.06), bi - u(0.03), wj + u(0.05), u(0.26), u(0.015), C('bois'))
        tige(bi - u(0.03), wj + u(0.05), u(0.26), bi - u(0.03), wj, u(0.46), u(0.015), C('bois'))
    if typ == 'pavois':
        box(i - u(0.185), j, u(0.02), u(0.03), u(0.26), u(0.32), d, lisse=True); box(i - u(0.205), j, u(0.14), u(0.02), u(0.07), u(0.07), C('metal'))

def monster(i, j, R):
    f = CUR['forme']; c = C('monstre'); e = C('oeil')
    ce = mixh(c, '#ffffff', 0.35)
    if f == 'voxel':
        vs = 1 / 20
        vbox(i, j, 3 * vs, 8, 4, 3, vs, c, 0.2, R); vbox(i - 5 * vs, j, 5 * vs, 3, 3, 3, vs, c, 0.2, R)
        for a, b in ((2, -1), (2, 1), (-2, -1), (-2, 1)): vbox(i + a * vs, j + b * vs, 0, 1, 1, 3, vs, c)
        vox(i - 6.5 * vs, j - vs, 6.5 * vs, vs * 0.8, e); vox(i - 6.5 * vs, j + vs, 6.5 * vs, vs * 0.8, e)
        vox(i - 5 * vs, j - vs, 8 * vs, vs, c); vox(i - 5 * vs, j + vs, 8 * vs, vs, c)
        for q in range(4): vox(i + (5 + q) * vs, j + (q % 2) * vs, (5 + q) * vs, vs * (1 - q * 0.15), ce)
        if f == 'voxel':
            bm = bmesh.new(); bmesh.ops.create_cube(bm, size=1)
        for (a, b) in ((-6.5, -1), (-6.5, 1)):
            ball(i + a * vs - 0.02, j + b * vs, 6.5 * vs, 0.025, 0.025, 0.025, e, 'emit')
        return
    for a, b in ((0.16, -0.08), (0.16, 0.1), (-0.12, -0.1), (-0.12, 0.08)): tige(i + a, j + b, 0, i + a * 0.8, j + b * 0.8, 0.2, 0.035, c)
    ball(i + 0.36, j + 0.1, 0.32, 0.07, 0.07, 0.07, ce); ball(i + 0.3, j + 0.06, 0.27, 0.09, 0.09, 0.09, ce)
    ball(i + 0.16, j + 0.02, 0.24, 0.14, 0.13, 0.12, c); ball(i, j, 0.25, 0.15, 0.14, 0.13, c); ball(i - 0.16, j - 0.02, 0.32, 0.12, 0.11, 0.11, c)
    cyl(i - 0.16, j - 0.1, 0.38, 0.52, 0.04, 0.0, c, 8); cyl(i - 0.2, j + 0.02, 0.38, 0.52, 0.04, 0.0, c, 8)
    ball(i - 0.27, j - 0.06, 0.29, 0.08, 0.07, 0.065, c)
    ball(i - 0.33, j - 0.1, 0.32, 0.028, 0.028, 0.028, e, 'emit'); ball(i - 0.34, j - 0.01, 0.32, 0.028, 0.028, 0.028, e, 'emit')
    L = bpy.data.lights.new('m', 'POINT'); L.energy = 6; L.color = hexc(e)[:3]; o = bpy.data.objects.new('m', L); o.location = W(i - 0.45, j - 0.05, 0.35); bpy.context.collection.objects.link(o)

def antre(i, j, R):
    f = CUR['forme']; r2 = mixh(C('roche'), '#000000', 0.15)
    if f == 'voxel':
        vs = 1 / 16
        for c in range(6): vbox(i + 0.1, j + 0.08, c * vs, max(9 - c * 1.5, 1).__round__(), max(9 - c * 1.5, 1).__round__(), 1, vs, r2, 0.15, R)
        vbox(i - 0.17, j - 0.04, 0, 1, 3, 3, vs, C('gouffre'))
        vox(i - 0.2, j - 0.07, 0.1, vs * 0.6, C('oeil')); vox(i - 0.2, j - 0.01, 0.1, vs * 0.6, C('oeil'))
        return
    cyl(i + 0.12, j + 0.08, 0, 0.42, 0.3, 0.0, r2, 6 if f != 'feutre' else 12, lisse=(f != 'faience'), rot=0.4)
    cyl(i - 0.12, j + 0.22, 0, 0.24, 0.17, 0.0, r2, 5 if f != 'feutre' else 12, rot=1)
    cyl(i + 0.2, j - 0.22, 0, 0.2, 0.14, 0.0, r2, 5 if f != 'feutre' else 12, rot=2)
    ball(i - 0.12, j - 0.02, 0.0, 0.03, 0.14, 0.18, C('gouffre'))
    ball(i - 0.15, j - 0.07, 0.1, 0.02, 0.02, 0.02, C('oeil'), 'emit'); ball(i - 0.15, j + 0.03, 0.1, 0.02, 0.02, 0.02, C('oeil'), 'emit')

def cloud(i, j, R):
    f = CUR['forme']; col = C('nuage') if MOMENT == 'jour' else '#8a92c0'
    if f == 'voxel':
        vs = 1 / 10
        for (a, b, n, z) in ((0, 0, 7, 0.02), (0.05, 0.05, 5, 0.12), (-0.1, -0.05, 3, 0.22), (0.1, 0.1, 2, 0.22)):
            vbox(i + a, j + b, z, n, n, 1, vs, col)
        return
    for a, b, r, z in ((0.12, 0.12, 0.17, 0.12), (-0.12, 0.1, 0.15, 0.1), (0.08, -0.14, 0.16, 0.11), (-0.1, -0.12, 0.15, 0.14), (0, 0, 0.2, 0.2)):
        ball(i + a, j + b, z, r, r, r * 0.85, col)

def tuft(i, j, R):
    f = CUR['forme']
    for q in range(4):
        a, b = (R.random() - 0.5) * 0.7, (R.random() - 0.5) * 0.7
        if f == 'voxel': vox(i + a, j + b, 0, 1 / 24, mixh(C('P'), '#000000', 0.2))
        elif f == 'feutre': ball(i + a, j + b, 0.01, 0.025, 0.025, 0.02, mixh(C('P'), '#ffffff', 0.25))
        else: cyl(i + a, j + b, 0, 0.06, 0.025, 0.0, mixh(C('P'), '#000000', 0.15), 4, lisse=False)

# ---------------------------------------------------------------- scène
def construire(moment):
    D = SCENE[moment]; R = random.Random(42); T = SCENE['terrain']
    if 'visibles' in D: vis = set(D['visibles'])
    else: vis = {'%d,%d' % (i, j) for i in range(8) for j in range(8)} - set(D.get('cachees', []))
    lieux = {l['case']: l for l in D.get('lieux', [])}
    for i in range(8):
        for j in range(8):
            t = T[i][j]; k = '%d,%d' % (i, j)
            if k not in vis:
                slab(i, j, 'P', mixh(C('nuage'), '#9fb0c8', 0.3) if moment == 'jour' else '#5a628f', R); cloud(i, j, R); continue
            slab(i, j, t, C(t), R)
            l = lieux.get(k)
            if t == 'F': forest(i, j, R, peu=bool(l and l['type'] == 'ruine')) if not (l and l['type'] == 'ville') else None
            if t == 'C' and not l: hill(i, j, R)
            if t == 'M': mountain(i, j, R)
            if t == 'E': waves(i, j, R)
            if t == 'P' and not l: tuft(i, j, R)
    for k, l in lieux.items():
        if k not in vis: continue
        i, j = map(int, k.split(','))
        if l['type'] == 'village': village(i, j, R)
        if l['type'] == 'ruine': ruine(i, j, R)
        if l['type'] == 'antre': antre(i, j, R)
        if l['type'] == 'ville': city(i, j, l['clan'], l['taille'], l.get('capitale', False), R)
    for u in D.get('unites', []):
        i, j = map(int, u['case'].split(',')); unit(i + 0.08, j + 0.06, u['clan'], u['type'], R)
    for m in D.get('monstres', []):
        i, j = map(int, m['case'].split(',')); monster(i, j, R)

def eclairage(moment):
    sc = bpy.context.scene
    w = bpy.data.worlds.new('w'); sc.world = w; w.use_nodes = True
    bg = w.node_tree.nodes['Background']
    sun = bpy.data.lights.new('soleil', 'SUN'); so = bpy.data.objects.new('soleil', sun); bpy.context.collection.objects.link(so)
    f = CUR['forme']
    if moment == 'jour':
        # soleil de l'avant-gauche et d'en haut (contrat des sprites)
        L = Vector((-0.75, -0.35, 1.0)).normalized()
        so.rotation_euler = (-L).to_track_quat('-Z', 'Y').to_euler()
        sun.energy = 3.2 if f != 'faience' else 2.3; sun.angle = math.radians(8 if f != 'voxel' else 2); sun.color = (1.0, 0.97, 0.9)
        bg.inputs['Color'].default_value = (0.72, 0.8, 0.95, 1); bg.inputs['Strength'].default_value = 0.9 if f != 'faience' else 0.75
    else:
        L = Vector((0.6, -0.5, 1.0)).normalized()
        so.rotation_euler = (-L).to_track_quat('-Z', 'Y').to_euler()
        sun.energy = 0.9; sun.angle = math.radians(6); sun.color = (0.62, 0.72, 1.0)
        bg.inputs['Color'].default_value = (0.12, 0.16, 0.35, 1); bg.inputs['Strength'].default_value = 0.55

def camera(cible, ortho, res):
    sc = bpy.context.scene
    cam = bpy.data.cameras.new('cam'); cam.type = 'ORTHO'; cam.ortho_scale = ortho; cam.sensor_fit = 'HORIZONTAL'
    co = bpy.data.objects.new('cam', cam); bpy.context.collection.objects.link(co); sc.camera = co
    V = Vector((-0.612, -0.612, 0.5)).normalized()
    co.location = cible + V * 30
    co.rotation_euler = (-V).to_track_quat('-Z', 'Y').to_euler()
    cam.clip_end = 100
    sc.render.resolution_x, sc.render.resolution_y = res
    sc.render.resolution_percentage = 100

def preparer(samples):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    sc = bpy.context.scene
    sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = samples; sc.cycles.use_denoising = True
    sc.render.film_transparent = True
    sc.view_settings.view_transform = 'Standard'; sc.view_settings.look = 'None'
    sc.render.image_settings.file_format = 'PNG'; sc.render.image_settings.color_mode = 'RGBA'
    sc.cycles.max_bounces = 6
    MATS.clear(); VOX.clear()

def rendre(chemin):
    if VOX: vox_finir()
    bpy.context.scene.render.filepath = chemin
    bpy.ops.render.render(write_still=True)

if __name__ == '__main__':
    args = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    sid, quoi, sortie = args[0], args[1], args[2]
    CUR = STY[sid]
    os.makedirs(os.path.join(sortie, sid), exist_ok=True)
    PX = 2 * 104 / math.sqrt(2)  # pixels par unité, comme le plateau SVG (hw = 104)
    if quoi.startswith('plateau'):
        MOMENT = quoi.split('_')[1]
        preparer(int(os.environ.get('ECH', 40)))
        construire(MOMENT); eclairage(MOMENT)
        # point du monde (i, j) au centre de l'image 1080 × 1100 posée à y = 420 : voir page.html (X0 = 610, Y0 = 1300)
        ci = ((1300 - 970) / 52 + (540 - 610) / -104 * -1) / 2
        jm_i = (540 - 610) / 104; s_ij = (1300 - 970) / 52
        i0 = (s_ij - jm_i) / 2; j0 = (s_ij + jm_i) / 2
        camera(W(i0, j0, 0), 1080 / PX, (1080, 1100))
        rendre(os.path.join(sortie, sid, 'plateau_' + MOMENT + '.png'))
    else:
        # pièces de la planche, une image 500 × 500 chacune (ordre de page.html)
        items = [('terrain', t) for t in 'PFCME']
        for c in ('crocs', 'mur', 'veil', 'vents'): items += [('ville', (c, 1, False)), ('ville', (c, 4, True))]
        items += [('unite', ('crocs', 'lancier')), ('unite', ('mur', 'pavois')), ('unite', ('veil', 'archer')), ('unite', ('vents', 'cavalier'))]
        items += [('monstre', None), ('antre', None), ('nuage', None)]
        seul = os.environ.get('SEUL')
        for q, (k, a) in enumerate(items):
            if seul and str(q) not in seul.split(','): continue
            MOMENT = 'nuit' if k in ('monstre', 'antre') else 'jour'
            preparer(int(os.environ.get('ECH', 32)))
            R = random.Random(11)
            if k == 'terrain':
                slab(0, 0, a, C(a), R)
                {'F': lambda: forest(0, 0, R), 'C': lambda: hill(0, 0, R), 'M': lambda: mountain(0, 0, R), 'E': lambda: waves(0, 0, R), 'P': lambda: tuft(0, 0, R)}[a]()
            elif k == 'nuage':
                slab(0, 0, 'P', C('nuage'), R); cloud(0, 0, R)
            else:
                slab(0, 0, 'P', C('P'), R)
                if k == 'ville': city(0, 0, a[0], a[1], a[2], R)
                if k == 'unite': unit(0, 0, a[0], a[1], R)
                if k == 'monstre': monster(0, 0, R)
                if k == 'antre': antre(0, 0, R)
            eclairage(MOMENT)
            px = 2 * 200 / math.sqrt(2)
            camera(W(0, 0, 60 / (math.cos(math.radians(30)) * px)), 500 / px, (500, 500))
            rendre(os.path.join(sortie, sid, 'piece_%d.png' % q))
