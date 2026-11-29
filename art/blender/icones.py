# Icônes 3D de l'interface : petits objets low poly, même caméra et même lumière que le plateau.
import math

import bpy  # noqa: F401
from lib import boite, boule, cylindre, mix, prisme, toit
import modeles as M

BRANCHE = {'fer': '#B5452E', 'terre': '#4E9A3A', 'souffle': '#3D7FD6'}   # couleurs des trois branches


def socle_rond(c, r=0.42, h=0.06):
    cylindre('socle', r, r, h, c, cotes=10)
    cylindre('liseré', r * 0.92, r * 0.92, h + 0.006, mix(c, '#FFFFFF', 0.25), cotes=10)


# ---------- Ressources et repères ----------
def vivres(p):
    """Gerbe de blé liée et pain rond."""
    for i in range(9):
        a = (i - 4) * 0.13
        cylindre('tige', 0.018, 0.014, 0.55, '#D9A93A', rot=(0, a, 0), cotes=4)
        boule('epi', 0.07, '#E8C65A', loc=(math.sin(a) * 0.6, 0, math.cos(a) * 0.6), echelle=(0.6, 0.6, 1.5), subdiv=0)
    cylindre('lien', 0.075, 0.075, 0.06, '#B5452E', loc=(0, 0, 0.2), cotes=8)
    boule('pain', 0.2, '#C98A3E', loc=(0.12, -0.3, 0.1), echelle=(1, 1, 0.55), subdiv=1)


def points(p):
    """Étendard de victoire : mât, oriflamme dorée et étoile."""
    cylindre('mat', 0.02, 0.02, 0.8, p['bois'], cotes=5)
    boite('oriflamme', 0.01, 0.34, 0.22, p['or'], loc=(0, 0.18, 0.66))
    boule('etoile', 0.07, '#FFFFFF', loc=(0, 0.18, 0.66), echelle=(0.4, 1, 1), subdiv=0)
    cylindre('pied', 0.12, 0.14, 0.06, p['pierre'], cotes=8)


def unites(p):
    """Un pion en cloche, neutre."""
    cylindre('robe', 0.18, 0.1, 0.36, '#8E8C99', cotes=8)
    boule('tete', 0.12, p['peau'], loc=(0, 0, 0.48))


def tour_icone(p):
    """Sablier : fin du tour."""
    for z in (0, 0.62):
        cylindre('plateau', 0.22, 0.22, 0.05, p['bois'], loc=(0, 0, z), cotes=8)
    cylindre('verre_bas', 0.16, 0.03, 0.29, '#BFE3F2', loc=(0, 0, 0.05), cotes=8)
    cylindre('verre_haut', 0.03, 0.16, 0.29, '#BFE3F2', loc=(0, 0, 0.33), cotes=8)
    cylindre('sable', 0.13, 0.02, 0.12, '#E8C65A', loc=(0, 0, 0.05), cotes=8)
    for a in (0.6, 2.7, 4.8):
        cylindre('montant', 0.015, 0.015, 0.62, p['bois'], loc=(math.cos(a) * 0.19, math.sin(a) * 0.19, 0), cotes=4)


# ---------- Actions ----------
def fortifier(p):
    boite('ecu', 0.06, 0.42, 0.5, '#4A6FA5', loc=(0, 0, 0.28))
    boite('bande', 0.065, 0.08, 0.5, '#FFFFFF', loc=(0, 0, 0.28))
    boite('bande2', 0.065, 0.42, 0.08, '#FFFFFF', loc=(0, 0, 0.36))
    prisme('pointe', [(0, -0.21), (0, 0.21), (0, 0)], 0.06, '#4A6FA5', loc=(0, 0, 0.03))


