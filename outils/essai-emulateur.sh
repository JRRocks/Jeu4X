#!/usr/bin/env bash
# Vérifie l'APK d'essai sur un émulateur Android (CI, D-19) :
#   1. il s'installe et s'ouvre ;
#   2. l'accueil s'affiche ; « Nouvelle partie » puis « Commencer » lancent une partie contre
#      l'ordinateur (plateau lu dans le moteur Rust : « Tour 1 », « Votre tour ») ;
#      toucher « Fin du tour » fait jouer l'ordinateur, puis rend la main au tour 2 ;
#   3. l'appli fermée puis rouverte propose « Continuer la partie », qui reprend au même tour ;
#      puis l'ordinateur finit la partie : écran de fin, accueil sans reprise, partie au carnet ;
#   4. un plantage provoqué ouvre l'écran « … s'est arrêté ».
#   5. mise à jour depuis le jeu (D-50) : avec un faux serveur local, l'APK N propose la version
#      N+1, la télécharge, vérifie son empreinte, et Android l'installe par-dessus.
# Usage : outils/essai-emulateur.sh <apk> <dossier de sortie> [<apk N+1>]
# Sortie : capture-accueil.png (plateau), capture-tour-rouge.png (début du tour 2), capture-nuit.png (mode sombre), capture-plantage.png, resume-emulateur.txt.
set -uo pipefail
APK=$1; SORTIE=$2; APK_SUIVANT=${3:-}
PAQUET=fr.jeu4x.app.essai
mkdir -p "$SORTIE"
RESUME="$SORTIE/resume-emulateur.txt"
echec=0
# Pendant l'essai, le jeu ne demande pas les vraies versions à GitHub : une adresse locale qui ne répond pas.
adb shell setprop debug.jeu4x.maj_url "http://10.0.2.2:9/aucune" || true
note() { echo "$1" | tee -a "$RESUME"; }

montrer_ecran() { # diagnostic : textes visibles à l'écran, dans le journal de la CI
  echo "--- textes à l'écran ($1) ---"
  adb shell uiautomator dump /sdcard/ecran.xml 2>&1 | tail -1
  adb shell cat /sdcard/ecran.xml 2>/dev/null | grep -oE '(text|content-desc)="[^"]+"' | head -40
}

# Un émulateur lent affiche parfois « … isn't responding » pour une appli du système (CI n° 42,
# « Pixel Launcher ») : ce n'est pas notre jeu. On touche « Wait » pour l'écarter.
ecarter_anr() {
  if adb shell cat /sdcard/ecran.xml 2>/dev/null | grep -q "isn't responding"; then
    local cadre
    cadre=$(adb shell cat /sdcard/ecran.xml | tr '>' '\n' | grep -A2 'text="Wait"' | grep -o 'bounds="[^"]*"' | head -1)
    read -r x1 y1 x2 y2 <<<"$(echo "$cadre" | grep -oE '[0-9]+' | tr '\n' ' ')"
    [ -n "${y2:-}" ] && adb shell input tap $(( (x1 + x2) / 2 )) $(( (y1 + y2) / 2 )) && echo "(fenêtre « ne répond pas » du système écartée)"
  fi
}

ecran_contient() { # attend jusqu'à 30 s qu'un texte soit à l'écran
  local texte=$1
  for _ in $(seq 1 15); do
    adb shell uiautomator dump /sdcard/ecran.xml >/dev/null 2>&1
    ecarter_anr
    # Sans tenir compte de la casse : un thème peut écrire ses boutons en majuscules (Voxel, D-41).
    if adb shell cat /sdcard/ecran.xml 2>/dev/null | grep -qiF "$texte"; then return 0; fi
    sleep 2
  done
  return 1
}

: > "$RESUME"
note "Essai à l'émulateur : $(basename "$APK")"
note "Émulateur : Android $(adb shell getprop ro.build.version.release | tr -d '\r') (API $(adb shell getprop ro.build.version.sdk | tr -d '\r')), $(adb shell getprop ro.product.cpu.abi | tr -d '\r')"
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0

