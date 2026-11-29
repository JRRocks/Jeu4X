# Retouches finales des rendus, par style (Pillow et numpy, sans image venue d'ailleurs).
import numpy as np
from PIL import Image, ImageFilter, ImageOps

GRAINE = 7


def bruit(h, w, flou, graine=GRAINE):
    rng = np.random.default_rng(graine)
    n = Image.fromarray((rng.random((h, w)) * 255).astype(np.uint8))
    if flou:
        n = n.filter(ImageFilter.GaussianBlur(flou))
    a = np.asarray(n).astype(np.float32) / 255
    return (a - a.mean()) / (a.std() + 1e-6)


def f32(im):
    return np.asarray(im.convert('RGB')).astype(np.float32) / 255


def img(a):
    return Image.fromarray((np.clip(a, 0, 1) * 255).astype(np.uint8))


def chaleur(im, st, moment):
    a = f32(im)
    if moment == 'jour':
        a = a * np.array([1.05, 1.0, 0.92]) + 0.01
    a = 0.5 + (a - 0.5) * 1.06
    return img(a)


def contraste(im, st, moment):
    a = f32(im)
    return img(0.5 + (a - 0.5) * 1.08)


def tiltshift(im, st, moment):
    """Flou des bords haut et bas, comme une photo de maquette (le centre reste net)."""
    w, h = im.size
    flou = im.filter(ImageFilter.GaussianBlur(w / 80))
    y = np.linspace(0, 1, h)[:, None]
    net = np.clip(1 - (np.abs(y - 0.49) - 0.1) / 0.12, 0, 1)
    m = Image.fromarray((np.repeat(net, w, 1) * 255).astype(np.uint8))
    return Image.composite(im, flou, m)


def vignette(im, st, moment):
    a = f32(im)
    h, w = a.shape[:2]
    y, x = np.mgrid[0:h, 0:w]
    d = np.sqrt(((x - w / 2) / (w / 2)) ** 2 + ((y - h * 0.4) / (h * 0.6)) ** 2)
    return img(a * (1 - 0.28 * np.clip(d - 0.5, 0, 1)[..., None]))


def doux(im, st, moment):
    a = f32(im)
    b = f32(im.filter(ImageFilter.GaussianBlur(3)))
    return img(a * 0.85 + b * 0.15 + 0.015)


def aquarelle(im, st, moment):
    """Lavis : couleurs qui débordent un peu, bords foncés des taches, grain du papier."""
    h, w = im.size[1], im.size[0]
    a = f32(im)
    traits = a.max(axis=2) < 0.3                         # l'encre (Freestyle) reste nette
    b = f32(im.filter(ImageFilter.GaussianBlur(1.2)))
    lav = b * 0.8 + a * 0.2
    bord = np.abs(f32(im.filter(ImageFilter.GaussianBlur(5))) - b).sum(axis=2, keepdims=True)
    lav = lav * (1 - np.clip(bord * 2.2, 0, 0.4))       # assombrit le bord des taches
    lav = 1 - (1 - lav) * 0.95                            # couleurs plus légères, comme l'eau
    pap = bruit(h, w, 1.2)[..., None] * 0.025 + bruit(h, w, 12, 3)[..., None] * 0.03
    lav = lav * (1 + pap)
    lav[traits] = a[traits] * 0.9
    return img(lav)


def kuwahara(a, r):
    """Filtre de Kuwahara (aplats et bords nets, comme des coups de pinceau)."""
    h, w, _ = a.shape
    pad = np.pad(a, ((r, r), (r, r), (0, 0)), mode='edge')
    ii = pad.cumsum(0).cumsum(1)
    ii2 = (pad ** 2).cumsum(0).cumsum(1)
    ii = np.pad(ii, ((1, 0), (1, 0), (0, 0)))
    ii2 = np.pad(ii2, ((1, 0), (1, 0), (0, 0)))
    n = (r + 1) ** 2

    def box(S, y0, x0):
        return (S[y0 + r + 1:y0 + r + 1 + h, x0 + r + 1:x0 + r + 1 + w] - S[y0:y0 + h, x0 + r + 1:x0 + r + 1 + w]
                - S[y0 + r + 1:y0 + r + 1 + h, x0:x0 + w] + S[y0:y0 + h, x0:x0 + w])
    best_m = None
    best_v = None
    for dy in (0, r):
        for dx in (0, r):
            m = box(ii, dy, dx) / n
            v = (box(ii2, dy, dx) / n - m ** 2).sum(axis=2)
            if best_v is None:
                best_m, best_v = m, v
            else:
                sel = v < best_v
                best_m[sel] = m[sel]
                best_v[sel] = v[sel]
    return best_m


