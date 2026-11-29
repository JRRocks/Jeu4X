# Écrit le theme.json d'un thème au format du Voxel de S6.2 (art/themes/voxel/theme.json), lu par l'application,
# copie ses polices en TTF et fabrique ses images d'interface.
# Vérifie les contrastes (WCAG) : 4,5:1 au moins pour le texte, 3:1 pour les bords des boutons ; s'arrête sinon.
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
        'nom': 'Jouet de bois', 'source': 'DA-039 (S6), thème au choix du joueur (D-41)',
        'police': {'famille': 'Rubik', 'paquet': 'rubik', 'poids': {500: 'rubik-500.ttf', 800: 'rubik-800.ttf'},
                   'tailles_sp': {'consigne': 17, 'bouton': 15, 'fin_du_tour': 23, 'tour_libelle': 12, 'tour_numero': 26, 'ressource': 22, 'ressource_gain': 12, 'puce': 14}},
        'couleurs': {
            'jour': {'fond_haut': '#C29A6C', 'fond_bas': '#B08659', 'texte_sur_fond': '#2A1C10',
                     'panneau': '#F3E2C4', 'panneau_clair': '#FFF4DE', 'panneau_sombre': '#8A6642', 'ombre_dessous': '#7A5A3A',
                     'texte': '#3A2716', 'texte_secondaire': '#6A5038', 'gain': '#2F6B2A', 'vivres': '#8A5A00',
                     'bouton': '#F7EBD3', 'bouton_clair': '#FFF8EA', 'bouton_sombre': '#8A6642',
                     'bouton_inactif': '#EADBC0', 'texte_inactif': '#8E7A62',
                     'fin_du_tour': '#2E6E4E', 'fin_du_tour_clair': '#4E9A70', 'fin_du_tour_sombre': '#1E4B34', 'texte_fin_du_tour': '#FFF8EA',
                     'attaque': '#B3261E', 'texte_attaque': '#FFFFFF', 'poignee': '#C9AD84'},
            'nuit': {'fond_haut': '#3A3550', 'fond_bas': '#26223A', 'texte_sur_fond': '#FBEBD2',
                     'panneau': '#3A2B1E', 'panneau_clair': '#5A4636', 'panneau_sombre': '#140E09', 'ombre_dessous': '#140E09',
                     'texte': '#FBEBD2', 'texte_secondaire': '#E3CDAE', 'gain': '#9BE07A', 'vivres': '#FFD36A',
                     'bouton': '#46352A', 'bouton_clair': '#6A5440', 'bouton_sombre': '#A88B6A',
                     'bouton_inactif': '#33271C', 'texte_inactif': '#8C7660',
                     'fin_du_tour': '#E9B23A', 'fin_du_tour_clair': '#FFD36A', 'fin_du_tour_sombre': '#A87A14', 'texte_fin_du_tour': '#2A1C10',
                     'attaque': '#FF8A80', 'texte_attaque': '#2A0E0A', 'poignee': '#5A4636'},
        },
        'formes': {'rayon_coins': 14,
                   'biseau': {'epaisseur': 2, 'haut_gauche': '_clair', 'bas_droite': '_sombre', 'note': 'planchette de bois : reflet clair en haut, arête sombre en bas'},
                   'ombre_dessous': {'decalage_y': 4, 'flou': 0},
                   'texture_panneau': {'jour': 'interface/panneau_bois_jour.webp', 'nuit': 'interface/panneau_bois_nuit.webp', 'note': 'veine du bois, en mosaïque sur les panneaux (facultatif)'}},
        'plateau': {'cases_par_largeur': 4.4, 'note': 'Cadrage resserré (S6.6) : 4,4 cases sur la largeur de l’écran au départ, au lieu de 5,6.'},
    },
    'miniature-doree': {
        'nom': 'Miniature dorée', 'source': 'DA-034 (S6), thème au choix du joueur (D-41)',
        'police': {'famille': 'Fraunces', 'paquet': 'fraunces', 'poids': {400: 'fraunces-400.ttf', 700: 'fraunces-Bold.ttf'},
                   'tailles_sp': {'consigne': 17, 'bouton': 16, 'fin_du_tour': 24, 'tour_libelle': 12, 'tour_numero': 26, 'ressource': 22, 'ressource_gain': 12, 'puce': 14}},
        'couleurs': {
            'jour': {'fond_haut': '#6A4A36', 'fond_bas': '#4A3326', 'texte_sur_fond': '#FFF6E6',
                     'panneau': '#FFF6E6', 'panneau_clair': '#FFFFFF', 'panneau_sombre': '#9C7A54', 'ombre_dessous': '#2B1E14',
                     'texte': '#2B1E14', 'texte_secondaire': '#6B5644', 'gain': '#3F7A1E', 'vivres': '#8A5A00',
                     'bouton': '#FBEBD2', 'bouton_clair': '#FFFDF6', 'bouton_sombre': '#9C7A54',
                     'bouton_inactif': '#F1E4CE', 'texte_inactif': '#A8927A',
                     'fin_du_tour': '#A94B22', 'fin_du_tour_clair': '#D06A3A', 'fin_du_tour_sombre': '#7A3216', 'texte_fin_du_tour': '#FFF6E6',
                     'attaque': '#B3261E', 'texte_attaque': '#FFFFFF', 'poignee': '#E2CDAE'},
            'nuit': {'fond_haut': '#1E1713', 'fond_bas': '#0F0B09', 'texte_sur_fond': '#FFF1DE',
                     'panneau': '#2E241D', 'panneau_clair': '#4A3B30', 'panneau_sombre': '#0E0A08', 'ombre_dessous': '#000000',
                     'texte': '#FFF1DE', 'texte_secondaire': '#E0CCB2', 'gain': '#A6E07A', 'vivres': '#FFD36A',
                     'bouton': '#3A2E25', 'bouton_clair': '#54443A', 'bouton_sombre': '#9A8470',
                     'bouton_inactif': '#2F251E', 'texte_inactif': '#8E7C6A',
                     'fin_du_tour': '#F0A35E', 'fin_du_tour_clair': '#FFC48A', 'fin_du_tour_sombre': '#B86E2E', 'texte_fin_du_tour': '#2B1E14',
                     'attaque': '#FF8A80', 'texte_attaque': '#2A0E0A', 'poignee': '#54443A'},
        },
        'formes': {'rayon_coins': 16, 'ombre_dessous': {'decalage_y': 3, 'flou': 8}},
        'plateau': {'cases_par_largeur': 5.6,
                    'flou_bords': {'bande_haute': [0.0, 0.33], 'bande_basse': [0.62, 1.0], 'fondu': 0.06,
                                   'regle': 'Dans ces bandes de l’écran (fraction de sa hauteur), dessiner les pièces fixes avec leur copie « _flou » ; les unités et les monstres restent nets. Rien n’est calculé sur le téléphone.'},
                    'vignette': {'jour': 'interface/vignette_jour.webp', 'nuit': 'interface/vignette_nuit.webp',
                                 'regle': 'Posée sur tout l’écran, au-dessus du plateau et sous l’interface (à étirer).'}},
    },
}
CLANS = {'crocs': {'jour': '#BA1A0A', 'nuit': '#FF5C4D', 'sombre': '#7A1206', 'forme': 'casque à cornes, socle en étoile'},
         'mur': {'jour': '#F3B01D', 'nuit': '#FFE14A', 'sombre': '#A87A00', 'forme': 'heaume carré, socle carré'},
         'veil': {'jour': '#4A45D1', 'nuit': '#8C7BFF', 'sombre': '#2C2884', 'forme': 'capuche pointue et étoile, socle en étoile à quatre branches'},
         'vents': {'jour': '#5CCBFA', 'nuit': '#62D8F0', 'sombre': '#2A8AB8', 'forme': 'chapeau large et écharpe, socle en aile'}}


