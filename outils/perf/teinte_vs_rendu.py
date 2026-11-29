# Une teinte appliquée sur le rendu « jour » remplace-t-elle un vrai rendu d'un autre moment ?
# Pour chaque échantillon (élément, angle), on cherche la meilleure multiplication par canal (r, g, b)
# qui rapproche l'image « jour » de l'image rendue au moment voulu, et on mesure l'écart restant
# (moyenne des écarts absolus sur les pixels visibles, sur 255). Mesuré sur le PC.
# Usage : python3 outils/perf/teinte_vs_rendu.py DOSSIER_ECHANTILLONS
import glob, json, os, sys
import numpy as np
from PIL import Image
d = sys.argv[1]
res = {}
for f in sorted(glob.glob(os.path.join(d, '*_jour.png'))):
    base = np.asarray(Image.open(f).convert('RGBA'), dtype=np.float64)
    for moment in ('aube', 'soir', 'nuit'):
        g = f.replace('_jour.png', f'_{moment}.png')
        cible = np.asarray(Image.open(g).convert('RGBA'), dtype=np.float64)
        vis = (base[..., 3] > 128) & (cible[..., 3] > 128)
        a, b = base[vis][:, :3], cible[vis][:, :3]
        k = (a * b).sum(0) / np.maximum((a * a).sum(0), 1)       # meilleure teinte par canal
        sans = np.abs(a - b).mean()
        avec = np.abs(np.clip(a * k, 0, 255) - b).mean()
        res.setdefault(moment, []).append((sans, avec))
print(json.dumps({m: {'ecart_sans_teinte': round(float(np.mean([x[0] for x in v])), 1),
                      'ecart_avec_teinte': round(float(np.mean([x[1] for x in v])), 1), 'echantillons': len(v)}
                  for m, v in res.items()}, ensure_ascii=False))
