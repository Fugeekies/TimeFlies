# Rapport de performance TimeFlies

- Date : 2026-12-04T20:26:27.8556661+01:00
- JVM : OpenJDK 64-Bit Server VM 21.0.8, 8 processeurs, Windows 10
- Durées en millisecondes : médiane, 95e centile et minimum, après 5 exécutions de chauffe.
- Les jeux synthétiques sont inventés (benchmarks seulement) pour voir comment le chargement évolue vers le seuil des 5 000 événements.

## Fichiers réels

1362 événements, 634.4 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 33.243 | 42.438 | 16.013 |
| Requête par jour × 366 (anniversaires) | 0.365 | 0.454 | 0.222 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.611 | 0.943 | 0.289 |
| Recherche dans les titres × 20 (Quel âge ?) | 5.525 | 9.101 | 3.111 |
| Page Aujourd'hui (GetDailyShock) | 0.235 | 0.738 | 0.100 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 15.013 | 17.380 | 11.497 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 4.181 | 7.804 | 1.811 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 4.006 | 7.165 | 2.417 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 2.780 | 4.954 | 2.140 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.522 | 1.746 | 0.386 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.718 | 1.117 | 0.541 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.271 | 0.628 | 0.180 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.730 | 3.502 | 0.428 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.972 | 3.339 | 0.694 |

## Synthétique, 500 événements

487 événements, 81.2 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 3.665 | 5.774 | 2.685 |
| Requête par jour × 366 (anniversaires) | 0.152 | 0.245 | 0.141 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.072 | 0.113 | 0.068 |
| Recherche dans les titres × 20 (Quel âge ?) | 1.725 | 3.030 | 1.437 |
| Page Aujourd'hui (GetDailyShock) | 0.021 | 0.055 | 0.020 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 5.796 | 7.163 | 3.908 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 0.606 | 1.294 | 0.499 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 0.576 | 1.093 | 0.295 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 1.346 | 2.777 | 1.117 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.097 | 0.202 | 0.095 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.314 | 0.530 | 0.280 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.145 | 0.297 | 0.138 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.127 | 0.144 | 0.124 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.431 | 0.654 | 0.410 |

## Synthétique, 1000 événements

973 événements, 159.8 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 5.388 | 8.113 | 4.137 |
| Requête par jour × 366 (anniversaires) | 0.153 | 0.305 | 0.091 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.075 | 0.133 | 0.070 |
| Recherche dans les titres × 20 (Quel âge ?) | 1.954 | 2.800 | 1.618 |
| Page Aujourd'hui (GetDailyShock) | 0.026 | 0.034 | 0.023 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 3.530 | 3.999 | 2.914 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 1.553 | 2.912 | 1.238 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 1.238 | 2.743 | 1.061 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 2.197 | 3.945 | 1.570 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.131 | 0.182 | 0.120 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.434 | 0.684 | 0.338 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.108 | 0.229 | 0.101 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.296 | 0.413 | 0.156 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.517 | 0.749 | 0.493 |

## Synthétique, 5000 événements

4862 événements, 800.4 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 25.545 | 40.137 | 19.466 |
| Requête par jour × 366 (anniversaires) | 0.033 | 0.038 | 0.032 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.057 | 0.069 | 0.054 |
| Recherche dans les titres × 20 (Quel âge ?) | 8.823 | 17.909 | 3.548 |
| Page Aujourd'hui (GetDailyShock) | 0.034 | 0.057 | 0.031 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 12.619 | 13.762 | 9.468 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 3.487 | 5.687 | 3.243 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 4.182 | 6.415 | 3.336 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 9.372 | 11.800 | 7.788 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.750 | 1.919 | 0.538 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.789 | 1.343 | 0.587 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.125 | 0.271 | 0.118 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.745 | 1.887 | 0.602 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.923 | 1.906 | 0.714 |

## Synthétique, 10000 événements

9723 événements, 1601.2 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 44.572 | 54.292 | 39.278 |
| Requête par jour × 366 (anniversaires) | 0.030 | 0.034 | 0.029 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.067 | 0.083 | 0.060 |
| Recherche dans les titres × 20 (Quel âge ?) | 11.074 | 13.596 | 7.903 |
| Page Aujourd'hui (GetDailyShock) | 0.058 | 0.144 | 0.051 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 24.162 | 27.522 | 21.669 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 15.348 | 40.927 | 8.571 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 13.950 | 19.286 | 7.929 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 31.030 | 35.858 | 22.795 |
| Page Quel âge ?, liste par famille (SearchEvents) | 3.063 | 5.987 | 1.501 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 2.999 | 8.041 | 1.037 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.331 | 0.654 | 0.150 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 1.673 | 4.465 | 1.163 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 1.895 | 5.001 | 1.256 |
