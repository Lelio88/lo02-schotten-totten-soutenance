package schottentotten.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.CarteEchange;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.cartes.ModeCombat;
import schottentotten.modele.cartes.Ruse;
import schottentotten.modele.cartes.TroupeElite;
import schottentotten.modele.exceptions.CoupInvalideException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.plateau.Borne;

/** Tests de la variante tactique de {@link Partie} : pioches, limite de cartes et ruses. */
class VarianteTactiqueTest {

    /** Joueur qui ne fait rien pendant son tour. */
    private static final class JoueurDeTest extends Joueur {
        JoueurDeTest(final String nom) {
            super(nom);
        }

        @Override
        public void jouerTour(final Partie partie) {
            // Aucun coup : les cartes sont jouées directement par les tests.
        }
    }

    private Partie partie;
    private Joueur alice;
    private Joueur bruno;

    @BeforeEach
    void initialiser() throws Exception {
        partie = Partie.getInstance();
        alice = new JoueurDeTest("Alice");
        bruno = new JoueurDeTest("Bruno");
        partie.initialiserPartie(alice, bruno, true);
    }

    private Borne borne(final int indice) {
        return partie.getBornes().get(indice);
    }

    private <T extends Carte> T enMain(final Joueur joueur, final T carte) {
        joueur.getMain().add(carte);
        return carte;
    }

    @Test
    void uneCarteEchangePermuteUneCarteDesDeuxMains() throws Exception {
        alice.getMain().clear();
        bruno.getMain().clear();
        final CarteEchange echange = enMain(alice, new CarteEchange());
        final CarteClan carteAlice = enMain(alice, new CarteClan("Alice", Couleur.ROUGE, 7));
        final CarteClan carteBruno = enMain(bruno, new CarteClan("Bruno", Couleur.BLEU, 4));

        partie.poserCarte(alice, echange, borne(0));

        assertFalse(alice.getMain().contains(echange));
        assertFalse(alice.getMain().contains(carteAlice));
        assertTrue(alice.getMain().contains(carteBruno));
        assertFalse(bruno.getMain().contains(carteBruno));
        assertTrue(bruno.getMain().contains(carteAlice));
        assertTrue(partie.getDefausse().getCartes().contains(echange));
    }

    @Test
    void lavarianteDistribueSeptCartesEtCreeLaPiocheTactique() {
        assertEquals(Partie.CARTES_EN_MAIN_TACTIQUE, alice.getMain().size());
        assertEquals(Partie.CARTES_EN_MAIN_TACTIQUE, bruno.getMain().size());
        assertEquals(10, partie.getPiocheTactique().getNombreCartes());
    }

    @Test
    void sansLaVarianteLaPiocheTactiqueEstVide() throws Exception {
        partie.initialiserPartie(new JoueurDeTest("C"), new JoueurDeTest("D"));

        assertTrue(partie.getPiocheTactique().estVide());
    }

    @Test
    void uneTroupeEliteSePoseCommeUneCarteClan() throws Exception {
        final TroupeElite joker = enMain(alice, new TroupeElite("Joker", Couleur.ROUGE, 5));

        partie.poserCarte(alice, joker, borne(0));

        assertEquals(List.of(joker), borne(0).getCartesJoueur(alice));
        assertEquals(1, partie.nombreTactiquesJouees(alice));
    }

    @Test
    void unModeDeCombatSAttacheALaBorneSansPrendreDePlace() throws Exception {
        final ModeCombat boue = enMain(alice, ModeCombat.combatDeBoue());

        partie.poserCarte(alice, boue, borne(2));

        assertSame(boue, borne(2).getModeCombat());
        assertFalse(alice.getMain().contains(boue));
        assertTrue(borne(2).getCartesJoueur(alice).isEmpty());
    }

    @Test
    void unJoueurNePeutPasJouerDeuxTactiquesDeSuiteSansReponse() throws Exception {
        partie.poserCarte(alice, enMain(alice, ModeCombat.colinMaillard()), borne(0));

        assertThrows(CoupInvalideException.class, () -> partie.poserCarte(
                alice, enMain(alice, ModeCombat.combatDeBoue()), borne(1)));
        assertEquals(1, partie.nombreTactiquesJouees(alice));
    }

    @Test
    void ladversaireQuiAJoueUneTactiqueRedonneLaMain() throws Exception {
        partie.poserCarte(alice, enMain(alice, ModeCombat.colinMaillard()), borne(0));
        partie.poserCarte(bruno, enMain(bruno, ModeCombat.combatDeBoue()), borne(1));

        partie.poserCarte(alice, enMain(alice, new TroupeElite("Joker", Couleur.BLEU, 2)),
                borne(2));

        assertEquals(2, partie.nombreTactiquesJouees(alice));
    }

