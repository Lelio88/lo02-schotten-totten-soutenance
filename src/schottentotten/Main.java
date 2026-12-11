package schottentotten;

import schottentotten.controleur.ControleurPartie;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.joueurs.JoueurPhysique;
import schottentotten.modele.partie.EvenementPartie;
import schottentotten.modele.partie.Partie;
import schottentotten.vue.cli.VueCLI;

/**
 * Point d'entrée de l'application en ligne de commande.
 *
 * <p>
 * Choix non évident : la boucle de jeu vit dans
 * {@link #jouerPartie(ControleurPartie)}, que les
 * tests appellent sans clavier ; {@link #main} ne fait que brancher la vue et
 * lancer la partie.
 * </p>
 *
 * <p>
 * Invariant : la boucle s'arrête dès qu'un joueur gagne ou que plus aucun tour
 * ne peut changer
 * la partie (pioche et mains vides), pour qu'une partie entre bots se termine
 * toujours.
 * </p>
 */
public final class Main {

    /** Nombre de tours au-delà duquel une partie est jugée sans issue. */
    private static final int TOURS_MAXIMUM = 1000;

    /** Classe utilitaire : pas d'instance. */
    private Main() {
    }

    /**
     * Lance une partie en ligne de commande.
     *
     * @param args arguments de la ligne de commande, ignorés
     * @throws SchottenTottenException si la partie échoue
     */
    public static void main(final String[] args) throws SchottenTottenException {
        final VueCLI vue = new VueCLI();
        final ControleurPartie controleur = new ControleurPartie(Partie.getInstance());
        controleur.ajouterObservateur((partie, evenement) -> {
            if (evenement == EvenementPartie.PARTIE_INITIALISEE
                    || evenement == EvenementPartie.TOUR_TERMINE
                    || evenement == EvenementPartie.PARTIE_TERMINEE) {
                vue.afficherPlateau(partie);
            }
        });

        if (vue.demanderChargerPartie()) {
            try {
                controleur.charger("sauvegarde.ser");
                for (final Joueur joueur : controleur.getPartie().getJoueurs()) {
                    if (joueur instanceof JoueurPhysique) {
                        ((JoueurPhysique) joueur).setEntrees(vue);
                    }
                }
            } catch (Exception e) {
                System.out.println("Impossible de charger la sauvegarde : " + e.getMessage());
                return;
            }
        } else {
            final Joueur[] joueurs = vue.configurerJoueurs();
            final boolean tactique = vue.demanderVarianteTactique();
            final boolean extensions = vue.demanderExtensions();
            controleur.demarrer(joueurs[0], joueurs[1], tactique, extensions);
        }

        vue.afficherVainqueur(jouerPartie(controleur));
    }

    /**
     * Fait jouer les tours jusqu'à la fin de la partie.
     *
     * @param controleur contrôleur d'une partie déjà démarrée
     * @return le vainqueur, ou {@code null} si la partie s'achève sans vainqueur
     * @throws SchottenTottenException si un tour échoue
     */
    public static Joueur jouerPartie(final ControleurPartie controleur)
            throws SchottenTottenException {
        final Partie partie = controleur.getPartie();
        int tours = 0;
        while (partie.getVainqueur() == null && !estBloquee(partie) && tours < TOURS_MAXIMUM) {
            controleur.jouerTour();
            tours++;
        }
        return partie.getVainqueur();
    }

    /** Indique si plus personne ne peut ni piocher ni poser de carte. */
    private static boolean estBloquee(final Partie partie) {
        return partie.getPioche().estVide()
                && partie.getJoueurs().stream().allMatch(j -> j.getMain().isEmpty());
    }
}
