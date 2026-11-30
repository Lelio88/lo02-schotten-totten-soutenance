package schottentotten.modele.cartes;
//import schottentotten.modele.plateau.Borne;
//import schottentotten.modele.partie.Partie;
public abstract class CarteTactique extends Carte{

    protected CarteTactique(String nom){
        super(nom);
    }

    public abstract void appliquerEffet(Borne b, Partie p);
}
