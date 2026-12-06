package schottentotten.modele.joueurs;

import java.util.List;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/**
 * Stratégie agressive : attaque les bornes adverses avec ses cartes fortes et revendique vite.
 */
public class StrategieOffensive implements Strategie {

    @Override
    public void jouerTour(Joueur bot, Partie p) throws SchottenTottenException {
        Joueur adversaire = trouverAdversaire(bot, p);
        Borne borneCible = choisirBorneAdverse(bot, adversaire, p.getBornes());

        if (borneCible != null && !bot.getMain().isEmpty()) {
            Carte carteForte = choisirCartePlusForte(bot, borneCible);
            p.poserCarte(bot, carteForte, borneCible);
        }

        // Tente de revendiquer dès que ses 3 cartes sont posées sur une borne
        for (Borne b : p.getBornes()) {
            if (!b.estRevendiquee() && b.estPleine(bot)) {
                try {
                    bot.revendiquerBorne(b);
                } catch (RevendicationInvalideException e) {
                    // La borne n'est pas encore gagnable : le bot continue sans planter
                }
            }
        }

        if (!p.getPioche().estVide()) {
            bot.piocher(p.getPioche());
        }
    }

    private Borne choisirBorneAdverse(Joueur bot, Joueur adversaire, List<Borne> bornes) {
        Borne ciblePrioritaire = null;
        int maxCartesAdversaire = 0;

        for (Borne b : bornes) {
            if (!b.estRevendiquee() && !b.estPleine(bot)) {
                int nbAdverse = (adversaire != null) ? b.getCartesJoueur(adversaire).size() : 0;
                if (nbAdverse > maxCartesAdversaire) {
                    maxCartesAdversaire = nbAdverse;
                    ciblePrioritaire = b;
                }
            }
        }

        // Si l'adversaire n'a encore joué nulle part, on prend la première borne libre
        if (ciblePrioritaire == null) {
            for (Borne b : bornes) {
                if (!b.estRevendiquee() && !b.estPleine(bot)) {
                    return b;
                }
            }
        }
        return ciblePrioritaire;
    }

    private Carte choisirCartePlusForte(Joueur bot, Borne borne) {
        Carte meilleureCarte = bot.getMain().get(0);
        int forceMax = -1;

        for (Carte c : bot.getMain()) {
            if (!c.estJouableSurBorne(borne, bot)) {
                continue;
            }
            int force = (c instanceof CarteClan) ? ((CarteClan) c).getForce() : 0;
            if (force > forceMax) {
                forceMax = force;
                meilleureCarte = c;
            }
        }
        return meilleureCarte;
    }

    private Joueur trouverAdversaire(Joueur bot, Partie p) {
        for (Joueur j : p.getJoueurs()) {
            if (j != bot) {
                return j;
            }
        }
        return null;
    }
}