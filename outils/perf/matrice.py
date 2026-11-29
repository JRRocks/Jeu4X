# Calcule la matrice d'images proposée et ses variantes à partir des mesures de S7.
# Entrées : docs/performances/mesures/inventaire.json et mesures_blender.json. Sortie : tableau Markdown.
# Ce sont des calculs, fondés sur les poids et les temps mesurés sur le PC.
import json, os
R = os.path.join(os.path.dirname(__file__), '..', '..', 'docs', 'performances', 'mesures')
inv = json.load(open(os.path.join(R, 'inventaire.json')))['actuel']
bl = json.load(open(os.path.join(R, 'mesures_blender.json')))
E = 86                                      # sprites par palette aujourd'hui
TAILLES = {96: 'jour/96', 192: 'jour/192', 288: 'jour/288'}
sec192 = sum(x['secondes'] for x in bl['rendus']) / len(bl['rendus'])
MO = 1e6

def ligne(nom, angles, moments, lumieres, tailles):
    combos = E * angles * moments * lumieres
    n = combos * len(tailles)
    png = sum(combos * inv[TAILLES[t]]['par_image']['png'] for t in tailles)
    wsp = sum(combos * inv[TAILLES[t]]['par_image']['webp_sans_perte'] for t in tailles)
    wq = sum(combos * inv[TAILLES[t]]['par_image']['webp_q85'] for t in tailles)
    # mémoire : un jeu complet (un angle, un moment, une lumière) décodé, à la plus grande taille utile
    jeu = E * max(inv[TAILLES[t]]['par_image']['decode_octets'] for t in tailles)
    tout = sum(combos * inv[TAILLES[t]]['par_image']['decode_octets'] for t in tailles)
    heures = sum(combos * sec192 * (t / 192) ** 2 for t in tailles) / 3600
    ns = f'{n:,}'.replace(',', ' ')
    return f'| {nom} | {ns} | {png/MO:.1f} | {wsp/MO:.1f} | {wq/MO:.1f} | {jeu/2**20:.0f} | {tout/2**30:.2f} | {heures:.1f} |'

print('| Cas | Images | APK PNG (Mo) | APK WebP sans perte (Mo) | APK WebP q85 (Mo) | Mémoire, un jeu affiché (Mio) | Mémoire, tout décodé (Gio) | Rendu Blender (h) |')
print('|---|---|---|---|---|---|---|---|')
print(ligne("Aujourd'hui dans l'APK : jour + nuit, 192 px", 1, 2, 1, [192]))
print(ligne('Matrice : 4 angles × 4 moments × 3 lumières × 3 tailles', 4, 4, 3, [96, 192, 288]))
print(ligne('Matrice à 8 angles', 8, 4, 3, [96, 192, 288]))
print(ligne('Matrice, une seule taille (192 px)', 4, 4, 3, [192]))
print(ligne('Mélange : 4 angles, jour + nuit rendus, le reste par teinte, 192 px', 4, 2, 1, [192]))
print(ligne('Mélange sans rotation du plateau : jour + nuit, teinte, 192 px', 1, 2, 1, [192]))
print(f'\nTemps de rendu mesuré : {sec192:.2f} s par image de 192 px ({bl["mesure"]}, {bl["processeurs"]} processeurs) ; '
      'les autres tailles sont estimées au prorata des pixels.')
