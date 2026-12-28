# 0002 — Événements en fichiers JSON chargés en mémoire

- **Date** : 2026-11-14
- **État** : acceptée, à réévaluer à 5 000 événements

## Contexte

La base d'événements est livrée avec l'application, en lecture seule, et petite au départ.

## Décision

Des fichiers JSON, lus une fois puis gardés en mémoire avec leurs index, plutôt qu'une base SQL. Depuis le 16/11/2026, un fichier par groupe d'événements au lieu d'un par famille.

## Conséquences

- À 5 000 événements, on mesure et on décide s'il faut passer à une base SQLite précompilée (SQLDelight).
- Seule la classe `JsonEventRepository` serait alors remplacée : `domain` et `ui` ne changeraient pas.

Détails : [`architecture.md`](../architecture.md), « Base d'événements », et [`events-data.md`](../domain/events-data.md).
