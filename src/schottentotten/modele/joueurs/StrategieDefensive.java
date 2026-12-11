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
 * Stratégie défensive : le bot renforce la borne où il a le plus de cartes avec la carte qui
 * s'accorde le mieux à sa formation.
 */
public class StrategieDefensive implements Strategie {

    /**
     * Crée la stratégie.
     */
    public StrategieDefensive() {
        // aucun état : la stratégie se décide à chaque tour
    }

    @Override
    public void jouerTour(Joueur bot, Partie p) throws SchottenTottenException {
        Borne borneCible = choisirBorneEngagee(bot, p.getBornes());
        boolean aJoue = false;

        if (borneCible != null && !bot.getMain().isEmpty()) {
            Carte carteChoisie = choisirCarteSynergie(bot, p, borneCible);
            if (carteChoisie != null) {
                preparerSiTroupeElite(carteChoisie, borneCible, bot);
                p.poserCarte(bot, carteChoisie, borneCible);
                aJoue = true;
            }
        }

        Joueur adversaire = trouverAdversaire(bot, p);
        for (Borne b : p.getBornes()) {
            if (!b.estRevendiquee() && b.estPleine(bot) && adversaire != null && b.estPleine(adversaire)) {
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

        if (meilleureBorne == null) {
            for (Borne b : bornes) {
                if (!b.estRevendiquee() && !b.estPleine(bot)) {
                    return b;
                }
            }
        }
        return meilleureBorne;
    }

    private Carte choisirCarteSynergie(Joueur bot, Partie p, Borne borne) {
        List<Carte> cartesPosees = borne.getCartesJoueur(bot);
        Carte meilleureCarte = null;
        int meilleurScore = -1;

        for (Carte c : bot.getMain()) {
            if (c instanceof CarteTactique
                    && (!(c instanceof TroupeElite) || !p.peutJouerTactique(bot))) {
                continue;
            }
            preparerSiTroupeElite(c, borne, bot);
            if (c.estJouableSurBorne(borne, bot)) {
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
                } else if (c instanceof TroupeElite) {
                    score = 8;
                }

                if (score > meilleurScore) {
                    meilleurScore = score;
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