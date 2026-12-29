# Base d'événements - TimeFlies

> Document de conception écrit avant le code (13/11/2026), mis à jour au jalon 2 (14/11/2026). Les choix marqués **À valider** sont des propositions : ils ne sont pas tranchés.

La base d'événements est le cœur de l'application : le coup de vieux du jour, les équivalences et « Quel âge ? » en dépendent tous. Elle est livrée dans l'application (un fichier JSON par famille, voir « Fichiers et stockage »), sans connexion.

## Règle d'or : zéro invention

- Chaque événement a une **source** vérifiable (page Wikipédia ou source officielle) qui confirme sa date **au jour près**.
- Un événement dont on ne connaît pas le jour exact (« l'été 1969 ») **n'entre pas dans la base**, même pour les équivalences seulement (décision du 13/11/2026).
- Quand la date dépend du pays (sortie d'un film, d'une console), la date de référence est la **date française** (décision du 14/11/2026, qui remplace celle du 13/11/2026 donnant la première sortie mondiale, trop peu fiable dans les sources), et chaque autre pays dont la date diffère a sa propre date, elle aussi sourcée (voir « Dates par région »).

## Format d'un événement (validé le 13/11/2026)

```json
{
  "id": "film-intouchables-2011",
  "date": "2011-11-02",
  "title": { "fr": "Intouchables" },
  "kind": "film-release",
  "importance": 3,
  "source": "https://fr.wikipedia.org/wiki/Intouchables_(film)",
  "note": "Sortie nationale en France, fiche technique de l'article. Wikidata Q595 : pas de date française."
}
```

| Champ | Obligatoire | Description |
|---|---|---|
| `id` | oui | Identifiant stable, en minuscules et tirets, unique dans la base. Ne change jamais une fois publié (le widget et les tests s'y réfèrent). |
| `date` | oui | Date de référence, `AAAA-MM-JJ`, au jour près, dans le passé : la sortie en France pour une œuvre ou un produit (décision du 14/11/2026), la date de l'événement sinon. |
| `regionalDates` | non | Dates par pays (code ISO 3166-1 à deux lettres : `FR`, `BE`, `US`, `JP`…) quand elles diffèrent de `date`. Chacune doit être sourcée (dans `source` ou `note`). |
| `title` | oui | Nom affiché, par langue (`fr`, `en`, `de`, `it`, `es`). Le français (`fr`) est obligatoire ; une langue absente affiche le français. Les noms propres et les titres d'œuvre restent dans leur forme connue dans la langue affichée. Méthode (décision du 17/11/2026) : le titre d'un film dans une langue est celui de l'article de la Wikipédia de cette langue relié à l'article cité en `source` (liens interlangues), sans la précision entre parenthèses (« (film) ») ; sans article dans une langue, pas de titre dans cette langue. Une chanson ou un album garde son titre, l'artiste entre parenthèses ; une personne garde son nom. Un titre qui décrit l'événement (« Premier Ballon d'or de Lionel Messi ») est traduit, les noms propres gardés. |
| `kind` | oui | Nature de l'événement, qui donne le libellé affiché sous le titre (voir « Natures »). |
| `type` | non | Donné par le dossier du fichier (voir « Fichiers et stockage ») : plus écrit dans les entrées depuis le 16/11/2026. Une entrée qui l'écrit encore doit avoir le type de son dossier. |
| `importance` | oui | 1 (anecdotique), 2 (connu), 3 (que tout le monde connaît). Départage les anniversaires d'un même jour. |
| `source` | oui | Lien qui confirme la date. Jamais affiché dans l'application, sauf dans « À propos » sous forme de crédit global. |
| `note` | non | Précision pour les relecteurs (pays de la première sortie, sources des dates régionales). |

## Dates par région (décision du 13/11/2026)

- La **région** de l'utilisateur est déduite du système (région du téléphone ou de Windows) et se change dans Réglages.
- Pour chaque événement, l'application utilise `regionalDates[région]` si elle existe, sinon `date`. Cette date sert partout : anniversaire, âge, équivalences.
- Au départ, seule la date française est saisie (dans `date`) ; les dates des autres pays s'ajoutent en `regionalDates` au fil des traductions.

## Natures (`kind`, validées le 13/11/2026)

La nature donne le libellé sous le titre de l'événement (« Sortie au cinéma · 2 novembre 2011 »). La liste peut s'allonger pendant la saisie.

| `kind` | Libellé affiché |
|---|---|
| `film-release` | Sortie au cinéma |
| `series-premiere` | Première diffusion |
| `series-finale` | Dernier épisode |
| `album-release` | Sortie de l'album |
| `single-release` | Sortie du single |
| `death` | Mort |
| `product-launch` | Sortie |
| `game-release` | Sortie du jeu |
| `book-release` | Parution |
| `sport` | Victoire |
| `history` | Événement |
| `election` | Élection |

## Types (`type`) et familles

Le **type** est ce qui rend une équivalence juste : Friends ↔ Happy Days marche parce que ce sont deux sitcoms cultes. Deux événements ne sont appariés que s'ils ont **le même type**. Les types sont **larges** (décision du 13/11/2026) : la mort de Tupac et celle d'Elvis sont toutes deux une « mort d'une icône de la musique », comme dans l'épisode. Chaque type appartient à une **famille**, qui sert aux filtres de l'écran Équivalences.

Catalogue initial, à compléter pendant la saisie de la base :

| Famille | Types |
|---|---|
| Séries & télé | `sitcom-hit` (sitcom culte), `drama-series-hit` (série dramatique culte), `french-series-hit`, `reality-tv` (téléréalité), `kids-tv-show` (émission jeunesse), `cartoon-on-tv` (dessin animé culte à la télé) |
| Cinéma | `blockbuster`, `animated-feature` (film d'animation familial), `french-comedy-hit`, `saga-episode` (épisode d'une saga culte) |
| Musique | `music-icon-death` (mort d'une icône de la musique, tous genres), `diva-hit`, `boy-band-hit`, `rap-album-hit`, `summer-hit` (tube de l'été), `pop-album-hit`, `eurovision-win` (victoire à l'Eurovision) |
| Livres & manga | `book-release` (livre ou manga phénomène) |
| Sport | `football-star-peak` (sommet d'une star du foot), `world-cup-win-france`, `olympics-in-france`, `sports-record`, `world-cup-win` (titre mondial des autres nations : football, football féminin, rugby), `tennis-grand-slam` (titre du Grand Chelem en simple), `tour-de-france-win` (victoire au Tour de France) |
| Jeux vidéo & tech | `nintendo-console`, `playstation-console`, `xbox-console`, `sega-console`, `handheld-console`, `video-game-phenomenon`, `phone-launch`, `social-network-launch`, `software-launch` (logiciels, applications et services web), `music-format` (cassette, CD, MP3, streaming), `toy-launch` (jouet culte) |
| Politique & histoire | `french-president-elected`, `us-president-elected`, `actor-turned-politician`, `world-event`, `public-figure-death` (mort d'une personnalité, décision du 27/12/2026), `royal-event`, `space-event` (conquête spatiale) |

Le type `personal`, de la famille `personal`, est réservé aux événements que l'utilisateur ajoute dans Réglages (décision du 19/11/2026, [`architecture.md`](../architecture.md), « Événements personnels ») : aucun fichier de la base ne peut être rangé dans `assets/events/personal/`, et ces événements n'ont pas d'équivalence.

Exemples tirés de l'épisode, qui guident la saisie : Friends ↔ Happy Days (`sitcom-hit`), la mort de Tupac ↔ la mort d'Elvis (`music-icon-death`), Zidane ↔ Platini (`football-star-peak`), Céline Dion ↔ Cher (`diva-hit`), Schwarzenegger ↔ Reagan (`actor-turned-politician`).

## Règles d'appariement des équivalences

Notations : deux personnes `A` et `B` (l'utilisateur et l'autre personne, dans un ordre ou dans l'autre), nées aux dates `n_A` et `n_B`. Les dates de naissance sont calculées comme indiqué dans [`screens/settings.md`](../design/screens/settings.md) (mois et année de l'utilisateur, âge de l'autre personne). L'autre personne peut être plus jeune ou plus âgée que l'utilisateur, et l'écart peut être de moins de 5 ans (décision du 15/11/2026, l'écran prévient alors que les équivalences ne sont pas forcément représentatives).

- Pour un événement `E` de la vie de `A`, l'événement correspondant dans la vie de `B` est un événement `F` :
  - de **même type** que `E` ;
  - dont la date est la plus proche de la **date cible** `E.date + (n_B − n_A)` : le jour où `B` avait l'âge qu'avait `A` à la date de `E` ;
  - à moins de **2 ans** de cette date cible (décision du 13/11/2026).
- Une date cible dans le futur ne donne pas d'équivalent (cas où `B` est plus jeune que `A`).
- S'il existe plusieurs candidats dans la tolérance, on garde le plus proche de la date cible, puis la plus grande `importance`.
- **Tous les événements** de la base peuvent être appariés, y compris ceux d'avant la naissance des deux personnes : « je n'ai pas connu l'élection de De Gaulle, mais pour un jeune ça peut être celle de Chirac » (décision du 13/11/2026).
- L'âge de chacun au moment de son événement est affiché : `âge(n_A, E.date)` et `âge(n_B, F.date)`. Un événement antérieur à une naissance s'affiche avec un âge négatif, « −N ans » (décision du 15/11/2026).
- Un événement ne s'apparie jamais avec lui-même.
- Un événement compte dès **1 an** (décision du 13/11/2026) : un événement de moins d'un an n'est ni apparié ni affiché comme anniversaire.

## Règles du coup de vieux du jour

- Un événement « fête ses N ans » le jour où `jour` et `mois` sont ceux de sa date (dans la région de l'utilisateur), avec `N ≥ 1`.
- Ordre d'affichage du jour :
  1. multiples de 10 (10, 20, 30… ans) ;
  2. multiples de 5 (5, 15, 25… ans) ;
  3. les autres ;

  puis, dans chaque groupe, `importance` décroissante, puis l'événement le plus récent d'abord (le plus récent fait le plus mal).
- Aucun anniversaire aujourd'hui : on affiche le prochain dans les 7 jours qui suivent (même ordre), annoncé « Dans N jours ».
- Un événement du 29 février est fêté le **28 février** les années non bissextiles (décision du 13/11/2026).
- Sans date de naissance (premier lancement passé), les anniversaires s'affichent quand même, sans la ligne « Tu avais N ans » : « le 13/11/2026, les événements du 13/11/2000 ont 26 ans » (décision du 13/11/2026).

## Méthode de saisie, toutes catégories (18/11/2026)

Même méthode que le palier 1 des autres thèmes, avec ces décisions du 18/11/2026 :

- **Séries** : `date` = **première diffusion dans le pays d'origine**, lue dans l'infobox de l'article en français (même exception que pour la musique : la diffusion française est rarement datée au jour près). La date française s'ajoutera en `regionalDates` si elle est sourcée.
- **Consoles, téléphones et autres produits** : `date` = sortie en France ; quand l'article ne donne qu'une date « Europe », elle tient lieu de date française (noté dans `note`). Une date propre à la France reste prioritaire.
- **Logiciels, applications et services web** : `date` = première version publiée, avec un jour exact confirmé par l'article et recoupé avec Wikidata. Une année seule ne suffit pas. Une seule entrée compte par produit distinct ; les versions majeures d'un même produit ne sont pas des événements séparés.
- **Sport, pas de répétition** : un exploit qui s'est répété (Ballons d'or d'un même joueur, titres d'un même pays) n'entre que **deux fois au plus, le premier et le dernier**. Pour les **records du monde**, seul le **record actuel** de chaque discipline entre, pas chaque record battu ni le premier record de son détenteur. Règle appliquée aussi aux données déjà en place : retirés les Ballons d'or du milieu de Messi et de Cristiano Ronaldo, les records battus de Beamon, Lavillenie et Kipchoge, et le premier record de Duplantis.
- **Jeux vidéo** : même règle que les consoles (France, ou Europe à défaut) ; une sortie mondiale le même jour (« INT ») vaut pour la France. Un jeu d'arcade ou un jeu sorti seulement au Japon ou aux États-Unis à une date connue n'entre pas (*Pong*, *Pac-Man*, *Space Invaders*, *Tetris*).
- **Événement porté par l'article d'une personne** (libération de Mandela, avènement d'un roi, élection d'un acteur) : la date est lue dans l'infobox ou le texte de l'article de la personne, qui sert de source.
- Écartés faute de jour ou pour un désaccord selon la règle en vigueur à l'époque : téléphones (aucune date française au jour près dans les articles des iPhone, Nokia, Samsung), CD (mois seulement), Walkman (date japonaise seulement), YouTube (mois seulement), *Le Prisonnier*, *Capitaine Marleau*, *Oggy et les Cafards*, *Miraculous*, *Bonne nuit les petits*, *L'amour est dans le pré*, *Les Brigades du Tigre*, *Les Schtroumpfs* (écart de plus d'une semaine), *Pokémon Go* (date française contradictoire), tunnel sous la Manche, Woodstock et Live Aid (date non relue dans l'article). Les écarts de date sont à réévaluer selon la tolérance du 14/12/2026 ci-dessous.
- Consoles ajoutées le 14/12/2026 : Mega Drive, Sega Saturn, PlayStation Portable, Xbox, Xbox 360, Xbox One et Xbox Series X/S. Pour la PSP, la date européenne du 1er septembre est retenue (article et Wikidata concordent), la date française du 2 août étant douteuse. La Xbox 360 a 10 jours d'écart entre sa sortie européenne dans l'article et la date nord-américaine de Wikidata, écart accepté selon la règle révisée ci-dessus. Les révisions matérielles ne sont pas des consoles distinctes ; les autres candidates restent écartées si la date française/européenne n'est pas vérifiable au jour près ou si l'écart de recoupement atteint 20 jours.

### Deuxième passe : au moins 150 événements par thème (18/11/2026)

Demande du 18/11/2026 : au moins 150 événements dans chacun des six thèmes. Résultat : 993 événements (Séries 166, Cinéma 173, Musique 171, Sport 150, Jeux vidéo & tech 161, Politique & histoire 172), et 40 jours de l'année sans anniversaire au lieu de 101.

- **Infobox alimentées par Wikidata** : beaucoup d'articles (artistes, albums, chansons, Tour de France) n'écrivent plus la date dans l'infobox, qui l'affiche depuis Wikidata. La date est alors lue dans le **texte du résumé de l'article** (« mort le… », « sorti le… », « se déroule du … au … »), puis recoupée avec Wikidata comme d'habitude.
- **Films** : date de la ligne « France » de la fiche technique, hors festivals, avant-premières, ressorties et sorties vidéo. Quand Wikidata ne donne pas de date française, cette date doit tomber l'année de la première sortie du film ou l'année suivante (une date plus tardive est une ressortie). Écarté : *Skyfall* (la fiche technique donne une avant-première, Wikidata la sortie trois jours plus tard).
- **Jeux vidéo** : date que Wikidata attribue à la France, à l'Europe ou au monde entier, gardée seulement si l'infobox de l'article donne la même. Écartés : *Red Dead Redemption* et *Horizon Zero Dawn* (Wikidata ne donne que la réédition ou la sortie sur PC), *Tekken 3* et *Lineage* (sortie japonaise ou coréenne seulement), les variantes de consoles dont l'article renvoie à la console d'origine (Game Boy Pocket, PS4 Pro, PSone…).
- **Nouveaux types de sport** (décision du 18/11/2026) : `world-cup-win` (titres mondiaux des autres nations en football, football féminin et rugby, le premier et le dernier de chaque pays ; les Bleus gardent leur type, le titre de l'Argentine en 2022 est déjà « Messi champion du monde »), `tennis-grand-slam` (le premier et le dernier titre du Grand Chelem en simple d'un joueur ou d'une joueuse ; « dernier » seulement pour une carrière terminée, sinon le premier seul) et `tour-de-france-win` (la première et la dernière victoire d'un coureur ; Lance Armstrong, déclassé, n'entre pas). Date : celle de la finale ou de l'arrivée à Paris, dans l'infobox de l'édition ou le texte de l'article.
- **Grandes figures** : la mort ou l'assassinat d'une personnalité mondiale (de Gaulle, Mandela, Churchill…) entre en `public-figure-death` (en `world-event` avant le 27/12/2026), avec la date de décès de l'infobox, du texte et de Wikidata, toutes trois identiques.
  - **Type à part** (décision du 27/12/2026, jalon 19) : ces 33 morts sont passées de `world-event` à `public-figure-death`, dans la même famille, sans changer de date ni d'identifiant, avec leur propre dessin (un buste au bandeau de deuil). Dans Équivalences, la mort d'une personnalité a donc toujours une autre mort en face. Dans Réglages › Événements, un groupe de `world-event` décoché avant ce changement décoche aussi le nouveau groupe du même pays (`settings.json`, version 11). Les autres grands événements restent en `world-event`, les morts des familles royales en `royal-event` et celles des icônes de la musique en `music-icon-death`.
- Un événement de moins d'un an (Ballon d'or 2026, Tour de France 2026, records de 2026) est valide mais ne s'affiche qu'à partir de son premier anniversaire.

### Troisième passe : vers 250 événements par thème (20/11/2026)

Demande du 20/11/2026 : 250 événements par thème, en une seule PR. Résultat : 1 362 événements (Séries 264, Cinéma 252, Musique 301, Sport 162, Jeux vidéo & tech 176, Politique & histoire 207). Le Sport, les Jeux vidéo & tech et la Politique & histoire restent en dessous de 250 : la méthode a écarté plus de candidats qu'ailleurs (voir plus bas), et la demande acceptait de s'arrêter là.

- **Relevé par script** (Wikipédia en français et Wikidata, quelques requêtes groupées pour respecter les limites de Wikimedia) : titre de l'article, date de l'infobox, du texte ou de la fiche technique, dates de Wikidata, nombre de Wikipédia (importance) et titres des articles liés en anglais, allemand, italien et espagnol (liens de Wikidata). Une entrée est retenue si Wikidata n'a que l'année ou le mois, ou si les dates précises diffèrent de moins de 20 jours (décision du 14/12/2026, qui remplace la tolérance précédente d'une semaine) ; un écart de 20 jours ou plus entraîne son exclusion. La date de référence reste celle de l'article pour la France, ou l'Europe à défaut. Chaque liste retenue a été relue avant l'écriture.
- **Séries relancées** (*Murphy Brown*, *Art Attack*…) : la première diffusion est la plus ancienne date de l'infobox.
- **Morts lues dans le texte** : la naissance figure dans la même phrase ; la date la plus récente est le décès, recoupée avec Wikidata.
- **Albums et singles** : la plus ancienne date de l'infobox est la sortie d'origine (les suivantes sont des rééditions), recoupée avec Wikidata.
- **Films** : trois dates relues à la main dans la fiche technique, notées comme telles : *Alien* (1979, la date de 2003 est une version longue en festival), *Parasite* (sortie nationale après Cannes), *La Famille Bélier* (sortie nationale après une avant-première). Écartés à l'époque : *Dragons* (deux dates françaises inexpliquées), *Black Panther* et *Bons baisers de Russie* (désaccord de plus d'une semaine avec Wikidata ; à réévaluer selon la règle du 14/12/2026).
- **Jeux vidéo et produits** : seule la **première sortie** compte, la plus ancienne date que Wikidata attribue à la France, à l'Europe ou au monde entier, et elle doit se retrouver dans l'article à moins de 20 jours d'écart (décision du 14/12/2026) ; aucune entrée de ce thème sur la seule foi de l'article. La plupart des articles de jeux n'écrivent plus de date dans le wikitexte (infobox alimentée par Wikidata) : ils n'entrent pas, d'où le petit nombre de jeux ajoutés. La Xbox 360 est datée du 2 décembre 2005 en Europe dans l'article et du 22 novembre en Amérique du Nord dans Wikidata, soit 10 jours d'écart.
- **Tennis et Tour de France** : la date est la fin de l'édition dans l'infobox (finale, arrivée à Paris), et le **vainqueur de l'infobox** doit être celui attendu. Beaucoup d'articles d'éditions n'ont pas de date dans le wikitexte : ils n'entrent pas.
- **Élections américaines de 1848 à 1928** et réélections de Franklin D. Roosevelt : jour du vote selon l'infobox, même date que Wikidata.
- Écartés à la relecture parce que la date relevée ne correspond pas à l'événement du titre : *Thunderbirds* (l'article trouvé est le remake de 2015), *Pandémie de Covid-19* (début de l'épidémie, pas la déclaration de l'OMS), Gandhi (date de naissance), ouragan Katrina (formation, pas l'arrivée en Louisiane), révolution d'Octobre et putsch de Moscou (dates de fin), mort de Michael Jackson (déjà en Musique).

## Cinq types remplis le 29/12/2026

Demande du 29/12/2026 : quatre nouveaux types (`toy-launch`, `book-release` dans la nouvelle famille `books`, `eurovision-win`, `space-event`) et le remplissage de `phone-launch`, resté vide.

- **Première sortie** : quand aucune date française au jour près n'est connue, les jouets, les téléphones et les livres prennent la date d'origine (noté dans `note`). Les mangas prennent le début de la prépublication au Japon.
- **Sources** : Wikipédia en français, ou en anglais pour Barbie et Furby. Les téléphones écartés le 18/11/2026 entrent avec leur première commercialisation.
- **Eurovision** : date de la finale lue dans l'infobox de l'édition, pays de l'artiste comme origine, `kind` `sport`. Importance 3 pour les vainqueurs les plus connus, sans compter les Wikipédia.
- **Conquête spatiale** : Spoutnik 1, Gagarine, Apollo 11, Apollo 13, Challenger et Columbia quittent `world-event` sans changer de date ni d'identifiant. Un groupe de `world-event` décoché reste décoché dans `space-event` (`settings.json`, version 13), et le thème Livres est coché pour un fichier plus ancien.
- Volume : 6 jouets, 8 téléphones, 22 livres et mangas, 25 victoires à l'Eurovision, 26 événements spatiaux.

## Volume visé

Environ **400 événements**, pour que presque chaque jour de l'année ait au moins un anniversaire, et que chaque type ait assez d'événements répartis des années 1950 à aujourd'hui pour que les équivalences marchent quel que soit l'écart d'âge. Une vérification automatique (test) compte les jours de l'année sans anniversaire et les types qui ont moins de 4 événements.

## Fichiers et stockage (décision du 16/11/2026, qui remplace « un fichier par famille » du 14/11/2026)

- La base vit **à part du code**, dans `assets/events/`, rangée finement pour pouvoir **filtrer** ce qui est chargé (exemple : pas de rap US) :

  ```
  assets/events/<famille>/<type>/<origine>.json
  assets/events/<famille>/<type>/<origine>/<sous-catégorie>.json
  ```

  - **famille** : `series`, `cinema`, `music`, `books`, `sport`, `games-tech`, `history` ;
  - **type** : le type des équivalences (voir « Types »), forcément de cette famille ;
  - **origine** : le pays de l'artiste, du groupe, du joueur ou de l'athlète, du studio pour un film, en code ISO 3166-1 en minuscules (`fr`, `us`, `gb`, `jm`, `pr`…). Un pays par fichier. `international` est réservé aux très gros événements qui mélangent les pays ;
  - **sous-catégorie** (facultative) : un découpage plus fin quand il a du sens. Aujourd'hui : le **genre musical** des morts d'icônes (`chanson`, `rock`, `pop`, `soul`, `rap`, `reggae`, `electro`) et la **discipline** des records sportifs (`athletisme`, `natation`, `gymnastique`). Les autres types de musique ont déjà un genre par leur type (`rap-album-hit`).
- Exemples : `music/rap-album-hit/us.json` (Dr. Dre, Eminem…), `music/music-icon-death/fr/chanson.json` (Piaf, Aznavour… ; Brel est en `be`), `sport/football-star-peak/fr.json` (Zidane, Platini…).
- **Règles d'origine** pour les cas mixtes (16/11/2026) : un groupe prend le pays où il s'est formé (Kaoma → `fr`, Fleetwood Mac → `gb`) ; un film prend le pays du studio qui le porte (Harry Potter et Le Seigneur des anneaux → `us`, Casino Royale, produit par Eon → `gb`) ; Porto Rico a son propre code (`pr`).
- Chaque fichier est un tableau d'événements au format ci-dessus, **sans** `type` (le dossier le donne). À la compilation, `assets/events/` est copié dans les ressources de l'application (`files/events/`), avec `index.txt` qui liste les fichiers : une application ne peut pas lister un dossier de ses ressources.
- **Filtre** : chaque fichier est un « groupe » qu'on peut décocher dans Réglages › Événements (arbre famille › type › origine › sous-catégorie) ou, plus largement, au premier lancement (thèmes et origines). Un groupe décoché n'apparaît plus nulle part : Aujourd'hui, widget, notification Windows, Équivalences, « Quel âge ? ». Les chemins des groupes décochés sont gardés dans `settings.json` (`excludedEventGroups`).
- Les fichiers sont lus au démarrage et gardés **en mémoire**, avec des index par jour de l'année et par type (voir [`architecture.md`](../architecture.md), « Base d'événements »).
- **À 5 000 événements**, on mesure et on décide s'il faut passer à une base SQLite précompilée, construite à la compilation à partir des mêmes fichiers. Les fichiers JSON restent alors la source éditée par les humains.

## Validation automatique (tests du module `data`)

- `id` uniques dans toute la base (tous fichiers confondus), au format attendu (minuscules, chiffres et tirets).
- `date` et `regionalDates` valides, au format `AAAA-MM-JJ`, strictement avant aujourd'hui ; codes de pays de deux lettres majuscules.
- Chemin du fichier valide : famille connue, type connu et de cette famille, origine en code de pays à deux lettres minuscules ou `international`, sous-catégorie en minuscules et tirets. Un fichier mal rangé est écarté en entier.
- `kind` connu, `type` éventuel égal à celui du dossier, `importance` entre 1 et 3, `title.fr` non vide, `source` en `https://`.
- Une entrée invalide est écartée avec toutes ses raisons ; les autres entrées du fichier se chargent quand même. Un fichier listé dans l'index mais absent est signalé.
- Le test `RealEventFilesTest` valide les vrais fichiers livrés : **une seule entrée rejetée fait échouer `./gradlew check`**.
- Statistiques de couverture (jours sans anniversaire, types trop pauvres) écrites dans le rapport de test, sans faire échouer la compilation.

## Méthode de saisie (lot Cinéma 1, 14/11/2026)

Méthode suivie pour le premier lot, à reprendre pour les suivants :

1. Liste de films connus, répartie entre les types de la famille.
2. **Date** : la **sortie nationale en France**, lue sur la ligne « France » de la fiche technique de l'article de Wikipédia en français (qui cite le plus souvent Allociné ou Unifrance). Festivals, avant-premières, exclusivités et ressorties sont écartés.
3. **Contrôle croisé** avec Wikidata (date de publication avec pour lieu la France). Le résultat est écrit dans `note` : « même date », « pas de date française » ou « donne une autre date française : … ». En cas de désaccord, la fiche technique fait foi.
4. Un film sans date française vérifiable n'entre pas (lot 1 : *Kirikou et la Sorcière*, *Trois hommes et un couffin*).
5. **Source** : l'article de Wikipédia en français.
6. **Importance** (décision du 14/11/2026) : selon le nombre de Wikipédia qui ont un article sur le film (Wikidata) : 80 ou plus → 3, de 40 à 79 → 2, moins → 1 ; +1 (au plus 3) pour les comédies françaises, dont la notoriété est surtout nationale.
7. **`date` = date française, sans `regionalDates`** (décision du 14/11/2026) : la « première sortie mondiale » de Wikidata s'est révélée peu fiable (avant-premières, festivals, erreurs comme *Avengers* au 15/07/2011). Les dates des autres pays s'ajouteront en `regionalDates` avec les traductions.

## Méthode de saisie, palier 1 des autres thèmes (15/11/2026)

Même méthode que le lot Cinéma 1 (article de Wikipédia en français comme source, contrôle croisé avec Wikidata noté dans `note`), avec ces règles communes :

- **Désaccord avec Wikidata** : l'article en français fait foi quand Wikidata donne la même date, seulement l'année ou le mois, ou une date précise à moins de 20 jours d'écart (noté : « donne une autre date : … » ; décision du 14/12/2026). À partir de 20 jours, l'événement n'entre pas : on ne sait pas laquelle est juste.
- **Date incertaine** dans l'article (« environ », « vers », mois seulement, référence nécessaire) : l'événement n'entre pas.
- **Importance** : la règle du Cinéma (nombre de Wikipédia qui ont un article : 80 ou plus → 3, de 40 à 79 → 2, moins → 1), avec +1 (au plus 3) pour les artistes et les œuvres françaises, dont la notoriété est surtout nationale.
- **Titre** : pour une œuvre musicale, l'artiste entre parenthèses (« Thriller (Michael Jackson) ») ; pour une personne, son nom.
- Les données sont relevées par un script qui interroge l'API de Wikipédia et de Wikidata (titre de l'article, dates de l'infobox, dates de Wikidata, nombre de Wikipédia) ; chaque date retenue est relue dans l'article.

### Sport (palier 1, 38 événements)

- **Sommet d'une star du foot** : la remise d'un **Ballon d'or** (date de la cérémonie ou de l'annonce, donnée par l'article de l'édition ; les éditions qui n'ont que l'année, la plupart avant 2007, n'entrent pas, ni 2010 et 2011 dont seul Wikidata donne le jour) et quelques **matchs** devenus le sommet d'une carrière (finales de Pelé en 1958 et 1970, de Platini à l'Euro 1984, de Zidane en Ligue des champions 2002, de Messi en 2022, la « main de Dieu » de Maradona en 1986), à la date du match.
- **Victoires des Bleus en Coupe du monde** : date de la finale (1998, 2018). Le type n'a que deux événements, l'histoire n'en compte pas plus.
- **Jeux olympiques en France** : date de la cérémonie d'ouverture (en 1900, sans cérémonie, la date d'ouverture). Nature `history` (« Événement »). Écarté : Chamonix 1924 (l'infobox donne le 25 janvier, le texte place la cérémonie le 24).
- **Records et exploits** : date de l'exploit, lue dans l'article de l'athlète et, quand il existe, dans l'article du record ; Wikidata ne date pas ces exploits. Écarté : Sergueï Bubka (dates de ses 6,14 m confuses dans l'article).
- Les types du Sport sont étroits : 38 événements au palier 1, au lieu des 70 indicatifs.

### Musique (palier 1, 78 événements)

- **Morts** : date de décès de l'infobox ou de l'introduction de l'article. Écarté : Kurt Cobain (mort « le 5 avril 1994 (environ) »).
- **Albums et singles : date de sortie originale** (décision du 15/11/2026, exception à la date française : la sortie en France est rarement datée au jour près). C'est la première sortie dans le pays d'origine de l'artiste, ou la première sortie tout court quand l'infobox la donne ; pour une reprise (*Respect* d'Aretha Franklin, *I Will Always Love You* de Whitney Houston), la date de la reprise. La date française s'ajoutera plus tard en `regionalDates` si elle est sourcée.
- Écartés à l'époque pour un désaccord de plus d'une semaine avec Wikidata — à réévaluer selon la règle du 14/12/2026 : *Raising Hell* (Run–DMC), *My Heart Will Go On* (Céline Dion), *Aserejé* (Las Ketchup), *Waka Waka* (Shakira), *Bailando* (Enrique Iglesias). Écartés faute de jour : *I Want You Back* (Jackson 5), *Partir un jour* (2Be3), *Danza Kuduro*, *Mistral gagnant*, *La Macarena* ; *Ievan Polkka* (date sans référence).