if adb install -r "$APK" >/dev/null; then note "OK  installation"; else note "ÉCHEC installation"; exit 1; fi

adb logcat -c
adb shell am start -W -n "$PAQUET/fr.jeu4x.app.MainActivity" >/dev/null
toucher() { # touche le centre du premier nœud qui porte ce texte
  adb shell uiautomator dump /sdcard/ecran.xml >/dev/null 2>&1
  ecarter_anr && adb shell uiautomator dump /sdcard/ecran.xml >/dev/null 2>&1
  local cadre
  cadre=$(adb shell cat /sdcard/ecran.xml | tr '>' '\n' | grep -i -A2 "text=\"$1\"" | grep -o 'bounds="[^"]*"' | head -1)
  read -r x1 y1 x2 y2 <<<"$(echo "$cadre" | grep -oE '[0-9]+' | tr '\n' ' ')"
  [ -n "${y2:-}" ] || return 1
  adb shell input tap $(( (x1 + x2) / 2 )) $(( (y1 + y2) / 2 ))
}

if ecran_contient "Nouvelle partie"; then
  adb exec-out screencap -p > "$SORTIE/capture-menu.png"
  toucher "Nouvelle partie"; sleep 1
fi
# Niveau difficile : c'est lui dont on mesure le temps de réflexion (fluidité).
ecran_contient "Difficile" && toucher "Difficile"; sleep 1
if ecran_contient "Commencer" && toucher "Commencer"; then
  note "OK  accueil, « Nouvelle partie » puis « Commencer » touchés"
else
  note "ÉCHEC écran « Nouvelle partie » ou bouton « Commencer » absent"
  montrer_ecran "nouvelle partie"
  if ecran_contient "Moteur de règles"; then note "      l'écran de contrôle du moteur s'affiche à la place : bibliothèque Rust en défaut"; fi
  echec=1
fi
if ecran_contient "Votre tour" && ecran_contient "Fin du tour"; then
  note "OK  partie lancée depuis le moteur Rust : « Votre tour », l'ordinateur a joué avant si besoin"
else
  note "ÉCHEC plateau absent (« Votre tour » introuvable)"; montrer_ecran "plateau"; echec=1
