# Game Center IA

Une seule appli Android qui contient sept jeux : PokerTraining, Le Complice, Loups-Garous,
Undercover, Time's Up, La Bombe et Le Faussaire. L'accueil les présente en affiches verticales, deux par ligne.

Les jeux sont intégrés : rien d'autre à installer. PokerTraining a un mode hors ligne (bots, téléphone qu'on se passe, vrai paquet de cartes) ; en ligne, il a toujours besoin que son serveur
soit lancé.

## Télécharger

[GameCenterIA.apk](https://github.com/BaptisteTrix/gameCenterIA/releases/download/latest/GameCenterIA.apk),
recompilé à chaque envoi sur `main`.

## Mises à jour

Le bouton « Actualiser » installe la dernière version publiée ici, jeux compris.

## Changer une image

Déposer `app/src/main/assets/images/<id>.jpg` (ou `.png`), avec `<id>` parmi `pokertraining`,
`lecomplice`, `nuitdeloups`, `undercover`, `timesup`, `labombe`, `lefaussaire`. Format conseillé : portrait 2:3.

## Modifier un jeu

Chaque jeu est un module dans `games/`. C'est désormais cette copie qui fait foi : les anciens
dépôts et dossiers ne sont plus lus. Pour ajouter un jeu : un module, puis une ligne dans `Games.kt`.

## Signature

Pour que les mises à jour du lanceur s'installent par-dessus l'ancienne version, ajouter au dépôt le
secret `KEYSTORE_BASE64` (clé avec alias et mot de passe `gamecenteria`, gardée hors du dépôt).
Sans lui, chaque compilation GitHub signe avec une clé différente.
