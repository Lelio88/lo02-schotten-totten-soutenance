package schottentotten.modele.joueurs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import schottentotten.controleur.ControleurPartie;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.CarteEchange;
import schottentotten.modele.cartes.CartePillage;
import schottentotten.modele.cartes.CarteTactique;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.cartes.ModeCombat;
import schottentotten.modele.cartes.Ruse;
import schottentotten.modele.cartes.TroupeElite;
import schottentotten.modele.partie.EvenementPartie;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/**
 * Scénarios du tour d'un joueur humain : une partie par type de carte, avec une main imposée
 * et des réponses préparées, sans clavier.
 *
 * <p>Chaque test vérifie aussi que toutes les réponses préparées ont servi : une question de
 * plus ou de moins dans le tour fait échouer le test.</p>
 */
class ScenariosJoueurPhysiqueTest {

    /** Numéros de couleur proposés au joueur : VERT 0, MAUVE 1, BLEU 2, ROUGE 3, ORANGE 4. */
    private static final int ROUGE = 3;

    private JoueurPhysique humain;
    private Joueur bot;
    private Partie partie;

    private void demarrer(final EntreesSimulees entrees, final boolean tactique,
            final boolean extensions) throws Exception {
        humain = new JoueurPhysique("Humain", entrees);
        bot = new JoueurVirtuel("Bot", new StrategieOffensive());
        final ControleurPartie controleur = new ControleurPartie(Partie.getInstance());
        controleur.demarrer(humain, bot, tactique, extensions);
        partie = controleur.getPartie();
    }

    private void donnerMain(final Carte... cartes) {
        humain.getMain().clear();
        humain.getMain().addAll(List.of(cartes));
    }

    private static CarteClan clan(final Couleur couleur, final int force) {
        return new CarteClan(couleur + " " + force, couleur, force);
    }

    private Borne borne(final int numero) {
        return partie.getBornes().get(numero - 1);
    }

    /** Remplit un côté de borne avec trois cartes. */
    private void remplir(final int numero, final Joueur joueur, final Carte... cartes) {
        for (final Carte carte : cartes) {
            assertTrue(borne(numero).ajouterCarte(carte, joueur));
        }
    }

    private void jouer(final EntreesSimulees entrees) throws Exception {
        humain.jouerTour(partie);
        assertTrue(entrees.toutesLesReponsesOntServi(), "toutes les réponses doivent servir");
    }

    // ---------------------------------------------------------------- troupes d'élite

