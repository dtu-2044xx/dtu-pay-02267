package DTUPay.client.exceptions;

import DTUPay.client.helpers.DtuPayBaseException;
import DTUPay.client.helpers.ErrorType;

public class InvalidRegistrationException extends DtuPayBaseException {
    public InvalidRegistrationException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.INVALID_REGISTRATION;
    }
}
