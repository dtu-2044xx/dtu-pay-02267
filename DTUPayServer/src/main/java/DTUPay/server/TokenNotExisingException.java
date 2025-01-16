package DTUPay.server;

public class TokenNotExisingException extends Exception {
    public TokenNotExisingException(String errorMessage) {
        super(errorMessage);
    }
}
