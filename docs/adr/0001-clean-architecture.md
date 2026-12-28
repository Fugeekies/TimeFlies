# 0001 — Clean Architecture en cinq modules

- **Date** : 2026-11-14
- **État** : acceptée

## Contexte

L'application existe sur Android et sur Windows. Les écrans, le widget Android et l'icône Windows doivent toujours montrer le même coup de vieux, et chaque règle doit se tester sur une date fixe, sans interface ni appareil.

## Décision

Cinq modules : `domain`, `data`, `ui`, `androidApp` et `desktopApp`. Toutes les dépendances pointent vers `domain`, qui ne dépend que de `kotlinx-datetime` et, depuis le 15/11/2026, de `kotlinx-coroutines-core` pour le `Flow` des réglages. `ui`, le widget et l'icône Windows n'appellent que des cas d'usage. La date du jour est toujours injectée (`Clock`).

## Conséquences

- Les règles et les données sont écrites une seule fois pour les deux plateformes.
- Une brique technique se remplace sans toucher à `domain` ni à `ui`.
- Certains cas d'usage ne font que relayer un appel : ils sont gardés, pour que `ui` ne touche jamais `data`.

Détails : [`architecture.md`](../architecture.md), « Couches et modules ».
