# Icône TimeFlies : le sablier ailé

Choisie le 15/11/2026, redessinée le 27/12/2026 (« le relief », `docs/design/design-system.md`, § 6). `timeflies-icon.svg` est la **seule source** : les autres fichiers en sont tirés.

| Fichier | Usage |
|---|---|
| `timeflies-icon.svg` | Dessin maître, grille 108 × 108, fond en carré arrondi. Copié dans `site/favicon.svg`. |
| `timeflies.ico` | Windows : installeur (`packaging/windows/installer.iss`), raccourcis, exécutable (`windows.iconFile` dans `src/desktopApp/build.gradle.kts`). 9 tailles, de 16 à 256 px, en PNG compressé. Copié dans `site/favicon.ico`. |
| `timeflies-256.png` | Fenêtre, barre des tâches et zone de notification de l'app PC, copiée dans les ressources au build. |
| `timeflies-512.png` | README, documentation. Copié dans `site/assets/logo.png`, qui sert aussi à l'image d'aperçu. |

Toutes les tailles gardent les ombres, même 16, 20 et 24 px : à plat, le sablier se confond avec les ailes.

L'icône Android est dans `src/androidApp/src/main/res/drawable/` :

- `ic_launcher_background.xml` : le dégradé du fond, sur les 72 dp que le lanceur affiche ;
- `ic_launcher_foreground.xml` : les tracés du SVG maître, à l'échelle 0,57 pour que les pointes des ailes tiennent dans la zone sûre (un cercle de 66 dp) ;
- `ic_launcher_monochrome.xml` : version à plat d'une seule couleur, le verre en contour et les ailes écartées du verre.

## Régénérer les fichiers après une modification du SVG

1. Rendre le SVG en 1024 × 1024 sur fond transparent, par exemple avec Edge sans interface :
   ```bash
   msedge --headless=new --default-background-color=00000000 --hide-scrollbars --window-size=1024,1024 --screenshot=icon-1024.png page.html
   ```
   où `page.html` affiche `timeflies-icon.svg` en 1024 px, sans marge.
2. Réduire ce PNG aux tailles du tableau (rééchantillonnage bicubique) et assembler le `.ico` avec des entrées PNG : n'importe quel outil d'icônes convient (le 27/12/2026, un script PowerShell avec `System.Drawing`).
3. Reporter tout changement de tracé ou de couleur dans les vecteurs Android.
4. Refaire les copies du site (tableau ci-dessus), puis `site/social-preview.png` (`docs/development.md`, « Page de présentation »).
