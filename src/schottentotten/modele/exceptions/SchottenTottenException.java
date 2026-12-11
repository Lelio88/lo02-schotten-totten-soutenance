package schottentotten.modele.exceptions;

/**
 * Exception générale regroupant toutes les erreurs métier du jeu Schotten Totten.
 */
public class SchottenTottenException extends Exception {

    /**
     * Crée l'exception avec un message.
     *
     * @param message explication destinée au joueur
     */
    public SchottenTottenException(final String message) {
        super(message);
    }

    /**
     * Crée l'exception avec un message et sa cause.
     *
     * @param message explication destinée au joueur
     * @param cause   erreur d'origine
     */
    public SchottenTottenException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
