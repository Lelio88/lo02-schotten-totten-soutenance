package schottentotten.modele.exceptions;

public class PiocheException extends SchottenTottenException {

    public PiocheException(String message) {
        super(message);
    }

    public PiocheException(String message, Throwable cause) {
        super(message, cause);
    }
}
