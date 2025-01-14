package DTUPay.server;

public class UnknownIDException extends Exception {
    public UnknownIDException(String errorMessage) {
        super(errorMessage);
    }
}