fi
sleep 2
adb exec-out screencap -p > "$SORTIE/capture-accueil.png"
tour_avant=$(adb shell cat /sdcard/ecran.xml | grep -oE '(text|content-desc)="Tour [0-9]+' | head -1 | grep -oE '[0-9]+$')
if toucher "Fin du tour"; then
  sleep 1
  # Des unités peuvent encore agir : le jeu demande confirmation (aide de S2).
  if ecran_contient "Finir le tour"; then toucher "Finir le tour"; sleep 1; fi
  if ecran_contient "Votre tour" && ecran_contient "Tour $(( ${tour_avant:-1} + 1 ))"; then
    note "OK  « Fin du tour » touché : l'ordinateur joue, puis c'est de nouveau notre tour (tour $(( ${tour_avant:-1} + 1 )))"
  else
    note "ÉCHEC « Fin du tour » touché, mais pas de retour à notre tour"; echec=1
  fi
  sleep 2  # la vue glisse vers nos unités (D-21) : laisser finir l'animation
  adb exec-out screencap -p > "$SORTIE/capture-tour-rouge.png"
  # Mode sombre du téléphone : le plateau passe aux sprites de Nuit (D-33), la partie continue.
  adb shell cmd uimode night yes >/dev/null 2>&1
  sleep 4
  if ecran_contient "Fin du tour"; then note "OK  mode sombre : la partie continue (sprites de Nuit)"; else note "ÉCHEC mode sombre : la partie a disparu"; montrer_ecran "nuit"; echec=1; fi
  adb exec-out screencap -p > "$SORTIE/capture-nuit.png"
  adb shell cmd uimode night no >/dev/null 2>&1
  sleep 2
  # Sortie puis reprise : l'appli fermée net, rouverte, reprend la partie sauvegardée au même tour.
  tour_sauve=$(( ${tour_avant:-1} + 1 ))
  adb shell am force-stop "$PAQUET"
  adb shell am start -W -n "$PAQUET/fr.jeu4x.app.MainActivity" >/dev/null
  if ecran_contient "Continuer la partie" && toucher "Continuer la partie" && ecran_contient "Votre tour" && ecran_contient "Tour $tour_sauve"; then
    note "OK  appli fermée puis rouverte : « Continuer la partie » reprend au tour $tour_sauve"
  else
    note "ÉCHEC reprise de la partie sauvegardée"; montrer_ecran "reprise"; echec=1
  fi
  # Un vrai tour de nuit (D-32) : l'ordinateur joue à notre place jusqu'au premier tour de nuit.
  adb shell input keyevent KEYCODE_BACK; sleep 1
  if toucher "Avancer jusqu'à la nuit (essai)"; then
    nuit=1
    for _ in $(seq 1 8); do ecran_contient "Nuit 1/2" && { nuit=0; break; }; done
    if [ $nuit -eq 0 ]; then
      sleep 3; adb exec-out screencap -p > "$SORTIE/capture-nuit-jeu.png"
      note "OK  premier tour de nuit atteint (voile de nuit à l'écran)"
    else
      note "ÉCHEC la nuit n'arrive pas"; montrer_ecran "nuit du jeu"; echec=1
    fi
  else
    note "ÉCHEC menu en jeu : « Avancer jusqu'à la nuit (essai) » absent"; montrer_ecran "menu nuit"; echec=1
  fi
  # Fin de partie : menu (bouton retour), « Finir à ma place (essai) », jusqu'à l'écran de fin.
  adb shell input keyevent KEYCODE_BACK; sleep 1
  if toucher "Finir à ma place (essai)"; then
    fini=1
    for _ in $(seq 1 8); do ecran_contient "Code de la carte" && { fini=0; break; }; done
    if [ $fini -eq 0 ]; then
      note "OK  partie jouée jusqu'à l'écran de fin"
      sleep 1; adb exec-out screencap -p > "$SORTIE/capture-fin.png"
      toucher "Accueil"; sleep 2
      if ecran_contient "Nouvelle partie" && ! adb shell cat /sdcard/ecran.xml | grep -qiF "Continuer la partie"; then
        note "OK  retour à l'accueil : la partie finie n'est plus à reprendre"
      else
        note "ÉCHEC accueil après la fin"; montrer_ecran "après la fin"; echec=1
      fi
      # Petit écran de l'émulateur : l'entrée « Carnet des parties » est sous le pli, on fait défiler.
      adb shell input swipe 160 560 160 120 300; sleep 1
      # Accueil D-44 : « Carnet » est dans la rangée d'icônes ; chaque fiche porte « date · code ».
      if toucher "Carnet" && ecran_contient " · "; then
        note "OK  la partie finie est au carnet"
        adb exec-out screencap -p > "$SORTIE/capture-carnet.png"
      else
        note "ÉCHEC carnet vide après la partie"; montrer_ecran "carnet"; echec=1
      fi
    else
      note "ÉCHEC l'écran de fin n'arrive pas"; montrer_ecran "fin"; echec=1
    fi
  else
    note "ÉCHEC menu en jeu : « Finir à ma place (essai) » absent"; montrer_ecran "menu"; echec=1
  fi
else
  note "ÉCHEC bouton « Fin du tour » introuvable"; echec=1
