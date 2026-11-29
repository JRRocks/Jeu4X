# Réduit les images des styles à 256 couleurs et les réenregistre sans métadonnées.
import glob
import os
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
for f in sorted(glob.glob(os.path.join(ICI, '..', 'DA-0*', '*.png'))):
    im = Image.open(f).convert('RGB')
    im.quantize(256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.FLOYDSTEINBERG).save(f, optimize=True)
    print(os.path.relpath(f, ICI), os.path.getsize(f) // 1024, 'Ko')
