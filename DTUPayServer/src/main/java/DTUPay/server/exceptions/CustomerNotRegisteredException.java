package DTUPay.server.exceptions;

public class CustomerNotRegisteredException extends RuntimeException {
    public CustomerNotRegisteredException(String errorMessage) {
        super(errorMessage);
    }
}
