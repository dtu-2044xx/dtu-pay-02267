package DTUPay.server.exceptions;

public class TokenNotExisingException extends RuntimeException {
    public TokenNotExisingException(String errorMessage) {
        super(errorMessage);
    }
}
