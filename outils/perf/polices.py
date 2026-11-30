# Mission 2 de S7 : polices réduites aux caractères dont le jeu peut avoir besoin.
# Jeu gardé : latin de base, latin-1, latin étendu A (œ, Œ, Ÿ…), ponctuation typographique française,
# flèches, signes courants, plus tout caractère trouvé dans les textes du jeu (strings.xml, theme.json, .kt).
# Les tables de mise en page (crénage, ligatures) sont gardées pour ces caractères : le dessin ne change pas.
# Usage : python3 outils/perf/polices.py RACINE_DU_CODE DOSSIER_POLICES DOSSIER_SORTIE
import glob, os, sys, zlib, json
from fontTools import subset
from fontTools.ttLib import TTFont

racine, dossier, sortie = sys.argv[1:4]
textes = set()
for motif in ('app/src/main/res/**/*.xml', 'app/src/main/assets/**/*.json', 'app/src/main/kotlin/**/*.kt'):
    for f in glob.glob(os.path.join(racine, motif), recursive=True):
        textes |= set(open(f, encoding='utf-8', errors='ignore').read())
plages = [(0x20, 0x7E), (0xA0, 0xFF), (0x100, 0x17F), (0x2010, 0x2027), (0x2030, 0x203A), (0x20AC, 0x20AC),
          (0x2190, 0x2199), (0x2212, 0x2212), (0x00D7, 0x00D7), (0x2022, 0x2022), (0x2122, 0x2122)]
codes = {c for a, b in plages for c in range(a, b + 1)} | {ord(c) for c in textes if ord(c) >= 0x20}
res = []
for f in sorted(glob.glob(os.path.join(dossier, '**', '*.ttf'), recursive=True)):
    rel = os.path.relpath(f, dossier)
    opt = subset.Options(); opt.layout_features = ['*']; opt.name_IDs = ['*']; opt.notdef_outline = True
    opt.glyph_names = True; opt.hinting = True; opt.drop_tables = []
    police = TTFont(f)
    avant_glyphes = len(police.getGlyphOrder())
    cmap = police.getBestCmap()
    gardes = [c for c in codes if c in cmap]
    s = subset.Subsetter(opt); s.populate(unicodes=gardes); s.subset(police)
    d = os.path.join(sortie, rel); os.makedirs(os.path.dirname(d), exist_ok=True)
    police.save(d)
    brut_av, brut_ap = os.path.getsize(f), os.path.getsize(d)
    z = lambda p: len(zlib.compress(open(p, 'rb').read(), 9))
    # les caractères du jeu absents de la police d'origine (le repli du système les dessine déjà)
    res.append({'police': rel, 'glyphes': [avant_glyphes, len(police.getGlyphOrder())], 'octets': [brut_av, brut_ap],
                'compresses': [z(f), z(d)], 'caracteres_gardes': len(gardes)})
json.dump(res, sys.stdout, ensure_ascii=False, indent=1)
