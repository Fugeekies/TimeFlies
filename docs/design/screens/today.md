## 1. 📅 Aujourd'hui (`TodayScreen`)

> Spécification de conception (13/11/2026), avant le code. Les règles de calcul sont celles de [`events-data.md`](../../domain/events-data.md) ; les points marqués **À valider** ne sont pas tranchés.

### Description
Écran d'ouverture : le **coup de vieux du jour**, présenté comme une **photo Polaroïd** en V1 (décision du 13/11/2026), comme une feuille d'éphéméride dans le jalon suivant ; voir [`mockups/`](../mockups/README.md). Le contenu ci-dessous est le même dans les deux styles ; seuls la forme de la feuille, les couleurs et les polices changent (en Polaroïd : âges, titre et légende écrits à la main). Les wireframes montrent l'Éphéméride. En dessous, les autres anniversaires du jour et ceux des 7 prochains jours.

### Spécifications fonctionnelles

#### Journées internationales
* 141 journées internationales à date fixe (décision du 27/12/2026), **une par jour au plus**, au-dessus de la feuille aux dates correspondantes ; un jour sans journée n'a pas d'encart. Seules les journées proclamées par l'ONU ou ses agences (UNESCO, OMS, FAO, OIT, OMI, OMPI…) sont retenues ; une journée européenne (Conseil de l'Europe, Union européenne) ne prend qu'un jour resté libre. Ni journée à date variable (« troisième jeudi de novembre »), ni journée informelle. Quand plusieurs tombent le même jour, une seule est gardée. Chaque date est lue dans Wikidata (propriété P837) ou dans l'article « Journée internationale » de Wikipédia, avec l'organisme qui la proclame. La Journée internationale des familles passe du 12 au 15 mai.
* Le même libellé est repris dans le widget Android et la notification Windows.

#### Feuille du jour (coup de vieux principal)
* Événement choisi : le premier anniversaire du jour selon l'ordre de `events-data.md` (multiples de 10, puis de 5, puis les autres ; puis `importance` ; puis le plus récent).
* Contenu, de haut en bas :
  * eyebrow : date du jour en toutes lettres, majuscules (« LUNDI 2 NOVEMBRE 2026 ») ;
  * **grand chiffre** : nombre d'années (`15`), suivi de « ans » (« an » pour 1) ; en Polaroïd, écrit à la main en blanc sur l'aplat de la photo ; en Éphéméride, en `primary`, police `Big Shoulders Display` ;
  * « Il y a » n'est pas écrit : le grand chiffre suffit (décision du 13/11/2026) ;
  * **titre** de l'événement (« Intouchables ») ;
  * **nature et date** : « Sortie au cinéma · 2 novembre 2011 » (libellé du `kind`, voir `events-data.md`) ;
  * **âge de l'utilisateur** : « Tu avais 20 ans. » ; si l'événement est antérieur à sa naissance, un âge négatif comme sur « Quel âge ? » : « Tu avais −3 ans. » (décision du 15/11/2026, qui remplace « C'était 3 ans avant ta naissance. » : années révolues, quelques mois avant la naissance donnent « −1 an », une naissance en mai 1991 et un événement en mars 1990 donnent « −2 ans ») ; l'année de sa naissance, après le 1er du mois de naissance : « C'était l'année de ta naissance. » ; moins d'un an après l'année de sa naissance : « Tu avais moins d'un an. » ; **sans mois et année de naissance** (premier lancement passé), la ligne n'est pas affichée (décision du 13/11/2026) ;
  * puce **« Chiffre rond »** si le nombre d'années est un multiple de 5 ;
  * pastille de la famille (couleur, voir `design-system.md` § 3).
* **Aucun anniversaire aujourd'hui** : la feuille affiche le premier anniversaire des 7 jours suivants, avec l'eyebrow « DANS 3 JOURS · JEUDI 5 NOVEMBRE » et « fêtera ses 25 ans » sous le titre au lieu de la nature seule.
* **Aucun anniversaire dans les 7 jours** (base trop pauvre) : la feuille affiche « Rien aujourd'hui. Profite, tu ne vieillis pas. » Ce cas ne devrait pas arriver avec la base complète.

#### En Polaroïd : le beau tirage (décision du 27/12/2026, jalon 19)
* Maquette : [`today-polaroid-tirage.png`](../mockups/android/today-polaroid-tirage.png) ; détails dans [`design-system.md`](../design-system.md) § 1, « Le beau tirage ».
* Photo avec décor de la famille et dessin du type, nombre d'années en blanc en bas à gauche, gommette rouge « chiffre rond ! » sur le coin du cadre. Sous la photo, le titre, puis « 5 décembre 2001, tu avais 10 ans » à la main ; sans date de naissance, la date seule.
* **Ni la famille ni la nature** ne sont écrites sur la feuille (décision du 27/12/2026) ; la description lue par TalkBack et le Narrateur les donne toujours : « Cinéma. Harry Potter à l'école des sorciers, sortie au cinéma… ».
* Dans les listes du jour et des jours suivants, un mini-Polaroïd par événement, le nombre d'années à droite (sous le texte quand celui du système dépasse 130 %). Les listes gardent la nature et l'année. Le contenu, l'ordre et les gestes ne changent pas.

#### « Aussi aujourd'hui »
* Liste des autres anniversaires du jour, dans le même ordre, en cartes compactes : nombre d'années (`15 ans`) en `primary`, titre, nature · année, « Tu avais N ans ».
* Masquée s'il n'y en a pas d'autre.

#### « Dans les prochains jours »
* Anniversaires des 7 jours suivants (sans ceux du jour), groupés par jour : en-tête « Mercredi 4 novembre · dans 2 jours », puis les cartes compactes avec « fêtera ses 18 ans ».
* 10 cartes au maximum, triées par jour puis dans l'ordre habituel.
* Si aucun événement n'a lieu aujourd'hui, aucune carte des jours suivants ne devient le coup de vieux principal : une présentation dédiée « Rien d'événement aujourd'hui » est affichée.
* Réglages › Affichage peut activer « Regrouper les événements des jours suivants » : chaque date est une ligne pliable autonome, « Mercredi 4 novembre · 3 événements », ouverte ou refermée à la demande ; sans l'option, toutes les dates sont ouvertes au départ et chaque ligne peut être pliée.

#### Bandeau de nouvelle version (décision du 16/11/2026)
* Quand GitHub publie une version plus récente que celle qui tourne : un bandeau en haut de l'écran, « Nouvelle version : TimeFlies 0.2.0 », avec **Télécharger** (la page de la release dans le navigateur) et **Plus tard** (le bandeau ne revient qu'avec la version suivante). Jamais dans la version du Play Store (décision du 30/12/2026).
* Rien sans version plus récente, sans connexion, avec la case décochée dans Réglages › À propos, ni dans une compilation locale.