def soigner(p):
    """Fiole verte et feuille."""
    cylindre('fiole', 0.16, 0.16, 0.26, '#5FB36A', cotes=8)
    cylindre('col', 0.06, 0.06, 0.14, '#BFE3F2', loc=(0, 0, 0.26), cotes=6)
    cylindre('bouchon', 0.07, 0.07, 0.05, p['bois'], loc=(0, 0, 0.4), cotes=6)
    boite('croix_v', 0.02, 0.06, 0.18, '#FFFFFF', loc=(0.16, 0, 0.13), rot=(0, 0, 0))
    boite('croix_h', 0.02, 0.18, 0.06, '#FFFFFF', loc=(0.16, 0, 0.13))


def attaquer(p):
    for s in (-1, 1):
        boite('lame', 0.05, 0.03, 0.6, p['metal'], loc=(0, s * 0.0, 0.32), rot=(s * 0.7, 0, 0))
        boite('garde', 0.04, 0.2, 0.04, p['laiton'], loc=(0, s * 0.13, 0.12), rot=(s * 0.7, 0, 0))
        cylindre('poignee', 0.025, 0.025, 0.12, p['bois'], loc=(0, s * 0.2, 0.02), rot=(s * 0.7, 0, 0), cotes=5)


def deplacer(p):
    """Bottes de marche."""
    for y in (-0.12, 0.14):
        boite('tige', 0.14, 0.12, 0.26, '#7A5232', loc=(-0.05, y, 0.2))
        boite('pied', 0.3, 0.13, 0.08, '#5A3B22', loc=(0.04, y, 0.04))


def rallier(p):
    """Drapeau planté dans une motte."""
    boule('motte', 0.25, '#9CCF63', echelle=(1, 1, 0.35), subdiv=1)
    cylindre('mat', 0.02, 0.02, 0.7, p['bois'], loc=(0, 0, 0.02), cotes=5)
    boite('drapeau', 0.01, 0.3, 0.2, '#FFFFFF', loc=(0, 0.15, 0.6))


def prendre(p):
    rallier(p)
    boite('bande', 0.012, 0.3, 0.06, '#B5452E', loc=(0, 0.15, 0.6))


def agrandir(p):
    M.maison(p, 0, 0, 2.2, 0, p['veil'])
    boite('plus_v', 0.06, 0.06, 0.28, '#2E8B57', loc=(0.26, -0.26, 0.42))
    boite('plus_h', 0.06, 0.28, 0.06, '#2E8B57', loc=(0.26, -0.26, 0.42))


def produire(p):
    """Enclume et marteau."""
    boite('pied', 0.18, 0.12, 0.16, '#5C5A66', loc=(0, 0, 0.08))
    boite('table', 0.42, 0.2, 0.1, '#7C7A88', loc=(0, 0, 0.2))
    prisme('bec', [(0.21, -0.1), (0.21, 0.1), (0.36, 0)], 0.1, '#7C7A88', loc=(0, 0, 0.15))
    cylindre('manche', 0.02, 0.02, 0.4, p['bois'], loc=(-0.05, 0.1, 0.26), rot=(0.9, 0, 0), cotes=5)
    boite('tete', 0.12, 0.08, 0.08, p['metal'], loc=(-0.05, -0.2, 0.52), rot=(0.9, 0, 0))


def exploiter(p):
    """Pioche."""
    cylindre('manche', 0.025, 0.025, 0.7, p['bois'], rot=(0, 0.5, 0), cotes=5)
    prisme('fer', [(-0.28, 0), (0, 0.05), (0.28, 0), (0, -0.02)], 0.05, p['metal'], loc=(0.17, -0.025, 0.6))


def batir(p):
    """Truelle et briques."""
    for i, (x, z) in enumerate([(-0.15, 0), (0.15, 0), (0, 0.12)]):
        boite('brique', 0.28, 0.14, 0.11, '#C2643A', loc=(x, 0, z + 0.055))
    prisme('lame', [(0, 0), (0.22, -0.1), (0.22, 0.1)], 0.015, p['metal'], loc=(0.05, 0, 0.3))
    cylindre('manche', 0.02, 0.02, 0.16, p['bois'], loc=(0.0, 0, 0.3), rot=(0, -1.2, 0), cotes=5)


