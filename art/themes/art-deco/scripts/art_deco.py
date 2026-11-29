# Thème Art déco (DB-007, D-41) : dégradés lisses d'aérographe, filets d'or, cyprès, montagnes à facettes,
# nuages en demi-cercles étagés. Modèles communs dans formes.py.
import math

import bpy

import formes as F
from formes import boite, boule, cyl, tige, mix

JOUR = {
    'P': '#9CC49A', 'F': '#3F8A72', 'C': '#E3B77A', 'M': '#C9B8C8', 'E': '#2A7A9A', 'N': '#E8DCC0',
    'socle': '#1D3A4A', 'socle2': '#2A5A64', 'or': '#D9B24A', 'clair': '#F4EAD2',
    'feuille': '#1F5F55', 'feuille2': '#2F8A72', 'tronc': '#5A3A2A', 'roche2': '#8A7A9A', 'neige': '#FBF2DF',
    'mur': '#F4EAD2', 'pierre': '#E6D9BA', 'pierre2': '#C9B890', 'bois': '#3A2A20', 'bois2': '#5A4030', 'metal': '#D9B24A',
    'peau': '#F0CFA8', 'corne': '#F4EAD2', 'plume': '#F4EAD2', 'corde': '#F4EAD2', 'fenetre': '#14213D',
    'tente': '#EFE3C6', 'tente2': '#D9533A', 'cheval': '#C98A5A', 'cheval2': '#8A5A3A', 'sable': '#EAD2A0',
    'ble': '#E8B830', 'ble2': '#C99A2A', 'baie': '#D9533A', 'nuage': '#F4EAD2',
    'brume': '#5A6AB0', 'brume2': '#B8C0E8', 'maree': '#2A7A8A', 'algue': '#4FA080', 'lueur_c': '#2A3560', 'oeil': '#FFE27A', 'gouffre': '#0F1626',
    'crocs': '#D9533A', 'crocs2': '#8A2A1C', 'murc': '#E8B830', 'murc2': '#9A7410', 'veil': '#3A4FA8', 'veil2': '#1F2A6A',
    'vents': '#E8F0EA', 'vents2': '#4FB0A0',
}
NUIT = {
    'P': '#5E7C66', 'F': '#24584C', 'C': '#9A7A54', 'M': '#7A6E86', 'E': '#1A4A66', 'N': '#2A3560',
    'socle': '#0F1E2C', 'socle2': '#163844', 'or': '#E6C25A', 'clair': '#E8DCC0',
    'feuille': '#123E3A', 'feuille2': '#1E5C4C', 'tronc': '#3A2418', 'roche2': '#5A506E', 'neige': '#C8CCDC',
    'mur': '#C8C0AE', 'pierre': '#A49A86', 'pierre2': '#8A806A', 'bois': '#2A1E16', 'bois2': '#3E2E22', 'metal': '#E6C25A',
    'peau': '#C8A888', 'corne': '#E0D6C0', 'plume': '#E0D6C0', 'corde': '#E0D6C0', 'fenetre': '#FFC46A',
    'tente': '#A89E86', 'tente2': '#A8402C', 'cheval': '#8A5E40', 'cheval2': '#5E3E2A', 'sable': '#9A8A6A',
    'ble': '#A88A2A', 'ble2': '#8A7020', 'baie': '#A8402C', 'nuage': '#3A4570',
    'brume': '#7A8AE0', 'brume2': '#C8D0FF', 'maree': '#3E9AAA', 'algue': '#5AB090', 'lueur_c': '#3A4880', 'oeil': '#FFE27A', 'gouffre': '#05080F',
    'crocs': '#F06A4E', 'crocs2': '#B03A28', 'murc': '#FFD24A', 'murc2': '#C09020', 'veil': '#6A80E8', 'veil2': '#34449A',
    'vents': '#E8F0EA', 'vents2': '#5CD0C0',
}


def lin(c):
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def rgba(h):
    h = h.lstrip('#')
    return tuple(lin(int(h[i:i + 2], 16) / 255) for i in (0, 2, 4)) + (1.0,)


