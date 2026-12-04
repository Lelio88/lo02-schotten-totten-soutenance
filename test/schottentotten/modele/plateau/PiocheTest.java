package schottentotten.modele.plateau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import schottentotten.modele.exceptions.PiocheException;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;

/** Tests de {@link Pioche}. */
class PiocheTest {

    private static List<Carte> troisCartes() {
        return new ArrayList<>(List.of(
                new CarteClan("test", Couleur.ROUGE, 1),
                new CarteClan("test", Couleur.BLEU, 2),
                new CarteClan("test", Couleur.VERT, 3)));
    }

    @Test
    void tirerCarteRendLesCartesDansLOrdreDuDessusVersLeDessous() throws Exception {
        final List<Carte> cartes = troisCartes();
        final Pioche pioche = new Pioche(cartes, new Random(1));

        assertSame(cartes.get(0), pioche.tirerCarte());
        assertSame(cartes.get(1), pioche.tirerCarte());
        assertSame(cartes.get(2), pioche.tirerCarte());
    }

    @Test
    void laPiocheEstVideUneFoisToutesLesCartesTirees() throws Exception {
        final Pioche pioche = new Pioche(troisCartes(), new Random(1));
        assertFalse(pioche.estVide());

        pioche.tirerCarte();
        pioche.tirerCarte();
        pioche.tirerCarte();

        assertTrue(pioche.estVide());
        assertEquals(0, pioche.getNombreCartes());
    }

    @Test
    void tirerDansUnePiocheVideEstRefuse() throws Exception {
        final Pioche pioche = new Pioche(List.of(), new Random(1));

        assertThrows(PiocheException.class, pioche::tirerCarte);
    }

    @Test
    void melangerConserveLesMemesCartesEtSuitLeGenerateurAleatoire() throws Exception {
        final List<Carte> cartes = troisCartes();
        final List<Carte> attendu = new ArrayList<>(cartes);
        Collections.shuffle(attendu, new Random(42));
        final Pioche pioche = new Pioche(cartes, new Random(42));

        pioche.melanger();

        assertEquals(3, pioche.getNombreCartes());
        for (final Carte carteAttendue : attendu) {
            assertSame(carteAttendue, pioche.tirerCarte());
        }
    }

    @Test
    void laPiocheNEstPasAffecteeParLaListeFournieEnSuite() throws Exception {
        final List<Carte> cartes = troisCartes();
        final Pioche pioche = new Pioche(cartes, new Random(1));

        cartes.clear();

        assertEquals(3, pioche.getNombreCartes());
    }
}
