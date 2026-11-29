#!/usr/bin/env python3
"""Outils de comparaison des styles visuels (S6.6, D-39).

Dépendances : Python 3, numpy, Pillow. Rien d'autre.

Sous-commandes :
  planche     planche contact de plusieurs styles (jour et nuit côte à côte)
  ecran6      vue à la taille réelle d'un téléphone de 6 pouces sur un écran donné
  daltonisme  image normale + protanopie, deutéranopie, tritanopie + valeurs (gris, flou)
  ecarts      écart de couleur (CIEDE2000) entre couleurs de clans, en vision normale et simulée
  contraste   rapport de contraste WCAG entre deux couleurs, ou dans une zone d'image
  fiche       tout d'un coup pour un dossier de style (jour.png, nuit.png)

Exemples :
  python3 comparer.py planche --sortie planche-jour.png styles/DA-034 styles/DB-001 ...
  python3 comparer.py ecran6 jour.png --ppp-ecran 96 --sortie jour-6p.png
  python3 comparer.py daltonisme jour.png --sortie jour-dalto.png
  python3 comparer.py ecarts "#D23C2E" "#E0B020" "#2F6FD0" "#3FA65A"
  python3 comparer.py contraste "#FFFFFF" "#2563C9"
  python3 comparer.py contraste --image jour.png --zone 40,2200,1000,160
  python3 comparer.py fiche styles/DA-034 --sortie analyse/DA-034
"""
import argparse
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

POLICE = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
POLICE_GRAS = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"

# Matrices de Machado, Oliveira et Fernandes (2009), sévérité 1,0, en RVB linéaire.
# La tritanopie de ce modèle est une approximation (voir sources.md).
CVD = {
    "protanopie": np.array([[0.152286, 1.052583, -0.204868],
                            [0.114503, 0.786281, 0.099216],
                            [-0.003882, -0.048116, 1.051998]]),
    "deuteranopie": np.array([[0.367322, 0.860646, -0.227968],
                              [0.280085, 0.672501, 0.047413],
                              [-0.011820, 0.042940, 0.968881]]),
    "tritanopie": np.array([[1.255528, -0.076749, -0.178779],
                            [-0.078411, 0.930809, 0.147602],
                            [0.004733, 0.691367, 0.303900]]),
}


# ---------- couleurs ----------

def police(taille, gras=False):
    try:
        return ImageFont.truetype(POLICE_GRAS if gras else POLICE, taille)
    except OSError:
        return ImageFont.load_default()


def hex_rvb(code):
    code = code.strip().lstrip("#")
    if len(code) != 6:
        raise ValueError(f"couleur invalide : {code}")
    return tuple(int(code[i:i + 2], 16) for i in (0, 2, 4))


def lineaire(srgb):
    c = np.asarray(srgb, dtype=np.float64) / 255.0
    return np.where(c <= 0.04045, c / 12.92, ((c + 0.055) / 1.055) ** 2.4)


def gamma(lin):
    lin = np.clip(lin, 0.0, 1.0)
    c = np.where(lin <= 0.0031308, lin * 12.92, 1.055 * lin ** (1 / 2.4) - 0.055)
    return np.round(c * 255.0).astype(np.uint8)


def luminance(srgb):
    lin = lineaire(srgb)
    return lin[..., 0] * 0.2126 + lin[..., 1] * 0.7152 + lin[..., 2] * 0.0722


def rapport_contraste(a, b):
    la, lb = float(luminance(a)), float(luminance(b))
    hi, lo = max(la, lb), min(la, lb)
    return (hi + 0.05) / (lo + 0.05)


def simuler(srgb, forme):
    """Simule un daltonisme sur un tableau (..., 3) d'octets sRGB."""
    lin = lineaire(srgb)
    return gamma(lin @ CVD[forme].T)


def rvb_lab(srgb):
    lin = lineaire(srgb)
    m = np.array([[0.4124564, 0.3575761, 0.1804375],
                  [0.2126729, 0.7151522, 0.0721750],
                  [0.0193339, 0.1191920, 0.9503041]])
    xyz = lin @ m.T / np.array([0.95047, 1.0, 1.08883])
    f = np.where(xyz > 216 / 24389, np.cbrt(xyz), (24389 / 27 * xyz + 16) / 116)
    return np.stack([116 * f[..., 1] - 16,
                     500 * (f[..., 0] - f[..., 1]),
                     200 * (f[..., 1] - f[..., 2])], axis=-1)


