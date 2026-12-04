package schottentotten.modele.exceptions;

public class CoupInvalideException extends SchottenTottenException{
    public CoupInvalideException(String message) {
        super(message);
    }

    public CoupInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}
