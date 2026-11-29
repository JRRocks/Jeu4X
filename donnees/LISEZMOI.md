# Module `donnees` : le carnet des parties

Bibliothèque Kotlin pure (aucune dépendance Android), écrite par S4 (D-38 ; DO-001 à DO-003).
Format des fichiers : `docs/donnees/format-carnet.md`.

## Brancher le module (S1)

- `settings.gradle.kts` : `include(":donnees")`
- `build.gradle.kts` racine : `id("org.jetbrains.kotlin.jvm") version "2.0.21" apply false`
- `app/build.gradle.kts` : `implementation(project(":donnees"))`
- Tests : `./gradlew :donnees:test`

## Utiliser

```kotlin
val carnet = Carnet(File(filesDir, "carnet"))
carnet.enregistrer(PartieJouee(id = PartieJouee.nouvelId(), jour = "2026-11-29", versionRegles = 3,
    versionCodage = 3, graine = graine, taille = 11, limiteTours = 80, joueurs = joueurs,
    actions = actionsAppliquees, gagnant = 0, scores = scores, tours = 27,
    fin = Fin.VICTOIRE_CAPITALE, dureeSecondes = 912, replay = texteReplayDuMoteur))
carnet.liste()            // la plus récente en premier
carnet.statistiques()     // victoires, nulles, abandons, par clan, par IA adverse, séries
carnet.exporter(flux)     // fichier .jeu4x
carnet.importer(flux)     // sans doublon ; rend le nombre de parties ajoutées
```

La revue coup par coup rejoue `actions` depuis `graine` avec le moteur de règles.
