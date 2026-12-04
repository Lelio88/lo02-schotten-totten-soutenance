package schottentotten.modele.cartes;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import schottentotten.modele.exceptions.CoupInvalideException;
import schottentotten.modele.exceptions.PiocheException;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;
import schottentotten.modele.plateau.Pioche;

/**
 * Carte Tactique de ruse (Chasseur de Tête, Stratège, Banshee, Traître) : elle agit sur les cartes
 * déjà posées ou sur les pioches, puis rejoint la défausse.
 *
 * <p>Choix non évident : le joueur désigne d'abord sa cible avec {@link #viser(Carte, Borne)} (ou
 * {@link #choisirPioches(int)} pour le Chasseur de Tête), exactement comme il choisit la couleur
 * d'une {@link TroupeElite} avant de la poser ; {@link #appliquerEffet(Borne, Partie)} agit alors
 * sur la borne où se trouve la cible. Le joueur qui joue la ruse est le joueur actuel de la
 * partie.</p>
 *
 * <p>Invariant : une ruse ne se pose jamais d'un côté de borne.</p>
 *
 * <p>Exemple : {@code banshee.viser(carteAdverse, null); banshee.appliquerEffet(borne, partie);}</p>
 */
public class Ruse extends CarteTactique {

    /** Nombre de cartes que pioche le Chasseur de Tête. */
    public static final int CARTES_PIOCHEES = 3;

    /** Nombre de cartes que le Chasseur de Tête remet sous les pioches. */
    public static final int CARTES_REMISES = 2;

    /** Les quatre ruses du jeu. */
    public enum Type {
        /** Pioche trois cartes puis en remet deux sous les pioches. */
        CHASSEUR_DE_TETE("Chasseur de Tête"),
        /** Déplace une carte de son propre côté vers une autre borne. */
        STRATEGE("Stratège"),
        /** Défausse une carte posée du côté de l'adversaire. */
        BANSHEE("Banshee"),
        /** Prend une carte Clan de l'adversaire et la pose de son côté, sur une autre borne. */
        TRAITRE("Traître");

        /** Nom de la carte. */
        private final String nom;

        Type(final String nom) {
            this.nom = nom;
        }

        /**
         * Donne le nom de la carte.
         *
         * @return le nom affiché
         */
        public String getNom() {
            return nom;
        }
    }

    /** Ruse jouée. */
    private final Type type;

    /** Carte visée, pour le Stratège, la Banshee et le Traître. */
    private Carte cible;

    /** Borne où la carte visée est posée ensuite, pour le Stratège et le Traître. */
    private Borne destination;

    /** Nombre de cartes que le Chasseur de Tête pioche dans la pioche Tactique. */
    private int tiragesTactiques;

    /**
     * Crée une ruse.
     *
     * @param type ruse à créer
     */
    public Ruse(final Type type) {
        super(Objects.requireNonNull(type, "type").getNom());
        this.type = type;
    }

    /**
     * Donne le type de la ruse.
     *
     * @return la ruse
     */
    public Type getType() {
        return type;
    }

    /**
     * Désigne la carte visée et, s'il y en a une, la borne où elle ira.
     *
     * @param carteVisee carte à déplacer, retirer ou prendre
     * @param borneDestination borne d'arrivée (Stratège et Traître), ignorée pour la Banshee
     */
    public void viser(final Carte carteVisee, final Borne borneDestination) {
        this.cible = carteVisee;
        this.destination = borneDestination;
    }

    /**
     * Choisit dans quelle pioche le Chasseur de Tête tire ses trois cartes.
     *
     * @param nombreTactiques nombre de cartes tirées dans la pioche Tactique, le reste est tiré
     *        dans la pioche Clan
     * @throws IllegalArgumentException si ce nombre n'est pas compris entre 0 et
     *         {@value #CARTES_PIOCHEES}
     */
    public void choisirPioches(final int nombreTactiques) {
        if (nombreTactiques < 0 || nombreTactiques > CARTES_PIOCHEES) {
            throw new IllegalArgumentException("Tirages tactiques invalides : " + nombreTactiques);
        }
        this.tiragesTactiques = nombreTactiques;
    }

    @Override
    public boolean estJouableSurBorne(final Borne b, final Joueur j) {
        if (b == null || j == null || b.estRevendiquee()) {
            return false;
        }
        switch (type) {
            case CHASSEUR_DE_TETE:
                return true;
            case STRATEGE:
                return b.getCartesJoueur(j).contains(cible) && destinationLibre(b, j);
            case BANSHEE:
                return cibleChezAdversaire(b, j) != null;
            case TRAITRE:
                return cible instanceof CarteClan && cibleChezAdversaire(b, j) != null
                        && destinationLibre(b, j);
            default:
                return false;
        }
    }

