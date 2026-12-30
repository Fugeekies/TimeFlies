# AGENTS.md — TimeFlies

Application **Android et Windows** qui donne des « coups de vieux », inspirée de l'épisode *Bloqués #108 - On est les vieux des jeunes*. Kotlin et Compose Multiplatform : un seul code partagé, avec des parties propres à chaque plateforme (widget Android, icône de barre des tâches et notification Windows). La documentation est en **français**, le code et les commentaires en **anglais**. L'interface est en français d'abord, traduite en anglais, allemand, italien et espagnol (jalon 17, décision du 17/11/2026) : toute PR qui ajoute ou change un texte de l'interface le met dans les cinq `strings.xml` (`TranslationTest` le vérifie).

**Architecture (décision du 14/11/2026)** : Clean Architecture. `domain` (entités, ports, cas d'usage, règles en fonctions pures) ne dépend de rien d'autre que `kotlinx-datetime` et `kotlinx-coroutines-core` (pour `Flow`, décision du 15/11/2026) ; `data` implémente les ports (JSON, DataStore, horloge) ; `ui`, le widget Android et l'icône Windows n'appellent que des cas d'usage ; `androidApp` et `desktopApp` assemblent le tout (`AppGraph`, sans framework d'injection). La date du jour est toujours injectée (`Clock`). Événements en fichiers JSON chargés en mémoire, réévaluation à 5 000 événements.

Ce fichier est la **source unique** des instructions pour les agents IA : GitHub Copilot le lit directement, Claude Code via l'import `@AGENTS.md` de `CLAUDE.md`.

## Documentation

| Document | Contenu |
|---|---|
| `docs/architecture.md` | Clean Architecture (`domain`, `data`, `ui`, `androidApp`, `desktopApp`), stack, base d'événements, réglages, langues, distribution. |
| `docs/adr/` | Décisions d'architecture, une par fichier numéroté. On ne réécrit pas une décision : une nouvelle la remplace. |
| `docs/development.md` | Outils, commandes, débogage (version PC, tests, Android, panneau de débogage, logs). |
| `docs/domain/events-data.md` | Format de la base d'événements, natures, types, règles d'appariement et du coup de vieux du jour. |
| `docs/design/design-system.md` | Identité visuelle, palette, polices, navigation, langues, accessibilité. |
| `docs/design/screens/` | Une spécification et une maquette ASCII par écran : `onboarding`, `today`, `event-ages` (« Quel âge ? »), `equivalences`, `settings`, `android-widget`, `windows-tray`. |
| `docs/design/mockups/` | Maquettes visuelles (HTML et PNG) des écrans Android et Windows. En cas d'écart, les specs de `docs/design/screens/` font foi. |
| `site/` | Page de présentation publiée sur GitHub Pages (`fugeekies.github.io/TimeFlies`) par `.github/workflows/pages.yml`, en anglais : seul ce dossier est publié. Captures des vrais écrans (`./gradlew :desktopApp:siteScreenshots`), image d'aperçu `social-preview.png` (1280×640), `sitemap.xml`. |
| `docs/roadmap.md` | Jalons à faire et terminés. |
| `docs/play-store.md` | Publication sur le Play Store : variante `play`, fiche, formulaires, étapes. |
| `docs/guide/<langue>/` | Guide d'utilisation en cinq langues (`en`, `fr`, `de`, `it`, `es`), une page courte par sujet, comme LMU-DeltaRacing (décision du 17/11/2026). |

Les points marqués **À valider** et les « Questions ouvertes » de ces documents ne sont pas tranchés : poser la question avant de coder un comportement qui en dépend. Une décision prise est datée dans le document (« décision du JJ/MM/AAAA »).

## Fonctionnalités prévues

- **Aujourd'hui** (écran d'ouverture) : le coup de vieux du jour, c'est-à-dire les anniversaires d'événements du jour, chiffres ronds en premier (10, 15, 20, 25 ans…), avec l'âge qu'avait l'utilisateur. À défaut, l'anniversaire le plus proche des jours suivants.
- **Quel âge ?** (deuxième écran, décision du 17/11/2026) : un événement choisi et l'âge de chaque personne à sa date, côte à côte, négatif avant une naissance (« −14 ans »), décision du 15/11/2026 qui remplace « Mon équivalent ». Ton âge seul par défaut, et jusqu'à 3 âges à ajouter, chacun avec sa couleur, partagés avec Équivalences et oubliés à la fermeture (décision du 17/11/2026).
- **Équivalences** : à partir de l'âge de l'utilisateur et de chaque âge ajouté, plus jeune ou plus âgé (15 ans au départ, décision du 15/11/2026), les événements de **même type** décalés de l'écart d'âge (Friends ↔ Happy Days), une carte par événement de l'utilisateur avec l'équivalent de chaque âge côte à côte (décision du 17/11/2026). Pas de phrase générée : les événements, leurs dates et l'âge de chacun.
- **Réglages** : mois et année de naissance de l'utilisateur (jamais le jour, décision du 13/11/2026) et région, gardés sur l'appareil. Les autres âges ne se règlent ni dans Réglages ni au premier lancement, et ne sont pas enregistrés (décisions du 15/11/2026 et du 17/11/2026). À l'écran, aucune personne n'a de nom : un pictogramme de personne de couleur devant chaque âge (décision du 15/11/2026). Styles d'affichage au choix dans Réglages › Affichage : **Polaroïd** par défaut (âges écrits à la main, seul style de la V1, décision du 13/11/2026), **VHS**, toujours sombre (jalon 14, décision du 17/11/2026), **Éphéméride** (jalon 15), et **Album** (jalon 20, décision du 27/12/2026) ; maquettes dans `docs/design/mockups/`.
- **Événements personnels** (décision du 19/11/2026) : Réglages › Mes événements, un titre et une date au jour près, gardés sur l'appareil (`personal-events.json`). Leurs anniversaires arrivent sur Aujourd'hui, le widget et la notification, ils ouvrent « Quel âge ? » hors du filtre Thèmes, jamais dans Équivalences. Export et import d'un fichier JSON par le sélecteur de fichiers du système pour changer d'appareil (`docs/architecture.md`, « Événements personnels »).
- **Widget Android** (mis à jour chaque jour) ; sur Windows, **icône de barre des tâches** et **notification** le matin.

