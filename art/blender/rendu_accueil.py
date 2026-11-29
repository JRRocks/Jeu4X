# Rend l'icône de l'application (calques adaptatifs Android), l'écran de lancement et le décor d'accueil.
# Usage : python rendu_accueil.py [--quoi icone,lancement,decor]
import argparse
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import lib  # noqa: E402
import accueil as A  # noqa: E402

SORTIE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'application')
DPI = {'mdpi': 1, 'hdpi': 1.5, 'xhdpi': 2, 'xxhdpi': 3, 'xxxhdpi': 4}
FOND = {'jour': (226, 201, 160), 'nuit': (12, 16, 24)}


def scene(taille_x, taille_y, fn, p, remplissage, echantillons=64):
    sc = lib.nouvelle_scene()
    cam = lib.regler(sc, taille_x, 'facettes', echantillons)
    sc.render.resolution_y = taille_y
    fn(p)
    lib.cadrer(cam, remplissage)
    return sc


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else sys.argv[1:]
    ap = argparse.ArgumentParser()
    ap.add_argument('--quoi', default='icone,lancement,decor')
    o = ap.parse_args(argv)
    from PIL import Image, ImageDraw
    os.makedirs(SORTIE, exist_ok=True)
    tmp = os.path.join(SORTIE, '_brut.png')
    if 'icone' in o.quoi:
        # premier plan adaptatif : 108 dp, contenu dans la zone sûre de 66 dp (61 %)
        scene(432, 432, A.icone_app, lib.PAL['jour'], 0.6)
        lib.rendre(tmp)
        brut = Image.open(tmp).convert('RGBA')
        for nom, f in DPI.items():
            t = round(108 * f)
            fg = brut.resize((t, t), Image.LANCZOS)
            fg.save(os.path.join(SORTIE, f'ic_launcher_foreground_{nom}.png'), optimize=True)
            mono = Image.new('RGBA', (t, t), (255, 255, 255, 0))
            mono.putalpha(fg.split()[3])
            mono.save(os.path.join(SORTIE, f'ic_launcher_monochrome_{nom}.png'), optimize=True)
            # icône classique (avant Android 8) : carré arrondi, fond kraft
            tl = round(48 * f)
            fond = Image.new('RGBA', (tl, tl), (0, 0, 0, 0))
            ImageDraw.Draw(fond).rounded_rectangle([0, 0, tl - 1, tl - 1], radius=tl // 5, fill=FOND['jour'] + (255,))
            pf = brut.resize((round(tl * 1.5), round(tl * 1.5)), Image.LANCZOS)
            fond.alpha_composite(pf.crop(((pf.width - tl) // 2, (pf.height - tl) // 2, (pf.width + tl) // 2, (pf.height + tl) // 2)))
            fond.save(os.path.join(SORTIE, f'ic_launcher_{nom}.png'), optimize=True)
        store = Image.new('RGBA', (512, 512), FOND['jour'] + (255,))
        store.alpha_composite(brut.resize((768, 768), Image.LANCZOS).crop((128, 128, 640, 640)))
        store.convert('RGB').save(os.path.join(SORTIE, 'icone_512.png'), optimize=True)
        print('ok icone', flush=True)
    if 'lancement' in o.quoi:
        # icône de lancement (Android 12+) : 240 dp, contenu dans un cercle de 160 dp ; rendue en 4x
        for pal in ('jour', 'nuit'):
            scene(960, 960, A.icone_app, lib.PAL[pal], 0.6)
            lib.rendre(tmp)
            Image.open(tmp).save(os.path.join(SORTIE, f'lancement_{pal}.webp'), quality=88, method=6)
        print('ok lancement', flush=True)
    if 'decor' in o.quoi:
        for pal in ('jour', 'nuit'):
            scene(1080, 1350, A.decor, lib.PAL[pal], 0.94, echantillons=96)
            lib.rendre(tmp)
            Image.open(tmp).save(os.path.join(SORTIE, f'accueil_{pal}.webp'), quality=86, method=6)
        print('ok decor', flush=True)
    if os.path.exists(tmp):
        os.remove(tmp)


main()
