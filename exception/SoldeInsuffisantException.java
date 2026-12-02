package exception;


public class SoldeInsuffisantException extends Exception {

    private static final long serialVersionUID = 1L;

    public SoldeInsuffisantException() {
        super();
    }

    public SoldeInsuffisantException(String message) {
        super(message);
    }

    public SoldeInsuffisantException(String message, Throwable cause) {
        super(message, cause);
    }
}
