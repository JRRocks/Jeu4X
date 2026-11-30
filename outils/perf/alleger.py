# Mission 2 de S7 : gains invisibles sur les images d'un APK.
# Pour chaque image des assets : pixels décodés (RGBA), doublons exacts entre fichiers, et recompression
# WebP sans perte à l'effort maximal, gardée seulement si les pixels décodés sont identiques au bit près.
# Usage : python3 outils/perf/alleger.py DOSSIER_ASSETS_EXTRAIT DOSSIER_SORTIE > rapport.json
# Le dossier de sortie reçoit les WebP recompressés (ou l'original s'il était déjà le plus petit), aux mêmes chemins.
import hashlib, io, json, os, sys
from collections import defaultdict
from PIL import Image

src, out = sys.argv[1], sys.argv[2]
fichiers = [os.path.join(r, f) for r, _, fs in os.walk(src) for f in fs if f.lower().endswith(('.webp', '.png'))]
par_pixels = defaultdict(list)
rapport = {'images': 0, 'octets': 0, 'recompression': {'gagne': 0, 'fichiers_ameliores': 0, 'identiques_verifies': 0},
           'png_vers_webp': {'gagne': 0, 'fichiers': 0}, 'doublons': {}}

def pixels(donnees):
    im = Image.open(io.BytesIO(donnees))
    im.load()
    return im.convert('RGBA'), im.mode, im.size

for f in sorted(fichiers):
    rel = os.path.relpath(f, src)
    brut = open(f, 'rb').read()
    im, mode, taille = pixels(brut)
    cle = hashlib.sha256(im.tobytes() + repr(taille).encode()).hexdigest()
    par_pixels[cle].append((rel, len(brut)))
    rapport['images'] += 1; rapport['octets'] += len(brut)
    meilleur = brut
    b = io.BytesIO(); im.save(b, 'WEBP', lossless=True, quality=100, method=6, exact=True)
    essai = b.getvalue()
    if pixels(essai)[0].tobytes() == im.tobytes():          # preuve : mêmes pixels décodés
        rapport['recompression']['identiques_verifies'] += 1
        if len(essai) < len(meilleur):
            meilleur = essai
    gain = len(brut) - len(meilleur)
    if gain > 0:
        if f.lower().endswith('.png'):
            rapport['png_vers_webp']['gagne'] += gain; rapport['png_vers_webp']['fichiers'] += 1
        else:
            rapport['recompression']['gagne'] += gain; rapport['recompression']['fichiers_ameliores'] += 1
    d = os.path.join(out, rel); os.makedirs(os.path.dirname(d), exist_ok=True)
    # les PNG restent tels quels (passer en WebP change le nom du fichier, donc le code) ; le gain est seulement compté
    open(d, 'wb').write(meilleur if f.lower().endswith('.webp') else brut)

groupes = [v for v in par_pixels.values() if len(v) > 1]
rapport['doublons'] = {
    'groupes': len(groupes),
    'fichiers_en_trop': sum(len(v) - 1 for v in groupes),
    'octets_en_trop': sum(sum(t for _, t in v) - min(t for _, t in v) for v in groupes),
    'exemples': [[r for r, _ in v] for v in sorted(groupes, key=lambda v: -sum(t for _, t in v))[:15]],
}
json.dump(rapport, sys.stdout, ensure_ascii=False, indent=1)
