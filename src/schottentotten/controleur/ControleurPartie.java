package schottentotten.controleur;

import java.io.IOException;
import java.util.Objects;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.exceptions.CoupInvalideException;
import schottentotten.modele.exceptions.PiocheException;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.ObservateurPartie;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;
import schottentotten.persistance.GestionSauvegarde;

/**
 * Contrôleur du patron MVC : point d'entrée unique des vues (CLI ou Swing) vers
 * la {@link Partie}.
 *
 * <p>
 * Choix non évident : les vues n'appellent jamais le modèle pour agir,
 * seulement pour lire ;
 * toute action passe ici, ce qui garantit que la CLI et la GUI appliquent les
 * mêmes règles et que
 * les observateurs sont prévenus de la même façon. Les changements remontent
 * aux vues par le
 * patron Observer de {@link Partie}, que ce contrôleur ne fait que relayer.
 * </p>
 *
 * <p>
 * Invariant : le contrôleur ne garde aucun état de jeu, tout vit dans la
 * partie.
 * </p>
 *
 * <p>
 * Exemple :
 * {@code controleur.ajouterObservateur(vue); controleur.demarrer(a, b);
 * controleur.poserCarte(a, carte, borne);}
 * </p>
 */
public class ControleurPartie {

    /** Partie pilotée, source unique de l'état du jeu. */
    private final Partie partie;

    /**
     * Crée un contrôleur pour une partie.
     *
     * @param partie partie à piloter
     * @throws NullPointerException si la partie est absente
     */
    public ControleurPartie(final Partie partie) {
        this.partie = Objects.requireNonNull(partie, "partie");
    }

    /**
     * Donne la partie, pour que les vues la lisent.
     *
     * @return la partie pilotée
     */
    public Partie getPartie() {
        return partie;
    }

    /**
     * Démarre une nouvelle partie entre deux joueurs.
     *
     * @param premier joueur qui commence
     * @param second  autre joueur
     * @throws PiocheException si la distribution des cartes échoue
     */
    public void demarrer(final Joueur premier, final Joueur second) throws PiocheException {
        partie.initialiserPartie(premier, second);
    }

    /**
     * Démarre une nouvelle partie avec les options choisies.
     *
     * @param premier          joueur qui commence
     * @param second           autre joueur
     * @param varianteTactique {@code true} pour jouer avec les cartes Tactique
     * @param avecExtensions   {@code true} pour ajouter les cartes d'extension à la
     *                         pioche
     * @throws PiocheException si la distribution des cartes échoue
     */
    public void demarrer(final Joueur premier, final Joueur second,
            final boolean varianteTactique, final boolean avecExtensions) throws PiocheException {
        partie.initialiserPartie(premier, second, varianteTactique, avecExtensions);
    }

    /**
     * Pose une carte de la main d'un joueur sur une borne.
     *
     * @param joueur joueur qui joue
     * @param carte  carte à poser
     * @param borne  borne visée
     * @throws CoupInvalideException si le coup est refusé
     */
    public void poserCarte(final Joueur joueur, final Carte carte, final Borne borne)
            throws CoupInvalideException {
        partie.poserCarte(joueur, carte, borne);
    }

    /**
     * Revendique une borne pour un joueur si les règles le permettent.
     *
     * @param joueur joueur qui revendique
     * @param borne  borne visée
     * @return {@code true} si la borne lui est attribuée, {@code false} si elle est
     *         refusée
     * @throws RevendicationInvalideException si la borne ne peut être évaluée
     */
    public boolean revendiquer(final Joueur joueur, final Borne borne)
            throws RevendicationInvalideException {
        return partie.revendiquerBorne(borne, joueur);
    }

    /**
     * Fait jouer le joueur actuel, puis passe la main si la partie continue.
     *
     * @throws SchottenTottenException si le tour échoue
     */
    public void jouerTour() throws SchottenTottenException {
        partie.jouerTour();
    }

    /**
     * Abonne une vue aux changements de la partie.
     *
     * @param observateur vue à prévenir
     */
    public void ajouterObservateur(final ObservateurPartie observateur) {
        partie.ajouterObservateur(observateur);
    }

    /**
     * Désabonne une vue.
     *
     * @param observateur vue à ne plus prévenir
     */
    public void retirerObservateur(final ObservateurPartie observateur) {
        partie.retirerObservateur(observateur);
    }

    /**
     * Sauvegarde la partie en cours dans un fichier.
     *
     * @param fichier chemin du fichier de sauvegarde
     * @throws IOException si le fichier ne peut pas être écrit
     */
    public void sauvegarder(final String fichier) throws IOException {
        GestionSauvegarde.sauvegarder(partie, fichier);
    }

    /**
     * Remplace la partie en cours par celle d'un fichier de sauvegarde ; les vues abonnées sont
     * prévenues par un {@code PARTIE_INITIALISEE}.
     *
     * @param fichier chemin du fichier de sauvegarde
     * @throws IOException si le fichier ne peut pas être lu
     * @throws ClassNotFoundException si le fichier ne contient pas une partie
     */
    public void charger(final String fichier) throws IOException, ClassNotFoundException {
        GestionSauvegarde.charger(fichier);
    }

}
