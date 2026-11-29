# Habillage d'un thème : forme, matière et lumière appliquées aux modèles de art/blender.
# Repris des essais de styles (docs/direction-artistique/styles/source/plateau.py, mission 4).
import math

import bpy  # noqa: F401
from mathutils import Vector
import lib


def formes(st):
    f = st.get('forme', {})
    eau = any(o.name.startswith('vagues') for o in bpy.context.scene.objects)   # case d'eau : la surface reste sans biseau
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
        if 'biseau' in f and not ob.name.startswith(('nuage', 'vagues')) and not eau:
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
