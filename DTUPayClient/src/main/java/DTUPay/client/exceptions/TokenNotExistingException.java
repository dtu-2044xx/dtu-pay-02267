package DTUPay.client.exceptions;

public class TokenNotExistingException extends RuntimeException {
    public TokenNotExistingException(String errorMessage) {
        super(errorMessage);
    }
}
