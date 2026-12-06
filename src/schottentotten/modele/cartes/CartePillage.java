package schottentotten.modele.cartes;
import java.util.List;
import java.util.Random;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;

public class CartePillage extends CarteExtension {

    
    public CartePillage() {
        super("Pillage");
    }

    @Override
    public void appliquerEffet(Partie partie, Joueur lanceur, Joueur adversaire) throws SchottenTottenException {
        List<Carte> mainAdverse = adversaire.getMain();
        if (!mainAdverse.isEmpty()) {
            int index = new Random().nextInt(mainAdverse.size());
            Carte carteDefaussee = mainAdverse.remove(index);
            partie.getDefausse().defausser(carteDefaussee);
            System.out.println(lanceur.getNom() + " utilise Pillage et défausse une carte de "+ adversaire.getNom());
        }
    }
}