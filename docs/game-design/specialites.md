# Les spécialités des unités (D-48)

> Session 2, le 2026-11-30. Règle du jeu, sans code. D'après les règles 6 (`moteur/regles/src/donnees.rs` et `partie.rs`, `VERSION_REGLES = 6`).
> Données pour S1 : `specialites.json`. Logos et icônes à dessiner dans chaque thème par S6.2 et S6 (D-41, D-43, D-45). Les noms et les logos sont les nôtres (D-03).

## 1. L'unité classique

On compare chaque type à une **unité classique**, qui n'existe pas en jeu : c'est la référence. Elle a les valeurs du Lancier, mais sans son bonus contre le Cavalier.

| Ce qui se compare | Valeur classique | Montré seulement si… |
|---|---|---|
| Déplacement | 1 case | le type va plus loin ou moins loin |
| Portée | 1 (au contact) | le type tire de plus loin |
| Portée minimale | aucune (peut frapper une case voisine) | le type ne peut pas frapper au contact |
| Vision | 2 cases | le type voit plus ou moins loin |
| Triangle des unités | aucun bonus | le type a +2 contre une classe |
| Attaquer, riposter | oui, les deux | le type ne peut pas |
| Terrain | règles communes (montagne et eau infranchissables) | le type a un accès en plus |
| Capacités | aucune | le type en a une |

**Toujours affichés**, pour chaque unité, quoi qu'il arrive : **vie, attaque, défense** (et le prix dans le panneau de la ville). Ce ne sont pas des spécialités : toutes les unités en ont.

**Ce qui n'est pas une spécialité** : les effets de clan, d'avancée ou de la nuit (+1 de vision des Vents-Errants, Forge, Arène, −1 de vision la nuit). Ils ne changent pas la fiche du type. S'ils s'appliquent à l'unité touchée, ils s'affichent à part, dans une ligne « en ce moment », avec l'icône de leur source.

Règle d'affichage : une ligne par écart, avec **une icône et un chiffre** (« +2 » et l'icône du déplacement), dans l'esprit de D-43. Un type sans écart n'affiche rien d'autre que son logo.

## 2. Tableau résumé

