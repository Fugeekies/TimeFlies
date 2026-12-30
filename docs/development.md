# Guide développeur - TimeFlies

> Mis à jour au jalon 1 « Création de la solution » (14/11/2026).

## Outils

- **JDK 21** : les modules demandent une toolchain Java 21 (`jvmToolchain(21)`). Gradle cherche ce JDK aux emplacements habituels ; s'il est installé ailleurs, le déclarer dans le `gradle.properties` **de l'utilisateur** (`%USERPROFILE%\.gradle\gradle.properties`, jamais dans le dépôt), sinon un éditeur qui lance Gradle avec son propre Java (extension Kotlin de VS Code, IDE) échoue avec « Cannot find a Java installation… languageVersion=21 » :

  ```properties
  org.gradle.java.installations.paths=C:/chemin/vers/jdk-21
  ```
- **SDK Android** avec la plateforme **37.1** (`platforms;android-37.1`), exigée par Compose Multiplatform 1.13. Son chemin va dans `local.properties`, à la racine, jamais commité :

  ```properties
  sdk.dir=C\:/chemin/vers/android-sdk
  ```
- Gradle n'est pas à installer : le wrapper (`gradlew`) télécharge la bonne version.
- **Pendant le développement** : tout se compile et se lance en local, en débogage, depuis l'IDE ou Gradle.
- **CI** : chaque PR prête (pas en brouillon) lance les tests, la compilation des deux applications et les benchmarks sur GitHub Actions (`.github/workflows/ci.yml`).
- **Dépendances** : Dependabot vérifie chaque mois les actions GitHub et les paquets Gradle (`.github/dependabot.yml`), et ne propose une nouvelle version qu'après 7 jours, sauf un correctif de sécurité. Les mises à jour mineures et les correctifs des paquets Gradle sont fusionnés automatiquement quand les contrôles obligatoires de `main` sont verts (`.github/workflows/dependabot-merge.yml`, workflow commun de [CI-Tools](https://github.com/Fugeekies/CI-Tools#dependabot-mergeyml), décision du 29/12/2026). Les mises à jour majeures et celles des actions GitHub se fusionnent à la main. Pour mettre une de ces PR à jour avec `main`, commenter `@dependabot rebase`, pas « Update branch ».
- **Publier une version** : workflow « Release » lancé à la main, qui produit l'APK et l'installeur Windows (voir « Releases » plus bas et [`architecture.md`](architecture.md), « Distribution »).
- **Développer et déboguer** : un IDE en local. **Android Studio** (gratuit) est recommandé : il gère Kotlin Multiplatform, l'émulateur, Logcat et la cible PC. IntelliJ IDEA convient aussi.

## Commandes

```bash
./gradlew :desktopApp:run            # lance la version PC
./gradlew :androidApp:assembleGithubDebug  # compile l'APK de débogage (assemblePlayDebug : version du Play Store)
./gradlew :androidApp:installGithubDebug   # installe la version de débogage sur le téléphone ou l'émulateur
./gradlew check                      # tous les tests, dont la validation des fichiers d'événements
./gradlew :data:desktopTest          # tests de la couche data seulement (affiche le rapport de couverture)
./gradlew :benchmarks:benchmark      # benchmarks (environ 1 min, hors de check)
./gradlew :desktopApp:siteScreenshots # captures de la page de présentation dans site/assets/
./gradlew :desktopApp:playScreenshots # captures de la fiche Play Store dans src/desktopApp/build/play-store/
```

Les benchmarks mesurent le chargement de la base et le calcul de chaque page, sur les fichiers réels et sur des jeux synthétiques de 500 à 10 000 événements. Les mesures s'écrivent dans `benchmarks/build/reports/benchmarks/mesures.json`, au format commun de [CI-Tools](https://github.com/Fugeekies/CI-Tools/tree/main/benchmark-report). La CI en fait un rapport, dans le résumé du run et en artefact. Pour l'obtenir sur son PC (Git Bash) :

```bash
curl -fsSL https://raw.githubusercontent.com/Fugeekies/CI-Tools/v2/actions/benchmark-report/report.pl | perl - benchmarks/build/reports/benchmarks/mesures.json > rapport.md
```

