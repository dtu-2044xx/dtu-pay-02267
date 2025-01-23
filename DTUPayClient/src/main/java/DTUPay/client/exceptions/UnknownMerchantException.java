package DTUPay.client.exceptions;

public class UnknownMerchantException extends RuntimeException {
    public UnknownMerchantException(String message) {
        super(message);
    }
}