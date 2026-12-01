# Mission 3 de S7 : formats d'une animation entière (mesures sur le PC, Pillow et libwebp).
# Pour chaque animation rendue : bande d'images, WebP animé (une image ne garde que ce qui change), sans perte et
# avec perte ; et, pour le WebP avec perte, l'écart avec l'original (moyenne et 99e centile, sur 255, pixels visibles).
# Usage : python3 outils/perf/anim_formats.py DOSSIER_RENDUS [DOSSIER_PLANCHE] > formats.json
import glob, io, json, os, re, sys
import numpy as np
from PIL import Image
d = sys.argv[1]
anims = {}
for f in sorted(glob.glob(os.path.join(d, 'crocs_*.png'))):
    m = re.match(r'crocs_(\w+?)_(attaque|coup|mort|depl)_(\d+)\.png', os.path.basename(f))
    anims.setdefault(f'{m[1]}_{m[2]}', []).append((int(m[3]), Image.open(f).convert('RGBA')))
res = {}
def anim(ims, **kw):
    b = io.BytesIO(); ims[0].save(b, 'WEBP', save_all=True, append_images=ims[1:], duration=60, loop=0, method=6, minimize_size=True, **kw); return b.tell()
def ecart(im, q):
    b = io.BytesIO(); im.save(b, 'WEBP', quality=q, method=6); j = np.asarray(Image.open(b).convert('RGBA'), dtype=float)
    i = np.asarray(im, dtype=float); vis = i[..., 3] > 0
    e = np.abs(i - j)[vis]
    return e.mean(), np.percentile(e, 99)
tot = {}
for k, v in anims.items():
    ims = [i for _, i in sorted(v, key=lambda x: x[0])]
    r = {'images': len(ims), 'anime_sans_perte': anim(ims, lossless=True, quality=100),
         'anime_q90': anim(ims, quality=90), 'anime_q80': anim(ims, quality=80)}
    for q in (90, 80):
        e = [ecart(i, q) for i in ims]
        r[f'ecart_q{q}'] = [round(float(np.mean([x[0] for x in e])), 2), round(float(np.mean([x[1] for x in e])), 1)]
    res[k] = r
    for c in ('images', 'anime_sans_perte', 'anime_q90', 'anime_q80'):
        tot[c] = tot.get(c, 0) + r[c]
res['total_12_animations'] = tot
if len(sys.argv) > 2:      # planche de contrôle : une image de l'attaque, sans perte / q90 / q80, agrandie 3 fois
    im = dict(anims['lancier_attaque'])[4]
    cases = [im]
    for q in (90, 80):
        b = io.BytesIO(); im.save(b, 'WEBP', quality=q, method=6); cases.append(Image.open(b).convert('RGBA'))
    W = Image.new('RGBA', (im.width * 3 * 3, im.height * 3), (110, 120, 130, 255))
    for n, c in enumerate(cases):
        W.alpha_composite(c.resize((im.width * 3, im.height * 3), Image.NEAREST), (n * im.width * 3, 0))
    W.save(os.path.join(sys.argv[2], 'planche-q.png'))
json.dump(res, sys.stdout, ensure_ascii=False, indent=1)
