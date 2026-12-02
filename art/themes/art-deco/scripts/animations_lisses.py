# Animations des unités des thèmes lisses de S6.2 (Art déco, Faïence) : mêmes gestes et même format que le Voxel
# (D-56, D-57 ; art/themes/voxel/scripts/animations_voxel.py). Les modèles de formes.py sont découpés en pièces
# articulées : chaque pièce est bâtie à sa place de repos, puis rattachée à un pivot (objet vide) que le geste fait bouger.
#   python animations_lisses.py --theme art-deco|faience [--taille 192] [--seul lancier,archer] [--echantillons 32]
import argparse
import importlib
import json
import math
import os
import sys
import tempfile

ICI = os.path.dirname(os.path.abspath(__file__))
THEMES = os.path.abspath(os.path.join(ICI, '..', '..'))
RACINE = os.path.abspath(os.path.join(THEMES, '..', '..'))
sys.path.insert(0, os.path.join(RACINE, 'art', 'blender'))
sys.path.insert(0, ICI)
sys.path.insert(0, os.path.join(THEMES, 'voxel', 'scripts'))
import bpy  # noqa: E402
from mathutils import Vector  # noqa: E402
import lib  # noqa: E402
import formes as F  # noqa: E402
import animations_voxel as AV  # noqa: E402  (gestes, courbes, format)

ETOILE = '#FFD240'


class PieceL:
    """Pivot (objet vide) ; ce que `bati()` crée est rattaché au pivot sans bouger (repos)."""

    def __init__(self, nom, pivot, parent=None, bati=None):
        self.nom, self.p = nom, Vector(pivot)
        self.e = bpy.data.objects.new(nom, None)
        bpy.context.scene.collection.objects.link(self.e)
        self.e.rotation_mode = 'ZYX'
        if parent:
            self.e.parent = parent.e
            self.base = self.p - parent.p
        else:
            self.base = self.p.copy()
        self.e.location = self.base
        self.rot0 = Vector((0, 0, 0))
        bpy.context.view_layer.update()
        self.inv = self.e.matrix_world.inverted()   # pivot au repos
        if bati:
            self.ajoute(bati)

    def ajoute(self, bati):
        avant = set(bpy.data.objects)
        bati()
        for ob in set(bpy.data.objects) - avant:
            if ob.parent is None:
                ob.parent = self.e
                ob.matrix_parent_inverse = self.inv
        return self

    def vider(self):
        for ob in list(self.e.children):
            bpy.data.objects.remove(ob, do_unlink=True)

    cacher = AV.Piece.cacher
    pose = AV.Piece.pose


class Nul:
    def pose(self, **k):
        pass

    def cacher(self, oui):
        pass


def perso(k, extra=None, h=0.26, x=0.0, z=None, parent=None):
    T = F.S.T
    z = T if z is None else z
    u = {'bras_d': Nul(), 'bras_g': Nul()}
    u['racine'] = PieceL('racine', (0, 0, T))

    def b():
        ht = F.corps(x, 0, z, k, h)
        F.coiffe(x, 0, ht, k)
        u['ht'] = ht
        if extra:
            extra()
    u['corps'] = PieceL('corps', (x, 0, z), parent or u['racine'], b)
    return u


def m_lancier(k):
    T, p = F.S.T, F.S.p
    u = perso(k)
    u['arme'] = PieceL('lance', (0.02, 0.17, T + 0.18), u['corps'], lambda: (
        F.tige((0.02, 0.17, T), (0.02, 0.17, T + 0.62), 0.012, p['bois']),
        F.cyl(0.02, 0.17, T + 0.62, 0.1, 0.03, 0.0, p['metal'], 6, 'metal')))
    return u


