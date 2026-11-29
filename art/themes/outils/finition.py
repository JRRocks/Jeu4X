# Finition des sprites d'un thème : nettoyage, teinte, contour des monstres, WebP sans perte,
# calques 2D (calque, voile_nuit, lueur_ville) et copies floues pour les bords de l'écran (Miniature dorée).
import os

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

RATIO, ANCRE_Y = 1.25, 0.68
STATIQUES = ('terrain_', 'nuage', 'village', 'ville_', 'capitale_', 'remparts_', 'marche', 'champ', 'cueillette', 'carriere', 'ruine', 'merveille_', 'antre')


def teinte(im, st, moment):
    """Teinte et contraste du thème, sans toucher à la transparence."""
    t = st.get('teinte', {}).get(moment)
    if not t:
        return im
    a = np.asarray(im).astype(np.float32) / 255
    rgb = a[..., :3] * np.array(t.get('mul', (1, 1, 1))) + t.get('add', 0)
    rgb = 0.5 + (rgb - 0.5) * t.get('contraste', 1.0)
    a[..., :3] = np.clip(rgb, 0, 1)
    return Image.fromarray((a * 255).astype(np.uint8), 'RGBA')


def contour(im, couleur):
    """Contour clair autour d'un monstre, pour le lire dans le noir (nuit.md § 7)."""
    a = im.split()[3].point(lambda v: 255 if v > 245 else 0)
    bord = a.filter(ImageFilter.MaxFilter(7)).point(lambda v: 220 if v else 0)
    fond = Image.new('RGBA', im.size, couleur + (0,))
    fond.putalpha(bord)
    fond.alpha_composite(im)
    return fond


def finir(png, st, moment, genre):
    im = Image.open(png).convert('RGBA')
    if genre != 'terrain':
        px = np.asarray(im).copy()
        px[px[..., 3] < 10] = 0
        im = Image.fromarray(px, 'RGBA')
    im = teinte(im, st, moment)
    if genre == 'monstre':
        im = contour(im, (226, 232, 255) if moment == 'nuit' else (255, 255, 255))
    im.save(png[:-4] + '.webp', lossless=True, method=6)
    os.remove(png)


def losange(taille):
    H = round(taille * RATIO)
    cx, cy, w, h = taille / 2, H * ANCRE_Y, taille / 2, taille / 4
    return H, [(cx, cy - h), (cx + w, cy), (cx, cy + h), (cx - w, cy)], (cx, cy)


def calques(dossier, st, moment, taille):
    H, pts, (cx, cy) = losange(taille)
    c = st['calques'][moment]
    im = Image.new('RGBA', (taille, H), (0, 0, 0, 0))
    ImageDraw.Draw(im).polygon(pts, fill=tuple(c['calque']))
    im.save(os.path.join(dossier, 'calque.webp'), lossless=True)
    im = Image.new('RGBA', (taille, H), (0, 0, 0, 0))
    ImageDraw.Draw(im).polygon(pts, fill=tuple(c['voile_nuit']))
    im.save(os.path.join(dossier, 'voile_nuit.webp'), lossless=True)
    im = Image.new('RGBA', (taille, H), tuple(c['lueur_ville'][:3]) + (0,))
    a = Image.new('L', (taille, H), 0)
    ImageDraw.Draw(a).ellipse((cx - taille * 0.42, cy - taille * 0.21, cx + taille * 0.42, cy + taille * 0.21), fill=c['lueur_ville'][3])
    im.putalpha(a.filter(ImageFilter.GaussianBlur(taille / 14)))
    im.save(os.path.join(dossier, 'lueur_ville.webp'), lossless=True)
    return ['calque', 'voile_nuit', 'lueur_ville']


def flous(dossier, st, moment, faits):
    """Copies floues des pièces fixes, pour les bandes haute et basse de l'écran : le flou de maquette
    est figé dans les images (pas d'effet calculé, Android 8 à 11 compris). Les pièces qui bougent restent nettes."""
    r = st.get('flou_bords')
    if not r:
        return []
    noms = []
    for n in faits:
        if not n.startswith(STATIQUES):
            continue
        im = Image.open(os.path.join(dossier, n + '.webp')).convert('RGBa')
        im = im.filter(ImageFilter.GaussianBlur(r)).convert('RGBA')
        im.save(os.path.join(dossier, n + '_flou.webp'), lossless=True, method=6)
        noms.append(n + '_flou')
    return noms
