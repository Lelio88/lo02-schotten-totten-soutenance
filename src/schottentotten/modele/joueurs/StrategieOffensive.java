package schottentotten.modele.joueurs;

import java.util.List;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.CarteTactique;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.cartes.TroupeElite;
import schottentotten.modele.exceptions.SchottenTottenException;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/**
 * Stratégie offensive : le bot attaque les bornes où l'adversaire a le plus de cartes avec sa carte la plus forte.
 */
public class StrategieOffensive implements Strategie {

    /**
     * Crée la stratégie.
     */
    public StrategieOffensive() {
        // aucun état : la stratégie se décide à chaque tour
    }

    @Override
    public void jouerTour(Joueur bot, Partie p) throws SchottenTottenException {
        Joueur adversaire = trouverAdversaire(bot, p);
        Borne borneCible = choisirBorneAdverse(bot, adversaire, p.getBornes());
        boolean aJoue = false;

        if (borneCible != null && !bot.getMain().isEmpty()) {
            Carte carteForte = choisirCartePlusForte(bot, p, borneCible);
            if (carteForte != null) {
                preparerSiTroupeElite(carteForte, borneCible, bot);
                p.poserCarte(bot, carteForte, borneCible);
                aJoue = true;
            }
        }

        for (Borne b : p.getBornes()) {
            if (!b.estRevendiquee() && b.estPleine(bot)) {
                try {
                    p.revendiquerBorne(b, bot);
                } catch (SchottenTottenException e) {
                    // la revendication est refusée : la borne reste ouverte, le bot continue
                }
            }
        }

        if (aJoue) {
            if (p.getPiocheTactique() != null && !p.getPiocheTactique().estVide()
                    && (p.getPioche().estVide() || Math.random() < 0.2)) {
                bot.piocher(p.getPiocheTactique());
            } else if (!p.getPioche().estVide()) {
                bot.piocher(p.getPioche());
            }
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

        if (ciblePrioritaire == null) {
            for (Borne b : bornes) {
                if (!b.estRevendiquee() && !b.estPleine(bot)) {
                    return b;
                }
            }
        }
        return ciblePrioritaire;
    }

    private Carte choisirCartePlusForte(Joueur bot, Partie p, Borne borne) {
        Carte meilleureCarte = null;
        int forceMax = -1;

        for (Carte c : bot.getMain()) {
            if (c instanceof CarteTactique
                    && (!(c instanceof TroupeElite) || !p.peutJouerTactique(bot))) {
                continue;
            }
            preparerSiTroupeElite(c, borne, bot);
            if (c.estJouableSurBorne(borne, bot)) {
                int force = 0;
                if (c instanceof CarteClan) {
                    force = ((CarteClan) c).getForce();
                } else if (c instanceof TroupeElite) {
                    force = 9;
                }

                if (force > forceMax) {
                    forceMax = force;
                    meilleureCarte = c;
                }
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

    private void preparerSiTroupeElite(Carte c, Borne borne, Joueur bot) {
        if (!(c instanceof TroupeElite)) {
            return;
        }
        TroupeElite te = (TroupeElite) c;
        Couleur couleurChoisie = Couleur.ROUGE;
        for (Carte pose : borne.getCartesJoueur(bot)) {
            if (pose instanceof CarteClan) {
                couleurChoisie = ((CarteClan) pose).getCouleur();
                break;
            }
        }
        te.setCouleur(couleurChoisie);
        if ("Joker".equalsIgnoreCase(te.getNom())) {
            te.setForce(TroupeElite.FORCE_MAX);
        } else if ("Porte-Bouclier".equalsIgnoreCase(te.getNom())) {
            te.setForce(TroupeElite.FORCE_MAX_PORTE_BOUCLIER);
        }
    }
}
