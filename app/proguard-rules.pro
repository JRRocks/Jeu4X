# R8 (PE-08 de S7, D-51). Aucun renommage : les rapports de plantage gardent les vrais noms et les lignes.
-dontobfuscate
-keepattributes SourceFile,LineNumberTable

# Le pont Rust : les fonctions natives s'appellent Java_fr_jeu4x_app_moteur_Moteur_<méthode>.
-keep class fr.jeu4x.app.moteur.Moteur { *; }
