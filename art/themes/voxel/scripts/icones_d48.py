# Logos de spécialité des unités et icônes des écarts (D-48), d'après S2
# (docs/game-design/specialites.md et specialites.json, branche s2-game-design, 64cd630).
# Logos : pastille à la couleur de la famille (exploration, mêlée, tir, monture, soutien) et signe blanc.
# Écarts : signe seul, à poser à côté d'un chiffre (« +2 ») ; ceux qui existent déjà parmi les icônes des menus sont repris.
import math

from icones_d43 import BLANC, OR, ROUGE, SOMBRE, arc, barre, cercle, disque, etoile, pastille, pion, plaque, pointe

FAMILLE = {'exploration': '#2F9A8A', 'melee': '#C8402E', 'tir': '#E07A20', 'monture': '#8E5A3A', 'soutien': '#3D6FD6'}
ACIER, BOIS, PIERRE = '#C9D2DC', '#8A5A2A', '#B8B0A0'


# ---------- signes (u, v dans [-0,5 ; 0,5]) ; w0 = hauteur du relief ----------
def s_boussole(col, w0=0.1):
    arc(0, 0, 0.27, 0.33, 0, 2 * math.pi, col, w0, 0.06, 24)
    plaque([(0, 0.26), (0.1, 0), (-0.1, 0)], ROUGE if col == BLANC else col, w0, 0.12)   # nord
    plaque([(0, -0.26), (0.1, 0), (-0.1, 0)], col, w0, 0.12)


def s_pointe_lance(col, w0=0.1, s=1.0, cx=0.0, cy=0.0):
    plaque([(cx, cy + 0.34 * s), (cx + 0.12 * s, cy + 0.06 * s), (cx, cy - 0.04 * s), (cx - 0.12 * s, cy + 0.06 * s)], col, w0, 0.1)
    barre(cx, cy - 0.02 * s, cx, cy - 0.34 * s, 0.07 * s, col, w0, 0.08)


def s_arc(col, w0=0.1, s=1.0, cx=0.0, cy=0.0, fleche=True):
    arc(cx - 0.1 * s, cy, 0.26 * s, 0.33 * s, -math.pi / 2.4, math.pi / 2.4, col, w0, 0.08, 12)
    barre(cx + 0.09 * s, cy + 0.27 * s, cx - 0.1 * s, cy, 0.025 * s, col, w0, 0.06)
    barre(cx - 0.1 * s, cy, cx + 0.09 * s, cy - 0.27 * s, 0.025 * s, col, w0, 0.06)
    if fleche:
        barre(cx - 0.12 * s, cy, cx + 0.3 * s, cy, 0.05 * s, col, w0, 0.08)
        pointe(cx + 0.34 * s, cy, 0, 0.09 * s, col, w0, 0.08)


def s_fer(col, w0=0.1, s=1.0, cx=0.0, cy=0.0):
    arc(cx, cy, 0.18 * s, 0.3 * s, math.radians(-50), math.radians(230), col, w0, 0.1, 16)
    for a in (150, 110, 70, 30):
        r = math.radians(a)
        disque(cx + 0.24 * s * math.cos(r), cy + 0.24 * s * math.sin(r), 0.025 * s, SOMBRE, w0 + 0.1, 0.02)


def s_rempart_fendu(col, w0=0.1, pierre=True):
    plaque([(-0.36, -0.34), (0.36, -0.34), (0.36, 0.14), (-0.36, 0.14)], col, w0, 0.08)
    for x in (-0.36, -0.08, 0.2):
        plaque([(x, 0.14), (x + 0.16, 0.14), (x + 0.16, 0.26), (x, 0.26)], col, w0, 0.08)
    # fissure (sombre) en zigzag
    for (a, b) in [((0.02, 0.26), (-0.06, 0.06)), ((-0.06, 0.06), (0.06, -0.1)), ((0.06, -0.1), (-0.02, -0.34))]:
        barre(a[0], a[1], b[0], b[1], 0.05, SOMBRE, w0 + 0.08, 0.02)
    if pierre:
        disque(0.24, 0.36, 0.1, SOMBRE, w0 + 0.08, 0.06)


