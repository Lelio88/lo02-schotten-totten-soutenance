package schottentotten;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import schottentotten.controleur.ControleurPartie;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.joueurs.JoueurVirtuel;
import schottentotten.modele.joueurs.StrategieDefensive;
import schottentotten.modele.joueurs.StrategieOffensive;
import schottentotten.modele.partie.EvenementPartie;
import schottentotten.modele.partie.Partie;

/** Partie complète entre deux bots, sans clavier. */
class MainTest {

    private Joueur jouer(final boolean tactique, final boolean extensions) throws Exception {
        final ControleurPartie controleur = new ControleurPartie(Partie.getInstance());
        final AtomicInteger tours = new AtomicInteger();
        controleur.ajouterObservateur((p, e) -> {
            if (e == EvenementPartie.TOUR_TERMINE) {
                tours.incrementAndGet();
            }
        });
        controleur.demarrer(new JoueurVirtuel("Bot 1", new StrategieOffensive()),
                new JoueurVirtuel("Bot 2", new StrategieDefensive()), tactique, extensions);

        final Joueur vainqueur = Main.jouerPartie(controleur);

        assertTrue(tours.get() > 0, "au moins un tour doit être joué");
        return vainqueur;
    }

    @Test
    void unePartieEntreBotsSeTermine() {
        assertDoesNotThrow(() -> jouer(false, false));
    }

    @RepeatedTest(50)
    void unePartieAvecVarianteEtExtensionsSeTermine() {
        assertDoesNotThrow(() -> jouer(true, true));
    }

    @Test
    void unVainqueurPossedeAssezDeBornes() throws Exception {
        final Joueur vainqueur = jouer(false, false);
        if (vainqueur != null) {
            final long bornes = Partie.getInstance().getBornes().stream()
                    .filter(b -> b.getRevendiqueePar() == vainqueur).count();
            assertTrue(bornes >= Partie.BORNES_ADJACENTES_POUR_GAGNER);
            assertEquals(vainqueur, Partie.getInstance().getVainqueur());
        }
    }
}
