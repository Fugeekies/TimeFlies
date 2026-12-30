# Publier sur le Play Store

Décisions du 30/12/2026 : deux variantes Android ([ADR 0004](adr/0004-two-android-flavors.md)), signées avec la clé actuelle ; contact de la politique de confidentialité par les issues GitHub ; envoi à la main dans la Play Console. Règles de Google lues le 30/12/2026 : les revérifier dans la Play Console, qui fait foi.

## Ce qui est prêt dans le dépôt

| Élément | Où |
|---|---|
| Bundle signé (`.aab`) | artefact `play-store-bundle` du workflow « Release » |
| Textes de la fiche, en cinq langues | `packaging/play/listing/` |
| Icône 512 × 512, sans transparence ni coins arrondis (Google les arrondit) | `packaging/play/icon.png` |
| Image de présentation 1024 × 500 | `packaging/play/feature-graphic.png` |
| Captures de téléphone 1080 × 1920, en cinq langues | `./gradlew :desktopApp:playScreenshots`, dans `src/desktopApp/build/play-store/<langue>/` (hors de Git) |
| Politique de confidentialité | <https://fugeekies.github.io/TimeFlies/privacy.html> (`site/privacy.html`), liée dans Réglages › À propos |

L'application vise Android 16 (API 36), le minimum exigé des nouvelles applications depuis le 31/08/2026.

## Étapes

### 1. Compte développeur
Créer le compte sur [play.google.com/console](https://play.google.com/console) : frais d'inscription, vérification d'identité et adresse e-mail de contact **publique** (en prévoir une dédiée).

### 2. Obtenir le bundle
Fusionner la PR et vérifier que la page de confidentialité est en ligne, puis lancer **Actions › Release** ([`development.md`](development.md), « Releases »). Télécharger l'artefact `play-store-bundle` : il n'est pas joint à la release publique. Chaque envoi à Google demande un numéro de version plus grand que le précédent.

### 3. Créer l'application
Play Console › **Créer une application** : nom de la fiche française, langue par défaut français (France), application (pas un jeu), gratuite. Une application publiée gratuite ne peut plus devenir payante.

### 4. Signature : à faire avant le premier envoi
Dans le choix de la clé de signature, **ne pas laisser Google en créer une** : choisir de fournir une copie de sa propre clé, et suivre l'outil proposé par la Play Console avec `timeflies-release.keystore` (alias `timeflies`). Sans cela, il faudrait désinstaller l'APK de GitHub, et perdre ses réglages, pour passer au Play Store. La clé et ses mots de passe ne se donnent qu'à la Play Console.

### 5. Contenu de l'application
Réponses tirées du code ; relire chaque question, seul le titulaire du compte peut les certifier.

| Formulaire | Réponse |
|---|---|
| Politique de confidentialité | l'adresse ci-dessus |
| Annonces | non |
| Accès à l'application | tout est accessible, sans compte |
| Sécurité des données | aucune donnée collectée ni partagée : la naissance et les événements personnels restent sur l'appareil, ce que Google ne compte pas comme une collecte |
| Identifiant publicitaire | non utilisé |
| Application d'actualités, administration, santé, finance | non |
| Classification du contenu | répondre au questionnaire en signalant que la base cite des morts, des assassinats, des attentats et des guerres, en texte seulement |
| Public cible | **À valider.** Ne pas cocher de tranche de moins de 13 ans : elle ferait entrer l'application dans les règles pour les familles |

### 6. Fiche
Catégorie **Divertissement** (celle de la page de présentation). Copier les textes de chaque langue, puis l'icône, l'image de présentation et les captures (2 à 8 par langue).

Les captures montrent de vrais titres d'œuvres (*Harry Potter*…), sans affiche ni logo. Les textes de la fiche n'en citent aucun : Google refuse les fiches qui laissent croire à un lien avec une marque.

### 7. Tests, puis production
1. **Test interne** : envoyer le bundle, l'installer depuis le Play Store sur un téléphone, par-dessus l'APK de GitHub, et vérifier que les réglages sont gardés, que le widget fonctionne et que Réglages › À propos n'a ni « Versions » ni recherche de versions.
2. **Test fermé** : obligatoire pour un compte personnel créé après le 13/11/2023. Au moins **12 testeurs** inscrits **14 jours d'affilée**.
3. Demander l'accès à la production, puis publier.

## Une fois l'application publiée

- Ajouter le lien du Play Store au `README.md`, à `site/index.html` et au guide (`installation.md`, `faq.md`, `settings.md`) dans les cinq langues : ces pages disent encore que l'application n'y est pas, et la version Play n'a ni bandeau « Nouvelle version » ni réglage de recherche.
- À chaque version : lancer « Release », puis envoyer le bundle dans la Play Console avec ses nouveautés.

## Refaire les images

```bash
msedge --headless=new --hide-scrollbars --window-size=1024,500 --screenshot=packaging/play/feature-graphic.png scripts/play-feature-graphic.html
msedge --headless=new --hide-scrollbars --window-size=512,512 --screenshot=packaging/play/icon.png scripts/play-icon.html
```
