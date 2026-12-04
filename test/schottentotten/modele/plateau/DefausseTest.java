package schottentotten.modele.plateau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;

/** Tests de {@link Defausse}. */
class DefausseTest {

    @Test
    void uneDefausseNeuveEstVide() {
        assertTrue(new Defausse().getCartes().isEmpty());
    }

    @Test
    void defausserConserveLOrdreDesCartes() {
        final Defausse defausse = new Defausse();
        final Carte premiere = new CarteClan("test", Couleur.ROUGE, 4);
        final Carte seconde = new CarteClan("test", Couleur.JAUNE, 9);

        defausse.defausser(premiere);
        defausse.defausser(seconde);

        final List<Carte> cartes = defausse.getCartes();
        assertEquals(2, cartes.size());
        assertSame(premiere, cartes.get(0));
        assertSame(seconde, cartes.get(1));
    }

    @Test
    void laListeRenduePeutPasEtreModifieeDeLExterieur() {
        final Defausse defausse = new Defausse();
        defausse.defausser(new CarteClan("test", Couleur.BLEU, 1));

        final List<Carte> cartes = defausse.getCartes();

        assertThrows(UnsupportedOperationException.class, cartes::clear);
    }

    @Test
    void defausserUneCarteNulleEstRefuse() {
        assertThrows(NullPointerException.class, () -> new Defausse().defausser(null));
    }
}
