package schottentotten.modele.cartes;
import schottentotten.modele.plateau.Borne;
import schottentotten.modele.joueurs.Joueur;
import java.io.Serializable;
public abstract class Carte implements Serializable{
    private String nom;

    protected Carte(String nom){
        this.nom = nom;
    }

    public String getNom(){
        return this.nom;
    }

    @Override
    public String toString() {
        return this.nom;
    }

    public abstract boolean estJouableSurBorne(Borne b, Joueur j);

}
