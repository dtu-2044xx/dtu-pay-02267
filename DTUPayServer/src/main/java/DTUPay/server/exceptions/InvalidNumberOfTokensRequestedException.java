package DTUPay.server.exceptions;

import DTUPay.server.helpers.DtuPayBaseException;
import DTUPay.server.helpers.ErrorType;

public class InvalidNumberOfTokensRequestedException extends DtuPayBaseException {
    public InvalidNumberOfTokensRequestedException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.INVALID_NUMBER_OF_TOKENS_REQUESTED;
    }
}
