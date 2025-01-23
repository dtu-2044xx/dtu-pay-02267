package DTUPay.server.exceptions;

public class InvalidNumberOfTokensRequestedException extends RuntimeException {
    public InvalidNumberOfTokensRequestedException(String errorMessage) {
        super(errorMessage);
    }
}
