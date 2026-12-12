# État actuel de l'application

## Phase 1 : modélisation UML (soutenance 1)

| Livrable | État | Fichier |
|---|---|---|
| Diagramme de classes initial (binôme, Modelio) | Fait, conservé tel quel | Drive `LO02_UML`, copie `lo02_uml Class diagram.png` |
| Diagramme de classes v2 (corrigé, deux patrons : Singleton, Stratégie) | Fait | `doc/uml/classes-v2.puml` (+ `.png`, `.svg`) |
| Séquence : tour d'un joueur virtuel | Fait | `doc/uml/sequence-tour-joueur-virtuel.puml` |
| Séquence : évaluation d'une borne | Fait | `doc/uml/sequence-evaluation-borne.puml` |
| Séquence : initialisation (Singleton) | Fait | `doc/uml/sequence-initialisation.puml` |
| Audit v1 et étude des patrons | Fait | `doc/audit-diagramme-classes.md` |
| Explication des diagrammes | Fait | `doc/explications-uml.md` |
| Diaporama de soutenance (20 slides, console présentateur) | Fait, déployé par GitHub Actions à chaque push sur `main` | `presentation/` → https://lelio88.github.io/lo02-schotten-totten-soutenance/ |

## Phases suivantes

- Environnement de développement : Maven (wrapper), JUnit 5, CI GitHub Actions, squelette des packages MVC documenté (`package-info.java`).
- Phase 2 (moteur en ligne de commande) : codée, à valider par un essai à la main.
  - Fait et testé : `Pioche`, `Defausse`, `Borne` (côtés, capacité, revendication, gagnant d'une borne), `Combinaison`, `Revendication` (borne complète ou preuve d'imbattabilité), `Partie` (Singleton, distribution, tours, fin de partie, revendication).
  - Fait et testé (cartes tactiques) : troupes d'élite dans les formations (interface `CarteCombattante`), modes de combat (Colin-Maillard, Combat de Boue) portés par `Borne`, ruses (Chasseur de Tête, Stratège, Banshee, Traître), variante tactique de `Partie` (pioche Tactique, 7 cartes en main, une carte Tactique jouée au plus de plus que l'adversaire, `Partie.peutJouerTactique`).
  - Fait : extensions (`CartePillage`, `CarteEchange`, ajoutées à la pioche par `initialiserPartie` avec extensions).
  - Fait : joueurs (`JoueurPhysique` joue en passant par `Partie` et par l'interface `EntreesJoueur`, que `VueCLI` implémente : seule la vue lit le clavier ; `JoueurVirtuel` délègue à `StrategieOffensive` ou `StrategieDefensive`, qui respectent la limite des cartes Tactique).
  - Fait et testé : `Main` et sa boucle `jouerPartie` (parties entre bots, avec et sans variante ni extensions ; arrêt au bout de 1000 tours si la partie ne progresse plus), `VueCLI` (configuration, affichage du plateau, vainqueur).
  - Fait et testé : sauvegarde et chargement (`GestionSauvegarde`, `ControleurPartie.sauvegarder` et `charger`, `Partie.restaurer`) : une partie en cours rechargée est identique, se rejoue jusqu'au bout, et les vues restent abonnées.
  - À vérifier : le tour d'un joueur humain n'a pas de test automatique (saisie console).
  - Fait et testé : le tour d'un joueur humain avec des entrées simulées (troupes d'élite, modes de combat, quatre ruses, Pillage, Échange, choix de la pioche, revendications, victoire à cinq bornes ou trois adjacentes, passage de tour sans pioche) et des parties entières entre humains simulés et bots. Parties de bout en bout par la console (humain contre bot, humain contre humain, bot contre bot, avec et sans variante, sauvegarde puis chargement) jouées sans erreur.
  - Limites connues : la preuve d'imbattabilité d'une revendication ne tient pas compte des troupes d'élite que l'adversaire pourrait encore poser ; un joueur humain peut passer son tour même s'il peut jouer une carte (la règle officielle l'interdit).
  - Diagramme de classes (`doc/uml/classes-v2.puml`) à jour avec le code de la phase 2.
- Phase 3 (interface graphique MVC) : en cours.
  - Fait et testé : `ControleurPartie` (point d'entrée des vues : démarrer, poser une carte, revendiquer, jouer un tour) et l'Observer (`ObservateurPartie`, `EvenementPartie`, notifiés par `Partie`).
  - À faire : fenêtre principale, zone joueur, écran de configuration, branchement de la CLI.
  - Limite connue : `Joueur.jouerCarte` et `Joueur.revendiquerBorne` agissent directement sur les bornes ; seuls les appels par `Partie` sont notifiés et vérifiés.
