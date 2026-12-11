package schottentotten.modele.exceptions;

/**
 * Coup refusé par les règles : la partie reste inchangée.
 */
public class CoupInvalideException extends SchottenTottenException {

    /**
     * Crée l'exception avec un message.
     *
     * @param message explication destinée au joueur
     */
    public CoupInvalideException(final String message) {
        super(message);
    }

    /**
     * Crée l'exception avec un message et sa cause.
     *
     * @param message explication destinée au joueur
     * @param cause   erreur d'origine
     */
    public CoupInvalideException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
