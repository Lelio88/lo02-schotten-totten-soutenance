package schottentotten.modele.cartes;
//import schottentotten.modele.plateau.Borne;
//import schottentotten.modele.partie.Partie;
public class TroupeElite extends CarteTactique {
    private Couleur couleur;
    private int force;

    public TroupeElite(String nom) {
        super(nom);
    }

    public TroupeElite(String nom, Couleur c, int f){
        super(nom);
        this.couleur = c;
        this.force = f;
    }

    public Couleur getCouleur(){
        return this.couleur;
    }

    public void setCouleur(Couleur couleur) {
        this.couleur = couleur;
    }

    public int getForce(){
        return this.force;
    }

    public void setForce(int force) {
        this.force = force;
    }

    @Override
    public boolean estJouableSurBorne(Borne b){
        //A faire
    }

    @Override
    public void appliquerEffet(Borne b, Partie p){
        //A faire
    }
}