    @Test
    void unJokerSePoseAvecSaCouleurEtSaForce() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, ROUGE, 9);
        demarrer(entrees, false, false);
        final TroupeElite joker = new TroupeElite("Joker");
        donnerMain(joker);

        jouer(entrees);

        assertTrue(borne(1).getCartesJoueur(humain).contains(joker));
        assertEquals(Couleur.ROUGE, joker.getCouleur());
        assertEquals(9, joker.getForce());
        assertEquals(1, partie.nombreTactiquesJouees(humain));
    }

    @Test
    void unEspionNeDemandePasSaForce() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, ROUGE);
        demarrer(entrees, false, false);
        final TroupeElite espion = new TroupeElite("Espion");
        donnerMain(espion);

        jouer(entrees);

        assertTrue(borne(1).getCartesJoueur(humain).contains(espion));
        assertEquals(7, espion.getForce());
    }

    @Test
    void unPorteBouclierSePoseAvecUneForceDeUnATrois() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, ROUGE, 2);
        demarrer(entrees, false, false);
        final TroupeElite porteBouclier = new TroupeElite("Porte-Bouclier");
        donnerMain(porteBouclier);

        jouer(entrees);

        assertTrue(borne(1).getCartesJoueur(humain).contains(porteBouclier));
        assertEquals(2, porteBouclier.getForce());
    }

    @Test
    void uneForceInterditeAuPorteBouclierEstRefuseeSansPoserLaCarte() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, ROUGE, 5, -1);
        demarrer(entrees, false, false);
        final TroupeElite porteBouclier = new TroupeElite("Porte-Bouclier");
        donnerMain(porteBouclier);

        jouer(entrees);

        assertTrue(entrees.afficheUnMessageContenant("force entre 1 et 3"));
        assertTrue(borne(1).getCartesJoueur(humain).isEmpty());
        assertEquals(0, partie.nombreTactiquesJouees(humain));
    }

    @Test
    void uneCouleurInexistanteAfficheUnMessageClair() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 9, -1);
        demarrer(entrees, false, false);
        donnerMain(new TroupeElite("Espion"));

        jouer(entrees);

        assertTrue(entrees.afficheUnMessageContenant("La couleur doit être comprise entre 0 et 5."));
    }

    @Test
    void unSecondJokerDuMemeCoteEstRefuse() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 2, ROUGE, 5, -1);
        demarrer(entrees, false, false);
        final TroupeElite premier = new TroupeElite("Joker", Couleur.ROUGE, 9);
        remplir(1, humain, premier);
        final TroupeElite second = new TroupeElite("Joker");
        donnerMain(second);

        jouer(entrees);

        assertTrue(entrees.afficheUnMessageContenant("Coup refusé"));
        assertTrue(borne(2).getCartesJoueur(humain).isEmpty());
    }

    // ---------------------------------------------------------------- modes de combat

    @Test
    void colinMaillardSePoseAcoteDeLaBorne() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 2);
        demarrer(entrees, false, false);
        final ModeCombat colinMaillard = ModeCombat.colinMaillard();
        donnerMain(colinMaillard);

        jouer(entrees);

        assertSame(colinMaillard, borne(2).getModeCombat());
        assertTrue(colinMaillard.ignoreLesCombinaisons());
    }

    @Test
    void combatDeBoueAutoriseQuatreCartesParCote() throws Exception {
        final ModeCombat boue = ModeCombat.combatDeBoue();
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0);
        demarrer(entrees, false, false);
        donnerMain(boue, clan(Couleur.ROUGE, 1), clan(Couleur.BLEU, 2), clan(Couleur.VERT, 3),
                clan(Couleur.MAUVE, 4));

        humain.jouerTour(partie);
        for (int tour = 0; tour < 4; tour++) {
            humain.jouerTour(partie);
        }

        assertSame(boue, borne(1).getModeCombat());
        assertEquals(4, borne(1).getCartesJoueur(humain).size());
        assertTrue(entrees.toutesLesReponsesOntServi());
    }

    @Test
    void uneSecondeCarteTactiqueEstRefuseeQuandOnEnAJoueDavantage() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 0, 2, -1);
        demarrer(entrees, false, false);
        donnerMain(ModeCombat.colinMaillard());
        humain.jouerTour(partie);
        donnerMain(ModeCombat.combatDeBoue());

        humain.jouerTour(partie);

        assertTrue(entrees.afficheUnMessageContenant("plus de cartes Tactique"));
        assertNull(borne(2).getModeCombat());
        assertTrue(entrees.toutesLesReponsesOntServi());
    }

    // ---------------------------------------------------------------- ruses

    @Test
    void leChasseurDeTetePiocheTroisCartesPuisEnRemetDeux() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 0, 0, 1);
        demarrer(entrees, false, false);
        final int piocheAvant = partie.getPioche().getNombreCartes();
        donnerMain(new Ruse(Ruse.Type.CHASSEUR_DE_TETE), clan(Couleur.ROUGE, 1),
                clan(Couleur.BLEU, 2));

        jouer(entrees);

        // 3 cartes de départ - la ruse + 3 piochées - 2 remises + 1 piochée en fin de tour
        assertEquals(4, humain.getMain().size());
        // 3 piochées, 2 remises sous la pioche, 1 piochée en fin de tour
        assertEquals(piocheAvant - 2, partie.getPioche().getNombreCartes());
        assertEquals(1, partie.getDefausse().getCartes().size());
    }

    @Test
    void leChasseurDeTeteRedemandeLesCartesSiLeChoixEstInvalide() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 0, 0, 0, 0, 1);
        demarrer(entrees, false, false);
        donnerMain(new Ruse(Ruse.Type.CHASSEUR_DE_TETE), clan(Couleur.ROUGE, 1),
                clan(Couleur.BLEU, 2));

        jouer(entrees);

        assertTrue(entrees.afficheUnMessageContenant("Choix invalide, recommencez."));
        assertEquals(4, humain.getMain().size());
    }

    @Test
    void leChasseurDeTetePeutPiocherDansLaPiocheTactique() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 2, 2, 3, 1);
        demarrer(entrees, true, false);
        final int tactiquesAvant = partie.getPiocheTactique().getNombreCartes();
        donnerMain(new Ruse(Ruse.Type.CHASSEUR_DE_TETE), clan(Couleur.ROUGE, 1),
                clan(Couleur.BLEU, 2));

        jouer(entrees);

        assertEquals(4, humain.getMain().size());
        assertEquals(tactiquesAvant, partie.getPiocheTactique().getNombreCartes(),
                "deux cartes tirées puis remises sous la pioche Tactique");
    }

    @Test
    void leStrategeDeplaceUneCarteDeSonCoteVersUneAutreBorne() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 0, 2);
        demarrer(entrees, false, false);
        final CarteClan deplacee = clan(Couleur.ROUGE, 7);
        remplir(1, humain, deplacee);
        donnerMain(new Ruse(Ruse.Type.STRATEGE));

        jouer(entrees);

        assertFalse(borne(1).getCartesJoueur(humain).contains(deplacee));
        assertTrue(borne(2).getCartesJoueur(humain).contains(deplacee));
    }

    @Test
    void laBansheeDefausseUneCarteAdverse() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 0);
        demarrer(entrees, false, false);
        final CarteClan visee = clan(Couleur.VERT, 8);
        remplir(1, bot, visee);
        donnerMain(new Ruse(Ruse.Type.BANSHEE));

        jouer(entrees);

        assertTrue(borne(1).getCartesJoueur(bot).isEmpty());
        assertTrue(partie.getDefausse().getCartes().contains(visee));
    }

    @Test
    void leTraitreVoleUneCarteClanAdverse() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 0, 2);
        demarrer(entrees, false, false);
        final CarteClan volee = clan(Couleur.VERT, 8);
        remplir(1, bot, volee);
        donnerMain(new Ruse(Ruse.Type.TRAITRE));

        jouer(entrees);

        assertTrue(borne(1).getCartesJoueur(bot).isEmpty());
        assertTrue(borne(2).getCartesJoueur(humain).contains(volee));
    }

    @Test
    void uneCibleInexistanteDeLaBansheeAfficheUnMessageClair() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 5, -1);
        demarrer(entrees, false, false);
        remplir(1, bot, clan(Couleur.VERT, 8));
        donnerMain(new Ruse(Ruse.Type.BANSHEE));

        jouer(entrees);

        assertTrue(entrees.afficheUnMessageContenant("La carte adverse doit être comprise entre 0 et 0."));
    }

    // ---------------------------------------------------------------- extensions

    @Test
    void pillageFaitDefausserUneCarteALAdversaire() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1);
        demarrer(entrees, false, true);
        final int mainBotAvant = bot.getMain().size();
        donnerMain(new CartePillage(), clan(Couleur.ROUGE, 1));

        jouer(entrees);

        assertEquals(mainBotAvant - 1, bot.getMain().size());
        assertEquals(2, partie.getDefausse().getCartes().size());
    }

    @Test
    void echangeDonneUneCarteEtEnRecoitUneAuHasard() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1);
        demarrer(entrees, false, true);
        final List<Carte> mainBotAvant = new ArrayList<>(bot.getMain());
        donnerMain(new CarteEchange(), clan(Couleur.ROUGE, 1), clan(Couleur.BLEU, 2));

        jouer(entrees);

        assertEquals(mainBotAvant.size(), bot.getMain().size());
        final long recues = humain.getMain().stream().filter(mainBotAvant::contains).count();
        assertEquals(1, recues, "une carte de l'adversaire est arrivée dans la main");
    }

    // ---------------------------------------------------------------- pioche

    @Test
    void laVarianteTactiquePermetDeChoisirLaPiocheTactique() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 2);
        demarrer(entrees, true, false);
        final int tactiquesAvant = partie.getPiocheTactique().getNombreCartes();
        donnerMain(clan(Couleur.ROUGE, 1));

        jouer(entrees);

        assertTrue(humain.getMain().stream().anyMatch(c -> c instanceof CarteTactique));
        assertEquals(tactiquesAvant - 1, partie.getPiocheTactique().getNombreCartes());
    }

    @Test
    void laVarianteTactiquePermetDeChoisirLaPiocheClan() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1, 1);
        demarrer(entrees, true, false);
        final int clanAvant = partie.getPioche().getNombreCartes();
        donnerMain(clan(Couleur.ROUGE, 1));

        jouer(entrees);

        assertEquals(clanAvant - 1, partie.getPioche().getNombreCartes());
        assertTrue(humain.getMain().stream().noneMatch(c -> c instanceof CarteTactique));
    }

    @Test
    void passerSonTourNePiochePas() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1);
        demarrer(entrees, false, false);
        final int tailleAvant = humain.getMain().size();
        final int piocheAvant = partie.getPioche().getNombreCartes();

        jouer(entrees);

        assertEquals(tailleAvant, humain.getMain().size());
        assertEquals(piocheAvant, partie.getPioche().getNombreCartes());
    }

    @Test
    void laMainNeDepassePasSaTailleDeDepartApresPlusieursTours() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1, -1, 0, 1, -1);
        demarrer(entrees, false, false);
        final int tailleAvant = humain.getMain().size();

        humain.jouerTour(partie);
        humain.jouerTour(partie);
        humain.jouerTour(partie);
        humain.jouerTour(partie);

        assertEquals(tailleAvant, humain.getMain().size());
    }

    // ---------------------------------------------------------------- revendication

    @Test
    void unHumainRevendiqueUneBorneQuIlRemporte() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1, 1, 1);
        demarrer(entrees, false, false);
        remplir(1, humain, clan(Couleur.ROUGE, 9), clan(Couleur.ROUGE, 8), clan(Couleur.ROUGE, 7));
        remplir(1, bot, clan(Couleur.VERT, 1), clan(Couleur.MAUVE, 3), clan(Couleur.BLEU, 5));
        donnerMain();

        jouer(entrees);

        assertSame(humain, borne(1).getRevendiqueePar());
        assertTrue(entrees.afficheUnMessageContenant("Borne 1 revendiquée !"));
    }

    @Test
    void uneRevendicationPerdanteEstRefuseeEtLaBorneResteOuverte() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1, 1, 1);
        demarrer(entrees, false, false);
        remplir(1, humain, clan(Couleur.VERT, 1), clan(Couleur.MAUVE, 3), clan(Couleur.BLEU, 5));
        remplir(1, bot, clan(Couleur.ROUGE, 9), clan(Couleur.ROUGE, 8), clan(Couleur.ROUGE, 7));
        donnerMain();

        jouer(entrees);

        assertFalse(borne(1).estRevendiquee());
        assertTrue(entrees.afficheUnMessageContenant("Revendication refusée"));
    }

    @Test
    void refuserDeRevendiquerNeChangeRien() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1, 0);
        demarrer(entrees, false, false);
        remplir(1, humain, clan(Couleur.ROUGE, 9), clan(Couleur.ROUGE, 8), clan(Couleur.ROUGE, 7));
        remplir(1, bot, clan(Couleur.VERT, 1), clan(Couleur.MAUVE, 3), clan(Couleur.BLEU, 5));
        donnerMain();

        jouer(entrees);

        assertFalse(borne(1).estRevendiquee());
    }

    @Test
    void unNumeroDeBorneAReclamerHorsLimitesAfficheUnMessageClair() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1, 1, 12);
        demarrer(entrees, false, false);
        remplir(1, humain, clan(Couleur.ROUGE, 9), clan(Couleur.ROUGE, 8), clan(Couleur.ROUGE, 7));
        donnerMain();

        jouer(entrees);

        assertTrue(entrees.afficheUnMessageContenant("La borne doit être comprise entre 1 et 9."));
        assertFalse(borne(1).estRevendiquee());
    }

    // ---------------------------------------------------------------- victoire

    private void preparerBornesGagnantes(final int... numeros) {
        for (final int numero : numeros) {
            remplir(numero, humain, clan(Couleur.ROUGE, 9), clan(Couleur.ROUGE, 8),
                    clan(Couleur.ROUGE, 7));
            remplir(numero, bot, clan(Couleur.VERT, 1), clan(Couleur.MAUVE, 3),
                    clan(Couleur.BLEU, 5));
        }
    }

    private void revendiquerPourHumain(final int... numeros) throws Exception {
        for (final int numero : numeros) {
            assertTrue(partie.revendiquerBorne(borne(numero), humain));
        }
    }

    @Test
    void unHumainGagneAvecCinqBornes() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1, 1, 9);
        demarrer(entrees, false, false);
        preparerBornesGagnantes(1, 3, 5, 7, 9);
        revendiquerPourHumain(1, 3, 5, 7);
        assertNull(partie.getVainqueur());
        donnerMain();

        jouer(entrees);

        assertSame(humain, partie.getVainqueur());
    }

    @Test
    void unHumainGagneAvecTroisBornesAdjacentes() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1, 1, 4);
        demarrer(entrees, false, false);
        preparerBornesGagnantes(2, 3, 4);
        revendiquerPourHumain(2, 3);
        assertNull(partie.getVainqueur());
        donnerMain();

        jouer(entrees);

        assertSame(humain, partie.getVainqueur());
    }

    @Test
    void laFinDePartieEstAnnonceeAuxObservateurs() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1, 1, 4);
        demarrer(entrees, false, false);
        final AtomicBoolean terminee = new AtomicBoolean();
        final ControleurPartie controleur = new ControleurPartie(partie);
        controleur.ajouterObservateur((p, e) -> {
            if (e == EvenementPartie.PARTIE_TERMINEE) {
                terminee.set(true);
            }
        });
        preparerBornesGagnantes(2, 3, 4);
        revendiquerPourHumain(2, 3);
        donnerMain();

        controleur.jouerTour();

        assertTrue(terminee.get());
        assertNotNull(partie.getVainqueur());
    }
}
