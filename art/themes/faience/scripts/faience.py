# Thème Faïence (DB-008, D-41) : pièces de céramique émaillée, blanc laiteux, bleu de cobalt, reflets, filets d'or.
# Modèles communs : ../../art-deco/scripts/formes.py ; rendu : ../../art-deco/scripts/rendu.py --theme faience.
import math
import os
import sys

import bpy

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'art-deco', 'scripts'))
import formes as F  # noqa: E402
from formes import biseau, boite, boule, cyl, mix  # noqa: E402

JOUR = {
    'P': '#86BF6E', 'F': '#2F7F6A', 'C': '#E2A95E', 'M': '#AAB6D4', 'E': '#1F4FB0', 'N': '#EEF0F6',
    'blanc': '#F4F1E8', 'cobalt': '#2A4FA8', 'or': '#E6B84A', 'clair': '#FBF8F0',
    'feuille': '#2F7F6A', 'feuille2': '#4FA58A', 'tronc': '#6A4A3A', 'roche2': '#B8C2D8', 'neige': '#FFFFFF',
    'mur': '#FBF8F0', 'pierre': '#F1ECE0', 'pierre2': '#D6D0C2', 'bois': '#3A3550', 'bois2': '#4A4560', 'metal': '#E6B84A',
    'peau': '#F6E6D6', 'corne': '#FFFFFF', 'plume': '#FFFFFF', 'corde': '#FBF8F0', 'fenetre': '#2A4FA8',
    'tente': '#F8F4EA', 'tente2': '#2A4FA8', 'cheval': '#F4EFE4', 'cheval2': '#2A4FA8', 'sable': '#EAD7A8',
    'ble': '#F0B42A', 'ble2': '#D89A20', 'baie': '#C8342A', 'nuage': '#FBFBF8',
    'brume': '#3A4AB0', 'brume2': '#A8B4F0', 'maree': '#1F6A8A', 'algue': '#3F9A70', 'lueur_c': '#2A3A9A', 'oeil': '#E8FF6A', 'gouffre': '#0E1430',
    'crocs': '#C8342A', 'crocs2': '#8A1A14', 'murc': '#F0B42A', 'murc2': '#B07A10', 'veil': '#1F3AA0', 'veil2': '#14246A',
    'vents': '#FBF8F0', 'vents2': '#3A9A8A',
}
NUIT = {
    'P': '#4E7A4A', 'F': '#1C5446', 'C': '#9A7244', 'M': '#6E7894', 'E': '#14306E', 'N': '#283868',
    'blanc': '#B8BCCA', 'cobalt': '#3A5ECC', 'or': '#F0C858', 'clair': '#D8DCE8',
    'feuille': '#1C5446', 'feuille2': '#2E7262', 'tronc': '#46302A', 'roche2': '#7A84A0', 'neige': '#D0D6E8',
    'mur': '#C8CAD4', 'pierre': '#B4B2B0', 'pierre2': '#98968E', 'bois': '#2A2640', 'bois2': '#36324E', 'metal': '#F0C858',
    'peau': '#CCB8A8', 'corne': '#D8DCE8', 'plume': '#D8DCE8', 'corde': '#D8DCE8', 'fenetre': '#FFC46A',
    'tente': '#B4B4BC', 'tente2': '#3A5ECC', 'cheval': '#B8B6B4', 'cheval2': '#3A5ECC', 'sable': '#9A8C6E',
    'ble': '#B08A28', 'ble2': '#94721C', 'baie': '#A82A24', 'nuage': '#3E4A80',
    'brume': '#6070E8', 'brume2': '#C0CAFF', 'maree': '#3A90AA', 'algue': '#4AAA80', 'lueur_c': '#3A4AB8', 'oeil': '#E8FF6A', 'gouffre': '#060A1C',
    'crocs': '#F05040', 'crocs2': '#B02A20', 'murc': '#FFD040', 'murc2': '#C89018', 'veil': '#5A78F0', 'veil2': '#2A40A8',
    'vents': '#E6E8F0', 'vents2': '#4ACCB8',
}


def lin(c):
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def rgba(h):
    h = h.lstrip('#')
    return tuple(lin(int(h[i:i + 2], 16) / 255) for i in (0, 2, 4)) + (1.0,)


