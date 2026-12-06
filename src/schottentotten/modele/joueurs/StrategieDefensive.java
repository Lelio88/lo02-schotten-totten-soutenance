package schottentotten.modele.joueurs;

import java.util.List;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/**
 * Stratégie prudente : renforce les bornes déjà entamées et ne revendique qu'à coup sûr.
 */
public class StrategieDefensive implements Strategie {

    @Override
    public void jouerTour(Joueur bot, Partie p) throws SchottenTottenException {
        Borne borneCible = choisirBorneEngagee(bot, p.getBornes());

        if (borneCible != null && !bot.getMain().isEmpty()) {
            Carte carteChoisie = choisirCarteSynergie(bot, borneCible);
            p.poserCarte(bot, carteChoisie, borneCible);
        }

        Joueur adversaire = trouverAdversaire(bot, p);
        for (Borne b : p.getBornes()) {
            if (!b.estRevendiquee() && b.estPleine(bot) && adversaire != null && b.estPleine(adversaire)) {
                if (b.evaluerGagnant() == bot) {
                    bot.revendiquerBorne(b);
                }
            }
        }

        if (!p.getPioche().estVide()) {
            bot.piocher(p.getPioche());
        }
    }

    private Borne choisirBorneEngagee(Joueur bot, List<Borne> bornes) {
        Borne meilleureBorne = null;
        int maxCartesBot = 0;

        for (Borne b : bornes) {
            if (!b.estRevendiquee() && !b.estPleine(bot)) {
                int nbCartes = b.getCartesJoueur(bot).size();
                if (nbCartes > maxCartesBot) {
                    maxCartesBot = nbCartes;
                    meilleureBorne = b;
                }
            }
        }

        // Si aucune borne n'est encore entamée, on prend la première disponible
        if (meilleureBorne == null) {
            for (Borne b : bornes) {
                if (!b.estRevendiquee() && !b.estPleine(bot)) {
                    return b;
                }
            }
        }
        return meilleureBorne;
    }

    private Carte choisirCarteSynergie(Joueur bot, Borne borne) {
        List<Carte> cartesPosees = borne.getCartesJoueur(bot);
        Carte meilleureCarte = bot.getMain().get(0);
        int meilleurScore = -1;

        for (Carte c : bot.getMain()) {
            if (!c.estJouableSurBorne(borne, bot)) {
                continue;
            }
            int score = 0;
            if (c instanceof CarteClan) {
                CarteClan clanMain = (CarteClan) c;
                score = clanMain.getForce();
                for (Carte pose : cartesPosees) {
                    if (pose instanceof CarteClan) {
                        CarteClan clanPose = (CarteClan) pose;
                        if (clanMain.getCouleur() == clanPose.getCouleur()
                                || clanMain.getForce() == clanPose.getForce()) {
                            score += 10;
                        }
                    }
                }
            }
            if (score > meilleurScore) {
                meilleurScore = score;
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