def m_eclaireur(k):
    T, p = F.S.T, F.S.p
    u = perso(k)
    u['arme'] = PieceL('hampe', (0.02, 0.17, T + 0.18), u['corps'], lambda: (
        F.tige((0.02, 0.17, T), (0.02, 0.17, T + 0.62), 0.011, p['bois']),
        F.boite(0.02, 0.24, T + 0.46, 0.01, 0.14, 0.13, F.cc(k))))
    return u


def m_archer(k):
    T, p = F.S.T, F.S.p
    u = perso(k, lambda: F.cyl(-0.12, -0.05, T + 0.12, 0.2, 0.035, 0.035, p['bois2'], 8))
    wy = 0.17
    u['arme'] = PieceL('arc', (0.02, wy + 0.02, T + 0.26), u['corps'], lambda: [
        F.tige(a, b, 0.014, p['bois']) for (a, b) in [((0.02, wy, T + 0.06), (0.02, wy + 0.05, T + 0.26)),
                                                        ((0.02, wy + 0.05, T + 0.26), (0.02, wy, T + 0.46))]])
    u['corde'] = PieceL('corde', (0.02, wy + 0.02, T + 0.26), u['corps'])
    return u


def corde_lisse(u, p, tirage):
    T, wy = F.S.T, 0.17
    c = u['corde']
    c.vider()
    n = (0.02, wy - tirage * AV.G, T + 0.26)
    c.ajoute(lambda: (F.tige((0.02, wy, T + 0.06), n, 0.004, F.S.p['corde']), F.tige(n, (0.02, wy, T + 0.46), 0.004, F.S.p['corde'])))


def m_coureur(k):
    T, p, d = F.S.T, F.S.p, F.cc(k, True)
    u = perso(k, lambda: F.tige((-0.08, -0.02, T + 0.25), (-0.24, -0.06, T + 0.22), 0.025, d))
    for nom, s in (('bras_d', 1), ('bras_g', -1)):   # les lames tiennent lieu de bras : le geste les lève et les croise
        u[nom] = PieceL(nom, (0.06, s * 0.15, T + 0.14), u['corps'],
                        (lambda s: lambda: F.tige((0.06, s * 0.15, T + 0.14), (0.14, s * 0.18, T + 0.3), 0.012, p['metal'], 'metal'))(s))
    return u


def m_pavois(k):
    T, p, d = F.S.T, F.S.p, F.cc(k, True)
    u = perso(k)
    u['arme'] = PieceL('bouclier', (0.17, 0, T + 0.02), u['corps'], lambda: (
        F.boite(0.17, 0, T + 0.02, 0.03, 0.3, 0.36, d), F.boite(0.19, 0, T + 0.15, 0.02, 0.1, 0.1, p['or'], 'or')))
    return u


def etoile_baton(x, y, z, r):
    """L'étoile du bâton, dans sa propre matière (elle s'allume pour la lunette)."""
    bm = __import__('bmesh').new()
    pts = []
    for i in range(10):
        a = i * math.pi / 5 + math.pi / 2
        rr = r if i % 2 == 0 else r * 0.45
        pts.append(bm.verts.new((x, y + math.cos(a) * rr, z + math.sin(a) * rr)))
    bm.faces.new(pts)
    ob = F.objet(bm, ETOILE, 'or', 'etoile_baton')
    ob.modifiers.new('s', 'SOLIDIFY').thickness = 0.02


def m_astronome(k):
    T, p = F.S.T, F.S.p
    u = perso(k)
    u['arme'] = PieceL('baton', (0.02, 0.17, T + 0.18), u['corps'], lambda: (
        F.tige((0.02, 0.17, T), (0.02, 0.17, T + 0.6), 0.012, p['bois']), etoile_baton(0.02, 0.17, T + 0.65, 0.06)))
    u['lunette'] = PieceL('lunette', (0.08, -0.12, T + 0.2), u['corps'], lambda: (
        F.tige((0.08, -0.12, T + 0.2), (0.2, -0.16, T + 0.3), 0.018, p['metal'], 'metal')))
    return u


