#!/usr/bin/env python3
"""Mise à jour des données de la page « Progrès de l'IA » (S4, DO-005 à DO-007).

    python3 outils/tableau-ia/maj.py index
        Régénère tournois/index.json : garde l'ordre déjà écrit (ordre des tournois dans
        le temps, corrigeable à la main) et ajoute à la fin les nouveaux fichiers de
        tournois/*.json, triés par date puis par nom.

    python3 outils/tableau-ia/maj.py importer <rapport.md>...
        Convertit des rapports de tournoi écrits par `cargo run -p ia -- tournoi --rapport`
        (session 3) au format JSON `jeu4x-tournoi 1`, les range dans tournois/, puis
        régénère l'index. Sert tant que le terrain d'essai n'écrit pas lui-même le JSON.

    python3 outils/tableau-ia/maj.py importer-json [--date AAAA-MM-JJ] <fichier.json>...
        Convertit les fichiers JSON écrits par le terrain d'essai de S3
        (`tournoi --json`, type « tournoi » ; `duree --json`, type « equilibre »)
        au format de la page, en ajoutant la date (aujourd'hui par défaut), puis
        régénère l'index.

    python3 outils/tableau-ia/maj.py tout [dossier]
        Une seule commande pour remettre la page à jour : importe tous les JSON du
        terrain d'essai trouvés dans le dossier (par défaut docs/ia/resultats/), puis
        vérifie et régénère l'index. Un fichier inchangé depuis le dernier import est
        laissé tel quel ; un contenu nouveau devient un tournoi daté du jour (la
        progression reste visible même si S3 réécrit ses fichiers sous le même nom).

    python3 outils/tableau-ia/maj.py verifier
        Vérifie chaque fichier de tournois/ (format, champs obligatoires).

Format documenté dans outils/tableau-ia/LISEZMOI.md. Bibliothèque standard seulement.
"""
import json
import os
import re
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
DOSSIER = os.path.join(ICI, "tournois")
FORMAT = "jeu4x-tournoi 1"
FORMAT_EQUILIBRE = "jeu4x-equilibre 1"


class ErreurRapport(Exception):
    pass


def _cellules(ligne):
    return [c.strip() for c in ligne.strip().strip("|").split("|")]


def lire_rapport(texte, nom_fichier=""):
    """Rend le dictionnaire JSON d'un rapport Markdown de tournoi."""
    lignes = texte.splitlines()
    t = {"format": FORMAT}

    m = re.search(r"(\d{4}-\d{2}-\d{2})", nom_fichier)
    t["date"] = m.group(1) if m else ""

    m = re.search(r"^Commande : `([^`]*)`", texte, re.M)
    t["commande"] = m.group(1) if m else ""

    m = re.search(r"^Règles version (\d+) ; plateau (\d+)×\d+(.*)$", texte, re.M)
    if not m:
        raise ErreurRapport("ligne « Règles version … ; plateau … » introuvable")
    t["regles"] = int(m.group(1))
    suite = m.group(3)
    joueurs = re.search(r"(\d+) joueurs", suite)
    limite = re.search(r"limite (\d+) tours", suite) or re.search(r"(\d+) tours", suite)
    t["reglages"] = {
        "joueurs": int(joueurs.group(1)) if joueurs else 2,
        "taille": int(m.group(2)),
        "limite_tours": int(limite.group(1)) if limite else None,
    }
    pp = re.search(r"(\d+) parties par paire", suite)
    tot = re.search(r"(\d+) parties en tout", suite)
    forf = re.search(r"(\d+) forfait", suite)
    t["parties_par_paire"] = int(pp.group(1)) if pp else None
    t["parties"] = int(tot.group(1)) if tot else None
    t["forfaits"] = int(forf.group(1)) if forf else 0

    # Classement : | Rang | IA | Elo | Points | Description |
    ia = []
    i = _chercher(lignes, "## Classement")
    for ligne in lignes[i:]:
        if ligne.startswith("## ") and ia:
            break
        c = _cellules(ligne) if ligne.startswith("|") else []
        if len(c) >= 5 and c[0].isdigit():
            ia.append({
                "nom": c[1],
                "description": c[4],
                "elo": int(round(float(c[2]))),
                "points": round(float(c[3].replace("%", "").strip()) / 100, 4),
            })
    if not ia:
        raise ErreurRapport("classement vide")
    t["ia"] = ia

    # Face à face : la ligne d'en-tête donne les colonnes.
    ff = []
    i = _chercher(lignes, "## Face à face")
    colonnes = None
    for ligne in lignes[i:]:
        if ligne.startswith("## ") and colonnes:
            break
        if not ligne.startswith("|"):
            continue
        c = _cellules(ligne)
        if colonnes is None:
            colonnes = c[1:]
            continue
        if set(c[0]) <= set("-: "):
            continue
        for b, v in zip(colonnes, c[1:]):
            m = re.fullmatch(r"(\d+)-(\d+)-(\d+)", v)
            if m:
                ff.append({"a": c[0], "b": b, "victoires": int(m.group(1)),
                           "egalites": int(m.group(2)), "defaites": int(m.group(3))})
    t["face_a_face"] = ff

    m = re.search(r"(\d+) parties, (\d+) actions", texte)
    if m and int(m.group(1)) > 0:
        t["actions_par_partie"] = round(int(m.group(2)) / int(m.group(1)), 1)
    return t


