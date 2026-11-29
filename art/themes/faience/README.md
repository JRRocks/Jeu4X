# Thème Faïence (DB-008, D-41)

Thème au choix du joueur, produit par S6.2 : des pièces en céramique émaillée, blanc laiteux et bleu de cobalt, avec des reflets brillants et des filets d'or.

| Chemin | Contenu |
|---|---|
| `sprites/jour/192/`, `sprites/nuit/192/` | 86 sprites chacun, WebP sans perte, 192 × 240, et leur `sprites.json` |
| `icones/96/` | 55 icônes de l'interface dans la matière du thème, WebP sans perte, mêmes noms qu'`art/icones/`, et `icones.json` |
| `polices/` | Playfair Display SemiBold et Bold (lues par l'application) ; `petites-capitales/PlayfairDisplaySC-Bold.ttf` à part ; licence OFL dans `OFL.txt` |
| `theme.json` | Interface : polices, couleurs jour et nuit, formes, éléments, icônes, contrastes |
| `scripts/faience.py` | Palette, émail et variantes de forme du thème |

Les modèles et le rendu sont communs avec Art déco : `../art-deco/scripts/formes.py` et `../art-deco/scripts/rendu.py`.

```
python ../art-deco/scripts/rendu.py --theme faience --palette jour|nuit [--taille 192] [--seul nom]
```

Le contrat est celui d'`art/README.md`, sans changement ; seul le format passe en WebP. L'épaisseur de case est de 0,2. Les clans se distinguent par la coiffe et par le monument de la ville, comme dans les autres thèmes.
