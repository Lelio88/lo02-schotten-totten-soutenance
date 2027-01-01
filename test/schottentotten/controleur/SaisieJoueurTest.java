package schottentotten.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import schottentotten.modele.joueurs.EntreesJoueur;

/** Tests du canal qui réunit les réponses de la console et celles de la fenêtre. */
class SaisieJoueurTest {

    /** Délai maximal d'attente d'un événement, en secondes. */
    private static final int DELAI = 5;

    /** Console simulée : des nombres à lire, puis la fin de la saisie. */
    private static final class ConsoleSimulee implements EntreesJoueur {

        /** Nombres restant à lire. */
        private final Deque<Integer> nombres = new ArrayDeque<>();

        /** Messages reçus. */
        private final List<String> messages = new ArrayList<>();

        ConsoleSimulee(final int... valeurs) {
            for (final int valeur : valeurs) {
                nombres.add(valeur);
            }
        }

        @Override
        public void afficher(final String message) {
            messages.add(message);
        }

        @Override
        public int lireEntier() {
            if (nombres.isEmpty()) {
                throw new NoSuchElementException("Fin de la saisie");
            }
            return nombres.removeFirst();
        }
    }

    /** Vue simulée : elle retient les questions et les messages. */
    private static final class VueSimulee implements EcouteQuestions {

        /** Questions posées, dans l'ordre. */
        private final BlockingQueue<Question> questions = new LinkedBlockingQueue<>();

        /** Messages signalés, dans l'ordre. */
        private final List<String> messages = new ArrayList<>();

        @Override
        public void questionPosee(final Question question, final String invite) {
            questions.add(question);
        }

        @Override
        public void messageSignale(final String message) {
            messages.add(message);
        }

        Question attendreQuestion() throws InterruptedException {
            return questions.poll(DELAI, TimeUnit.SECONDS);
        }
    }

    /** Lance une lecture dans un second fil et rend son résultat. */
    private static Thread lire(final java.util.function.IntSupplier lecture,
            final AtomicInteger resultat) {
        final Thread fil = new Thread(() -> resultat.set(lecture.getAsInt()));
        fil.setDaemon(true);
        fil.start();
        return fil;
    }

    @Test
    void uneReponseDeLaFenetreRepondALaQuestionPosee() throws Exception {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleSimulee());
        final VueSimulee vue = new VueSimulee();
        saisie.setEcoute(vue);
        final AtomicInteger carte = new AtomicInteger(-9);

        final Thread fil = lire(saisie::lireCarte, carte);

        assertEquals(Question.CARTE, vue.attendreQuestion());
        assertTrue(attendreReponse(saisie, 3, 5));
        fil.join(DELAI * 1000L);
        assertEquals(3, carte.get());
    }

    @Test
    void laBorneCliqueeAvecLaCarteRepondALaQuestionDeBorneSansLaPoser() throws Exception {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleSimulee());
        final VueSimulee vue = new VueSimulee();
        saisie.setEcoute(vue);
        final AtomicInteger carte = new AtomicInteger();
        final Thread fil = lire(saisie::lireCarte, carte);
        vue.attendreQuestion();
        attendreReponse(saisie, 2, 7);
        fil.join(DELAI * 1000L);

        assertEquals(7, saisie.lireBorne());
        assertTrue(vue.questions.isEmpty());
    }

    @Test
    void laBorneNeSurvitPasAUneNouvelleCarte() throws Exception {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleSimulee());
        final VueSimulee vue = new VueSimulee();
        saisie.setEcoute(vue);
        final AtomicInteger carte = new AtomicInteger();
        Thread fil = lire(saisie::lireCarte, carte);
        vue.attendreQuestion();
        attendreReponse(saisie, 2, 7);
        fil.join(DELAI * 1000L);

        fil = lire(saisie::lireCarte, carte);
        vue.attendreQuestion();
        attendreReponse(saisie, 1, 0);
        fil.join(DELAI * 1000L);
        final AtomicInteger borne = new AtomicInteger();
        fil = lire(saisie::lireBorne, borne);

        assertEquals(Question.BORNE, vue.attendreQuestion());
        attendreReponse(saisie, 4, 0);
        fil.join(DELAI * 1000L);
        assertEquals(4, borne.get());
    }

    @Test
    void uneReponseDeLaFenetreSansQuestionEstIgnoree() {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleSimulee());

        assertFalse(saisie.repondre(1, 0));
    }

    @Test
    void uneReponseDeLaConsoleRepondALaQuestionPosee() throws Exception {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleSimulee(6));
        final AtomicInteger revendication = new AtomicInteger(-9);
        final Thread fil = lire(saisie::lireRevendication, revendication);

        saisie.demarrerConsole();
        fil.join(DELAI * 1000L);

        assertEquals(6, revendication.get());
    }

    @Test
    void chaqueQuestionAnnonceSaNature() throws Exception {
        final SaisieJoueur saisie = new SaisieJoueur(new ConsoleSimulee());
        final VueSimulee vue = new VueSimulee();
        saisie.setEcoute(vue);

        final List<Question> attendues = List.of(Question.REVENDICATION, Question.PIOCHE,
                Question.AUTRE);
        final List<java.util.function.IntSupplier> lectures = List.of(saisie::lireRevendication,
                saisie::lirePioche, saisie::lireEntier);
        for (int i = 0; i < attendues.size(); i++) {
            final Thread fil = lire(lectures.get(i), new AtomicInteger());
            assertEquals(attendues.get(i), vue.attendreQuestion());
            attendreReponse(saisie, 1, 0);
            fil.join(DELAI * 1000L);
        }
    }

    @Test
    void unRefusEstAfficheSurLaConsoleEtSignaleALaVue() {
        final ConsoleSimulee console = new ConsoleSimulee();
        final SaisieJoueur saisie = new SaisieJoueur(console);
        final VueSimulee vue = new VueSimulee();
        saisie.setEcoute(vue);

        saisie.signaler("Coup refusé");

        assertEquals(List.of("Coup refusé"), console.messages);
        assertEquals(List.of("Coup refusé"), vue.messages);
    }

    /** Donne la réponse dès que le fil de la partie l'attend. */
    private static boolean attendreReponse(final SaisieJoueur saisie, final int choix,
            final int borne) throws InterruptedException {
        for (int essai = 0; essai < DELAI * 100; essai++) {
            if (saisie.repondre(choix, borne)) {
                return true;
            }
            Thread.sleep(10);
        }
        return false;
    }
}