def _chercher(lignes, titre):
    for i, l in enumerate(lignes):
        if l.strip() == titre:
            return i + 1
    raise ErreurRapport(f"section « {titre} » introuvable")


def depuis_terrain(d, date, nom):
    """Fichier JSON du terrain d'essai (S3, format 1) → (dossier, nom, dictionnaire de la page)."""
    if d.get("format") != 1:
        raise ErreurRapport(f"{nom} : format du terrain d'essai attendu 1, reçu {d.get('format')!r}")
    base = os.path.splitext(os.path.basename(nom))[0]
    if d.get("type") == "tournoi":
        ia = [{
            "nom": x["nom"],
            "description": x.get("description", ""),
            "elo": int(round(x["elo"])),
            "points": round(x.get("points_pct", 0) / 100, 4),
            "sorte": "en service" if x.get("en_service") else "candidate",
        } for x in d.get("ia", [])]
        parties = sum(x.get("parties", 0) for x in d.get("ia", [])) // 2 or None
        t = {
            "format": FORMAT, "date": date, "regles": d.get("regles"),
            "commande": f"terrain tournoi --graine {d.get('graine')} --parties {d.get('parties_par_paire')}",
            "reglages": {"joueurs": 2, "taille": d.get("plateau"), "limite_tours": None},
            "parties_par_paire": d.get("parties_par_paire"), "parties": parties, "forfaits": 0,
            "ia": ia, "face_a_face": d.get("face_a_face", []),
        }
        return "tournoi", f"{date}-{base}-r{d.get('regles')}.json", t
    if d.get("type") == "equilibre":
        e = {"format": FORMAT_EQUILIBRE, "date": date, "regles": d.get("regles"), "ia": d.get("ia"),
             "formats": d.get("formats", [])}
        return "equilibre", f"{date}-{base}-r{d.get('regles')}.json", e
    raise ErreurRapport(f"{nom} : type inconnu {d.get('type')!r}")


def verifier(t):
    """Liste des problèmes d'un tournoi (vide si tout va bien)."""
    pb = []
    if t.get("format") == FORMAT_EQUILIBRE:
        if not re.fullmatch(r"\d{4}-\d{2}-\d{2}", str(t.get("date", ""))):
            pb.append("date AAAA-MM-JJ manquante")
        if not isinstance(t.get("formats"), list) or not t["formats"]:
            pb.append("liste « formats » vide")
        return pb
    if t.get("format") != FORMAT:
        pb.append(f"format attendu « {FORMAT} »")
    if not re.fullmatch(r"\d{4}-\d{2}-\d{2}", str(t.get("date", ""))):
        pb.append("date AAAA-MM-JJ manquante")
    if not isinstance(t.get("regles"), int):
        pb.append("version des règles manquante")
    ia = t.get("ia")
    if not isinstance(ia, list) or not ia:
        pb.append("liste « ia » vide")
    else:
        for x in ia:
            if not isinstance(x.get("nom"), str) or not isinstance(x.get("elo"), (int, float)):
                pb.append(f"IA incomplète : {x}")
    noms = {x.get("nom") for x in ia or []}
    for f in t.get("face_a_face", []):
        if f.get("a") not in noms or f.get("b") not in noms:
            pb.append(f"face à face avec une IA inconnue : {f.get('a')} / {f.get('b')}")
    return pb


def charger(nom):
    with open(os.path.join(DOSSIER, nom), encoding="utf-8") as f:
        return json.load(f)


def faire_index():
    """Garde l'ordre de l'index existant (on peut le corriger à la main) et ajoute à la fin
    les nouveaux fichiers, triés par date puis par nom. Rend la liste des tournois."""
    chemin = os.path.join(DOSSIER, "index.json")
    ancien = {}
    if os.path.exists(chemin):
        with open(chemin, encoding="utf-8") as f:
            ancien = json.load(f)
    tous = sorted(n for n in os.listdir(DOSSIER) if n.endswith(".json") and n != "index.json")
    sortes = {"tournois": [], "equilibres": []}
    for n in tous:
        cle = "equilibres" if charger(n).get("format") == FORMAT_EQUILIBRE else "tournois"
        sortes[cle].append(n)
    index = {"format": "jeu4x-tournois-index 1"}
    for cle, noms in sortes.items():
        garde = [n for n in ancien.get(cle, []) if n in noms]
        nouveaux = sorted((n for n in noms if n not in garde), key=lambda n: (charger(n).get("date", ""), n))
        index[cle] = garde + nouveaux
    with open(chemin, "w", encoding="utf-8") as f:
        json.dump(index, f, ensure_ascii=False, indent=1)
        f.write("\n")
    return index["tournois"] + index["equilibres"]


