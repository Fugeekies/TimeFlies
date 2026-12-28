# Rapport de performance TimeFlies

- Date : 2026-12-15T21:23:59.1536941+01:00
- JVM : OpenJDK 64-Bit Server VM 21.0.8, 8 processeurs, Windows 10
- Durées en millisecondes : médiane, 95e centile et minimum, après 5 exécutions de chauffe.
- Les jeux synthétiques sont inventés (benchmarks seulement) pour voir comment le chargement évolue vers le seuil des 5 000 événements.

## Fichiers réels

1393 événements, 645.4 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 33.593 | 49.640 | 15.425 |
| Requête par jour × 366 (anniversaires) | 0.447 | 0.808 | 0.320 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.745 | 2.344 | 0.380 |
| Recherche dans les titres × 20 (Quel âge ?) | 5.593 | 12.311 | 3.096 |
| Page Aujourd'hui (GetDailyShock) | 0.311 | 0.469 | 0.207 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 16.700 | 26.153 | 9.873 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 4.801 | 10.625 | 2.107 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 4.239 | 6.945 | 1.339 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 2.977 | 4.804 | 2.404 |
| Page Quel âge ?, liste par famille (SearchEvents) | 1.531 | 2.253 | 0.776 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 1.094 | 1.745 | 0.684 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.434 | 0.891 | 0.206 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 1.739 | 3.785 | 0.818 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 1.382 | 2.385 | 0.725 |

## Synthétique, 500 événements

488 événements, 81.4 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 6.508 | 8.060 | 3.845 |
| Requête par jour × 366 (anniversaires) | 0.248 | 0.273 | 0.215 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.120 | 0.235 | 0.104 |
| Recherche dans les titres × 20 (Quel âge ?) | 2.007 | 3.941 | 1.467 |
| Page Aujourd'hui (GetDailyShock) | 0.052 | 0.086 | 0.041 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 6.712 | 8.364 | 4.481 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 0.924 | 1.536 | 0.444 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 0.639 | 1.198 | 0.458 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 1.158 | 2.158 | 0.595 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.116 | 0.226 | 0.099 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.298 | 0.379 | 0.286 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.149 | 0.249 | 0.140 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.139 | 0.185 | 0.133 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.546 | 0.932 | 0.427 |

## Synthétique, 1000 événements

975 événements, 160.1 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 4.805 | 8.254 | 3.883 |
| Requête par jour × 366 (anniversaires) | 0.169 | 0.183 | 0.098 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.122 | 0.224 | 0.071 |
| Recherche dans les titres × 20 (Quel âge ?) | 2.113 | 4.074 | 1.623 |
| Page Aujourd'hui (GetDailyShock) | 0.017 | 0.038 | 0.015 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 5.514 | 5.605 | 3.141 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 1.444 | 2.037 | 0.816 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 2.045 | 3.225 | 1.108 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 2.607 | 6.768 | 2.204 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.319 | 1.235 | 0.184 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.446 | 2.123 | 0.351 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.324 | 0.676 | 0.145 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.214 | 0.975 | 0.183 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.492 | 0.968 | 0.432 |

## Synthétique, 5000 événements

4872 événements, 800.7 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 36.707 | 49.517 | 19.649 |
| Requête par jour × 366 (anniversaires) | 0.048 | 0.066 | 0.029 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.053 | 0.079 | 0.050 |
| Recherche dans les titres × 20 (Quel âge ?) | 7.882 | 10.810 | 3.605 |
| Page Aujourd'hui (GetDailyShock) | 0.068 | 0.089 | 0.032 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 46.470 | 69.408 | 13.436 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 4.172 | 15.804 | 3.615 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 4.356 | 6.496 | 3.663 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 9.706 | 14.403 | 8.522 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.680 | 0.929 | 0.601 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.686 | 1.348 | 0.579 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.129 | 0.246 | 0.119 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 1.501 | 2.796 | 0.783 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.991 | 3.037 | 0.717 |

## Synthétique, 10000 événements

9744 événements, 1601.5 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 50.429 | 68.034 | 38.291 |
| Requête par jour × 366 (anniversaires) | 0.030 | 0.034 | 0.029 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.064 | 0.072 | 0.062 |
| Recherche dans les titres × 20 (Quel âge ?) | 18.014 | 21.061 | 13.778 |
| Page Aujourd'hui (GetDailyShock) | 0.061 | 0.080 | 0.058 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 23.951 | 30.273 | 21.148 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 10.595 | 14.736 | 7.959 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 9.496 | 14.689 | 8.237 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 22.398 | 32.594 | 18.451 |
| Page Quel âge ?, liste par famille (SearchEvents) | 2.934 | 5.375 | 1.834 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 3.301 | 6.793 | 1.175 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.289 | 0.487 | 0.243 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 2.152 | 3.445 | 1.890 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 2.815 | 5.528 | 1.717 |
