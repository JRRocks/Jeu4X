# Thème « Miniature dorée » (DA-034, D-41) : une maquette sur un bureau, à l'heure dorée.
# Retouche de S6.6 : le flou de maquette est figé dans les images (copies « _flou » des pièces fixes,
# pour les bandes haute et basse de l'écran), sans effet calculé, pour Android 8 à 11.
STYLE = {
    'nom': 'Miniature dorée',
    'pal': {'P': '#8CC63F', 'F': '#2D6A35', 'C': '#D99A4E', 'M': '#9C98A8', 'E': '#2C9AD8', 'nuage': '#FFF8EE', 'vierge': '#F2EBDD'},
    'forme': {'biseau': 0.012, 'segments': 1},
    'matiere': {'rugosite': 0.55, 'brillant': 0.35},
    'lumiere': {'dir': (-1.1, -0.9, 0.75), 'force': 5.0, 'couleur': '#FFD39C', 'flou': 4, 'ciel': '#9DBDFF', 'ciel_force': 0.55},
    'lumiere_nuit': {'dir': (0.8, -0.6, 1.2), 'force': 1.4, 'couleur': '#9DB5FF', 'flou': 4, 'ciel': '#2A3560', 'ciel_force': 0.45},
    'teinte': {'jour': {'mul': (1.05, 1.0, 0.92), 'add': 0.01, 'contraste': 1.06}},
    'flou_bords': 3.2,
    'calques': {
        'jour': {'calque': (255, 246, 230, 140), 'voile_nuit': (24, 30, 70, 110), 'lueur_ville': (255, 180, 90, 170)},
        'nuit': {'calque': (14, 12, 20, 140), 'voile_nuit': (16, 20, 52, 90), 'lueur_ville': (255, 180, 90, 180)},
    },
}
