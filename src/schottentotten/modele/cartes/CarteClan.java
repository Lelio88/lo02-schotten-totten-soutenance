package schottentotten.modele.cartes;
import schottentotten.modele.plateau.Borne;
import schottentotten.modele.joueurs.Joueur;
public class CarteClan extends Carte implements CarteCombattante {

    private final Couleur couleur;
    private final int force;

    public CarteClan(String nom, Couleur c, int f){
        super(nom);
        this.couleur = c;
        this.force = f;
    }

    @Override
    public Couleur getCouleur(){
        return this.couleur;
    }

    @Override
    public int getForce(){
        return this.force;
    }

    @Override
    public boolean estJouableSurBorne(Borne b, Joueur j) {
        return b != null && j != null && !b.estRevendiquee() && !b.estPleine(j);
    }

}
