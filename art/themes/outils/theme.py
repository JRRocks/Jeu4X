# Écrit le theme.json d'un thème (interface pour S1), copie ses polices en TTF et fabrique ses images d'interface.
# Vérifie que chaque texte est à 4,5:1 au moins sur son fond (WCAG), « Nuit 1/2 » compris ; s'arrête sinon.
# Usage : python theme.py --theme jouet-bois --polices <node_modules/@fontsource>
import argparse
import json
import os
import sys

import numpy as np
from PIL import Image, ImageFilter

ICI = os.path.dirname(os.path.abspath(__file__))

UI = {
    'jouet-bois': {
        'nom': 'Jouet de bois', 'source': 'DA-039',
        'plateau': {'fond': {'jour': '#B48A5E', 'nuit': '#2E2A3E'}, 'cases_par_largeur': 4.4,
                    'note': 'Cadrage resserré (S6.6) : 4,4 cases sur la largeur de l’écran au départ, au lieu de 5,6.'},
        'polices': {'texte': ('Rubik', 'rubik', (500, 800)), 'titres': ('Rubik', 'rubik', (800,)), 'chiffres': ('Rubik', 'rubik', (800,))},
        'couleurs': {
            'jour': {'surface': '#F3E2C4', 'surface_2': '#F7EBD3', 'texte': '#3A2716', 'texte_2': '#6A5038', 'ligne': '#C9AD84', 'bord': '#9C7650',
                     'ombre_bord': '#7A5A3A', 'bouton': '#2E6E4E', 'bouton_texte': '#FFF8EA', 'bouton_bord': '#1E4B34', 'bouton_2': '#F7EBD3', 'desactive': '#8E7A62'},
            'nuit': {'surface': '#3A2B1E', 'surface_2': '#46352A', 'texte': '#FBEBD2', 'texte_2': '#E3CDAE', 'ligne': '#5A4636', 'bord': '#1E150E',
                     'ombre_bord': '#140E09', 'bouton': '#E9B23A', 'bouton_texte': '#2A1C10', 'bouton_bord': '#B5841E', 'bouton_2': '#46352A', 'desactive': '#9C8670'},
        },
        'formes': {'rayon_panneau_dp': 18, 'rayon_feuille_dp': 22, 'rayon_bouton_dp': 14, 'rayon_fin_tour_dp': 18, 'bord_dp': 2,
                   'ombre': 'portée pleine de 5 dp sous les panneaux, couleur ombre_bord, comme l’épaisseur d’une planchette',
                   'bouton': 'planchette : bord 2 dp, ombre pleine 4 dp dessous, reflet clair de 2 dp en haut',
                   'texture_panneau': 'interface/panneau_bois_jour.webp et panneau_bois_nuit.webp, en mosaïque (veine du bois)'},
    },
    'miniature-doree': {
        'nom': 'Miniature dorée', 'source': 'DA-034',
        'plateau': {'fond': {'jour': '#5A4030', 'nuit': '#1C1512'}, 'cases_par_largeur': 5.6,
                    'flou_bords': {'bande_haute': [0.0, 0.33], 'bande_basse': [0.62, 1.0], 'fondu': 0.06,
                                   'regle': 'Dans ces bandes de l’écran (en fraction de sa hauteur), dessiner les pièces fixes avec leur copie « _flou » ; les unités et les monstres restent nets. Rien n’est calculé sur le téléphone.'},
                    'vignette': {'jour': 'interface/vignette_jour.webp', 'nuit': 'interface/vignette_nuit.webp',
                                 'regle': 'Posée sur tout l’écran, au-dessus du plateau et sous l’interface (1080 × 2400, à étirer).'}},
        'polices': {'texte': ('Fraunces', 'fraunces', (400, 700)), 'titres': ('Fraunces', 'fraunces', (700,)), 'chiffres': ('Fraunces', 'fraunces', (700,))},
        'couleurs': {
            'jour': {'surface': '#FFF6E6', 'surface_2': '#FBEBD2', 'texte': '#2B1E14', 'texte_2': '#6B5644', 'ligne': '#E2CDAE', 'bord': '#E9D2AE',
                     'ombre_bord': '#2B1E1455', 'bouton': '#A94B22', 'bouton_texte': '#FFF6E6', 'bouton_bord': '#A94B22', 'bouton_2': '#FBEBD2', 'desactive': '#A8927A'},
            'nuit': {'surface': '#2A211B', 'surface_2': '#3A2E25', 'texte': '#FFF1DE', 'texte_2': '#E0CCB2', 'ligne': '#54443A', 'bord': '#4A3B30',
                     'ombre_bord': '#00000066', 'bouton': '#F0A35E', 'bouton_texte': '#2B1E14', 'bouton_bord': '#F0A35E', 'bouton_2': '#3A2E25', 'desactive': '#8E7C6A'},
        },
        'formes': {'rayon_panneau_dp': 22, 'rayon_feuille_dp': 26, 'rayon_bouton_dp': 16, 'rayon_fin_tour_dp': 31, 'bord_dp': 1,
                   'ombre': 'douce : 8 dp de flou, 3 dp de décalage, couleur ombre_bord',
                   'bouton': 'bord fin 1 dp de la couleur ligne ; bouton principal plein, coins ronds'},
    },
}
CLANS = {'jour': {'crocs': '#BA1A0A', 'mur': '#F3B01D', 'veil': '#4A45D1', 'vents': '#5CCBFA'},
         'nuit': {'crocs': '#FF5C4D', 'mur': '#FFE14A', 'veil': '#8C7BFF', 'vents': '#62D8F0'}}


