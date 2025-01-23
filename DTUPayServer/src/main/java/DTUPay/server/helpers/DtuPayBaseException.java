package DTUPay.server.helpers;

public abstract class DtuPayBaseException extends RuntimeException {
    public DtuPayBaseException(String errorMessage) {
        super(errorMessage);
    }

    public abstract ErrorType errorType();
}
