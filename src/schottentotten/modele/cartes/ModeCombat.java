package schottentotten.modele.cartes;

import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

public class ModeCombat extends CarteTactique{
    
    
    
    public ModeCombat(String nom){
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

