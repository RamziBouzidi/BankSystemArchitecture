package exception;


public class MontantInvalideException extends Exception {

    private static final long serialVersionUID = 1L;

    public MontantInvalideException() {
        super();
    }

    public MontantInvalideException(String message) {
        super(message);
    }

    public MontantInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}
