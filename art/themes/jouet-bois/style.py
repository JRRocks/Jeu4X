# Thème « Jouet de bois » (DA-039, D-41) : pièces de bois peint et verni sur une table d'atelier.
# Retouches de S6.6 : nuit moins sombre ; formes et cadrage resserrés (pièces plus grosses, cadrage dans theme.json).
STYLE = {
    'nom': 'Jouet de bois',
    'pal': {'P': '#8DB34D', 'F': '#3D6E48', 'C': '#D59448', 'M': '#ABA398', 'E': '#5AAEE6', 'nuage': '#F7F0E4', 'vierge': '#EFE4D0',
            'crocs': '#C4302B', 'mur_clan': '#E9B23A', 'veil': '#4C4BB8', 'vents': '#4FB5DA'},
    'forme': {'biseau': 0.03, 'segments': 2},
    'matiere': {'rugosite': 0.42, 'brillant': 0.4, 'veine': 7, 'veine_force': 0.22, 'relief': 0.05},
    'lumiere': {'dir': (-0.7, -0.8, 1.2), 'force': 3.4, 'couleur': '#FFE2BF', 'flou': 14, 'ciel': '#FFE9D2', 'ciel_force': 0.8},
    # nuit plus claire que DA-039 : lune plus forte, ciel plus présent
    'lumiere_nuit': {'dir': (0.5, -0.9, 1.3), 'force': 2.3, 'couleur': '#B8C4FF', 'flou': 14, 'ciel': '#4A4C78', 'ciel_force': 0.85},
    'echelle_unites': 1.2,
    'qualite_animations': 80,   # la veine du bois pèse : qualité 80 pour tenir le budget de 1,3 Mo (S7)
    'echelle_lieux': 1.1,
    'teinte': {'jour': {'mul': (1.03, 1.0, 0.95), 'contraste': 1.04}, 'nuit': {'mul': (1.0, 1.0, 1.04), 'add': 0.02}},
    'calques': {
        'jour': {'calque': (255, 248, 235, 140), 'voile_nuit': (30, 34, 78, 96), 'lueur_ville': (255, 190, 110, 150)},
        'nuit': {'calque': (20, 16, 30, 130), 'voile_nuit': (20, 24, 60, 80), 'lueur_ville': (255, 190, 110, 160)},
    },
}
