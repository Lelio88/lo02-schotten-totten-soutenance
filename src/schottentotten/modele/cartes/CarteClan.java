package schottentotten.modele.cartes;
//import schottentotten.modele.plateau.Borne;
public class CarteClan extends Carte{
    private Couleur couleur;
    private int force;

    public CarteClan(String nom, Couleur c, int f){
        super(nom);
        this.couleur = c;
        this.force = f;
    }

    public Couleur getCouleur(){
        return this.couleur;
    }

    public int getForce(){
        return this.force;
    }

    @Override
    public boolean estJouableSurBorne(Borne b){
        //A faire après Borne
    }

}
