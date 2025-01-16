package DTUPay.client;

public class TokenNotExistingException extends Exception {
    public TokenNotExistingException(String errorMessage) {
        super(errorMessage);
    }
}