fi
# Thème (D-42) : la rubrique des Réglages, le choix de Faïence, gardé après la fermeture de l'appli.
# Les libellés de l'accueil sont en majuscules dans le Voxel et dans Faïence.
ouvrir_reglages() {
  adb shell am force-stop "$PAQUET"
  adb shell am start -W -n "$PAQUET/fr.jeu4x.app.MainActivity" >/dev/null
  ecran_contient "Nouvelle partie" || return 1
  adb shell input swipe 160 560 160 120 300; sleep 1
  toucher "RÉGLAGES" || return 1
  ecran_contient "Bruitages" || return 1
  # La rubrique « Essais d'animation » allonge la page : on descend par petits pas jusqu'au thème.
  for _ in 1 2 3 4 5 6; do
    adb shell uiautomator dump /sdcard/ecran.xml >/dev/null 2>&1
    adb shell cat /sdcard/ecran.xml | grep -qF 'text="Faïence"' && return 0
    adb shell input swipe 160 500 160 320 400; sleep 1
  done
  ecran_contient "Faïence"
}
if ouvrir_reglages; then
  note "OK  rubrique « Thème » des Réglages"
  adb exec-out screencap -p > "$SORTIE/capture-reglages-theme.png"
  toucher "Faïence"; sleep 2
  if ouvrir_reglages; then
    note "INFO thème Faïence choisi puis appli relancée : voir la capture du thème gardé"
    adb exec-out screencap -p > "$SORTIE/capture-theme-garde.png"
    adb shell input keyevent KEYCODE_BACK; sleep 1
    adb shell input swipe 160 120 160 560 300; sleep 1
    adb exec-out screencap -p > "$SORTIE/capture-accueil-faience.png"
  else
    note "ÉCHEC Réglages après la relance"; montrer_ecran "réglages relancés"; echec=1
  fi
else
  note "ÉCHEC rubrique « Thème » des Réglages absente"; montrer_ecran "réglages"; echec=1
fi
# Fluidité : temps de calcul du tour de l'ordinateur, le pire de la partie, au niveau difficile.
pire=$(adb logcat -d -s Jeu4X:I | grep -oE "tourIa niveau=2 ms=[0-9]+" | grep -oE "[0-9]+$" | sort -n | tail -1)
nb=$(adb logcat -d -s Jeu4X:I | grep -c "tourIa niveau=2")
[ -n "$pire" ] && note "INFO tour de l'ordinateur au niveau difficile : ${pire} ms au pire sur $nb tours" || note "INFO temps de l'IA difficile non relevé"
echo "--- logcat de l'appli (ouverture) ---"; adb logcat -d | grep -E "jeu4x|Jeu4X|AndroidRuntime" | tail -40

adb shell am force-stop "$PAQUET"
adb logcat -c
adb shell am start -n "$PAQUET/fr.jeu4x.app.MainActivity" --ez fr.jeu4x.app.PLANTAGE_DE_TEST true >/dev/null
if ecran_contient "est arrêté"; then
  note "OK  plantage provoqué : l'écran du rapport de plantage s'ouvre"
  if ecran_contient "Plantage de test demandé"; then note "OK  le rapport contient la cause du plantage"; else note "ÉCHEC cause absente du rapport"; echec=1; fi
else
  note "ÉCHEC écran du rapport de plantage absent"
  echec=1
fi
adb exec-out screencap -p > "$SORTIE/capture-plantage.png"
echo "--- logcat de l'appli (plantage) ---"; adb logcat -d | grep -E "jeu4x|Jeu4X|AndroidRuntime" | tail -40

# Après le rapport vu, l'appli repart normalement.
adb shell am force-stop "$PAQUET"
adb shell am start -W -n "$PAQUET/fr.jeu4x.app.MainActivity" >/dev/null
if ecran_contient "Nouvelle partie"; then
  note "OK  relance normale après le rapport"
else
  note "ÉCHEC relance normale après le rapport"
  echec=1
