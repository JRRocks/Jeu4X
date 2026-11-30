# Preuve que les polices réduites dessinent les mêmes pixels : chaque caractère gardé, puis chaque ligne de texte
# des fichiers du jeu, rendus avec la police d'origine et la police réduite (FreeType par Pillow), comparés au pixel près.
# Usage : python3 outils/perf/preuve_polices.py RACINE_DU_CODE DOSSIER_ORIGINE DOSSIER_REDUIT
import glob, os, re, sys
from PIL import Image, ImageDraw, ImageFont
from fontTools.ttLib import TTFont
racine, a, b = sys.argv[1:4]
lignes = set()
for f in glob.glob(os.path.join(racine, 'app/src/main/res/values*/strings.xml')):
    lignes |= {re.sub(r'<[^>]+>', '', m) for m in re.findall(r'>([^<]+)</string>', open(f, encoding='utf-8').read())}
ecarts = 0; total = 0
for f in sorted(glob.glob(os.path.join(a, '**', '*.ttf'), recursive=True)):
    g = os.path.join(b, os.path.relpath(f, a))
    gardes = [chr(c) for c in TTFont(g).getBestCmap()]
    echantillons = gardes + sorted(lignes)
    for taille in (14, 32):
        p1, p2 = ImageFont.truetype(f, taille), ImageFont.truetype(g, taille)
        for t in echantillons:
            total += 1
            l = max(8, int(p1.getlength(t)) + 8)
            i1 = Image.new('L', (l, taille * 2)); ImageDraw.Draw(i1).text((4, 2), t, font=p1, fill=255)
            i2 = Image.new('L', (l, taille * 2)); ImageDraw.Draw(i2).text((4, 2), t, font=p2, fill=255)
            if i1.tobytes() != i2.tobytes():
                ecarts += 1
                if ecarts < 10: print('écart', os.path.basename(f), taille, repr(t[:40]))
print(f'{total} rendus comparés, {ecarts} différents')
