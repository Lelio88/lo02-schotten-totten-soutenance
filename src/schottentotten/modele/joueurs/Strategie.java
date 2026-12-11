package schottentotten.modele.joueurs;

import java.io.Serializable;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;

/**
 * Comportement d'un joueur virtuel : patron Stratégie.
 *
 * <p>Une stratégie joue un tour entier (poser une carte, revendiquer, piocher) en passant par la
 * {@link Partie}, qui applique les règles et prévient les vues. Elle est sérialisable pour être
 * sauvegardée avec le joueur qui la porte.</p>
 */
public interface Strategie extends Serializable {

    /**
     * Joue le tour d'un joueur virtuel.
     *
     * @param bot joueur virtuel qui joue
     * @param p partie en cours
     * @throws SchottenTottenException si un coup du tour échoue
     */
    void jouerTour(Joueur bot, Partie p) throws SchottenTottenException;
}
