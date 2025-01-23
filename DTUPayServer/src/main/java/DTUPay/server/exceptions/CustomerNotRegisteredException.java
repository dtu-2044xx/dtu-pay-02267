package DTUPay.server.exceptions;

import DTUPay.server.helpers.DtuPayBaseException;
import DTUPay.server.helpers.ErrorType;

public class CustomerNotRegisteredException extends DtuPayBaseException {
    public CustomerNotRegisteredException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.CUSTOMER_NOT_REGISTERED;
    }
}
