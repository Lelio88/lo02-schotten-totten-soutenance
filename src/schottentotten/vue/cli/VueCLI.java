package schottentotten.vue.cli;

import java.util.List;
import java.util.Scanner;

import schottentotten.modele.joueurs.EntreesJoueur;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.joueurs.JoueurPhysique;
import schottentotten.modele.joueurs.JoueurVirtuel;
import schottentotten.modele.joueurs.StrategieDefensive;
import schottentotten.modele.joueurs.StrategieOffensive;
import schottentotten.modele.partie.EvenementPartie;
import schottentotten.modele.partie.ObservateurPartie;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/**
 * Vue en ligne de commande : elle affiche le plateau et pose les questions de configuration.
 *
 * <p>Elle observe la partie et se réaffiche à chaque événement important. Elle est aussi le canal
 * des joueurs humains ({@link EntreesJoueur}) : elle est la seule à lire le clavier.</p>
 */
public class VueCLI implements ObservateurPartie, EntreesJoueur {

    /** Lecteur du clavier. */
    private final Scanner scanner;

    /**
     * Crée la vue et ouvre la lecture du clavier.
     */
    public VueCLI() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Demande le mode de jeu, les noms et les comportements des bots, puis crée les joueurs.
     *
     * @return les deux joueurs de la partie
     */
    public Joueur[] configurerJoueurs() {
        System.out.println("Choisissez le mode de jeu souhaité : ");
        System.out.println("[1] Joueur vs Bot");
        System.out.println("[2] Joueur vs Joueur");
        System.out.println("[3] Bot vs Bot");
        int mode = lireEntier(1, 3);

        Joueur j1 = null;
        Joueur j2 = null;

        if (mode == 1) {
            System.out.println("Nom du joueur 1 : ");
            j1 = new JoueurPhysique(scanner.nextLine(), this);
            System.out.println("Comportement du joueur 2 : ");
            System.out.println("[1] : Défensif [2] : Agressif");
            int choixStrat = lireEntier(1, 2);
            switch (choixStrat) {
                case 1:
                    j2 = new JoueurVirtuel("Bot", new StrategieDefensive());
                    break;
                case 2:
                    j2 = new JoueurVirtuel("Bot", new StrategieOffensive());
                    break;
                default:
                    break;
            }
        } else if (mode == 2) {
            System.out.println("Nom du joueur 1 : ");
            j1 = new JoueurPhysique(scanner.nextLine(), this);
            System.out.println("Nom du joueur 2 : ");
            j2 = new JoueurPhysique(scanner.nextLine(), this);
        } else {
            System.out.println("Comportement du joueur 1 : ");
            System.out.println("[1] : Défensif [2] : Agressif");
            int choixStrat = lireEntier(1, 2);
            switch (choixStrat) {
                case 1:
                    j1 = new JoueurVirtuel("Bot 1", new StrategieDefensive());
                    break;
                case 2:
                    j1 = new JoueurVirtuel("Bot 1", new StrategieOffensive());
                    break;
                default:
                    break;
            }
            System.out.println("Comportement du joueur 2 : ");
            System.out.println("[1] : Défensif [2] : Agressif");
            int choixStrat2 = lireEntier(1, 2);
            switch (choixStrat2) {
                case 1:
                    j2 = new JoueurVirtuel("Bot 2", new StrategieDefensive());
                    break;
                case 2:
                    j2 = new JoueurVirtuel("Bot 2", new StrategieOffensive());
                    break;
                default:
                    break;
            }
        }

        return new Joueur[] { j1, j2 };
    }

    @Override
    public void afficher(final String message) {
        System.out.println(message);
    }

    @Override
    public int lireEntier() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Saisie invalide : veuillez entrer un nombre entier.");
            }
        }
    }

    /**
     * Lit un entier au clavier jusqu'à ce qu'il soit compris dans l'intervalle.
     *
     * @param min plus petite valeur acceptée
     * @param max plus grande valeur acceptée
     * @return l'entier saisi
     */
    private int lireEntier(int min, int max) {
        int choix = min - 1;
        while (choix < min || choix > max) {
            System.out.print("Votre choix : ");
            try {
                choix = Integer.parseInt(scanner.nextLine());
                if (choix < min || choix > max) {
                    throw new IllegalArgumentException("Le choix doit être entre " + min + " et " + max);
                }
            } catch (NumberFormatException e) {
                System.out.println("Erreur : veuillez entrer un chiffre.");
            } catch (IllegalArgumentException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
        return choix;
    }

    /**
     * Affiche les bornes avec les cartes posées par chaque joueur.
     *
     * @param partie partie à afficher
     */
    public void afficherPlateau(Partie partie) {
        Joueur j1 = partie.getJoueurs().get(0);
        Joueur j2 = partie.getJoueurs().get(1);

        System.out.println("---PLATEAU---");
        List<Borne> bornes = partie.getBornes();

        for (int i = 0; i < bornes.size(); i++) {
            Borne b = bornes.get(i);
            System.out.println("Borne: " + (i + 1));
            if (b.getModeCombat() != null) {
                System.out.println("Mode actif : " + b.getModeCombat().getNom());
            }

            if (b.estRevendiquee()) {
                System.out.println("Gagnée par: " + b.getRevendiqueePar().getNom());
            }

            System.out.println(j1.getNom() + " : " + b.getCartesJoueur(j1));
            System.out.println(j2.getNom() + " : " + b.getCartesJoueur(j2));
        }
    }

    /**
     * Annonce le résultat de la partie.
     *
     * @param vainqueur joueur gagnant, ou {@code null} en cas de match nul
     */
    public void afficherVainqueur(Joueur vainqueur) {
        if (vainqueur != null) {
            System.out.println("Fin de partie! Vainqueur: " + vainqueur.getNom());
        } else {
            System.out.println("Fin de partie! Match nul.");
        }
    }

    /**
     * Demande si la partie se joue avec la variante tactique.
     *
     * @return {@code true} si le joueur accepte la variante
     */
    public boolean demanderVarianteTactique() {
        System.out.println("Voulez-vous jouer avec la variante tactique ?");
        System.out.println("[1] Oui");
        System.out.println("[2] Non");
        int choix = lireEntier(1, 2);
        return choix == 1;
    }

    /**
     * Demande si la partie se joue avec les cartes d'extension.
     *
     * @return {@code true} si le joueur accepte les extensions
     */
    public boolean demanderExtensions() {
        System.out.println("Voulez-vous jouer avec les cartes d'extension (Pillage, Échange) ?");
        System.out.println("[1] Oui");
        System.out.println("[2] Non");
        int choix = lireEntier(1, 2);
        return choix == 1;
    }

    @Override
    public void miseAJour(Partie partie, EvenementPartie evenement) {
        if (evenement == EvenementPartie.PARTIE_INITIALISEE
                || evenement == EvenementPartie.TOUR_TERMINE) {
            afficherPlateau(partie);
        } else if (evenement == EvenementPartie.PARTIE_TERMINEE) {
            afficherPlateau(partie);
            afficherVainqueur(partie.getVainqueur());
        }
    }

    /**
     * Demande s'il faut reprendre la sauvegarde ou commencer une nouvelle partie.
     *
     * @return {@code true} si le joueur veut charger la sauvegarde
     */
    public boolean demanderChargerPartie() {
        System.out.println("[1] Nouvelle partie");
        System.out.println("[2] Charger la sauvegarde");
        return lireEntier(1, 2) == 2;
    }

}