def peinture(im, st, moment):
    a = f32(im)
    a = kuwahara(a, 6)
    a = kuwahara(a, 3)
    a = 0.5 + (a - 0.5) * 1.07
    return img(a)


def toile(im, st, moment):
    h, w = im.size[1], im.size[0]
    a = f32(im)
    rng = np.random.default_rng(5)
    # touches de pinceau : bruit étiré en diagonale
    n = Image.fromarray((rng.random((h // 3, w // 3)) * 255).astype(np.uint8)).resize((w, h), Image.BICUBIC)
    n = n.filter(ImageFilter.GaussianBlur(1)).rotate(30, resample=Image.BICUBIC)
    t = np.asarray(n).astype(np.float32) / 255 - 0.5
    return img(a * (1 + t[..., None] * 0.09))


def papier(im, st, moment):
    h, w = im.size[1], im.size[0]
    a = f32(im)
    fib = bruit(h, w, 0.6) * 0.018 + bruit(h, w, 6, 4) * 0.02
    return img(a * (1 + fib[..., None]))


def verre(im, st, moment):
    """Vitrail : le verre brille un peu au-delà de ses plombs, grain irrégulier du verre."""
    h, w = im.size[1], im.size[0]
    a = f32(im)
    lum = a.max(axis=2, keepdims=True)
    halo = f32(img(a * (lum > 0.55)).filter(ImageFilter.GaussianBlur(9)))
    g = bruit(h, w, 2.5, 9)[..., None] * 0.05
    return img(a * (1 + g) + halo * (0.22 if moment == 'jour' else 0.4))


def pixel(im, st, moment):
    """Peu de couleurs, sans dégradé, puis agrandi sans lissage."""
    px = st.get('pixels', 4)
    q = im.convert('RGB').quantize(colors=48, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).convert('RGB')
    a = np.asarray(q).astype(np.int16)
    # contour sombre d'un pixel là où la couleur change fortement (silhouettes)
    d = np.abs(np.diff(a.sum(axis=2), axis=0, prepend=a[:1].sum(axis=2))) + np.abs(np.diff(a.sum(axis=2), axis=1, prepend=a[:, :1].sum(axis=2)))
    a = a.copy()
    a[d > 260] = (a[d > 260] * 0.45).astype(np.int16)
    q = Image.fromarray(a.astype(np.uint8))
    return q.resize((q.width * px, q.height * px), Image.NEAREST)


def gravure(im, st, moment):
    """Taille-douce : hachures selon l'ombre, encre sépia sur papier, rehauts d'aquarelle légers."""
    h, w = im.size[1], im.size[0]
    a = f32(im)
    L = (a * np.array([0.3, 0.59, 0.11])).sum(axis=2)
    y, x = np.mgrid[0:h, 0:w]
    pas = 7
    h1 = ((x + y) % pas) < 1.6
    h2 = ((x - y) % pas) < 1.4
    h3 = (y % (pas - 2)) < 1.2
    encre = (L < 0.7) & h1 | (L < 0.5) & h2 | (L < 0.32) & h3 | (L < 0.14)
    nuit = moment == 'nuit'
    pap = np.array([0.94, 0.89, 0.78]) if not nuit else np.array([0.66, 0.70, 0.84])
    ink = np.array([0.23, 0.16, 0.09]) if not nuit else np.array([0.07, 0.08, 0.20])
    teinte = 1 - (1 - a) * 0.62                               # aquarelle légère des cartes anciennes
    out = pap * teinte
    out[encre] = ink
    out = out * (1 + bruit(h, w, 1.0)[..., None] * 0.02)
    return img(out)


RETOUCHES = {k: v for k, v in globals().items() if callable(v) and k in (
    'chaleur', 'contraste', 'tiltshift', 'vignette', 'doux', 'aquarelle', 'peinture', 'toile', 'papier', 'verre', 'pixel', 'gravure')}


def appliquer(chemin, st, moment):
    im = Image.open(chemin).convert('RGB')
    for r in st.get('retouche', []):
        im = RETOUCHES[r](im, st, moment)
    im.save(chemin, optimize=True)
