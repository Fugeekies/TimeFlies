# Graphe du code

Généré depuis le commit `3515295`. **Ne pas modifier : cette branche est réécrite à chaque changement de la branche principale.**

Une flèche va du code qui utilise vers le code utilisé. Son nombre compte les liens entre fichiers.

## Modules

```mermaid
flowchart TD
  n0["benchmarks"]
  n1["build-logic"]
  n2["androidApp"]
  n3["data"]
  n4["desktopApp"]
  n5["domain"]
  n6["ui"]
  n2 -->|8| n3
  n2 -->|24| n5
  n2 -->|15| n6
  n0 -->|2| n3
  n0 -->|14| n5
  n3 -->|82| n5
  n4 -->|10| n3
  n4 -->|40| n5
  n4 -->|18| n6
  n6 -->|166| n5
  classDef test stroke-dasharray: 4 4
  class n0 test
```

En pointillés : modules de tests, et dépendances déclarées sans usage repéré.

## androidApp

```mermaid
flowchart TD
  n0["(racine)"]
  n1["widget"]
  n0 -->|2| n1
  n1 -->|3| n0
```

## data

```mermaid
flowchart TD
  n0["(racine)"]
  n1["debug"]
  n2["events"]
  n3["personal"]
  n4["release"]
  n5["settings"]
  n6["time"]
  n1 -->|2| n2
  n1 -->|1| n6
  n3 -->|1| n0
  n3 -->|1| n2
  n5 -->|1| n0
```

## domain

```mermaid
flowchart TD
  n0["model"]
  n1["port"]
  n2["rules"]
  n3["usecase"]
  n1 -->|12| n0
  n2 -->|11| n0
  n3 -->|23| n0
  n3 -->|20| n1
  n3 -->|11| n2
```

## ui

```mermaid
flowchart TD
  n0["(racine)"]
  n1["components"]
  n2["components/generations"]
  n3["components/photo"]
  n4["screens/debug"]
  n5["screens/equivalences"]
  n6["screens/eventages"]
  n7["screens/onboarding"]
  n8["screens/personal"]
  n9["screens/settings"]
  n10["screens/today"]
  n11["styles/album"]
  n12["styles/ephemeris"]
  n13["styles/polaroid"]
  n14["styles/vhs"]
  n15["text"]
  n16["theme"]
  n0 -->|1| n1
  n0 -->|1| n2
  n0 -->|3| n4
  n0 -->|2| n5
  n0 -->|2| n6
  n0 -->|2| n7
  n0 -->|2| n8
  n0 -->|2| n9
  n0 -->|2| n10
  n0 -->|1| n11
  n0 -->|3| n15
  n0 -->|2| n16
  n1 -->|1| n11
  n1 -->|1| n15
  n1 -->|1| n16
  n2 -->|1| n0
  n2 -->|4| n11
  n2 -->|3| n15
  n2 -->|3| n16
  n4 -->|1| n0
  n4 -->|2| n1
  n4 -->|1| n15
  n4 -->|1| n16
  n5 -->|1| n0
  n5 -->|2| n1
  n5 -->|4| n2
  n5 -->|2| n11
  n5 -->|1| n13
  n5 -->|3| n15
  n5 -->|3| n16
  n6 -->|1| n0
  n6 -->|1| n1
  n6 -->|3| n2
  n6 -->|2| n11
  n6 -->|1| n13
  n6 -->|3| n15
  n6 -->|2| n16
  n7 -->|1| n0
  n7 -->|1| n1
  n7 -->|1| n11
  n7 -->|1| n13
  n7 -->|1| n15
  n7 -->|1| n16
  n8 -->|1| n15
  n9 -->|3| n0
  n9 -->|2| n1
  n9 -->|2| n8
  n9 -->|2| n11
  n9 -->|6| n15
  n10 -->|2| n0
  n10 -->|2| n11
  n10 -->|2| n13
  n10 -->|3| n15
  n10 -->|4| n16
  n11 -->|2| n2
  n11 -->|3| n15
  n11 -->|5| n16
  n12 -->|2| n15
  n13 -->|3| n3
  n13 -->|3| n16
```

Les 60 liens les plus forts sur 75.

## Fichiers les plus utilisés

Les modifier touche le plus de code.

| Fichier | Module | Utilisé par | Dont tests |
| --- | --- | ---: | ---: |
| [`Clock.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/port/Clock.kt) | domain | 41 | 14 |
| [`Family.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/model/Family.kt) | domain | 37 | 11 |
| [`EventType.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/model/EventType.kt) | domain | 42 | 18 |
| [`Theme.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/ui/src/commonMain/kotlin/io/github/fugeekies/timeflies/ui/theme/Theme.kt) | ui | 24 | 2 |
| [`Event.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/model/Event.kt) | domain | 31 | 10 |
| [`Region.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/model/Region.kt) | domain | 35 | 15 |
| [`Settings.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/model/Settings.kt) | domain | 29 | 9 |
| [`DisplayStyle.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/model/DisplayStyle.kt) | domain | 21 | 2 |
| [`Labels.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/ui/src/commonMain/kotlin/io/github/fugeekies/timeflies/ui/text/Labels.kt) | ui | 17 | 1 |
| [`DailyShock.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/model/DailyShock.kt) | domain | 14 | 1 |
| [`AppLanguage.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/model/AppLanguage.kt) | domain | 17 | 5 |
| [`ObserveSettings.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/usecase/ObserveSettings.kt) | domain | 12 | 1 |
| [`AlbumPage.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/ui/src/commonMain/kotlin/io/github/fugeekies/timeflies/ui/styles/album/AlbumPage.kt) | ui | 11 | 0 |
| [`MonthDay.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/model/MonthDay.kt) | domain | 20 | 10 |
| [`SettingsRepository.kt`](https://github.com/Fugeekies/TimeFlies/blob/35152950b24159c7e80b332b339fbf7a08170b7f/src/domain/src/commonMain/kotlin/io/github/fugeekies/timeflies/domain/port/SettingsRepository.kt) | domain | 16 | 6 |

## Pour les outils et les IA

[`code-graph.json`](code-graph.json) donne une ligne par fichier : ce qu'il déclare (`declares`), ce qu'il utilise (`uses`) et ce qui l'utilise (`used_by`). Sans changer de branche :

```sh
git fetch origin code-graph
git show FETCH_HEAD:code-graph.json | grep "NomCherché"
```

## Limites

L'analyse lit le texte sans compiler. Elle ne voit pas les appels par réflexion ou par injection, et un nom déclaré à plusieurs endroits peut être mal rattaché. Vérifier dans le code avant de supprimer quelque chose.