def lum(h):
    c = [int(h[i:i + 2], 16) / 255 for i in (1, 3, 5)]
    c = [x / 12.92 if x <= 0.03928 else ((x + 0.055) / 1.055) ** 2.4 for x in c]
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]


def contraste(a, b):
    la, lb = lum(a), lum(b)
    return round((max(la, lb) + 0.05) / (min(la, lb) + 0.05), 2)


TEXTES = [('texte', 'panneau'), ('texte_secondaire', 'panneau'), ('gain', 'panneau'), ('vivres', 'panneau'), ('texte', 'bouton'),
          ('texte_fin_du_tour', 'fin_du_tour'), ('texte_attaque', 'attaque'), ('texte_sur_fond', 'fond_haut'), ('texte_sur_fond', 'fond_bas')]
BORDS = [('bouton_sombre', 'panneau'), ('fin_du_tour', 'panneau')]


def verifier(c):
    res, ok = {}, True
    for moment, cc in c.items():
        for (a, b), seuil in [(p, 4.5) for p in TEXTES] + [(p, 3.0) for p in BORDS]:
            r = contraste(cc[a], cc[b])
            res[f'{moment} : {a} sur {b}'] = r
            if r < seuil:
                print(f'TROP BAS {r} < {seuil} : {moment} {a} sur {b}')
                ok = False
    res['nuit : « Nuit 1/2 » (texte_secondaire sur panneau)'] = res['nuit : texte_secondaire sur panneau']
    return res, ok


