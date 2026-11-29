"""Tests de maj.py : python3 -m unittest discover -s outils/tableau-ia -p 'test_*.py'"""
import json
import os
import shutil
import tempfile
import unittest

import maj

RAPPORT = """# Tournoi des IA

Commande : `cargo run --release -p ia -- tournoi --ia hasard-r3,simple-r3 --parties 10 --graine 1 --taille 11`

Règles version 3 ; plateau 11×11, 2 joueurs, limite 80 tours. 10 parties par paire, chaque carte jouée des deux côtés ; 10 parties en tout, 1 forfait(s).

## Classement

| Rang | IA | Elo | Points | Description |
|---|---|---|---|---|
| 1 | simple-r3 | 1500 | 90.0 % | adversaire provisoire |
| 2 | hasard-r3 | 1000 | 10.0 % | au hasard |

## Face à face

|  | simple-r3 | hasard-r3 |
|---|---|---|
| simple-r3 | — | 9-0-1 |
| hasard-r3 | 1-0-9 | — |

## Vitesse (seule partie qui varie d'une machine à l'autre)

10 parties, 925 actions, en 0.01 s sur 4 fils : 1000 parties/s.
"""


class TestMaj(unittest.TestCase):
    def setUp(self):
        self.dossier = tempfile.mkdtemp()
        self.ancien = maj.DOSSIER
        maj.DOSSIER = self.dossier

    def tearDown(self):
        maj.DOSSIER = self.ancien
        shutil.rmtree(self.dossier)

    def test_lire_rapport(self):
        t = maj.lire_rapport(RAPPORT, "2026-12-01-essai.md")
        self.assertEqual(t["format"], "jeu4x-tournoi 1")
        self.assertEqual(t["date"], "2026-12-01")
        self.assertEqual(t["regles"], 3)
        self.assertEqual(t["reglages"], {"joueurs": 2, "taille": 11, "limite_tours": 80})
        self.assertEqual((t["parties"], t["parties_par_paire"], t["forfaits"]), (10, 10, 1))
        self.assertEqual([(i["nom"], i["elo"], i["points"]) for i in t["ia"]],
                         [("simple-r3", 1500, 0.9), ("hasard-r3", 1000, 0.1)])
        self.assertIn({"a": "simple-r3", "b": "hasard-r3", "victoires": 9, "egalites": 0, "defaites": 1}, t["face_a_face"])
        self.assertEqual(len(t["face_a_face"]), 2)
        self.assertEqual(t["actions_par_partie"], 92.5)
        self.assertEqual(maj.verifier(t), [])

    def test_rapport_sans_classement(self):
        with self.assertRaises(maj.ErreurRapport):
            maj.lire_rapport("Règles version 3 ; plateau 11×11.\n## Classement\n", "x.md")

    def test_verifier_signale_les_manques(self):
        pb = maj.verifier({"format": "autre", "ia": [], "face_a_face": []})
        self.assertTrue(any("format" in p for p in pb))
        self.assertTrue(any("ia" in p for p in pb))

    def _ecrire(self, nom, date):
        with open(os.path.join(self.dossier, nom), "w", encoding="utf-8") as f:
            json.dump({"format": maj.FORMAT, "date": date, "regles": 3, "ia": [{"nom": "a", "elo": 1000}]}, f)

    def test_index_garde_l_ordre_ecrit_et_ajoute_les_nouveaux(self):
        self._ecrire("b.json", "2026-01-02")
        self._ecrire("a.json", "2026-01-01")
        self.assertEqual(maj.faire_index(), ["a.json", "b.json"])
        # Ordre corrigé à la main : conservé.
        with open(os.path.join(self.dossier, "index.json"), "w", encoding="utf-8") as f:
            json.dump({"tournois": ["b.json", "a.json"]}, f)
        with open(os.path.join(self.dossier, "e.json"), "w", encoding="utf-8") as f:
            json.dump({"format": maj.FORMAT_EQUILIBRE, "date": "2026-01-03", "formats": [{}]}, f)
        self._ecrire("c.json", "2025-12-31")
        self.assertEqual(maj.faire_index(), ["b.json", "a.json", "c.json", "e.json"])
        os.remove(os.path.join(self.dossier, "a.json"))
        self.assertEqual(maj.faire_index(), ["b.json", "c.json", "e.json"])