def s_aller_retour(col, w0=0.1):
    barre(-0.3, 0.1, 0.18, 0.1, 0.07, col, w0, 0.08)
    pointe(0.24, 0.1, 0, 0.12, col, w0, 0.08)
    barre(0.3, -0.12, -0.18, -0.12, 0.07, col, w0, 0.08)
    pointe(-0.24, -0.12, math.pi, 0.12, col, w0, 0.08)


def s_bouclier(col, w0=0.1, s=1.0, cx=0.0, cy=0.0):
    plaque([(cx - 0.26 * s, cy + 0.32 * s), (cx + 0.26 * s, cy + 0.32 * s), (cx + 0.26 * s, cy - 0.02 * s), (cx, cy - 0.36 * s), (cx - 0.26 * s, cy - 0.02 * s)], col, w0, 0.1)


def s_lunette_etoile(col, w0=0.1):
    barre(-0.3, -0.24, 0.12, 0.08, 0.12, col, w0, 0.1)
    barre(0.1, 0.06, 0.24, 0.16, 0.16, col, w0, 0.1)
    etoile(0.2, 0.32, 0.12, OR, w0, 0.1)


def s_aile_sommet(col, w0=0.1):
    """Un oiseau planeur (deux ailes en V ouvert) au-dessus d'un sommet pointu."""
    plaque([(-0.3, -0.36), (0.3, -0.36), (0.0, 0.04)], col, w0, 0.08)
    barre(-0.3, 0.3, -0.02, 0.18, 0.07, col, w0, 0.08)
    barre(0.02, 0.18, 0.3, 0.3, 0.07, col, w0, 0.08)


def s_botte(col, w0=0.0):
    plaque([(-0.12, 0.4), (0.12, 0.4), (0.12, -0.18), (0.36, -0.22), (0.36, -0.4), (-0.12, -0.4)], col, w0, 0.14)
    plaque([(-0.14, 0.4), (0.14, 0.4), (0.14, 0.3), (-0.14, 0.3)], mix_sombre(col), w0 + 0.14, 0.02)


def mix_sombre(c):
    A = [int(c.lstrip('#')[i:i + 2], 16) for i in (0, 2, 4)]
    return '#' + ''.join('%02X' % round(x * 0.7) for x in A)


# ---------- logos (pastille de famille) ----------
def logo(famille, signe):
    def f(p):
        pastille(FAMILLE[famille])
        signe(BLANC)
    return f


# ---------- icônes des écarts (signe seul) ----------
def deplacement(p):
    s_botte(BOIS)


def portee_min(p):
    disque(0, 0, 0.42, ROUGE, 0.0, 0.08)
    disque(0, 0, 0.3, BLANC, 0.08, 0.02)
    disque(0, 0, 0.18, ROUGE, 0.1, 0.02)
    barre(-0.3, -0.3, 0.3, 0.3, 0.09, SOMBRE, 0.12, 0.04)


def contre(dessus, dessous):
    """Le signe qui l'emporte, posé sur celui qu'il bat (plus petit, en retrait)."""
    def f(p):
        dessous(SOMBRE, 0.0)
        dessus(OR, 0.12)
    return f


def _fer_bas(col, w0):
    s_fer(col, w0, 0.8, 0.12, -0.14)


def _arc_bas(col, w0):
    s_arc(col, w0, 0.8, 0.08, -0.12, fleche=False)


def _lance_bas(col, w0):
    s_pointe_lance(col, w0, 0.8, 0.14, -0.12)


def _lance_haut(col, w0):
    s_pointe_lance(col, w0, 1.0, -0.1, 0.06)


def _fer_haut(col, w0):
    s_fer(col, w0, 0.9, -0.1, 0.1)


def _arc_haut(col, w0):
    s_arc(col, w0, 0.9, -0.08, 0.08)


def siege(p):
    s_rempart_fendu('#9AA2AE', 0.0, pierre=False)


def frappe_repli(p):
    s_aller_retour(ROUGE, 0.0)


