package schottentotten.modele.cartes;

import java.util.List;
import java.util.Random;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;

/**
 * Carte d'extension Échange : le lanceur donne une carte de sa main et reçoit une carte de
 * l'adversaire tirée au hasard.
 */
public class CarteEchange extends CarteExtension {

    /**
     * Crée une carte Échange.
     */
    public CarteEchange() {
        super("Echange");
    }

    @Override
    public void appliquerEffet(Partie partie, Joueur lanceur, Joueur adversaire) {
        List<Carte> mainLanceur = lanceur.getMain();
        List<Carte> mainAdverse = adversaire.getMain();

        if (mainLanceur.size() <= 1 || mainAdverse.isEmpty()) {
            return;
        }

        int index = 0;
        if (mainLanceur.get(0) == this) {
            index = 1;
        }

        Carte carteDonnee = mainLanceur.remove(index);
        int indexAdverse = new Random().nextInt(mainAdverse.size());
        Carte carteRecue = mainAdverse.remove(indexAdverse);

        mainLanceur.add(carteRecue);
        mainAdverse.add(carteDonnee);
    }
}
