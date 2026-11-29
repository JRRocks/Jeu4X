#!/usr/bin/env bash
# Lance l'APK de mesure à l'émulateur (CI de S7) : mesures courtes, captures de chaque rendu, résultats du journal.
# L'émulateur n'a pas de vraie carte graphique (SwiftShader) : ses temps d'image ne valent pas ceux d'un téléphone.
# Usage : outils/perf/essai-banc.sh <apk> <dossier de sortie> [durée de chaque mesure en s]
set -uo pipefail
APK=$1; SORTIE=$2; DUREE=${3:-12}
mkdir -p "$SORTIE"
adb install -r "$APK" || exit 1
adb logcat -c
# écran allumé et déverrouillé, sinon l'activité est recréée en cours de mesure
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
adb shell settings put system screen_off_timeout 1800000
sleep 2
adb shell am start -n fr.jeu4x.banc/.Banc --ez auto true --ei duree "$DUREE"
# une capture au milieu de chaque mesure (6 mesures)
sleep $((DUREE / 2 + 4))
for i in 1 2 3 4 5 6; do
  adb exec-out screencap -p > "$SORTIE/capture-$i.png"
  sleep "$DUREE"
done
for _ in $(seq 1 60); do
  adb logcat -d -s JEU4X_BANC:I | grep -q "FIN" && break
  sleep 2
done
adb logcat -d -s JEU4X_BANC_VIE:I | tail -5
adb logcat -d -s JEU4X_BANC:I | sed 's/^.*JEU4X_BANC: //' | grep -v "^---" > "$SORTIE/resultats-emulateur.txt"
cat "$SORTIE/resultats-emulateur.txt"
grep -q "FIN" "$SORTIE/resultats-emulateur.txt"