def m_planeur(k):
    import bmesh
    T, p, c = F.S.T, F.S.p, F.cc(k)
    u = perso(k)
    ht = u['ht']

    def b():
        F.tige((0, 0, ht), (0, 0, ht + 0.12), 0.01, p['bois'])
        bm = bmesh.new()
        v = [bm.verts.new(q) for q in [(0.06, 0, ht + 0.13), (-0.12, -0.36, ht + 0.06), (-0.16, 0, ht + 0.15), (-0.12, 0.36, ht + 0.06)]]
        bm.faces.new(v)
        ob = F.objet(bm, c, 'base', 'aile')
        ob.modifiers.new('s', 'SOLIDIFY').thickness = 0.012
    u['ailes'] = PieceL('ailes', (0, 0, ht), u['corps'], b)
    return u


def m_catapulte(k):
    T, p, c = F.S.T, F.S.p, F.cc(k)
    u = {'bras_d': Nul(), 'bras_g': Nul()}
    u['racine'] = PieceL('racine', (0, 0, T))

    def b():
        for s in (-0.12, 0.12):
            F.boite(0, s, T + 0.04, 0.4, 0.04, 0.05, p['bois2'])
            for a in (-0.14, 0.14):
                F.cyl(a, s + (0.03 if s > 0 else -0.03), T, 0.08, 0.05, 0.05, p['bois2'], 12, rot=0)
        F.boite(-0.02, 0, T + 0.09, 0.06, 0.22, 0.16, p['bois'])
        F.tige((0.16, 0.0, T + 0.04), (0.16, 0.0, T + 0.5), 0.01, p['bois'])
        F.boite(0.16, 0.06, T + 0.34, 0.01, 0.12, 0.14, c)
    u['corps'] = PieceL('corps', (0, 0, T), u['racine'], b)
    u['bras'] = PieceL('bras', (-0.02, 0, T + 0.2), u['corps'], lambda: F.tige((-0.02, 0, T + 0.2), (-0.2, 0, T + 0.45), 0.02, p['bois']))
    u['pierre'] = PieceL('pierre', (-0.22, 0, T + 0.48), u['bras'], lambda: F.boule(-0.22, 0, T + 0.48, 0.05, 0.05, 0.05, p['pierre2']))
    return u


def m_cavalier(k):
    T, p = F.S.T, F.S.p
    u = {'bras_d': Nul(), 'bras_g': Nul()}
    u['racine'] = PieceL('racine', (0, 0, T))

    def b():
        F.boule(0, 0, T + 0.18, 0.18, 0.08, 0.075, p['cheval'])
        F.tige((0.14, 0, T + 0.2), (0.22, 0, T + 0.32), 0.04, p['cheval'])
        F.boule(0.25, 0, T + 0.33, 0.06, 0.04, 0.035, p['cheval'])
        F.tige((-0.17, 0, T + 0.2), (-0.25, 0, T + 0.1), 0.02, p['cheval2'])
    u['cheval'] = PieceL('cheval', (0, 0, T + 0.14), u['racine'], b)
    for n, (a, bb) in enumerate([(-0.11, -0.05), (-0.11, 0.05), (0.11, -0.05), (0.11, 0.05)]):
        u[f'jambe{n}'] = PieceL(f'jambe{n}', (a, bb, T + 0.14), u['cheval'],
                                (lambda a, bb: lambda: F.cyl(a, bb, T, 0.14, 0.025, 0.02, p['cheval2'], 8))(a, bb))
    r = perso(k, h=0.2, x=-0.02, z=T + 0.2, parent=u['cheval'])
    u['corps'] = r['corps']
    bpy.data.objects.remove(r['racine'].e, do_unlink=True)
    u['arme'] = PieceL('lance', (0.05, 0.15, T + 0.35), u['corps'], lambda: (
        F.tige((0.05, 0.15, T + 0.1), (0.05, 0.15, T + 0.75), 0.012, p['bois']),
        F.cyl(0.05, 0.15, T + 0.75, 0.09, 0.03, 0.0, p['metal'], 6, 'or' if F.S.nom == 'faience' else 'metal')))
    return u