def rechercher(p):
    """Livre ouvert, en V, pages blanches."""
    for s in (-1, 1):
        boite('couverture', 0.36, 0.26, 0.03, '#3D7FD6', loc=(0, s * 0.12, 0.08), rot=(s * 0.35, 0, 0))
        boite('pages', 0.32, 0.23, 0.05, '#F3E2B5', loc=(0, s * 0.11, 0.12), rot=(s * 0.35, 0, 0))
        for i in range(3):
            boite('ligne', 0.22, 0.012, 0.052, '#8A7A60', loc=(0, s * (0.06 + i * 0.05), 0.125 + (0.02 + i * 0.017)), rot=(s * 0.35, 0, 0))
    boite('dos', 0.36, 0.04, 0.05, mix('#3D7FD6', '#000000', 0.3), loc=(0, 0, 0.03))


def lunette(p):
    cylindre('tube', 0.07, 0.05, 0.5, p['laiton'], rot=(0, 1.0, 0), cotes=8)
    cylindre('bague', 0.08, 0.08, 0.05, p['bois'], loc=(0.12, 0, 0.08), rot=(0, 1.0, 0), cotes=8)
    for a in (0.5, 2.6, 4.7):
        cylindre('pied', 0.012, 0.012, 0.3, p['bois'], loc=(0.05, 0, 0.0), rot=(0.4 * math.cos(a), 0.4 * math.sin(a), 0), cotes=4)


def renvoyer(p):
    """Croix de bois : renvoyer une unité."""
    for s in (-1, 1):
        boite('barre', 0.08, 0.08, 0.6, '#B5452E', loc=(0, 0, 0.3), rot=(s * 0.78, 0, 0))


def annuler(p):
    """Flèche courbe de retour."""
    pts = [(math.cos(a) * 0.3, math.sin(a) * 0.3) for a in [math.radians(-30 + d * 21) for d in range(11)]]
    pts += [(math.cos(a) * 0.2, math.sin(a) * 0.2) for a in [math.radians(180 - d * 21) for d in range(11)]]
    arc = prisme('arc', pts, 0.1, '#555B66', loc=(0, 0.05, 0.3))
    arc.rotation_euler = (math.radians(90), 0, math.radians(45))
    tete = prisme('pointe', [(-0.08, 0.0), (-0.42, 0.0), (-0.25, -0.22)], 0.1, '#555B66', loc=(0, 0.05, 0.3))
    tete.rotation_euler = (math.radians(90), 0, math.radians(45))


def evolution(p):
    """Arbre à trois branches colorées (l'écran d'évolution)."""
    cylindre('tronc', 0.05, 0.04, 0.3, p['bois'], cotes=6)
    for (c, a) in zip(BRANCHE.values(), (-0.8, 0, 0.8)):
        cylindre('branche', 0.03, 0.025, 0.25, p['bois'], loc=(0, 0, 0.28), rot=(a, 0, 0), cotes=5)
        boule('fruit', 0.1, c, loc=(0, math.sin(a) * 0.25, 0.28 + math.cos(a) * 0.25), subdiv=1)


# ---------- Avancées ----------
def av_arcs(p):
    pts = [(math.cos(a) * 0.3, math.sin(a) * 0.3) for a in [math.radians(-70 + d * 14) for d in range(11)]]
    pts += [(math.cos(a) * 0.26, math.sin(a) * 0.26) for a in [math.radians(70 - d * 14) for d in range(11)]]
    arc = prisme('arc', pts, 0.04, p['bois_clair'], loc=(0, 0, 0.35))
    arc.rotation_euler = (math.radians(90), 0, 0)
    cylindre('corde', 0.006, 0.006, 0.56, '#EEEEEE', loc=(0.1, 0, 0.07), cotes=3)
    cylindre('fleche', 0.012, 0.012, 0.5, p['bois'], loc=(-0.2, 0, 0.35), rot=(0, math.radians(90), 0), cotes=4)
    cylindre('pointe', 0.035, 0, 0.08, p['metal'], loc=(0.3, 0, 0.35), rot=(0, math.radians(90), 0), cotes=4)


