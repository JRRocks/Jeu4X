# Planche DA-032 : icônes 3D, icône de l'application, lancement et effets (D-38).
# Usage : python planche32.py   (depuis la racine du dépôt, Pillow requis)
import json, os
from PIL import Image, ImageDraw, ImageFont
R = 'art'
fnt = lambda s, b=False: ImageFont.truetype('/usr/share/fonts/opentype/inter/Inter-%s.otf' % ('Bold' if b else 'Regular'), s)
noms = json.load(open(f'{R}/icones/128/icones.json'))['icones']
W, col, cel = 2000, 12, 160
lignes = (len(noms) + col - 1) // col
H = 150 + lignes * (cel + 34) * 2 + 120 + 560 + 60 + 6 * 0 + 420
im = Image.new('RGB', (W, H), (233, 231, 226)); d = ImageDraw.Draw(im)
d.text((40, 30), 'DA-032  Icônes 3D, icône de l’application, effets', font=fnt(40, True), fill=(28, 30, 36))
d.text((40, 84), 'Chaque icône sur fond clair puis sur fond sombre : le liseré la détache des deux. 128 px ici ; aussi en 64 px.', font=fnt(22), fill=(60, 58, 53))
y = 140
for fond, txt in (((255, 255, 255), (85, 91, 102)), ((28, 33, 42), (169, 177, 189))):
    d.rectangle((30, y - 10, W - 30, y + lignes * (cel + 34)), fill=fond)
    for i, n in enumerate(noms):
        x0, y0 = 40 + (i % col) * cel, y + (i // col) * (cel + 34)
        ic = Image.open(f'{R}/icones/128/{n}.png'); im.paste(ic, (x0 + 16, y0), ic)
        t = n.replace('icone_', '').replace('avancee_', 'av. ').replace('batiment_', 'bât. ').replace('exploitation_', 'expl. ')
        d.text((x0 + cel // 2 - 4, y0 + 138), t, font=fnt(16), fill=txt, anchor='mt')
    y += lignes * (cel + 34) + 30
d.text((40, y), 'Icône de l’application (couches adaptatives : avant, fond kraft, monochrome) et lancement', font=fnt(26, True), fill=(28, 30, 36)); y += 50
x = 40
for f, s in (('icone_512.png', 300), ('ic_launcher_xxxhdpi.png', 192), ('ic_launcher_monochrome_xxxhdpi.png', 300)):
    a = Image.open(f'{R}/application/{f}').convert('RGBA').resize((s, s))
    if 'mono' in f:
        b = Image.new('RGBA', (s, s), (60, 70, 90, 255)); b.alpha_composite(a); a = b
    im.paste(a, (x, y), a); x += s + 40
for f in ('lancement_jour.webp', 'lancement_nuit.webp', 'accueil_jour.webp', 'accueil_nuit.webp'):
    a = Image.open(f'{R}/application/{f}').convert('RGBA'); a.thumbnail((300, 380))
    b = Image.new('RGBA', a.size, (226, 201, 160, 255) if 'jour' in f else (12, 16, 24, 255)); b.alpha_composite(a)
    if x + b.width > W - 30: break
    im.paste(b, (x, y)); x += b.width + 24
y += 400
d.text((40, y), 'Effets : 8 images de 192 × 240, 16 images par seconde, même ancre que les sprites', font=fnt(26, True), fill=(28, 30, 36)); y += 46
fx = json.load(open(f'{R}/effets/192/effets.json'))['effets']
for i, n in enumerate(fx):
    a = Image.open(f'{R}/effets/192/{fx[n]["fichier"]}').convert('RGBA')
    a = a.resize((a.width // 2, a.height // 2))
    x0, y0 = 40 + (i % 2) * 980, y + (i // 2) * 135
    t = Image.open(f'{R}/sprites/epaisse-facettes-trapu/jour/96/terrain_P.png').convert('RGBA')
    for k in range(8): im.paste(t, (x0 + 120 + k * 96, y0), t)
    im.paste(a, (x0 + 120, y0), a)
    d.text((x0, y0 + 50), n, font=fnt(22, True), fill=(28, 30, 36))
y += 3 * 135 + 20
im = im.crop((0, 0, W, y))
im.quantize(256).save('docs/direction-artistique/apercus/DA-032-icones-effets.png', optimize=True)
