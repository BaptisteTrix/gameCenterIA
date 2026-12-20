# Game Center IA : reprise de la maintenance

Appli Android unique regroupant sept jeux. Lis aussi `README.md`.

## Parler avec l'utilisateur

- En français, tutoiement. Il lit souvent depuis son téléphone : réponses courtes.
- Poser les questions qui changent la conception avant de coder.
- Pour un nouveau style : proposer plusieurs maquettes en image, attendre son choix, puis appliquer.
  Il n'aime pas les maquettes dessinées en CSS ; il préfère des images générées par Gemini.
  Sur le cloud, Gemini n'est pas accessible : écris-lui le prompt, il te joindra l'image.
- Après chaque changement : pousser et vérifier que la compilation GitHub réussit.

## Publier

- Un envoi sur `main` lance `.github/workflows/build.yml` : tests, APK, publication dans la release
  `latest`. Le bouton « Actualiser » de l'appli installe cette version.
- **Un travail resté sur une autre branche n'arrive pas sur son téléphone** : propose-lui de le
  fusionner dans `main`.
- Compiler et tester : `bash gradlew testDebugUnitTest assembleDebug` (JDK 17, SDK Android 35).
  Sans SDK dans l'environnement cloud, pousse et lis le résultat de la compilation GitHub.
- Sans émulateur, dis clairement que le rendu à l'écran n'a pas été vérifié.

## Signature (ne pas casser)

La clé est dans le secret GitHub `KEYSTORE_BASE64`, jamais dans le dépôt. Ne la remplace pas :
avec une autre clé, les mises à jour ne s'installent plus sans désinstaller l'appli.

## Où est quoi

| Dossier | Contenu |
|---|---|
| `app/` | Accueil (Compose) : `Games.kt` liste les jeux, `Icons.kt` les trois icônes au choix, `Decor.kt` le décor. Affiches dans `assets/images/` |
| `games/pokertraining/` | Portraits des joueurs : `res/drawable-nodpi/avatar_*.png` (images Gemini découpées). En ligne : WebView du site (`MainActivity.java`, réglages dans son `gradle.properties`). Hors ligne : `offline/` (moteur `Game.kt`, `Bot.kt`, table `TableScreen.kt`, `Animations.kt`, langues `Lang.kt`) |
| `games/complice/`, `games/undercover/` | WebView : `assets/<jeu>/index.html` |
| `games/nuitdeloups/` | « Loups-Garous », Compose, cartes dans `assets/loups_cartes/` |
| `games/timesup/` | Compose, thème « Le cadran » |
| `games/bombe/` | « La Bombe », Compose : moteur `Bomb.kt`, syllabes `Syllables.kt` |
| `games/faussaire/` | « Le Faussaire », Compose : moteur `Forgery.kt`, mots `Words.kt`, dessin au doigt ou sur papier |
| `games/shared/` | Commun à tous : `Reglages` (son, vibrations), `EdgePanel` (panneau ouvert en glissant depuis le bord droit, au milieu) |

## À respecter

- Les jeux s'ouvrent dans l'appli, jamais comme des applis séparées.
- Poker : tout nouveau texte hors ligne passe par `tr("français", "english")`.
- Clavier : le fond ne doit pas bouger quand il s'ouvre (voir `keepBackdrop` dans Undercover et Le Complice).
- Loups-Garous : dessins originaux seulement (dépôt public), pas de bouton d'importation de cartes.
- Messages de commit : ils s'affichent tels quels dans l'écran « Quoi de neuf ? » de l'appli
  (`changelog` dans `app/build.gradle.kts`). En français, compréhensibles par un joueur. Un message
  qui contient « CLAUDE.md » ou « README » n'y apparaît pas.
- Son et vibrations : tout nouveau son ou vibration demande d'abord `Reglages.son()` / `Reglages.vibration()`
  (en page web : `window.Reglages`). Chaque nouvel écran de jeu appelle `EdgePanel.attach(this)`.
- Prénoms communs aux jeux : réglages `joueurs_communs` (clé `names`, un prénom par ligne), lus par
  `Roster` (Loups-Garous, poker) et par le pont JavaScript d'Undercover et du Complice.

## Restes possibles (non demandés)

Rien pour l'instant.