## Données

- Base d'événements intégrée à l'application, sans compte. Aucune donnée personnelle ne quitte l'appareil. Seule connexion : la recherche d'une nouvelle version sur GitHub, une fois par jour au plus, désactivable (décision du 16/11/2026).
- Chaque événement a une date **au jour près** et un **type** précis (sitcom culte, star du foot, mort d'une star de la musique, console…), qui sert à apparier les équivalences.
- Les événements sont rangés à part du code, dans `assets/events/<famille>/<type>/<origine>[/<sous-catégorie>].json` (décision du 16/11/2026, `docs/domain/events-data.md`) : un fichier par groupe, qui sert aussi au filtre de Réglages. Le type vient du dossier.
- Une date doit être vérifiée avant d'être ajoutée : ne jamais inventer une date ou un événement.
- **Chaque type a son dessin au trait** pour les photos (`ui/components/photo/TypeDrawings.kt`, décision du 17/11/2026 ; en trait plein sur un décor par famille, `Scenery.kt`, décision du 27/12/2026) : ajouter un type, c'est aussi lui dessiner un motif simple, sans logo ni œuvre réelle. Le `when` sur `EventType` n'a pas de cas par défaut : un type sans dessin ne compile pas.

## Distribution

- La **CI** (`.github/workflows/ci.yml`) lance les tests, la compilation des deux applications et les benchmarks sur chaque PR prête et sur `main` (décision du 14/11/2026). Les **releases** viennent **à la fin** (jalon 13) : le workflow « Release » (`.github/workflows/release.yml`), lancé à la main, compile l'**APK** Android signée et l'**installeur Windows** Inno Setup (`TimeFlies-X.Y.Z-Setup.exe`, sans WiX, comme LMU-DeltaRacing, décision du 16/11/2026) et les publie dans les Releases.
- **Deux variantes Android** (décision du 30/12/2026, ADR 0004) : `github`, l'APK des releases, et `play`, la version du Play Store, sans recherche de version ni permission Internet (`docs/play-store.md`).
- L'APK est signée avec une clé stable, gardée dans les secrets du dépôt, jamais dans le code.

## Graphe du code

La branche [`code-graph`](https://github.com/Fugeekies/TimeFlies/tree/code-graph), générée à chaque changement de `main`, donne les diagrammes des modules (`README.md`) et, pour chaque fichier, ce qu'il déclare (`declares`), utilise (`uses`) et ce qui l'utilise (`used_by`). Avant de modifier du code partagé, chercher ce qui en dépend : `git fetch origin code-graph`, puis `git show FETCH_HEAD:code-graph.json | grep "NomCherché"`. L'analyse est textuelle et date du dernier `main` : vérifier dans le code. Ne jamais modifier cette branche à la main.

## Règles Git & PR

- **Jamais de commit direct sur `main`** : branche dédiée (`feature/…`, `fix/…`), puis PR.
- **Commits et titres de PR selon [Conventional Commits](https://www.conventionalcommits.org/fr/v1.0.0/)** : type en anglais, description en français (`fix: corrige la date`). Hooks à activer après chaque clone : `git config core.hooksPath .githooks` (`docs/development.md`, « Hooks Git »).
- **PR créées en brouillon** (`gh pr create --draft`) : la CI ignore les brouillons. Les passer en « Ready for review » (`gh pr ready`) quand elles sont terminées, ce qui lance la CI, et attendre qu'elle soit verte avant d'annoncer la PR prête.
- Les benchmarks tournent dans la CI de chaque PR prête, rapport dans le résumé du run : rien à committer. Seule une PR qui **vise les performances** committe un rapport, `docs/benchmarks/AAAA-MM-JJ-sujet.md`, avec l'avant et l'après mesurés à la suite sur la même machine (décision du 28/12/2026, `docs/development.md`).
- Toute PR touchant le code, la configuration ou les fonctionnalités met à jour `CHANGELOG.md` sous `## [Unreleased]`, catégories Keep a Changelog : `Added`, `Changed`, `Fixed`, `Performance`, `Security`. Entrées en français, concises.
- **Guide d'utilisation multilingue** (décision du 17/11/2026, comme LMU-DeltaRacing) : `README.md` est une courte page d'accueil avec une section par langue ; le guide est dans `docs/guide/<langue>/` (`en`, `fr`, `de`, `it`, `es`), une page courte par sujet, avec les mêmes noms de fichiers dans chaque langue. Toute PR qui change ce que voit l'utilisateur met à jour la page concernée **dans les cinq langues** (le français sert de référence). Chaque page commence par le sélecteur de langue vers la même page ; chaque guide cite les libellés de l'écran traduits dans sa langue (l'interface sera traduite). `UserGuideTest` (module `ui`) vérifie les pages, le sélecteur et les liens. Les autres documents de `docs/` restent en français.

## Méthode de travail

**Zéro invention.** En cas d'ambiguïté sur une règle, un comportement ou un choix d'architecture, s'arrêter et poser la question avant de coder.
