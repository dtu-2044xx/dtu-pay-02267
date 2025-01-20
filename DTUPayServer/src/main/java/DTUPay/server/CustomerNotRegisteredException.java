package DTUPay.server;

public class CustomerNotRegisteredException extends Exception {
    public CustomerNotRegisteredException(String errorMessage) {
        super(errorMessage);
    }
}