def de2000(lab1, lab2):
    """Écart CIEDE2000 entre deux couleurs Lab."""
    L1, a1, b1 = lab1
    L2, a2, b2 = lab2
    C1, C2 = np.hypot(a1, b1), np.hypot(a2, b2)
    Cm = (C1 + C2) / 2
    G = 0.5 * (1 - np.sqrt(Cm ** 7 / (Cm ** 7 + 25 ** 7)))
    a1p, a2p = (1 + G) * a1, (1 + G) * a2
    C1p, C2p = np.hypot(a1p, b1), np.hypot(a2p, b2)
    h1p = np.degrees(np.arctan2(b1, a1p)) % 360
    h2p = np.degrees(np.arctan2(b2, a2p)) % 360
    dLp, dCp = L2 - L1, C2p - C1p
    dh = h2p - h1p
    if C1p * C2p == 0:
        dh = 0
    elif dh > 180:
        dh -= 360
    elif dh < -180:
        dh += 360
    dHp = 2 * np.sqrt(C1p * C2p) * np.sin(np.radians(dh / 2))
    Lpm, Cpm = (L1 + L2) / 2, (C1p + C2p) / 2
    if C1p * C2p == 0:
        hpm = h1p + h2p
    elif abs(h1p - h2p) <= 180:
        hpm = (h1p + h2p) / 2
    elif h1p + h2p < 360:
        hpm = (h1p + h2p + 360) / 2
    else:
        hpm = (h1p + h2p - 360) / 2
    T = (1 - 0.17 * np.cos(np.radians(hpm - 30)) + 0.24 * np.cos(np.radians(2 * hpm))
         + 0.32 * np.cos(np.radians(3 * hpm + 6)) - 0.20 * np.cos(np.radians(4 * hpm - 63)))
    dtheta = 30 * np.exp(-((hpm - 275) / 25) ** 2)
    Rc = 2 * np.sqrt(Cpm ** 7 / (Cpm ** 7 + 25 ** 7))
    Sl = 1 + 0.015 * (Lpm - 50) ** 2 / np.sqrt(20 + (Lpm - 50) ** 2)
    Sc = 1 + 0.045 * Cpm
    Sh = 1 + 0.015 * Cpm * T
    Rt = -np.sin(np.radians(2 * dtheta)) * Rc
    return float(np.sqrt((dLp / Sl) ** 2 + (dCp / Sc) ** 2 + (dHp / Sh) ** 2
                         + Rt * (dCp / Sc) * (dHp / Sh)))


# ---------- images ----------

def ouvrir(chemin):
    img = Image.open(chemin)
    img.load()
    return img.convert("RGB")


