package DTUPay.server;

public class UserHasEnoughTokensException extends Exception {
    public UserHasEnoughTokensException(String errorMessage) {
        super(errorMessage);
    }
}