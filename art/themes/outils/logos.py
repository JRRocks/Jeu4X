# Logos de spécialité des unités et icônes d'écart de la fiche (D-48, S2 : docs/game-design/specialites.md, § 2 et § 4).
# Logo : un rond de la couleur de la famille et le symbole en clair par-dessus (deux couleurs, lisible à 24 dp).
# Icône d'écart : pictogramme seul, à côté d'un chiffre (« +2 »), comme les icônes des menus.
import math

from icones_menus import C, aplat, anneau, arc, dessin, disque, etoile, fleche, pion, pointe_arc, rect, trait
from lib import mix

FAMILLE = {'exploration': '#3E9A4A', 'melee': '#C8402E', 'tir': '#3D6FC6', 'monture': '#C98A1E', 'soutien': '#7A5CC8'}
CLAIR = '#FBF6EC'


# ---------- Symboles (centrés en cx, cy, taille s) ----------
def s_boussole(cx, cy, s, col, z, pointe=None):
    anneau(cx, cy, 0.3 * s, 0.07 * s, col, z)
    aplat([(cx, cy + 0.24 * s), (cx + 0.07 * s, cy), (cx, cy - 0.24 * s), (cx - 0.07 * s, cy)], col, z + 0.01)
    aplat([(cx, cy + 0.24 * s), (cx + 0.07 * s, cy), (cx - 0.07 * s, cy)], pointe or C['rouge'], z + 0.03)


def s_lance(cx, cy, s, col, z):
    aplat([(cx, cy + 0.42 * s), (cx + 0.13 * s, cy + 0.12 * s), (cx + 0.05 * s, cy - 0.02 * s), (cx - 0.05 * s, cy - 0.02 * s), (cx - 0.13 * s, cy + 0.12 * s)], col, z)
    trait([(cx, cy - 0.02 * s), (cx, cy - 0.4 * s)], 0.07 * s, col, z)


def s_arc(cx, cy, s, col, z):
    pts = arc(cx - 0.36 * s, cy, 0.42 * s, -55, 55, 12)
    trait(pts, 0.07 * s, col, z)
    trait([pts[0], pts[-1]], 0.025 * s, col, z)
    fleche(cx - 0.28 * s, cy, cx + 0.38 * s, cy, 0.05 * s, col, z + 0.01, 0.13 * s)


def s_fer(cx, cy, s, col, z):
    anneau(cx, cy + 0.02 * s, 0.26 * s, 0.11 * s, col, z, -20, 200)
    for a in (10, 60, 120, 170):
        x, y = cx + 0.26 * s * math.cos(math.radians(a)), cy + 0.02 * s + 0.26 * s * math.sin(math.radians(a))
        disque(x, y, 0.025 * s, mix(col, '#000000', 0.45), z + 0.03, 0.1, 8)


def s_rempart(cx, cy, s, col, z, fissure=None):
    rect(cx - 0.38 * s, cy - 0.36 * s, cx + 0.38 * s, cy + 0.06 * s, col, z)
    for x in (-0.38, -0.1, 0.18):
        rect(cx + x * s, cy + 0.06 * s, cx + (x + 0.2) * s, cy + 0.2 * s, col, z)
    if fissure:
        trait([(cx + 0.02 * s, cy + 0.06 * s), (cx - 0.06 * s, cy - 0.06 * s), (cx + 0.04 * s, cy - 0.16 * s), (cx - 0.04 * s, cy - 0.34 * s)], 0.05 * s, fissure, z + 0.03)


def s_aller_retour(cx, cy, s, col, z):
    fleche(cx - 0.36 * s, cy + 0.13 * s, cx + 0.38 * s, cy + 0.13 * s, 0.08 * s, col, z, 0.16 * s)
    fleche(cx + 0.36 * s, cy - 0.15 * s, cx - 0.38 * s, cy - 0.15 * s, 0.08 * s, col, z, 0.16 * s)


def s_pavois(cx, cy, s, col, z, filet=None):
    aplat([(cx - 0.22 * s, cy + 0.4 * s), (cx + 0.22 * s, cy + 0.4 * s), (cx + 0.24 * s, cy - 0.22 * s), (cx, cy - 0.42 * s), (cx - 0.24 * s, cy - 0.22 * s)], col, z)
    if filet:
        trait([(cx, cy + 0.32 * s), (cx, cy - 0.3 * s)], 0.05 * s, filet, z + 0.03)


def s_lunette(cx, cy, s, col, z):
    trait([(cx - 0.34 * s, cy - 0.3 * s), (cx + 0.12 * s, cy + 0.06 * s)], 0.13 * s, col, z)
    trait([(cx - 0.4 * s, cy - 0.36 * s), (cx - 0.3 * s, cy - 0.26 * s)], 0.17 * s, col, z)
    etoile(cx + 0.24 * s, cy + 0.24 * s, 0.17 * s, 0.07 * s, col, z)


def s_aile_sommet(cx, cy, s, col, z):
    aplat([(cx - 0.4 * s, cy - 0.38 * s), (cx - 0.02 * s, cy + 0.02 * s), (cx + 0.4 * s, cy - 0.38 * s)], col, z)
    for i, (dx, dy) in enumerate(((-0.34, 0.12), (-0.24, 0.26), (-0.08, 0.34))):   # trois plumes en éventail
        trait([(cx + 0.3 * s, cy + 0.14 * s), (cx + dx * s, cy + dy * s)], (0.1 - i * 0.015) * s, col, z)