def fleche_lisse():
    T, p = F.S.T, F.S.p

    def b():
        F.tige((-0.14, 0, T), (0.13, 0, T), 0.008, p['bois'])
        F.tige((0.12, 0, T), (0.17, 0, T), 0.016, p['metal'], 'metal')   # pointe
        for s in (-1, 1):
            F.tige((-0.15, 0, T), (-0.1, 0, T + s * 0.025), 0.006, p.get('plume', '#F4F6FA'))
    f = PieceL('fleche', (0, 0, T), None, b)
    f.e.rotation_mode = 'XYZ'
    return f


def caillou_lisse():
    T, p = F.S.T, F.S.p
    return PieceL('caillou', (0, 0, T), None, lambda: F.boule(0, 0, T, 0.05, 0.05, 0.045, p['pierre2']))


def g_astronome(u, f, ctx):
    """Lunette : il lève la longue-vue à l'œil, l'étoile de son bâton s'allume, puis il la baisse."""
    vise = AV.seg(f, 0, 3) * (1 - AV.seg(f, 8, 11))
    u['lunette'].pose(ry=-40 * vise, dx=0.03 * vise, dz=0.2 * vise)
    u['corps'].pose(ry=-5 * vise)
    u['arme'].pose(ry=-6 * AV.bosse(f, 2, 10))
    for m in bpy.data.materials:
        if m.get('etoile') and m.node_tree:
            for n in m.node_tree.nodes:
                if n.type == 'BSDF_PRINCIPLED':
                    n.inputs['Emission Color'].default_value = (1.0, 0.75, 0.2, 1)
                    n.inputs['Emission Strength'].default_value = 0.0 + 9.0 * AV.bosse(f, 2, 11)


MODELES = {'eclaireur': m_eclaireur, 'lancier': m_lancier, 'archer': m_archer, 'cavalier': m_cavalier, 'catapulte': m_catapulte,
           'coureur': m_coureur, 'pavois': m_pavois, 'astronome': m_astronome, 'planeur': m_planeur}


def bande(theme, cls, pal, typ, clan, taille, echant, dossier):
    from PIL import Image
    sc = lib.nouvelle_scene()
    F.S = cls(pal, False)
    cam = lib.regler(sc, taille, 'facettes', echant)
    if hasattr(cls, 'lumiere'):
        cls.lumiere(sc, False)
    lib.viser(cam, (0, 0, F.S.T))
    lib.capteur_ombre(F.S.T)
    _, geste, n, coup, tir, proj, portee = AV.GESTES[typ]
    if typ == 'astronome':
        geste = g_astronome
    u = MODELES[typ](clan)
    for ob in bpy.data.objects:   # repère la matière de l'étoile du bâton
        if ob.name.startswith('etoile_baton') and ob.material_slots:
            ob.material_slots[0].material['etoile'] = 1
    ctx = {'p': F.S.p}
    if proj == 'fleche':
        ctx['fleche'] = fleche_lisse()
    AV.corde = corde_lisse
    H = round(taille * lib.RATIO)
    im_b = Image.new('RGBA', (taille * n, H))
    elan = []
    tmp = tempfile.mkdtemp()
    for f in range(n):
        geste(u, f, ctx)
        r = u['racine'].e.location - u['racine'].base
        elan.append([round(r.x, 3), round(r.z, 3)])
        u['racine'].e.location = u['racine'].base
        png = os.path.join(tmp, f'{f:02d}.png')
        lib.rendre(png)
        im_b.paste(AV.nettoyer(Image.open(png).convert('RGBA')), (f * taille, 0))
    nom = ('lunette' if typ == 'astronome' else 'attaque') + f'_{clan}_{typ}'
    AV.enregistrer(im_b, os.path.join(dossier, nom + '.webp'))
    print('bande', theme, nom, n, os.path.getsize(os.path.join(dossier, nom + '.webp')), flush=True)
    return nom, elan


