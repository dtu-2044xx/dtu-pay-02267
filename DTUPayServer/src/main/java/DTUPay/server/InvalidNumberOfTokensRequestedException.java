package DTUPay.server;

public class InvalidNumberOfTokensRequestedException extends Exception {
    public InvalidNumberOfTokensRequestedException(String errorMessage) {
        super(errorMessage);
    }
}