def lum(h):
    c = [int(h[i:i + 2], 16) / 255 for i in (1, 3, 5)]
    c = [x / 12.92 if x <= 0.03928 else ((x + 0.055) / 1.055) ** 2.4 for x in c]
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]


def contraste(a, b):
    la, lb = lum(a[:7]), lum(b[:7])
    return round((max(la, lb) + 0.05) / (min(la, lb) + 0.05), 2)


def verifier(c):
    paires = [('texte', 'surface'), ('texte_2', 'surface'), ('texte', 'surface_2'), ('texte_2', 'surface_2'), ('bouton_texte', 'bouton'), ('texte', 'bouton_2')]
    res, ok = {}, True
    for moment, cc in c.items():
        for a, b in paires:
            r = contraste(cc[a], cc[b])
            res[f'{moment} : {a} sur {b}'] = r
            ok &= r >= 4.5
    return res, ok


def polices(theme, src, dest):
    from fontTools.ttLib import TTFont
    os.makedirs(dest, exist_ok=True)
    out = {}
    for role, (fam, paquet, poids) in UI[theme]['polices'].items():
        fichiers = {}
        for w in poids:
            woff = os.path.join(src, paquet, 'files', f'{paquet}-latin-{w}-normal.woff2')
            ttf = f'{paquet}-{w}.ttf'
            f = TTFont(woff)
            f.flavor = None
            f.save(os.path.join(dest, ttf))
            fichiers[str(w)] = f'polices/{ttf}'
        out[role] = {'famille': fam, 'licence': 'SIL OFL 1.1', 'fichiers': fichiers}
    return out


def bois(dest, base, veine, nom):
    rng = np.random.default_rng(3)
    h, w = 256, 256
    y, x = np.mgrid[0:h, 0:w]
    n = Image.fromarray((rng.random((h // 8, w)) * 255).astype(np.uint8)).resize((w, h), Image.BICUBIC).filter(ImageFilter.GaussianBlur(1.2))
    v = (np.sin(x / 7.0 + np.asarray(n) / 40.0) + 1) / 2
    b = np.array([int(base[i:i + 2], 16) for i in (1, 3, 5)], dtype=np.float32)
    c = np.array([int(veine[i:i + 2], 16) for i in (1, 3, 5)], dtype=np.float32)
    img = b * (1 - v[..., None] * 0.35) + c * (v[..., None] * 0.35)
    Image.fromarray(img.astype(np.uint8)).save(os.path.join(dest, nom), lossless=True)


def vignette(dest, couleur, force, nom):
    w, h = 540, 1200
    y, x = np.mgrid[0:h, 0:w]
    d = np.sqrt(((x - w / 2) / (w / 2)) ** 2 + ((y - h * 0.45) / (h * 0.62)) ** 2)
    a = np.clip((d - 0.55) / 0.6, 0, 1) ** 1.4 * force
    c = [int(couleur[i:i + 2], 16) for i in (1, 3, 5)]
    img = np.zeros((h, w, 4), np.uint8)
    img[..., :3] = c
    img[..., 3] = (a * 255).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(dest, nom), lossless=True)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--theme', required=True)
    ap.add_argument('--polices', required=True)
    o = ap.parse_args()
    t = UI[o.theme]
    base = os.path.join(ICI, '..', o.theme)
    res, ok = verifier(t['couleurs'])
    for k, v in res.items():
        print(f'{v:5.2f}:1  {k}')
    if not ok:
        sys.exit('contraste sous 4,5:1')
    inter = os.path.join(base, 'interface')
    os.makedirs(inter, exist_ok=True)
    if o.theme == 'jouet-bois':
        bois(inter, '#F3E2C4', '#E2C79C', 'panneau_bois_jour.webp')
        bois(inter, '#3A2B1E', '#4A3726', 'panneau_bois_nuit.webp')
    else:
        vignette(inter, '#2B1E14', 0.55, 'vignette_jour.webp')
        vignette(inter, '#000000', 0.6, 'vignette_nuit.webp')
    js = {
        'id': o.theme, 'nom': t['nom'], 'version': 1, 'source': t['source'] + ' (docs/direction-artistique/styles/), D-41',
        'sprites': {'dossier': 'sprites/<moment>', 'moments': ['jour', 'nuit'], 'format': 'webp sans perte', 'taille': [192, 240], 'ancre_px': [96, 163.2],
                    'contrat': 'art/README.md (caméra, ancre, ordre de dessin) ; liste dans sprites/<moment>/sprites.json',
                    'aube_soir': 'teinte posée à l’affichage sur les sprites de jour (PE-04)'},
        'plateau': t['plateau'],
        'couleurs': t['couleurs'],
        'clans': CLANS,
        'polices': polices(o.theme, o.polices, os.path.join(base, 'polices')),
        'formes': t['formes'],
        'icones': {'dossier': 'icones', 'taille': 96, 'format': 'webp sans perte', 'liste': 'icones/icones.json',
                   'note': 'Mêmes noms que art/icones (D-38), rendues dans la matière du thème ; une seule série pour le jour et la nuit.'},
        'contrastes': {'regle': 'WCAG 4,5:1 au moins pour tout texte, « Nuit 1/2 » (texte_2 sur surface) compris', 'mesures': res},
    }
    with open(os.path.join(base, 'theme.json'), 'w', encoding='utf-8') as f:
        json.dump(js, f, ensure_ascii=False, indent=1)
    print('theme.json écrit')


main()
