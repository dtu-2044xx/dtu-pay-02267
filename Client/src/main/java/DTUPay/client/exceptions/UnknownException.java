package DTUPay.client.exceptions;

import DTUPay.client.helpers.DtuPayBaseException;
import DTUPay.client.helpers.ErrorType;

/**
	@author Miklos (s240069)
*/ 
public class UnknownException extends DtuPayBaseException {
    public UnknownException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.UNKNOWN_EXCEPTION;
    }
}
