package DTUPay.client.exceptions;

import DTUPay.client.helpers.DtuPayBaseException;
import DTUPay.client.helpers.ErrorType;

public class UnknownIDException extends DtuPayBaseException {
    public UnknownIDException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.UNKNOWN_ID;
    }
}
