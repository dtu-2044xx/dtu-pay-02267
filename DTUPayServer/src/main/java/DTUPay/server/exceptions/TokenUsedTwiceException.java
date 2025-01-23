package DTUPay.server.exceptions;

public class TokenUsedTwiceException extends RuntimeException {
    public TokenUsedTwiceException(String errorMessage) {
        super(errorMessage);
    }
}
