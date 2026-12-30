# 0004 — Deux variantes Android : APK de GitHub et version du Play Store

- **Date** : 2026-12-30
- **État** : acceptée

## Contexte

TimeFlies doit s'installer depuis le Play Store, et aussi par un APK téléchargé sur GitHub. L'APK cherche ses nouvelles versions sur GitHub (décision du 16/11/2026) ; les [règles de Google](https://support.google.com/googleplay/android-developer/answer/9888379) interdisent à une application du Play Store de se mettre à jour autrement que par lui.

## Décision

Une dimension `store` dans `androidApp`, avec deux variantes :

- `github` (par défaut) : l'APK des releases GitHub, inchangé ;
- `play` : le bundle (AAB) du Play Store, sans recherche de version, sans le lien « Versions » et sans la permission Internet.

Même `applicationId`, même numéro de version et même clé de signature.

## Conséquences

- La différence tient dans `src/github/` et `src/play/` (`ReleaseChannel.kt`, manifeste) : tout autre code reste commun.
- L'une s'installe par-dessus l'autre en gardant les réglages, à condition de confier la clé actuelle à Google au premier envoi. Ce choix est définitif.
- Les tâches Gradle portent le nom de la variante : `installGithubDebug`, `assembleGithubRelease`, `bundlePlayRelease`.
- Une fonction qui demande Internet n'irait pas dans la version du Play Store sans revoir cette décision et la fiche « Sécurité des données ».

Détails : [`play-store.md`](../play-store.md).
