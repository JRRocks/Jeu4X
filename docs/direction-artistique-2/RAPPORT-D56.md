# Rapport S6.2 → session maître (D-56)

> 2026-12-01. Ce rapport est écrit ici parce que l'envoi direct à la session maître a été refusé : il demandait un appareil de confiance.

L'aperçu des animations Voxel est prêt. Il attend le « oui » de l'utilisateur.

- `animations/attaque_<type>_192.gif` est à la taille du jeu, et `animations/attaque_<type>_384.gif` au double. Les GIF tournent à 16 images par seconde, rendus dans Blender (Cycles) avec la caméra, le soleil et les ombres des sprites.
  - **Lancier** : il abaisse la lance, se fend d'un pas et pique.
  - **Archer** : il tend l'arc, et la flèche vole jusqu'à la cible à 2 cases.
  - **Catapulte** : la pierre part en cloche jusqu'à la cible à 3 cases.
  - **Cavalier** : il se cabre, charge au galop et revient.
- Le jeu d'animations des neuf types, le coup reçu, la mort et le déplacement sont décrits dans `animations.md`.
- **Format** : il n'est pas arrêté, la question est posée à S7. Il faut compter 1,6 à 1,8 Mo par thème avec perte, soit 8 à 9 Mo pour cinq thèmes, plus que la marge de 5,6 Mo. Il y a trois pistes, détaillées dans `animations.md` § 4.

Questions pour l'utilisateur :
1. L'allure des quatre attaques convient-elle ? Réponses possibles : oui, ou à reprendre en disant lesquelles.
2. Le rythme est-il bon, trop lent ou trop rapide ?

Non vérifié : l'affichage sur le téléphone. Rien n'est encore branché dans l'application.
