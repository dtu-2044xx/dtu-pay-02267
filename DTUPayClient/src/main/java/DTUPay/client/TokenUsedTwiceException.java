package DTUPay.client;

public class TokenUsedTwiceException extends Exception {
    public TokenUsedTwiceException(String errorMessage) {
        super(errorMessage);
    }
}
