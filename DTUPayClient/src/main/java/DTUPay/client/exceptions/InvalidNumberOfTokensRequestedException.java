package DTUPay.client.exceptions;

import DTUPay.client.helpers.DtuPayBaseException;
import DTUPay.client.helpers.ErrorType;

public class InvalidNumberOfTokensRequestedException extends DtuPayBaseException {
    public InvalidNumberOfTokensRequestedException(String errorMessage) {
        super(errorMessage);
    }

    @Override
    public ErrorType errorType() {
        return ErrorType.INVALID_NUMBER_OF_TOKENS_REQUESTED;
    }
}