fi
# Mise à jour depuis le jeu (D-50), de la version N vers N+1, avec un faux serveur local.
if [ -n "$APK_SUIVANT" ] && [ -f "$APK_SUIVANT" ]; then
  srv=$(mktemp -d)
  nomN1=$(basename "$APK_SUIVANT")
  versionN1=$(echo "$nomN1" | sed -E 's/^Jeu4X-essai\.(.*)\.apk$/\1/')
  cp "$APK_SUIVANT" "$srv/$nomN1"
  empreinte=$(sha256sum "$srv/$nomN1" | cut -d' ' -f1)
  taille=$(stat -c %s "$srv/$nomN1")
  notes=$(awk '/^## /{n++; next} n==1' docs/NOUVEAUTES.md 2>/dev/null | python3 -c 'import json,sys; print(json.dumps(sys.stdin.read().strip()))')
  cat > "$srv/releases.json" <<FIN
[{"tag_name":"essai-$versionN1","draft":false,"prerelease":true,"body":$notes,
  "assets":[{"name":"$nomN1","size":$taille,"browser_download_url":"http://10.0.2.2:8765/$nomN1","digest":"sha256:$empreinte"}]}]
FIN
  ( cd "$srv" && python3 -m http.server 8765 >/dev/null 2>&1 ) & serveur=$!
  sleep 2
  avant=$(adb shell dumpsys package "$PAQUET" | grep -m1 -oE "versionCode=[0-9]+")
  adb shell setprop debug.jeu4x.maj_url "http://10.0.2.2:8765/releases.json"
  # L'autorisation « installer des applis inconnues », accordée d'avance pour l'essai.
  adb shell appops set "$PAQUET" REQUEST_INSTALL_PACKAGES allow || true
  adb shell am force-stop "$PAQUET"
  adb shell am start -W -n "$PAQUET/fr.jeu4x.app.MainActivity" >/dev/null
  if ecran_contient "Nouvelle version"; then
    note "OK  mise à jour : la fenêtre propose la version $versionN1 ($avant installée)"
    adb exec-out screencap -p > "$SORTIE/capture-maj.png"
    toucher "METTRE À JOUR" || toucher "Mettre à jour"
    installe=1
    for _ in $(seq 1 12); do
      ecarter_anr
      # L'installateur d'Android : « Mettre à jour » ou « Update », puis l'application est remplacée.
      if adb shell cat /sdcard/ecran.xml 2>/dev/null | grep -qE 'text="(Update|UPDATE|Install|INSTALL)"'; then
        toucher "Update" || toucher "UPDATE" || toucher "Install" || toucher "INSTALL"
      fi
      apres=$(adb shell dumpsys package "$PAQUET" | grep -m1 -oE "versionCode=[0-9]+")
      if [ "$apres" != "$avant" ] && [ -n "$apres" ]; then installe=0; break; fi
      sleep 5; adb shell uiautomator dump /sdcard/ecran.xml >/dev/null 2>&1
    done
    if [ $installe -eq 0 ]; then
      note "OK  mise à jour installée par-dessus : $avant → $apres, empreinte vérifiée par le jeu"
      adb shell am start -W -n "$PAQUET/fr.jeu4x.app.MainActivity" >/dev/null
      if ecran_contient "Nouvelle partie" && ! adb shell cat /sdcard/ecran.xml | grep -qF "Nouvelle version"; then
        note "OK  après la mise à jour : le jeu s'ouvre, plus rien à proposer"
      else
        note "ÉCHEC après la mise à jour"; montrer_ecran "après la mise à jour"; echec=1
      fi
    else
      note "ÉCHEC mise à jour : version toujours $avant"; montrer_ecran "mise à jour"; adb exec-out screencap -p > "$SORTIE/capture-maj-echec.png"; echec=1
    fi
  else
    note "ÉCHEC mise à jour : aucune fenêtre ne propose la version $versionN1"; montrer_ecran "maj"; echec=1
  fi
  kill "$serveur" 2>/dev/null || true
fi
[ $echec -eq 0 ] && note "Résultat : tout est vert" || note "Résultat : au moins un échec"
exit $echec
