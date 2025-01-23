package DTUPay.client.exceptions;

import DTUPay.client.helpers.DtuPayBaseException;
import DTUPay.client.helpers.ErrorType;

public class CustomerNotRegisteredException extends DtuPayBaseException {
    public CustomerNotRegisteredException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.CUSTOMER_NOT_REGISTERED;
    }
}
