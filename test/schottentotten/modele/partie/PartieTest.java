package schottentotten.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.exceptions.PiocheException;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.plateau.Borne;
import schottentotten.modele.plateau.Pioche;

/** Tests de {@link Partie}. */
class PartieTest {

    /** Joueur qui note ses tours et pioche sans dépendre de l'implémentation de {@link Joueur}. */
    private static final class JoueurDeTest extends Joueur {
        private int toursJoues;

        JoueurDeTest(final String nom) {
            super(nom);
        }

        @Override
        public void jouerTour(final Partie partie) {
            toursJoues++;
        }

        @Override
        public void piocher(final Pioche pioche) throws PiocheException {
            getMain().add(pioche.tirerCarte());
        }
    }

    private Partie partie;
    private JoueurDeTest alice;
    private JoueurDeTest bruno;

    @BeforeEach
    void initialiser() throws Exception {
        partie = Partie.getInstance();
        alice = new JoueurDeTest("Alice");
        bruno = new JoueurDeTest("Bruno");
        partie.initialiserPartie(alice, bruno);
    }

    @Test
    void getInstanceRendToujoursLaMemePartie() throws Exception {
        assertSame(Partie.getInstance(), Partie.getInstance());
    }

    @Test
    void initialiserCreeNeufBornesNumeroteesEtNonRevendiquees() throws Exception {
        assertEquals(Partie.NOMBRE_BORNES, partie.getBornes().size());
        for (int i = 0; i < Partie.NOMBRE_BORNES; i++) {
            assertEquals(i + 1, partie.getBornes().get(i).getNumero());
            assertFalse(partie.getBornes().get(i).estRevendiquee());
        }
    }

    @Test
    void initialiserDistribueSixCartesParJoueurEtGardeLeResteDansLaPioche() throws Exception {
        assertEquals(Partie.CARTES_EN_MAIN, alice.getMain().size());
        assertEquals(Partie.CARTES_EN_MAIN, bruno.getMain().size());
        assertEquals(54 - 2 * Partie.CARTES_EN_MAIN, partie.getPioche().getNombreCartes());
        assertTrue(partie.getDefausse().getCartes().isEmpty());
    }

    @Test
    void lesCinquanteQuatreCartesClanSontToutesDifferentes() throws Exception {
        final Set<String> cartes = new HashSet<>();
        alice.getMain().forEach(c -> cartes.add(c.getNom()));
        bruno.getMain().forEach(c -> cartes.add(c.getNom()));
        while (!partie.getPioche().estVide()) {
            cartes.add(partie.getPioche().tirerCarte().getNom());
        }

        assertEquals(Couleur.values().length * 9, cartes.size());
    }

    @Test
    void lePremierJoueurCommenceEtLesJoueursSontLesDeux() throws Exception {
        assertSame(alice, partie.getJoueurActuel());
        assertEquals(2, partie.getJoueurs().size());
    }

    @Test
    void changerJoueurAlterneLesDeuxJoueurs() throws Exception {
        partie.changerJoueur();
        assertSame(bruno, partie.getJoueurActuel());

        partie.changerJoueur();
        assertSame(alice, partie.getJoueurActuel());
    }

    @Test
    void jouerTourFaitJouerLeJoueurActuelPuisPasseLaMain() throws Exception {
        partie.jouerTour();

        assertEquals(1, alice.toursJoues);
        assertEquals(0, bruno.toursJoues);
        assertSame(bruno, partie.getJoueurActuel());
    }

    @Test
    void jouerTourNePasseLaMainQuSiLaPartieContinue() throws Exception {
        revendiquer(alice, 1, 2, 3);

        partie.jouerTour();

        assertSame(alice, partie.getJoueurActuel());
    }

    private void revendiquer(final Joueur joueur, final int... numeros)
            throws RevendicationInvalideException {
        for (final int numero : numeros) {
            partie.getBornes().get(numero - 1).revendiquer(joueur);
        }
    }

    @Test
    void uneNouvellePartieEstEnCours() throws Exception {
        assertFalse(partie.verifierFinPartie());
        assertNull(partie.getVainqueur());
    }

    @Test
    void troisBornesAdjacentesFontGagner() throws Exception {
        revendiquer(bruno, 4, 5, 6);

        assertTrue(partie.verifierFinPartie());
        assertSame(bruno, partie.getVainqueur());
    }

    @Test
    void cinqBornesNonAdjacentesFontGagner() throws Exception {
        revendiquer(alice, 1, 3, 5, 7, 9);

        assertTrue(partie.verifierFinPartie());
        assertSame(alice, partie.getVainqueur());
    }

    @Test
    void deuxBornesAdjacentesPlusUneIsoleeNeSuffisentPas() throws Exception {
        revendiquer(alice, 1, 2, 4);

        assertFalse(partie.verifierFinPartie());
    }

    @Test
    void troisBornesAdjacentesDeJoueursDifferentsNeSuffisentPas() throws Exception {
        revendiquer(alice, 1, 3);
        revendiquer(bruno, 2);

        assertFalse(partie.verifierFinPartie());
    }

    @Test
    void reinitialiserRepartDeZero() throws Exception {
        revendiquer(alice, 1, 2, 3);
        final JoueurDeTest claire = new JoueurDeTest("Claire");
        final JoueurDeTest denis = new JoueurDeTest("Denis");

        partie.initialiserPartie(claire, denis);

        assertFalse(partie.verifierFinPartie());
        assertSame(claire, partie.getJoueurActuel());
        assertEquals(Partie.CARTES_EN_MAIN, claire.getMain().size());
    }

    @Test
    void initialiserRefuseLesJoueursInvalides() throws Exception {
        assertThrows(NullPointerException.class, () -> partie.initialiserPartie(null, bruno));
        assertThrows(IllegalArgumentException.class, () -> partie.initialiserPartie(alice, alice));
        assertThrows(IllegalArgumentException.class, () -> partie.initialiserPartie(alice, bruno));
    }

    private void poser(final Borne borne, final Joueur joueur, final Couleur couleur,
            final int... forces) {
        for (final int force : forces) {
            borne.ajouterCarte(new CarteClan("test", couleur, force), joueur);
        }
    }

    @Test
    void revendiquerBorneAccepteUneFormationQueLAdversaireNePeutPasBattre() throws Exception {
        final Borne borne = partie.getBornes().get(0);
        poser(borne, alice, Couleur.ROUGE, 7, 8, 9);

        assertTrue(partie.revendiquerBorne(borne, alice));
        assertSame(alice, borne.getRevendiqueePar());
    }

    @Test
    void revendiquerBorneRefuseUneFormationQueLAdversairePeutEncoreBattre() throws Exception {
        final Borne borne = partie.getBornes().get(0);
        poser(borne, alice, Couleur.ROUGE, 1, 2, 4);

        assertFalse(partie.revendiquerBorne(borne, alice));
        assertFalse(borne.estRevendiquee());
    }

    @Test
    void revendiquerBorneRefuseUnJoueurEtranger() throws Exception {
        final Borne borne = partie.getBornes().get(0);
        final JoueurDeTest intrus = new JoueurDeTest("Intrus");

        assertThrows(IllegalArgumentException.class, () -> partie.revendiquerBorne(borne, intrus));
    }
}