def s_cible(cx, cy, s, z):
    disque(cx, cy, 0.36 * s, C['rouge'], z); disque(cx, cy, 0.25 * s, C['blanc'], z + 0.02); disque(cx, cy, 0.13 * s, C['rouge'], z + 0.04)


# ---------- Logos (un rond de la couleur de la famille) ----------
def logo(fam, symbole):
    def f():
        dessin()
        disque(0, 0, 0.46, FAMILLE[fam], 0, 0.08, 32)
        anneau(0, 0, 0.44, 0.04, mix(FAMILLE[fam], '#FFFFFF', 0.35), 0.06)
        symbole(0, 0, 0.92, CLAIR, 0.09)
    return f


LOGOS = {
    'logo_scout': ('exploration', lambda cx, cy, s, col, z: s_boussole(cx, cy, s, col, z, '#E86A4A'), 'Reconnaissance (Éclaireur)'),
    'logo_spearman': ('melee', s_lance, 'Garde (Lancier)'),
    'logo_archer': ('tir', s_arc, 'Tir (Archer)'),
    'logo_rider': ('monture', s_fer, 'Charge (Cavalier)'),
    'logo_catapult': ('tir', lambda cx, cy, s, col, z: (s_rempart(cx, cy - 0.08, s, col, z, FAMILLE['tir']), disque(cx + 0.18 * s, cy + 0.3 * s, 0.11 * s, col, z)), 'Siège (Catapulte)'),
    'logo_ridge_runner': ('melee', s_aller_retour, 'Harcèlement (Coureur de crête)'),
    'logo_shield_bearer': ('soutien', lambda cx, cy, s, col, z: s_pavois(cx, cy, s, col, z, FAMILLE['soutien']), 'Protection (Porte-pavois)'),
    'logo_astronomer': ('exploration', s_lunette, 'Observation (Astronome)'),
    'logo_glider_scout': ('exploration', s_aile_sommet, 'Vol (Guetteur-planeur)'),
}


# ---------- Icônes d'écart ----------
def portee_min():
    dessin(); s_cible(0, 0, 1.15, 0); trait([(-0.2, -0.2), (0.2, 0.2)], 0.09, C['sombre'], 0.07)


def contre(devant, derriere, cd, cr):
    def f():
        dessin(); derriere(0.14, 0.1, 0.75, cr, 0); devant(-0.1, -0.08, 0.85, cd, 0.06)
    return f


def siege():
    dessin(); s_rempart(0, 0.06, 1.1, C['gris'], 0, C['sombre'])


def frappe_repli():
    dessin(); s_aller_retour(0, 0, 1.05, C['rouge'], 0)


def garde():
    dessin(); pion(-0.2, 0.06, 1.1, C['gris'], 0); pion(0.2, 0.06, 1.1, C['gris'], 0)
    s_pavois(0, -0.12, 0.62, C['bleu'], 0.06)


def sans_attaque():
    dessin()
    aplat([(-0.06, -0.1), (0.06, -0.1), (0.06, 0.34), (0, 0.44), (-0.06, 0.34)], C['acier'])
    rect(-0.18, -0.16, 0.18, -0.09, C['or'], 0.01); rect(-0.04, -0.4, 0.04, -0.16, C['brun'])
    trait([(-0.34, -0.34), (0.34, 0.34)], 0.1, C['rouge'], 0.06)


def mise_a_jour():   # colis neuf et étoile : une nouvelle version à installer (D-50)
    dessin()
    rect(-0.36, -0.38, 0.24, 0.12, C['bois'])
    aplat([(-0.36, 0.12), (0.24, 0.12), (0.1, 0.26), (-0.22, 0.26)], mix(C['bois'], '#FFFFFF', 0.25))
    rect(-0.1, -0.38, -0.02, 0.12, mix(C['bois'], '#000000', 0.3), 0.01)
    etoile(0.26, 0.26, 0.22, 0.09, C['or'], 0.05)


ICONES_ECARTS = {
    'icone_mise_a_jour': (mise_a_jour, 'Nouvelle version à installer'),
    'icone_portee_min': (portee_min, 'Portée minimale'),
    'icone_contre_cavalier': (contre(s_lance, s_fer, C['acier'], C['or']), 'Fort contre le Cavalier'),
    'icone_contre_archer': (contre(s_fer, s_arc, C['or'], C['bleu']), 'Fort contre l’Archer'),
    'icone_contre_lancier': (contre(s_arc, s_lance, C['bleu'], C['acier']), 'Fort contre le Lancier'),
    'icone_siege': (siege, 'Siège'),
    'icone_frappe_repli': (frappe_repli, 'Frappe et repli'),
    'icone_garde': (garde, 'Garde ses voisins'),
    'icone_sans_attaque': (sans_attaque, 'Ne peut pas attaquer'),
}
# icônes d'écart déjà dessinées (D-43) : le nom de S2, et l'icône à prendre
ALIAS = {'icone_deplacement': 'icone_deplacer', 'icone_vision': 'icone_spectateur', 'icone_portee': 'icone_portee',
         'icone_lunette': 'icone_lunette', 'icone_montagne': 'icone_montagne'}

ICONES_D48 = {n: logo(f, s) for n, (f, s, _) in LOGOS.items()}
ICONES_D48.update({n: fn for n, (fn, _) in ICONES_ECARTS.items()})
NOMS_D48 = {n: nom for n, (_, _, nom) in LOGOS.items()}
NOMS_D48.update({n: nom for n, (_, nom) in ICONES_ECARTS.items()})