class ArtDeco(F.Style):
    T = 0.22
    nom = 'art-deco'

    def matiere(self, col, genre):
        m = bpy.data.materials.new('d' + col + genre)
        m.use_nodes = True
        nt = m.node_tree
        b = nt.nodes['Principled BSDF']
        b.inputs['Roughness'].default_value = 0.55
        b.inputs['Specular IOR Level'].default_value = 0.25
        if genre in ('or', 'metal'):
            b.inputs['Base Color'].default_value = rgba(col)
            b.inputs['Metallic'].default_value = 1.0
            b.inputs['Roughness'].default_value = 0.28
            return m
        if genre == 'plat':
            b.inputs['Base Color'].default_value = rgba(col)
            return m
        if genre in ('oeil', 'lueur', 'feu') or (genre == 'fenetre' and self.nuit):
            b.inputs['Base Color'].default_value = rgba(col)
            b.inputs['Emission Color'].default_value = rgba(col)
            b.inputs['Emission Strength'].default_value = 4.0
            return m
        # dégradé vertical d'aérographe : clair en haut, plus sombre en bas (coordonnées générées de l'objet)
        tc = nt.nodes.new('ShaderNodeTexCoord')
        sep = nt.nodes.new('ShaderNodeSeparateXYZ')
        ramp = nt.nodes.new('ShaderNodeValToRGB')
        ramp.color_ramp.elements[0].color = rgba(mix(col, '#000000', 0.3))
        ramp.color_ramp.elements[1].color = rgba(mix(col, '#FFF8E8', 0.08))
        nt.links.new(tc.outputs['Generated'], sep.inputs[0])
        nt.links.new(sep.outputs['Z'], ramp.inputs['Fac'])
        nt.links.new(ramp.outputs['Color'], b.inputs['Base Color'])
        return m

    def case(self, t, rnd):
        T, p = self.T, self.p
        f = 0.6 if t == 'E' else 0.88
        boite(0, 0, 0, 1.0, 1.0, T * 0.5, p['socle'])
        boite(0, 0, T * 0.5, 1.0, 1.0, T * (f - 0.5), p['socle2'])
        boite(0, 0, T * f - 0.006, 1.002, 1.002, 0.012, p['or'], 'or')      # filet d'or du socle
        top = {'P': p['P'], 'F': p['F'], 'C': p['C'], 'M': p['M'], 'E': p['E'], 'N': p['N']}[t]
        haut = T - (0.03 if t == 'E' else 0)
        bas = T * 0.88 if t != 'E' else T * 0.6
        boite(0, 0, bas, 0.995, 0.995, haut - bas, top, 'plat')
        # cadre d'or sur le dessus
        for (x, y, sx, sy) in [(0.49, 0, 0.012, 0.99), (-0.49, 0, 0.012, 0.99), (0, 0.49, 0.99, 0.012), (0, -0.49, 0.99, 0.012)]:
            boite(x, y, haut, sx, sy, 0.006, p['or'], 'or')
        if t == 'E':   # fines rayures horizontales sur l'eau
            for q in range(-3, 4):
                d = q * 0.12
                boite(d / 2 ** 0.5, -d / 2 ** 0.5, haut, 0.62 - abs(q) * 0.08, 0.008, 0.003, p['or'], 'or', rotz=math.pi / 4)

    def arbre(self, x, y, s, rnd):
        p, T = self.p, self.T
        cyl(x, y, T, 0.06 * s, 0.022 * s, 0.02 * s, p['tronc'], 8)
        cyl(x, y, T + 0.04 * s, 0.48 * s, 0.075 * s, 0.0, p['feuille'] if rnd.random() < 0.5 else p['feuille2'], 16)

    def montagne(self, rnd):
        p, T = self.p, self.T
        for (x, y, r, h) in [(-0.1, 0.08, 0.27, 0.62), (0.18, -0.16, 0.18, 0.4), (0.2, 0.24, 0.14, 0.28)]:
            cyl(x, y, T, h, r, 0.0, p['roche2'], 4, rot=math.pi / 4, lisse=False)
            cyl(x, y, T + h * 0.62, h * 0.38 + 0.003, r * 0.38 + 0.004, 0.0, p['neige'], 4, rot=math.pi / 4, lisse=False)
            tige((x, y, T + h * 0.62), (x, y, T + h), 0.004, p['or'], 'or')

    def colline(self, rnd):
        p, T = self.p, self.T
        for (x, y, r, h) in [(0.12, -0.12, 0.3, 0.14), (-0.16, 0.14, 0.24, 0.11)]:
            for q in range(3):
                cyl(x, y, T + q * h / 3, h / 3, r * (1 - q * 0.3), r * (1 - q * 0.3) * 0.92, mix(p['C'], '#000000', 0.06 * q), 24)

    def nuage(self, rnd):
        p, T = self.p, self.T
        d = 0.70710678
        for (u, z, r, L) in [(0.18, 0.0, 0.16, 0.8), (-0.05, 0.08, 0.15, 0.62), (-0.24, 0.18, 0.12, 0.42)]:
            a = (u * d - L / 2 * d, -u * d - L / 2 * d, T + z)
            b = (u * d + L / 2 * d, -u * d + L / 2 * d, T + z)
            # demi-cylindres couchés : vus de face, des demi-cercles étagés
            tige(a, b, r, p['nuage'], 'base', 24)
            tige((a[0], a[1], a[2] + r), (b[0], b[1], b[2] + r), 0.006, p['or'], 'or')   # filet d'or sur la crête

    def eau(self, rnd):
        pass

    def plaine(self, rnd):
        p, T = self.p, self.T
        for (x, y) in [(-0.2, 0.25), (0.25, -0.15), (0.05, 0.1)]:
            cyl(x, y, T, 0.05, 0.03, 0.0, mix(p['P'], '#000000', 0.2), 6)
