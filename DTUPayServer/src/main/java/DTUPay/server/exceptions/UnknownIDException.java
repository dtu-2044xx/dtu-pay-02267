package DTUPay.server.exceptions;

public class UnknownIDException extends RuntimeException {
    public UnknownIDException(String errorMessage) {
        super(errorMessage);
    }
}
