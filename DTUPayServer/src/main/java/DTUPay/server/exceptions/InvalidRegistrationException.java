package DTUPay.server.exceptions;

public class InvalidRegistrationException extends RuntimeException {
    public InvalidRegistrationException(String errorMessage) {
        super(errorMessage);
    }
}