Une PR ne committe un rapport que si elle vise les performances : `docs/benchmarks/AAAA-MM-JJ-sujet.md`, avec l'avant et l'après mesurés à la suite sur le même PC (décision du 28/12/2026). Deux exécutions du même code peuvent varier du simple au double : comparer des rapports éloignés ne prouve rien. Les anciens rapports `performance-*.md` restent tels quels.

Le test `RealEventFilesTest` lit les vrais fichiers de `assets/events/` (chemins compris : famille, type, origine) : une entrée invalide le fait échouer, avec la liste des raisons ; la couverture (événements par thème, jours sans anniversaire, types trop pauvres) s'affiche dans la sortie du test.

Au lancement de la version PC, Skiko (le moteur de rendu de Compose) peut afficher « Failed to choose DirectX12 adapter » puis « Fallback to next API » : il bascule simplement vers un autre moteur graphique, sans conséquence.

## Hooks Git

`.githooks/` contient deux hooks copiés depuis [CI-Tools](https://github.com/Fugeekies/CI-Tools#hooks), à modifier là-bas. `pre-commit` arrête un commit qui contient un secret, un conflit de fusion oublié ou un fichier de plus de 5 Mo. `commit-msg` vérifie que le message suit [Conventional Commits](https://www.conventionalcommits.org/fr/v1.0.0/), par exemple `fix: corrige la date`. La CI applique la même norme au titre des PR.

À activer sur chaque PC :

1. Une fois par PC : `winget install -e --id Gitleaks.Gitleaks`
2. Après chaque clone, à la racine du dépôt : `git config core.hooksPath .githooks`

En cas de fausse alerte : `git commit --no-verify`.

## Déboguer

### 1. La boucle rapide : la version PC
- `./gradlew :desktopApp:run`, ou Run/Debug dans l'IDE : application JVM classique, points d'arrêt et pas à pas, sans émulateur.
- Écrans et règles étant partagés, la plupart des bugs se reproduisent et se corrigent sur PC.
- **Compose Hot Reload** (JetBrains, version 1.2.0) pour voir un écran modifié sans relancer, sur la cible PC : `./gradlew :desktopApp:hotRun --auto`, ou le bouton dédié de l'IDE. Il demande le **JetBrains Runtime 21** (un JDK modifié par JetBrains), fourni avec Android Studio et IntelliJ : sans lui, la tâche échoue avec « Failed to find suitable JetBrains Runtime 21 installation ».

#### Avec VS Code
- Extension **Kotlin by JetBrains** (`JetBrains.kotlin-server`, officielle, en alpha) : édition Kotlin à jour et débogueur `intellij_jvm`. Le support complet de Kotlin Multiplatform n'y est pas encore : on lance donc l'app avec Gradle, puis on attache le débogueur. L'ancienne extension `fwcd.kotlin` n'est plus maintenue et ne gère pas Kotlin 2.
- `./gradlew :desktopApp:run --debug-jvm` démarre l'app et attend un débogueur sur le port 5005 (« Listening for transport dt_socket at address: 5005 »).
- `.vscode/` n'est pas commité (chemin du JDK propre à chaque PC). Configuration type :

  ```jsonc
  // .vscode/launch.json
  { "name": "Déboguer TimeFlies PC", "type": "intellij_jvm", "request": "attach",
    "hostName": "localhost", "port": 5005, "timeout": 30000,
    "preLaunchTask": "TimeFlies PC : lancer en attente du débogueur" }
  ```

  avec, dans `.vscode/tasks.json`, une tâche de fond `./gradlew :desktopApp:run --debug-jvm '-Dtimeflies.debug=true'` (`isBackground`, fin détectée sur « Listening for transport ») et `JAVA_HOME` dans `options.env`. L'option `-Dtimeflies.debug=true` active le panneau de débogage : F5 ouvre ainsi l'application avec la destination « Débogage ». Les apostrophes sont nécessaires : VS Code lance les tâches dans PowerShell, qui coupe sinon l'option au point (`Task '.debug=true' not found`).
- Le débogage Android avec points d'arrêt et Compose Hot Reload passent par Android Studio.

### 2. Les règles métier : les tests
- `domain` est en Kotlin pur et la date du jour est injectée (`Clock`) : un bug de calcul (âge, chiffre rond, 29 février, appariement) se reproduit dans un **test unitaire sur une date fixe** et se débogue avec des points d'arrêt dans le test.
- Les tests tournent sur la JVM en quelques secondes.

### 3. Android : téléphone ou émulateur
- Téléphone en USB ou en Wi-Fi, ou émulateur : débogueur, **Logcat**, **App Inspection** d'Android Studio (tâches WorkManager du widget : état et prochaine exécution).
- **Émulateur sans Android Studio** (mis en place le 16/11/2026) : le SDK de compilation (`sdk.dir`) n'est souvent pas modifiable sans droits administrateur ; l'émulateur vit dans un SDK utilisateur à part, `%LOCALAPPDATA%\Android\Sdk`.
  1. Une fois, en administrateur : `Enable-WindowsOptionalFeature -Online -FeatureName HypervisorPlatform -All`, puis redémarrer (accélération WHPX ; `emulator -accel-check` doit répondre « WHPX … is installed and usable »).
  2. Une fois : `sdkmanager --sdk_root=%LOCALAPPDATA%\Android\Sdk "emulator" "platform-tools" "cmdline-tools;latest" "system-images;android-36;google_apis;x86_64"`, puis, avec l'`avdmanager` de ce SDK (`ANDROID_SDK_ROOT` pointé dessus) : `avdmanager create avd --name TimeFlies_Pixel --package "system-images;android-36;google_apis;x86_64" --device pixel_7`.
  3. À chaque fois : `& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd TimeFlies_Pixel`, puis `./gradlew :androidApp:installGithubDebug`.
- La version de débogage a son propre identifiant (suffixe `.debug`) : elle s'installe à côté de la version publiée sans l'écraser.
- Widget : mise à jour forcée depuis le panneau de débogage. La tâche de minuit (`widget-midnight`) se voit dans **App Inspection › Background Task Inspector** d'Android Studio, ou avec `adb shell dumpsys jobscheduler | grep timeflies`.

### 4. Aperçus d'écrans
Prévus, pas encore écrits : des aperçus `@Preview` nourris de données fictives, pour voir chaque écran dans tous ses états sans lancer l'application (vide, sans mois et année de naissance, pas d'anniversaire aujourd'hui, texte agrandi à 200 %). En attendant, le panneau de débogage (fausse date, réglages forcés, thème) donne ces états dans l'application.

### 5. Panneau de débogage
Une destination « Débogage » (icône de clé), présente dès le lancement dans les versions de débogage (Android, détectées par le drapeau `debuggable` de l'APK) ou avec l'option de lancement `-Dtimeflies.debug=true` (Windows : `./gradlew :desktopApp:run '-Dtimeflies.debug=true'`, avec les apostrophes dans PowerShell ; seule la tâche `run` reçoit l'option). Elle apparaît une fois le premier lancement passé.
- **changer la date du jour** (`AdjustableClock` à la place de `SystemClock`) : un jour de plus ou de moins, 29 février 2028, 28 février 2027 (année non bissextile, où les événements du 29 février sont fêtés), prochain jour sans anniversaire, une date saisie (`AAAA-MM-JJ`), retour à l'horloge système. Aujourd'hui et Réglages se recalculent aussitôt ; une fausse date ne change pas toute seule à minuit ;
- forcer les réglages sans les contrôles des écrans : mois et année de naissance (ou les effacer), région (code de pays à deux lettres), **revoir le premier lancement**, remettre les réglages par défaut. L'âge de l'autre génération n'y est pas (décision du 15/11/2026) ;
- **forcer le thème** clair ou sombre, ou revenir au thème du système, pour essayer les deux palettes du Polaroïd sans changer le réglage du système. Pas enregistré : chaque lancement repart sur le thème du système. Sur Android, la barre d'état et le fond de la fenêtre suivent toujours le système ;
- statistiques de la base : nombre d'événements, par thème, jours de l'année sans anniversaire, types trop pauvres, entrées écartées par la validation ;
- Windows : **envoyer tout de suite la notification du jour** (jalon 10), sans marquer le jour.
- Android : **mettre à jour le widget** tout de suite (jalon 11), avec la date du jour du panneau, vraie ou fausse. Changer la fausse date ou les réglages met aussi le widget à jour, comme en vrai.

**Dans une release** (issue #52, décision du 27/12/2026) : **toucher 7 fois la ligne de version** de Réglages › À propos (« TimeFlies v0.1.0 ») affiche « Mode débogage activé jusqu'à la fermeture de l'application. » et ajoute la destination, avec tous ses outils. Rien n'est enregistré : elle disparaît quand l'application se ferme (Windows : Quitter ; Android : fin du processus). La ligne de version ne réagit pas visiblement au toucher et n'est pas signalée aux lecteurs d'écran. L'horloge est donc toujours une `AdjustableClock`, sur la date du système tant que le panneau n'en fixe pas une autre.

### 5 bis. Icône de la barre des tâches et démarrage Windows (jalon 10)
- L'icône et la notification marchent aussi lancées depuis Gradle. En débogage (`-Dtimeflies.debug=true`, donc F5), **fermer la fenêtre quitte l'application** : cachée dans la barre des tâches, elle garderait le port 5005 du débogueur et le lancement suivant échouerait aussitôt. Lancée sans cette option, elle suit le réglage « Garder TimeFlies dans la barre des tâches » : clic gauche sur l'icône pour la rouvrir, clic droit › Quitter pour l'arrêter.
- Si F5 ne lance plus rien, une ancienne instance tient sans doute le port : `Get-NetTCPConnection -LocalPort 5005` donne son numéro de processus, à arrêter avec `Stop-Process -Id <numéro>`.
- **Une seule instance** (décision du 16/11/2026) : un TimeFlies installé et lancé (dans la barre des tâches) empêche le lancement de débogage, qui se contente de ramener sa fenêtre et s'arrête. Quitter TimeFlies (clic droit sur l'icône › Quitter) avant F5. Le verrou est `%APPDATA%TimeFliesinstance.lock`.
- **Lancement au démarrage** : la valeur `TimeFlies` de `HKCU\Software\Microsoft\Windows\CurrentVersion\Run` n'est écrite (ou retirée) que par l'application installée, qui connaît le chemin de son exécutable (`jpackage.app-path`) ; lancée depuis Gradle, elle l'écrit seulement dans les logs. Windows la lance avec l'argument `--background` : fenêtre cachée, icône seule. Vérifier avec `reg query HKCU\Software\Microsoft\Windows\CurrentVersion\Run /v TimeFlies`.
- Notification au lancement (décision du 20/11/2026) : envoyée au démarrage de l'application, une fois par jour ; la date du dernier envoi est dans `settings.json` (`windows.lastNotificationDate`). La supprimer à la main puis relancer TimeFlies fait repartir la notification du jour.

### 6. Logs et plantages
- Kermit : Logcat sur Android ; console et `%APPDATA%\TimeFlies\logs\timeflies-AAAA-MM-JJ.log` sur Windows (un fichier par jour, les 7 derniers jours gardés). Niveau `Debug` en débogage, `Info` sinon.
- **Aucune donnée personnelle** dans les logs (ni mois ni année de naissance) : un fichier de réglages illisible est signalé par le nom de l'erreur seulement, son message pouvant citer le fichier.
- Pas d'outil de rapport de plantage en ligne (aucune donnée n'est envoyée, la seule connexion cherche les nouvelles versions) : une exception non rattrapée est écrite dans les logs (étiquette `Crash`) avant l'arrêt, à joindre à la main à une issue GitHub.
- La console Windows peut afficher les accents de travers (page de code) ; le fichier est en UTF-8.

## Page de présentation

Comme pour LMU-DeltaRacing (19/11/2026), une page en anglais présente l'application sur [fugeekies.github.io/TimeFlies](https://fugeekies.github.io/TimeFlies/), pour que les moteurs de recherche trouvent le projet (la page peut être déclarée dans Google Search Console, github.com non). Elle est dans `site/` ; le workflow « Pages » (`.github/workflows/pages.yml`) ne publie que ce dossier, à chaque modification de `site/` sur `main` ou à la main.

- **Captures** : `./gradlew :desktopApp:siteScreenshots` rend les vrais écrans hors écran (Compose UI Test, source set `screenshots` de `desktopApp`, ni dans l'installeur ni dans la CI) dans `site/assets/` : en anglais, en clair, avec la vraie base d'événements, le 5 décembre 2026 (25 ans de *Harry Potter à l'école des sorciers*) pour une naissance en mai 1991, avec un événement personnel d'exemple (« Our wedding ») sur `my-events.png` seulement, sans lire ni écrire les réglages de `%APPDATA%\TimeFlies`. À relancer après un changement visible des écrans.
- **Image d'aperçu** (`site/social-preview.png`, 1280 × 640, aussi à mettre dans *Settings › Social preview* du dépôt) : `scripts/social-preview.html`, rendue avec Edge sans interface :
  ```bash
  msedge --headless=new --hide-scrollbars --window-size=1280,640 --screenshot=site/social-preview.png scripts/social-preview.html
  ```
- Polices de la page : Caveat et Atkinson Hyperlegible en woff2 (jeu latin), servies par la page elle-même, sans Google Fonts.
- Activation (une fois) : *Settings › Pages › Source : GitHub Actions*.

## Releases

Méthode reprise de LMU-DeltaRacing (décision du 16/11/2026) : pas de WiX, un installeur **Inno Setup**.

### Publier une version
1. Sur GitHub : **Actions › Release › Run workflow**, branche `main`, type de version **Majeur**, **Mineur** ou **Patch** (la première version, sans tag, devient `v0.1.0` en Mineur).
2. Le workflow lance les tests, compile l'APK signée, le bundle du Play Store et l'installeur Windows, puis crée le tag `vX.Y.Z` et la release avec les deux fichiers et les notes tirées des PR fusionnées. Le bundle n'est pas joint à la release : il reste dans l'artefact `play-store-bundle` du run, à envoyer à la main ([`play-store.md`](play-store.md)).
3. Pour essayer sans rien publier : décocher **Publier** ; les deux fichiers restent en artefacts du run (une branche autre que `main` est alors permise).

Avant de publier, passer la section `## [Unreleased]` du `CHANGELOG.md` sous le numéro de la version, dans une PR.

### Construire en local
```bash
./gradlew :androidApp:assembleGithubRelease -Ptimeflies.version=0.1.0     # APK réduite par R8, signée avec la clé de débogage sans les variables de la clé
./gradlew :androidApp:bundlePlayRelease -Ptimeflies.version=0.1.0       # bundle du Play Store (docs/play-store.md)
./gradlew :desktopApp:createDistributable -Ptimeflies.version=0.1.0 # src/desktopApp/build/compose/binaries/main/app/TimeFlies/
iscc /DAppVersion=0.1.0 packaging\windows\installer.iss                       # output\TimeFlies-Setup.exe (Inno Setup 6 installé)
```
Sans `-Ptimeflies.version`, l'application affiche « version de développement » et ne cherche jamais de nouvelle version. Avec une version plus ancienne que la dernière publiée (`-Ptimeflies.version=0.0.9`), le bandeau « Nouvelle version » apparaît sur Aujourd'hui : c'est ainsi qu'il se teste.

L'APK de release passe par **R8** (réduction du code, décision du 16/11/2026 : 11 Mo → 2,7 Mo). Après un changement de bibliothèque, l'installer sur l'émulateur (`adb install -r src/androidApp/build/outputs/apk/github/release/androidApp-github-release.apk`) et parcourir les écrans et le widget : une classe retirée à tort ne se voit qu'à l'exécution. Les règles propres à TimeFlies sont dans `src/androidApp/proguard-rules.pro`.

### Clé de signature Android (une seule fois)
La même clé doit signer toutes les versions : sans elle, Android refuse d'installer une mise à jour par-dessus. Elle n'est jamais dans le dépôt.
1. Générer la clé (validité de 30 ans), hors du dépôt :
   ```bash
   keytool -genkeypair -v -keystore timeflies-release.keystore -alias timeflies -keyalg RSA -keysize 4096 -validity 10950
   ```
2. La ranger avec ses mots de passe dans un gestionnaire de mots de passe ou une sauvegarde hors du PC.
3. La donner aux secrets du dépôt :
   ```bash
   base64 -w0 timeflies-release.keystore | gh secret set ANDROID_KEYSTORE_BASE64
   gh secret set ANDROID_KEYSTORE_PASSWORD
   gh secret set ANDROID_KEY_ALIAS --body timeflies
   gh secret set ANDROID_KEY_PASSWORD
   ```
Sans ces secrets, le job « Android » s'arrête avec un message clair.
