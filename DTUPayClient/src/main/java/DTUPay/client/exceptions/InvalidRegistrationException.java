package DTUPay.client.exceptions;

public class InvalidRegistrationException extends RuntimeException {
    public InvalidRegistrationException(String errorMessage) {
        super(errorMessage);
    }
}
