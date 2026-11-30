# Preuve glyphe par glyphe : chaque glyphe gardé dans la police réduite est rendu par FreeType (la bibliothèque
# qu'utilise Android) dans les quatre réglages d'adoucissement, à plusieurs tailles, et comparé à l'original.
# Les glyphes sont appariés par leur nom (la réduction garde les noms d'origine).
# Usage : python3 outils/perf/preuve_glyphes.py DOSSIER_ORIGINE DOSSIER_REDUIT
import glob, os, sys
import freetype as ft
from fontTools.ttLib import TTFont
a, b = sys.argv[1:3]
MODES = {'sans': ft.FT_LOAD_NO_HINTING, 'leger': ft.FT_LOAD_TARGET_LIGHT, 'auto': ft.FT_LOAD_FORCE_AUTOHINT, 'normal': ft.FT_LOAD_DEFAULT}
def rendu(face, gid, fl, px):
    face.set_pixel_sizes(0, px); face.load_glyph(gid, fl | ft.FT_LOAD_RENDER)
    g = face.glyph; return bytes(g.bitmap.buffer), g.bitmap.width, g.bitmap.rows, g.bitmap_left, g.bitmap_top, g.advance.x
for f in sorted(glob.glob(os.path.join(a, '**', '*.ttf'), recursive=True)):
    g = os.path.join(b, os.path.relpath(f, a))
    oa, ob = TTFont(f).getGlyphOrder(), TTFont(g).getGlyphOrder()
    ia = {n: i for i, n in enumerate(oa)}
    fa, fb = ft.Face(f), ft.Face(g)
    diff = {m: set() for m in MODES}
    for jb, n in enumerate(ob):
        if n not in ia: continue
        for m, fl in MODES.items():
            for px in (18, 37, 84):          # 14, 28 et 32 sp sur un écran à 2,625 (≈ 420 ppp)
                if rendu(fa, ia[n], fl, px) != rendu(fb, jb, fl, px):
                    diff[m].add(n)
    print(os.path.relpath(f, a), len(ob), 'glyphes ; différents :', {m: sorted(v)[:6] + (['…'] if len(v) > 6 else []) for m, v in diff.items() if v} or 'aucun')
