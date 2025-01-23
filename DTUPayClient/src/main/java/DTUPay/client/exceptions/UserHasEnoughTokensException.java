package DTUPay.client.exceptions;

public class UserHasEnoughTokensException extends RuntimeException {
    public UserHasEnoughTokensException(String errorMessage) {
        super(errorMessage);
    }
}