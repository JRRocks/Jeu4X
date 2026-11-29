# Icône de l'application, écran de lancement et décor d'accueil : une « terre levée » qui flotte.
import math
import random

import bpy
from lib import boule, cylindre, mix, objet
import bmesh
import modeles as M


def placer(fn, dx, dy, dz=0.0):
    """Construit avec fn puis décale tout ce qui vient d'être créé (objets sans parent)."""
    avant = set(bpy.context.scene.objects)
    fn()
    for ob in bpy.context.scene.objects:
        if ob not in avant and ob.parent is None and ob.type in ('MESH', 'EMPTY'):
            ob.location.x += dx
            ob.location.y += dy
            ob.location.z += dz


def dessous(p, r, h, graine=1, cotes=8):
    """Le dessous rocheux d'une terre levée : un cône renversé aux pans irréguliers."""
    bm = bmesh.new()
    bmesh.ops.create_cone(bm, cap_ends=True, segments=cotes, radius1=0.02, radius2=r, depth=h)
    rnd = random.Random(graine)
    for v in bm.verts:
        if v.co.z < h / 2 - 0.01:
            v.co.x += rnd.uniform(-0.12, 0.12) * r
            v.co.y += rnd.uniform(-0.12, 0.12) * r
            v.co.z += rnd.uniform(-0.1, 0.1) * h
    bmesh.ops.translate(bm, vec=(0, 0, -h / 2), verts=bm.verts)
    ob = objet('dessous', bm, mix(p['roche'], '#000000', 0.1))
    ob.rotation_euler = (0, 0, math.radians(45 / cotes * 4))
    return ob


def icone_app(p):
    """Une case de plaine levée, avec une colonne de roche, un arbre et un lancier des Veilleurs."""
    T = 0.2
    M.dalle(p, T, p['P'])
    d = dessous(p, 0.72, 0.75, graine=3, cotes=4)
    d.rotation_euler = (0, 0, math.radians(45))
    col = cylindre('roc', 0.13, 0.1, 0.5, p['M'], loc=(-0.25, 0.22, T - 0.02), rot=(0.05, -0.03, 0.3), cotes=6)
    cylindre('neige', 0.11, 0.07, 0.05, p['neige'], loc=(0, 0, 0.495), cotes=6).parent = col
    M.arbre(p, 0.26, 0.22, T, 1.15, mix(p['F'], '#FFFFFF', 0.06), 2)
    M.arbre(p, 0.05, 0.32, T, 0.9, mix(p['F'], '#000000', 0.05), 3)
    M.socle(p, 'veil', T)
    g = M.groupe('u', rotz=M.FACE)
    ep, rt = M.personnage(p, 'veil', T, 'trapu', g)
    M.rattacher(g, cylindre('hampe', 0.013, 0.013, ep - T + 0.28, p['bois'], loc=(0.15, -0.02, T), cotes=4))
    M.rattacher(g, cylindre('pointe', 0.035, 0.0, 0.08, p['metal'], loc=(0.15, -0.02, ep + 0.28), cotes=4))
    for (x, y, z, r) in [(0.55, -0.55, -0.45, 0.16), (0.7, -0.35, -0.5, 0.12), (-0.6, 0.55, -0.55, 0.13)]:
        boule('nuage', r, p['nuage'], loc=(x, y, z), echelle=(1.3, 1.3, 0.8), subdiv=2)


CARTE = ['MMFPE', 'CFPPE', 'PPPPE', 'FPPCP', 'EPFPM']


def decor(p):
    """Le décor de l'accueil : une terre levée de 5 × 5 cases, une ville, un village, quatre unités, des nuages."""
    T = 0.2
    for r in range(5):
        for c in range(5):
            t = CARTE[r][c]
            x, y = c - 2, 2 - r
            placer(lambda t=t: M.terrain(p, t, T), x, y)
    placer(lambda: M.ville(p, 'veil', 3, T), 0, 0)
    placer(lambda: M.capitale(p, 'veil', T), 0, 0)
    placer(lambda: M.village(p, T), 1, 1)
    placer(lambda: M.ruine(p, T), -1, -1)
    for (k, typ, c, r) in [('veil', 'lancier', 1, 2), ('crocs', 'coureur', 3, 3), ('mur', 'pavois', 2, 1), ('vents', 'planeur', 3, 2)]:
        placer(lambda k=k, typ=typ: M.unite(p, k, typ, T, 'trapu'), c - 2, 2 - r)
    d = dessous(p, 3.5, 4.6, graine=7, cotes=4)
    d.rotation_euler = (0, 0, math.radians(45))
    rnd = random.Random(5)
    for i in range(14):
        a = i * 2 * math.pi / 14 + rnd.uniform(-0.2, 0.2)
        rr = rnd.uniform(2.7, 3.4)
        boule('nuage', rnd.uniform(0.4, 0.7), p['nuage'], loc=(math.cos(a) * rr * 0.8, math.sin(a) * rr * 0.8, rnd.uniform(-3.2, -0.8)), echelle=(1.4, 1.4, 0.7), subdiv=2)
    for (x, y, z) in [(-3.5, 2.5, 1.2), (3.0, 3.2, 1.6)]:
        for j in range(3):
            boule('nuage_haut', 0.3 - j * 0.06, p['nuage'], loc=(x + j * 0.35, y - j * 0.1, z + (0.08 if j == 1 else 0)), echelle=(1.3, 1.3, 0.75), subdiv=2)
