package schottentotten.modele.joueurs;

import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;


public interface Strategie {

    void jouerTour(Joueur bot, Partie p) throws SchottenTottenException;
}