def polices(t, src, dest):
    from fontTools.ttLib import TTFont
    os.makedirs(dest, exist_ok=True)
    for f in os.listdir(dest):
        os.remove(os.path.join(dest, f))
    fichiers = {}
    for w, nom in t['poids'].items():
        f = TTFont(os.path.join(src, t['paquet'], 'files', f"{t['paquet']}-latin-{w}-normal.woff2"))
        f.flavor = None
        f.save(os.path.join(dest, nom))
        fichiers[str(w)] = f'polices/{nom}'
    return fichiers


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
    if not ok:
        sys.exit('contraste trop bas')
    inter = os.path.join(base, 'interface')
    os.makedirs(inter, exist_ok=True)
    if o.theme == 'jouet-bois':
        bois(inter, '#F3E2C4', '#E2C79C', 'panneau_bois_jour.webp')
        bois(inter, '#3A2B1E', '#4A3726', 'panneau_bois_nuit.webp')
    else:
        vignette(inter, '#2B1E14', 0.55, 'vignette_jour.webp')
        vignette(inter, '#000000', 0.6, 'vignette_nuit.webp')
    p = t['police']
    couleurs = dict(t['couleurs'])
    couleurs['clans'] = CLANS
    js = {
        'theme': o.theme, 'id': o.theme, 'nom': t['nom'], 'source': t['source'],
        'unite': 'dp, comme dans le theme.json du Voxel',
        'police': {'famille': p['famille'], 'graisses': sorted(p['poids']), 'licence': 'SIL Open Font License 1.1', 'repli': 'sans-serif' if p['famille'] == 'Rubik' else 'serif',
                   'fichiers': polices(p, o.polices, os.path.join(base, 'polices')), 'tailles_sp': p['tailles_sp'], 'majuscules': []},
        'couleurs': couleurs,
        'contrastes_wcag': dict(res, note='Texte ≥ 4,5:1 ; bords des boutons et « Fin du tour » ≥ 3:1 sur le panneau ; « Annuler » inactif volontairement pâle.'),
        'formes': t['formes'],
        'icones': {'dossier': 'icones/96', 'format': 'webp sans perte', 'liste': 'icones/96/icones.json',
                   'note': 'Mêmes noms que art/icones (D-38), rendues dans la matière du thème, en couleurs : pas de teinte « icone » à poser.'},
        'plateau': dict(t['plateau'], sprites='sprites/jour/192 et sprites/nuit/192 (WebP sans perte, 192 × 240, ancre (96 ; 163,2)), mêmes noms que le Voxel',
                        joints_entre_cases=True,
                        note_nuit='Les sprites « nuit » vont avec le mode sombre (D-33) ; la nuit du jeu pose « voile_nuit » par-dessus (D-32). Aube et soir : teinte posée à l’affichage (PE-04).'),
    }
    with open(os.path.join(base, 'theme.json'), 'w', encoding='utf-8') as f:
        json.dump(js, f, ensure_ascii=False, indent=1)
    print('theme.json écrit', min(v for k, v in res.items() if 'texte' in k.split(' : ')[1].split(' sur ')[0] or 'gain' in k or 'vivres' in k))


main()
