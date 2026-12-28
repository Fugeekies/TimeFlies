# Rapport de performance TimeFlies

- Date : 2026-12-27T20:37:40.9469242+01:00
- JVM : OpenJDK 64-Bit Server VM 21.0.8, 8 processeurs, Windows 11
- Durées en millisecondes : médiane, 95e centile et minimum, après 5 exécutions de chauffe.
- Les jeux synthétiques sont inventés (benchmarks seulement) pour voir comment le chargement évolue vers le seuil des 5 000 événements.

## Fichiers réels

1393 événements, 642.7 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 33.863 | 59.048 | 14.852 |
| Requête par jour × 366 (anniversaires) | 0.496 | 2.014 | 0.210 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.760 | 1.330 | 0.646 |
| Recherche dans les titres × 20 (Quel âge ?) | 6.131 | 13.744 | 4.385 |
| Page Aujourd'hui (GetDailyShock) | 0.332 | 0.642 | 0.188 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 19.923 | 21.505 | 12.674 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 3.821 | 12.668 | 1.666 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 2.076 | 3.763 | 1.443 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 3.637 | 5.915 | 2.219 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.940 | 1.880 | 0.711 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.917 | 1.714 | 0.785 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.456 | 0.980 | 0.192 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 1.431 | 1.920 | 0.530 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 1.322 | 2.154 | 1.043 |

## Synthétique, 500 événements

488 événements, 81.5 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 6.253 | 14.459 | 4.916 |
| Requête par jour × 366 (anniversaires) | 0.323 | 0.576 | 0.247 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.143 | 0.210 | 0.115 |
| Recherche dans les titres × 20 (Quel âge ?) | 2.284 | 2.673 | 1.671 |
| Page Aujourd'hui (GetDailyShock) | 0.025 | 0.063 | 0.023 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 5.088 | 6.917 | 4.739 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 0.702 | 1.445 | 0.558 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 0.650 | 1.447 | 0.517 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 2.009 | 3.123 | 0.840 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.153 | 0.207 | 0.105 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.400 | 0.524 | 0.281 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.230 | 0.461 | 0.160 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.165 | 0.346 | 0.144 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.736 | 0.962 | 0.556 |

## Synthétique, 1000 événements

975 événements, 160.2 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 8.814 | 10.414 | 5.930 |
| Requête par jour × 366 (anniversaires) | 0.160 | 0.189 | 0.143 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.081 | 0.143 | 0.070 |
| Recherche dans les titres × 20 (Quel âge ?) | 2.920 | 3.966 | 2.314 |
| Page Aujourd'hui (GetDailyShock) | 0.029 | 0.054 | 0.017 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 7.648 | 9.624 | 5.434 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 1.665 | 2.867 | 0.904 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 0.806 | 1.338 | 0.749 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 1.853 | 2.796 | 1.588 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.270 | 0.682 | 0.161 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.424 | 0.494 | 0.348 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.108 | 0.224 | 0.101 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.194 | 0.214 | 0.185 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.639 | 0.914 | 0.551 |

## Synthétique, 5000 événements

4875 événements, 800.8 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 27.634 | 41.830 | 19.744 |
| Requête par jour × 366 (anniversaires) | 0.036 | 0.057 | 0.035 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.066 | 0.108 | 0.059 |
| Recherche dans les titres × 20 (Quel âge ?) | 7.124 | 12.386 | 4.583 |
| Page Aujourd'hui (GetDailyShock) | 0.036 | 0.046 | 0.035 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 10.390 | 11.499 | 9.800 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 3.416 | 4.817 | 3.154 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 4.758 | 6.694 | 3.197 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 7.974 | 9.770 | 7.550 |
| Page Quel âge ?, liste par famille (SearchEvents) | 0.614 | 0.712 | 0.579 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 0.681 | 0.793 | 0.578 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.121 | 0.142 | 0.118 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 0.765 | 1.000 | 0.666 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 0.851 | 1.026 | 0.781 |

## Synthétique, 10000 événements

9750 événements, 1601.6 Ko de JSON

| Mesure | Médiane | P95 | Min |
|---|---:|---:|---:|
| Chargement complet (lecture, validation, index) | 36.003 | 37.713 | 34.199 |
| Requête par jour × 366 (anniversaires) | 0.033 | 0.057 | 0.030 |
| Requête par type à ±2 ans × 100 (équivalences) | 0.108 | 0.191 | 0.060 |
| Recherche dans les titres × 20 (Quel âge ?) | 10.468 | 28.954 | 8.616 |
| Page Aujourd'hui (GetDailyShock) | 0.059 | 0.080 | 0.057 |
| Page Aujourd'hui pour chaque jour d'une année × 365 | 21.298 | 23.072 | 20.482 |
| Page Équivalences, un âge plus jeune (GetEquivalences) | 7.608 | 10.180 | 7.014 |
| Page Équivalences, un âge plus âgé (GetEquivalences) | 8.373 | 12.881 | 7.127 |
| Page Équivalences, trois âges côte à côte (GetEquivalences) | 17.809 | 24.052 | 16.135 |
| Page Quel âge ?, liste par famille (SearchEvents) | 1.530 | 2.347 | 1.271 |
| Page Quel âge ?, recherche × 4 (SearchEvents) | 1.172 | 1.839 | 0.969 |
| Page Aujourd'hui, 100 événements personnels (GetDailyShock) | 0.148 | 0.178 | 0.139 |
| Page Quel âge ?, liste par famille, 100 événements personnels | 1.557 | 2.251 | 1.289 |
| Page Quel âge ?, recherche × 4, 100 événements personnels | 1.287 | 4.060 | 1.125 |
