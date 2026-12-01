package schottentotten.modele.plateau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;

/** Tests de {@link Combinaison}. */
class CombinaisonTest {

    private static CarteClan clan(final Couleur couleur, final int force) {
        return new CarteClan("test", couleur, force);
    }

    @Test
    void troisCartesConsecutivesDeLaMemeCouleurFontUneSuiteCouleur() {
        final List<CarteClan> cartes = List.of(
                clan(Couleur.ROUGE, 5), clan(Couleur.ROUGE, 3), clan(Couleur.ROUGE, 4));

        assertEquals(Combinaison.SUITE_COULEUR, Combinaison.determiner(cartes));
    }

    @Test
    void troisCartesDeMemeForceFontUnBrelan() {
        final List<CarteClan> cartes = List.of(
                clan(Couleur.ROUGE, 7), clan(Couleur.BLEU, 7), clan(Couleur.VERT, 7));

        assertEquals(Combinaison.BRELAN, Combinaison.determiner(cartes));
    }

    @Test
    void troisCartesDeLaMemeCouleurNonConsecutivesFontUneCouleur() {
        final List<CarteClan> cartes = List.of(
                clan(Couleur.JAUNE, 1), clan(Couleur.JAUNE, 5), clan(Couleur.JAUNE, 9));

        assertEquals(Combinaison.COULEUR, Combinaison.determiner(cartes));
    }

    @Test
    void troisCartesConsecutivesDeCouleursDifferentesFontUneSuite() {
        final List<CarteClan> cartes = List.of(
                clan(Couleur.ROUGE, 6), clan(Couleur.BLEU, 8), clan(Couleur.VERT, 7));

        assertEquals(Combinaison.SUITE, Combinaison.determiner(cartes));
    }

    @Test
    void toutLeResteEstUneSomme() {
        final List<CarteClan> cartes = List.of(
                clan(Couleur.ROUGE, 1), clan(Couleur.BLEU, 5), clan(Couleur.VERT, 9));

        assertEquals(Combinaison.SOMME, Combinaison.determiner(cartes));
    }

    @Test
    void lAs9Puis1NeFormePasUneSuite() {
        final List<CarteClan> cartes = List.of(
                clan(Couleur.ROUGE, 8), clan(Couleur.BLEU, 9), clan(Couleur.VERT, 1));

        assertEquals(Combinaison.SOMME, Combinaison.determiner(cartes));
    }

    @Test
    void quatreCartesSontEvalueesCommeTrois() {
        final List<CarteClan> suiteCouleur = List.of(
                clan(Couleur.MAUVE, 2), clan(Couleur.MAUVE, 3),
                clan(Couleur.MAUVE, 4), clan(Couleur.MAUVE, 5));
        final List<CarteClan> brelan = List.of(
                clan(Couleur.ROUGE, 6), clan(Couleur.BLEU, 6),
                clan(Couleur.VERT, 6), clan(Couleur.JAUNE, 6));

        assertEquals(Combinaison.SUITE_COULEUR, Combinaison.determiner(suiteCouleur));
        assertEquals(Combinaison.BRELAN, Combinaison.determiner(brelan));
    }

    @Test
    void moinsDeTroisCartesSontRefusees() {
        final List<CarteClan> cartes = List.of(clan(Couleur.ROUGE, 1), clan(Couleur.ROUGE, 2));

        assertThrows(IllegalArgumentException.class, () -> Combinaison.determiner(cartes));
        assertThrows(NullPointerException.class, () -> Combinaison.determiner(null));
    }

    @Test
    void lOrdreDeForceVaDeLaSuiteCouleurALaSomme() {
        assertTrue(Combinaison.SUITE_COULEUR.estPlusForteQue(Combinaison.BRELAN));
        assertTrue(Combinaison.BRELAN.estPlusForteQue(Combinaison.COULEUR));
        assertTrue(Combinaison.COULEUR.estPlusForteQue(Combinaison.SUITE));
        assertTrue(Combinaison.SUITE.estPlusForteQue(Combinaison.SOMME));
        assertFalse(Combinaison.SOMME.estPlusForteQue(Combinaison.SUITE_COULEUR));
    }

    @ParameterizedTest
    @EnumSource(Combinaison.class)
    void uneCombinaisonNEstPasPlusForteQueElleMeme(final Combinaison combinaison) {
        assertFalse(combinaison.estPlusForteQue(combinaison));
    }

    @Test
    void sommeDesForcesAdditionneLesForces() {
        final List<CarteClan> cartes = List.of(
                clan(Couleur.ROUGE, 2), clan(Couleur.BLEU, 5), clan(Couleur.VERT, 9));

        assertEquals(16, Combinaison.sommeDesForces(cartes));
    }
}
