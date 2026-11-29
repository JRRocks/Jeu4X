# Effets animés, image par image : chaque fonction construit l'état de l'effet à l'instant t (0 → 1).
# Pas de transparence de matière : un éclat « s'éteint » en rétrécissant.
import math
import random

import bpy  # noqa: F401
from lib import boite, boule, cylindre, mix
import modeles as M

T = 0.2          # dessus de la case
Z0 = T + 0.28    # hauteur du torse d'une unité


def cloche(t, pic=0.35):
    """Monte vite jusqu'au pic, puis redescend à zéro."""
    return t / pic if t < pic else max(0.0, 1 - (t - pic) / (1 - pic))


def impact(p, t):
    """Éclat blanc et jaune qui jaillit du point de choc."""
    rnd = random.Random(1)
    s = cloche(t, 0.25)
    boule('coeur', 0.22 * s + 0.001, '#FFF3B0', loc=(0, 0, Z0), subdiv=1)
    for i in range(10):
        a, b = rnd.uniform(0, 2 * math.pi), rnd.uniform(-0.6, 0.9)
        d = 0.1 + 0.5 * t
        boite('eclat', 0.08 * (1 - t) + 0.001, 0.03, 0.2 * (1 - t) + 0.001, '#FFFFFF' if i % 2 else '#F3B01D',
              loc=(math.cos(a) * math.cos(b) * d, math.sin(a) * math.cos(b) * d, Z0 + math.sin(b) * d), rot=(a, b, 0))


def degats(p, t):
    """Étincelles rouges qui montent et s'éteignent."""
    rnd = random.Random(2)
    for i in range(12):
        a = rnd.uniform(0, 2 * math.pi)
        r = 0.1 + 0.25 * t
        sz = 0.085 * cloche(t, 0.2) + 0.001
        boule('etincelle', sz, '#E04A3A' if i % 3 else '#FF9A80', loc=(math.cos(a) * r, math.sin(a) * r, Z0 + 0.35 * t + rnd.uniform(-0.05, 0.1)), subdiv=0)


def detruit(p, t):
    """Nuage de poussière et débris qui volent."""
    rnd = random.Random(3)
    s = cloche(t, 0.4)
    for i in range(7):
        a = i * 2 * math.pi / 7
        r = 0.08 + 0.26 * t
        boule('poussiere', (0.08 + 0.08 * rnd.random()) * s + 0.001, '#D9CDB8', loc=(math.cos(a) * r, math.sin(a) * r, T + 0.08 + 0.3 * t), echelle=(1, 1, 0.8), subdiv=1)
    for i in range(6):
        a = rnd.uniform(0, 2 * math.pi)
        d = 0.35 * t
        h = T + 0.1 + 0.5 * t - 0.9 * t * t
        boite('debris', 0.05 * (1 - t * 0.7), 0.04, 0.03, mix(p['bois'], '#000000', 0.1 * (i % 2)), loc=(math.cos(a) * d, math.sin(a) * d, max(T, h)), rot=(t * 6 + i, t * 4, i))


def capture(p, t):
    """Anneau doré qui s'élève et étoiles qui tournent : la case change de mains."""
    s = cloche(t, 0.5)
    r = 0.35 + 0.05 * t
    M.anneau_forme('anneau', r, r - 0.06 * s - 0.001, 0.04 * s + 0.001, p['or'], T + 0.6 * t)
    for i in range(5):
        a = i * 2 * math.pi / 5 + t * 4
        boule('etoile', 0.06 * s + 0.001, '#FFFFFF', loc=(math.cos(a) * 0.3, math.sin(a) * 0.3, T + 0.15 + 0.5 * t), subdiv=0)


def construction(p, t):
    """Poussière au sol et planches qui se posent."""
    rnd = random.Random(5)
    s = cloche(t, 0.3)
    for i in range(8):
        a = i * 2 * math.pi / 8
        r = 0.2 + 0.2 * t
        boule('poussiere', 0.07 * s + 0.001, '#E2D6C0', loc=(math.cos(a) * r, math.sin(a) * r, T + 0.04), echelle=(1, 1, 0.6), subdiv=1)
    for i in range(3):
        arrivee = min(1.0, max(0.0, (t - i * 0.2) * 2.5))
        boite('planche', 0.3, 0.06, 0.03, p['bois_clair'], loc=(rnd.uniform(-0.1, 0.1), -0.05 + i * 0.07, T + 0.05 + i * 0.035 + (1 - arrivee) * 0.5), rot=(0, 0, 0.3 * i))
    if t > 0.5:
        boule('etincelle', 0.05 * cloche((t - 0.5) * 2, 0.3) + 0.001, '#FFF3B0', loc=(0.1, 0, T + 0.2), subdiv=0)


def croissance(p, t):
    """Feuilles vertes et éclats dorés qui montent en spirale."""
    for i in range(8):
        a = i * 2 * math.pi / 8 + t * 3
        r = 0.32 - 0.12 * t
        s = cloche(t, 0.5)
        if i % 2:
            boite('feuille', 0.13 * s + 0.001, 0.02, 0.07 * s + 0.001, '#5FB36A', loc=(math.cos(a) * r, math.sin(a) * r, T + 0.05 + 0.6 * t + i * 0.02), rot=(0.5, a, a))
        else:
            boule('eclat', 0.06 * s + 0.001, p['or'], loc=(math.cos(a) * r, math.sin(a) * r, T + 0.05 + 0.6 * t + i * 0.02), subdiv=0)


EFFETS = {'impact': impact, 'degats': degats, 'detruit': detruit, 'capture': capture, 'construction': construction, 'croissance': croissance}