def _sans_date(t):
    return {k: v for k, v in t.items() if k != "date"}


def tout(dossier):
    """Importe tous les JSON du terrain d'essai de `dossier`. Rend (nouveaux, mis à jour).

    S3 réécrit ses fichiers sous le même nom à chaque nouvelle IA : un contenu identique au
    dernier import ne change rien ; un contenu nouveau devient un nouveau tournoi daté du jour
    (ou remplace celui du jour s'il existe déjà), pour garder la progression dans le temps.
    La version des règles fait partie du nom : un tournoi en règles 4 ne remplace jamais un
    tournoi en règles 3 du même jour."""
    import datetime
    aujourdhui = datetime.date.today().isoformat()
    derniers = {}
    for n in sorted(os.listdir(DOSSIER)):
        m = re.fullmatch(r"(\d{4}-\d{2}-\d{2})-(.+)\.json", n)
        if m:
            derniers[m.group(2)] = n  # trié : le plus récent l'emporte
    nouveaux = maj = 0
    for n in sorted(os.listdir(dossier)):
        if not n.endswith(".json"):
            continue
        with open(os.path.join(dossier, n), encoding="utf-8") as f:
            d = json.load(f)
        if d.get("type") not in ("tournoi", "equilibre"):
            continue  # galerie et autres : pas affichés
        _, sortie, t = depuis_terrain(d, aujourdhui, n)
        base = sortie[len(aujourdhui) + 1:-len(".json")]  # nom-rN : une version des règles = une série
        pb = verifier(t)
        if pb:
            raise ErreurRapport(f"{n} : " + " ; ".join(pb))
        precedent = derniers.get(base)
        if precedent and _sans_date(charger(precedent)) == _sans_date(t):
            continue  # déjà importé, rien de neuf
        chemin = os.path.join(DOSSIER, sortie)
        if os.path.exists(chemin):
            maj += 1
        else:
            nouveaux += 1
        with open(chemin, "w", encoding="utf-8") as f:
            json.dump(t, f, ensure_ascii=False, indent=1)
            f.write("\n")
    return nouveaux, maj


def main(args):
    os.makedirs(DOSSIER, exist_ok=True)
    if not args or args[0] not in ("index", "importer", "importer-json", "tout", "verifier"):
        print(__doc__)
        return 2
    if args[0] == "importer":
        for chemin in args[1:]:
            with open(chemin, encoding="utf-8") as f:
                t = lire_rapport(f.read(), os.path.basename(chemin))
            pb = verifier(t)
            if pb:
                print(f"{chemin} : " + " ; ".join(pb), file=sys.stderr)
                return 1
            sortie = os.path.splitext(os.path.basename(chemin))[0] + ".json"
            with open(os.path.join(DOSSIER, sortie), "w", encoding="utf-8") as f:
                json.dump(t, f, ensure_ascii=False, indent=1)
                f.write("\n")
            print(f"{chemin} → tournois/{sortie}")
    if args[0] == "importer-json":
        import datetime
        reste = args[1:]
        date = datetime.date.today().isoformat()
        if len(reste) >= 2 and reste[0] == "--date":
            date, reste = reste[1], reste[2:]
        for chemin in reste:
            with open(chemin, encoding="utf-8") as f:
                _, sortie, t = depuis_terrain(json.load(f), date, chemin)
            pb = verifier(t)
            if pb:
                print(f"{chemin} : " + " ; ".join(pb), file=sys.stderr)
                return 1
            with open(os.path.join(DOSSIER, sortie), "w", encoding="utf-8") as f:
                json.dump(t, f, ensure_ascii=False, indent=1)
                f.write("\n")
            print(f"{chemin} → tournois/{sortie}")
    if args[0] == "tout":
        racine = os.path.dirname(os.path.dirname(ICI))
        source = args[1] if len(args) > 1 else os.path.join(racine, "docs", "ia", "resultats")
        if not os.path.isdir(source):
            print(f"dossier introuvable : {source}", file=sys.stderr)
            return 1
        try:
            n, m = tout(source)
        except ErreurRapport as e:
            print(e, file=sys.stderr)
            return 1
        print(f"{n} nouveau(x) fichier(s), {m} mis à jour")
        args = ["verifier"]
    if args[0] == "verifier":
        echecs = 0
        for n in faire_index():
            pb = verifier(charger(n))
            if pb:
                echecs += 1
                print(f"{n} : " + " ; ".join(pb), file=sys.stderr)
        print(f"{len(faire_index())} fichier(s), {echecs} en erreur")
        return 1 if echecs else 0
    noms = faire_index()
    print(f"index : {len(noms)} fichier(s)")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