| Type | Famille | Spécialité | Idée du logo | Ce qui sort de l'ordinaire |
|---|---|---|---|---|
| Éclaireur | Exploration | Reconnaissance | boussole | déplacement 3, vision 3 |
| Lancier | Mêlée | Garde | pointe de lance | +2 contre le Cavalier |
| Archer | Tir | Tir | arc bandé et flèche | portée 2, +2 contre le Lancier |
| Cavalier | Monture | Charge | fer à cheval | déplacement 2, +2 contre l'Archer |
| Catapulte | Tir | Siège | pierre qui fend un rempart | portée 3, portée minimale 2, vision 1, +4 contre une ville |
| Coureur de crête (Crocs-Rouges) | Mêlée | Harcèlement | flèche aller-retour | déplacement 2, bouge après avoir attaqué |
| Porte-pavois (Murailliers) | Soutien | Protection | grand bouclier | +1 en défense aux voisins |
| Astronome (Veilleurs d'Astres) | Soutien | Observation | lunette et étoile | n'attaque pas, déplacement 2, vision 3, lunette |
| Guetteur-planeur (Vents-Errants) | Exploration | Vol | aile au-dessus d'un sommet | déplacement 3, vision 3, montagnes |

Familles (cinq), pour regrouper les logos par couleur ou par cadre si S6 le souhaite :
- **Exploration** : ceux qui vont loin et voient loin ;
- **Mêlée** : ceux qui frappent au contact ;
- **Tir** : ceux qui frappent de loin ;
- **Monture** : ceux qui chargent ;
- **Soutien** : ceux qui aident les autres.

## 3. Fiches

### Éclaireur · Reconnaissance
- Déplacement **3** (+2).
- Vision **3** (+1).

### Lancier · Garde
- **+2** en attaque et en défense contre le **Cavalier**.
- Pour le reste, c'est l'unité classique.

### Archer · Tir
- Portée **2** (+1). Quand il tire de 2 cases, une unité qui ne frappe qu'au contact ne peut pas lui riposter.
- **+2** en attaque et en défense contre le **Lancier**.

### Cavalier · Charge
- Déplacement **2** (+1).
- **+2** en attaque et en défense contre l'**Archer**.

### Catapulte · Siège
- Portée **3** (+2).
- Portée minimale **2** : elle ne peut pas frapper une case voisine, et ne riposte pas au contact.
- Vision **1** (−1).
- **+4** en attaque contre une unité dans une ville.

### Coureur de crête · Harcèlement (Crocs-Rouges)
- Déplacement **2** (+1).
- **Frappe et repli** : il peut encore se déplacer après avoir attaqué, sans attaquer de nouveau.

### Porte-pavois · Protection (Murailliers)
- **Garde** : +1 en défense pour les unités amies voisines. Plusieurs porte-pavois ne se cumulent pas.

### Astronome · Observation (Veilleurs d'Astres)
- **N'attaque pas** et ne riposte jamais.
- Déplacement **2** (+1).
- Vision **3** (+1).
- **Lunette** : une fois par tour, rend visible un carré de 3 × 3 cases dont le centre est à 4 cases de lui au plus.

### Guetteur-planeur · Vol (Vents-Errants)
- Déplacement **3** (+2).
- Vision **3** (+1).
- **Montagnes** : il y entre et s'y arrête, pour un coût de 2.

## 4. Icônes des écarts (à dessiner une fois, dans chaque thème)

| Icône (`icon` du JSON) | Idée | Utilisée par |
|---|---|---|
| `deplacement` | bottes ou flèche de pas | Éclaireur, Cavalier, Coureur, Astronome, Guetteur |
| `vision` | œil | Éclaireur, Catapulte, Astronome, Guetteur |
| `portee` | cible et trait | Archer, Catapulte |
| `portee_min` | cible barrée au centre | Catapulte |
| `contre_cavalier` | pointe de lance sur fer à cheval | Lancier |
| `contre_archer` | fer à cheval sur arc | Cavalier |
| `contre_lancier` | arc sur pointe de lance | Archer |
| `siege` | rempart fissuré | Catapulte |
| `frappe_repli` | flèche aller-retour | Coureur de crête |
| `garde` | petit bouclier sur deux silhouettes | Porte-pavois |
| `sans_attaque` | épée barrée | Astronome |
| `lunette` | lunette | Astronome |
| `montagne` | sommet | Guetteur-planeur |

Plusieurs icônes existent peut-être déjà parmi les 119 icônes des menus (D-45), par exemple la vision ou le déplacement : S6.2 et S6 les reprennent si elles conviennent.

## 5. Le fichier `specialites.json`

- `classic` : les valeurs de l'unité classique ; `always_shown` : vie, attaque, défense ; `compared` : ce qui se compare.
- `families` : les cinq familles.
- `units` : pour chaque type, dans l'ordre de `TypeUnite`, on trouve les champs suivants.
  - `id` est l'identifiant anglais de `regles-v1.md` § 12.3, et `engine_type` le nom dans le moteur.
  - Viennent ensuite le nom affiché, la famille, la spécialité et l'idée du logo.
  - `deviations` est la liste des écarts. Chacun a son genre, son icône, sa valeur dans le moteur, l'étiquette courte à côté de l'icône et une phrase pour la fiche détaillée.
- Les valeurs sont celles des règles 6. Si une règle change, S1 peut recalculer les écarts « déplacement », « portée », « portée minimale » et « vision » directement depuis `FICHES`, en les comparant à `classic`. Le JSON sert alors de référence pour les noms, les logos et les capacités.

## 6. Suivi

- 2026-11-30 : S6.2 a livré les 9 logos et les 13 icônes d'écart pour Voxel, Art déco et Faïence (`s6-2-styles`, 917a4a6), et les a transmis à S1.
  - Les logos `specialite_<type>` portent la couleur de leur famille.
  - Quatre écarts reprennent des icônes de menu existantes (vision, portée, lunette, montagne) ; les neuf autres sont nouveaux et s'appellent `ecart_<icon>`.
  - La table qui relie le champ `icon` de `specialites.json` aux fichiers est dans `icones.json`, rubrique « ecarts ».
