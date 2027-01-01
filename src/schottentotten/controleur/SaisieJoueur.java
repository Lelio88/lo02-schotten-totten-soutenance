package schottentotten.controleur;

import java.util.NoSuchElementException;
import java.util.concurrent.SynchronousQueue;
import schottentotten.modele.joueurs.EntreesJoueur;
import schottentotten.modele.joueurs.Joueur;
import schottentotten.modele.joueurs.JoueurPhysique;

/**
 * Canal de saisie d'un joueur humain qui peut répondre au clavier ou à la souris, dans la même
 * partie.
 *
 * <p>Choix non évident : la partie est jouée dans un seul fil, qui attend ici chaque réponse. Un
 * second fil lit la console et la fenêtre appelle {@link #repondre(int, int)} ; la première
 * réponse arrivée sert, l'autre est ignorée ou attend la question suivante. La console reste
 * donc utilisable pendant que la fenêtre est ouverte.</p>
 *
 * <p>Invariants : une réponse de la fenêtre n'est acceptée que si une question est posée ; le
 * numéro de borne donné avec une carte ne sert qu'à la question de borne qui suit, jamais à une
 * carte ultérieure.</p>
 */
public final class SaisieJoueur implements EntreesJoueur {

    /** Entrées de la console, qui reçoivent aussi les messages. */
    private final EntreesJoueur console;

    /**
     * Réponses attendues par le fil de la partie : le choix, puis une borne éventuelle.
     * File sans stockage : une réponse ne passe que si quelqu'un l'attend.
     */
    private final SynchronousQueue<int[]> reponses = new SynchronousQueue<>();

    /** Vue prévenue des questions, ou {@code null} sans fenêtre. */
    private volatile EcouteQuestions ecoute;

    /** Dernier texte affiché, qui précise la question suivante. */
    private volatile String derniereInvite = "";

    /** Borne cliquée avec la carte, ou 0 ; lue et écrite par le seul fil de la partie. */
    private int borneChoisie;

    /**
     * Crée le canal de saisie.
     *
     * @param console entrées et affichage de la console
     */
    public SaisieJoueur(final EntreesJoueur console) {
        this.console = console;
    }

    /**
     * Choisit la vue prévenue des questions et des erreurs.
     *
     * @param ecoute vue à prévenir, ou {@code null} pour n'en prévenir aucune
     */
    public void setEcoute(final EcouteQuestions ecoute) {
        this.ecoute = ecoute;
    }

    /**
     * Branche les joueurs humains de la partie sur ce canal et lance la lecture de la console.
     *
     * <p>À appeler une fois la partie démarrée ou chargée, car la lecture de la console
     * concurrencerait les menus de départ.</p>
     *
     * @param controleur contrôleur de la partie en cours
     */
    public void brancher(final ControleurPartie controleur) {
        boolean humain = false;
        for (final Joueur joueur : controleur.getPartie().getJoueurs()) {
            if (joueur instanceof JoueurPhysique) {
                ((JoueurPhysique) joueur).setEntrees(this);
                humain = true;
            }
        }
        if (humain) {
            demarrerConsole();
        }
    }

    /** Lance le fil qui lit la console et transmet chaque nombre comme une réponse. */
    public void demarrerConsole() {
        final Thread lecture = new Thread(this::lireConsole, "saisie-console");
        lecture.setDaemon(true);
        lecture.start();
    }

    private void lireConsole() {
        try {
            while (true) {
                reponses.put(new int[] {console.lireEntier(), 0});
            }
        } catch (NoSuchElementException e) {
            // Console fermée : la fenêtre reste utilisable.
            return;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Donne une réponse depuis la fenêtre.
     *
     * @param choix nombre choisi
     * @param borne numéro de la borne cliquée avec une carte, ou 0
     * @return {@code true} si une question attendait cette réponse, {@code false} si elle est
     *         ignorée
     */
    public boolean repondre(final int choix, final int borne) {
        return reponses.offer(new int[] {choix, borne});
    }

    private int demander(final Question question) {
        final EcouteQuestions vue = ecoute;
        if (vue != null) {
            vue.questionPosee(question, derniereInvite);
        }
        try {
            final int[] reponse = reponses.take();
            borneChoisie = reponse[1];
            return reponse[0];
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Saisie interrompue", e);
        }
    }

    @Override
    public void afficher(final String message) {
        derniereInvite = message;
        console.afficher(message);
    }

    @Override
    public void signaler(final String message) {
        console.afficher(message);
        final EcouteQuestions vue = ecoute;
        if (vue != null) {
            vue.messageSignale(message);
        }
    }

    @Override
    public int lireCarte() {
        borneChoisie = 0;
        return demander(Question.CARTE);
    }

    @Override
    public int lireBorne() {
        if (borneChoisie != 0) {
            final int numero = borneChoisie;
            borneChoisie = 0;
            return numero;
        }
        return demander(Question.BORNE);
    }

    @Override
    public int lireRevendication() {
        return demander(Question.REVENDICATION);
    }

    @Override
    public int lirePioche() {
        return demander(Question.PIOCHE);
    }

    @Override
    public int lireEntier() {
        return demander(Question.AUTRE);
    }
}