    @Test
    void laBansheeDefausseUneCarteDeLAdversaire() throws Exception {
        final CarteClan visee = new CarteClan("v", Couleur.BLEU, 4);
        borne(0).ajouterCarte(visee, bruno);
        final Ruse banshee = enMain(alice, new Ruse(Ruse.Type.BANSHEE));
        banshee.viser(visee, null);

        partie.poserCarte(alice, banshee, borne(0));

        assertTrue(borne(0).getCartesJoueur(bruno).isEmpty());
        assertTrue(partie.getDefausse().getCartes().contains(visee));
        assertTrue(partie.getDefausse().getCartes().contains(banshee));
        assertFalse(alice.getMain().contains(banshee));
    }

    @Test
    void leStrategeDeplaceUneCarteDeSonCote() throws Exception {
        final CarteClan mienne = new CarteClan("m", Couleur.ROUGE, 6);
        borne(0).ajouterCarte(mienne, alice);
        final Ruse stratege = enMain(alice, new Ruse(Ruse.Type.STRATEGE));
        stratege.viser(mienne, borne(4));

        partie.poserCarte(alice, stratege, borne(0));

        assertTrue(borne(0).getCartesJoueur(alice).isEmpty());
        assertEquals(List.of(mienne), borne(4).getCartesJoueur(alice));
    }

    @Test
    void leTraitrePrendUneCarteClanAdverseEtLaPoseDeSonCote() throws Exception {
        final CarteClan prise = new CarteClan("p", Couleur.BLEU, 8);
        borne(1).ajouterCarte(prise, bruno);
        final Ruse traitre = enMain(alice, new Ruse(Ruse.Type.TRAITRE));
        traitre.viser(prise, borne(3));

        partie.poserCarte(alice, traitre, borne(1));

        assertTrue(borne(1).getCartesJoueur(bruno).isEmpty());
        assertEquals(List.of(prise), borne(3).getCartesJoueur(alice));
    }

    @Test
    void leTraitreRefuseUneCarteTactique() throws Exception {
        final TroupeElite elite = new TroupeElite("Joker", Couleur.BLEU, 3);
        borne(1).ajouterCarte(elite, bruno);
        final Ruse traitre = enMain(alice, new Ruse(Ruse.Type.TRAITRE));
        traitre.viser(elite, borne(3));

        assertThrows(CoupInvalideException.class, () -> partie.poserCarte(alice, traitre, borne(1)));
        assertTrue(alice.getMain().contains(traitre));
    }

    @Test
    void laBansheeRefuseUneBorneRevendiquee() throws Exception {
        final CarteClan visee = new CarteClan("v", Couleur.BLEU, 4);
        borne(0).ajouterCarte(visee, bruno);
        borne(0).revendiquer(bruno);
        final Ruse banshee = enMain(alice, new Ruse(Ruse.Type.BANSHEE));
        banshee.viser(visee, null);

        assertThrows(CoupInvalideException.class, () -> partie.poserCarte(alice, banshee, borne(0)));
    }

    @Test
    void leChasseurDeTetePiochePuisRemetDeuxCartes() throws Exception {
        final Ruse chasseur = enMain(alice, new Ruse(Ruse.Type.CHASSEUR_DE_TETE));
        chasseur.choisirPioches(1);
        final int clanAvant = partie.getPioche().getNombreCartes();

        partie.poserCarte(alice, chasseur, borne(0));

        assertEquals(clanAvant - 2, partie.getPioche().getNombreCartes());
        assertEquals(9, partie.getPiocheTactique().getNombreCartes());
        assertEquals(Partie.CARTES_EN_MAIN_TACTIQUE + 3, alice.getMain().size());

        final List<Carte> remises = List.of(alice.getMain().get(0), alice.getMain().get(1));
        chasseur.remettre(partie, remises);

        assertEquals(Partie.CARTES_EN_MAIN_TACTIQUE + 1, alice.getMain().size());
        assertEquals(clanAvant, partie.getPioche().getNombreCartes());
    }

    @Test
    void leChasseurRefuseDeRemettreUneCarteQuiNEstPasEnMain() throws Exception {
        final Ruse chasseur = new Ruse(Ruse.Type.CHASSEUR_DE_TETE);
        final List<Carte> etrangeres = List.of(new CarteClan("x", Couleur.JAUNE, 1),
                new CarteClan("y", Couleur.JAUNE, 2));

        assertThrows(CoupInvalideException.class, () -> chasseur.remettre(partie, etrangeres));
    }

    @Test
    void lesChoixDePiochesInvalidesSontRefuses() {
        final Ruse chasseur = new Ruse(Ruse.Type.CHASSEUR_DE_TETE);

        assertThrows(IllegalArgumentException.class, () -> chasseur.choisirPioches(4));
    }
}
