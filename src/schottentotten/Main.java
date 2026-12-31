package schottentotten;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.util.Arrays;
import schottentotten.controleur.ConfigurationPartie;
import schottentotten.controleur.ControleurPartie;
import schottentotten.controleur.SaisieJoueur;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.joueurs.JoueurPhysique;
import schottentotten.modele.partie.EvenementPartie;
import schottentotten.modele.partie.Partie;
import schottentotten.vue.cli.VueCLI;
import schottentotten.vue.gui.FenetrePlateau;

/**
 * Point d'entrée de l'application. Quand l'environnement a un écran, une fenêtre configure la
 * partie, affiche le plateau et permet de jouer à la souris, en même temps que la console ; avec
 * l'option {@code --console} ou sans écran, tout se fait en ligne de commande.
 *
 * <p>La boucle de jeu est dans {@link #jouerPartie(ControleurPartie)}, que les tests appellent
 * sans clavier ; {@link #main} ne fait que brancher la vue et lancer la partie. La boucle s'arrête
 * dès qu'un joueur gagne ou que plus aucun tour ne peut changer la partie (pioche et mains
 * vides), pour qu'une partie entre bots se termine toujours.</p>
 */
public final class Main {

    /** Nombre de tours au-delà duquel une partie est jugée sans issue. */
    private static final int TOURS_MAXIMUM = 1000;

    /** Option de la ligne de commande : jouer uniquement en console, sans fenêtre. */
    private static final String OPTION_CONSOLE = "--console";

    /** Fichier de la sauvegarde. */
    private static final String FICHIER_SAUVEGARDE = "sauvegarde.ser";

    /** Classe utilitaire : pas d'instance. */
    private Main() {
    }

    /**
     * Lance une partie, avec la fenêtre du plateau si l'environnement a un écran.
     *
     * @param args arguments de la ligne de commande : {@code --console} joue sans fenêtre
     * @throws SchottenTottenException si la partie échoue
     */
    public static void main(final String[] args) throws SchottenTottenException {
        final boolean avecFenetre = !GraphicsEnvironment.isHeadless()
                && !Arrays.asList(args).contains(OPTION_CONSOLE);
        final VueCLI vue = new VueCLI();
        final ControleurPartie controleur = new ControleurPartie(Partie.getInstance());
        final SaisieJoueur saisie = new SaisieJoueur(vue);
        final FenetrePlateau fenetre = avecFenetre ? FenetrePlateau.ouvrir(controleur, saisie)
                : null;
        controleur.ajouterObservateur((partie, evenement) -> {
            if (evenement == EvenementPartie.PARTIE_INITIALISEE
                    || evenement == EvenementPartie.TOUR_TERMINE
                    || evenement == EvenementPartie.PARTIE_TERMINEE) {
                vue.afficherPlateau(partie);
            }
        });

        final boolean prete = avecFenetre ? preparerParFenetre(controleur, vue, fenetre)
                : preparerParConsole(controleur, vue);
        if (!prete) {
            if (fenetre != null) {
                fenetre.fermer();
            }
            return;
        }
        if (avecFenetre) {
            saisie.brancher(controleur);
        }
        vue.afficherVainqueur(jouerPartie(controleur));
    }

    /**
     * Prépare la partie avec les menus de la console : nouvelle partie ou chargement.
     *
     * @return {@code true} si la partie est prête à être jouée
     */
    private static boolean preparerParConsole(final ControleurPartie controleur,
            final VueCLI vue) throws SchottenTottenException {
        if (vue.demanderChargerPartie()) {
            return charger(controleur, vue);
        }
        final Joueur[] joueurs = vue.configurerJoueurs();
        final boolean tactique = vue.demanderVarianteTactique();
        final boolean extensions = vue.demanderExtensions();
        controleur.demarrer(joueurs[0], joueurs[1], tactique, extensions);
        return true;
    }

    /**
     * Prépare la partie avec la fenêtre de démarrage : nouvelle partie ou chargement.
     *
     * @return {@code true} si la partie est prête à être jouée, {@code false} si le joueur a
     *         fermé la fenêtre de démarrage ou si le chargement a échoué
     */
    private static boolean preparerParFenetre(final ControleurPartie controleur,
            final VueCLI vue, final FenetrePlateau fenetre) throws SchottenTottenException {
        final ConfigurationPartie configuration = fenetre.demanderConfiguration(
                new File(FICHIER_SAUVEGARDE).exists());
        if (configuration == null) {
            return false;
        }
        if (configuration.isChargement()) {
            return charger(controleur, vue);
        }
        final Joueur[] joueurs = configuration.creerJoueurs(vue);
        controleur.demarrer(joueurs[0], joueurs[1], configuration.isVarianteTactique(),
                configuration.isExtensions());
        return true;
    }

    /** Charge la sauvegarde et redonne le clavier aux joueurs humains. */
    private static boolean charger(final ControleurPartie controleur, final VueCLI vue) {
        try {
            controleur.charger(FICHIER_SAUVEGARDE);
            for (final Joueur joueur : controleur.getPartie().getJoueurs()) {
                if (joueur instanceof JoueurPhysique) {
                    ((JoueurPhysique) joueur).setEntrees(vue);
                }
            }
            return true;
        } catch (Exception e) {
            System.out.println("Impossible de charger la sauvegarde : " + e.getMessage());
            return false;
        }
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
