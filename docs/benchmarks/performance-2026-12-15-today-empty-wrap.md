# Rapport de performance TimeFlies

- Date : 2026-12-15T21:47:09.2954007+01:00
- JVM : OpenJDK 64-Bit Server VM 21.0.8, 8 processeurs, Windows 10
- Durées en millisecondes : médiane, 95e centile et minimum, après 5 exécutions de chauffe.
- Les jeux synthétiques sont inventés (benchmarks seulement) pour voir comment le chargement évolue vers le seuil des 5 000 événements.

## Fichiers réels

1393 événements, 645.4 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 36.584 | 50.887 | 22.312 |
| Requête par jour × 366 (anniversaires) | 0.453 | 1.518 | 0.337 |
| Requête par type à ±2 ans × 100 (équivalences) | 1.018 | 4.244 | 0.382 |
| Recherche dans les titres × 20 (Quel âge ?) | 11.445 | 19.674 | 4.430 |
| Page Aujourd'hui (GetDailyShock) | 0.352 | 1.863 | 0.210 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 27.724 | 29.943 | 17.815 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 4.379 | 11.620 | 1.812 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 4.577 | 8.030 | 2.091 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 4.949 | 7.820 | 2.620 |
| Page Quel âge ?, liste par famille (SearchEvents) | 1.316 | 1.848 | 0.583 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.803 | 1.136 | 0.623 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.286 | 0.832 | 0.183 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 1.408 | 1.936 | 0.730 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 1.078 | 1.486 | 0.785 |

## Synthétique, 500 événements

488 événements, 81.4 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 6.064 | 7.730 | 2.618 |
| Requête par jour × 366 (anniversaires) | 0.172 | 0.355 | 0.140 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.072 | 0.098 | 0.069 |
| Recherche dans les titres × 20 (Quel âge ?) | 1.896 | 2.206 | 1.702 |
| Page Aujourd'hui (GetDailyShock) | 0.047 | 0.070 | 0.023 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 6.040 | 10.015 | 4.255 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 0.929 | 1.532 | 0.573 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 0.882 | 1.230 | 0.538 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 1.091 | 1.926 | 0.565 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.113 | 0.225 | 0.104 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.375 | 0.450 | 0.290 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.171 | 0.371 | 0.144 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.155 | 0.360 | 0.140 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.525 | 0.718 | 0.421 |

## Synthétique, 1000 événements

975 événements, 160.1 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 8.203 | 9.925 | 4.555 |
| Requête par jour × 366 (anniversaires) | 0.205 | 0.221 | 0.143 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.175 | 0.198 | 0.115 |
| Recherche dans les titres × 20 (Quel âge ?) | 2.451 | 3.309 | 1.805 |
| Page Aujourd'hui (GetDailyShock) | 0.025 | 0.035 | 0.015 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 3.250 | 3.395 | 3.031 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 0.837 | 1.413 | 0.780 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 0.786 | 1.178 | 0.758 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 1.473 | 2.254 | 1.154 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.181 | 0.312 | 0.169 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.287 | 0.349 | 0.280 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.104 | 0.122 | 0.100 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.206 | 0.243 | 0.200 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.429 | 0.536 | 0.413 |

## Synthétique, 5000 événements

4872 événements, 800.7 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 21.941 | 27.408 | 17.379 |
| Requête par jour × 366 (anniversaires) | 0.030 | 0.036 | 0.029 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.058 | 0.076 | 0.057 |
| Recherche dans les titres × 20 (Quel âge ?) | 3.915 | 4.454 | 3.378 |
| Page Aujourd'hui (GetDailyShock) | 0.033 | 0.044 | 0.032 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 11.665 | 14.304 | 9.137 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 4.227 | 8.238 | 3.276 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 3.675 | 4.878 | 3.117 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 8.146 | 9.986 | 7.571 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.639 | 0.961 | 0.600 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.718 | 0.914 | 0.594 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.120 | 0.242 | 0.116 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.714 | 1.488 | 0.645 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.815 | 1.098 | 0.714 |

## Synthétique, 10000 événements

9744 événements, 1601.5 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 37.507 | 43.924 | 33.829 |
| Requête par jour × 366 (anniversaires) | 0.032 | 0.046 | 0.030 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.072 | 0.100 | 0.067 |
| Recherche dans les titres × 20 (Quel âge ?) | 9.885 | 13.278 | 7.425 |
| Page Aujourd'hui (GetDailyShock) | 0.066 | 0.131 | 0.056 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 19.541 | 23.554 | 18.942 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 7.508 | 8.966 | 6.852 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 7.884 | 9.514 | 7.217 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 17.136 | 24.330 | 16.608 |
| Page Quel âge ?, liste par famille (SearchEvents) | 1.442 | 1.909 | 1.214 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 1.198 | 2.303 | 1.066 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.149 | 0.193 | 0.143 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 1.503 | 1.880 | 1.347 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 1.533 | 2.179 | 1.155 |