class TestTerrain(unittest.TestCase):
    def test_tournoi_du_terrain(self):
        d = {"format": 1, "type": "tournoi", "regles": 3, "graine": 1, "parties_par_paire": 200, "plateau": 11,
             "ia": [{"nom": "a", "elo": 1500.4, "points_pct": 75.0, "parties": 200, "description": "x", "en_service": True},
                    {"nom": "hasard-r3", "elo": 1000, "points_pct": 25.0, "parties": 200, "description": "", "en_service": False}],
             "face_a_face": [{"a": "a", "b": "hasard-r3", "victoires": 150, "egalites": 0, "defaites": 50}]}
        sorte, nom, t = maj.depuis_terrain(d, "2026-12-01", "docs/ia/resultats/tournoi-r3.json")
        self.assertEqual((sorte, nom), ("tournoi", "2026-12-01-tournoi-r3-r3.json"))
        self.assertEqual(t["ia"][0]["elo"], 1500)
        self.assertEqual(t["ia"][0]["points"], 0.75)
        self.assertEqual(t["parties"], 200)
        self.assertEqual(maj.verifier(t), [])

    def test_equilibre_du_terrain(self):
        d = {"format": 1, "type": "equilibre", "regles": 3, "ia": "a",
             "formats": [{"joueurs": 2, "parties": 200, "tours_moyenne": 30.5,
                          "clans": [{"clan": 0, "jouees": 100, "victoires_pct": 52.0}]}]}
        sorte, nom, e = maj.depuis_terrain(d, "2026-12-01", "duree.json")
        self.assertEqual(sorte, "equilibre")
        self.assertEqual(e["format"], maj.FORMAT_EQUILIBRE)
        self.assertEqual(maj.verifier(e), [])

    def test_tout_ne_reimporte_pas_un_contenu_inchange_et_date_un_contenu_neuf(self):
        import datetime
        dossier = tempfile.mkdtemp()
        sortie = tempfile.mkdtemp()
        ancien, maj.DOSSIER = maj.DOSSIER, sortie
        try:
            tournoi = {"format": 1, "type": "tournoi", "regles": 3, "graine": 1, "parties_par_paire": 2, "plateau": 11,
                       "ia": [{"nom": "a", "elo": 1000, "points_pct": 50, "parties": 2}], "face_a_face": []}
            ecrire = lambda nom, d: json.dump(d, open(os.path.join(dossier, nom), "w", encoding="utf-8"))
            ecrire("t.json", tournoi)
            ecrire("galerie.json", {"format": 1, "type": "galerie"})
            # Import d'un jour passé, même contenu : rien ne change.
            _, _, ancien_t = maj.depuis_terrain(tournoi, "2026-01-05", "t.json")
            json.dump(ancien_t, open(os.path.join(sortie, "2026-01-05-t-r3.json"), "w", encoding="utf-8"))
            self.assertEqual(maj.tout(dossier), (0, 0))
            self.assertEqual(sorted(os.listdir(sortie)), ["2026-01-05-t-r3.json"])
            # S3 réécrit t.json avec une nouvelle IA : nouveau tournoi daté du jour.
            tournoi["ia"].append({"nom": "b", "elo": 1200, "points_pct": 60, "parties": 2})
            ecrire("t.json", tournoi)
            self.assertEqual(maj.tout(dossier), (1, 0))
            jour = datetime.date.today().isoformat()
            self.assertEqual(sorted(os.listdir(sortie)), ["2026-01-05-t-r3.json", f"{jour}-t-r3.json"])
            # Relancé sans changement : rien.
            self.assertEqual(maj.tout(dossier), (0, 0))
            # Même nom, autres règles : une série à part, l'ancienne reste.
            tournoi["regles"] = 4
            ecrire("t.json", tournoi)
            self.assertEqual(maj.tout(dossier), (1, 0))
            self.assertIn(f"{jour}-t-r4.json", os.listdir(sortie))
            self.assertIn(f"{jour}-t-r3.json", os.listdir(sortie))
        finally:
            maj.DOSSIER = ancien
            shutil.rmtree(dossier)
            shutil.rmtree(sortie)

    def test_format_inconnu(self):
        with self.assertRaises(maj.ErreurRapport):
            maj.depuis_terrain({"format": 2, "type": "tournoi"}, "2026-12-01", "x.json")


if __name__ == "__main__":
    unittest.main()
