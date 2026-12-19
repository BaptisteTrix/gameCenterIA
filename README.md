# Game Center IA

Lanceur Android qui regroupe cinq jeux derrière des affiches verticales :
PokerTraining, Le Complice, Nuit de Loups, Undercover et Time's Up, deux par ligne.

Toucher un jeu installé le lance. Sinon son APK est téléchargé depuis GitHub puis installé
(Android demande d'autoriser Game Center IA à installer des applis la première fois).

## Télécharger

[GameCenterIA.apk](https://github.com/BaptisteTrix/gameCenterIA/releases/download/latest/GameCenterIA.apk),
recompilé à chaque envoi sur `main`.

## Mises à jour

Le bouton « Actualiser » compare l'appli et les jeux à ce que GitHub a publié (`versions.txt`),
puis télécharge ce qui a changé ; il ne reste qu'à confirmer l'installation. Nuit de Loups a sa propre
recherche de mise à jour.

## Changer une image

Déposer `app/src/main/assets/images/<id>.jpg` (ou `.png`), avec `<id>` parmi `pokertraining`,
`lecomplice`, `nuitdeloups`, `undercover`, `timesup`. Format conseillé : portrait 2:3.

## Mettre à jour un jeu

Remplacer son APK dans `jeux/` puis pousser. Nuit de Loups vient directement de son propre dépôt.
Pour ajouter un jeu : `Games.kt` et le bloc `<queries>` du manifeste.

## Signature

Pour que les mises à jour du lanceur s'installent par-dessus l'ancienne version, ajouter au dépôt le
secret `KEYSTORE_BASE64` (clé avec alias et mot de passe `gamecenteria`, gardée hors du dépôt).
Sans lui, chaque compilation GitHub signe avec une clé différente.
