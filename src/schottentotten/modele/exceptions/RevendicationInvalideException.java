package schottentotten.modele.exceptions;

/**
 * Revendication refusée : la borne ne peut pas être attribuée au joueur qui la demande.
 */
public class RevendicationInvalideException extends SchottenTottenException {

    /**
     * Crée l'exception avec un message.
     *
     * @param message explication destinée au joueur
     */
    public RevendicationInvalideException(final String message) {
        super(message);
    }

    /**
     * Crée l'exception avec un message et sa cause.
     *
     * @param message explication destinée au joueur
     * @param cause   erreur d'origine
     */
    public RevendicationInvalideException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
