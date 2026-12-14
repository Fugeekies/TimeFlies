# Rapport de performance TimeFlies

- Date : 2026-12-14T21:44:29.855168+01:00
- JVM : OpenJDK 64-Bit Server VM 21.0.8, 8 processeurs, Windows 10
- Durées en millisecondes : médiane, 95e centile et minimum, après 5 exécutions de chauffe.
- Les jeux synthétiques sont inventés (benchmarks seulement) pour voir comment le chargement évolue vers le seuil des 5 000 événements.

## Fichiers réels

1393 événements, 645.4 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 39.889 | 71.229 | 18.423 |
| Requête par jour × 366 (anniversaires) | 0.727 | 2.639 | 0.253 |
| Requête par type à ±2 ans × 100 (équivalences) | 1.435 | 4.580 | 0.459 |
| Recherche dans les titres × 20 (Quel âge ?) | 10.991 | 15.310 | 4.220 |
| Page Aujourd'hui (GetDailyShock) | 0.320 | 0.630 | 0.210 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 21.783 | 25.752 | 9.836 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 4.309 | 13.088 | 2.471 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 4.985 | 25.456 | 2.722 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 6.423 | 18.388 | 3.699 |
| Page Quel âge ?, liste par famille (SearchEvents) | 1.030 | 4.458 | 0.371 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 1.057 | 1.771 | 0.639 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.502 | 1.075 | 0.230 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 1.069 | 3.193 | 0.452 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 1.891 | 3.611 | 0.915 |

## Synthétique, 500 événements

488 événements, 81.4 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 5.956 | 11.726 | 4.234 |
| Requête par jour × 366 (anniversaires) | 0.288 | 0.310 | 0.250 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.128 | 0.210 | 0.111 |
| Recherche dans les titres × 20 (Quel âge ?) | 1.911 | 3.882 | 1.530 |
| Page Aujourd'hui (GetDailyShock) | 0.047 | 0.094 | 0.036 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 8.041 | 8.973 | 5.270 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 1.302 | 4.280 | 0.747 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 1.150 | 4.718 | 0.679 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 1.990 | 10.448 | 0.737 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.213 | 0.309 | 0.183 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.371 | 0.569 | 0.297 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.328 | 4.801 | 0.173 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.242 | 0.280 | 0.208 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.678 | 1.007 | 0.500 |

## Synthétique, 1000 événements

975 événements, 160.1 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 12.912 | 23.364 | 6.471 |
| Requête par jour × 366 (anniversaires) | 0.181 | 0.201 | 0.163 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.152 | 0.220 | 0.120 |
| Recherche dans les titres × 20 (Quel âge ?) | 2.589 | 5.495 | 2.075 |
| Page Aujourd'hui (GetDailyShock) | 0.027 | 0.058 | 0.024 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 6.769 | 11.996 | 5.420 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 1.188 | 2.466 | 0.728 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 1.099 | 6.607 | 0.568 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 2.419 | 4.512 | 1.609 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.359 | 0.584 | 0.306 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.330 | 0.627 | 0.264 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.238 | 0.910 | 0.194 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.457 | 1.296 | 0.357 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.647 | 3.330 | 0.500 |

## Synthétique, 5000 événements

4872 événements, 800.7 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 50.158 | 69.382 | 38.323 |
| Requête par jour × 366 (anniversaires) | 0.068 | 0.112 | 0.061 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.119 | 0.147 | 0.095 |
| Recherche dans les titres × 20 (Quel âge ?) | 7.787 | 13.453 | 3.900 |
| Page Aujourd'hui (GetDailyShock) | 0.062 | 0.075 | 0.030 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 20.846 | 26.954 | 11.270 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 6.487 | 9.076 | 3.949 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 6.134 | 8.464 | 4.001 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 15.759 | 23.872 | 8.823 |
| Page Quel âge ?, liste par famille (SearchEvents) | 1.806 | 2.774 | 0.816 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.901 | 2.810 | 0.678 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.226 | 0.371 | 0.118 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 1.972 | 3.972 | 1.614 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 2.362 | 4.831 | 0.848 |

## Synthétique, 10000 événements

9744 événements, 1601.5 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 77.516 | 92.630 | 51.608 |
| Requête par jour × 366 (anniversaires) | 0.068 | 0.082 | 0.064 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.180 | 0.250 | 0.122 |
| Recherche dans les titres × 20 (Quel âge ?) | 23.622 | 31.824 | 17.256 |
| Page Aujourd'hui (GetDailyShock) | 0.076 | 0.150 | 0.055 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 31.499 | 39.035 | 24.340 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 14.507 | 21.992 | 8.695 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 12.483 | 21.470 | 8.533 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 19.312 | 25.333 | 17.521 |
| Page Quel âge ?, liste par famille (SearchEvents) | 1.547 | 1.995 | 1.245 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 1.363 | 1.830 | 1.069 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.143 | 0.211 | 0.137 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 1.888 | 5.517 | 1.271 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 5.077 | 7.000 | 2.041 |
