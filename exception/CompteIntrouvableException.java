package exception;


public class CompteIntrouvableException extends Exception {

    private static final long serialVersionUID = 1L;

    public CompteIntrouvableException() {
        super();
    }

    public CompteIntrouvableException(String message) {
        super(message);
    }

    public CompteIntrouvableException(String message, Throwable cause) {
        super(message, cause);
    }
}
