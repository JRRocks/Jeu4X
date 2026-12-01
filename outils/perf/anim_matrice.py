# Mission 3 de S7 : poids des animations par thème et pour cinq thèmes (calcul à partir des mesures du PC).
# Entrées : docs/performances/mesures/animations/{poids,formats}.json. Sortie : tableau Markdown.
import json, os
R = os.path.join(os.path.dirname(__file__), '..', '..', 'docs', 'performances', 'mesures', 'animations')
p = json.load(open(os.path.join(R, 'poids.json')))
UNITES = 24                    # 4 clans × (5 types communs + 1 type propre) : 9 types en tout
# par image, Voxel 192 × 240 : mesurés (images seules, et bandes d'une animation)
PAR_IMAGE = {'PNG, image par image': p['par_image']['png'], 'WebP sans perte, image par image': p['par_image']['sans_perte'],
             'WebP sans perte, une bande par animation': 9158, 'WebP q90, une bande par animation': 5414}
# les autres thèmes : sprites d'unités en moyenne 0,77 fois ceux de Voxel (mesuré sur l'APK 0.1.64 : 9,5 Ko contre 12,3 Ko)
CINQ = 1 + 4 * 0.77
def mo(x): return f'{x / 1e6:.1f}'
print('| Format | Images par unité | Jour + nuit rendus | Un thème (Voxel) | Cinq thèmes |')
print('|---|---|---|---|---|')
for nom, o in PAR_IMAGE.items():
    for images, nuit, quoi in ((28, 2, '28 (8 attaque, 6 coup, 8 mort, 6 déplacement)'),):
        t = UNITES * images * nuit * o
        print(f'| {nom} | {quoi} | oui | {mo(t)} | {mo(t * CINQ)} |')
o = PAR_IMAGE['WebP q90, une bande par animation']
for images, nuit, quoi, n in ((28, 1, '28', 'non : nuit par teinte'), (20, 1, '20 (8 attaque, 4 coup, 8 mort ; déplacement par le code)', 'non : nuit par teinte'),
                              (15, 1, '15 (6 attaque, 3 coup, 6 mort ; déplacement par le code)', 'non : nuit par teinte')):
    t = UNITES * images * nuit * o
    print(f'| WebP q90, une bande par animation | {quoi} | {n} | {mo(t)} | {mo(t * CINQ)} |')
s = json.load(open(os.path.join(R, 'poids.json')))['temps']['secondes_par_image']
print(f'\nRendu : {s:.2f} s par image (PC, Cycles CPU, 32 échantillons, 4 processeurs) ; 24 unités × 20 images = {24*20*s/60:.0f} min par thème.')
