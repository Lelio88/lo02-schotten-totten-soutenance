package schottentotten.modele.joueurs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import schottentotten.controleur.ControleurPartie;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.partie.Partie;

/** Tour d'un joueur humain piloté par des entrées simulées, sans clavier. */
class JoueurPhysiqueTest {

    /** Entrées simulées : une file de nombres et la liste des messages affichés. */
    private static final class EntreesSimulees implements EntreesJoueur {

        private final Deque<Integer> reponses = new ArrayDeque<>();
        private final List<String> messages = new ArrayList<>();

        EntreesSimulees(final int... valeurs) {
            for (final int valeur : valeurs) {
                reponses.add(valeur);
            }
        }

        @Override
        public void afficher(final String message) {
            messages.add(message);
        }

        @Override
        public int lireEntier() {
            return reponses.removeFirst();
        }

        boolean afficheUnMessageContenant(final String extrait) {
            return messages.stream().anyMatch(m -> m.contains(extrait));
        }
    }

    private JoueurPhysique humain;
    private Partie partie;

    private void demarrer(final EntreesSimulees entrees) throws Exception {
        humain = new JoueurPhysique("Humain", entrees);
        final ControleurPartie controleur = new ControleurPartie(Partie.getInstance());
        controleur.demarrer(humain, new JoueurVirtuel("Bot", new StrategieOffensive()), false, false);
        partie = controleur.getPartie();
    }

    @BeforeEach
    void reinitialiser() {
        partie = null;
    }

    @Test
    void poserUneCarteLaRetireDeLaMainEtPiocheUneCarte() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 1);
        demarrer(entrees);
        final Carte carte = humain.getMain().get(0);
        final int tailleAvant = humain.getMain().size();

        humain.jouerTour(partie);

        assertTrue(partie.getBornes().get(0).getCartesJoueur(humain).contains(carte));
        assertEquals(tailleAvant, humain.getMain().size(), "une carte posée, une carte piochée");
    }

    @Test
    void uneBorneHorsLimitesAfficheUnMessageClairEtRedemande() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(0, 0, 0, 10, 0, 1);
        demarrer(entrees);

        humain.jouerTour(partie);

        assertTrue(entrees.afficheUnMessageContenant("La borne doit être comprise entre 1 et 9."));
        assertFalse(entrees.afficheUnMessageContenant("out of bounds"));
        assertEquals(1, partie.getBornes().get(0).getCartesJoueur(humain).size());
    }

    @Test
    void unIndiceDeCarteHorsLimitesAfficheUnMessageClair() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(42, -1);
        demarrer(entrees);

        humain.jouerTour(partie);

        assertTrue(entrees.afficheUnMessageContenant("La carte doit être comprise entre 0 et 5."));
    }

    @Test
    void laRevendicationNEstPasDemandeeSansBorneComplete() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1);
        demarrer(entrees);

        humain.jouerTour(partie);

        assertFalse(entrees.afficheUnMessageContenant("revendiquer"));
    }

    @Test
    void passerSonTourNePoseAucuneCarte() throws Exception {
        final EntreesSimulees entrees = new EntreesSimulees(-1);
        demarrer(entrees);

        humain.jouerTour(partie);

        assertTrue(partie.getBornes().stream().allMatch(b -> b.getCartesJoueur(humain).isEmpty()));
    }
}
