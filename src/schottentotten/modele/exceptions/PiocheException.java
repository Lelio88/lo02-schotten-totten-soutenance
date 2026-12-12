package schottentotten.modele.exceptions;

/**
 * Erreur liée à une pioche, par exemple une carte demandée alors qu'elle est vide.
 */
public class PiocheException extends SchottenTottenException {

    /**
     * Crée l'exception avec un message.
     *
     * @param message explication destinée au joueur
     */
    public PiocheException(final String message) {
        super(message);
    }

    /**
     * Crée l'exception avec un message et sa cause.
     *
     * @param message explication destinée au joueur
     * @param cause   erreur d'origine
     */
    public PiocheException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