def garde(p):
    pion(-0.18, -0.06, 1.0, '#5E6472', 0.0, 0.1)
    pion(0.18, -0.06, 1.0, '#5E6472', 0.0, 0.1)
    s_bouclier('#3D6FD6', 0.1, 0.55, 0.0, 0.04)


def sans_attaque(p):
    plaque([(-0.05, -0.1), (0.05, -0.1), (0.05, 0.34), (0, 0.44), (-0.05, 0.34)], ACIER, 0.0, 0.1)
    barre(-0.18, -0.11, 0.18, -0.11, 0.07, BOIS, 0.0, 0.12)
    barre(0, -0.13, 0, -0.34, 0.07, BOIS, 0.0, 0.1)
    barre(-0.34, -0.34, 0.34, 0.34, 0.09, ROUGE, 0.14, 0.04)


def mise_a_jour(p):
    """Nouvelle version à installer (D-50) : double chevron qui monte et petite étoile neuve, sur pastille turquoise."""
    pastille('#1F8A8A')
    for dy in (-0.24, 0.04):
        barre(-0.24, dy, 0.0, dy + 0.16, 0.08, BLANC)
        barre(0.0, dy + 0.16, 0.24, dy, 0.08, BLANC)
    etoile(0.24, 0.26, 0.12, OR, 0.12, 0.06)


D48 = {
    'icone_mise_a_jour': (mise_a_jour, 'Nouvelle version à installer', True),
    'specialite_eclaireur': (logo('exploration', s_boussole), 'Reconnaissance', True),
    'specialite_lancier': (logo('melee', s_pointe_lance), 'Garde', True),
    'specialite_archer': (logo('tir', s_arc), 'Tir', True),
    'specialite_cavalier': (logo('monture', s_fer), 'Charge', True),
    'specialite_catapulte': (logo('tir', s_rempart_fendu), 'Siège', True),
    'specialite_coureur': (logo('melee', s_aller_retour), 'Harcèlement', True),
    'specialite_pavois': (logo('soutien', s_bouclier), 'Protection', True),
    'specialite_astronome': (logo('soutien', s_lunette_etoile), 'Observation', True),
    'specialite_planeur': (logo('exploration', s_aile_sommet), 'Vol', True),
    'ecart_deplacement': (deplacement, 'Déplacement', True),
    'ecart_portee_min': (portee_min, 'Portée minimale', True),
    'ecart_contre_cavalier': (contre(_lance_haut, _fer_bas), 'Fort contre le Cavalier', True),
    'ecart_contre_archer': (contre(_fer_haut, _arc_bas), 'Fort contre l’Archer', True),
    'ecart_contre_lancier': (contre(_arc_haut, _lance_bas), 'Fort contre le Lancier', True),
    'ecart_siege': (siege, 'Siège', True),
    'ecart_frappe_repli': (frappe_repli, 'Frappe puis se replie', True),
    'ecart_garde': (garde, 'Garde ses voisins', True),
    'ecart_sans_attaque': (sans_attaque, 'N’attaque pas', True),
}

# écarts déjà dessinés parmi les icônes des menus (D-45) : repris tels quels, sans nouveau fichier
ECARTS = {
    'deplacement': 'ecart_deplacement', 'vision': 'icone_spectateur', 'portee': 'icone_portee', 'portee_min': 'ecart_portee_min',
    'contre_cavalier': 'ecart_contre_cavalier', 'contre_archer': 'ecart_contre_archer', 'contre_lancier': 'ecart_contre_lancier',
    'siege': 'ecart_siege', 'frappe_repli': 'ecart_frappe_repli', 'garde': 'ecart_garde', 'sans_attaque': 'ecart_sans_attaque',
    'lunette': 'icone_lunette', 'montagne': 'icone_montagne',
}
LOGOS = {'Eclaireur': 'specialite_eclaireur', 'Lancier': 'specialite_lancier', 'Archer': 'specialite_archer', 'Cavalier': 'specialite_cavalier',
         'Catapulte': 'specialite_catapulte', 'Coureur': 'specialite_coureur', 'Pavois': 'specialite_pavois', 'Astronome': 'specialite_astronome',
         'Planeur': 'specialite_planeur'}
