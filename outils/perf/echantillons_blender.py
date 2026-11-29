# Mesures de S7 avec Blender (module bpy, Cycles sur processeur, sans écran).
# 1. Triangles de chaque modèle du jeu (pour le budget d'une 3D en temps réel).
# 2. Échantillons de la matrice « angle × moment de la journée » : temps de rendu et poids de chaque image.
# Usage : python outils/perf/echantillons_blender.py --sortie DOSSIER [--taille 192] [--echantillons 48]
import argparse, json, math, os, sys, time
RACINE = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
sys.path.insert(0, os.path.join(RACINE, 'art', 'blender'))
import bpy  # noqa: E402
import lib  # noqa: E402
import modeles as M  # noqa: E402

# on reprend la liste des sprites de rendu.py sans lancer son main()
src = open(os.path.join(RACINE, 'art', 'blender', 'rendu.py'), encoding='utf-8').read().rsplit('\nmain()', 1)[0]
ns = {'__file__': os.path.join(RACINE, 'art', 'blender', 'rendu.py')}
exec(compile(src, 'rendu.py', 'exec'), ns)

class O: proportions = 'trapu'

# moments de la journée : direction du soleil (azimut, hauteur en degrés), énergie, couleur, ciel
MOMENTS = {
    'aube':  (200, 10, 2.0, (1.0, 0.72, 0.5), 0.5),
    'jour':  (250, 55, 3.6, (1.0, 1.0, 1.0), 0.95),
    'soir':  (300, 12, 2.4, (1.0, 0.6, 0.4), 0.6),
    'nuit':  (250, 40, 0.5, (0.55, 0.65, 1.0), 0.25),
}

def triangles():
    dg = bpy.context.evaluated_depsgraph_get()
    n = 0
    for ob in bpy.context.scene.objects:
        if ob.type == 'MESH' and not ob.is_shadow_catcher:
            me = ob.evaluated_get(dg).to_mesh()
            me.calc_loop_triangles()
            n += len(me.loop_triangles)
            ob.evaluated_get(dg).to_mesh_clear()
    return n

def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--sortie', required=True)
    ap.add_argument('--taille', type=int, default=192)
    ap.add_argument('--echantillons', type=int, default=48)
    ap.add_argument('--elements', default='terrain_F,unite_crocs_lancier,ville_mur_3')
    ap.add_argument('--angles', type=int, default=4)
    o = ap.parse_args(argv)
    os.makedirs(o.sortie, exist_ok=True)
    p, T = lib.PAL['jour'], 0.2
    tris = {}
    for nom, genre, fn in ns['liste'](['terrains', 'unites', 'villes', 'monstres']):
        lib.nouvelle_scene(); lib.regler(bpy.context.scene, 96, 'facettes', 1)
        fn(p, T, O)
        tris[nom] = triangles()
    rendus = []
    voulus = o.elements.split(',')
    for nom, genre, fn in ns['liste'](['terrains', 'unites', 'villes', 'monstres']):
        if nom not in voulus:
            continue
        for a in range(o.angles):
            for moment, (az, haut, e, coul, ciel) in MOMENTS.items():
                sc = lib.nouvelle_scene()
                cam = lib.regler(sc, o.taille, 'facettes', o.echantillons)
                fn(p, T, O)
                # l'angle de vue : on tourne toute la scène autour de la case
                for ob in list(sc.objects):
                    if ob.type not in ('CAMERA', 'LIGHT') and ob.parent is None:
                        ob.rotation_euler.z += a * 2 * math.pi / o.angles
                        ob.location.rotate(__import__('mathutils').Euler((0, 0, a * 2 * math.pi / o.angles)))
                sun = sc.objects['soleil']
                d = __import__('mathutils').Vector((math.cos(math.radians(az)) * math.cos(math.radians(haut)),
                                                    math.sin(math.radians(az)) * math.cos(math.radians(haut)),
                                                    math.sin(math.radians(haut))))
                sun.rotation_euler = d.to_track_quat('Z', 'Y').to_euler()
                sun.data.energy = e; sun.data.color = coul
                sc.world.node_tree.nodes['Background'].inputs['Strength'].default_value = ciel
                if genre in ('objet', 'monstre'):
                    lib.capteur_ombre(T)
                lib.viser(cam, (0, 0, T))
                f = os.path.join(o.sortie, f'{nom}_a{a}_{moment}.png')
                t0 = time.perf_counter(); lib.rendre(f); dt = time.perf_counter() - t0
                rendus.append({'image': os.path.basename(f), 'secondes': round(dt, 2), 'octets': os.path.getsize(f)})
                print('ok', rendus[-1], flush=True)
    json.dump({'mesure': 'PC de la session cloud, Cycles CPU, %d échantillons, %d px' % (o.echantillons, o.taille),
               'processeurs': os.cpu_count(), 'triangles': tris, 'rendus': rendus},
              open(os.path.join(o.sortie, 'mesures_blender.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)

main()
