package schottentotten.modele.joueurs;

import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;

public class JoueurVirtuel extends Joueur {

    private Strategie strategie;

    public JoueurVirtuel(String n, Strategie stratInitiale) {
        super(n);
        this.strategie = stratInitiale;
    }

    public void setStrategie(Strategie s) {
        this.strategie = s;
    }

    public Strategie getStrategie() {
        return this.strategie;
    }

    @Override
    public void jouerTour(Partie p) throws SchottenTottenException {
        this.strategie.jouerTour(this, p);
    }
}