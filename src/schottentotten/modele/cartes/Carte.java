package schottentotten.modele.cartes;

import java.io.Serializable;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.plateau.Borne;

/**
 * Carte du jeu : point commun des cartes Clan, Tactique et des cartes d'extension.
 *
 * <p>Une carte porte un nom et sait dire si elle peut être posée sur une borne donnée.</p>
 */
public abstract class Carte implements Serializable {

    /** Nom de la carte, tel qu'il est affiché aux joueurs. */
    private String nom;

    /**
     * Crée une carte.
     *
     * @param nom nom de la carte
     */
    protected Carte(final String nom) {
        this.nom = nom;
    }

    /**
     * Donne le nom de la carte.
     *
     * @return le nom de la carte
     */
    public String getNom() {
        return this.nom;
    }

    @Override
    public String toString() {
        return this.nom;
    }

    /**
     * Indique si la carte peut être posée sur une borne par un joueur.
     *
     * @param b borne visée
     * @param j joueur qui voudrait poser la carte
     * @return {@code true} si la pose est permise
     */
    public abstract boolean estJouableSurBorne(Borne b, Joueur j);

}
