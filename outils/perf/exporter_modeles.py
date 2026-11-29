# Exporte les modèles low poly du jeu (art/blender) en un fichier binaire simple pour l'APK de mesure.
# Format (petit-boutiste) : nombre de modèles (int32), puis pour chacun : longueur du nom (int32), nom (UTF-8),
# nombre de triangles (int32), puis 3 sommets par triangle : position xyz, normale xyz, couleur rgb (9 float32).
# Écrit aussi la taille du fichier et le nombre de triangles par modèle (modeles.json), et un .glb de tous les modèles.
# Usage : python outils/perf/exporter_modeles.py --sortie DOSSIER
import argparse, json, os, struct, sys
RACINE = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
sys.path.insert(0, os.path.join(RACINE, 'art', 'blender'))
import bpy  # noqa: E402
import lib  # noqa: E402
import modeles as M  # noqa: E402

src = open(os.path.join(RACINE, 'art', 'blender', 'rendu.py'), encoding='utf-8').read().rsplit('\nmain()', 1)[0]
ns = {'__file__': os.path.join(RACINE, 'art', 'blender', 'rendu.py')}
exec(compile(src, 'rendu.py', 'exec'), ns)

class O: proportions = 'trapu'

def srgb(c):
    return [(1.055 * x ** (1 / 2.4) - 0.055) if x > 0.0031308 else 12.92 * x for x in c[:3]]

def couleur(ob):
    m = ob.active_material
    if m and m.use_nodes:
        for n in m.node_tree.nodes:
            if n.type == 'BSDF_PRINCIPLED':
                return srgb(n.inputs['Base Color'].default_value)
    return [0.8, 0.8, 0.8]

def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser(); ap.add_argument('--sortie', required=True)
    o = ap.parse_args(argv)
    os.makedirs(o.sortie, exist_ok=True)
    p, T = lib.PAL['jour'], 0.2
    modeles, infos = [], {}
    tout = bpy.data
    for nom, genre, fn in ns['liste'](['terrains', 'unites', 'villes', 'monstres']):
        lib.nouvelle_scene(); lib.regler(bpy.context.scene, 96, 'facettes', 1)
        fn(p, T, O)
        bpy.context.view_layer.update()
        dg = bpy.context.evaluated_depsgraph_get()
        sommets = []
        for ob in bpy.context.scene.objects:
            if ob.type != 'MESH':
                continue
            ev = ob.evaluated_get(dg); me = ev.to_mesh(); me.calc_loop_triangles()
            mw = ob.matrix_world; nm = mw.to_3x3().inverted().transposed()
            mats = [couleur_mat(s.material) for s in ob.material_slots] or [couleur(ob)]
            for tri in me.loop_triangles:
                n = (nm @ tri.normal).normalized()
                c = mats[min(tri.material_index, len(mats) - 1)]
                for v in tri.vertices:
                    q = mw @ me.vertices[v].co
                    sommets.append((q.x, q.y, q.z, n.x, n.y, n.z, *c))
            ev.to_mesh_clear()
        modeles.append((nom, sommets)); infos[nom] = len(sommets) // 3
    chemin = os.path.join(o.sortie, 'modeles.bin')
    with open(chemin, 'wb') as f:
        f.write(struct.pack('<i', len(modeles)))
        for nom, s in modeles:
            b = nom.encode('utf-8'); f.write(struct.pack('<i', len(b))); f.write(b)
            f.write(struct.pack('<i', len(s) // 3))
            for v in s:
                f.write(struct.pack('<9f', *v))
    json.dump({'triangles': infos, 'total': sum(infos.values()), 'octets_bin': os.path.getsize(chemin)},
              open(os.path.join(o.sortie, 'modeles.json'), 'w'), indent=1)
    print('modeles', len(modeles), sum(infos.values()), os.path.getsize(chemin))

def couleur_mat(m):
    if m and m.use_nodes:
        for n in m.node_tree.nodes:
            if n.type == 'BSDF_PRINCIPLED':
                return srgb(n.inputs['Base Color'].default_value)
    return [0.8, 0.8, 0.8]

main()