#### En style Album (décision du 27/12/2026, jalon 20)
* Maquettes : [`today-album.png`](../mockups/android/today-album.png) (sombre) et [`today-album-light.png`](../mockups/android/today-album-light.png) (clair) ; détails dans [`design-system.md`](../design-system.md) § 1, « Album ».
* De haut en bas : le nombre d'années au crayon et l'étiquette « CHIFFRE ROND », la photo tenue par ses coins, le titre, puis « 5 décembre 2001, tu avais 10 ans ».
* « Aussi aujourd'hui » en deux colonnes : la photo, le nombre d'années, le titre et les détails. Le contenu, l'ordre et les gestes ne changent pas.
* Les jours suivants reprennent la même grille de deux colonnes, sous le nom du jour ; à partir de 130 % de taille de police, tout passe sur une colonne, la photo à gauche du texte (décisions du 27/12/2026).
* La nature de l'événement (« Sortie au cinéma ») n'est pas écrite sur la feuille du jour : elle reste dans la description lue par TalkBack et le Narrateur, et dans les listes.

#### Interactions
* Toucher une carte (ou la feuille) ouvre **« Quel âge ? »** sur cet événement, pour voir l'âge des deux personnes à sa date (décision du 15/11/2026, qui remplace « Mon équivalent » du 13/11/2026).
* Glisser vers le bas (Android) ou `F5` (Windows) recalcule l'écran ; il se recalcule aussi seul quand le jour change pendant que l'application est ouverte.

### Wireframe ASCII (téléphone)
```text
┌────────────────────────────────────────┐
│ TimeFlies                              │
├────────────────────────────────────────┤
│  ┌──────────────────────────────────┐  │
│  │      ◯                  ◯        │  │
│  │ - - - - - - - - - - - - - - - - -│  │
│  │  LUNDI 2 NOVEMBRE 2026           │  │
│  │                                  │  │
│  │   ██ ████                        │  │
│  │   ██ ██     ans                  │  │
│  │   ██ ████                        │  │
│  │                                  │  │
│  │  Intouchables              ● Ciné│  │
│  │  Sortie au cinéma · 2 novembre   │  │
│  │  2011                            │  │
│  │  Tu avais 20 ans.  [Chiffre rond]│  │
│  └──────────────────────────────────┘  │
│                                        │
│  DANS LES PROCHAINS JOURS              │
│  Mercredi 4 novembre · dans 2 jours    │
│  ┌──────────────────────────────────┐  │
│  │ 18 ans  L'élection de Barack     │  │
│  │         Obama · 2008             │  │
│  │         Tu avais 17 ans.         │  │
│  └──────────────────────────────────┘  │
│  Lundi 9 novembre · dans 7 jours       │
│  ┌──────────────────────────────────┐  │
│  │ 37 ans  La chute du mur de       │  │
│  │         Berlin · 1989            │  │
│  │         C'était 1 an avant ta    │  │
│  │         naissance.               │  │
│  └──────────────────────────────────┘  │
├────────────────────────────────────────┤
│  📅 Aujourd'hui  ⇄ Équiv.  🔍  ⚙        │
└────────────────────────────────────────┘
```

### Wireframe ASCII (fenêtre Windows)
```text
┌──────┬──────────────────────────────────────────────────────────────────────────┐
│  📅  │  ┌──────────────────────────────────┐   DANS LES PROCHAINS JOURS         │
│ Auj. │  │     ◯                    ◯       │   Mercredi 4 novembre · dans 2 j.  │
│      │  │ - - - - - - - - - - - - - - - - -│   18 ans  L'élection de Barack     │
│  ⇄   │  │ LUNDI 2 NOVEMBRE 2026            │           Obama · 2008             │
│ Équ. │  │                                  │           Tu avais 17 ans.         │
│      │  │   15 ans                         │                                    │
│  🔍  │  │                                  │   Lundi 9 novembre · dans 7 jours  │
│ Mon  │  │ Intouchables              ● Ciné │   37 ans  La chute du mur de       │
│      │  │ Sortie au cinéma · 2 nov. 2011   │           Berlin · 1989            │
│  ⚙   │  │ Tu avais 20 ans.  [Chiffre rond] │                   Tu avais −1 an.  │
│ Rég. │  └──────────────────────────────────┘                                    │
└──────┴──────────────────────────────────────────────────────────────────────────┘
```
Au-dessus de 840 dp de large, la feuille et les listes passent sur deux colonnes.

Exemple calculé pour une naissance en mai 1991, le 2 novembre 2026.