def av_dressage(p):
    """Fer à cheval."""
    for i in range(9):
        a = math.radians(-20 + i * 27.5)
        boite('fer', 0.07, 0.07, 0.09, p['metal'], loc=(0, math.cos(a) * 0.22, 0.25 + math.sin(a) * 0.22), rot=(a, 0, 0))


def av_remparts(p):
    M.remparts(p, 0.0, 'avant')


def av_forge(p):
    produire(p)
    boule('braise', 0.07, '#FF7A2F', loc=(0.1, 0.05, 0.3), subdiv=0)


def av_champs(p):
    M.champ(p, 0.0)


def av_carrieres(p):
    boite('bloc', 0.3, 0.3, 0.22, p['pierre'], loc=(0, 0, 0.11))
    boite('bloc2', 0.2, 0.2, 0.16, mix(p['pierre'], '#000000', 0.1), loc=(0.1, 0.2, 0.3))
    exploiter_petit = cylindre('manche', 0.02, 0.02, 0.5, p['bois'], loc=(-0.2, -0.2, 0), rot=(0, 0.4, 0), cotes=5)
    del exploiter_petit


def av_marches(p):
    M.marche(p, 0.0)


def av_greniers(p):
    """Grenier rond sur pilotis."""
    for a in (0.4, 2.0, 3.6, 5.2):
        cylindre('pilotis', 0.025, 0.025, 0.12, p['bois'], loc=(math.cos(a) * 0.15, math.sin(a) * 0.15, 0), cotes=4)
    cylindre('silo', 0.22, 0.22, 0.32, p['mur'], loc=(0, 0, 0.12), cotes=10)
    cylindre('toit', 0.28, 0.0, 0.24, '#C2643A', loc=(0, 0, 0.44), cotes=10)


def av_sentiers(p):
    """Poteau indicateur."""
    cylindre('poteau', 0.025, 0.025, 0.7, p['bois'], cotes=5)
    for z, a in ((0.58, 0.4), (0.42, -0.5)):
        boite('panneau', 0.04, 0.32, 0.1, p['bois_clair'], loc=(0, 0.1, z), rot=(0, 0, a))
    for x, y in [(0.2, -0.25), (-0.15, -0.35), (0.3, 0.1)]:
        boite('pave', 0.12, 0.12, 0.03, p['pierre'], loc=(x, y, 0.015))