class Faience(F.Style):
    T = 0.2
    nom = 'faience'

    def matiere(self, col, genre):
        m = bpy.data.materials.new('f' + col + genre)
        m.use_nodes = True
        b = m.node_tree.nodes['Principled BSDF']
        b.inputs['Base Color'].default_value = rgba(col)
        b.inputs['Roughness'].default_value = 0.14
        b.inputs['Coat Weight'].default_value = 0.8
        b.inputs['Coat Roughness'].default_value = 0.05
        if genre in ('or', 'metal'):
            b.inputs['Metallic'].default_value = 1.0
            b.inputs['Roughness'].default_value = 0.22
            b.inputs['Coat Weight'].default_value = 0.0
        if genre in ('oeil', 'lueur', 'feu') or (genre == 'fenetre' and self.nuit):
            b.inputs['Emission Color'].default_value = rgba(col)
            b.inputs['Emission Strength'].default_value = 4.0
        return m

    @staticmethod
    def lumiere(sc, nuit):
        """Un peu moins de soleil que les autres thèmes : l'émail renvoie beaucoup de lumière."""
        sun = sc.objects['soleil']
        bg = sc.world.node_tree.nodes['Background']
        if nuit:
            sun.data.energy = 2.0
            sun.data.color = (0.72, 0.8, 1.0)
            bg.inputs['Color'].default_value = (0.4, 0.48, 0.85, 1)
            bg.inputs['Strength'].default_value = 0.6
        else:
            sun.data.energy = 2.7
            sun.data.angle = math.radians(6)
            bg.inputs['Strength'].default_value = 0.75

    def case(self, t, rnd):
        T, p = self.T, self.p
        biseau(boite(0, 0, 0, 0.985, 0.985, T * 0.45, p['blanc']), 0.02, 3)
        biseau(boite(0, 0, T * 0.4, 0.99, 0.99, T * 0.25, p['cobalt']), 0.012, 2)       # bande de cobalt
        top = {'P': p['P'], 'F': p['F'], 'C': p['C'], 'M': p['M'], 'E': p['E'], 'N': p['N']}[t]
        haut = T - (0.03 if t == 'E' else 0)
        biseau(boite(0, 0, T * 0.62, 0.975, 0.975, haut - T * 0.62, p['blanc']), 0.03, 4)
        biseau(boite(0, 0, haut - 0.012, 0.9, 0.9, 0.014, top), 0.01, 3)               # émail coloré du dessus
        if t == 'P':   # petites fleurs peintes au cobalt
            for (x, y) in [(-0.25, 0.2), (0.2, -0.25), (0.25, 0.22), (-0.2, -0.18)]:
                for a in range(4):
                    boule(x + 0.025 * math.cos(a * 1.57), y + 0.025 * math.sin(a * 1.57), haut + 0.003, 0.015, 0.015, 0.004, p['cobalt'])

    def arbre(self, x, y, s, rnd):
        p, T = self.p, self.T
        cyl(x, y, T, 0.12 * s, 0.025 * s, 0.022 * s, p['tronc'], 10)
        boule(x, y, T + 0.2 * s, 0.11 * s, 0.11 * s, 0.13 * s, p['feuille'] if rnd.random() < 0.5 else p['feuille2'])
        boule(x, y, T + 0.34 * s, 0.018 * s, 0.018 * s, 0.018 * s, p['or'], 'or')

    def montagne(self, rnd):
        p, T = self.p, self.T
        for (x, y, r, h) in [(-0.1, 0.08, 0.26, 0.6), (0.18, -0.16, 0.18, 0.38), (0.22, 0.22, 0.13, 0.26)]:
            cyl(x, y, T, h, r, 0.0, p['roche2'], 24)
            cyl(x, y, T + h * 0.6, h * 0.4 + 0.004, r * 0.4 + 0.005, 0.0, p['neige'], 24)
            cyl(x, y, T + h * 0.6 - 0.006, 0.012, r * 0.42, r * 0.4, p['cobalt'], 24)

    def colline(self, rnd):
        p, T = self.p, self.T
        for (x, y, r, h) in [(0.12, -0.12, 0.3, 0.15), (-0.16, 0.14, 0.24, 0.12)]:
            boule(x, y, T, r, r, h, p['C'])
            boule(x, y, T + h * 0.9, r * 0.25, r * 0.25, h * 0.15, p['cobalt'])

    def nuage(self, rnd):
        p, T = self.p, self.T
        for (x, y, r, z) in [(0.12, 0.12, 0.17, 0.12), (-0.12, 0.1, 0.15, 0.1), (0.08, -0.14, 0.16, 0.11), (-0.1, -0.12, 0.15, 0.14), (0, 0, 0.2, 0.2)]:
            boule(x, y, T + z, r, r, r * 0.85, p['nuage'])

    def eau(self, rnd):
        p, T = self.p, self.T
        for (x, y) in [(-0.15, -0.1), (0.12, 0.16), (0.2, -0.18)]:
            boite(x, y, T - 0.03, 0.03, 0.14, 0.006, p['clair'])

    def plaine(self, rnd):
        pass

    def decor_ville(self, k, n):
        pass
