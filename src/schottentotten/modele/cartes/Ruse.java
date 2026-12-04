package schottentotten.modele.cartes;
import schottentotten.modele.plateau.Borne;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.joueurs.Joueur;
public class Ruse extends CarteTactique{
    
    
    
    public Ruse(String nom){
        super(nom);
    }


    @Override
    public boolean estJouableSurBorne(Borne b, Joueur j){
        //A faire
    }

    @Override
    public void appliquerEffet(Borne b, Partie p){
        //A faire
    }

}