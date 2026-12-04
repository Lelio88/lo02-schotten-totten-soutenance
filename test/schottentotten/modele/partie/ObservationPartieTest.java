package schottentotten.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.plateau.Borne;

/** Tests de l'observation de {@link Partie} par les vues. */
class ObservationPartieTest {

    /** Joueur qui ne fait rien pendant son tour. */
    private static final class JoueurDeTest extends Joueur {
        JoueurDeTest(final String nom) {
            super(nom);
        }

        @Override
        public void jouerTour(final Partie partie) {
            // Aucun coup : seules les notifications de la partie sont observées.
        }
    }

    /** Observateur qui retient les événements reçus, dans l'ordre. */
    private static final class Espion implements ObservateurPartie {
        private final List<EvenementPartie> recus = new ArrayList<>();

        @Override
        public void miseAJour(final Partie partie, final EvenementPartie evenement) {
            recus.add(evenement);
        }
    }

    private Partie partie;
    private Joueur alice;
    private Joueur bruno;
    private Espion espion;

    @BeforeEach
    void initialiser() {
        partie = Partie.getInstance();
        alice = new JoueurDeTest("Alice");
        bruno = new JoueurDeTest("Bruno");
        espion = new Espion();
        partie.ajouterObservateur(espion);
    }

    @AfterEach
    void nettoyer() {
        partie.retirerObservateur(espion);
    }

    @Test
    void initialiserPartieNotifieLaCreationDeLaPartie() throws Exception {
        partie.initialiserPartie(alice, bruno);

        assertEquals(List.of(EvenementPartie.PARTIE_INITIALISEE), espion.recus);
    }

    @Test
    void jouerTourNotifieLaFinDuTourQuandLaPartieContinue() throws Exception {
        partie.initialiserPartie(alice, bruno);
        espion.recus.clear();

        partie.jouerTour();

        assertEquals(List.of(EvenementPartie.TOUR_TERMINE), espion.recus);
    }

    @Test
    void jouerTourNotifieLaFinDePartieQuandUnJoueurGagne() throws Exception {
        partie.initialiserPartie(alice, bruno);
        for (int i = 0; i < Partie.BORNES_POUR_GAGNER; i++) {
            partie.getBornes().get(i).revendiquer(alice);
        }
        espion.recus.clear();

        partie.jouerTour();

        assertEquals(List.of(EvenementPartie.PARTIE_TERMINEE), espion.recus);
    }

    @Test
    void poserCarteNotifieLaCartePoseeEtLaPlaceSurLaBorne() throws Exception {
        partie.initialiserPartie(alice, bruno);
        final Carte carte = new CarteClan("test", Couleur.ROUGE, 5);
        alice.getMain().add(carte);
        final Borne borne = partie.getBornes().get(0);
        espion.recus.clear();

        partie.poserCarte(alice, carte, borne);

        assertEquals(List.of(carte), borne.getCartesJoueur(alice));
        assertEquals(List.of(EvenementPartie.CARTE_POSEE), espion.recus);
    }

    @Test
    void revendiquerBorneNotifieSeulementQuandElleEstAttribuee() throws Exception {
        partie.initialiserPartie(alice, bruno);
        final Borne borne = partie.getBornes().get(0);
        espion.recus.clear();

        partie.revendiquerBorne(borne, alice);

        assertEquals(List.of(), espion.recus);
    }

    @Test
    void revendiquerBorneAccepteeLaBorneRevendiquee() throws Exception {
        partie.initialiserPartie(alice, bruno);
        final Borne borne = partie.getBornes().get(0);
        for (int force = 7; force <= 9; force++) {
            borne.ajouterCarte(new CarteClan("a", Couleur.ROUGE, force), alice);
        }
        for (int force = 1; force <= 3; force++) {
            borne.ajouterCarte(new CarteClan("b", Couleur.BLEU, force), bruno);
        }
        espion.recus.clear();

        final boolean attribuee = partie.revendiquerBorne(borne, alice);

        assertEquals(true, attribuee);
        assertEquals(List.of(EvenementPartie.BORNE_REVENDIQUEE), espion.recus);
    }

    @Test
    void unObservateurRetireNeRecoitPlusRien() throws Exception {
        partie.retirerObservateur(espion);

        partie.initialiserPartie(alice, bruno);

        assertEquals(List.of(), espion.recus);
    }

    @Test
    void refuseUnObservateurAbsent() {
        assertThrows(NullPointerException.class, () -> partie.ajouterObservateur(null));
    }
}
