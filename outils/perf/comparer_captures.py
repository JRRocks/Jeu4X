# Compare au pixel près les captures de deux essais à l'émulateur (même scénario, deux APK).
# La barre d'état du système (heure, icônes) est écartée : les 4 % du haut de l'écran.
# Usage : python3 outils/perf/comparer_captures.py DOSSIER_A DOSSIER_B
import glob, os, sys
from PIL import Image, ImageChops
a, b = sys.argv[1:3]
pareil = True
for f in sorted(glob.glob(os.path.join(a, '*.png'))):
    g = os.path.join(b, os.path.basename(f))
    if not os.path.exists(g):
        print(f'{os.path.basename(f)} : absente de B'); pareil = False; continue
    i, j = Image.open(f).convert('RGB'), Image.open(g).convert('RGB')
    if i.size != j.size:
        print(f'{os.path.basename(f)} : tailles différentes'); pareil = False; continue
    haut = int(i.height * 0.04)
    d = ImageChops.difference(i.crop((0, haut, i.width, i.height)), j.crop((0, haut, j.width, j.height)))
    n = sum(1 for p in d.getdata() if p != (0, 0, 0))
    print(f'{os.path.basename(f)} : {n} pixels différents sur {i.width * (i.height - haut)}')
    pareil &= n == 0
print('IDENTIQUES' if pareil else 'DIFFÉRENCES')
