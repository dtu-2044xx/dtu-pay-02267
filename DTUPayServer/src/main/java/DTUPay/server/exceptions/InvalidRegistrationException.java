package DTUPay.server.exceptions;

import DTUPay.server.helpers.DtuPayBaseException;
import DTUPay.server.helpers.ErrorType;

public class InvalidRegistrationException extends DtuPayBaseException {
    public InvalidRegistrationException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.INVALID_REGISTRATION;
    }
}