def av_mecanique(p):
    """Engrenage."""
    pts = []
    for i in range(24):
        a = i * 2 * math.pi / 24
        r = 0.32 if (i // 2) % 2 == 0 else 0.25
        pts.append((math.cos(a) * r, math.sin(a) * r))
    g = prisme('engrenage', pts, 0.1, '#7C7A88', loc=(0, 0, 0.35))
    g.rotation_euler = (math.radians(90), 0, math.radians(45))
    cylindre('axe', 0.08, 0.08, 0.16, p['laiton'], loc=(0, 0, 0.35), rot=(math.radians(90), 0, math.radians(45)), cotes=8)


def av_cartographes(p):
    """Carte dépliée et boussole."""
    for i, x in enumerate((-0.18, 0.0, 0.18)):
        boite('pli', 0.18, 0.42, 0.02, mix('#F3E2B5', '#000000', 0.06 * (i % 2)), loc=(x, 0, 0.04 + (0.03 if i % 2 else 0)), rot=(0, (0.15 if i % 2 else -0.15), 0))
    boite('route', 0.5, 0.035, 0.03, '#B5452E', loc=(0, 0.05, 0.07), rot=(0, 0, 0.5))
    cylindre('boussole', 0.13, 0.13, 0.06, p['laiton'], loc=(0.18, -0.2, 0.06), cotes=10)
    cylindre('cadran', 0.1, 0.1, 0.065, '#FFFFFF', loc=(0.18, -0.2, 0.065), cotes=10)
    prisme('aiguille', [(-0.08, 0), (0, 0.025), (0.08, 0), (0, -0.025)], 0.02, '#B5452E', loc=(0.18, -0.2, 0.125))


def av_ecoles(p):
    rechercher(p)
    boule('lampe', 0.06, p['or'], loc=(0.15, -0.25, 0.06), subdiv=0)


def merveille_icone(p, quoi):
    {'arene': M.arene, 'verger': M.verger, 'tour': M.merveille}[quoi](p, 'veil', 0.0)


def av_razzia(p):
    """Sac de butin."""
    boule('sac', 0.24, '#A47A50', echelle=(1, 1, 1.05), subdiv=1, alea=0.05)
    cylindre('noeud', 0.08, 0.05, 0.12, '#7A5232', loc=(0, 0, 0.22), cotes=6)
    for i, c in enumerate(['#F3B01D', '#F3B01D', '#E8C65A']):
        cylindre('piece', 0.06, 0.06, 0.02, c, loc=(0.25 + i * 0.03, -0.15 + i * 0.12, 0.0 + i * 0.02), cotes=8)


def av_pierres(p):
    """Pierres levées."""
    for (x, y, h) in [(-0.18, 0.1, 0.5), (0.15, 0.18, 0.4), (0.05, -0.18, 0.6)]:
        boite('menhir', 0.12, 0.1, h, p['pierre'], loc=(x, y, h / 2), rot=(0.05, -0.05, x))


def av_ciel(p):
    """Lecture du ciel : croissant de lune et étoiles."""
    pts = [(math.cos(a) * 0.3, math.sin(a) * 0.3) for a in [math.radians(40 + d * 28) for d in range(11)]]
    pts += [(math.cos(a) * 0.22 + 0.07, math.sin(a) * 0.22) for a in [math.radians(320 - d * 28) for d in range(11)]]
    lune = prisme('lune', pts, 0.06, p['or'], loc=(0, 0, 0.35))
    lune.rotation_euler = (math.radians(90), 0, math.radians(45))
    for (x, z) in [(0.25, 0.65), (-0.05, 0.75)]:
        boule('etoile', 0.05, '#FFFFFF', loc=(x, -x, z), subdiv=0)


def av_vent(p):
    """Pistes du vent : plume."""
    pts = [(0, 0), (0.08, 0.15), (0.06, 0.4), (0, 0.55), (-0.06, 0.4), (-0.08, 0.15)]
    pl = prisme('plume', pts, 0.02, '#BFE3F2', loc=(0, 0, 0.1))
    pl.rotation_euler = (math.radians(90), 0.4, math.radians(45))
    cylindre('tige', 0.01, 0.005, 0.6, '#FFFFFF', loc=(0, 0, 0.05), rot=(0, 0.4, 0), cotes=4)


# ---------- Clans ----------
def clan(p, k):
    """Emblème de clan : le socle et la coiffe, sans corps."""
    M.socle(p, k, 0.0)
    g = M.groupe('g', rotz=M.FACE)
    rt = 0.13
    M.rattacher(g, boule('tete', rt, p['peau'], loc=(0, 0, 0.2), subdiv=1))
    M.coiffe(p, k, g, 0.2 + rt, rt)


ICONES = {
    'icone_vivres': vivres, 'icone_points': points, 'icone_unites': unites, 'icone_fin_tour': tour_icone,
    'icone_fortifier': fortifier, 'icone_soigner': soigner, 'icone_attaquer': attaquer, 'icone_deplacer': deplacer,
    'icone_rallier': rallier, 'icone_prendre': prendre, 'icone_agrandir': agrandir, 'icone_produire': produire,
    'icone_exploiter': exploiter, 'icone_batir': batir, 'icone_rechercher': rechercher, 'icone_lunette': lunette,
    'icone_renvoyer': renvoyer, 'icone_annuler': annuler, 'icone_evolution': evolution,
    'avancee_arcs': av_arcs, 'avancee_dressage': av_dressage, 'avancee_walls_tech': av_remparts, 'avancee_forge': av_forge,
    'avancee_arena': lambda p: merveille_icone(p, 'arene'),
    'avancee_fields': av_champs, 'avancee_quarries': av_carrieres, 'avancee_markets': av_marches, 'avancee_granaries': av_greniers,
    'avancee_great_orchard': lambda p: merveille_icone(p, 'verger'),
    'avancee_trails': av_sentiers, 'avancee_mechanics': av_mecanique, 'avancee_cartographers': av_cartographes, 'avancee_schools': av_ecoles,
    'avancee_mist_tower': lambda p: merveille_icone(p, 'tour'),
    'avancee_raid': av_razzia, 'avancee_standing_stones': av_pierres, 'avancee_sky_reading': av_ciel, 'avancee_wind_trails': av_vent,
    'batiment_walls': av_remparts, 'batiment_market': av_marches,
    'exploitation_field': av_champs, 'exploitation_gathering': lambda p: M.cueillette(p, 0.0), 'exploitation_quarry': lambda p: M.carriere(p, 0.0),
}
for _k in ['crocs', 'mur', 'veil', 'vents']:
    ICONES[f'clan_{_k}'] = (lambda k: lambda p: clan(p, k))(_k)


# ---------- Ajouts pour S1 (ville, savoir, menu, recommencer) ----------
def ville_icone(p):
    """Trois maisons serrées autour d'une tour : la ville, sans couleur de clan."""
    socle_rond(p['herbe'] if 'herbe' in p else '#7DBE4F', r=0.5)
    for (x, y, f) in [(-0.16, 0.14, 1.5), (0.16, -0.16, 1.3), (0.2, 0.2, 1.1)]:
        M.maison(p, x, y, f, 0.06, '#B5452E')
    cylindre('tour', 0.09, 0.09, 0.42, p['pierre'], loc=(-0.14, -0.16, 0.06), cotes=6)
    cylindre('toit_tour', 0.12, 0.0, 0.16, '#B5452E', loc=(-0.14, -0.16, 0.48), cotes=6)


def savoir(p):
    """Rouleau déplié et plume : le savoir."""
    boite('feuille', 0.46, 0.34, 0.015, '#F3E2B5', loc=(0, 0, 0.1))
    for s in (-1, 1):
        cylindre('rouleau', 0.05, 0.05, 0.4, '#E3CB92', loc=(s * 0.23, -0.2, 0.12), rot=(-math.pi / 2, 0, 0), cotes=8)
    for i in range(3):
        boite('ligne', 0.012, 0.24, 0.017, '#8A7A60', loc=(-0.1 + i * 0.08, 0, 0.11))
    prisme('plume', [(0, 0), (0.06, 0.2), (0, 0.45), (-0.03, 0.2)], 0.012, '#FFFFFF', loc=(0.12, 0.05, 0.12)).rotation_euler = (0.9, 0, -0.5)


def menu(p):
    """Trois dalles empilées : le menu."""
    for i in range(3):
        boite('dalle', 0.52, 0.52, 0.07, mix('#555B66', '#FFFFFF', 0.15 * i), loc=(0, 0, 0.05 + i * 0.13))
        boite('dessus', 0.5, 0.5, 0.01, mix('#7A818C', '#FFFFFF', 0.15 * i), loc=(0, 0, 0.09 + i * 0.13))


def recommencer(p):
    """Flèche en boucle presque fermée : recommencer."""
    pts = [(math.cos(a) * 0.3, math.sin(a) * 0.3) for a in [math.radians(60 + d * 27) for d in range(11)]]
    pts += [(math.cos(a) * 0.2, math.sin(a) * 0.2) for a in [math.radians(330 - d * 27) for d in range(11)]]
    arc = prisme('boucle', pts, 0.1, '#2E8B57', loc=(0, 0.05, 0.3))
    arc.rotation_euler = (math.radians(90), 0, math.radians(45))
    a = math.radians(60)
    cx, cy = math.cos(a) * 0.25, math.sin(a) * 0.25
    tete = prisme('pointe', [(cx + 0.14 * math.cos(a), cy + 0.14 * math.sin(a)), (cx - 0.14 * math.cos(a), cy - 0.14 * math.sin(a)), (cx + 0.18 * math.sin(a), cy - 0.18 * math.cos(a))], 0.1, '#2E8B57', loc=(0, 0.05, 0.3))
    tete.rotation_euler = (math.radians(90), 0, math.radians(45))


ICONES.update({'icone_ville': ville_icone, 'icone_savoir': savoir, 'icone_defense': fortifier,
               'icone_menu': menu, 'icone_recommencer': recommencer})


# ---------- Nuit du jeu (nuit.md) ----------
def horizon(p):
    boite('sol', 0.7, 0.7, 0.08, '#4E9A3A', loc=(0, 0, 0.04))
    boite('terre', 0.7, 0.7, 0.08, '#8A6A48', loc=(0, 0, -0.04))


def soir(p):
    """Croissant de lune qui monte derrière une dalle : le soir tombe."""
    horizon(p)
    pts = [(math.cos(a) * 0.26, math.sin(a) * 0.26) for a in [math.radians(-110 + d * 22) for d in range(11)]]
    pts += [(math.cos(a) * 0.2 + 0.09, math.sin(a) * 0.2) for a in [math.radians(110 - d * 22) for d in range(11)]]
    lune = prisme('lune', pts, 0.07, '#F3D35A', loc=(-0.15, 0.05, 0.4))
    lune.rotation_euler = (math.radians(90), 0, math.radians(45))
    for (x, y, z) in [(0.15, -0.2, 0.62), (0.25, 0.05, 0.5), (-0.05, -0.3, 0.75)]:
        boule('etoile', 0.03, '#FFFFFF', loc=(x, y, z), subdiv=0)


def aube(p):
    """Soleil à moitié levé derrière une dalle, rayons : l'aube se lève."""
    horizon(p)
    s = cylindre('soleil', 0.24, 0.24, 0.07, '#F3B01D', loc=(-0.12, 0.12, 0.1), cotes=12)
    s.rotation_euler = (math.radians(90), 0, math.radians(45))
    for i in range(7):
        a = math.radians(10 + i * 26.7)
        boule('rayon', 0.04, '#F7CF5A', loc=(-0.12 + 0.36 * math.cos(a) * 0.707, 0.12 + 0.36 * math.cos(a) * 0.707, 0.1 + 0.36 * math.sin(a)), subdiv=0)


def combler(p):
    """Pelle plantée dans un tas de pierres : combler un antre."""
    for (x, y, r, g) in [(0, 0, 0.18, 1), (0.12, -0.12, 0.12, 2), (-0.12, 0.1, 0.11, 3)]:
        boule('pierre', r, p['roche'], loc=(x, y, r * 0.6), echelle=(1, 1, 0.8), subdiv=1, alea=0.03, graine=g)
    cylindre('manche', 0.02, 0.02, 0.5, p['bois'], loc=(0.05, 0.05, 0.2), rot=(0.3, 0.25, 0), cotes=5)
    boite('lame', 0.14, 0.02, 0.16, p['metal'], loc=(0.03, 0.0, 0.16), rot=(0.3, 0.25, 0))


ICONES.update({'icone_soir': soir, 'icone_aube': aube, 'icone_combler': combler})