def etiquette(img, texte, taille=None):
    """Ajoute un bandeau de titre au-dessus d'une image."""
    taille = taille or max(18, img.width // 22)
    h = int(taille * 1.8)
    out = Image.new("RGB", (img.width, img.height + h), (24, 24, 28))
    out.paste(img, (0, h))
    d = ImageDraw.Draw(out)
    d.text((taille // 2, (h - taille) // 2), texte, fill=(240, 240, 240), font=police(taille, True))
    return out


def rangee(images, marge=16, fond=(24, 24, 28)):
    h = max(i.height for i in images)
    w = sum(i.width for i in images) + marge * (len(images) + 1)
    out = Image.new("RGB", (w, h + 2 * marge), fond)
    x = marge
    for i in images:
        out.paste(i, (x, marge))
        x += i.width + marge
    return out


def colonne(images, marge=16, fond=(24, 24, 28)):
    w = max(i.width for i in images)
    h = sum(i.height for i in images) + marge * (len(images) + 1)
    out = Image.new("RGB", (w + 2 * marge, h), fond)
    y = marge
    for i in images:
        out.paste(i, (marge, y))
        y += i.height + marge
    return out


def a_hauteur(img, h):
    return img.resize((max(1, round(img.width * h / img.height)), h), Image.LANCZOS)


def enregistrer(img, chemin):
    """PNG sans métadonnées."""
    os.makedirs(os.path.dirname(os.path.abspath(chemin)), exist_ok=True)
    propre = Image.new("RGB", img.size)
    propre.paste(img)
    propre.save(chemin, "PNG", optimize=True)
    print(chemin)


def valeurs(img):
    """Test du plissement d'yeux : niveaux de gris puis flou."""
    gris = img.convert("L")
    flou = gris.filter(ImageFilter.GaussianBlur(radius=max(2, img.width // 120)))
    return gris.convert("RGB"), flou.convert("RGB")


def vues_daltonisme(img):
    arr = np.asarray(img)
    vues = [("normale", img)]
    for forme in CVD:
        vues.append((forme, Image.fromarray(simuler(arr, forme))))
    g, f = valeurs(img)
    vues += [("valeurs (gris)", g), ("plissé (gris flou)", f)]
    return vues


def planche_daltonisme(img, hauteur=900):
    vues = [etiquette(a_hauteur(v, hauteur), nom, 22) for nom, v in vues_daltonisme(img)]
    return rangee(vues)


# Diagonale 6 pouces, format 20:9 : 2,47 pouces sur 5,48 pouces environ.
def vue_6_pouces(img, ppp_ecran=96, diagonale=6.0):
    ratio = img.height / img.width
    larg_pouces = diagonale / np.sqrt(1 + ratio ** 2)
    w = round(larg_pouces * ppp_ecran)
    h = round(w * ratio)
    return img.resize((w, h), Image.LANCZOS), larg_pouces * 25.4, ratio * larg_pouces * 25.4


def contraste_zone(img, zone):
    """Estime le contraste texte / fond dans une zone : couleurs des 3 % de pixels
    les plus clairs et les plus sombres (médiane de chaque groupe)."""
    x, y, w, h = zone
    arr = np.asarray(img.crop((x, y, x + w, y + h))).reshape(-1, 3)
    lum = luminance(arr)
    ordre = np.argsort(lum)
    n = max(1, len(ordre) * 3 // 100)
    sombre = np.median(arr[ordre[:n]], axis=0)
    clair = np.median(arr[ordre[-n:]], axis=0)
    return rapport_contraste(clair, sombre), clair, sombre


def hexa(c):
    return "#%02X%02X%02X" % tuple(int(round(v)) for v in c)


# ---------- sous-commandes ----------

def cmd_planche(a):
    blocs = []
    for dossier in a.styles:
        nom = os.path.basename(os.path.normpath(dossier))
        vignettes = []
        for vue in a.vues.split(","):
            chemin = os.path.join(dossier, f"{vue}.png")
            if os.path.exists(chemin):
                vignettes.append(a_hauteur(ouvrir(chemin), a.hauteur))
            else:
                vide = Image.new("RGB", (round(a.hauteur * 0.45), a.hauteur), (60, 20, 20))
                ImageDraw.Draw(vide).text((10, 10), f"{vue}.png absent", fill=(255, 200, 200), font=police(18))
                vignettes.append(vide)
        blocs.append(etiquette(rangee(vignettes, 6), nom, 26))
    lignes = [rangee(blocs[i:i + a.colonnes]) for i in range(0, len(blocs), a.colonnes)]
    enregistrer(colonne(lignes, 0), a.sortie)


def cmd_ecran6(a):
    img = ouvrir(a.image)
    vue, lmm, hmm = vue_6_pouces(img, a.ppp_ecran, a.diagonale)
    print(f"téléphone {a.diagonale} po : {lmm:.0f} × {hmm:.0f} mm ; "
          f"à {a.ppp_ecran} ppp : {vue.width} × {vue.height} px")
    if a.case_px:
        mm = a.case_px / img.width * lmm
        print(f"case de {a.case_px} px de large : {mm:.1f} mm sur le téléphone "
              f"(doigt ≈ 9 mm, repère Android 48 dp)")
    enregistrer(vue, a.sortie)


def cmd_daltonisme(a):
    enregistrer(planche_daltonisme(ouvrir(a.image), a.hauteur), a.sortie)


def ecarts(couleurs):
    """Retourne, pour chaque vision, (écart minimal, paire la plus proche)."""
    rvb = {c: np.array(hex_rvb(c)) for c in couleurs}
    res = {}
    for vision in ["normale"] + list(CVD):
        vues = {c: (v if vision == "normale" else simuler(v, vision)) for c, v in rvb.items()}
        mini, paire = 1e9, None
        for i, c1 in enumerate(couleurs):
            for c2 in couleurs[i + 1:]:
                d = de2000(rvb_lab(vues[c1]), rvb_lab(vues[c2]))
                if d < mini:
                    mini, paire = d, (c1, c2)
        res[vision] = (mini, paire)
    return res


def cmd_ecarts(a):
    print("Écart minimal entre deux couleurs (CIEDE2000). Repères : < 10 se confondent "
          "sur une petite pastille, 10 à 20 limite, > 20 net.")
    for vision, (d, paire) in ecarts(a.couleurs).items():
        print(f"  {vision:13s} {d:5.1f}  ({paire[0]} / {paire[1]})")


def cmd_contraste(a):
    if a.image:
        r, clair, sombre = contraste_zone(ouvrir(a.image), [int(v) for v in a.zone.split(",")])
        print(f"zone {a.zone} : clair {hexa(clair)}, sombre {hexa(sombre)}, rapport {r:.2f}:1 "
              f"({'≥ 4,5 : bon' if r >= 4.5 else ('≥ 3 : gros texte seulement' if r >= 3 else 'insuffisant')})")
    else:
        r = rapport_contraste(hex_rvb(a.couleurs[0]), hex_rvb(a.couleurs[1]))
        print(f"{a.couleurs[0]} / {a.couleurs[1]} : {r:.2f}:1")


def cmd_fiche(a):
    nom = os.path.basename(os.path.normpath(a.style))
    os.makedirs(a.sortie, exist_ok=True)
    for vue in ("jour", "nuit"):
        chemin = os.path.join(a.style, f"{vue}.png")
        if not os.path.exists(chemin):
            print(f"{chemin} absent")
            continue
        img = ouvrir(chemin)
        if img.size != (1080, 2400):
            print(f"attention : {chemin} fait {img.width} × {img.height}, pas 1080 × 2400")
        enregistrer(planche_daltonisme(img, a.hauteur), os.path.join(a.sortie, f"{nom}-{vue}-daltonisme.png"))
        petite, _, _ = vue_6_pouces(img, a.ppp_ecran)
        enregistrer(petite, os.path.join(a.sortie, f"{nom}-{vue}-6pouces.png"))


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    s = p.add_subparsers(dest="cmd", required=True)

    q = s.add_parser("planche")
    q.add_argument("styles", nargs="+", help="dossiers contenant jour.png et nuit.png")
    q.add_argument("--vues", default="jour,nuit")
    q.add_argument("--hauteur", type=int, default=600)
    q.add_argument("--colonnes", type=int, default=4)
    q.add_argument("--sortie", required=True)
    q.set_defaults(f=cmd_planche)

    q = s.add_parser("ecran6")
    q.add_argument("image")
    q.add_argument("--ppp-ecran", type=float, default=96, help="points par pouce de l'écran qui affiche l'image")
    q.add_argument("--diagonale", type=float, default=6.0)
    q.add_argument("--case-px", type=float, help="largeur d'une case dans l'image source, en px")
    q.add_argument("--sortie", required=True)
    q.set_defaults(f=cmd_ecran6)

    q = s.add_parser("daltonisme")
    q.add_argument("image")
    q.add_argument("--hauteur", type=int, default=900)
    q.add_argument("--sortie", required=True)
    q.set_defaults(f=cmd_daltonisme)

    q = s.add_parser("ecarts")
    q.add_argument("couleurs", nargs="+", help="codes #RRVVBB des clans")
    q.set_defaults(f=cmd_ecarts)

    q = s.add_parser("contraste")
    q.add_argument("couleurs", nargs="*")
    q.add_argument("--image")
    q.add_argument("--zone", help="x,y,largeur,hauteur")
    q.set_defaults(f=cmd_contraste)

    q = s.add_parser("fiche")
    q.add_argument("style")
    q.add_argument("--sortie", required=True)
    q.add_argument("--hauteur", type=int, default=900)
    q.add_argument("--ppp-ecran", type=float, default=96)
    q.set_defaults(f=cmd_fiche)

    a = p.parse_args()
    a.f(a)


if __name__ == "__main__":
    sys.exit(main())
