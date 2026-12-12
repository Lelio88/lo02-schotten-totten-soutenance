package schottentotten.modele.cartes;

import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/**
 * Carte Tactique de la variante : troupe d'élite, mode de combat ou ruse.
 */
public abstract class CarteTactique extends Carte {

    /**
     * Crée une carte Tactique.
     *
     * @param nom nom de la carte
     */
    protected CarteTactique(final String nom) {
        super(nom);
    }

    /**
     * Applique l'effet de la carte.
     *
     * @param b borne visée par la carte
     * @param p partie en cours
     * @throws SchottenTottenException si l'effet ne peut pas être appliqué
     */
    public abstract void appliquerEffet(Borne b, Partie p) throws SchottenTottenException;
}
