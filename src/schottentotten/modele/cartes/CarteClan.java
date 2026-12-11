package schottentotten.modele.cartes;

import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.plateau.Borne;

/**
 * Carte Clan : une carte d'une couleur et d'une force, posée dans la formation d'une borne.
 */
public class CarteClan extends Carte implements CarteCombattante {

    /** Couleur de la carte. */
    private final Couleur couleur;

    /** Force de la carte. */
    private final int force;

    /**
     * Crée une carte Clan.
     *
     * @param nom nom de la carte
     * @param c   couleur de la carte
     * @param f   force de la carte
     */
    public CarteClan(final String nom, final Couleur c, final int f) {
        super(nom);
        this.couleur = c;
        this.force = f;
    }

    @Override
    public Couleur getCouleur() {
        return this.couleur;
    }

    @Override
    public int getForce() {
        return this.force;
    }

    @Override
    public boolean estJouableSurBorne(Borne b, Joueur j) {
        return b != null && j != null && !b.estRevendiquee() && !b.estPleine(j);
    }

}
