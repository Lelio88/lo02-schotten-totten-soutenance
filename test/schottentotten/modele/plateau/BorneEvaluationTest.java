package schottentotten.modele.plateau;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.exceptions.RevendicationInvalideException;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.partie.Partie;

/** Tests de {@link Borne#evaluerGagnant()}. */
class BorneEvaluationTest {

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
        borne = new Borne(1);
        alice = new JoueurDeTest("Alice");
        bruno = new JoueurDeTest("Bruno");
    }

    private void poser(final Joueur joueur, final Couleur couleur, final int... forces) {
        for (final int force : forces) {
            borne.ajouterCarte(new CarteClan("test", couleur, force), joueur);
        }
    }

    @Test
    void laCombinaisonLaPlusForteGagne() throws Exception {
        poser(alice, Couleur.ROUGE, 3, 4, 5);
        borne.ajouterCarte(new CarteClan("test", Couleur.BLEU, 9), bruno);
        borne.ajouterCarte(new CarteClan("test", Couleur.VERT, 1), bruno);
        borne.ajouterCarte(new CarteClan("test", Couleur.ROUGE, 2), bruno);

        assertSame(alice, borne.evaluerGagnant());
    }

    @Test
    void aCombinaisonEgaleLaSommeLaPlusGrandeGagne() throws Exception {
        poser(alice, Couleur.ROUGE, 1, 3, 5);
        poser(bruno, Couleur.BLEU, 2, 4, 9);

        assertSame(bruno, borne.evaluerGagnant());
    }

    @Test
    void aSommeEgaleLePremierJoueurAAvoirCompleteSonCoteGagne() throws Exception {
        poser(bruno, Couleur.BLEU, 2, 4, 9);
        poser(alice, Couleur.ROUGE, 1, 5, 9);

        assertSame(bruno, borne.evaluerGagnant());
    }

    @Test
    void lOrdreDePoseNImporteQueLorsDUneEgaliteParfaite() throws Exception {
        poser(alice, Couleur.ROUGE, 1, 5, 9);
        poser(bruno, Couleur.BLEU, 2, 4, 9);

        assertSame(alice, borne.evaluerGagnant());
    }

    @Test
    void evaluerExigeDeuxCotesComplets() throws Exception {
        poser(alice, Couleur.ROUGE, 1, 2, 3);
        poser(bruno, Couleur.BLEU, 4, 5);

        assertThrows(RevendicationInvalideException.class, borne::evaluerGagnant);
    }

    @Test
    void evaluerUneBorneVideEstRefuse() throws Exception {
        assertThrows(RevendicationInvalideException.class, borne::evaluerGagnant);
    }

    @Test
    void uneCarteNonClanEstPourLInstantRefusee() throws Exception {
        final Carte inconnue = new Carte("Carte tactique") {
            @Override
            public boolean estJouableSurBorne(final Borne b, final Joueur j) {
                return false;
            }
        };
        poser(alice, Couleur.ROUGE, 1, 2);
        borne.ajouterCarte(inconnue, alice);
        poser(bruno, Couleur.BLEU, 4, 5, 6);

        assertThrows(UnsupportedOperationException.class, borne::evaluerGagnant);
    }
}
