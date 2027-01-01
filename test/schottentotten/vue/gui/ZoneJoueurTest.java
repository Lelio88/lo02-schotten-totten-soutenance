package schottentotten.vue.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.atomic.AtomicIntegerArray;
import org.junit.jupiter.api.Test;
import schottentotten.controleur.Question;
import schottentotten.controleur.SaisieJoueur;
import schottentotten.modele.cartes.Carte;
import schottentotten.modele.cartes.CarteClan;
import schottentotten.modele.cartes.Couleur;
import schottentotten.modele.joueurs.EntreesJoueur;

/** Tests de la zone du joueur : ce que les clics envoient à la saisie. */
class ZoneJoueurTest {

    /** Délai maximal d'attente d'une lecture, en millisecondes. */
    private static final long DELAI = 5000;

    /** Console sans effet : seule la fenêtre répond. */
    private static final class ConsoleMuette implements EntreesJoueur {
        @Override
        public void afficher(final String message) {
            // Les messages ne sont pas utiles à ces tests.
        }

        @Override
        public int lireEntier() {
            throw new UnsupportedOperationException("La console ne répond pas");
        }
    }

    private static final List<Carte> MAIN = List.of(new CarteClan("a", Couleur.ROUGE, 4),
            new CarteClan("b", Couleur.BLEU, 8));

    /**
     * Pose une question dans un second fil, laisse l'action de la zone y répondre, et rend le
     * choix et la borne lus.
     */
    private static int[] repondre(final Question question, final SaisieJoueur saisie,
            final ZoneJoueur zone, final Runnable clics) throws InterruptedException {
        final AtomicIntegerArray lu = new AtomicIntegerArray(new int[] {-9, -9});
        final Thread fil = new Thread(() -> {
            switch (question) {
                case CARTE:
                    lu.set(0, saisie.lireCarte());
                    lu.set(1, saisie.lireBorne());
                    break;
                case BORNE:
                    lu.set(0, saisie.lireBorne());
                    break;
                case REVENDICATION:
                    lu.set(0, saisie.lireRevendication());
                    break;
                default:
                    lu.set(0, saisie.lirePioche());
                    break;
            }
        });
        fil.setDaemon(true);
        fil.start();
        zone.poserQuestion(question, "", MAIN);
        final long fin = System.currentTimeMillis() + DELAI;
        while (fil.isAlive() && System.currentTimeMillis() < fin) {
            clics.run();
            Thread.sleep(10);
        }
        return new int[] {lu.get(0), lu.get(1)};
    }

    @Test
    void uneCarteEtUneBorneCliqueesDonnentLeCoup() throws Exception {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleMuette());
        final ZoneJoueur zone = new ZoneJoueur(saisie);

        final int[] lu = repondre(Question.CARTE, saisie, zone, () -> {
            zone.carteCliquee(1);
            zone.borneCliquee(6);
        });

        assertEquals(1, lu[0]);
        assertEquals(6, lu[1]);
    }

    @Test
    void uneBorneCliqueeSansCarteNeJoueRien() {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleMuette());
        final ZoneJoueur zone = new ZoneJoueur(saisie);
        zone.poserQuestion(Question.CARTE, "", MAIN);

        zone.borneCliquee(3);

        assertTrue(!saisie.repondre(0, 0));
    }

    @Test
    void laQuestionDeBorneSeRepondEnCliquantUneBorne() throws Exception {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleMuette());
        final ZoneJoueur zone = new ZoneJoueur(saisie);

        final int[] lu = repondre(Question.BORNE, saisie, zone, () -> zone.borneCliquee(8));

        assertEquals(8, lu[0]);
    }

    @Test
    void lesBoutonsOuiEtNonRepondentALaRevendication() throws Exception {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleMuette());
        final ZoneJoueur zone = new ZoneJoueur(saisie);

        final int[] lu = repondre(Question.REVENDICATION, saisie, zone, zone::repondreOui);

        assertEquals(1, lu[0]);
    }

    @Test
    void lePasDeQuestionIgnoreLesClics() {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleMuette());
        final ZoneJoueur zone = new ZoneJoueur(saisie);

        zone.carteCliquee(0);
        zone.borneCliquee(1);

        assertTrue(!saisie.repondre(0, 0));
    }
}