def projectiles(theme, cls, pal, taille, echant, dossier):
    from PIL import Image
    faits = {}
    for nom in ('fleche', 'pierre'):
        sc = lib.nouvelle_scene()
        F.S = cls(pal, False)
        cam = lib.regler(sc, taille, 'facettes', echant)
        if hasattr(cls, 'lumiere'):
            cls.lumiere(sc, False)
        lib.viser(cam, (0, 0, F.S.T))
        ob = fleche_lisse() if nom == 'fleche' else caillou_lisse()
        if nom == 'fleche':
            ob.e.rotation_euler = (0, 0, math.radians(45))
        png = os.path.join(tempfile.mkdtemp(), nom + '.png')
        lib.rendre(png)
        im = AV.nettoyer(Image.open(png).convert('RGBA'))
        c = round(taille * 0.25)
        ax, ay = taille / 2, round(taille * lib.RATIO) * lib.ANCRE_Y
        im = im.crop((round(ax - c / 2), round(ay - c / 2), round(ax + c / 2), round(ay + c / 2)))
        AV.enregistrer(im, os.path.join(dossier, f'projectile_{nom}.webp'))
        faits[nom] = {'fichier': f'projectile_{nom}.webp', 'taille': [c, c], 'centre_px': [c / 2, c / 2]}
        faits[nom].update(AV.PROJECTILE[nom])
    return faits


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--theme', default='art-deco')
    ap.add_argument('--taille', type=int, default=192)
    ap.add_argument('--echantillons', type=int, default=32)
    ap.add_argument('--seul', default='')
    ap.add_argument('--sortie', default='')
    o = ap.parse_args(argv)
    if o.theme == 'art-deco':
        mod = importlib.import_module('art_deco'); cls = mod.ArtDeco
    else:
        sys.path.insert(0, os.path.join(THEMES, 'faience', 'scripts'))
        mod = importlib.import_module('faience'); cls = mod.Faience
    pal = dict(mod.JOUR)
    dossier = o.sortie or os.path.join(THEMES, o.theme, 'animations', str(o.taille))
    os.makedirs(dossier, exist_ok=True)
    chemin = os.path.join(dossier, 'animations.json')
    vox = json.load(open(os.path.join(THEMES, 'voxel', 'animations', '192', 'animations.json'), encoding='utf-8'))
    js = {k: v for k, v in vox.items() if k not in ('animations', 'projectiles')}
    js['theme'] = o.theme
    js['source'] = 'art/themes/art-deco/scripts/animations_lisses.py (D-56, D-57, format arrêté avec S7)'
    js['animations'] = {}
    if o.seul and os.path.exists(chemin):
        old = json.load(open(chemin, encoding='utf-8'))
        js['animations'], js['projectiles'] = old.get('animations', {}), old.get('projectiles', {})
    for k in F.CLANS:
        for typ in AV.UNITES + [AV.PROPRES[k]]:
            if o.seul and typ not in o.seul.split(','):
                continue
            nom, elan = bande(o.theme, cls, pal, typ, k, o.taille, o.echantillons, dossier)
            _, _, n, coup, tir, proj, portee = AV.GESTES[typ]
            a = {'fichier': nom + '.webp', 'images': n, 'portee': portee, 'elan_cases': elan}
            if coup is not None:
                a['image_du_coup'] = coup
            if tir is not None:
                a['image_du_tir'] = tir
                a['projectile'] = proj
                a['image_du_coup'] = tir + AV.PROJECTILE[proj]['images_de_vol']
            js['animations'][nom] = a
    if not o.seul:
        js['projectiles'] = projectiles(o.theme, cls, pal, o.taille, o.echantillons, dossier)
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(js, f, ensure_ascii=False, indent=1)


main()
