package schottentotten.modele.exceptions;

public class RevendicationInvalideException extends SchottenTottenException{
    public RevendicationInvalideException(String message) {
        super(message);
    }

    
    public RevendicationInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}
