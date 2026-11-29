# Copie automatique du carnet sur Google Drive : ce que l'utilisateur aura à faire

> Session 4, 2026-11-29. D-25 retient la copie automatique des parties de l'utilisateur sur son
> Google Drive. Elle attend l'utilisateur, car elle demande un projet Google à son nom. Rien n'est
> codé ni créé. Brique prévue : `google-drive-appdata` de la Library, variante « dossier visible »
> en `drive.file`, pour que l'ordinateur relise les parties.

## À faire une fois, dans la console Google Cloud (environ 15 minutes)

1. Créer un projet (par exemple « Jeu4X »), puis activer l'**API Google Drive**.
2. Écran de consentement OAuth : type « Externe », nom de l'application, adresse de contact ;
   portée `drive.file` seulement (portée non sensible : pas de vérification par Google). Le
   **publier** : en mode « test », l'accord expire au bout de 7 jours.
3. Créer un **identifiant OAuth de type Android** : nom du paquet de l'application (S1 le donne)
   et **empreinte SHA-1 de la clé de publication** (S1 la donne, depuis la CI ; la clé elle-même
   ne quitte jamais les secrets).
4. Transmettre à la session maître : « fait », et le nom du projet. **Aucun secret à
   transmettre** : Google reconnaît l'application par son paquet et son empreinte.

## Deux garde-fous propres à ce dépôt public

- **Ne déclarer que l'empreinte de la clé de publication**, jamais celle de la clé d'essai
  versionnée dans le dépôt (`app/essai/`) : n'importe qui pourrait signer un APK avec elle et
  être pris pour le jeu (fiche Library, avertissement « dépôt public »).
- Les essais de la copie sur Drive se font donc avec un APK signé de la clé de publication.

## Ce qui sera codé ensuite (S4 et S1)

- Dans Réglages : « Copier mes parties sur Google Drive » (désactivé par défaut), choix du compte
  la première fois.
- Après chaque partie, ou une fois par jour : l'export `.jeu4x` du carnet (format
  `format-carnet.md`) déposé dans un dossier « Jeu4X » du Drive, en remplaçant le précédent.
- Ce que la brique n'a jamais vérifié en vrai (fiche Library) : l'envoi périodique en arrière-plan.
  À essayer sur le téléphone de l'utilisateur.
