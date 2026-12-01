# Mission 3 de S7 : poids des images d'animation rendues par anim_echantillons.py (mesures sur le PC).
# 1. Poids par image : PNG, WebP sans perte, WebP avec perte (q90, q80), image entière ou recadrée.
# 2. Bande d'une animation (images côte à côte) : sans perte.
# 3. Couleur du clan posée à l'affichage : image « neutre » (clan blanc) + masque ; écart avec la vraie image peinte.
# Usage : python3 outils/perf/anim_poids.py DOSSIER_RENDUS > poids.json
import glob, io, json, os, re, statistics as st, sys
import numpy as np
from PIL import Image
d = sys.argv[1]

def webp(im, **kw):
    b = io.BytesIO(); im.save(b, 'WEBP', method=6, **kw); return b.tell()

par_anim = {}
for f in sorted(glob.glob(os.path.join(d, 'crocs_*.png'))):
    m = re.match(r'crocs_(\w+?)_(attaque|coup|mort|depl)_(\d+)\.png', os.path.basename(f))
    im = Image.open(f).convert('RGBA')
    bb = im.getbbox() or (0, 0, 1, 1)
    r = {'png': os.path.getsize(f), 'sans_perte': webp(im, lossless=True, quality=100, exact=False),
         'q90': webp(im, quality=90), 'q80': webp(im, quality=80), 'recadre_sans_perte': webp(im.crop(bb), lossless=True, quality=100)}
    par_anim.setdefault((m[1], m[2]), []).append((im, r))
res = {'par_image': {}, 'bandes': {}}
for cle in ('png', 'sans_perte', 'q90', 'q80', 'recadre_sans_perte'):
    res['par_image'][cle] = round(st.mean(r[cle] for v in par_anim.values() for _, r in v))
for (typ, anim), v in par_anim.items():
    ims = [i for i, _ in v]
    bande = Image.new('RGBA', (ims[0].width * len(ims), ims[0].height))
    for k, i in enumerate(ims):
        bande.paste(i, (k * i.width, 0))
    res['bandes'][f'{typ}_{anim}'] = {'images': len(ims), 'bande_sans_perte': webp(bande, lossless=True, quality=100),
                                      'somme_images_sans_perte': sum(r['sans_perte'] for _, r in v)}
res['images_par_animation'] = {a: len(v) for (t, a), v in par_anim.items() if t == 'lancier'}

# couleur du clan à l'affichage : R = N × (1 − m + m·c), m = part du clan dans le pixel
def arr(p): return np.asarray(Image.open(p).convert('RGBA'), dtype=np.float64)
COUL = {'crocs': '#E23A2A', 'mur': '#F6C21A', 'veil': '#3A4ED8', 'vents': '#EEF2F0'}   # voxel.JOUR
ecarts, masques, neutres = {}, [], []
for i in range(8):
    N, K = arr(os.path.join(d, f'neutre_crocs_lancier_attaque_{i}.png')), arr(os.path.join(d, f'noir_crocs_lancier_attaque_{i}.png'))
    lumN = N[..., :3].mean(-1); m = np.clip((N[..., :3] - K[..., :3]).mean(-1) / np.maximum(lumN, 1), 0, 1)
    mi = Image.fromarray((m * 255).round().astype(np.uint8), 'L')
    masques.append(webp(mi.convert('RGB'), lossless=True, quality=100))
    neutres.append(webp(Image.fromarray(N.astype(np.uint8), 'RGBA'), lossless=True, quality=100))
    for clan, h in COUL.items():
        c = np.array([int(h[k:k + 2], 16) / 255 for k in (1, 3, 5)])
        R = N[..., :3] * (1 - m[..., None] + m[..., None] * c)
        P = arr(os.path.join(d, f'peint_{clan}_lancier_attaque_{i}.png'))
        vis = (P[..., 3] > 128) & (m > 0.05)              # pixels du clan
        ecarts.setdefault(clan, []).append(float(np.abs(R[vis] - P[..., :3][vis]).mean()))
res['couleur_a_l_affichage'] = {
    'ecart_moyen_sur_255_pixels_du_clan': {k: round(st.mean(v), 1) for k, v in ecarts.items()},
    'neutre_sans_perte': round(st.mean(neutres)), 'masque_sans_perte': round(st.mean(masques))}
res['peint_sans_perte'] = round(st.mean(webp(Image.open(f).convert('RGBA'), lossless=True, quality=100)
                                        for f in glob.glob(os.path.join(d, 'peint_*.png'))))
res['temps'] = json.load(open(os.path.join(d, 'temps.json')))
json.dump(res, sys.stdout, ensure_ascii=False, indent=1)
