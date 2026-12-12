package schottentotten.modele.cartes;

import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/**
 * Carte d'extension : une carte qui agit sur la partie ou sur l'adversaire sans se poser sur
 * une borne.
 */
public abstract class CarteExtension extends Carte {

    /**
     * Crée une carte d'extension.
     *
     * @param nom nom de la carte
     */
    public CarteExtension(final String nom) {
        super(nom);
    }

    @Override
    public boolean estJouableSurBorne(Borne b, Joueur j) {
        return b != null && j != null && !b.estRevendiquee();
    }

    /**
     * Applique l'effet de la carte.
     *
     * @param partie     partie en cours
     * @param lanceur    joueur qui joue la carte
     * @param adversaire adversaire du lanceur
     * @throws SchottenTottenException si l'effet ne peut pas être appliqué
     */
    public abstract void appliquerEffet(Partie partie, Joueur lanceur, Joueur adversaire)
            throws SchottenTottenException;
}
