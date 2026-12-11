package schottentotten.modele.joueurs;

import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;

/**
 * Joueur contrôlé par l'ordinateur : il délègue le choix de ses coups à une {@link Strategie}.
 */
public class JoueurVirtuel extends Joueur {

    /** Stratégie qui décide des coups du joueur. */
    private Strategie strategie;

    /**
     * Crée un joueur virtuel.
     *
     * @param n             nom du joueur
     * @param stratInitiale stratégie suivie au départ
     */
    public JoueurVirtuel(String n, Strategie stratInitiale) {
        super(n);
        this.strategie = stratInitiale;
    }

    /**
     * Change la stratégie du joueur.
     *
     * @param s nouvelle stratégie
     */
    public void setStrategie(Strategie s) {
        this.strategie = s;
    }

    /**
     * Donne la stratégie du joueur.
     *
     * @return la stratégie actuelle
     */
    public Strategie getStrategie() {
        return this.strategie;
    }

    @Override
    public void jouerTour(Partie p) throws SchottenTottenException {
        this.strategie.jouerTour(this, p);
    }
}