# Mission 3 de S7 : échantillons d'animations rendues dans Blender, avec les modèles du thème Voxel (S6.2).
# Le mouvement est simple (le but est le poids, pas la beauté) : l'unité entière se déplace et pivote.
# Rend aussi, pour l'attaque du lancier : les 4 clans peints, et deux passes « neutre » (couleur du clan blanche)
# et « noire » (couleur du clan noire), pour mesurer la couleur posée à l'affichage.
# Usage : python outils/perf/anim_echantillons.py --voxel CHEMIN/art/themes/voxel/scripts --sortie DOSSIER
import argparse, json, math, os, random, sys, time, zlib
ap = argparse.ArgumentParser()
argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
ap.add_argument('--voxel', required=True); ap.add_argument('--sortie', required=True)
ap.add_argument('--taille', type=int, default=192); ap.add_argument('--echantillons', type=int, default=32)
o = ap.parse_args(argv)
RACINE = os.path.abspath(os.path.join(o.voxel, '..', '..', '..', '..'))
sys.path.insert(0, os.path.join(RACINE, 'art', 'blender')); sys.path.insert(0, o.voxel)
import bpy  # noqa: E402
import lib  # noqa: E402
import voxel as V  # noqa: E402

# nombre d'images de chaque animation, et le mouvement à l'image t (0..1) : décalage vers l'avant, hauteur, bascule
ANIMS = {
    'attaque': (8, lambda t: (0.22 * math.sin(math.pi * t), 0.04 * math.sin(math.pi * t), -0.25 * math.sin(math.pi * t))),
    'coup':    (6, lambda t: (-0.08 * math.sin(math.pi * t), 0.0, 0.3 * math.sin(2 * math.pi * t) * (1 - t))),
    'mort':    (8, lambda t: (0.0, -0.1 * t, 1.45 * min(1, t * 1.3))),
    'depl':    (6, lambda t: (0.0, 0.08 * abs(math.sin(2 * math.pi * t)), 0.0)),
}
UNITES = ['lancier', 'archer', 'catapulte']
CLE = {'crocs': 'crocs', 'mur': 'mur_c', 'veil': 'veil', 'vents': 'vents'}

def rendre(nom, clan, typ, anim, i, n, palette):
    sc = lib.nouvelle_scene(); V._MATS.clear(); V.EMET.clear()
    V.EMET.update({palette['oeil']: 2.5, '#FFE58A': 3.0})
    cam = lib.regler(sc, o.taille, 'facettes', o.echantillons)
    V.unite(palette, clan, typ, random.Random(zlib.crc32(f'unite_{clan}_{typ}'.encode())))
    ob = sc.objects['unite']
    t = i / (n - 1) if n > 1 else 0
    avant, haut, bascule = ANIMS[anim][1](t)
    # « vers l'avant » : vers le bas à gauche de l'écran (direction -x+ -y du plateau), bascule autour de x
    ob.location.x -= avant * 0.7; ob.location.y -= avant * 0.7; ob.location.z += haut
    ob.rotation_euler.x += bascule
    lib.capteur_ombre(V.T); lib.viser(cam, (0, 0, V.T))
    f = os.path.join(o.sortie, nom)
    t0 = time.perf_counter(); lib.rendre(f); return time.perf_counter() - t0

os.makedirs(o.sortie, exist_ok=True)
temps = []
for typ in UNITES:
    for anim, (n, _) in ANIMS.items():
        for i in range(n):
            temps.append(rendre(f'crocs_{typ}_{anim}_{i}.png', 'crocs', typ, anim, i, n, V.JOUR))
for clan in V.CLANS:
    for i in range(8):
        rendre(f'peint_{clan}_lancier_attaque_{i}.png', clan, 'lancier', 'attaque', i, 8, V.JOUR)
for passe, (c1, c2) in {'neutre': ('#FFFFFF', '#FFFFFF'), 'noir': ('#000000', '#000000')}.items():
    p = dict(V.JOUR)
    for k in CLE.values():
        p[k] = c1; p[k + '2'] = c2
    for i in range(8):
        rendre(f'{passe}_crocs_lancier_attaque_{i}.png', 'crocs', 'lancier', 'attaque', i, 8, p)
json.dump({'mesure': f'PC de la session cloud, Cycles CPU, {o.echantillons} échantillons, {o.taille} px',
           'processeurs': os.cpu_count(), 'secondes_par_image': sum(temps) / len(temps), 'images': len(temps)},
          open(os.path.join(o.sortie, 'temps.json'), 'w'), ensure_ascii=False, indent=1)
print('fini', len(temps), sum(temps) / len(temps))
