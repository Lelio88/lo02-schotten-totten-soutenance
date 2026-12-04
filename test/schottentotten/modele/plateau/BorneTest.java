package schottentotten.modele.plateau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;

/** Tests de {@link Borne}. */
class BorneTest {

    /** Joueur minimal, suffisant pour distinguer les deux côtés d'une borne. */
    private static final class JoueurDeTest extends Joueur {
        JoueurDeTest(final String nom) {
            super(nom);
        }

        @Override
        public void jouerTour(final Partie partie) {
            // Sans effet : ces tests ne jouent pas de tour.
        }
    }

    private Borne borne;
    private Joueur alice;
    private Joueur bruno;

    @BeforeEach
    void creerBorne() throws Exception {
        borne = new Borne(4);
        alice = new JoueurDeTest("Alice");
        bruno = new JoueurDeTest("Bruno");
    }

    private static Carte carte(final int force) {
        return new CarteClan("test", Couleur.ROUGE, force);
    }

    private void remplir(final Joueur joueur) {
        borne.ajouterCarte(carte(1), joueur);
        borne.ajouterCarte(carte(2), joueur);
        borne.ajouterCarte(carte(3), joueur);
    }

    @Test
    void uneBorneNeuveEstVideEtNonRevendiquee() throws Exception {
        assertEquals(4, borne.getNumero());
        assertNull(borne.getRevendiqueePar());
        assertFalse(borne.estRevendiquee());
        assertFalse(borne.estPleine(alice));
        assertTrue(borne.getCartesJoueur(alice).isEmpty());
        assertNull(borne.getPremierJoueurComplet());
    }

    @Test
    void ajouterCartePoseLaCarteDuCoteDuJoueurDansLOrdre() throws Exception {
        final Carte premiere = carte(5);
        final Carte seconde = carte(7);

        assertTrue(borne.ajouterCarte(premiere, alice));
        assertTrue(borne.ajouterCarte(seconde, alice));

        final List<Carte> cartes = borne.getCartesJoueur(alice);
        assertEquals(2, cartes.size());
        assertSame(premiere, cartes.get(0));
        assertSame(seconde, cartes.get(1));
        assertTrue(borne.getCartesJoueur(bruno).isEmpty());
    }

    @Test
    void uneBorneEstPleineApresTroisCartesEtRefuseLaQuatrieme() throws Exception {
        remplir(alice);

        assertTrue(borne.estPleine(alice));
        assertFalse(borne.estPleine(bruno));
        assertFalse(borne.ajouterCarte(carte(9), alice));
        assertEquals(Borne.CARTES_PAR_COTE, borne.getCartesJoueur(alice).size());
    }

    @Test
    void lePremierJoueurAAvoirPoseTroisCartesEstMemorise() throws Exception {
        remplir(bruno);
        remplir(alice);

        assertSame(bruno, borne.getPremierJoueurComplet());
    }

    @Test
    void revendiquerMemoriseLeJoueur() throws Exception {
        borne.revendiquer(alice);

        assertTrue(borne.estRevendiquee());
        assertSame(alice, borne.getRevendiqueePar());
    }

    @Test
    void uneBorneDejaRevendiqueeNeLEstPasDeNouveau() throws Exception {
        borne.revendiquer(alice);

        assertThrows(RevendicationInvalideException.class, () -> borne.revendiquer(bruno));
        assertSame(alice, borne.getRevendiqueePar());
    }

    @Test
    void onNePoseAucuneCarteSurUneBorneRevendiquee() throws Exception {
        borne.revendiquer(alice);

        assertFalse(borne.ajouterCarte(carte(6), bruno));
        assertTrue(borne.getCartesJoueur(bruno).isEmpty());
    }

    @Test
    void laListeDesCartesEstEnLectureSeule() throws Exception {
        borne.ajouterCarte(carte(2), alice);

        final List<Carte> cartes = borne.getCartesJoueur(alice);

        assertThrows(UnsupportedOperationException.class, cartes::clear);
    }

    @Test
    void lesArgumentsNulsSontRefuses() throws Exception {
        assertThrows(NullPointerException.class, () -> borne.ajouterCarte(null, alice));
        assertThrows(NullPointerException.class, () -> borne.ajouterCarte(carte(1), null));
        assertThrows(NullPointerException.class, () -> borne.revendiquer(null));
        assertThrows(NullPointerException.class, () -> borne.getCartesJoueur(null));
        assertThrows(NullPointerException.class, () -> borne.estPleine(null));
    }

    @Test
    void unNumeroDeBorneNonPositifEstRefuse() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> new Borne(0));
    }
}
