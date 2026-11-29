# Scène témoin de l'essai 0.1.48, relevée case par case sur les deux captures (jour, tour 1 ; nuit, tour 7).
# Repère : case (c, r) au centre (c, -r) du monde ; c vers la droite et le bas de l'écran, r vers la gauche et le bas.
# Bords de la carte : r = 6 (bord bas-gauche) et c = 6 (bord bas-droit). Hors carte : la table.

TERRAIN = {
    # r : {c: terrain}
    1: {0: 'F', 1: 'M', 2: 'F'},
    2: {-1: 'F', 0: 'F', 1: 'E', 2: 'E', 3: 'E', 4: 'E', 5: 'F'},
    3: {-2: 'P', -1: 'F', 0: 'F', 1: 'P', 2: 'P', 3: 'E', 4: 'E', 5: 'F', 6: 'M'},
    4: {-1: 'E', 0: 'E', 1: 'P', 2: 'E', 3: 'P', 4: 'F', 5: 'C', 6: 'M'},
    5: {-1: 'E', 0: 'E', 1: 'P', 2: 'P', 3: 'P', 4: 'P', 5: 'P', 6: 'P'},
    6: {-1: 'E', 0: 'E', 1: 'P', 2: 'P', 3: 'C', 4: 'C', 5: 'P', 6: 'P'},
}

JOUR = {
    'vues': {(c, r) for r in range(2, 7) for c in range(0, 7) if (c, r) not in {(0, 2), (6, 2)}} | {(0, 3)},
    'souvenirs': set(),
    'lieux': {(3, 4): ('capitale', 'crocs', 1), (3, 6): ('village',), (6, 6): ('village',), (0, 3): ('ruine',)},
    'unites': {(2, 5): ('crocs', 'lancier'), (4, 5): ('crocs', 'lancier')},
    'centre': (3.13, 4.87),          # case vue au centre de l'écran
    'monstres': {}, 'antres': set(),
}

NUIT = {
    'vues': {(c, r) for r in TERRAIN for c in TERRAIN[r]} - {(-2, 3), (1, 1), (0, 1), (2, 1)},
    'souvenirs': {(-2, 3), (1, 1), (0, 1), (2, 1)},
    'lieux': {(3, 4): ('capitale', 'crocs', 2), (6, 6): ('ville', 'crocs', 2), (-2, 3): ('ville', 'mur', 1), (5, 3): ('antre',)},
    'unites': {(0, 3): ('crocs', 'lancier'), (1, 4): ('crocs', 'lancier'), (1, 5): ('crocs', 'lancier'), (1, 6): ('crocs', 'lancier'),
               (3, 4): ('crocs', 'lancier'), (3, 6): ('crocs', 'lancier'), (5, 5): ('crocs', 'lancier'), (0, 2): ('mur', 'pavois')},
    'monstres': {(4, 4): 'tide_howler'},
    'antres': {(5, 3)},
    'centre': (2.35, 4.95),
}
