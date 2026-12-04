package schottentotten.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.exceptions.CoupInvalideException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.EvenementPartie;
import schottentotten.modele.partie.ObservateurPartie;
import schottentotten.modele.partie.Partie;
import schottentotten.modele.plateau.Borne;

/** Tests de {@link ControleurPartie}. */
class ControleurPartieTest {

    /** Joueur qui ne fait rien pendant son tour. */
    private static final class JoueurDeTest extends Joueur {
        JoueurDeTest(final String nom) {
            super(nom);
        }

        @Override
        public void jouerTour(final Partie partie) {
            // Aucun coup : le contrôleur est testé à travers ses propres actions.
        }
    }

    private ControleurPartie controleur;
    private Joueur alice;
    private Joueur bruno;
    private List<EvenementPartie> recus;
    private ObservateurPartie observateur;

    @BeforeEach
    void initialiser() throws Exception {
        controleur = new ControleurPartie(Partie.getInstance());
        alice = new JoueurDeTest("Alice");
        bruno = new JoueurDeTest("Bruno");
        recus = new ArrayList<>();
        observateur = (partie, evenement) -> recus.add(evenement);
        controleur.ajouterObservateur(observateur);
        controleur.demarrer(alice, bruno);
    }

    @AfterEach
    void nettoyer() {
        controleur.retirerObservateur(observateur);
    }

    @Test
    void demarrerInitialiseLaPartieEtPrevientLesVues() {
        assertSame(alice, controleur.getPartie().getJoueurActuel());
        assertEquals(List.of(EvenementPartie.PARTIE_INITIALISEE), recus);
    }

    @Test
    void poserCartePlaceLaCarteDuJoueurSurLaBorne() throws Exception {
        final Carte carte = alice.getMain().get(0);
        final Borne borne = controleur.getPartie().getBornes().get(2);

        controleur.poserCarte(alice, carte, borne);

        assertEquals(List.of(carte), borne.getCartesJoueur(alice));
        assertFalse(alice.getMain().contains(carte));
        assertEquals(EvenementPartie.CARTE_POSEE, recus.get(recus.size() - 1));
    }

    @Test
    void poserCarteRefuseUneCarteQueLeJoueurNaPasEnMain() {
        final Carte etrangere = new CarteClan("etrangere", Couleur.ROUGE, 5);
        final Borne borne = controleur.getPartie().getBornes().get(0);

        assertThrows(CoupInvalideException.class,
                () -> controleur.poserCarte(alice, etrangere, borne));
        assertEquals(List.of(EvenementPartie.PARTIE_INITIALISEE), recus);
    }

    @Test
    void revendiquerAttribueLaBorneQuandLesReglesLePermettent() throws Exception {
        final Borne borne = controleur.getPartie().getBornes().get(0);
        for (int force = 7; force <= 9; force++) {
            borne.ajouterCarte(new CarteClan("a", Couleur.ROUGE, force), alice);
        }
        for (int force = 1; force <= 3; force++) {
            borne.ajouterCarte(new CarteClan("b", Couleur.BLEU, force), bruno);
        }

        assertTrue(controleur.revendiquer(alice, borne));

        assertSame(alice, borne.getRevendiqueePar());
        assertEquals(EvenementPartie.BORNE_REVENDIQUEE, recus.get(recus.size() - 1));
    }

    @Test
    void revendiquerRefuseUneBorneVideSansToucherLaBorne() throws Exception {
        final Borne borne = controleur.getPartie().getBornes().get(0);

        assertFalse(controleur.revendiquer(alice, borne));

        assertFalse(borne.estRevendiquee());
    }

    @Test
    void jouerTourFaitAvancerLaPartie() throws Exception {
        controleur.jouerTour();

        assertSame(bruno, controleur.getPartie().getJoueurActuel());
        assertEquals(EvenementPartie.TOUR_TERMINE, recus.get(recus.size() - 1));
    }

    @Test
    void refuseUnModeleAbsent() {
        assertThrows(NullPointerException.class, () -> new ControleurPartie(null));
    }
}
