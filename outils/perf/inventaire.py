# Inventaire des images du jeu et calcul de la matrice proposée (S7, PE-).
# Mesure sur le PC : poids PNG, WebP sans perte et WebP avec perte (qualité 85), mémoire décodée (ARGB_8888),
# temps de décodage (Pillow, à titre de comparaison entre formats seulement : le téléphone décode autrement).
# Usage : python3 outils/perf/inventaire.py [--echantillons DOSSIER_RENDUS] > mesures.json
import glob, io, json, os, sys, time, statistics as st, zipfile
from PIL import Image
RACINE = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
SPR = os.path.join(RACINE, 'art', 'sprites', 'epaisse-facettes-trapu')

def mesurer(fichiers):
    r = {'images': len(fichiers), 'png': 0, 'webp_sans_perte': 0, 'webp_q85': 0, 'decode_octets': 0,
         'decode_ms_png': 0.0, 'decode_ms_webp': 0.0, 'zip_png': 0}
    for f in fichiers:
        brut = open(f, 'rb').read(); im = Image.open(io.BytesIO(brut)).convert('RGBA')
        r['png'] += len(brut)
        r['zip_png'] += len(zipfile_deflate(brut))
        a = io.BytesIO(); im.save(a, 'WEBP', lossless=True, quality=100, method=6); r['webp_sans_perte'] += a.tell()
        b = io.BytesIO(); im.save(b, 'WEBP', quality=85, method=6); r['webp_q85'] += b.tell()
        r['decode_octets'] += im.width * im.height * 4
        for cle, donnees in (('decode_ms_png', brut), ('decode_ms_webp', a.getvalue())):
            t = time.perf_counter()
            for _ in range(5):
                Image.open(io.BytesIO(donnees)).load()
            r[cle] += (time.perf_counter() - t) / 5 * 1000
    r['par_image'] = {k: round(v / len(fichiers), 2) for k, v in r.items() if k != 'images'}
    return r

def zipfile_deflate(brut):
    z = io.BytesIO()
    with zipfile.ZipFile(z, 'w', zipfile.ZIP_DEFLATED) as zf:
        zf.writestr('x', brut)
    return z.getvalue()

def main():
    sortie = {'mesure': 'PC de la session cloud (Pillow %s)' % Image.__version__, 'actuel': {}}
    for pal in ('jour', 'nuit'):
        for t in (96, 192, 288):
            sortie['actuel'][f'{pal}/{t}'] = mesurer(sorted(glob.glob(os.path.join(SPR, pal, str(t), '*.png'))))
    for nom, motif in (('icones/96', 'art/icones/96/*.png'), ('effets/192', 'art/effets/192/*.png')):
        sortie['actuel'][nom] = mesurer(sorted(glob.glob(os.path.join(RACINE, motif))))
    if len(sys.argv) > 2 and sys.argv[1] == '--echantillons':
        sortie['echantillons_matrice'] = mesurer(sorted(glob.glob(os.path.join(sys.argv[2], '*.png'))))
    json.dump(sortie, sys.stdout, ensure_ascii=False, indent=1)

main()