    /**
     * Joue la ruse pour le joueur actuel.
     *
     * <p>Pour le Chasseur de Tête, la borne est ignorée et seules les trois cartes sont piochées :
     * le joueur doit ensuite choisir les deux cartes à remettre avec
     * {@link #remettre(Partie, List)}.</p>
     *
     * @param b borne où se trouve la carte visée
     * @param p partie en cours
     * @throws SchottenTottenException si la ruse n'est pas jouable ou si une pioche est vide
     */
    @Override
    public void appliquerEffet(final Borne b, final Partie p) throws SchottenTottenException {
        final Joueur joueur = p.getJoueurActuel();
        if (type == Type.CHASSEUR_DE_TETE) {
            piocher(joueur, p);
            return;
        }
        if (!estJouableSurBorne(b, joueur)) {
            throw new CoupInvalideException("La ruse " + getNom() + " ne peut pas être jouée ici.");
        }
        if (type == Type.STRATEGE) {
            deplacer(b, joueur, joueur);
        } else if (type == Type.BANSHEE) {
            b.retirerCarte(cible, cibleChezAdversaire(b, joueur));
            p.getDefausse().defausser(cible);
        } else {
            deplacer(b, cibleChezAdversaire(b, joueur), joueur);
        }
    }

    /**
     * Remet deux cartes de la main sous les pioches, ce qui termine le Chasseur de Tête.
     *
     * @param p partie en cours
     * @param cartes les {@value #CARTES_REMISES} cartes de la main du joueur actuel à remettre ;
     *        une carte Tactique retourne sous la pioche Tactique, une carte Clan sous la pioche Clan
     * @throws CoupInvalideException si le nombre de cartes est faux ou si l'une n'est pas en main
     */
    public void remettre(final Partie p, final List<Carte> cartes) throws CoupInvalideException {
        final Joueur joueur = p.getJoueurActuel();
        if (cartes.size() != CARTES_REMISES || !joueur.getMain().containsAll(cartes)
                || cartes.get(0) == cartes.get(1)) {
            throw new CoupInvalideException(
                    "Il faut remettre " + CARTES_REMISES + " cartes différentes de sa main.");
        }
        for (final Carte carte : cartes) {
            joueur.getMain().remove(carte);
            final Pioche pioche = carte instanceof CarteTactique ? p.getPiocheTactique()
                    : p.getPioche();
            pioche.remettreSous(carte);
        }
    }

    /**
     * Pioche les trois cartes du Chasseur de Tête dans les pioches choisies.
     *
     * @param joueur joueur actuel
     * @param p partie en cours
     * @throws PiocheException si une pioche choisie ne contient pas assez de cartes
     */
    private void piocher(final Joueur joueur, final Partie p) throws PiocheException {
        final List<Carte> tirees = new ArrayList<>();
        for (int i = 0; i < CARTES_PIOCHEES; i++) {
            final Pioche pioche = i < tiragesTactiques ? p.getPiocheTactique() : p.getPioche();
            tirees.add(pioche.tirerCarte());
        }
        joueur.getMain().addAll(tirees);
    }

    /**
     * Déplace la carte visée du côté d'un joueur vers le côté d'un autre sur la borne d'arrivée.
     *
     * @param source borne de départ
     * @param origine joueur dont le côté perd la carte
     * @param arrivee joueur dont le côté reçoit la carte
     */
    private void deplacer(final Borne source, final Joueur origine, final Joueur arrivee) {
        source.retirerCarte(cible, origine);
        destination.ajouterCarte(cible, arrivee);
    }

    /**
     * Indique si la borne d'arrivée peut recevoir la carte visée du côté du joueur.
     *
     * @param source borne de départ
     * @param j joueur dont le côté reçoit la carte
     * @return {@code true} si l'arrivée est une autre borne libre, non pleine de son côté
     */
    private boolean destinationLibre(final Borne source, final Joueur j) {
        return destination != null && destination != source && !destination.estRevendiquee()
                && !destination.estPleine(j);
    }

    /**
     * Cherche le joueur adverse qui a posé la carte visée sur la borne.
     *
     * @param b borne examinée
     * @param j joueur qui joue la ruse
     * @return l'adversaire qui possède la carte, ou {@code null} si elle n'est pas de son côté
     */
    private Joueur cibleChezAdversaire(final Borne b, final Joueur j) {
        for (final Joueur autre : Partie.getInstance().getJoueurs()) {
            if (autre != j && b.getCartesJoueur(autre).contains(cible)) {
                return autre;
            }
        }
        return null;
    }
}
