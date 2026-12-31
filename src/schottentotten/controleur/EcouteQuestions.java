package schottentotten.controleur;

/**
 * Vue qui veut savoir ce que le joueur humain doit répondre.
 *
 * <p>Les méthodes sont appelées depuis le fil qui joue la partie, pas depuis le fil Swing : une
 * vue graphique doit relayer l'information à son propre fil.</p>
 */
public interface EcouteQuestions {

    /**
     * Prévient qu'une question est posée au joueur et qu'une réponse est attendue.
     *
     * @param question nature de la question
     * @param invite dernier texte affiché au joueur, qui précise la question
     */
    void questionPosee(Question question, String invite);

    /**
     * Prévient qu'un refus ou une erreur est signalé au joueur.
     *
     * @param message texte du refus ou de l'erreur
     */
    void messageSignale(String message);
}
