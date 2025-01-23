package DTUPay.server.helpers;

public abstract class DtuPayBaseException extends RuntimeException {
    public DtuPayBaseException(String message) {
        super(message);
    }

    public abstract ErrorType errorType();
}
