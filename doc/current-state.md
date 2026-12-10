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
- Phase 2 (moteur en ligne de commande) : en cours.
  - Fait et testé : `Pioche`, `Defausse`, `Borne` (côtés, capacité, revendication, gagnant d'une borne), `Combinaison`, `Revendication` (borne complète ou preuve d'imbattabilité), `Partie` (Singleton, distribution, tours, fin de partie, revendication).
  - Fait et testé (cartes tactiques) : troupes d'élite dans les formations (interface `CarteCombattante`), modes de combat (Colin-Maillard, Combat de Boue) portés par `Borne`, ruses (Chasseur de Tête, Stratège, Banshee, Traître), variante tactique de `Partie` (pioche Tactique, 7 cartes en main, une carte Tactique jouée au plus de plus que l'adversaire).
  - Fait : `Main` (point d'entrée en ligne de commande) et sa boucle de partie `jouerPartie`, testée sur des parties entre bots, avec et sans variante tactique ni extensions.
  - À faire : tour interactif d'un joueur humain dans la vue CLI, sauvegarde.
  - Les bots respectent la limite des cartes Tactique (`Partie.peutJouerTactique`) ; `Main.jouerPartie` s'arrête au bout de 1000 tours si la partie ne progresse plus.
  - Limites connues de la variante : la preuve d'imbattabilité d'une revendication ne tient pas compte des troupes d'élite que l'adversaire pourrait encore poser ; `JoueurPhysique` ne pioche que dans la pioche Clan et ne propose pas encore les cartes Tactique.
  - Différences avec le diagramme v2, à reporter dans le diagramme final : `initialiserPartie` prend les deux joueurs ; `Partie.getVainqueur()` s'ajoute ; `Borne` expose `getPremierJoueurComplet()` et `estRevendiquee()` ; `evaluerGagnant()` ne modifie pas la borne ; `Combinaison.determiner` prend des cartes combattantes ; `Borne` ajoute `getCapacite()`, `getModeCombat()`, `setModeCombat()`, `retirerCarte()` et `formationBat()` ; `Partie` ajoute `getPiocheTactique()`, `nombreTactiquesJouees()` et un `initialiserPartie` à variante.
- Phase 3 (interface graphique MVC) : en cours.
  - Fait et testé : `ControleurPartie` (point d'entrée des vues : démarrer, poser une carte, revendiquer, jouer un tour) et l'Observer (`ObservateurPartie`, `EvenementPartie`, notifiés par `Partie`).
  - À faire : fenêtre principale, zone joueur, écran de configuration, branchement de la CLI.
  - Limite connue : `JoueurPhysique` et `Joueur.revendiquerBorne` agissent directement sur les bornes sans passer par `Partie` ; leurs actions ne sont donc pas notifiées et la revendication contourne la preuve d'imbattabilité.
