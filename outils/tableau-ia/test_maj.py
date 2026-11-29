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
        self._ecrire("c.json", "2025-12-31")
        self.assertEqual(maj.faire_index(), ["b.json", "a.json", "c.json"])
        os.remove(os.path.join(self.dossier, "a.json"))
        self.assertEqual(maj.faire_index(), ["b.json", "c.json"])


if __name__ == "__main__":
    unittest.main()
