package schottentotten.modele.joueurs;

import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;
import java.io.Serializable;

public interface Strategie extends Serializable {

    void jouerTour(Joueur bot, Partie p) throws SchottenTottenException;
}