package schottentotten.modele.joueurs;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.exceptions.CoupInvalideException;
import schottentotten.modele.exceptions.PiocheException;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;
import schottentotten.modele.plateau.Pioche;

/**
 * Joueur de la partie : il a un nom, un score et une main de cartes.
 *
 * <p>La façon de choisir son coup est laissée aux sous-classes ({@link JoueurPhysique} et
 * {@link JoueurVirtuel}).</p>
 */
public abstract class Joueur implements Serializable {

    /** Nom du joueur. */
    private String nom;

    /** Nombre de bornes remportées. */
    private int score;

    /** Cartes que le joueur tient en main. */
    private List<Carte> main;

    /**
     * Crée un joueur avec une main vide et un score nul.
     *
     * @param n nom du joueur
     */
    protected Joueur(String n) {
        this.nom = n;
        this.score = 0;
        this.main = new ArrayList<>();
    }

    /**
     * Donne le nom du joueur.
     *
     * @return le nom du joueur
     */
    public String getNom() {
        return this.nom;
    }

    /**
     * Donne le score du joueur.
     *
     * @return le nombre de bornes remportées
     */
    public int getScore() {
        return this.score;
    }

    /**
     * Fixe le score du joueur.
     *
     * @param s nouveau score
     */
    public void setScore(int s) {
        this.score = s;
    }

    /**
     * Donne la main du joueur.
     *
     * @return la main, modifiable : les cartes jouées en sont retirées
     */
    public List<Carte> getMain() {
        return this.main;
    }

    /**
     * Joue le tour du joueur.
     *
     * @param p partie en cours
     * @throws SchottenTottenException si le tour ne peut pas se dérouler
     */
    public abstract void jouerTour(Partie p) throws SchottenTottenException;

    /**
     * Pose une carte de la main sur une borne.
     *
     * @param c carte de la main à poser
     * @param b borne visée
     * @throws CoupInvalideException si la carte ou la borne est absente, si la carte n'est pas
     *         en main ou si elle ne peut pas être posée ici
     */
    public void jouerCarte(Carte c, Borne b) throws CoupInvalideException {
        if (c == null || b == null) {
            throw new CoupInvalideException("La carte et la borne ne peuvent pas être nulles.");
        }
        if (!this.main.contains(c)) {
            throw new CoupInvalideException(
                    "La carte " + c.getNom() + " n'est pas dans la main de " + this.nom + ".");
        }
        if (!c.estJouableSurBorne(b, this) || !b.ajouterCarte(c, this)) {
            throw new CoupInvalideException(
                    "Impossible de poser " + c.getNom() + " sur la borne " + b.getNumero() + ".");
        }
        this.main.remove(c);
    }

    /**
     * Pioche une carte et l'ajoute à la main ; ne fait rien si la pioche est vide.
     *
     * @param p pioche choisie
     * @throws PiocheException si la pioche est absente
     */
    public void piocher(Pioche p) throws PiocheException {
        if (p == null) {
            throw new PiocheException("Impossible de piocher : la pioche est nulle.");
        }
        if (!p.estVide()) {
            this.main.add(p.tirerCarte());
        }
    }

    /**
     * Revendique une borne que le joueur remporte.
     *
     * @param b borne à revendiquer
     * @throws RevendicationInvalideException si la borne est absente ou si le joueur ne la
     *         remporte pas
     */
    public void revendiquerBorne(Borne b) throws RevendicationInvalideException {
        if (b == null) {
            throw new RevendicationInvalideException(
                    "La borne à revendiquer ne peut pas être nulle.");
        }
        if (b.evaluerGagnant() != this) {
            throw new RevendicationInvalideException(
                    this.nom + " ne remporte pas la borne " + b.getNumero() + ".");
        }
        b.revendiquer(this);
    }
}