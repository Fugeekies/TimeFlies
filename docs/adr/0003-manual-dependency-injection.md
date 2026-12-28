# 0003 — Assemblage à la main, sans framework d'injection

- **Date** : 2026-11-14
- **État** : acceptée

## Contexte

Chaque application assemble une dizaine de classes.

## Décision

Un `AppGraph` écrit à la main par plateforme, sans Koin ni Hilt. Les différences entre plateformes passent par les constructeurs, pas par `expect/actual`.

## Conséquences

- Pas de dépendance de plus.
- `data` reçoit une fonction pour lire les fichiers d'événements, ce qui le garde indépendant de Compose.

Détails : [`architecture.md`](../architecture.md), « Couches et modules ».
