package schottentotten.modele.cartes;

import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

public abstract class CarteExtension extends Carte {
    public CarteExtension(String nom) {
        super(nom);
    }
    @Override
    public boolean estJouableSurBorne(Borne b, Joueur j) {
        return b != null && j != null && !b.estRevendiquee();
    }

    public abstract void appliquerEffet(Partie partie, Joueur lanceur, Joueur adversaire) throws SchottenTottenException;
}
