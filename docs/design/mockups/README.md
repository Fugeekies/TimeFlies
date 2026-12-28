# Maquettes

Maquettes visuelles de TimeFlies, dessinées le 13/11/2026 à partir des spécifications de [`screens/`](../screens/). Elles montrent l'apparence visée ; en cas d'écart, ce sont les spécifications qui font foi.

- Chaque écran existe en **page HTML** (à ouvrir dans un navigateur ; les liens entre écrans fonctionnent) et en **image PNG**.
- Les polices viennent de Google Fonts : sans connexion, le navigateur affiche une police de secours. L'application, elle, embarquera ses polices.
- Exemple utilisé partout : naissance en mai 1991, jeune de 15 ans, nous sommes le lundi 2 novembre 2026. Les dates des exemples seront vérifiées lors de la saisie de la base.
- Version modifiable sur le canvas Claude : https://claude.ai/artifact/FA79nXm9tDxCgUj1mQMj6h (privé, à partager depuis son menu Partager).

## Styles d'affichage

| Polaroïd (V1) | Éphéméride (jalon 15) | VHS (jalon 14) |
|---|---|---|
| ![Aujourd'hui, Polaroïd](android/today-polaroid.png) | ![Aujourd'hui, Éphéméride](android/today.png) | ![Aujourd'hui, VHS](android/today-vhs.png) |

Décision du 13/11/2026 : la V1 n'a que le style **Polaroïd**, pour ses âges écrits à la main. Décision du 17/11/2026 : le **VHS** est fait au jalon 14, comme sur sa maquette, avant l'**Éphéméride**, faite au jalon 15.

### Polaroïd : retour au cadre blanc de la maquette (17/11/2026)

Les cadres de la couleur de la décennie, avec leur chiffre écrit à la main (14/11/2026), sont abandonnés : le Polaroïd reprend le cadre blanc cassé de la maquette ci-dessus. La photo garde la couleur de la famille et le dessin au trait du type (détails dans [`design-system.md`](../design-system.md) § 1).

### Polaroïd : le beau tirage (décision du 27/12/2026, jalon 19)

Codé au jalon 19 pour tous les écrans ; les autres n'ont pas de maquette (décisions du 27/12/2026, [`design-system.md`](../design-system.md) § 1). La paire Rosa Parks ↔ élection de Léon XIV n'existe plus depuis le type `public-figure-death`. Journée du samedi 5 décembre 2026, avec de vrais événements de la base.

| Aujourd'hui | Équivalences |
|---|---|
| ![Aujourd'hui, beau tirage](android/today-polaroid-tirage.png) | ![Équivalences, beau tirage](android/equivalences-polaroid-tirage.png) |

Les écrans ci-dessous sont dessinés en Éphéméride. Leur **mise en page** vaut pour la V1 ; en V1, ils prennent les couleurs du Polaroïd et ses âges manuscrits sur le bandeau de gauche des cartes (voir [`design-system.md`](../design-system.md) § 1). Ils ne seront pas redessinés avant le code.

### Album (décision du 27/12/2026, jalon 20)

Style codé au jalon 20. Journée du samedi 5 décembre 2026, avec de vrais événements de la base.

| Aujourd'hui | Quel âge ? | Équivalences | Aujourd'hui, thème clair |
|---|---|---|---|
| ![Aujourd'hui, Album](android/today-album.png) | ![Quel âge ?, Album](android/event-ages-album.png) | ![Équivalences, Album](android/equivalences-album.png) | ![Aujourd'hui, Album clair](android/today-album-light.png) |

## Android (mise en page, dessinée en Éphéméride)

| Premier lancement | Équivalences | Mon équivalent (remplacé par « Quel âge ? », décision du 15/11/2026) | Réglages | Widget |
|---|---|---|---|---|
| ![Premier lancement](android/onboarding.png) | ![Équivalences](android/equivalences.png) | ![Mon équivalent](android/my-equivalent.png) | ![Réglages](android/settings.png) | ![Widget](android/widget.png) |

La maquette Réglages montre le choix des trois styles : depuis le jalon 14, il propose le Polaroïd et le VHS, l'Éphéméride depuis le jalon 15 et l'Album depuis le jalon 20 (voir [`settings.md`](../screens/settings.md)).

## Windows (mise en page, dessinée en Éphéméride)

| Aujourd'hui | Équivalences |
|---|---|
| ![Aujourd'hui sur PC](pc/today.png) | ![Équivalences sur PC](pc/equivalences.png) |

| Réglages | Barre des tâches et notification |
|---|---|
| ![Réglages sur PC](pc/settings.png) | ![Barre des tâches et notification](pc/tray.png) |

## Icône (décision du 27/12/2026, jalon 18)

Le sablier ailé redessiné, « le relief », appliqué ([`design-system.md`](../design-system.md) § 6). Dessin : [`logo-relief.svg`](icon/logo-relief.svg).

![Nouvelle icône : en grand, ronde pour Android, puis de 48 à 16 px](icon/logo-relief.png)
