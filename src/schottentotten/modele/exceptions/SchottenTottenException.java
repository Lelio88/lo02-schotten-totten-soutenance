package schottentotten.modele.exceptions;

/**
 * Exception générale regroupant toutes les erreurs métier du jeu Schotten Totten.
 */
public class SchottenTottenException extends Exception {

    public SchottenTottenException(String message) {
        super(message);
    }

    public SchottenTottenException(String message, Throwable cause) {
        super(message, cause);
    }
}